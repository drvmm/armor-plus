package fr.drvm.armorplus.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.CRC32;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PngReaderTest {

    /** Signature et bloc IHDR. */
    private static final int AFTER_HEADER = 8 + 25;

    @ParameterizedTest
    @CsvSource({"64,32,32,1", "64,64,64,1", "128,64,32,2", "256,256,64,4"})
    void readsSupportedSizes(int width, int height, int textureHeight, int scale) {
        Texture texture = PngReader.read(Images.fullPng(width, height));
        assertEquals(textureHeight, texture.height);
        assertEquals(scale, texture.scale);
        assertEquals(0xFFFF0000, texture.pixel(width - 1, height - 1));
    }

    @ParameterizedTest
    @CsvSource({"32,32", "64,48", "65,32", "192,96", "512,256", "64,128"})
    void refusesOtherSizes(int width, int height) {
        assertRefused("creation-wrong-size", Images.fullPng(width, height));
    }

    /** Une image annoncée gigantesque est refusée sur son en-tête, sans allouer ses milliards de pixels. */
    @Test
    void refusesHugeSizeWithoutDecoding() {
        byte[] png = Images.fullPng(64, 32);
        ByteBuffer.wrap(png).putInt(16, Integer.MAX_VALUE).putInt(20, Integer.MAX_VALUE);
        assertRefused("creation-wrong-size", png);
    }

    /** Le contenu compressé d'un bloc de texte peut être démesuré : il ne doit jamais arriver au décodeur. */
    @Test
    void ignoresUselessChunks() {
        byte[] png = Images.fullPng(64, 32);
        byte[] data = "cle\0\0contenu qui n'est pas du zlib".getBytes(StandardCharsets.ISO_8859_1);
        byte[] chunk = chunk("zTXt", data);
        ByteBuffer file = ByteBuffer.allocate(png.length + chunk.length)
            .put(png, 0, AFTER_HEADER).put(chunk).put(png, AFTER_HEADER, png.length - AFTER_HEADER);
        assertEquals(0xFFFF0000, PngReader.read(file.array()).pixel(0, 0));
    }

    @Test
    void refusesDamagedFiles() {
        byte[] png = Images.fullPng(64, 32);
        assertRefused("creation-invalid-image", new byte[0]);
        assertRefused("creation-invalid-image", "<html>".repeat(20).getBytes(StandardCharsets.US_ASCII));
        assertRefused("creation-invalid-image", Arrays.copyOf(png, png.length - 20));
        assertRefused("creation-invalid-image", Arrays.copyOf(png, AFTER_HEADER));
        byte[] negativeLength = png.clone();
        ByteBuffer.wrap(negativeLength).putInt(AFTER_HEADER, -1);
        assertRefused("creation-invalid-image", negativeLength);
    }

    private static byte[] chunk(String type, byte[] data) {
        byte[] name = type.getBytes(StandardCharsets.ISO_8859_1);
        CRC32 checksum = new CRC32();
        checksum.update(name);
        checksum.update(data);
        return ByteBuffer.allocate(data.length + 12)
            .putInt(data.length).put(name).put(data).putInt((int) checksum.getValue()).array();
    }

    private static void assertRefused(String key, byte[] file) {
        assertEquals(key, assertThrows(CreationException.class, () -> PngReader.read(file)).messageKey());
    }
}
