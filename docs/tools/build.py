"""Génère tous les visuels de la documentation : python3 docs/tools/build.py

Les couleurs, les dimensions et les versions viennent de theme.py, les dessins de components.py.
La bannière originale est une source, jamais une sortie du générateur. Les visuels du README existent aussi en anglais,
dans docs/assets/en/, avec les textes de language.py.
"""
import components as c
import templates
from icons import ICONS, icon
from language import english
from svg import document
from theme import ASSETS, DIAMOND, JAVA, LAVENDER, MINECRAFT, VERSION

GREEN, GOLD, RED = "#4BE3A2", "#FFC94D", "#FF6272"

HEADERS = {  # fichier : titre, sous-titre, icône
    "installation": ("INSTALLATION", "De la compilation au premier essai", "chest"),
    "commands": ("COMMANDES", "Les actions de /armor et leurs permissions", "command"),
    "permissions": ("PERMISSIONS", "Qui peut cacher, porter, créer et valider", "key"),
    "appearances": ("APPARENCES", "Les tenues fournies et celles de ton serveur", "chestplate"),
    "configuration": ("CONFIGURATION", "Chaque réglage de config.yml", "redstone"),
    "custom-armors": ("CRÉATION", "Dessiner, publier et porter sa propre armure", "anvil"),
    "faq": ("FAQ", "Les réponses, les limites et les pannes courantes", "book"),
    "development": ("DÉVELOPPEMENT", "API, architecture, build et visuels", "wrench"),
}

NAVIGATION = {
    "installation": ("chest", "Installation", GOLD), "commands": ("command", "Commandes", GOLD),
    "permissions": ("key", "Permissions", GOLD), "appearances": ("chestplate", "Apparences", DIAMOND),
    "configuration": ("redstone", "Configuration", RED), "custom-armors": ("anvil", "Création", GREEN),
    "faq": ("book", "FAQ", LAVENDER),
}

BADGES = {
    "version": ("tag", "Version", VERSION), "minecraft": ("cube", "Minecraft", MINECRAFT),
    "paper": ("paper", "Serveur", "Paper"), "java": ("java", "Java", JAVA), "client": ("player", "Client", "sans mod"),
    "license": ("book", "Licence", "GPL-3.0"),
}

FEATURES = {
    "hide": ("hide", "Masquer l’armure", "Montre ton skin tout en gardant tes pièces équipées.", "/armor hide", DIAMOND),
    "show": ("show", "Revenir à l’original", "Réaffiche les pièces que tu portes, sans permission particulière.", "/armor show", DIAMOND),
    "wear": ("wardrobe", "Enfiler une tenue", "Essaie Ombre, en cuir noir avec des ornements en améthyste.", "/armor wear shadow", LAVENDER),
    "menu": ("chest", "Ouvrir le vestiaire", "Retrouve tes huit dernières tenues et tes créations dans le menu.", "/armor menu", GOLD),
    "create": ("anvil", "Créer une armure", "Propose un skin ou une texture PNG à partir d’un lien HTTPS.", "/armor create <lien>", GREEN),
    "kept": ("shield", "Garder sa protection", "Tes enchantements restent actifs et ton armure s’use normalement.", None, DIAMOND),
}


def readme_files():
    """Les visuels du README, dans la langue en cours."""
    yield "branding/footer", c.footer()
    for name, values in BADGES.items():
        yield f"badges/{name}", c.badge(*values)
    for name, values in NAVIGATION.items():
        yield f"navigation/{name}", c.button(*values)
    for name, values in FEATURES.items():
        yield f"features/{name}", c.feature(*values)
    for name in c.LOOKS:
        yield f"armors/{name}", c.look_card(name)
    yield "illustrations/before-after", c.before_after()
    yield "illustrations/roleplay", c.roleplay()


def files():
    yield from readme_files()
    with english():
        yield "en/branding/ArmorPlus", c.english_banner()
        for name, content in readme_files():
            yield f"en/{name}", content
    yield "branding/logo", c.logo()
    for name, values in HEADERS.items():
        yield f"branding/header-{name}", c.header(*values)
    for name in ICONS:
        yield f"icons/{name}", document(16, 16, name, icon(name, 0, 0, 16))
    for name in ("diamond", "amethyst", "experience", "enchant", "fragments"):
        yield f"dividers/{name}", getattr(c, f"divider_{name}")()
    for name in c.LOOKS:
        yield f"backgrounds/{name}", c.look_background(name)
    for name in ("how_it_works", "creation_flow", "permission_tree", "menu_zones", "pack_notice", "texture_files"):
        yield f"illustrations/{name.replace('_', '-')}", getattr(c, name)()
    for name in templates.TEMPLATES:
        yield f"illustrations/texture-{name}", c.texture_map(name)


def main():
    for name in templates.TEMPLATES:
        templates.write(name)
    count = weight = 0
    for name, content in files():
        path = ASSETS / f"{name}.svg"
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, "utf-8")
        count, weight = count + 1, weight + path.stat().st_size
    print(f"{count} fichiers, {weight // 1024} Kio, version {VERSION}")


if __name__ == "__main__":
    main()
