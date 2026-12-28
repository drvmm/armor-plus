package fr.drvm.armorplus.pack;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.papermc.paper.network.ChannelInitializeListenerHolder;
import java.net.InetAddress;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.Nullable;

/**
 * Sert quelques fichiers en HTTP sur le port du serveur Minecraft : ni port à ouvrir, ni hébergement à louer. Seuls les
 * fichiers publiés ici, gardés en mémoire, sont accessibles ; le disque ne l'est jamais.
 */
public final class FileServer {

    private static final Key LISTENER = Key.key("armorplus", "files");
    private static final String PREFIX = "/armorplus/";
    private static final int MAX_DOWNLOADS = 64;
    private static final int MAX_DOWNLOADS_PER_ADDRESS = 8;

    private final Map<String, PublishedFile> files = new ConcurrentHashMap<>();
    private final Map<InetAddress, Integer> downloads = new ConcurrentHashMap<>();

    /** Mémoire hors du tas, partagée par tous les téléchargements : elle n'est copiée pour aucun d'eux. */
    record PublishedFile(String contentType, ByteBuffer content) {

        ByteBuf body() {
            return Unpooled.wrappedBuffer(content.duplicate());
        }
    }

    public void start() {
        ChannelInitializeListenerHolder.addListener(LISTENER,
            channel -> channel.pipeline().addFirst(new HttpRequestHandler(this)));
    }

    public void stop() {
        ChannelInitializeListenerHolder.removeListener(LISTENER);
    }

    /** @return chemin à ajouter à l'adresse du serveur pour télécharger ce fichier */
    public String publish(String name, String contentType, byte[] content) {
        ByteBuffer shared = ByteBuffer.allocateDirect(content.length).put(content).flip();
        files.put(PREFIX + name, new PublishedFile(contentType, shared));
        return PREFIX + name;
    }

    public void unpublish(String name) {
        files.remove(PREFIX + name);
    }

    @Nullable PublishedFile find(String path) {
        return files.get(path);
    }

    /** @return {@code false} si trop de téléchargements sont en cours ; sinon {@link #endDownload} doit suivre */
    boolean beginDownload(InetAddress address) {
        if (downloads.values().stream().mapToInt(Integer::intValue).sum() >= MAX_DOWNLOADS) {
            return false;
        }
        boolean[] accepted = new boolean[1];
        downloads.compute(address, (key, count) -> {
            int current = count == null ? 0 : count;
            accepted[0] = current < MAX_DOWNLOADS_PER_ADDRESS;
            return accepted[0] ? current + 1 : count;
        });
        return accepted[0];
    }

    void endDownload(InetAddress address) {
        downloads.computeIfPresent(address, (key, count) -> count > 1 ? count - 1 : null);
    }
}
