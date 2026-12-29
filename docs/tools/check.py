"""Compare la documentation au code, et vérifie les liens, les ancres et les images.

    python3 docs/tools/check.py

Affiche chaque problème et sort en erreur s'il y en a.
"""
import re
import sys
from pathlib import Path
from urllib.parse import unquote
from xml.etree import ElementTree

from theme import JAVA, MINECRAFT, ROOT, VERSION

DOCS = ROOT / "docs"
ASSETS = DOCS / "assets"
CODE = ROOT / "src/main/java/fr/drvm/armorplus"
READMES = [ROOT / "README.md", ROOT / "README.fr.md"]
PAGES = [*READMES, ROOT / "CHANGELOG.md", ROOT / "SECURITY.md", *sorted(DOCS.glob("*.md")), *sorted((DOCS / "platforms").glob("*.md"))]
# Images sans page : à réutiliser librement, ou exportées pour les plateformes.
UNUSED_ALLOWED = ("branding/logo.svg", "icons/", "backgrounds/", "dividers/", "armors/renders/", "exports/")

problems = []


def without_code(text):
    return re.sub(r"```.*?```", "", text, flags=re.S)


def anchors(page):
    """Ancres que GitHub donne aux titres d'une page."""
    found = set()
    for title in re.findall(r"^#+ (.+)$", without_code(page.read_text()), re.M):
        slug = re.sub(r"[^\w\- ]", "", re.sub(r"[`*]", "", title).strip().lower()).replace(" ", "-")
        number = 0
        while (slug if not number else f"{slug}-{number}") in found:
            number += 1
        found.add(slug if not number else f"{slug}-{number}")
    return found


def check_links():
    used = set()
    for page in PAGES:
        text = without_code(page.read_text())
        links = re.findall(r"\]\(([^)\s]+)\)", text) + re.findall(r'(?:href|src)="([^"]+)"', text)
        for link in links:
            if re.match(r"https?:", link):
                continue
            path, _, anchor = unquote(link).partition("#")
            target = (page.parent / path).resolve() if path else page
            if not target.exists():
                problems.append(f"{page.name} : lien mort {link}")
            elif anchor and anchor not in anchors(target):
                problems.append(f"{page.name} : ancre absente {link}")
            used.add(target)
        for image in re.findall(r"<img [^>]*>", text):
            if "alt=" not in image:
                problems.append(f"{page.name} : image sans texte de remplacement {image}")
    for image in ASSETS.rglob("*.*"):
        name = image.relative_to(ASSETS).as_posix()
        if image not in used and not name.startswith(UNUSED_ALLOWED):
            problems.append(f"image inutilisée : {name}")


def check_translation():
    """Les deux README ont les mêmes sections, les mêmes liens, les mêmes images et les mêmes commandes."""
    outlines = []
    for page in READMES:
        text = page.read_text().replace("docs/assets/en/", "docs/assets/")
        links = set(re.findall(r"\]\(([^)#\s][^)\s]*)\)", text) + re.findall(r'(?:href|src)="([^"#][^"]*)"', text))
        outlines.append({
            "titres": re.findall(r"^(#+) ", without_code(text), re.M),
            "liens": links - {readme.name for readme in READMES},
            "commandes": set(re.findall(r"/armor(?: [a-z]+)?(?: \w+)?", text)),
        })
    for what, english in outlines[0].items():
        french = outlines[1][what]
        if english != french:
            detail = sorted(english ^ french) if isinstance(english, set) else f"{len(english)} et {len(french)}"
            problems.append(f"README : {what} différents entre l'anglais et le français, {detail}")


