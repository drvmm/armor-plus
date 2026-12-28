package fr.drvm.armorplus.packet;

import com.mojang.datafixers.util.Pair;
import fr.drvm.armorplus.look.ArmorLook;
import fr.drvm.armorplus.look.ItemDisguiser;
import io.netty.channel.ChannelPipeline;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

/**
 * Branche {@link ArmorPacketHandler} sur les connexions et renvoie les armures aux clients quand leur apparence change.
 * On envoie toujours la vraie armure : c'est le handler de chaque connexion qui la déguise au passage.
 */
public final class ArmorBroadcaster {

    private static final String HANDLER_NAME = "armorplus";
    private static final String MINECRAFT_HANDLER = "packet_handler";

    private final Map<Integer, ArmorLook> activeLooks;
    private final ItemDisguiser disguiser;
    private final Logger logger;

    /** @param activeLooks tenues par identifiant d'entité ; lue par les threads réseau, elle doit être concurrente */
    public ArmorBroadcaster(Map<Integer, ArmorLook> activeLooks, ItemDisguiser disguiser, Logger logger) {
        this.activeLooks = activeLooks;
        this.disguiser = disguiser;
        this.logger = logger;
    }

    public void connect(Player player) {
        disconnect(player);
        pipeline(player).addBefore(MINECRAFT_HANDLER, HANDLER_NAME,
            new ArmorPacketHandler(player.getEntityId(), activeLooks, disguiser, logger));
    }

    public void disconnect(Player player) {
        ChannelPipeline pipeline = pipeline(player);
        if (pipeline.get(HANDLER_NAME) != null) {
            pipeline.remove(HANDLER_NAME);
        }
    }

    /** Révision du pack de ressources chargée par ce joueur, 0 s'il n'en a aucune. */
    public int loadedPack(Player player) {
        return pipeline(player).get(HANDLER_NAME) instanceof ArmorPacketHandler handler ? handler.loadedPack() : 0;
    }

    /** Montre à ce joueur les tenues que son pack de ressources lui permet désormais de dessiner. */
    public void setLoadedPack(Player viewer, int revision) {
        if (!(pipeline(viewer).get(HANDLER_NAME) instanceof ArmorPacketHandler handler)) {
            return;
        }
        handler.setLoadedPack(revision);
        for (Player player : viewer.getServer().getOnlinePlayers()) {
            ArmorLook look = activeLooks.get(player.getEntityId());
            if (look == null || look.packRevision() == 0) {
                continue;
            }
            if (player.equals(viewer)) {
                ArmorSlots.ALL.forEach(slot -> sendToOwner(handle(viewer), slot));
            } else if (player.getTrackedBy().contains(viewer)) {
                handle(viewer).connection.send(armorPacket(handle(player)));
            }
        }
    }

    /** Renvoie toute l'armure au joueur et à ceux qui le voient. */
    public void resend(Player player) {
        ServerPlayer handle = handle(player);
        ArmorSlots.ALL.forEach(slot -> sendToOwner(handle, slot));
        ClientboundSetEquipmentPacket packet = armorPacket(handle);
        for (Player viewer : player.getTrackedBy()) {
            handle(viewer).connection.send(packet);
        }
    }

    /** Renvoie une seule pièce au joueur qui la porte. */
    public void resendToOwner(Player player, org.bukkit.inventory.EquipmentSlot slot) {
        sendToOwner(handle(player), CraftEquipmentSlot.getNMS(slot));
    }

    private static ClientboundSetEquipmentPacket armorPacket(ServerPlayer player) {
        List<Pair<EquipmentSlot, ItemStack>> armor = new ArrayList<>(ArmorSlots.ALL.size());
        for (EquipmentSlot slot : ArmorSlots.ALL) {
            armor.add(Pair.of(slot, player.getItemBySlot(slot).copy()));
        }
        return ArmorSlots.equipmentPacket(player.getId(), armor);
    }

    private static void sendToOwner(ServerPlayer player, EquipmentSlot slot) {
        player.connection.send(new ClientboundContainerSetSlotPacket(
            InventoryMenu.CONTAINER_ID, player.inventoryMenu.getStateId(), ArmorSlots.toMenu(slot),
            player.getItemBySlot(slot).copy()));
    }

    private static ChannelPipeline pipeline(Player player) {
        return handle(player).connection.connection.channel.pipeline();
    }

    private static ServerPlayer handle(Player player) {
        return ((CraftPlayer) player).getHandle();
    }
}
