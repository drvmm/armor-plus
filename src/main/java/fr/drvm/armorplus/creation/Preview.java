package fr.drvm.armorplus.creation;

import java.awt.image.BufferedImage;
import org.jspecify.annotations.Nullable;

/** Dessine l'armure de face et de dos, pour qu'un administrateur la juge sans savoir lire une texture à plat. */
final class Preview {

    /** Pixels par pixel de texture : multiple de toutes les échelles acceptées par {@link PngReader}. */
    private static final int ZOOM = 8;
    private static final int MARGIN = 2;
    private static final int BODY_WIDTH = 16;
    private static final int BODY_HEIGHT = 32;
    private static final int BACKGROUND = 0xFF8A93A0;
    /** Du devant d'un membre à son dos sur la texture : largeur du devant puis d'un côté. */
    private static final int LIMB_BACK = 8;
    private static final int BODY_BACK = 12;
    private static final int HEAD_BACK = 16;

    private final BufferedImage image = new BufferedImage(
        (2 * BODY_WIDTH + 3 * MARGIN) * ZOOM, (BODY_HEIGHT + 2 * MARGIN) * ZOOM, BufferedImage.TYPE_INT_ARGB);

    private Preview() {
    }

    static byte[] draw(ArmorTextures textures) {
        Preview preview = new Preview();
        for (int y = 0; y < preview.image.getHeight(); y++) {
            for (int x = 0; x < preview.image.getWidth(); x++) {
                preview.image.setRGB(x, y, BACKGROUND);
            }
        }
        preview.view(textures, MARGIN, false);
        preview.view(textures, 2 * MARGIN + BODY_WIDTH, true);
        return Texture.encode(preview.image);
    }

    private void view(ArmorTextures textures, int x, boolean back) {
        bodyAndLegs(textures.inner(), x, back);
        bodyAndLegs(textures.outer(), x, back);
        limbs(textures.outer(), 44, back, x, 8, BODY_WIDTH - 4);
        face(textures.outer(), back ? 8 + HEAD_BACK : 8, 8, 8, 8, x + 4, 0, false);
        face(textures.outer(), back ? 40 + HEAD_BACK : 40, 8, 8, 8, x + 4, 0, false);
    }

    private void bodyAndLegs(@Nullable Texture texture, int x, boolean back) {
        if (texture != null) {
            face(texture, back ? 20 + BODY_BACK : 20, 20, 8, 12, x + 4, 8, false);
            limbs(texture, 4, back, x + 4, 20, 4);
        }
    }

    /** Le jeu ne dessine que le membre droit, et le reflète pour obtenir le gauche. */
    private void limbs(Texture texture, int u, boolean back, int x, int y, int gap) {
        int source = back ? u + LIMB_BACK : u;
        face(texture, source, 20, 4, 12, x, y, back);
        face(texture, source, 20, 4, 12, x + gap, y, !back);
    }

    private void face(Texture texture, int u, int v, int width, int height, int x, int y, boolean mirrored) {
        int size = ZOOM / texture.scale;
        for (int row = 0; row < height * ZOOM; row++) {
            for (int column = 0; column < width * ZOOM; column++) {
                int sourceColumn = mirrored ? width * ZOOM - 1 - column : column;
                int color = texture.pixel(u * texture.scale + sourceColumn / size, v * texture.scale + row / size);
                int targetX = x * ZOOM + column;
                int targetY = (y + MARGIN) * ZOOM + row;
                image.setRGB(targetX, targetY, Texture.blend(image.getRGB(targetX, targetY), color));
            }
        }
    }
}
