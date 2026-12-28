"""Rend le personnage sous chaque apparence, sur fond transparent, à partir des textures officielles du client.

    python3 docs/tools/renders.py chemin/vers/client-26.3.jar

La géométrie (blocs, épaisseur des couches d'armure) et les textures sont celles du jeu ; seuls la pose et l'éclairage
sont choisis ici. Les tenues reprennent src/main/resources/config.yml. À relancer seulement quand une tenue change :
build.py se sert ensuite des PNG produits, sans avoir besoin du jeu.
"""
import io
import math
import sys
import tempfile
import zipfile
from multiprocessing import Pool
from pathlib import Path

import png

ROOT = Path(__file__).resolve().parents[2]
OUTPUT = ROOT / "docs/assets/armors/renders"
MODELS = ROOT / "docs/modeles"
PACK = ROOT / "example-pack/assets/myserver/textures/entity/equipment"
TEXTURES = "assets/minecraft/textures/"
SKIN = "entity/player/slim/efe.png"  # personnage par défaut du jeu, le même que sur les captures

SCALE = 14                    # pixels par pixel de texture
WIDTH, HEIGHT = 24, 37        # cadre commun à tous les rendus, en pixels de texture
PIECES = ("helmet", "chestplate", "leggings", "boots")

# Emplacement et forme de chaque bloc : pivot, coin haut-avant-gauche par rapport au pivot, taille.
HEAD = ((0, 0, 0), (-4, -8, -4), (8, 8, 8))
BODY = ((0, 0, 0), (-4, 0, -2), (8, 12, 4))
RIGHT_ARM, LEFT_ARM = ((-5, 2, 0), (-3, -2, -2), (4, 12, 4)), ((5, 2, 0), (-1, -2, -2), (4, 12, 4))
SLIM_RIGHT, SLIM_LEFT = ((-5, 2, 0), (-2, -2, -2), (3, 12, 4)), ((5, 2, 0), (-1, -2, -2), (3, 12, 4))
RIGHT_LEG, LEFT_LEG = ((-1.9, 12, 0), (-2, 0, -2), (4, 12, 4)), ((1.9, 12, 0), (-2, 0, -2), (4, 12, 4))
# Balancement des membres (degrés, autour de l'axe des épaules et des hanches), puis écart des bras.
SWING = {"head": 0, "body": 0, "right_arm": -14, "left_arm": 12, "right_leg": 9, "left_leg": -9}
SPREAD = {"right_arm": 4, "left_arm": -4}


def armor(model, trim=None, color=None):
    return {"model": model, "trim": trim, "color": color}


def everywhere(piece, **exceptions):
    return {**dict.fromkeys(PIECES, piece), **exceptions}


DIAMOND = armor("diamond")
LOOKS = {
    "real": everywhere(DIAMOND),
    "hidden": {},
    "no_helmet": {**everywhere(DIAMOND), "helmet": None},
    "royal_guard": everywhere(armor("gold", ("silence", "netherite")),
                              leggings=armor("netherite", ("silence", "gold"))),
    "shadow": everywhere(armor("leather", ("eye", "amethyst"), "#16161D")),
    "red_city": everywhere(armor("leather", ("sentry", "gold"), "#A01818"),
                           helmet=armor("iron", ("sentry", "redstone"))),
    "blue_city": everywhere(armor("leather", ("coast", "quartz"), "#1C3FA8"),
                            helmet=armor("iron", ("coast", "lapis"))),
    "solar_city": everywhere(armor("pack:solar_city")),
    "golem": {**everywhere(armor("file:golem")), "leggings": DIAMOND},
    "chapeau": {"helmet": armor("file:chapeau")},
    "veste": {"chestplate": armor("file:veste")},
    "cape": {"chestplate": armor("file:cape"), "leggings": armor("file:cape_jambieres")},
}
FRONT, BACK = 26, 206


