package fr.drvm.armorplus;

import fr.drvm.armorplus.creation.CreationSettings;
import fr.drvm.armorplus.look.ArmorLook;
import fr.drvm.armorplus.look.LookParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Contenu de {@code config.yml}, vérifié et prêt à l'emploi.
 *
 * @param customArmor {@code false} si le plugin doit se limiter à cacher et réafficher l'armure
 */
record Settings(
    boolean customArmor, Map<String, ArmorLook> looks, CreationSettings creations, Messages messages,
    Duration cooldown) {

    /** @throws InvalidConfigurationException si le fichier n'est pas du YAML valide */
    static Settings load(JavaPlugin plugin) throws IOException, InvalidConfigurationException {
        plugin.saveDefaultConfig();
        YamlConfiguration config = new YamlConfiguration();
        config.load(Path.of(plugin.getDataFolder().getPath(), "config.yml").toFile());

        boolean customArmor = config.getBoolean("custom-armor", true);
        Map<String, ArmorLook> looks = customArmor
            ? new LookParser(MinecraftServer.getServer().registryAccess())
                .parseAll(config.getConfigurationSection("looks"), plugin.getLogger()::warning)
            : Map.of(ArmorLook.HIDDEN.id(), ArmorLook.HIDDEN);

        // Les réglages et textes absents du fichier viennent de la configuration fournie avec le plugin. Pas les tenues :
        // une tenue supprimée par l'administrateur ne doit pas réapparaître.
        try (var reader = new InputStreamReader(plugin.getResource("config.yml"), StandardCharsets.UTF_8)) {
            config.setDefaults(YamlConfiguration.loadConfiguration(reader));
        }
        if (!config.isConfigurationSection("messages")) {
            config.createSection("messages");
        }
        if (!config.isConfigurationSection("creations")) {
            config.createSection("creations");
        }
        return new Settings(customArmor, looks,
            CreationSettings.parse(config.getConfigurationSection("creations"), plugin.getLogger()::warning),
            new Messages(config.getConfigurationSection("messages")),
            Duration.ofMillis(Math.max(0, Math.round(config.getDouble("change-cooldown") * 1000))));
    }

    /** Les joueurs peuvent-ils créer et porter leurs propres armures ? */
    boolean creationsEnabled() {
        return customArmor && creations.enabled();
    }
}
