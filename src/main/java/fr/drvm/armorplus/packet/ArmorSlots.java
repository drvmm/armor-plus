package fr.drvm.armorplus.packet;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Correspondance entre les emplacements d'armure et leurs numéros dans les paquets. */
final class ArmorSlots {

    static final int PLAYER_MENU_ID = InventoryMenu.CONTAINER_ID;

    /** Dans l'ordre de la fenêtre d'inventaire, où le casque est en premier. */
    static final List<EquipmentSlot> ALL =
        List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    /** Dans l'inventaire du joueur, l'ordre est inversé : 36 pour les bottes, 39 pour le casque. */
    private static final int INVENTORY_HEAD = 39;

    private ArmorSlots() {
    }

    static int toMenu(EquipmentSlot slot) {
        return InventoryMenu.ARMOR_SLOT_START + ALL.indexOf(slot);
    }

    static @Nullable EquipmentSlot fromMenu(int index) {
        return at(index - InventoryMenu.ARMOR_SLOT_START);
    }

    static @Nullable EquipmentSlot fromInventory(int index) {
        return at(INVENTORY_HEAD - index);
    }

    private static @Nullable EquipmentSlot at(int position) {
        return position >= 0 && position < ALL.size() ? ALL.get(position) : null;
    }

    /** {@code true} conserve l'option anti-triche de Paper qui masque les données des objets aux autres joueurs. */
    static ClientboundSetEquipmentPacket equipmentPacket(int entityId, List<Pair<EquipmentSlot, ItemStack>> slots) {
        return new ClientboundSetEquipmentPacket(entityId, slots, true);
    }
}
