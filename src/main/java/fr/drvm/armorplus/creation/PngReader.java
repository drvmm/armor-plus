package fr.drvm.armorplus.creation;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;

/**
 * Lit une image envoyée par un inconnu. Les dimensions sont vérifiées avant le décodage, et seuls les blocs qui dessinent
 * l'image sont conservés : les autres (textes, profils...) peuvent être compressés pour saturer la mémoire.
 */
final class PngReader {

    private static final byte[] SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};
    private static final Set<String> USEFUL_CHUNKS = Set.of("IHDR", "PLTE", "tRNS", "IDAT", "IEND");
    /** Longueur, type et somme de contrôle qui entourent les données de chaque bloc. */
    private static final int CHUNK_OVERHEAD = 12;
    private static final Set<Integer> SCALES = Set.of(1, 2, 4);

    private PngReader() {
    }

    /** @throws CreationException si ce n'est pas un PNG de 64x32 ou 64x64, éventuellement en double ou quadruple */
    static Texture read(byte[] file) {
        byte[] png = keepUsefulChunks(file);
        ByteBuffer header = ByteBuffer.wrap(png);
        int width = header.getInt(SIGNATURE.length + 8);
        int height = header.getInt(SIGNATURE.length + 12);
        int scale = width / Texture.WIDTH;
        if (width % Texture.WIDTH != 0 || !SCALES.contains(scale) || height != 32 * scale && height != 64 * scale) {
            throw new CreationException("creation-wrong-size");
        }
        ImageReader reader = ImageIO.getImageReadersByFormatName("png").next();
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(png))) {
            reader.setInput(input, true, true);
            return Texture.of(reader.read(0));
        } catch (IOException | RuntimeException e) {
            throw new CreationException("creation-invalid-image");
        } finally {
            reader.dispose();
        }
    }

    private static byte[] keepUsefulChunks(byte[] file) {
        if (file.length < SIGNATURE.length || !Arrays.equals(file, 0, SIGNATURE.length, SIGNATURE, 0, SIGNATURE.length)) {
            throw new CreationException("creation-invalid-image");
        }
        ByteArrayOutputStream kept = new ByteArrayOutputStream(file.length);
        kept.writeBytes(SIGNATURE);
        ByteBuffer input = ByteBuffer.wrap(file);
        int position = SIGNATURE.length;
        boolean first = true;
        while (position <= file.length - CHUNK_OVERHEAD) {
            int length = input.getInt(position);
            if (length < 0 || length > file.length - position - CHUNK_OVERHEAD) {
                break;
            }
            String type = new String(file, position + 4, 4, StandardCharsets.ISO_8859_1);
            if (first != type.equals("IHDR") || first && length != 13) {
                break;
            }
            first = false;
            if (USEFUL_CHUNKS.contains(type)) {
                kept.write(file, position, length + CHUNK_OVERHEAD);
            }
            if (type.equals("IEND")) {
                return kept.toByteArray();
            }
            position += length + CHUNK_OVERHEAD;
        }
        throw new CreationException("creation-invalid-image");
    }
}