def check_svg():
    for image in ASSETS.rglob("*.svg"):
        try:
            root = ElementTree.parse(image).getroot()
        except ElementTree.ParseError as error:
            problems.append(f"{image.name} : XML invalide, {error}")
            continue
        ids = {node.get("id") for node in root.iter() if node.get("id")}
        source = image.read_text("utf-8")
        if "animation:" in source and "prefers-reduced-motion" not in source:
            problems.append(f"{image.name} : animation sans alternative statique")
        for ref in re.findall(r'url\(#([^)]+)\)|href="#([^"]+)"', source):
            target = ref[0] or ref[1]
            if target not in ids:
                problems.append(f"{image.name} : référence interne manquante #{target}")
        for element in root.iter():
            tag = element.tag.rpartition("}")[2]
            if tag in ("script", "foreignObject", "text"):
                problems.append(f"{image.name} : balise {tag} à éviter")
            for key, value in element.attrib.items():
                if key.endswith("href") and not value.startswith(("#", "data:")):
                    problems.append(f"{image.name} : ressource externe {value}")


def compare(what, expected, documented):
    for name in sorted(expected - documented):
        problems.append(f"{what} non documentée : {name}")
    for name in sorted(documented - expected):
        problems.append(f"{what} documentée mais absente du code : {name}")


def check_source():
    everything = "\n".join(page.read_text() for page in PAGES)

    switch = (CODE / "ArmorCommand.java").read_text()
    commands = {name for line in re.findall(r"case (.+?) ->", switch) for name in re.findall(r'"([a-z]+)"', line)}
    compare("commande", commands, set(re.findall(r"/armor ([a-z]+)", (DOCS / "commands.md").read_text())))
    for name in set(re.findall(r"/armor ([a-z]+)", everything)) - commands:
        problems.append(f"commande citée mais absente du code : /armor {name}")

    permissions = set(re.findall(r'"(armorplus\.[a-z]+)"', (CODE / "Permissions.java").read_text()))
    page = set(re.findall(r"armorplus\.[a-z]+", (DOCS / "permissions.md").read_text())) - {"armorplus.look"}
    compare("permission", permissions, page)

    manifest = (ROOT / "src/main/resources/plugin.yml").read_text()
    registered = set(re.findall(r"^  (armorplus\.[a-z]+):$", manifest, re.M))
    compare("permission déclarée dans plugin.yml", registered, permissions)
    for page in READMES:
        for label in (f"Version {VERSION}", f"Minecraft {MINECRAFT}", f"Java {JAVA}"):
            if f'alt="{label}"' not in page.read_text():
                problems.append(f"{page.name} : version du badge incorrecte, attendu {label}")
    if not re.search(rf"^## {re.escape(VERSION)} ", (ROOT / "CHANGELOG.md").read_text(), re.M):
        problems.append(f"CHANGELOG.md : aucune section pour la version {VERSION}")
    if f'paperDevBundle("{MINECRAFT}.' not in (ROOT / "build.gradle.kts").read_text():
        problems.append("Le bundle Paper ne correspond pas à la version de plugin.yml")

    config = (ROOT / "src/main/resources/config.yml").read_text()
    reference = (DOCS / "configuration.md").read_text()
    settings, messages = config.split("\nmessages:\n")
    compare("clé de message", set(re.findall(r"^  ([a-z-]+):", messages, re.M)),
            set(re.findall(r"^\| `([a-z-]+)` \|", reference.partition("<details>")[2], re.M)))
    outside_looks = re.sub(r"^looks:\n(?:[ #].*\n|\n)*", "", settings + "\n", flags=re.M)
    for key in re.findall(r"^ *([a-z-]+):", outside_looks, re.M):
        if key not in reference:
            problems.append(f"réglage non documenté : {key}")
    gallery = (DOCS / "appearances.md").read_text()
    for look in re.findall(r"^  (?:# )?([a-z_]+):$", settings.partition("\nlooks:\n")[2], re.M):
        if look != "sites" and look not in gallery:
            problems.append(f"tenue absente de la galerie : {look}")


check_links()
check_translation()
check_svg()
check_source()
print("\n".join(problems) or f"{len(PAGES)} pages vérifiées : aucun problème.")
sys.exit(bool(problems))
