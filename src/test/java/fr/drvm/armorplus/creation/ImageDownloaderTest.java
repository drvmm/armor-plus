package fr.drvm.armorplus.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ImageDownloaderTest {

    private static final Set<String> HOSTS = Set.of("i.imgur.com");

    @Test
    void acceptsAllowedHosts() {
        assertEquals("i.imgur.com", ImageDownloader.checkLink("https://i.imgur.com/a.png?x=1", HOSTS).getHost());
        ImageDownloader.checkLink("HTTPS://I.IMGUR.COM:443/a.png", HOSTS);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "", "i.imgur.com/a.png", "http://i.imgur.com/a.png", "file:///etc/passwd", "https:///a.png",
        "https://i.imgur.com:8080/a.png", "https://i.imgur.com@127.0.0.1/a.png", "https://moi@i.imgur.com/a.png",
        "https://i.imgur.com\\@127.0.0.1/", "https://i.imgur.com/a b"})
    void refusesMalformedOrInsecureLinks(String link) {
        assertRefused("creation-invalid-link", link);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "https://localhost/a.png", "https://127.0.0.1/a.png", "https://[::1]/a.png", "https://169.254.169.254/latest",
        "https://i.imgur.com.exemple.fr/a.png", "https://exemple.fr/i.imgur.com", "https://i.imgur.com./a.png"})
    void refusesOtherHosts(String link) {
        assertRefused("creation-site-not-allowed", link);
    }

    private static void assertRefused(String key, String link) {
        assertEquals(key,
            assertThrows(CreationException.class, () -> ImageDownloader.checkLink(link, HOSTS)).messageKey());
    }
}
