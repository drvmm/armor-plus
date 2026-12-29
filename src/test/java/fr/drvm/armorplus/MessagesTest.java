package fr.drvm.armorplus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeSet;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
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

    @Test
    void menuTextsAreProvidedAndKeepTheirVariables() throws Exception {
        Messages messages = provided();
        String menu = Files.readString(Path.of("src/main/java/fr/drvm/armorplus/LookMenu.java"));
        TreeSet<String> used = Pattern.compile("\"(menu-[a-z-]+)\"").matcher(menu).results()
            .map(MatchResult::group).map(key -> key.replace("\"", "")).collect(Collectors.toCollection(TreeSet::new));
        TreeSet<String> written = messages.texts().getKeys(false).stream()
            .filter(key -> key.startsWith("menu-")).collect(Collectors.toCollection(TreeSet::new));

        assertEquals(used, written);
        for (String key : written) {
            assertTrue(!plain(messages.get(key)).isBlank(), key);
        }
        assertEquals("Page 2 sur 3", plain(messages.get("menu-page",
            Placeholder.unparsed("page", "2"), Placeholder.unparsed("pages", "3"))));
        assertEquals("Ajoute la tienne : /armor create <lien>", plain(messages.get("menu-creations-empty")));
    }

    private static Messages provided() {
        File file = new File("src/main/resources/config.yml");
        return new Messages(YamlConfiguration.loadConfiguration(file).getConfigurationSection("messages"));
    }

    private static String plain(Component text) {
        return PlainTextComponentSerializer.plainText().serialize(text);
    }
}
