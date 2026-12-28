package fr.drvm.armorplus.look;

import fr.drvm.armorplus.api.ArmorLooks;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * Tenue complète. Immuable : elle est lue par les threads réseau.
 *
 * @param id           unique ; pour une armure de joueur, {@code <nom>.<début de l'UUID de l'auteur>}
 * @param restricted   {@code true} si la tenue exige la permission {@code armorplus.look.<id>}
 * @param pieces       apparence par emplacement ; un emplacement absent garde la vraie armure
 * @param authorId     joueur qui l'a créée et peut seul la porter, ou {@code null} pour une tenue de la configuration
 * @param packRevision premier pack de ressources du plugin qui contient la tenue, ou 0 si elle n'en dépend pas ; un
 *                     client qui ne l'a pas chargé voit la vraie armure
 */
public record ArmorLook(
    String id, Component name, Material icon, boolean restricted, Map<EquipmentSlot, PieceLook> pieces,
    @Nullable UUID authorId, int packRevision) {

    public static final String PERMISSION_PREFIX = "armorplus.look.";

    public static final ArmorLook HIDDEN = new ArmorLook(
        ArmorLooks.HIDDEN, Component.text("Armure cachée"), Material.GLASS, false, Map.of(
            EquipmentSlot.HEAD, PieceLook.HIDDEN,
            EquipmentSlot.CHEST, PieceLook.HIDDEN,
            EquipmentSlot.LEGS, PieceLook.HIDDEN,
            EquipmentSlot.FEET, PieceLook.HIDDEN), null, 0);

    public ArmorLook {
        pieces = Map.copyOf(pieces);
    }

    public @Nullable PieceLook piece(EquipmentSlot slot) {
        return pieces.get(slot);
    }

    /** Nom à taper dans {@code /armor wear}, sans la partie propre à l'auteur. */
    public String shortName() {
        int end = id.indexOf('.');
        return end < 0 ? id : id.substring(0, end);
    }

    /** Droit de porter la tenue. Une fois portée, elle est visible de tous. */
    public boolean isAllowedFor(Player player) {
        if (authorId != null) {
            return authorId.equals(player.getUniqueId());
        }
        return !restricted || player.hasPermission(PERMISSION_PREFIX + id);
    }
}
