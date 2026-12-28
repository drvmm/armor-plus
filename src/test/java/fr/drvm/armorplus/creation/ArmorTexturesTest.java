package fr.drvm.armorplus.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import net.minecraft.world.entity.EquipmentSlot;
import org.junit.jupiter.api.Test;

class ArmorTexturesTest {

    private static final int RED = 0xFFFF0000;

    @Test
    void onlyDrawnPiecesReplaceArmor() {
        assertEquals(Set.of(EquipmentSlot.HEAD), slots(texture(32, new int[] {0, 0, 32, 16}), null));
        assertEquals(Set.of(EquipmentSlot.CHEST), slots(texture(32, new int[] {16, 16, 40, 16}), null));
        assertEquals(Set.of(EquipmentSlot.FEET), slots(texture(32, new int[] {0, 16, 16, 16}), null));
        assertEquals(Set.of(EquipmentSlot.HEAD, EquipmentSlot.LEGS),
            slots(texture(32, new int[] {0, 0, 32, 16}), texture(32, new int[] {0, 16, 16, 16})));
    }

    @Test
    void refusesEmptyImageAndMismatchedPair() {
        assertRefused("creation-empty-image", texture(32), null);
        assertRefused("creation-empty-image", texture(64), null);
        assertRefused("creation-invalid-leggings", texture(64, new int[] {0, 0, 64, 64}), texture(32));
        assertRefused("creation-invalid-leggings", texture(32, new int[] {0, 0, 64, 32}), texture(64));
    }

    @Test
    void convertsFullSkinToFourPieces() {
        ArmorTextures armor = ArmorTextures.of(texture(64, new int[] {0, 0, 64, 64}), null);
        assertEquals(Set.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET),
            armor.slots());
        // Les bottes ne montent pas au-dessus de la cheville : le reste de la jambe appartient aux jambières.
        assertEquals(0, armor.outer().pixel(0, 21));
        assertEquals(RED, armor.outer().pixel(0, 31));
        assertEquals(RED, armor.inner().pixel(0, 21));
    }

    @Test
    void usesSkinOverlay() {
        // Seconde couche du corps, sur la face avant.
        ArmorTextures armor = ArmorTextures.of(texture(64, new int[] {20, 36, 8, 12}), null);
        assertTrue(armor.slots().contains(EquipmentSlot.CHEST));
        assertEquals(RED, armor.outer().pixel(20, 20));
    }

    @Test
    void widensSlimArms() {
        // Bras fin : faces avant (44, 3 de large) et arrière (51, 3 de large), rien dans les colonnes 54 et 55.
        ArmorTextures armor = ArmorTextures.of(texture(64, new int[] {40, 20, 14, 12}), null);
        for (int x = 40; x < 56; x++) {
            assertEquals(RED, armor.outer().pixel(x, 25), "colonne " + x);
        }
    }

    @Test
    void previewIsReadableAndNotEmpty() {
        ArmorTextures armor = ArmorTextures.of(texture(64, new int[] {0, 0, 64, 64}), null);
        assertTrue(Preview.draw(armor).length > 100);
    }

    /** Les images proposées dans le README doivent rester acceptées telles quelles. */
    @Test
    void readmeImagesAreAccepted() throws IOException {
        Set<EquipmentSlot> withoutLeggings = Set.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.FEET);
        assertEquals(withoutLeggings, slots(readmeImage("golem"), null));
        assertEquals(withoutLeggings, slots(readmeImage("armure"), null));
        assertEquals(Set.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET),
            slots(readmeImage("armure"), readmeImage("jambieres")));
    }

    private static Texture readmeImage(String name) throws IOException {
        return PngReader.read(Files.readAllBytes(Path.of("docs/modeles", name + ".png")));
    }

    private static Set<EquipmentSlot> slots(Texture main, Texture leggings) {
        return ArmorTextures.of(main, leggings).slots();
    }

    private static Texture texture(int height, int[]... rectangles) {
        return PngReader.read(Images.png(64, height, rectangles));
    }

    private static void assertRefused(String key, Texture main, Texture leggings) {
        assertEquals(key,
            assertThrows(CreationException.class, () -> ArmorTextures.of(main, leggings)).messageKey());
    }
}
