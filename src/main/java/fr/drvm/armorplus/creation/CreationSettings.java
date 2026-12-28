package fr.drvm.armorplus.creation;

import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.bukkit.configuration.ConfigurationSection;

/**
 * Section {@code creations} de la configuration.
 *
 * @param moderated     {@code true} si un administrateur doit valider chaque armure avant sa publication
 * @param hosts         seuls sites depuis lesquels le serveur accepte de télécharger une image
 * @param publicAddress adresse du serveur vue par les joueurs, ou vide pour celle avec laquelle ils se connectent
 */
public record CreationSettings(
    boolean enabled, boolean moderated, int maxPerPlayer, int maxTotal, Duration cooldown, Set<String> hosts,
    String publicAddress) {

    private static final Pattern VALID_ADDRESS = Pattern.compile("https?://[A-Za-z0-9.\\-:\\[\\]]+(/[A-Za-z0-9._\\-]+)*");

    public static CreationSettings parse(ConfigurationSection section, Consumer<String> warnings) {
        String address = section.getString("public-address", "").strip();
        if (!address.isEmpty() && !VALID_ADDRESS.matcher(address).matches()) {
            warnings.accept("creations.public-address ignorée, attendu http://adresse:port : " + address);
            address = "";
        }
        return new CreationSettings(
            section.getBoolean("enabled"), section.getBoolean("moderation"),
            section.getInt("max-per-player"), section.getInt("max-total"),
            Duration.ofSeconds(Math.max(0, section.getLong("cooldown"))),
            section.getStringList("sites").stream().map(host -> host.strip().toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet()),
            address);
    }
}
