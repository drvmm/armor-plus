package fr.drvm.armorplus.pack;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import org.jspecify.annotations.Nullable;

/**
 * Pack de ressources qui contient les armures des joueurs.
 *
 * @param revision numéro croissant : un joueur qui a chargé le pack n connaît les armures ajoutées jusqu'à n
 * @param sha1     empreinte en hexadécimal ; des armures identiques donnent toujours le même fichier, que le client
 *                 garde alors en cache d'une connexion à l'autre
 */
public record ResourcePack(int revision, byte[] zip, String sha1) {

    /** Distinct de {@code armorplus}, qui contient le modèle invisible : aucun nom de joueur ne peut le remplacer. */
    private static final String NAMESPACE = "armorplus_creations";
    private static final String ASSETS = "assets/" + NAMESPACE + "/";
    /** Date fixe, pour que le même contenu donne le même fichier. */
    private static final LocalDateTime ENTRY_DATE = LocalDateTime.of(2000, 1, 1, 0, 0);

    /**
     * Textures d'une armure, au format PNG.
     *
     * @param inner jambières, ou {@code null}
     */
    public record Model(String id, byte[] outer, byte @Nullable [] inner) {
    }

    public static Identifier modelId(String id) {
        return Identifier.fromNamespaceAndPath(NAMESPACE, id);
    }

    /** @param format version de pack attendue par les clients de cette version du jeu */
    public static ResourcePack build(int revision, PackFormat format, List<Model> models) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            String version = "[" + format.major() + "," + format.minor() + "]";
            add(zip, "pack.mcmeta", ("{\"pack\":{\"description\":\"Armures des joueurs\",\"min_format\":" + version
                + ",\"max_format\":" + version + "}}").getBytes(StandardCharsets.UTF_8));
            for (Model model : models) {
                String layer = "[{\"texture\":\"" + modelId(model.id()) + "\"}]";
                String layers = "\"humanoid\":" + layer;
                add(zip, ASSETS + "textures/entity/equipment/humanoid/" + model.id() + ".png", model.outer());
                if (model.inner() != null) {
                    layers += ",\"humanoid_leggings\":" + layer;
                    add(zip, ASSETS + "textures/entity/equipment/humanoid_leggings/" + model.id() + ".png",
                        model.inner());
                }
                add(zip, ASSETS + "equipment/" + model.id() + ".json",
                    ("{\"layers\":{" + layers + "}}").getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new ResourcePack(revision, bytes.toByteArray(), sha1(bytes.toByteArray()));
    }

    private static void add(ZipOutputStream zip, String path, byte[] content) throws IOException {
        ZipEntry entry = new ZipEntry(path);
        entry.setTimeLocal(ENTRY_DATE);
        zip.putNextEntry(entry);
        zip.write(content);
        zip.closeEntry();
    }

    private static String sha1(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
