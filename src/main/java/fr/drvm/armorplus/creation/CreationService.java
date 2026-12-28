package fr.drvm.armorplus.creation;

import fr.drvm.armorplus.look.ArmorLook;
import fr.drvm.armorplus.pack.FileServer;
import fr.drvm.armorplus.pack.ResourcePack;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import org.jspecify.annotations.Nullable;

/**
 * Armures dessinées par les joueurs : création, validation, suppression et mise en pack.
 *
 * <p>Toutes les méthodes s'appellent depuis le thread principal et n'y font que des vérifications. Le réseau, les images
 * et le disque sont traités ailleurs ; les résultats reviennent sur le thread principal.
 */
public final class CreationService implements AutoCloseable {

    private static final int MAX_SIMULTANEOUS = 8;
    private static final int REVIEW_CODE_LENGTH = 8;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final CreationStore store;
    private final FileServer files;
    private final PackFormat packFormat;
    private final Executor mainThread;
    private final BiConsumer<ResourcePack, List<Creation>> onPackReady;
    private final Logger logger;
    private final ImageDownloader downloader = new ImageDownloader();
    /** Un seul thread : les écritures et les packs se succèdent dans l'ordre où ils ont été demandés. */
    private final ExecutorService worker = Executors.newSingleThreadExecutor(
        Thread.ofPlatform().name("ArmorPlus-creations").daemon().factory());

    private final Map<String, Creation> creations = new TreeMap<>();
    /** Armures présentes dans le pack actuel, donc portables. */
    private final Map<String, ArmorLook> looks = new TreeMap<>();
    private final Map<String, String> previewPaths = new HashMap<>();
    /** Identifiants retenus par une création en cours, avec leur auteur. */
    private final Map<String, UUID> inProgress = new HashMap<>();
    private final Map<UUID, Long> lastAttempt = new HashMap<>();
    private CreationSettings settings;
    private int revision;

    /**
     * @param onPackReady appelé sur le thread principal à chaque nouveau pack, une fois {@link #looks} à jour, avec les
     *                    armures publiées depuis le précédent (aucune au démarrage)
     */
    public CreationService(
        Path folder, FileServer files, PackFormat packFormat, CreationSettings settings, Executor mainThread,
        BiConsumer<ResourcePack, List<Creation>> onPackReady, Logger logger) {
        this.store = new CreationStore(folder);
        this.files = files;
        this.packFormat = packFormat;
        this.settings = settings;
        this.mainThread = mainThread;
        this.onPackReady = onPackReady;
        this.logger = logger;
    }

    public void setSettings(CreationSettings settings) {
        this.settings = settings;
    }

    /** Lit les armures enregistrées. Celles qui sont publiées deviennent portables dès que leur pack est prêt. */
    public void load() throws IOException {
        for (Creation creation : store.loadAll(logger::warning)) {
            creations.put(creation.id(), creation);
            if (!creation.published()) {
                publishPreview(creation);
            }
        }
        if (creations.values().stream().anyMatch(Creation::published)) {
            rebuildPack(null);
        }
    }

    /** Auteur d'une demande de création. {@code trusted} dispense de la validation, du délai et du quota par joueur. */
    public record Author(UUID id, String name, boolean trusted) {
    }

