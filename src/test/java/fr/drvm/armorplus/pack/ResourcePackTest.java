package fr.drvm.armorplus.pack;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import org.junit.jupiter.api.Test;

class ResourcePackTest {

    private static final String ASSETS = "assets/armorplus_creations/";
    private static final List<ResourcePack.Model> MODELS = List.of(
        new ResourcePack.Model("dragon", new byte[] {1}, new byte[] {2}),
        new ResourcePack.Model("loup", new byte[] {3}, null));

    @Test
    void containsModelsAndTextures() throws IOException {
        Map<String, byte[]> files = unzip(ResourcePack.build(1, PackFormat.of(88, 0), MODELS).zip());
        assertEquals(Set.of("pack.mcmeta",
            ASSETS + "equipment/dragon.json", ASSETS + "equipment/loup.json",
            ASSETS + "textures/entity/equipment/humanoid/dragon.png",
            ASSETS + "textures/entity/equipment/humanoid_leggings/dragon.png",
            ASSETS + "textures/entity/equipment/humanoid/loup.png"), files.keySet());
        assertArrayEquals(new byte[] {2}, files.get(ASSETS + "textures/entity/equipment/humanoid_leggings/dragon.png"));
        assertEquals(JsonParser.parseString("""
            {"layers": {"humanoid": [{"texture": "armorplus_creations:dragon"}],
                "humanoid_leggings": [{"texture": "armorplus_creations:dragon"}]}}"""),
            JsonParser.parseString(new String(files.get(ASSETS + "equipment/dragon.json"), StandardCharsets.UTF_8)));
        JsonParser.parseString(new String(files.get("pack.mcmeta"), StandardCharsets.UTF_8));
    }

    /** Le client garde le pack en cache d'après son empreinte : elle ne doit dépendre que du contenu. */
    @Test
    void sameCreationsGiveSameFile() {
        assertEquals(ResourcePack.build(1, PackFormat.of(88, 0), MODELS).sha1(),
            ResourcePack.build(2, PackFormat.of(88, 0), MODELS).sha1());
    }

    private static Map<String, byte[]> unzip(byte[] zip) throws IOException {
        Map<String, byte[]> files = new LinkedHashMap<>();
        try (ZipInputStream input = new ZipInputStream(new ByteArrayInputStream(zip))) {
            for (ZipEntry entry = input.getNextEntry(); entry != null; entry = input.getNextEntry()) {
                files.put(entry.getName(), input.readAllBytes());
            }
        }
        return files;
    }
}
