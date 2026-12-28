"""Décor en blocs. Les mêmes facettes sont réutilisées sur les pages et les présentoirs."""
from svg import glow, light, particles
from theme import AMETHYST, DIAMOND, LAVENDER, MIDNIGHT, SNOW


def geode(color):
    """Prisme de section carrée, avec une arête lumineuse et deux inclusions."""
    return f'''<g id="shard">
<path fill="{color}" d="M-14 0v-72l14-17 14 17V0Z"/>
<path fill="{SNOW}" opacity=".36" d="M-14-72 0-89v24Z"/>
<path fill="{MIDNIGHT}" opacity=".22" d="M0-65 14-72V0H0Z"/>
<path fill="{MIDNIGHT}" opacity=".32" d="M-14-23H-6V-35H0V0H-14ZM0-49H7V-57H14V0H0Z"/>
<path fill="#fff" opacity=".8" d="M-14-72 0-89-11-71V-37H-14ZM-11-71 0-67 14-72 0-64Z"/>
<path fill="#fff" opacity=".5" d="M-9-53H-4V-45H-9ZM0-65H2V-24H0Z"/>
</g>'''


def crystals(x, y, scale, flip=False):
    return (f'<g transform="translate({x} {y}) scale({-scale if flip else scale} {scale})">'
            '<use href="#shard" transform="translate(24 0) rotate(34) scale(.57)"/>'
            '<use href="#shard" transform="translate(-17 0) rotate(-23) scale(.8)"/>'
            '<use href="#shard" transform="translate(4 0) rotate(10) scale(1.16)"/>'
            '<use href="#shard" transform="translate(-4 0) rotate(-7) scale(.45)"/></g>')


def wall(x, y, size, color, flip=False):
    """Roche en escalier, éclairée par la veine du bord intérieur."""
    return f'''<g transform="translate({x} {y}) scale({-size if flip else size} {size})">
<path fill="#0B1022" d="M0 0H147V-24H104V-51H65V-104H38V-147H0Z"/>
<path fill="{color}" opacity=".15" d="M0-147H38V-104H65V-51H104V-24H147V0H120V-15H74V-44H29V-91H0Z"/>
<path fill="{color}" opacity=".35" d="M0-147H38V-144H0ZM29-104H65V-100H29ZM29-51H104V-47H29ZM74-24H147V-21H74Z"/>
<path fill="#04081B" d="M0-119H23V-68H43V-23H85V0H0Z"/>
<path fill="#181E39" d="M0-68H43V-64H0ZM12-23H85V-18H12ZM23-111H37V-95H23ZM43-45H58V-23H43Z"/>
</g>'''


def landscape(width, height, color, second, scale=1):
    """Deux rives et un plafond en retrait. Le centre reste libre pour le personnage."""
    return (wall(0, height, scale, color) + wall(width, height, scale * .8, second, True)
            + f'<g opacity=".54" transform="translate(0 {height}) scale(1 -1)">'
            + wall(0, height, scale * .73, second) + wall(width, height, scale, color, True) + '</g>'
            + light("mist", 45 * scale, height - 33 * scale, 90 * scale, 90 * scale)
            + light("mist", width - 48 * scale, height - 28 * scale, 96 * scale, 100 * scale)
            + crystals(42 * scale, height - 24 * scale, .6 * scale)
            + crystals(width - 44 * scale, height - 19 * scale, .46 * scale, True))


def stage(x, y, color):
    """Socle octogonal en obsidienne. Le point d'ancrage correspond aux pieds."""
    return f'''<g transform="translate({x} {y})">
<path fill="#070C1B" d="M-142 0H142V20L87 41H-87L-142 20Z"/>
<path fill="#151B33" d="M-142 0-87-21H87L142 0 87 21H-87Z"/>
<path fill="{color}" opacity=".14" d="M-142 0-87-21H87L142 0 87 21H-87Z"/>
<path stroke="{color}" stroke-width="2" fill="none" opacity=".64" d="M-142 0-87-21H87L142 0 87 21H-87Z"/>
<path stroke="{color}" stroke-width="3" opacity=".7" d="M-70 29H-23M23 29H70"/>
<path fill="{color}" d="M0 22 7 29 0 36-7 29Z"/>
<ellipse cy="1" rx="92" ry="15" fill="#030716" opacity=".72"/>
</g>'''


def edge_art():
    """Décor latéral des en-têtes."""
    body = (light("mist", 1052, 168, 266, 174) + light("blue", 891, 36, 152, 195)
            + particles(47, 21, (871, 14, 312, 169), (DIAMOND, SNOW, LAVENDER), (3, 5, 6))
            + '<g transform="translate(0 240) scale(1 -1)">'
            + wall(1200, 240, 1.65, LAVENDER, True) + crystals(953, 249, .66, True) + '</g>'
            + crystals(1082, 215, 1.55, True) + crystals(981, 249, .84)
            + wall(1200, 240, 1.16, LAVENDER, True) + wall(1200, 240, .65, DIAMOND, True))
    return body, geode("#AA66FA") + glow("mist", AMETHYST, .55) + glow("blue", "#0AA6CB", .37)