    /**
     * Télécharge, vérifie et enregistre une armure, puis la publie si elle n'a pas besoin d'être validée.
     *
     * @param leggingsLink second lien, pour les jambières, ou {@code null}
     * @param nameTaken    noms déjà utilisés par les tenues de la configuration
     * @return l'armure enregistrée ; peut échouer avec {@link CreationException}
     * @throws CreationException si la demande est refusée avant tout téléchargement
     */
    public CompletableFuture<Creation> create(
        Author author, String link, @Nullable String name, @Nullable String leggingsLink,
        Predicate<String> nameTaken) {
        check(settings.enabled(), "creation-disabled");
        URI main = ImageDownloader.checkLink(link, settings.hosts());
        URI leggings = leggingsLink == null ? null : ImageDownloader.checkLink(leggingsLink, settings.hosts());
        String chosen = name == null ? freeName(author, nameTaken) : Creation.checkName(name);
        String id = Creation.idOf(chosen, author.id());
        check(!isTaken(chosen, author, nameTaken), "creation-name-taken");
        check(creations.size() + inProgress.size() < settings.maxTotal(), "creation-server-full");
        check(!inProgress.containsValue(author.id()) && inProgress.size() < MAX_SIMULTANEOUS, "creation-in-progress");
        if (!author.trusted()) {
            check(ownedBy(author.id()).count() < settings.maxPerPlayer(), "creation-quota");
            Long last = lastAttempt.get(author.id());
            check(last == null || System.nanoTime() - last >= settings.cooldown().toNanos(), "too-fast");
            lastAttempt.put(author.id(), System.nanoTime());
        }

        boolean published = author.trusted() || !settings.moderated();
        inProgress.put(id, author.id());
        CompletableFuture<byte[]> mainImage = downloader.download(main);
        CompletableFuture<byte @Nullable []> leggingsImage = leggings == null
            ? CompletableFuture.completedFuture(null) : downloader.download(leggings);
        return mainImage.thenCombineAsync(leggingsImage, (mainBytes, leggingsBytes) -> {
            ArmorTextures textures = ArmorTextures.of(
                PngReader.read(mainBytes), leggingsBytes == null ? null : PngReader.read(leggingsBytes));
            Creation creation = new Creation(chosen, author.id(), author.name(), published, textures);
            save(creation);
            return creation;
        }, worker).whenCompleteAsync((creation, error) -> {
            inProgress.remove(id);
            if (creation != null) {
                creations.put(id, creation);
                publishPreview(creation);
                if (published) {
                    rebuildPack(creation);
                }
            }
        }, mainThread).exceptionallyCompose(error -> CompletableFuture.failedFuture(explain(error)));
    }

    /** @return {@code false} si aucune armure de ce nom n'attend de validation */
    public boolean approve(String id) {
        Creation pending = creations.get(id);
        if (pending == null || pending.published()) {
            return false;
        }
        Creation published = pending.publish();
        creations.put(id, published);
        inBackground(() -> save(published));
        rebuildPack(published);
        return true;
    }