class Game:
    """Textures du client, lues directement dans son .jar."""

    def __init__(self, jar):
        self.archive = zipfile.ZipFile(jar)

    def texture(self, name):
        with tempfile.NamedTemporaryFile(suffix=".png") as file:
            file.write(self.archive.read(TEXTURES + name))
            file.flush()
            return png.read(Path(file.name))

    def armor(self, piece, inner):
        layer, model = "humanoid_leggings" if inner else "humanoid", piece["model"]
        if model.startswith("pack:"):
            image = png.read(PACK / layer / f"{model[5:]}.png")
        elif model.startswith("file:"):
            image = png.read(MODELS / f"{model[5:]}.png")
        else:
            image = self.texture(f"entity/equipment/{layer}/{model}.png")
            if model == "leather":
                image = over(tint(image, piece["color"]), self.texture(f"entity/equipment/{layer}/leather_overlay.png"))
        if piece["trim"]:
            image = over(image, self.trim(layer, *piece["trim"]))
        return image

    def trim(self, layer, pattern, material):
        base = self.texture("palettes/trim_base.png")[0]
        colors = self.texture(f"palettes/trim/{material}.png")[0]
        mapping = {old[:3]: new[:3] for old, new in zip(base, colors)}
        return [[(*mapping.get(p[:3], p[:3]), p[3]) for p in row]
                for row in self.texture(f"trims/entity/{layer}/{pattern}.png")]


def tint(image, color):
    factors = [int(color[i:i + 2], 16) / 255 for i in (1, 3, 5)]
    return [[(*(int(v * f) for v, f in zip(p, factors)), p[3]) for p in row] for row in image]


def over(below, above):
    def blend(a, b):
        alpha = b[3] / 255
        return (*(round(x * (1 - alpha) + y * alpha) for x, y in zip(a[:3], b[:3])), max(a[3], b[3]))
    return [[blend(a, b) for a, b in zip(*rows)] for rows in zip(below, above)]


def rotate(point, x=0.0, y=0.0, z=0.0):
    px, py, pz = point
    py, pz = py * math.cos(x) - pz * math.sin(x), py * math.sin(x) + pz * math.cos(x)
    px, pz = px * math.cos(y) + pz * math.sin(y), -px * math.sin(y) + pz * math.cos(y)
    return px * math.cos(z) - py * math.sin(z), px * math.sin(z) + py * math.cos(z), pz


class Canvas:
    def __init__(self, yaw, pitch=11):
        self.yaw, self.pitch = math.radians(yaw), math.radians(pitch)
        self.color = [[(0, 0, 0, 0)] * (WIDTH * SCALE) for _ in range(HEIGHT * SCALE)]
        self.depth = [[math.inf] * (WIDTH * SCALE) for _ in range(HEIGHT * SCALE)]

    def view(self, part, pivot, point):
        x, y, z = rotate(point, x=math.radians(SWING[part]), z=math.radians(SPREAD.get(part, 0)))
        x, y, z = rotate((x + pivot[0], y + pivot[1] - 8, z + pivot[2]), y=self.yaw)
        x, y, z = rotate((x, y, z), x=self.pitch)
        return (x + WIDTH / 2) * SCALE, (y + HEIGHT / 2) * SCALE, z * SCALE

    def box(self, part, shape, image, u, v, grow=0.0, mirror=False):
        """Dessine un bloc : u, v est le coin de sa texture dépliée, grow l'épaisseur ajoutée de chaque côté."""
        pivot, corner, (w, h, d) = shape
        x0, y0, z0 = (c - grow for c in corner)
        x1, y1, z1 = (c + s + grow for c, s in zip(corner, (w, h, d)))
        if mirror:
            x0, x1 = x1, x0
        faces = (  # origine, bout de la largeur, bout de la hauteur, texture (x, y, largeur, hauteur)
            ((x0, y0, z1), (x0, y0, z0), (x0, y1, z1), (u, v + d, d, h)),
            ((x1, y0, z0), (x1, y0, z1), (x1, y1, z0), (u + d + w, v + d, d, h)),
            ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0), (u + d, v, w, d)),
            ((x0, y1, z1), (x1, y1, z1), (x0, y1, z0), (u + d + w, v, w, d)),
            ((x1, y0, z1), (x0, y0, z1), (x1, y1, z1), (u + 2 * d + w, v + d, w, h)),
            ((x0, y0, z0), (x1, y0, z0), (x0, y1, z0), (u + d, v + d, w, h)),
        )
        for origin, right, down, area in faces:
            self.face(*(self.view(part, pivot, p) for p in (origin, right, down)), image, area)

    def face(self, o, r, b, image, area):
        ax, ay, az = (r[i] - o[i] for i in range(3))
        bx, by, bz = (b[i] - o[i] for i in range(3))
        area_z = ax * by - ay * bx
        if abs(area_z) < 1e-6:
            return
        light = self.light(ax, ay, az, bx, by, bz)
        u, v, width, height = area
        xs, ys = (o[0], r[0], b[0], r[0] + bx), (o[1], r[1], b[1], r[1] + by)
        for y in range(max(0, int(min(ys))), min(HEIGHT * SCALE, int(max(ys)) + 1)):
            depth_row, color_row, py = self.depth[y], self.color[y], y + .5 - o[1]
            for x in range(max(0, int(min(xs))), min(WIDTH * SCALE, int(max(xs)) + 1)):
                px = x + .5 - o[0]
                s, t = (px * by - py * bx) / area_z, (ax * py - ay * px) / area_z
                if 0 <= s < 1 and 0 <= t < 1:
                    z = o[2] + s * az + t * bz
                    if z < depth_row[x]:
                        pixel = image[v + int(t * height)][u + int(s * width)]
                        if pixel[3] > 25:
                            depth_row[x] = z
                            color_row[x] = (*(min(255, int(c * light)) for c in pixel[:3]), 255)

    @staticmethod
    def light(ax, ay, az, bx, by, bz):
        normal = [ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx]
        size = math.sqrt(sum(n * n for n in normal))
        sign = -1 if normal[2] > 0 else 1  # toujours vers la caméra
        x, y, z = (sign * n / size for n in normal)
        # Lumière principale en haut à gauche ; arrondie, pour garder peu de couleurs et un PNG léger.
        return round((.62 + .5 * max(0, -.42 * x - .62 * y - .66 * z)) * 24) / 24


