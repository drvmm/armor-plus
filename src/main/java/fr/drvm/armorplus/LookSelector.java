package fr.drvm.armorplus;

import fr.drvm.armorplus.api.ArmorLooks;
import fr.drvm.armorplus.look.ArmorLook;
import fr.drvm.armorplus.pack.PackSender;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

/**
 * Changements demandés par un joueur pour lui-même, par commande ou par menu : délai minimal, puis réponse dans le chat.
 * Le délai évite qu'un joueur fasse renvoyer son armure en boucle à tous ceux qui le voient.
 */
final class LookSelector {

    private final LookService service;
    private final PackSender packs;
    private final Map<UUID, Long> lastChange = new HashMap<>();
    private Settings settings;

    LookSelector(LookService service, PackSender packs, Settings settings) {
        this.service = service;
        this.packs = packs;
        this.settings = settings;
    }

    void setSettings(Settings settings) {
        this.settings = settings;
    }

    /** Tenues que ce joueur a le droit de choisir lui-même : celles du serveur et ses propres armures. */
    List<ArmorLook> choices(Player player) {
        return service.availableLooks(player).stream().filter(look -> Permissions.canChoose(player, look)).toList();
    }

    void toggle(Player player) {
        if (service.current(player).isPresent()) {
            reset(player);
        } else {
            select(player, ArmorLooks.HIDDEN);
        }
    }

    void select(Player player, String lookId) {
        ArmorLook look = service.find(player, lookId);
        if (look == null) {
            settings.messages().send(player, "unknown-look");
        } else if (!Permissions.canChoose(player, look)) {
            settings.messages().send(player, look == ArmorLook.HIDDEN ? "no-permission" : "look-restricted");
        } else if (tryStart(player)) {
            service.apply(player, lookId);
            settings.messages().send(player, look == ArmorLook.HIDDEN ? "armor-hidden" : "look-applied",
                Placeholder.component("look", look.name()));
            if (!packs.hasLoaded(player, look.packRevision())) {
                settings.messages().send(player, "creation-pack-sent");
                packs.sendAgain(player);
            }
        }
    }

    void reset(Player player) {
        if (tryStart(player)) {
            service.reset(player);
            settings.messages().send(player, "armor-shown");
        }
    }

    void forget(Player player) {
        lastChange.remove(player.getUniqueId());
    }

    private boolean tryStart(Player player) {
        long now = System.nanoTime();
        Long last = lastChange.get(player.getUniqueId());
        if (last != null && now - last < settings.cooldown().toNanos()) {
            settings.messages().send(player, "too-fast");
            return false;
        }
        lastChange.put(player.getUniqueId(), now);
        return true;
    }
}
