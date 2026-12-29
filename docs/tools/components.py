"""Les composants graphiques de la documentation. Chaque fonction renvoie un SVG complet et autonome."""
import random
import re
from xml.etree import ElementTree as ET

from cavern import edge_art, geode, landscape, stage
from icons import icon
from language import t
from svg import (block_width, blocks, box, cluster, cube, document, glow, light, measure, paragraph,
                 particles, pill, pixelated, text)
from theme import (AMETHYST, ASSETS, BORDER, CYAN, DIAMOND, LAVENDER, MIDNIGHT, MODELS, NAVY, OBSIDIAN, RENDERS,
                   SCREENSHOTS, SLATE, SNOW, WIDE)

EYEBROW, TAGLINE = "Plugin Paper", "Change de style, garde ta protection."
AMBIENT = (DIAMOND, CYAN, LAVENDER, "#1FB5C4")


def figure(name, x, y, width, **attributes):
    return pixelated(RENDERS / f"{name}.png", x, y, width, **attributes)


def floor(x, y, width, color):
    """Ombre de contact et halo au sol, pour que le personnage soit posé et non collé sur le fond."""
    return (f'<ellipse cx="{x}" cy="{y}" rx="{width}" ry="{width * .2:.0f}" fill="{color}" opacity=".13"/>'
            f'<ellipse cx="{x}" cy="{y}" rx="{width * .62:.0f}" ry="{width * .11:.0f}" fill="#01030A" opacity=".6"/>')


