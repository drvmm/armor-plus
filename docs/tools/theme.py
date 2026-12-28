"""Tout ce qui se règle à un seul endroit : couleurs, dimensions, versions et chemins."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "docs/assets"
MODELS = ROOT / "docs/modeles"
RENDERS = ASSETS / "armors/renders"
SCREENSHOTS = ASSETS / "screenshots"

MIDNIGHT = "#030716"   # fond principal
NAVY = "#0B1022"       # surfaces
OBSIDIAN = "#151A30"   # cartes
BORDER = "#262D46"
DIAMOND = "#63FFF4"    # accent principal
CYAN = "#34DFEB"
AMETHYST = "#A855F7"
LAVENDER = "#D8ABFF"
SNOW = "#F7FBFF"       # texte principal
SLATE = "#A1ABC4"      # texte secondaire

WIDE = 1200            # largeur des bannières, séparateurs et illustrations


def _gradle(pattern):
    match = re.search(pattern, (ROOT / "build.gradle.kts").read_text("utf-8"))
    if not match:
        raise SystemExit(f"build.gradle.kts : rien ne correspond à {pattern}")
    return match[1]


VERSION = _gradle(r'(?m)^version\s*=\s*"([^"]+)"')
JAVA = _gradle(r"JavaLanguageVersion\.of\((\d+)\)")
MINECRAFT = re.search(r'api-version:\s*"?([\d.]+)',
                      (ROOT / "src/main/resources/plugin.yml").read_text("utf-8"))[1]
