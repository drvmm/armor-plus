package fr.drvm.armorplus.creation;

import fr.drvm.armorplus.look.ArmorLook;
import fr.drvm.armorplus.look.PieceLook;
import fr.drvm.armorplus.pack.ResourcePack;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.Material;
import org.jspecify.annotations.Nullable;

/**
 * Armure dessinée par un joueur. Immuable.
 *
 * @param name      nom choisi, tel que tapé ; deux joueurs peuvent choisir le même
 * @param published {@code false} tant qu'un administrateur ne l'a pas validée
 */
public record Creation(String name, UUID authorId, String authorName, boolean published, ArmorTextures textures) {

    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_-]{2,24}");

    /** @throws CreationException si le nom contient autre chose que des lettres sans accent, chiffres, _ et - */
    static String checkName(String name) {
        if (!VALID_NAME.matcher(name).matches()) {
            throw new CreationException("creation-invalid-name");
        }
        return name;
    }

    /**
     * Identifiant propre à l'auteur : {@code Golem} devient {@code golem.1a2b3c4d}. Le point, interdit dans les noms,
     * évite toute confusion avec une tenue de la configuration.
     */
    public static String idOf(String name, UUID authorId) {
        return name.toLowerCase(Locale.ROOT) + "." + authorId.toString().substring(0, 8);
    }

    public String id() {
        return idOf(name, authorId);
    }

    public Component displayName() {
        return Component.text(name.replace('_', ' '));
    }

    Creation publish() {
        return new Creation(name, authorId, authorName, true, textures);
    }

    /** Modèle à inclure dans le pack de ressources. */
    ResourcePack.Model toModel() {
        Texture inner = textures.inner();
        return new ResourcePack.Model(id(), textures.outer().toPng(), inner == null ? null : inner.toPng());
    }

    /** @param packRevision premier pack de ressources qui contient cette armure */
    ArmorLook toLook(int packRevision) {
        PieceLook piece = PieceLook.ofModel(ResourcePack.modelId(id()));
        Map<EquipmentSlot, PieceLook> pieces = new EnumMap<>(EquipmentSlot.class);
        textures.slots().forEach(slot -> pieces.put(slot, piece));
        return new ArmorLook(id(), displayName(), Material.PAINTING, false, pieces, authorId, packRevision);
    }

    boolean belongsTo(@Nullable UUID playerId) {
        return authorId.equals(playerId);
    }
}
