"""Textes anglais des visuels du README.

Les visuels sont écrits en français. Le README anglais utilise les mêmes, traduits par la table ENGLISH :

    with english():
        badge(...)     # chaque texte passe par t()

Un texte absent de la table arrête la génération, pour ne jamais publier un visuel à moitié traduit.
"""
from contextlib import contextmanager

SAME = {"Version", "Minecraft", "Java", "Paper", "Client", "GPL-3.0", "Installation", "Permissions", "Configuration", "FAQ",
        "Golem", "Protection"}

ENGLISH = {
    # Bannière et pied de page
    "Plugin Paper": "Paper plugin",
    "Change de style, garde ta protection.": "Change your style, keep your protection.",
    "Une armure en diamant se transforme en tenue Ombre dans une grotte d’améthyste.":
        "Diamond armor turns into the Shadow outfit in an amethyst cave.",

    # Badges et navigation
    "Serveur": "Server",
    "sans mod": "no mod needed",
    "Licence": "License",
    "Commandes": "Commands",
    "Apparences": "Appearances",
    "Création": "Creation",

    # Fonctionnalités
    "Masquer l’armure": "Hide your armor",
    "Montre ton skin tout en gardant tes pièces équipées.": "Show your skin while your armor stays equipped.",
    "Revenir à l’original": "Show the real one",
    "Réaffiche les pièces que tu portes, sans permission particulière.":
        "Bring back the pieces you are wearing. No permission needed.",
    "Enfiler une tenue": "Wear an outfit",
    "Essaie Ombre, en cuir noir avec des ornements en améthyste.": "Try Shadow, black leather with amethyst trims.",
    "Ouvrir le vestiaire": "Open the wardrobe",
    "Retrouve tes huit dernières tenues et tes créations dans le menu.":
        "Find your last eight outfits and your own creations in the menu.",
    "Créer une armure": "Create an armor",
    "Propose un skin ou une texture PNG à partir d’un lien HTTPS.": "Submit a skin or a PNG texture from an HTTPS link.",
    "/armor create <lien>": "/armor create <link>",
    "Garder sa protection": "Keep your protection",
    "Tes enchantements restent actifs et ton armure s’use normalement.":
        "Your enchantments stay active and your armor wears down as usual.",
    "Objet original conservé": "Original item untouched",

    # Galerie
    "Armure réelle": "Real armor",
    "La vraie armure, ici en diamant": "The real armor, here in diamond",
    "Armure cachée": "Hidden armor",
    "Ton skin, armure invisible": "Your skin, invisible armor",
    "Sans casque": "No helmet",
    "Seul le casque disparaît": "Only the helmet disappears",
    "Garde royale": "Royal Guard",
    "Netherite et or": "Netherite and gold",
    "Ombre": "Shadow",
    "Cuir noir et améthyste": "Black leather and amethyst",
    "Cité rouge": "Red City",
    "Cuir rouge et or": "Red leather and gold",
    "Cité bleue": "Blue City",
    "Cuir bleu et quartz": "Blue leather and quartz",
    "Cité solaire": "Solar City",
    "Blanc et or solaire": "White and solar gold",
    "Exemple : un golem de fer": "Example: an iron golem",

    # Illustrations
    "Enchantements": "Enchantments",
    "Durabilité": "Durability",
    "Équipée": "Equipped",
    "Cachée": "Hidden",
    "Personnalisée": "Customized",
    "Armure équipée, cachée puis personnalisée avec le golem. Même protection, mêmes enchantements et usure normale.":
        "Armor equipped, hidden, then customized with the golem. Same protection, same enchantments, normal wear.",
    "Un chapeau": "A hat",
    "Une veste": "A jacket",
    "Une cape": "A cape",
    "devant et derrière": "front and back",
    "Trois tenues de roleplay : un chapeau, une veste et une cape, de face et de dos.":
        "Three roleplay outfits: a hat, a jacket and a cape, front and back.",
}

_translating = False


@contextmanager
def english():
    global _translating
    _translating = True
    try:
        yield
    finally:
        _translating = False


def t(content):
    """Le texte dans la langue en cours. Les commandes et les numéros de version restent tels quels."""
    if not _translating or content in SAME:
        return content
    if content in ENGLISH:
        return ENGLISH[content]
    if (content.startswith("/armor ") and "<" not in content) or not any(map(str.isalpha, content)):
        return content
    raise KeyError(f"Traduction anglaise absente de language.py : {content}")
