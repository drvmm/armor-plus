package fr.drvm.armorplus.look;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import org.junit.jupiter.api.Test;

class ItemDisguiserTest {

    private static final HolderLookup.Provider REGISTRIES = MinecraftRegistries.ALL;
    private static final PieceLook RED = new PieceLook(
        PieceLook.modelKey(Identifier.withDefaultNamespace("leather")), null, new DyedItemColor(0xA01818), false);

    private final ItemDisguiser disguiser = new ItemDisguiser(REGISTRIES);

    @Test
    void disguiseChangesTheCopyOnly() {
        ItemStack real = trimmedChestplate();
        ItemStack before = real.copy();

        ItemStack seen = disguiser.forViewer(real, RED);

        assertTrue(ItemStack.matches(before, real));
        assertEquals(RED.model(), seen.get(DataComponents.EQUIPPABLE).assetId().orElseThrow());
        assertEquals(RED.color(), seen.get(DataComponents.DYED_COLOR));
        assertFalse(seen.has(DataComponents.TRIM));
        assertFalse(seen.has(DataComponents.CUSTOM_DATA), "la note n'est destinée qu'au porteur");
    }

    @Test
    void ownerCopyIsReversible() {
        ItemStack plain = new ItemStack(Items.IRON_BOOTS);
        ItemStack tagged = trimmedChestplate();
        CustomData.update(DataComponents.CUSTOM_DATA, tagged, tag -> tag.putString("autre_plugin", "x"));
        ItemStack withoutTrim = trimmedChestplate();
        withoutTrim.remove(DataComponents.TRIM);

        for (ItemStack real : new ItemStack[] {plain, tagged, withoutTrim}) {
            for (PieceLook look : new PieceLook[] {RED, PieceLook.HIDDEN}) {
                ItemStack seen = disguiser.forOwner(real, look);
                assertFalse(ItemStack.matches(real, seen));
                assertTrue(ItemStack.matches(real, disguiser.restore(seen)));
            }
        }
    }

    @Test
    void forgedNoteCannotAddOtherComponents() {
        ItemStack forged = new ItemStack(Items.IRON_BOOTS);
        CompoundTag note = new CompoundTag();
        note.putInt("minecraft:max_stack_size", 99);
        CustomData.update(DataComponents.CUSTOM_DATA, forged, tag -> tag.put("armorplus:original", note));

        assertTrue(ItemStack.matches(new ItemStack(Items.IRON_BOOTS), disguiser.restore(forged)));
    }

    @Test
    void unreadableNoteFallsBackToDefaultAppearance() {
        ItemStack forged = disguiser.forOwner(new ItemStack(Items.IRON_BOOTS), RED);
        CustomData.update(DataComponents.CUSTOM_DATA, forged, tag -> tag.putString("armorplus:original", "?"));

        assertTrue(ItemStack.matches(new ItemStack(Items.IRON_BOOTS), disguiser.restore(forged)));
    }

    @Test
    void otherItemsAreLeftAlone() {
        for (ItemStack item : new ItemStack[] {
            ItemStack.EMPTY, new ItemStack(Items.ELYTRA), new ItemStack(Items.PLAYER_HEAD),
            new ItemStack(Items.CARVED_PUMPKIN), new ItemStack(Items.DIAMOND_SWORD)}) {
            assertSame(item, disguiser.forOwner(item, PieceLook.HIDDEN));
            assertSame(item, disguiser.restore(item));
        }
        ItemStack boots = new ItemStack(Items.IRON_BOOTS);
        assertSame(boots, disguiser.forViewer(boots, null));
    }

    private static ItemStack trimmedChestplate() {
        ItemStack item = new ItemStack(Items.NETHERITE_CHESTPLATE);
        item.setDamageValue(12);
        item.set(DataComponents.TRIM, new ArmorTrim(
            REGISTRIES.lookupOrThrow(Registries.TRIM_MATERIAL).getOrThrow(TrimMaterials.GOLD),
            REGISTRIES.lookupOrThrow(Registries.TRIM_PATTERN).getOrThrow(TrimPatterns.SILENCE)));
        return item;
    }
}
