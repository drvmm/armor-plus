package fr.drvm.armorplus.packet;

import com.mojang.datafixers.util.Pair;
import fr.drvm.armorplus.look.ArmorLook;
import fr.drvm.armorplus.look.ItemDisguiser;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Déguise les armures dans les paquets d'une connexion. S'exécute sur un thread réseau, pour chaque paquet : tout ce
 * qui n'est pas concerné doit ressortir sans allocation.
 */
final class ArmorPacketHandler extends ChannelDuplexHandler {

    private final int ownEntityId;
    private final Map<Integer, ArmorLook> activeLooks;
    private final ItemDisguiser disguiser;
    private final Logger logger;
    private boolean failureLogged;
    /** Révision du pack de ressources que ce client a chargée. Écrite par le thread principal. */
    private volatile int loadedPack;

    ArmorPacketHandler(int ownEntityId, Map<Integer, ArmorLook> activeLooks, ItemDisguiser disguiser, Logger logger) {
        this.ownEntityId = ownEntityId;
        this.activeLooks = activeLooks;
        this.disguiser = disguiser;
        this.logger = logger;
    }

    int loadedPack() {
        return loadedPack;
    }

    void setLoadedPack(int revision) {
        loadedPack = revision;
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object message, ChannelPromise promise) throws Exception {
        super.write(ctx, activeLooks.isEmpty() ? message : orOriginal(message, this::disguise), promise);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object message) throws Exception {
        super.channelRead(ctx, message instanceof ServerboundSetCreativeModeSlotPacket
            ? orOriginal(message, this::restoreCreativeItem) : message);
    }

    /** Une erreur d'affichage ne doit jamais déconnecter un joueur : le paquet part alors sans déguisement. */
    private Object orOriginal(Object message, UnaryOperator<Object> rewrite) {
        try {
            return rewrite.apply(message);
        } catch (RuntimeException e) {
            if (!failureLogged) {
                failureLogged = true;
                logger.log(Level.WARNING, "Paquet non déguisé (signalé une fois par connexion)", e);
            }
            return message;
        }
    }

    private Object restoreCreativeItem(Object message) {
        ServerboundSetCreativeModeSlotPacket packet = (ServerboundSetCreativeModeSlotPacket) message;
        ItemStack restored = disguiser.restore(packet.itemStack());
        return restored == packet.itemStack()
            ? packet : new ServerboundSetCreativeModeSlotPacket(packet.slotNum(), restored);
    }

    private Object disguise(Object message) {
        if (message instanceof ClientboundBundlePacket bundle) {
            return disguiseBundle(bundle);
        }
        if (message instanceof ClientboundSetEquipmentPacket packet) {
            ArmorLook look = visibleLook(packet.getEntity());
            return look == null ? packet : disguiseEquipment(packet, look);
        }
        if (message instanceof ClientboundContainerSetSlotPacket packet) {
            EquipmentSlot slot = packet.getContainerId() == ArmorSlots.PLAYER_MENU_ID
                ? ArmorSlots.fromMenu(packet.getSlot()) : null;
            ArmorLook look = ownLook(slot);
            return look == null ? packet : new ClientboundContainerSetSlotPacket(
                packet.getContainerId(), packet.getStateId(), packet.getSlot(),
                disguiser.forOwner(packet.getItem(), look.piece(slot)));
        }
        if (message instanceof ClientboundSetPlayerInventoryPacket packet) {
            EquipmentSlot slot = ArmorSlots.fromInventory(packet.slot());
            ArmorLook look = ownLook(slot);
            return look == null ? packet : new ClientboundSetPlayerInventoryPacket(
                packet.slot(), disguiser.forOwner(packet.contents(), look.piece(slot)));
        }
        if (message instanceof ClientboundContainerSetContentPacket packet
            && packet.containerId() == ArmorSlots.PLAYER_MENU_ID) {
            ArmorLook look = visibleLook(ownEntityId);
            return look == null ? packet : disguiseInventory(packet, look);
        }
        return message;
    }

    /** Tenue à montrer à ce client : aucune s'il n'a pas les textures, car il dessinerait une pièce invisible. */
    private @Nullable ArmorLook visibleLook(int entityId) {
        ArmorLook look = activeLooks.get(entityId);
        return look == null || look.packRevision() > loadedPack ? null : look;
    }

    private @Nullable ArmorLook ownLook(@Nullable EquipmentSlot slot) {
        return slot == null ? null : visibleLook(ownEntityId);
    }

    /** À l'apparition d'un joueur, son équipement arrive groupé avec les autres paquets de l'entité. */
    @SuppressWarnings("unchecked")
    private ClientboundBundlePacket disguiseBundle(ClientboundBundlePacket bundle) {
        List<Packet<? super ClientGamePacketListener>> packets = null;
        int index = 0;
        for (Packet<? super ClientGamePacketListener> packet : bundle.subPackets()) {
            Object disguised = disguise(packet);
            if (disguised != packet) {
                if (packets == null) {
                    packets = new ArrayList<>();
                    bundle.subPackets().forEach(packets::add);
                }
                packets.set(index, (Packet<? super ClientGamePacketListener>) disguised);
            }
            index++;
        }
        return packets == null ? bundle : new ClientboundBundlePacket(packets);
    }

    private ClientboundSetEquipmentPacket disguiseEquipment(ClientboundSetEquipmentPacket packet, ArmorLook look) {
        List<Pair<EquipmentSlot, ItemStack>> slots = new ArrayList<>(packet.getSlots().size());
        for (Pair<EquipmentSlot, ItemStack> entry : packet.getSlots()) {
            slots.add(Pair.of(entry.getFirst(),
                disguiser.forViewer(entry.getSecond(), look.piece(entry.getFirst()))));
        }
        return ArmorSlots.equipmentPacket(packet.getEntity(), slots);
    }

    private ClientboundContainerSetContentPacket disguiseInventory(
        ClientboundContainerSetContentPacket packet, ArmorLook look) {
        List<ItemStack> items = new ArrayList<>(packet.items());
        for (EquipmentSlot slot : ArmorSlots.ALL) {
            int index = ArmorSlots.toMenu(slot);
            items.set(index, disguiser.forOwner(items.get(index), look.piece(slot)));
        }
        return new ClientboundContainerSetContentPacket(
            packet.containerId(), packet.stateId(), items, packet.carriedItem());
    }
}