def logo():
    """Plastron en diamant et améthyste, séparé par la même diagonale que le héros."""
    rows = (
        "..aaa......aaa..", ".abbbc....cbbba.", ".abddbc..cbbbbc.", ".abcbbbccbbbbcc.",
        ".abbbcbbbbbbccc.", ".acccbbbbbbcddc.", ".ccdcbbbbbbcdde.", ".dddcabbabbcdde.",
        "...dcabbbbbcd...", "...dcbbbbbccd...", "...dcbbbbcccd...", "...dccbbbccdd...",
        "...ddccccccdd...", "...edddddddde...", "....eeeeeeee....", "................",
    )
    palettes = ("#D8FFFD #63FFF4 #29C6D8 #138AAE #085679", "#F8E3FF #CD8CFF #9351E5 #6334A3 #351965")
    parts = []
    for side, palette in enumerate(palettes):
        for key, color in zip("abcde", palette.split()):
            path = "".join(f"M{x} {y}h1v1h-1Z" for y, row in enumerate(rows) for x, cell in enumerate(row)
                           if cell == key and (x >= 9 - y // 6) == side)
            parts.append(f'<path fill="{color}" d="{path}"/>')
    body = (light("blue", 64, 106, 140, 135) + light("purple", 188, 124, 140, 142)
            + '<g shape-rendering="crispEdges" transform="translate(16 23) scale(14)">'
            + "".join(parts) + '</g>')
    return document(256, 256, "Armor+", body, glow("blue", CYAN, .4) + glow("purple", AMETHYST, .45), radius=52)


def english_banner():
    """La bannière officielle, dont seuls les textes changent : même image, même mot-symbole, même place."""
    banner = (ASSETS / "branding/ArmorPlus.svg").read_text("utf-8")
    scene = "Une armure en diamant se transforme en tenue Ombre dans une grotte d’améthyste."
    for before, after in (
        ('xml:lang="fr"', 'xml:lang="en"'),
        (f">Armor+ — {EYEBROW}</title>", f">Armor+ — {t(EYEBROW)}</title>"),
        (f">{TAGLINE} {scene}</desc>", f">{t(TAGLINE)} {t(scene)}</desc>"),
        (rf'<path aria-label="{EYEBROW.upper()}"[^>]*/>',
         text(211, 228, t(EYEBROW).upper(), 35, "#A5EAFA", "title", spacing=6)),
        (rf'<path aria-label="{re.escape(TAGLINE)}"[^>]*/>',
         text(130, 527, t(TAGLINE), 45, "#E0E5F6", "medium", spacing=-2)),
    ):
        pattern = before if before.startswith("<path") else re.escape(before)
        banner, count = re.subn(pattern, lambda _: after, banner)
        if count != 1:
            raise ValueError(f"ArmorPlus.svg : {before} trouvé {count} fois")
    return banner


def footer():
    # Le mot-symbole et son dégradé restent synchronisés avec la bannière officielle.
    ET.register_namespace("", "http://www.w3.org/2000/svg")
    source = ET.parse(ASSETS / "branding/ArmorPlus.svg")

    def part(key):
        node = source.find(f".//*[@id='{key}']")
        if node is None:
            raise ValueError(f"ArmorPlus.svg : élément #{key} absent")
        return ET.tostring(node, encoding="unicode")

    mark, gradient = part("wordmark"), part("diamond")
    body = (light("mist", 115, 160, 340, 170) + light("blue", 1100, 180, 400, 180)
            + landscape(WIDE, 176, LAVENDER, DIAMOND, 1.4)
            + particles(21, 28, (60, 20, 1080, 130), AMBIENT, clear=(315, 0, 575, 175))
            + f'<g transform="translate(354 -98) scale(.416)">{mark}</g>'
            + text(600, 136, t(TAGLINE), 28, "#E0E5F6", "medium", "middle"))
    defs = gradient + geode(LAVENDER) + glow("mist", AMETHYST, .4) + glow("blue", CYAN, .26)
    return document(WIDE, 176, f"Armor+. {t(TAGLINE)}", body, defs, radius=24)


def header(title, subtitle, name):
    art, defs = edge_art()
    height = min(66, 66 * 770 / block_width(title, 66 / 7.24))
    body = (art + light("tint", 68, 61, 270, 180) + icon(name, 54, 20, 38)
            + text(112, 49, "ARMOR+   /   GUIDE", 23, DIAMOND, "mono")
            + blocks(56, 91, title, height, SNOW, 4, "#216074")
            + text(56, 207, subtitle, 32, "#CDD6ED", "medium", fit=815))
    return document(WIDE, 240, f"{title.capitalize()}. {subtitle}", body, defs + glow("tint", CYAN, .16), radius=24)


def badge(name, label, value):
    label, value = t(label), t(value)
    size, x = 13, 30
    middle = x + measure(label, size, "body") + (6 if label else 0)
    width = round(middle + measure(value, size, "bold") + 11)
    return document(width, 30, f"{label} {value}".strip(),
                    box(.5, .5, width - 1, 29, 7, NAVY, BORDER, 1) + icon(name, 8, 7, 16)
                    + text(x, 19.5, label, size, "#C6CFE4") + text(middle, 19.5, value, size, SNOW, "bold"))


def button(name, label, color):
    width, height, label = 112, 72, t(label)
    body = (box(.5, .5, width - 1, height - 1, 11, NAVY, BORDER, 1) + light("tint", 56, 6, 62, 47)
            + icon(name, 42, 9, 28) + text(56, 57, label, 13.5, SNOW, "bold", "middle", fit=102))
    return document(width, height, label, body, glow("tint", color, .24))


def feature(name, title, description, command, color):
    width, height, title, description = 600, 238, t(title), t(description)
    body = (f'<rect width="600" height="238" fill="{NAVY}"/>'
            + light("tint", 48, 36, 217, 153) + icon(name, 28, 27, 50)
            + text(99, 65, title, 35, SNOW, "title", fit=430)
            + '<path d="M541 65l24-24m-20 0h20v20" fill="none" stroke="#8594B8" stroke-width="3"/>'
            + paragraph(32, 113, description, 26, 539, "#C3CDE6", leading=1.3))
    if command:
        body += pill(29, 169, t(command), 23, color, MIDNIGHT, BORDER, fit=530)[0]
    else:
        body += icon("check", 32, 176, 30) + text(78, 201, t("Objet original conservé"), 24, color, "medium")
    return document(width, height, f"{title}. {description}", body, glow("tint", color, .18), radius=20)


# --- Séparateurs : fond transparent et teintes moyennes, lisibles sur thème clair comme sombre ------------------------

def _divider(title, body, defs=""):
    line = ('<linearGradient id="l"><stop stop-color="#7C88AD" stop-opacity="0"/><stop offset="1" stop-color="#7C88AD" '
            'stop-opacity=".7"/></linearGradient><linearGradient id="r"><stop stop-color="#7C88AD" stop-opacity=".7"/>'
            '<stop offset="1" stop-color="#7C88AD" stop-opacity="0"/></linearGradient>')
    rules = '<rect x="120" y="35" width="360" height="2" fill="url(#l)"/><rect x="720" y="35" width="360" height="2" fill="url(#r)"/>'
    return document(WIDE, 72, title, rules + body, line + defs)


def divider_diamond():
    blocks_ = "".join(cube(x, y, s, *c) for x, y, s, c in (
        (556, 22, 17, ("#5A668C", "#3C4568", "#2B3250")), (644, 22, 17, ("#5A668C", "#3C4568", "#2B3250")),
        (600, 8, 28, (DIAMOND, "#1FB5C4", "#128A9C"))))
    return _divider("Minerai de diamant", blocks_ + '<rect class="f3" x="592" y="17" width="8" height="5" fill="#fff"/>')


def divider_amethyst():
    return _divider("Cristaux d'améthyste", cluster(600, 66, .36))


def divider_experience():
    cells = "".join(f'<rect x="{420 + i * 20}" y="30" width="17" height="12" rx="2" fill="'
                    f'{"#2FC98D" if i < 12 else "#7C88AD"}" opacity="{1 if i < 12 else .4}"/>' for i in range(18))
    return document(WIDE, 72, "Barre d'expérience", cells)


def divider_enchant():
    source, body = random.Random(4), []
    for index in range(26):
        x = 600 + source.gauss(0, 1) * 95
        size = source.choice((4, 5, 6, 8))
        css = f' class="f{index % 3 + 1}"' if index % 2 else ""
        body.append(f'<rect{css} x="{min(1000, max(200, x)):.0f}" y="{20 + source.random() * 30:.0f}" width="{size}" '
                    f'height="{size}" fill="{source.choice((AMETHYST, "#1FB5C4", "#8B5CF6"))}" opacity="{source.uniform(.5, 1):.2f}"/>')
    return _divider("Particules d'enchantement", "".join(body))


def divider_fragments():
    palette = ((DIAMOND, "#1FB5C4", "#128A9C"), (LAVENDER, AMETHYST, "#5E2B97"), ("#5A668C", "#3C4568", "#2B3250"))
    return _divider("Fragments de blocs", "".join(cube(x, y, s, *palette[c], css) for x, y, s, c, css in (
        (530, 30, 9, 2, ""), (560, 18, 13, 0, ""), (600, 22, 16, 1, ""), (640, 16, 12, 2, ""), (672, 32, 8, 0, ""))))


# --- Galerie -------------------------------------------------------------------------------------------------------

# fichier : (rendu, nom, commande, lumière principale, lumière secondaire, description)
LOOKS = {
    "real": ("real", "Armure réelle", "/armor show", DIAMOND, CYAN, "La vraie armure, ici en diamant"),
    "hidden": ("hidden", "Armure cachée", "/armor hide", "#DCE8FF", "#7E93C8", "Ton skin, armure invisible"),
    "no-helmet": ("no_helmet", "Sans casque", "/armor wear no_helmet", "#63FFF4", "#7E93C8", "Seul le casque disparaît"),
    "royal-guard": ("royal_guard", "Garde royale", "/armor wear royal_guard", "#FFC94D", "#8A5A14", "Netherite et or"),
    "shadow": ("shadow", "Ombre", "/armor wear shadow", "#A855F7", "#4B2A86", "Cuir noir et améthyste"),
    "red-city": ("red_city", "Cité rouge", "/armor wear red_city", "#FF4D63", "#FFC94D", "Cuir rouge et or"),
    "blue-city": ("blue_city", "Cité bleue", "/armor wear blue_city", "#4B7DFF", "#C6D4F5", "Cuir bleu et quartz"),
    "solar-city": ("solar_city", "Cité solaire", "/armor wear solar_city", "#FFD766", "#FFF6DC", "Blanc et or solaire"),
    "custom": ("golem", "Golem", "/armor wear Golem", "#3FE39A", "#1C8C62", "Exemple : un golem de fer"),
}


def look_background(key, body="", title=None):
    """Le même cadre sert au fond nu et à la carte, sans retoucher les textures."""
    _, name, _, color, second, _ = LOOKS[key]
    base = (light("main", 200, 190, 218, 257) + light("second", 204, 354, 205, 103)
            + landscape(400, 409, color, second, .93)
            + particles(sum(map(ord, key)), 21, (22, 24, 350, 302), (color, second, SNOW), (3, 4, 6),
                        clear=(91, 48, 225, 330)) + stage(200, 365, color))
    defs = geode(color) + glow("mist", color, .36) + glow("main", color, .44) + glow("second", second, .26)
    return document(400, 540, title or f"Fond {name}", base + body, defs, radius=21)


def look_card(key):
    render, name, command, color, _, note = LOOKS[key]
    name, note = t(name), t(note)
    ink = {"shadow": "#C2A0FF", "blue-city": "#9FBFFF", "red-city": "#FF8490"}.get(key, color)
    body = (figure(render, 86, 28, 228)
            + f'<rect y="409" width="400" height="131" fill="{NAVY}"/>'
            + f'<path d="M0 409H400" stroke="{color}" stroke-opacity=".42" stroke-width="2"/>'
            + text(200, 458, name, 38, SNOW, "title", "middle", fit=360)
            + text(200, 506, command, 22, ink, "mono", "middle", fit=368))
    return look_background(key, body, f"{name}. {note}. {command}")


# --- Illustrations -------------------------------------------------------------------------------------------------

def _facts(y, items, width=WIDE):
    """Bandeau de propriétés conservées."""
    step, body = (width - 96) / len(items), []
    for index, (name, label) in enumerate(items):
        x, label = 48 + index * step, t(label)
        shown = 40 + 14 + measure(label, 26, "bold")
        body.append(icon(name, x + (step - shown) / 2, y + 20, 40) + text(x + (step - shown) / 2 + 54, y + 49, label, 26, SNOW, "bold"))
    return box(48, y, width - 96, 80, 18, NAVY, BORDER) + "".join(body)


KEPT = (("shield", "Protection"), ("book", "Enchantements"), ("anvil", "Durabilité"))


def before_after():
    states = (("real", 212, "Équipée", "/armor show", DIAMOND),
              ("hidden", 600, "Cachée", "/armor hide", "#DCE8FF"),
              ("golem", 988, "Personnalisée", "/armor wear Golem", "#60EDAF"))
    defs = geode(LAVENDER) + glow("mist", AMETHYST, .36)
    body = [landscape(WIDE, 405, DIAMOND, LAVENDER, .94),
            particles(8, 24, (28, 29, 1140, 340), AMBIENT, (3, 5, 6))]
    for name, x, label, command, color in states:
        defs += glow(name, color, .32)
        body += [light(name, x, 226, 238, 241), stage(x, 355, color), figure(name, x - 108, 36, 216),
                 text(x, 459, t(label), 43, SNOW, "title", "middle", fit=351),
                 text(x, 507, command, 29, color, "mono", "middle", fit=350)]
    for x, color in ((406, DIAMOND), (794, "#60EDAF")):
        body += [f'<path d="M{x} 47v292" stroke="{color}" stroke-opacity=".28" stroke-width="2"/>',
                 particles(x, 23, (x - 34, 60, 68, 267), (color, SNOW), (4, 6, 8, 10), clear=(x-38, 144, 78, 99)),
                 f'<path d="M{x - 12} 164l25 25-25 25" stroke="{color}" stroke-width="8" fill="none"/>']
    body += [_facts(552, KEPT)]
    return document(WIDE, 672, t("Armure équipée, cachée puis personnalisée avec le golem. Même protection, "
                                "mêmes enchantements et usure normale."), "".join(body), defs, radius=24)


def _arrow(x, y, length, color):
    return (f'<path d="M{x} {y}h{length - 6}" stroke="{color}" stroke-width="4" stroke-dasharray="4 10" stroke-linecap="round"/>'
            f'<path d="M{x + length - 14} {y - 12}l14 12l-14 12" fill="none" stroke="{color}" stroke-width="4" '
            f'stroke-linecap="round" stroke-linejoin="round"/>')


def how_it_works():
    body = []
    steps = ((48, "server", "Le serveur", "Il garde la vraie armure et calcule les dégâts avec elle.", DIAMOND),
             (432, "command", "Armor+", "Il change l'image de l'armure dans le paquet envoyé.", LAVENDER),
             (816, "player", "Les joueurs", "Ils voient l'apparence choisie, sans mod à installer.", "#4BE3A2"))
    for x, name, title, note, color in steps:
        body += [box(x, 44, 336, 316, 24, OBSIDIAN, BORDER), light("tint", x + 168, 130, 160, 100), icon(name, x + 126, 88, 84),
                 text(x + 168, 224, title, 34, color, "title", "middle"),
                 paragraph(x + 168, 266, note, 24, 296, anchor="middle")]
    body += [_arrow(388, 210, 40, DIAMOND), _arrow(772, 210, 40, LAVENDER)]
    return document(WIDE, 404, "Le serveur garde la vraie armure, Armor+ réécrit le paquet, les joueurs voient l'apparence.",
                    "".join(body), glow("tint", CYAN, .16), radius=28)


def creation_flow():
    steps = (("image", "Dessiner", "Texture 64×32 ou skin 64×64"), ("paper", "Héberger", "Un lien direct en HTTPS"),
             ("anvil", "Créer", "/armor create <lien>"), ("check", "Valider", "Selon les règles du serveur"),
             ("wardrobe", "Porter", "/armor wear <nom>"))
    body, step = [], (WIDE - 96) / 5
    body.append(f'<path d="M{48 + step / 2} 110H{WIDE - 48 - step / 2}" stroke="{BORDER}" stroke-width="4"/>')
    for index, (name, title, note) in enumerate(steps):
        x = 48 + step * (index + .5)
        body += [light("tint", x, 110, 110, 100), box(x - 56, 54, 112, 112, 24, OBSIDIAN, BORDER), icon(name, x - 38, 72, 76),
                 text(x, 214, title, 32, SNOW, "title", "middle"),
                 text(x, 252, note, 23, DIAMOND, "mono", "middle", fit=step - 16) if note.startswith("/")
                 else paragraph(x, 252, note, 23, step - 22, anchor="middle")]
    return document(WIDE, 316, "Dessiner, héberger, créer, valider, porter.", "".join(body), glow("tint", "#3FE39A", .22), radius=28)


def permission_tree():
    children = (("hide", "armorplus.hide", "Cacher son armure", "Tous", DIAMOND),
                ("wardrobe", "armorplus.wear", "Porter une apparence", "Tous", DIAMOND),
                ("anvil", "armorplus.create", "Créer une armure", "Tous", DIAMOND),
                ("check", "armorplus.moderate", "Valider les créations", "Opérateurs", LAVENDER))
    body = [light("tint", 200, 260, 300, 300), box(48, 188, 330, 176, 24, OBSIDIAN, BORDER), icon("key", 72, 212, 60),
            text(146, 254, "Parent", 26, SLATE, "medium"), text(72, 312, "armorplus.admin", 29, "#FFDC7A", "mono", fit=290),
            text(72, 344, "Opérateurs", 23, SLATE)]
    for index, (name, node, note, default, color) in enumerate(children):
        y = 40 + index * 126
        body += [f'<path d="M378 276H430V{y + 53}H480" fill="none" stroke="{BORDER}" stroke-width="4" stroke-linejoin="round"/>',
                 box(480, y, 672, 106, 20, OBSIDIAN, BORDER), icon(name, 504, y + 25, 56),
                 text(584, y + 47, node, 28, color, "mono"), text(584, y + 81, note, 24, SLATE),
                 text(1126, y + 47, default, 24, SNOW, "bold", "end")]
    return document(WIDE, 552, "armorplus.admin donne hide, wear, create et moderate.", "".join(body), glow("tint", "#FFC94D", .22),
                    radius=28)


def menu_zones():
    """La vraie capture du menu, avec ses trois zones expliquées à côté."""
    scale = 1.9
    zones = (("Du serveur", "Les tenues auxquelles tu as accès", "#FFDC7A"),
             ("Ton historique", "Les huit dernières tenues portées", "#6FA0FF"),
             ("Tes créations", "Visibles seulement dans ton menu", "#4BE3A2"))
    body = [light("tint", 370, 260, 460, 330), pixelated(SCREENSHOTS / "menu.png", 40, 38, 348 * scale)]
    for index, (title, note, color) in enumerate(zones):
        y = (58, 278, 416)[index]  # en face des rangées de la capture
        body += [f'<rect x="744" y="{y}" width="12" height="104" rx="4" fill="{color}"/>', text(780, y + 42, title, 34, SNOW, "title"),
                 paragraph(780, y + 78, note, 24, 390)]
    return document(WIDE, 550, "Menu /armor menu : apparences du serveur, historique et créations personnelles.", "".join(body),
                    glow("tint", CYAN, .22), radius=28)


def pack_notice():
    body = (light("aura", 70, 70, 160, 150) + icon("cube", 36, 36, 68)
            + text(140, 62, "Textures des joueurs", 34, SNOW, "title")
            + text(140, 105, "Accepte le pack pour voir les créations.", 28, "#CDD6ED")
            + pill(886, 40, "/armor pack", 31)[0])
    return document(WIDE, 142, "Recevoir les textures des créations avec /armor pack", body,
                    glow("aura", CYAN, .22), radius=20)


def roleplay():
    outfits = (("chapeau", "Un chapeau", "#FFC94D"), ("veste", "Une veste", "#6FA0FF"), ("cape", "Une cape", "#FF6272"))
    body = [particles(31, 24, (40, 20, 1120, 330), AMBIENT, (3, 4, 6))]
    for index, (name, label, color) in enumerate(outfits):
        x = 216 + index * 384
        body += [light(name, x, 220, 210, 230), floor(x - 92, 340, 84, color), floor(x + 92, 340, 84, color),
                 figure(name, x - 184, 64, 184), figure(f"{name}-back", x, 64, 184),
                 text(x, 414, t(label), 34, SNOW, "title", "middle"),
                 text(x, 448, t("devant et derrière"), 23, SLATE, "body", "middle")]
    return document(WIDE, 484, t("Trois tenues de roleplay : un chapeau, une veste et une cape, de face et de dos."),
                    "".join(body), "".join(glow(name, color, .34) for name, _, color in outfits), radius=28)


def texture_files():
    """Les vrais fichiers publiés, agrandis huit fois."""
    body = [box(48, 40, 1104, 290, 20, NAVY, BORDER), pixelated(MODELS / "golem.png", 64, 56, 512),
            text(620, 160, "Golem sans jambières", 33, SNOW, "title"), text(620, 204, "golem.png", 26, DIAMOND, "mono"),
            text(620, 246, "Casque, plastron, bras et bottes", 24, SLATE, "body")]
    files = (("chapeau", "Chapeau"), ("veste", "Veste"), ("cape", "Cape, le haut"), ("cape_jambieres", "Cape, le bas"))
    for index, (name, label) in enumerate(files):
        x, y = 48 + index % 2 * 560, 354 + index // 2 * 356
        body += [box(x, y, 544, 330, 20, NAVY, BORDER), pixelated(MODELS / f"{name}.png", x + 16, y + 16, 512),
                 text(x + 20, y + 310, label, 26, SNOW, "title"), text(x + 524, y + 310, f"{name}.png", 23, DIAMOND, "mono", "end")]
    return document(WIDE, 1066, "Les fichiers PNG du golem, du chapeau, de la veste et de la cape, agrandis.", "".join(body), radius=28)


# zone de la texture : x, y, largeur, hauteur d'un patron de boîte
TEXTURE = {
    "armure": ("Fichier principal", (("Casque", 0, 0, 32, 16, "#FFDC7A"), ("Plastron", 16, 16, 24, 16, DIAMOND),
                                     ("Manches", 40, 16, 16, 16, LAVENDER), ("Bottes", 0, 26, 16, 6, "#4BE3A2"))),
    "jambieres": ("Fichier des jambières", (("Ceinture", 16, 27, 24, 5, DIAMOND), ("Jambes", 0, 16, 16, 16, LAVENDER))),
}


def texture_map(name):
    title, areas = TEXTURE[name]
    scale, left, top = 12, 48, 88
    body = [text(48, 60, title, 34, SNOW, "title"), text(48 + 64 * scale, 60, "64 x 32 pixels", 25, SLATE, "medium", "end"),
            box(left, top, 64 * scale, 32 * scale, 0, NAVY, BORDER)]
    grid = "".join(f"M{left + i * 8 * scale} {top}v{32 * scale}" for i in range(1, 8)) + "".join(
        f"M{left} {top + i * 8 * scale}h{64 * scale}" for i in range(1, 4))
    body += [f'<path d="{grid}" stroke="{BORDER}" stroke-width="1.5"/>', pixelated(MODELS / f"{name}.png", left, top, 64 * scale)]
    for index, (label, x, y, w, h, color) in enumerate(areas):
        row = 112 + index * 88
        body += [f'<rect x="{left + x * scale}" y="{top + y * scale}" width="{w * scale}" height="{h * scale}" fill="none" '
                 f'stroke="{color}" stroke-width="5"/>',
                 f'<rect x="860" y="{row}" width="30" height="30" rx="6" fill="{color}"/>', text(908, row + 26, label, 30, SNOW, "title"),
                 text(908, row + 58, f"x {x} à {x + w - 1}, y {y} à {y + h - 1}", 22, SLATE, "mono")]
    return document(WIDE, 512, f"{title} : " + ", ".join(area[0].lower() for area in areas), "".join(body), radius=28)
