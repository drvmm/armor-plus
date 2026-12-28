package fr.drvm.armorplus.creation;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** Images fabriquées pour les tests. */
final class Images {

    private Images() {
    }

    /** Image transparente où chaque rectangle {@code {x, y, largeur, hauteur}} est peint en rouge. */
    static byte[] png(int width, int height, int[]... rectangles) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(Color.RED);
        for (int[] area : rectangles) {
            graphics.fillRect(area[0], area[1], area[2], area[3]);
        }
        graphics.dispose();
        return Texture.encode(image);
    }

    static byte[] fullPng(int width, int height) {
        return png(width, height, new int[] {0, 0, width, height});
    }
}
