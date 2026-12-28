package fr.drvm.armorplus;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.kyori.adventure.text.Component;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

class MessagesTest {
    @Test
    void textsMissingFromAnOlderFileComeFromThePlugin() {
        YamlConfiguration provided = new YamlConfiguration();
        provided.set("messages.known", "fourni");
        provided.set("messages.added", "nouveau");
        YamlConfiguration file = new YamlConfiguration();
        file.set("messages.known", "personnalisé");
        file.setDefaults(provided);

        Messages messages = new Messages(file.getConfigurationSection("messages"));
        assertEquals(Component.text("personnalisé"), messages.get("known"));
        assertEquals(Component.text("nouveau"), messages.get("added"));
        assertEquals(Component.empty(), messages.get("unknown"));
    }
}
