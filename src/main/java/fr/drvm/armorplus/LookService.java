package fr.drvm.armorplus;

import fr.drvm.armorplus.api.ArmorLooks;
import fr.drvm.armorplus.creation.Creation;
import fr.drvm.armorplus.look.ArmorLook;
import fr.drvm.armorplus.packet.ArmorBroadcaster;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.Nullable;

/**
 * Tenue choisie par chaque joueur. Le choix est enregistré dans les données du joueur ; la tenue <em>active</em> en
 * découle, à condition qu'elle existe encore et que le joueur y ait toujours droit (voir {@link #sync}).
 */
final class LookService implements ArmorLooks {

    private final NamespacedKey choiceKey;
    private final NamespacedKey historyKey;
    private final Map<Integer, ArmorLook> activeLooks;
    private final ArmorBroadcaster broadcaster;
    private Map<String, ArmorLook> catalog = Map.of();

    LookService(
        NamespacedKey choiceKey, NamespacedKey historyKey, Map<Integer, ArmorLook> activeLooks,
        ArmorBroadcaster broadcaster) {
        this.choiceKey = choiceKey;
        this.historyKey = historyKey;
        this.activeLooks = activeLooks;
        this.broadcaster = broadcaster;
    }

    /** Remplace les tenues disponibles et met à jour les joueurs connectés. */
    void setCatalog(Map<String, ArmorLook> catalog) {
        this.catalog = catalog;
        Bukkit.getOnlinePlayers().forEach(this::sync);
    }

    void join(Player player) {
        broadcaster.connect(player);
        sync(player);
    }

    void quit(Player player) {
        activeLooks.remove(player.getEntityId());
    }

    /** Rend à tous leur vraie armure, sans oublier leur choix. */
    void shutdown() {
        activeLooks.clear();
        for (Player player : Bukkit.getOnlinePlayers()) {
            broadcaster.resend(player);
        }
        Bukkit.getOnlinePlayers().forEach(broadcaster::disconnect);
    }

    /** Aligne la tenue active sur le choix enregistré et les droits actuels. Ne coûte rien si rien n'a changé. */
    void sync(Player player) {
        String choice = player.getPersistentDataContainer().get(choiceKey, PersistentDataType.STRING);
        ArmorLook look = choice == null ? null : find(player, choice);
        if (look != null && !look.isAllowedFor(player)) {
            look = null;
        }
        ArmorLook previous = look == null
            ? activeLooks.remove(player.getEntityId()) : activeLooks.put(player.getEntityId(), look);
        if (look != previous) {
            broadcaster.resend(player);
        }
    }

    /** Le client affiche de lui-même l'armure qu'il vient d'enfiler : on lui renvoie la version déguisée. */
    void resendIfDisguised(Player player, EquipmentSlot slot) {
        if (player.isOnline() && activeLooks.containsKey(player.getEntityId())) {
            broadcaster.resendToOwner(player, slot);
        }
    }

    /** @param name identifiant d'une tenue, ou simple nom d'une armure créée par ce joueur */
    @Nullable ArmorLook find(Player player, String name) {
        ArmorLook look = catalog.get(name);
        return look != null ? look : catalog.get(Creation.idOf(name, player.getUniqueId()));
    }

    List<ArmorLook> availableLooks(Player player) {
        return catalog.values().stream().filter(look -> look.isAllowedFor(player)).toList();
    }

    /** Dernières tenues portées qui existent encore, de la plus récente à la plus ancienne. */
    List<ArmorLook> history(Player player) {
        return wornIds(player).stream().map(catalog::get).filter(Objects::nonNull).toList();
    }

    private List<String> wornIds(Player player) {
        return player.getPersistentDataContainer()
            .getOrDefault(historyKey, PersistentDataType.LIST.strings(), List.of());
    }

    @Override
    public Optional<String> current(Player player) {
        return Optional.ofNullable(activeLooks.get(player.getEntityId())).map(ArmorLook::id);
    }

    @Override
    public List<String> available(Player player) {
        return availableLooks(player).stream().map(ArmorLook::id).toList();
    }

    @Override
    public Result apply(Player player, String lookId) {
        requireMainThread();
        ArmorLook look = find(player, lookId);
        if (look == null) {
            return Result.UNKNOWN_LOOK;
        }
        if (!look.isAllowedFor(player)) {
            return Result.FORBIDDEN;
        }
        player.getPersistentDataContainer().set(choiceKey, PersistentDataType.STRING, look.id());
        if (look != ArmorLook.HIDDEN) {
            player.getPersistentDataContainer().set(historyKey, PersistentDataType.LIST.strings(),
                WornHistory.add(wornIds(player), look.id()));
        }
        sync(player);
        return Result.APPLIED;
    }

    @Override
    public void reset(Player player) {
        requireMainThread();
        player.getPersistentDataContainer().remove(choiceKey);
        sync(player);
    }

    private static void requireMainThread() {
        if (!Bukkit.isPrimaryThread()) {
            throw new IllegalStateException("ArmorLooks doit être appelé depuis le thread principal");
        }
    }
}
