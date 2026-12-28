package fr.drvm.armorplus;

import java.util.Objects;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.ConfigurationSection;

/** Textes de la section {@code messages}, au format MiniMessage. Un message vide n'est pas envoyé. */
record Messages(ConfigurationSection texts) {

    void send(Audience target, String key, TagResolver... values) {
        String text = text(key);
        if (!text.isEmpty()) {
            target.sendMessage(MiniMessage.miniMessage().deserialize(text, values));
        }
    }

    Component get(String key) {
        return MiniMessage.miniMessage().deserialize(text(key));
    }

    /** Sans valeur de repli explicite : elle masquerait le texte fourni avec le plugin quand le fichier est plus ancien. */
    private String text(String key) {
        return Objects.requireNonNullElse(texts.getString(key), "");
    }
}
