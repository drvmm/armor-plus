package fr.drvm.armorplus.creation;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageOutputStream;

/**
 * Image en mémoire. Les coordonnées sont celles d'une texture Minecraft de 64 pixels de large, quelle que soit la
 * définition réelle : {@code scale} vaut 1 pour une texture normale, 2 ou 4 pour une texture HD.
 */
final class Texture {

    static final int WIDTH = 64;

    final int height;
    final int scale;
    private final int[] pixels;

    Texture(int height, int scale) {
        this(height, scale, new int[WIDTH * scale * height * scale]);
    }

    private Texture(int height, int scale, int[] pixels) {
        this.height = height;
        this.scale = scale;
        this.pixels = pixels;
    }

    static Texture of(BufferedImage image) {
        int width = image.getWidth();
        int scale = width / WIDTH;
        return new Texture(image.getHeight() / scale, scale,
            image.getRGB(0, 0, width, image.getHeight(), null, 0, width));
    }

    /** Couleur ARVB d'un pixel réel, et non d'une coordonnée de texture. */
    int pixel(int x, int y) {
        return pixels[y * WIDTH * scale + x];
    }

    boolean isEmpty(int x, int y, int width, int height) {
        for (int py = y * scale; py < (y + height) * scale; py++) {
            for (int px = x * scale; px < (x + width) * scale; px++) {
                if (pixel(px, py) >>> 24 != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Superpose une zone d'une texture de même échelle. Les pixels transparents laissent voir ce qui est dessous. */
    void draw(Texture source, int sourceX, int sourceY, int width, int height, int x, int y) {
        for (int row = 0; row < height * scale; row++) {
            for (int column = 0; column < width * scale; column++) {
                int color = source.pixel(sourceX * scale + column, sourceY * scale + row);
                int index = (y * scale + row) * WIDTH * scale + x * scale + column;
                pixels[index] = blend(pixels[index], color);
            }
        }
    }

    /** Couleur obtenue en posant {@code above} sur {@code below}, toutes deux en ARVB. */
    static int blend(int below, int above) {
        int alpha = above >>> 24;
        int belowAlpha = below >>> 24;
        if (alpha == 255 || belowAlpha == 0) {
            return above;
        }
        if (alpha == 0) {
            return below;
        }
        int remaining = belowAlpha * (255 - alpha) / 255;
        int total = alpha + remaining;
        int color = total << 24;
        for (int shift = 0; shift <= 16; shift += 8) {
            int channel = ((above >> shift & 255) * alpha + (below >> shift & 255) * remaining) / total;
            color |= channel << shift;
        }
        return color;
    }

    byte[] toPng() {
        BufferedImage image = new BufferedImage(WIDTH * scale, height * scale, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, image.getWidth(), image.getHeight(), pixels, 0, image.getWidth());
        return encode(image);
    }

    static byte[] encode(BufferedImage image) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (var output = new MemoryCacheImageOutputStream(bytes)) {
            ImageIO.write(image, "png", output);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return bytes.toByteArray();
    }
}
