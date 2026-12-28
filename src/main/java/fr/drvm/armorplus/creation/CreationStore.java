package fr.drvm.armorplus.creation;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

/** Armures enregistrées sur disque : un dossier par armure, avec une fiche et une ou deux textures. */
final class CreationStore {

    private static final String SHEET = "creation.yml";
    private static final String OUTER = "humanoid.png";
    private static final String INNER = "humanoid_leggings.png";

    private final Path root;

    CreationStore(Path root) {
        this.root = root;
    }

    /** Une armure illisible est signalée et ignorée, pas les autres. */
    List<Creation> loadAll(Consumer<String> warnings) throws IOException {
        Files.createDirectories(root);
        List<Creation> creations = new ArrayList<>();
        for (Path folder : folders()) {
            try {
                Creation creation = load(folder);
                renameIfNeeded(folder, creation);
                creations.add(creation);
            } catch (IOException | InvalidConfigurationException | IllegalArgumentException | CreationException e) {
                warnings.accept("Armure « " + folder.getFileName() + " » ignorée : " + e.getMessage());
            }
        }
        return creations;
    }

    /** Liste complète avant tout renommage : parcourir un dossier qu'on modifie peut répéter ou sauter une entrée. */
    private List<Path> folders() throws IOException {
        List<Path> folders = new ArrayList<>();
        try (DirectoryStream<Path> found = Files.newDirectoryStream(root, Files::isDirectory)) {
            found.forEach(folders::add);
        }
        return folders;
    }

    private static Creation load(Path folder) throws IOException, InvalidConfigurationException {
        YamlConfiguration sheet = new YamlConfiguration();
        sheet.loadFromString(Files.readString(folder.resolve(SHEET)));
        String name = Creation.checkName(sheet.getString("name", ""));
        Texture outer = PngReader.read(Files.readAllBytes(folder.resolve(OUTER)));
        Path inner = folder.resolve(INNER);
        return new Creation(name, UUID.fromString(sheet.getString("author.uuid", "")),
            sheet.getString("author.name", "?"), sheet.getBoolean("published"),
            ArmorTextures.of(outer, Files.exists(inner) ? PngReader.read(Files.readAllBytes(inner)) : null));
    }

    /** Jusqu'à la version 3.0, les noms étaient uniques sur le serveur et le dossier ne précisait pas l'auteur. */
    private void renameIfNeeded(Path folder, Creation creation) throws IOException {
        String current = folder.getFileName().toString();
        if (current.equals(creation.id())) {
            return;
        }
        if (!current.equals(creation.name().toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("le dossier devrait s'appeler " + creation.id());
        }
        Files.move(folder, root.resolve(creation.id()));
    }

    /** La fiche est écrite en dernier et d'un seul coup : un arrêt brutal ne laisse jamais d'armure à moitié valide. */
    void save(Creation creation) throws IOException {
        Path folder = root.resolve(creation.id());
        Files.createDirectories(folder);
        Files.write(folder.resolve(OUTER), creation.textures().outer().toPng());
        if (creation.textures().inner() != null) {
            Files.write(folder.resolve(INNER), creation.textures().inner().toPng());
        }
        YamlConfiguration sheet = new YamlConfiguration();
        sheet.set("name", creation.name());
        sheet.set("author.uuid", creation.authorId().toString());
        sheet.set("author.name", creation.authorName());
        sheet.set("published", creation.published());
        Path draft = folder.resolve(SHEET + ".tmp");
        Files.writeString(draft, sheet.saveToString());
        Files.move(draft, folder.resolve(SHEET), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    void delete(String id) throws IOException {
        Path folder = root.resolve(id);
        for (String file : List.of(SHEET, SHEET + ".tmp", OUTER, INNER)) {
            Files.deleteIfExists(folder.resolve(file));
        }
        try {
            Files.delete(folder);
        } catch (NoSuchFileException e) {
            // Déjà supprimée à la main.
        }
    }
}
