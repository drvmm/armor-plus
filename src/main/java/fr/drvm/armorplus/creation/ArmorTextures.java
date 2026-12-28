package fr.drvm.armorplus.creation;

import java.util.EnumSet;
import java.util.Set;
import net.minecraft.world.entity.EquipmentSlot;
import org.jspecify.annotations.Nullable;

/**
 * Les deux textures d'une armure, au format du jeu : 64x32, disposées comme le haut d'un skin.
 *
 * @param outer casque, plastron et bottes ({@code humanoid})
 * @param inner jambières ({@code humanoid_leggings}), ou {@code null} si le créateur n'en a pas fourni
 */
record ArmorTextures(Texture outer, @Nullable Texture inner) {

    private static final int HEIGHT = 32;
    private static final int SKIN_HEIGHT = 64;
    /** Première ligne des bottes et de la ceinture sur les faces des jambes et du corps, qui vont de 20 à 31. */
    private static final int BOOTS_TOP = 26;
    private static final int BELT_TOP = 27;
    /** Sur un skin, la seconde couche du corps et des membres se trouve 16 pixels sous la première. */
    private static final int OVERLAY = 16;

    /**
     * @param main     texture d'armure (64x32) ou skin de joueur (64x64), converti automatiquement
     * @param leggings texture de jambières (64x32), facultative
     * @throws CreationException si les formats ne vont pas ensemble ou si rien n'est dessiné
     */
    static ArmorTextures of(Texture main, @Nullable Texture leggings) {
        if (leggings != null && (leggings.height != HEIGHT || main.height != HEIGHT)) {
            throw new CreationException("creation-invalid-leggings");
        }
        ArmorTextures textures = main.height == SKIN_HEIGHT ? fromSkin(main) : new ArmorTextures(main, leggings);
        if (textures.slots().isEmpty()) {
            throw new CreationException("creation-empty-image");
        }
        return textures;
    }

    /** Emplacements réellement dessinés. Les autres garderont la vraie armure du joueur. */
    Set<EquipmentSlot> slots() {
        Set<EquipmentSlot> slots = EnumSet.noneOf(EquipmentSlot.class);
        if (!outer.isEmpty(0, 0, 64, 16)) {
            slots.add(EquipmentSlot.HEAD);
        }
        if (!outer.isEmpty(16, 16, 40, 16)) {
            slots.add(EquipmentSlot.CHEST);
        }
        if (inner != null && !inner.isEmpty(0, 16, 40, 16)) {
            slots.add(EquipmentSlot.LEGS);
        }
        if (!outer.isEmpty(0, 16, 16, 16)) {
            slots.add(EquipmentSlot.FEET);
        }
        return slots;
    }

    private static ArmorTextures fromSkin(Texture skin) {
        Texture outer = new Texture(HEIGHT, skin.scale);
        Texture inner = new Texture(HEIGHT, skin.scale);
        outer.draw(skin, 0, 0, 64, 16, 0, 0);
        // Sur un skin à bras fins, les deux dernières colonnes du bras sont inutilisées.
        boolean slim = skin.isEmpty(54, 20, 2, 12);
        for (int overlay = 0; overlay <= OVERLAY; overlay += OVERLAY) {
            outer.draw(skin, 16, 16 + overlay, 24, 16, 16, 16);
            if (slim) {
                drawSlimArm(skin, 16 + overlay, outer);
            } else {
                outer.draw(skin, 40, 16 + overlay, 16, 16, 40, 16);
            }
            outer.draw(skin, 8, 16 + overlay, 4, 4, 8, 16);
            outer.draw(skin, 0, BOOTS_TOP + overlay, 16, 32 - BOOTS_TOP, 0, BOOTS_TOP);
            inner.draw(skin, 0, 16 + overlay, 16, 16, 0, 16);
            inner.draw(skin, 16, BELT_TOP + overlay, 24, 32 - BELT_TOP, 16, BELT_TOP);
        }
        return new ArmorTextures(outer, inner);
    }

    /** L'armure a toujours des bras larges : les faces de 3 pixels sont élargies en répétant leur dernière colonne. */
    private static void drawSlimArm(Texture skin, int y, Texture target) {
        widen(skin, 44, y, 4, target, 44, 16);
        widen(skin, 47, y, 4, target, 48, 16);
        target.draw(skin, 40, y + 4, 4, 12, 40, 20);
        widen(skin, 44, y + 4, 12, target, 44, 20);
        target.draw(skin, 47, y + 4, 4, 12, 48, 20);
        widen(skin, 51, y + 4, 12, target, 52, 20);
    }

    private static void widen(Texture skin, int sourceX, int sourceY, int height, Texture target, int x, int y) {
        target.draw(skin, sourceX, sourceY, 3, height, x, y);
        target.draw(skin, sourceX + 2, sourceY, 1, height, x + 3, y);
    }
}
