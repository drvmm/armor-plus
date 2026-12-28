package fr.drvm.armorplus.look;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.EquipmentSlot;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LookParserTest {

    private final List<String> warnings = new ArrayList<>();

    @Test
    void defaultConfigurationIsValid() throws Exception {
        try (var reader = new InputStreamReader(
            getClass().getResourceAsStream("/config.yml"), StandardCharsets.UTF_8)) {
            Map<String, ArmorLook> looks = parse(YamlConfiguration.loadConfiguration(reader));

            assertEquals(List.of(), warnings);
            assertEquals(List.of("hidden", "no_helmet", "royal_guard", "shadow", "red_city", "blue_city"),
                List.copyOf(looks.keySet()));
            assertTrue(looks.get("red_city").restricted());
        }
    }

    @Test
    void pieceOverridesCommonDescription() {
        ArmorLook look = parse("""
            looks:
              test:
                pieces:
                  all: { model: "myserver:city" }
                  helmet: hidden
                  boots: real
            """).get("test");

        assertEquals(PieceLook.HIDDEN, look.piece(EquipmentSlot.HEAD));
        assertEquals("myserver:city", look.piece(EquipmentSlot.CHEST).model().identifier().toString());
        assertNull(look.piece(EquipmentSlot.FEET));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "Uppercase: { pieces: { all: hidden } }",
        "hidden: { pieces: { all: hidden } }",
        "a: { pieces: { hat: hidden } }",
        "a: { pieces: { helmet: other } }",
        "a: { pieces: { helmet: real } }",
        "a: { pieces: { helmet: { model: 'not valid' } } }",
        "a: { pieces: { helmet: { model: iron, color: red } } }",
        "a: { pieces: { helmet: { model: iron, trim: { pattern: unknown, material: gold } } } }",
        "a: { icon: nothing, pieces: { all: hidden } }",
        "a: 3"})
    void invalidLookIsSkippedWithoutLosingTheOthers(String invalid) {
        Map<String, ArmorLook> looks = parse("looks:\n  " + invalid + "\n  good: { pieces: { all: hidden } }\n");

        assertEquals(List.of("hidden", "good"), List.copyOf(looks.keySet()));
        assertEquals(1, warnings.size());
    }

    private Map<String, ArmorLook> parse(String yaml) {
        return parse(YamlConfiguration.loadConfiguration(new StringReader(yaml)));
    }

    private Map<String, ArmorLook> parse(YamlConfiguration config) {
        return new LookParser(MinecraftRegistries.ALL).parseAll(config.getConfigurationSection("looks"), warnings::add);
    }
}
