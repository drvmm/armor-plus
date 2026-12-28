package fr.drvm.armorplus.api;

import java.util.List;
import java.util.Optional;
import org.bukkit.entity.Player;

/**
 * Point d'entrée pour les autres plugins (cités, boutique, quêtes...).
 *
 * <pre>{@code
 * ArmorLooks looks = Bukkit.getServicesManager().load(ArmorLooks.class);
 * looks.apply(player, "red_city");
 * }</pre>
 *
 * <p>À appeler depuis le thread principal uniquement.
 */
public interface ArmorLooks {

    /** Identifiant de la tenue intégrée qui rend toute l'armure invisible. */
    String HIDDEN = "hidden";

    enum Result { APPLIED, UNKNOWN_LOOK, FORBIDDEN }

    /** Tenue affichée en ce moment, ou vide si le joueur montre sa vraie armure. */
    Optional<String> current(Player player);

    /** Tenues que le joueur a le droit de porter : celles du serveur, dans l'ordre de la configuration, puis les siennes. */
    List<String> available(Player player);

    /** Applique et mémorise une tenue. Une armure de joueur ne va qu'à son auteur : les droits du joueur sont toujours vérifiés. */
    Result apply(Player player, String lookId);

    /** Réaffiche la vraie armure. */
    void reset(Player player);
}