    /** Supprime définitivement une armure. Ceux qui la portent retrouvent la vraie. */
    public void delete(String id) {
        Creation removed = creations.remove(id);
        if (removed == null) {
            return;
        }
        String preview = previewPaths.remove(id);
        if (preview != null) {
            files.unpublish(preview);
        }
        inBackground(() -> {
            try {
                store.delete(id);
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        });
        if (removed.published()) {
            looks.remove(id);
            rebuildPack(null);
        }
    }

    public @Nullable Creation find(String id) {
        return creations.get(id);
    }

    /** Armures désignées par un identifiant complet, ou à défaut toutes celles qui portent ce nom. */
    public List<Creation> matching(String nameOrId) {
        Creation exact = creations.get(nameOrId);
        return exact != null ? List.of(exact)
            : creations.values().stream().filter(creation -> creation.name().equalsIgnoreCase(nameOrId)).toList();
    }

    public List<Creation> pending() {
        return creations.values().stream().filter(creation -> !creation.published()).toList();
    }

    public Stream<Creation> ownedBy(UUID authorId) {
        return creations.values().stream().filter(creation -> creation.belongsTo(authorId));
    }

    public Stream<String> ids() {
        return creations.keySet().stream();
    }

    /** Tenues portables, par identifiant. */
    public Map<String, ArmorLook> looks() {
        return looks;
    }

    /** Chemin de l'aperçu sur {@link FileServer}, ou {@code null} s'il n'y en a pas (armure publiée au démarrage). */
    public @Nullable String previewPath(String id) {
        String name = previewPaths.get(id);
        return name == null ? null : "/armorplus/" + name;
    }

    /**
     * Code propre à une image en attente : deux envois successifs sous le même nom n'ont pas le même. Il évite de valider
     * une image remplacée après coup.
     */
    public String reviewCode(String id) {
        String preview = previewPaths.get(id);
        return preview == null ? "" : preview.substring(0, REVIEW_CODE_LENGTH);
    }

    @Override
    public void close() {
        downloader.close();
        worker.shutdown();
        try {
            if (!worker.awaitTermination(5, TimeUnit.SECONDS)) {
                logger.warning("Des armures n'ont peut-être pas été enregistrées");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** @param added armure dont la publication est à annoncer, ou {@code null} */
    private void rebuildPack(@Nullable Creation added) {
        int packRevision = ++revision;
        List<Creation> published = creations.values().stream().filter(Creation::published).toList();
        CompletableFuture
            .supplyAsync(() -> ResourcePack.build(
                packRevision, packFormat, published.stream().map(Creation::toModel).toList()), worker)
            .thenAcceptAsync(pack -> {
                for (Creation creation : published) {
                    // Une armure supprimée entre-temps ne doit pas réapparaître ; les autres gardent leur révision.
                    if (creations.get(creation.id()) == creation) {
                        looks.computeIfAbsent(creation.id(), id -> creation.toLook(packRevision));
                    }
                }
                boolean stillThere = added != null && creations.get(added.id()) == added;
                onPackReady.accept(pack, stillThere ? List.of(added) : List.of());
            }, mainThread)
            .whenComplete((done, error) -> logFailure(error, "Pack de ressources non mis à jour"));
    }

    /** L'adresse contient un nombre aléatoire : une armure non validée n'est visible que de ceux qui ont le lien. */
    private void publishPreview(Creation creation) {
        byte[] token = new byte[16];
        RANDOM.nextBytes(token);
        String name = HexFormat.of().formatHex(token) + ".png";
        previewPaths.put(creation.id(), name);
        files.publish(name, "image/png", Preview.draw(creation.textures()));
    }

    private String freeName(Author author, Predicate<String> nameTaken) {
        String base = author.name().replaceAll("[^A-Za-z0-9_-]", "_");
        for (int number = 1; ; number++) {
            String name = base + "_" + number;
            if (!isTaken(name, author, nameTaken)) {
                return Creation.checkName(name);
            }
        }
    }

    private boolean isTaken(String name, Author author, Predicate<String> nameTaken) {
        String id = Creation.idOf(name, author.id());
        return creations.containsKey(id) || inProgress.containsKey(id) || nameTaken.test(name.toLowerCase(Locale.ROOT));
    }

    private void save(Creation creation) {
        try {
            store.save(creation);
        } catch (IOException e) {
            throw new CompletionException(e);
        }
    }

    private void inBackground(Runnable task) {
        CompletableFuture.runAsync(task, worker)
            .whenComplete((done, error) -> logFailure(error, "Armure non enregistrée"));
    }

    private void logFailure(@Nullable Throwable error, String message) {
        if (error != null) {
            logger.log(Level.WARNING, message, error);
        }
    }

    /** Toute erreur imprévue (réseau coupé, site en panne, image trop lourde...) devient un message pour le joueur. */
    private CreationException explain(Throwable error) {
        Throwable cause = error;
        while (cause instanceof CompletionException && cause.getCause() != null) {
            cause = cause.getCause();
        }
        if (cause instanceof CreationException refusal) {
            return refusal;
        }
        logger.log(Level.INFO, "Création d'armure échouée : " + Objects.toString(cause));
        return new CreationException("creation-download-failed");
    }

    private static void check(boolean valid, String messageKey) {
        if (!valid) {
            throw new CreationException(messageKey);
        }
    }
}
