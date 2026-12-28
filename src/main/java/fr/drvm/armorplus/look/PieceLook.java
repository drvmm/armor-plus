package fr.drvm.armorplus.look;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.jspecify.annotations.Nullable;

/**
 * Apparence d'une pièce d'armure.
 *
 * @param model modèle dessiné par le client (du jeu ou d'un pack de ressources)
 * @param trim  ornement, ou {@code null} pour aucun
 * @param color teinture (cuir et modèles teintables), ou {@code null} pour aucune
 * @param glint reflet d'enchantement forcé ou interdit, ou {@code null} pour garder celui de l'objet
 */
public record PieceLook(
    ResourceKey<EquipmentAsset> model, @Nullable ArmorTrim trim, @Nullable DyedItemColor color, @Nullable Boolean glint) {

    /**
     * Pièce invisible : le client ne dessine rien pour un modèle qu'il ne connaît pas. On ne retire pas simplement le
     * modèle, car il dessinerait alors l'icône du casque sur la tête du joueur.
     */
    public static final PieceLook HIDDEN = new PieceLook(
        modelKey(Identifier.fromNamespaceAndPath("armorplus", "hidden")), null, null, null);

    /** Pièce dessinée telle quelle par un modèle de pack de ressources, sans reflet d'enchantement qui la recouvre. */
    public static PieceLook ofModel(Identifier id) {
        return new PieceLook(modelKey(id), null, null, false);
    }

    static ResourceKey<EquipmentAsset> modelKey(Identifier id) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, id);
    }
}