def draw(game, look, yaw):
    canvas, skin = Canvas(yaw), game.texture(SKIN)
    for part, shape, base, layer in (
            ("head", HEAD, (0, 0), (32, 0)), ("body", BODY, (16, 16), (16, 32)),
            ("right_arm", SLIM_RIGHT, (40, 16), (40, 32)), ("left_arm", SLIM_LEFT, (32, 48), (48, 48)),
            ("right_leg", RIGHT_LEG, (0, 16), (0, 32)), ("left_leg", LEFT_LEG, (16, 48), (0, 48))):
        canvas.box(part, shape, skin, *base)
        canvas.box(part, shape, skin, *layer, grow=.5 if part == "head" else .25)
    for name, piece in look.items():
        if piece is None:
            continue
        image = game.armor(piece, inner=name == "leggings")
        if name == "helmet":
            canvas.box("head", HEAD, image, 0, 0, grow=1)
            canvas.box("head", HEAD, image, 32, 0, grow=1.5)
        elif name == "chestplate":
            canvas.box("body", BODY, image, 16, 16, grow=1)
            canvas.box("right_arm", RIGHT_ARM, image, 40, 16, grow=1)
            canvas.box("left_arm", LEFT_ARM, image, 40, 16, grow=1, mirror=True)
        else:
            grow = .5 if name == "leggings" else 1
            if name == "leggings":
                canvas.box("body", BODY, image, 16, 16, grow=grow)
            canvas.box("right_leg", RIGHT_LEG, image, 0, 16, grow=grow - .1)
            canvas.box("left_leg", LEFT_LEG, image, 0, 16, grow=grow - .1, mirror=True)
    return canvas.color


def render(job):
    jar, name, yaw, file = job
    png.write(OUTPUT / file, draw(Game(io.BytesIO(Path(jar).read_bytes())), LOOKS[name], yaw))
    return file


def main():
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    OUTPUT.mkdir(parents=True, exist_ok=True)
    jobs = [(sys.argv[1], name, FRONT, f"{name}.png") for name in LOOKS]
    jobs += [(sys.argv[1], name, BACK, f"{name}-back.png") for name in ("golem", "chapeau", "veste", "cape")]
    with Pool(3) as pool:
        for file in pool.imap_unordered(render, jobs):
            print(file)


if __name__ == "__main__":
    main()
