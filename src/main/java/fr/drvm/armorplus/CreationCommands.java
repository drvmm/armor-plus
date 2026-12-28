package fr.drvm.armorplus;

import fr.drvm.armorplus.creation.Creation;
import fr.drvm.armorplus.creation.CreationException;
import fr.drvm.armorplus.creation.CreationService;
import fr.drvm.armorplus.creation.CreationSettings;
import fr.drvm.armorplus.pack.PackSender;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * Actions de {@code /armor} sur les armures dessinées par les joueurs, et messages qui les accompagnent. La permission de
 * chaque action est déjà vérifiée par {@link ArmorCommand}.
 */
final class CreationCommands {

    private static final int MAX_LISTED = 10;

    private final ArmorPlusPlugin plugin;
    private final CreationService creations;
    private final PackSender packs;

    CreationCommands(ArmorPlusPlugin plugin, CreationService creations, PackSender packs) {
        this.plugin = plugin;
        this.creations = creations;
        this.packs = packs;
    }

    /** {@code /armor create <lien> [nom] [lien des jambières]} ; le nom peut être omis même avec deux liens. */
    void create(Player player, String[] args) {
        boolean nameOmitted = args.length == 3 && args[2].contains("://");
        if (args.length < 2 || args.length > 4) {
            messages().send(player, "creation-help");
            return;
        }
        String name = args.length > 2 && !nameOmitted ? args[2] : null;
        String leggingsLink = nameOmitted ? args[2] : args.length == 4 ? args[3] : null;
        var author = new CreationService.Author(
            player.getUniqueId(), player.getName(), player.hasPermission(Permissions.MODERATE));
        try {
            creations.create(author, args[1], name, leggingsLink, plugin.settings().looks()::containsKey)
                .whenComplete((creation, error) -> {
                    if (creation != null) {
                        onCreated(player, creation);
                    } else {
                        sendRefusal(player, error);
                    }
                });
            messages().send(player, "creation-downloading");
        } catch (CreationException refusal) {
            sendRefusal(player, refusal);
        }
    }

    /** L'auteur peut supprimer ses armures ; un modérateur, toutes. */
    void delete(CommandSender sender, String[] args) {
        Stream<Creation> found = args.length == 2 ? matching(args[1]) : Stream.empty();
        if (!sender.hasPermission(Permissions.MODERATE)) {
            found = found.filter(creation -> sender instanceof Player player
                && player.getUniqueId().equals(creation.authorId()));
        }
        Creation creation = onlyOne(sender, found.toList());
        if (creation != null) {
            remove(creation);
            messages().send(sender, "creation-deleted", describe(creation));
        }
    }

    void approve(CommandSender sender, String[] args) {
        Creation creation = findPending(sender, args);
        if (creation != null) {
            creations.approve(creation.id());
            messages().send(sender, "creation-approved", describe(creation));
        }
    }

    void reject(CommandSender sender, String[] args) {
        Creation creation = findPending(sender, args);
        if (creation == null) {
            return;
        }
        remove(creation);
        messages().send(sender, "creation-deleted", describe(creation));
        Player author = Bukkit.getPlayer(creation.authorId());
        if (author != null && author != sender) {
            messages().send(author, "creation-rejected", describe(creation));
        }
    }

    void listPending(CommandSender sender) {
        List<Creation> pending = creations.pending();
        messages().send(sender, "creations-pending", Placeholder.unparsed("count", "" + pending.size()));
        pending.stream().limit(MAX_LISTED).forEach(creation -> askApproval(sender, creation));
    }

    void sendPack(Player player) {
        messages().send(player, "creation-pack-sent");
        packs.sendAgain(player);
    }

    /** Prévient un modérateur qui se connecte que des armures attendent son avis. */
    void remindPending(Player player) {
        int count = creations.pending().size();
        if (count > 0 && player.hasPermission(Permissions.MODERATE)) {
            messages().send(player, "creations-pending", Placeholder.unparsed("count", "" + count));
        }
    }

