"""Modèles de texture transparents, où chaque zone à peindre porte la couleur de la documentation."""
import png
from theme import DIAMOND, LAVENDER, MODELS

HEAD, BODY, ARM, LEG = (0, 0, 8, 8, 8), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4), (0, 16, 4, 12, 4)
HELMET, BOOTS = "#FFDC7A", "#4BE3A2"

# nom : (couleur, bloc, première ligne peinte sur les côtés)
TEMPLATES = {
    "armure": ((HELMET, HEAD, 0), (DIAMOND, BODY, 0), (LAVENDER, ARM, 0), (BOOTS, LEG, 26)),
    "jambieres": ((LAVENDER, LEG, 0), (DIAMOND, BODY, 27)),
}


def box_faces(x, y, width, height, depth):
    """Faces d'un bloc déplié, comme sur un skin : (x, y, largeur, hauteur, luminosité). L'avant est le plus clair."""
    side = y + depth
    return ((x + depth, y, width, depth, .85), (x + depth + width, y, width, depth, .45), (x, side, depth, height, .7),
            (x + depth, side, width, height, 1), (x + depth + width, side, depth, height, .7),
            (x + 2 * depth + width, side, width, height, .55))


def write(name):
    pixels = [[(0, 0, 0, 0)] * 64 for _ in range(32)]
    for color, block, first_row in TEMPLATES[name]:
        rgb = [int(color[i:i + 2], 16) for i in (1, 3, 5)]
        for x, y, width, height, light in box_faces(*block):
            for row in range(y, y + height):
                sole = block is LEG and first_row == 26 and row < 20  # la semelle des bottes reste peinte
                if row >= first_row or sole:
                    for column in range(x, x + width):
                        pixels[row][column] = (*(int(value * light) for value in rgb), 255)
    png.write(MODELS / f"{name}.png", pixels)
