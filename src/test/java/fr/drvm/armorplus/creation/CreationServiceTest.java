package fr.drvm.armorplus.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.drvm.armorplus.look.MinecraftRegistries;
import fr.drvm.armorplus.pack.FileServer;
import fr.drvm.armorplus.pack.ResourcePack;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CreationServiceTest {

    private static final UUID AUTHOR = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final String DRAGON = "dragon.00000000";
    private static final UUID OTHER = UUID.fromString("11111111-0000-0000-0000-000000000001");
    private static final String LINK = "https://i.imgur.com/a.png";

    @TempDir
    Path folder;
    private CreationStore store;
    private CreationService service;
    private final List<ResourcePack> packs = new ArrayList<>();
    private final List<Creation> announced = new ArrayList<>();

    @BeforeAll
    static void startMinecraft() {
        assertNotNull(MinecraftRegistries.ALL);
    }

    @BeforeEach
    void createService() {
        store = new CreationStore(folder);
        service = new CreationService(folder, new FileServer(), PackFormat.of(88, 0), settings(true, 1),
            Runnable::run, (pack, added) -> {
                packs.add(pack);
                announced.addAll(added);
            }, Logger.getAnonymousLogger());
    }

    @Test
    void approvedCreationBecomesWearableAndIsSaved() throws IOException {
        store.save(creation("Dragon", false));
        service.load();
        assertEquals(1, service.pending().size());
        assertNotNull(service.previewPath(DRAGON));
        assertTrue(service.looks().isEmpty());

        assertTrue(service.approve(DRAGON));
        assertFalse(service.approve(DRAGON));
        service.close();

        assertEquals(AUTHOR, service.looks().get(DRAGON).authorId());
        assertEquals(1, service.looks().get(DRAGON).packRevision());
        assertEquals(1, announced.size());
        Creation saved = store.loadAll(warning -> { }).getFirst();
        assertTrue(saved.published());
        assertEquals("Dragon", saved.name());
        assertEquals(AUTHOR, saved.authorId());
        assertEquals(creation("Dragon", true).textures().slots(), saved.textures().slots());
    }

    @Test
    void imageSentAgainUnderTheSameNameHasAnotherReviewCode() throws IOException {
        store.save(creation("Dragon", false));
        service.load();
        String firstCode = service.reviewCode(DRAGON);
        service.load();
        assertEquals(8, firstCode.length());
        assertNotEquals(firstCode, service.reviewCode(DRAGON));
        assertEquals("", service.reviewCode("inconnue"));
    }

    @Test
    void startupPublishesSavedCreationsWithoutAnnouncingThem() throws IOException {
        store.save(creation("Dragon", true));
        service.load();
        service.close();
        assertEquals(Set.of(DRAGON), service.looks().keySet());
        assertTrue(announced.isEmpty());
    }

    @Test
    void deletedCreationLeavesNoTrace() throws IOException {
        store.save(creation("Dragon", true));
        store.save(creation("Loup", true));
        service.load();
        service.delete(DRAGON);
        service.close();
        assertEquals(Set.of("loup.00000000"), service.looks().keySet());
        assertFalse(Files.exists(folder.resolve(DRAGON)));
        assertTrue(Files.exists(folder.resolve("loup.00000000")));
        assertEquals(2, packs.size());
    }

    @Test
    void twoPlayersCanUseTheSameName() throws IOException {
        store.save(creation("Dragon", false));
        store.save(creation("dragon", OTHER, true));
        service.load();
        assertEquals(2, service.matching("dragon").size());
        assertEquals(OTHER, service.matching("dragon.11111111").getFirst().authorId());

        service.approve(DRAGON);
        service.delete("dragon.11111111");
        service.close();
        assertEquals(Set.of(DRAGON), service.looks().keySet());
        assertEquals(List.of(AUTHOR), store.loadAll(warning -> { }).stream().map(Creation::authorId).toList());
    }

    @Test
    void foldersFromVersion3AreRenamed() throws IOException {
        store.save(creation("Dragon", true));
        Files.move(folder.resolve(DRAGON), folder.resolve("dragon"));
        service.load();
        service.close();
        assertEquals(Set.of(DRAGON), service.looks().keySet());
        assertTrue(Files.exists(folder.resolve(DRAGON)));
        assertFalse(Files.exists(folder.resolve("dragon")));
    }

    @Test
    void damagedCreationDoesNotHideOthers() throws IOException {
        store.save(creation("Dragon", true));
        Files.createDirectories(folder.resolve("vide"));
        List<String> warnings = new ArrayList<>();
        assertEquals(1, store.loadAll(warnings::add).size());
        assertEquals(1, warnings.size());
    }

    @Test
    void refusesBeforeDownloading() throws IOException {
        store.save(creation("Dragon", false));
        service.load();
        assertRefused("creation-name-taken", AUTHOR, "DRAGON");
        assertRefused("creation-name-taken", UUID.randomUUID(), "garde");
        assertRefused("creation-quota", AUTHOR, "loup");
        service.setSettings(settings(false, 1));
        assertRefused("creation-disabled", UUID.randomUUID(), "loup");
        service.close();
        assertNull(service.find("loup"));
    }

    /** Le nom sert de dossier : il ne doit jamais permettre d'en sortir. */
    @ParameterizedTest
    @ValueSource(strings = {"..", "../x", "a/b", "a\\b", "x", "é", "<red>", "a b", "abcdefghijklmnopqrstuvwxyz"})
    void refusesUnsafeNames(String name) {
        assertRefused("creation-invalid-name", UUID.randomUUID(), name);
        service.close();
    }

    private void assertRefused(String key, UUID author, String name) {
        var request = new CreationService.Author(author, "Lucas", false);
        assertEquals(key, assertThrows(CreationException.class,
            () -> service.create(request, LINK, name, null, "garde"::equals)).messageKey());
    }

    private static CreationSettings settings(boolean enabled, int maxPerPlayer) {
        return new CreationSettings(
            enabled, true, maxPerPlayer, 10, Duration.ZERO, Set.of("i.imgur.com"), "");
    }

    private static Creation creation(String name, boolean published) {
        return creation(name, AUTHOR, published);
    }

    private static Creation creation(String name, UUID author, boolean published) {
        Texture texture = PngReader.read(Images.fullPng(64, 32));
        return new Creation(name, author, "Lucas", published, ArmorTextures.of(texture, texture));
    }
}
