package fr.drvm.armorplus.pack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HttpRequestHandlerTest {

    private final FileServer files = new FileServer();

    @BeforeEach
    void publishFile() {
        files.publish("pack.zip", "application/zip", "contenu".getBytes(StandardCharsets.US_ASCII));
    }

    /** Une connexion Minecraft traverse le plugin sans perdre un octet, même reçue morceau par morceau. */
    @Test
    void letsMinecraftThrough() {
        byte[][] starts = {{0x10, 0x00, 0x05}, {(byte) 0xFE, 0x01}, {'G', 0x00, 0x01}};
        for (byte[] start : starts) {
            EmbeddedChannel channel = connect();
            ByteBuf received = Unpooled.buffer();
            for (byte part : start) {
                channel.writeInbound(Unpooled.wrappedBuffer(new byte[] {part}));
            }
            for (ByteBuf part = channel.readInbound(); part != null; part = channel.readInbound()) {
                received.writeBytes(part);
            }
            assertEquals(Unpooled.wrappedBuffer(start), received);
            assertNull(channel.pipeline().get(HttpRequestHandler.class));
            assertTrue(channel.isOpen());
        }
    }

    @Test
    void servesPublishedFile() {
        String answer = request("GET /armorplus/pack.zip HTTP/1.1\r\nHost: x\r\n\r\n");
        assertTrue(answer.startsWith("HTTP/1.1 200 OK\r\n"), answer);
        assertTrue(answer.contains("Content-Length: 7\r\n"));
        assertTrue(answer.endsWith("\r\n\r\ncontenu"));
    }

    @Test
    void hidesEverythingElse() {
        for (String path : new String[] {"/", "/armorplus/", "/armorplus/../pack.zip", "/server.properties"}) {
            assertTrue(request("GET " + path + " HTTP/1.1\r\n\r\n").startsWith("HTTP/1.1 404 "), path);
        }
        files.unpublish("pack.zip");
        assertTrue(request("GET /armorplus/pack.zip HTTP/1.1\r\n\r\n").startsWith("HTTP/1.1 404 "));
    }

    @Test
    void closesOversizedRequest() {
        EmbeddedChannel channel = connect();
        channel.writeInbound(Unpooled.copiedBuffer("GET /" + "a".repeat(9000), StandardCharsets.US_ASCII));
        assertFalse(channel.isOpen());
    }

    @Test
    void limitsConnectionsPerAddressThenFreesThem() {
        EmbeddedChannel[] waiting = new EmbeddedChannel[8];
        for (int i = 0; i < waiting.length; i++) {
            waiting[i] = connect();
            waiting[i].writeInbound(Unpooled.copiedBuffer("GET", StandardCharsets.US_ASCII));
            assertTrue(waiting[i].isOpen());
        }
        EmbeddedChannel refused = connect();
        refused.writeInbound(Unpooled.copiedBuffer("GET", StandardCharsets.US_ASCII));
        assertFalse(refused.isOpen());

        waiting[0].close();
        assertTrue(request("GET /armorplus/pack.zip HTTP/1.1\r\n\r\n").startsWith("HTTP/1.1 200 "));
        assertNotNull(files.find("/armorplus/pack.zip"));
    }

    private String request(String request) {
        EmbeddedChannel channel = connect();
        channel.writeInbound(Unpooled.copiedBuffer(request, StandardCharsets.US_ASCII));
        StringBuilder answer = new StringBuilder();
        for (ByteBuf part = channel.readOutbound(); part != null; part = channel.readOutbound()) {
            answer.append(part.toString(StandardCharsets.US_ASCII));
        }
        assertFalse(channel.isOpen());
        return answer.toString();
    }

    private EmbeddedChannel connect() {
        return new EmbeddedChannel(new HttpRequestHandler(files)) {
            @Override
            public SocketAddress remoteAddress() {
                return new InetSocketAddress("127.0.0.1", 40000);
            }
        };
    }
}
