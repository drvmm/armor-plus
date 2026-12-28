package fr.drvm.armorplus.creation;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Télécharge les images choisies par les joueurs. C'est le serveur qui se connecte : sans précaution, un joueur pourrait
 * lui faire visiter le réseau interne de l'hébergeur ou relever son adresse IP. D'où la liste de sites autorisés, le
 * HTTPS imposé et l'absence de redirection.
 */
final class ImageDownloader implements AutoCloseable {

    static final int MAX_BYTES = 256 * 1024;
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final int TOTAL_TIMEOUT_SECONDS = 15;

    private final HttpClient client = HttpClient.newBuilder()
        .connectTimeout(CONNECT_TIMEOUT)
        .followRedirects(HttpClient.Redirect.NEVER)
        .build();

    /** @throws CreationException si le lien n'est pas en HTTPS ou mène à un site non autorisé */
    static URI checkLink(String link, Set<String> allowedHosts) {
        URI uri;
        try {
            uri = new URI(link);
        } catch (URISyntaxException e) {
            throw new CreationException("creation-invalid-link");
        }
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getUserInfo() != null
            || uri.getPort() != -1 && uri.getPort() != 443) {
            throw new CreationException("creation-invalid-link");
        }
        if (!allowedHosts.contains(uri.getHost().toLowerCase(Locale.ROOT))) {
            throw new CreationException("creation-site-not-allowed");
        }
        return uri;
    }

    /** Le résultat peut échouer pour toute raison réseau, ou parce que l'image dépasse {@link #MAX_BYTES}. */
    CompletableFuture<byte[]> download(URI uri) {
        HttpRequest request = HttpRequest.newBuilder(uri)
            .header("User-Agent", "ArmorPlus")
            .header("Accept", "image/png")
            .build();
        CompletableFuture<HttpResponse<byte[]>> exchange =
            client.sendAsync(request, BodyHandlers.limiting(BodyHandlers.ofByteArray(), MAX_BYTES));
        // La copie expire même si le site envoie ses octets au compte-gouttes ; on coupe alors la vraie connexion.
        return exchange.copy().orTimeout(TOTAL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .whenComplete((response, error) -> {
                if (error != null) {
                    exchange.cancel(true);
                }
            })
            .thenApply(response -> {
                if (response.statusCode() != 200) {
                    throw new CreationException("creation-download-failed");
                }
                return response.body();
            });
    }

    @Override
    public void close() {
        client.shutdownNow();
    }
}