    /** Envoie le pack à l'auteur, et propose aux autres de le charger. */
    void announce(Creation creation) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getUniqueId().equals(creation.authorId())) {
                messages().send(player, "creation-published", describe(creation));
                packs.send(player);
            } else {
                messages().send(player, "creation-new", describe(creation));
            }
        }
    }

    /** Noms proposés pour {@code delete}, {@code approve} et {@code reject}. */
    Stream<String> suggest(CommandSender sender, String action) {
        boolean moderator = sender.hasPermission(Permissions.MODERATE);
        return switch (action) {
            case "delete" -> moderator ? creations.ids()
                : sender instanceof Player player ? creations.ownedBy(player.getUniqueId()).map(Creation::name)
                : Stream.empty();
            case "approve", "reject" -> moderator ? creations.pending().stream().map(Creation::id) : Stream.empty();
            default -> Stream.empty();
        };
    }

    private void onCreated(Player author, Creation creation) {
        sendPreview(author, creation);
        if (creation.published()) {
            return; // Le message suit dès que le pack est prêt.
        }
        messages().send(author, "creation-submitted", describe(creation));
        askApproval(Bukkit.getConsoleSender(), creation);
        Bukkit.getOnlinePlayers().stream()
            .filter(player -> player.hasPermission(Permissions.MODERATE))
            .forEach(moderator -> askApproval(moderator, creation));
    }

    private void askApproval(CommandSender moderator, Creation creation) {
        messages().send(moderator, "creation-to-review",
            describe(creation), Placeholder.parsed("code", creations.reviewCode(creation.id())));
        if (moderator instanceof Player player) {
            sendPreview(player, creation);
        }
    }

    private void sendPreview(Player player, Creation creation) {
        String path = creations.previewPath(creation.id());
        String url = path == null ? null : packs.urlFor(player, path);
        if (url != null) {
            messages().send(player, "creation-preview", Placeholder.parsed("url", url));
        }
    }

    private void remove(Creation creation) {
        creations.delete(creation.id());
        plugin.refreshCatalog();
    }

    /** {@code <nom> [code]} : le code, ajouté par les boutons, refuse une image remplacée depuis l'envoi du message. */
    private @Nullable Creation findPending(CommandSender sender, String[] args) {
        Stream<Creation> found = args.length == 2 || args.length == 3 ? matching(args[1]) : Stream.empty();
        Creation creation = onlyOne(sender, found.filter(match -> !match.published()).toList());
        if (creation == null) {
            return null;
        }
        if (args.length == 3 && !args[2].equals(creations.reviewCode(creation.id()))) {
            messages().send(sender, "creation-replaced");
            return null;
        }
        return creation;
    }

    private Stream<Creation> matching(String typed) {
        return creations.matching(typed.toLowerCase(Locale.ROOT)).stream();
    }

    /** Plusieurs joueurs peuvent donner le même nom à leur armure : dans le doute, on demande de préciser. */
    private @Nullable Creation onlyOne(CommandSender sender, List<Creation> found) {
        if (found.size() == 1) {
            return found.getFirst();
        }
        messages().send(sender, found.isEmpty() ? "creation-not-found" : "creation-ambiguous",
            Placeholder.unparsed("choices", found.stream().map(Creation::id).collect(Collectors.joining(", "))));
        return null;
    }

    private void sendRefusal(Player player, Throwable error) {
        Throwable cause = error instanceof CreationException || error.getCause() == null ? error : error.getCause();
        String key = cause instanceof CreationException refusal
            ? refusal.messageKey() : "creation-download-failed";
        CreationSettings settings = plugin.settings().creations();
        messages().send(player, key,
            Placeholder.unparsed("sites", settings.hosts().stream().sorted().collect(Collectors.joining(", "))),
            Placeholder.unparsed("maximum", "" + settings.maxPerPlayer()));
    }

    /** {@code <id>} peut servir dans un clic : il ne contient que des lettres, chiffres, _, - et un point. */
    private static TagResolver describe(Creation creation) {
        return TagResolver.resolver(
            Placeholder.parsed("id", creation.id()),
            Placeholder.component("name", creation.displayName()),
            Placeholder.unparsed("author", creation.authorName()));
    }

    private Messages messages() {
        return plugin.settings().messages();
    }
}
