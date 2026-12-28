"""Convertit les polices en contours, une fois pour toutes, pour que build.py n'ait besoin ni de police ni de dépendance.

    pip install fonttools
    python3 docs/tools/extract_glyphs.py dossier-des-polices

Le dossier contient grotesk.ttf, inter.ttf et mono.ttf (versions variables de Google Fonts, licence OFL).
"""
import json
import sys
from pathlib import Path

from fontTools.misc.transform import Transform
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

CHARACTERS = "".join(map(chr, range(32, 127))) + "«»·×–—…’œÀÂÇÉÈÊÎÔÛàâçéèêëîïôùûü→✓✗\u00a0"
STYLES = {
    "title": ("grotesk.ttf", {"wght": 700}),
    "medium": ("grotesk.ttf", {"wght": 500}),
    "body": ("inter.ttf", {"wght": 450, "opsz": 14}),
    "bold": ("inter.ttf", {"wght": 650, "opsz": 14}),
    "mono": ("mono.ttf", {"wght": 600}),
}


def main(folder):
    styles = {}
    for style, (file, axes) in STYLES.items():
        font = instantiateVariableFont(TTFont(folder / file), axes)
        scale, names, glyphs, table = 1000 / font["head"].unitsPerEm, font.getBestCmap(), font.getGlyphSet(), {}
        for character in CHARACTERS:
            if ord(character) in names:
                name = names[ord(character)]
                pen = SVGPathPen(glyphs, ntos=lambda value: str(round(value)))
                glyphs[name].draw(TransformPen(pen, Transform(scale, 0, 0, -scale, 0, 0)))
                table[character] = [round(glyphs[name].width * scale), pen.getCommands()]
        styles[style] = table
    output = Path(__file__).with_name("glyphs.json")
    output.write_text(json.dumps(styles, ensure_ascii=False, separators=(",", ":")).replace('],"', '],\n"'), "utf-8")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    main(Path(sys.argv[1]))
