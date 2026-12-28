package fr.drvm.armorplus.pack;

import fr.drvm.armorplus.packet.ArmorBroadcaster;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent.Status;
import org.jspecify.annotations.Nullable;

/**
 * Envoie le pack aux joueurs et retient quelle révision chacun a réellement chargée : tant qu'il n'a pas une armure, il
 * voit la vraie à la place. Toujours utilisé depuis le thread principal.
 */
public final class PackSender implements Listener {

    /** Identifiant fixe : un nouvel envoi remplace l'ancien pack du plugin, sans toucher à ceux du serveur. */
    private static final UUID PACK_ID = UUID.fromString("6f0c0f0e-5f7f-4c3e-9d1f-3f5a7b1c2d4e");
    private static final Pattern VALID_HOST = Pattern.compile("[A-Za-z0-9.-]{1,253}");

    private final FileServer files;
    private final ArmorBroadcaster broadcaster;
    private final Map<UUID, Delivery> deliveries = new HashMap<>();
    private Component prompt = Component.empty();
    private String publicAddress = "";
    private @Nullable ResourcePack pack;

    /** Dernier envoi à un joueur. On attend sa réponse avant d'en refaire un, pour savoir de quel pack elle parle. */
    private static final class Delivery {
        private int sentRevision;
        private boolean waiting;
        /** Un pack plus récent a été demandé pendant l'attente. */
        private boolean outdated;
    }

    public PackSender(FileServer files, ArmorBroadcaster broadcaster) {
        this.files = files;
        this.broadcaster = broadcaster;
    }

    /** @param publicAddress adresse imposée par la configuration, ou vide pour la déduire de chaque connexion */
    public void configure(Component prompt, String publicAddress) {
        this.prompt = prompt;
        this.publicAddress = publicAddress;
    }

    /** Remplace le pack proposé, sans l'envoyer à ceux qui sont déjà connectés. */
    public void setPack(ResourcePack pack) {
        ResourcePack previous = this.pack;
        this.pack = pack;
        files.publish(fileName(pack), "application/zip", pack.zip());
        if (previous != null && !previous.sha1().equals(pack.sha1())) {
            files.unpublish(fileName(previous));
        }
    }

    /** Envoie le pack actuel au joueur, sauf s'il l'a déjà ou s'il est en train de le recevoir. */
    public void send(Player player) {
        Delivery delivery = deliveries.computeIfAbsent(player.getUniqueId(), id -> new Delivery());
        if (pack == null || delivery.sentRevision >= pack.revision()) {
            return;
        }
        if (delivery.waiting) {
            delivery.outdated = true;
        } else {
            deliver(player, delivery, pack);
        }
    }

    /** Envoie le pack même si le joueur l'a refusé ou n'a jamais répondu. */
    public void sendAgain(Player player) {
        if (pack != null && !hasLoaded(player, pack.revision())) {
            deliver(player, deliveries.computeIfAbsent(player.getUniqueId(), id -> new Delivery()), pack);
        }
    }

    public boolean hasLoaded(Player player, int revision) {
        return broadcaster.loadedPack(player) >= revision;
    }

    /** Adresse d'un fichier publié, telle que ce joueur peut l'ouvrir ; {@code null} si elle est inconnue. */
    public @Nullable String urlFor(Player player, String path) {
        if (!publicAddress.isEmpty()) {
            return publicAddress + path;
        }
        InetSocketAddress address = player.getVirtualHost();
        if (address == null) {
            return null;
        }
        // Certains clients ajoutent un point final, ou leurs propres données après un caractère nul.
        String host = address.getHostString().split("\0", 2)[0].replaceFirst("\\.$", "");
        if (host.indexOf(':') >= 0 && address.getAddress() != null) {
            host = "[" + address.getAddress().getHostAddress().split("%", 2)[0] + "]";
        } else if (!VALID_HOST.matcher(host).matches()) {
            return null;
        }
        return "http://" + host + ":" + address.getPort() + path;
    }

    private void deliver(Player player, Delivery delivery, ResourcePack pack) {
        String url = urlFor(player, "/armorplus/" + fileName(pack));
        if (url == null) {
            return;
        }
        delivery.sentRevision = pack.revision();
        delivery.waiting = true;
        delivery.outdated = false;
        player.sendResourcePacks(ResourcePackRequest.resourcePackRequest()
            .packs(ResourcePackInfo.resourcePackInfo(PACK_ID, URI.create(url), pack.sha1()))
            .prompt(prompt).required(false).replace(false).build());
    }

    @EventHandler
    public void onStatus(PlayerResourcePackStatusEvent event) {
        Player player = event.getPlayer();
        Delivery delivery = deliveries.get(player.getUniqueId());
        if (delivery == null || !event.getID().equals(PACK_ID)) {
            return;
        }
        Status status = event.getStatus();
        if (status == Status.ACCEPTED || status == Status.DOWNLOADED) {
            return; // Réponse finale à venir.
        }
        delivery.waiting = false;
        broadcaster.setLoadedPack(player, status == Status.SUCCESSFULLY_LOADED ? delivery.sentRevision : 0);
        // Un téléchargement échoue aussi quand le pack est remplacé juste avant : le nouveau est alors disponible.
        if (delivery.outdated || status == Status.FAILED_DOWNLOAD) {
            send(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        deliveries.remove(event.getPlayer().getUniqueId());
    }

    private static String fileName(ResourcePack pack) {
        return pack.sha1() + ".zip";
    }
}
