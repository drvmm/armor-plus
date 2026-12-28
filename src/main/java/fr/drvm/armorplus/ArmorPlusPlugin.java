package fr.drvm.armorplus;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;
import fr.drvm.armorplus.api.ArmorLooks;
import fr.drvm.armorplus.creation.Creation;
import fr.drvm.armorplus.creation.CreationService;
import fr.drvm.armorplus.look.ArmorLook;
import fr.drvm.armorplus.look.ItemDisguiser;
import fr.drvm.armorplus.pack.FileServer;
import fr.drvm.armorplus.pack.PackSender;
import fr.drvm.armorplus.pack.ResourcePack;
import fr.drvm.armorplus.packet.ArmorBroadcaster;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import net.minecraft.SharedConstants;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.PackType;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

/** Assemble les composants du plugin et leur transmet les évènements du serveur. */
public final class ArmorPlusPlugin extends JavaPlugin implements Listener {

    /** Un joueur qui perd l'accès à une tenue réservée (départ d'une cité...) la quitte dans ce délai. */
    private static final long ACCESS_CHECK_TICKS = 20 * 30;

    private Settings settings;
    private LookService service;
    private LookSelector selector;
    private FileServer files;
    private PackSender packs;
    private CreationService creations;
    private CreationCommands creationCommands;

    @Override
    public void onEnable() {
        try {
            settings = Settings.load(this);
        } catch (IOException | InvalidConfigurationException e) {
            getLogger().log(Level.SEVERE, "config.yml illisible, plugin désactivé", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        Map<Integer, ArmorLook> activeLooks = new ConcurrentHashMap<>();
        ItemDisguiser disguiser = new ItemDisguiser(MinecraftServer.getServer().registryAccess());
        ArmorBroadcaster broadcaster = new ArmorBroadcaster(activeLooks, disguiser, getLogger());
        service = new LookService(new NamespacedKey(this, "look"), new NamespacedKey(this, "history"),
            activeLooks, broadcaster);
        files = new FileServer();
        packs = new PackSender(files, broadcaster);
        selector = new LookSelector(service, packs, settings);
        creations = new CreationService(getDataPath().resolve("creations"), files,
            SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES), settings.creations(),
            getServer().getScheduler().getMainThreadExecutor(this), this::onPackReady, getLogger());
        creationCommands = new CreationCommands(this, creations, packs);

        applySettings();
        getServer().getOnlinePlayers().forEach(service::join);
        try {
            creations.load();
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Armures des joueurs illisibles", e);
        }

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(packs, this);
        getServer().getPluginManager().registerEvents(new LookMenu.ClickListener(this), this);
        getServer().getServicesManager().register(ArmorLooks.class, service, this, ServicePriority.Normal);
        getServer().getScheduler().runTaskTimer(this,
            () -> getServer().getOnlinePlayers().forEach(service::sync), ACCESS_CHECK_TICKS, ACCESS_CHECK_TICKS);
        getCommand("armor").setExecutor(new ArmorCommand(this, service, selector, creationCommands));
    }

    @Override
    public void onDisable() {
        if (service != null) {
            files.stop();
            creations.close();
            service.shutdown();
        }
    }

    Settings settings() {
        return settings;
    }

    /** Armures dessinées par ce joueur, y compris celles qui attendent une validation. */
    List<Creation> creationsOf(Player player) {
        return creations.ownedBy(player.getUniqueId()).toList();
    }

    /** Relit {@code config.yml}. En cas d'erreur, l'ancienne configuration reste en place. */
    boolean reloadSettings() {
        try {
            settings = Settings.load(this);
        } catch (IOException | InvalidConfigurationException e) {
            getLogger().log(Level.SEVERE, "config.yml illisible, ancienne configuration conservée", e);
            return false;
        }
        applySettings();
        return true;
    }

    private void applySettings() {
        selector.setSettings(settings);
        creations.setSettings(settings.creations());
        packs.configure(settings.messages().get("creation-pack-prompt"), settings.creations().publicAddress());
        if (settings.creationsEnabled()) {
            files.start();
        } else {
            files.stop();
        }
        refreshCatalog();
        getServer().getOnlinePlayers().forEach(this::sendPack);
    }

    /** Réunit les tenues de la configuration et celles des joueurs. À nom égal, la configuration l'emporte. */
    void refreshCatalog() {
        Map<String, ArmorLook> catalog = new LinkedHashMap<>(settings.looks());
        if (settings.creationsEnabled()) {
            creations.looks().forEach(catalog::putIfAbsent);
        }
        service.setCatalog(catalog);
    }

    private void onPackReady(ResourcePack pack, List<Creation> added) {
        packs.setPack(pack);
        refreshCatalog();
        if (!settings.creationsEnabled()) {
            return;
        }
        // Des joueurs ont pu se connecter pendant la préparation du tout premier pack. Pour les suivants, on n'impose
        // pas un rechargement des textures en pleine partie : chacun est invité à le demander.
        if (pack.revision() == 1) {
            getServer().getOnlinePlayers().forEach(this::sendPack);
        }
        added.forEach(creationCommands::announce);
    }

    private void sendPack(Player player) {
        if (settings.creationsEnabled() && !creations.looks().isEmpty()) {
            packs.send(player);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        service.join(event.getPlayer());
        sendPack(event.getPlayer());
        if (settings.creationsEnabled()) {
            creationCommands.remindPending(event.getPlayer());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        service.quit(event.getPlayer());
        selector.forget(event.getPlayer());
    }

    @EventHandler
    public void onArmorChange(PlayerArmorChangeEvent event) {
        Player player = event.getPlayer();
        if (service.current(player).isPresent()) {
            getServer().getScheduler().runTask(this, () -> service.resendIfDisguised(player, event.getSlot()));
        }
    }
}
