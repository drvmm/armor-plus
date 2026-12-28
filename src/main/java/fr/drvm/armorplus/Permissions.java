package fr.drvm.armorplus;

import fr.drvm.armorplus.look.ArmorLook;
import org.bukkit.entity.Player;

/** Permissions déclarées dans {@code plugin.yml}. Elles limitent ce qu'un joueur choisit, pas ce qu'un admin lui met. */
final class Permissions {

    /** Cacher et réafficher sa propre armure. */
    static final String HIDE = "armorplus.hide";
    /** Porter une tenue de la configuration ou une armure qu'on a créée. */
    static final String WEAR = "armorplus.wear";
    /** Proposer ses propres armures. */
    static final String CREATE = "armorplus.create";
    /** Valider, refuser et supprimer les armures des autres ; publier les siennes sans attendre. */
    static final String MODERATE = "armorplus.moderate";
    /** Recharger la configuration et changer l'apparence d'un autre joueur. */
    static final String ADMIN = "armorplus.admin";

    private Permissions() {
    }

    static boolean canChoose(Player player, ArmorLook look) {
        return player.hasPermission(look == ArmorLook.HIDDEN ? HIDE : WEAR) && look.isAllowedFor(player);
    }
}
