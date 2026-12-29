package fr.drvm.armorplus;

import java.util.Objects;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.ConfigurationSection;

/** Textes de la section {@code messages}, au format MiniMessage. Un message vide n'est ni envoyé ni affiché. */
record Messages(ConfigurationSection texts) {

    void send(Audience target, String key, TagResolver... values) {
        if (!text(key).isEmpty()) {
            target.sendMessage(get(key, values));
        }
    }

    Component get(String key, TagResolver... values) {
        return MiniMessage.miniMessage().deserialize(text(key), values);
    }

    /** Sans valeur de repli explicite : elle masquerait le texte fourni avec le plugin quand le fichier est plus ancien. */
    private String text(String key) {
        return Objects.requireNonNullElse(texts.getString(key), "");
    }
}
