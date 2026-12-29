<p align="center"><img src="assets/branding/header-development.svg" width="100%" alt="Développement"></p>

<p align="center"><a href="../README.fr.md">Accueil</a> · <a href="installation.md">Installation</a> · <a href="commands.md">Commandes</a> · <a href="permissions.md">Permissions</a> · <a href="appearances.md">Apparences</a> · <a href="configuration.md">Configuration</a> · <a href="custom-armors.md">Création</a> · <a href="faq.md">FAQ</a></p>

## API

Déclare `depend: [ArmorPlus]` dans le `plugin.yml` de ton plugin, puis, depuis le thread principal :

```java
ArmorLooks looks = Bukkit.getServicesManager().load(ArmorLooks.class);

looks.apply(player, "red_city");        // APPLIED, UNKNOWN_LOOK ou FORBIDDEN
looks.apply(player, ArmorLooks.HIDDEN); // cache l'armure
looks.reset(player);                    // réaffiche la vraie
looks.current(player);                  // tenue portée, ou Optional vide
looks.available(player);                // tenues que ce joueur peut porter
```

`apply` vérifie l’accès à une tenue réservée et l’identité de l’auteur d’une création. Comme pour une action administrative ciblée, les permissions de choix personnel (`armorplus.hide`, `armorplus.wear`) et le délai du sélecteur ne sont pas appliqués par cette méthode. Contrôle-les dans ton intégration si le joueur déclenche l’action.

## Architecture

Le serveur garde les vrais objets et réécrit les copies envoyées aux clients.

```mermaid
flowchart LR
    subgraph choix[Choisir une tenue]
        ArmorCommand --> LookSelector
        LookMenu --> LookSelector
        LookSelector --> LookService
    end
    subgraph affichage[L'afficher]
        LookService --> ArmorBroadcaster
        ArmorBroadcaster --> ArmorPacketHandler
        ArmorPacketHandler --> ItemDisguiser
    end
    subgraph creation[Créer une armure]
        ArmorCommand --> CreationCommands
        CreationCommands --> CreationService
        CreationService --> ImageDownloader
        CreationService --> PngReader
        CreationService --> CreationStore
    end
    subgraph textures[Envoyer les textures]
        CreationService --> FileServer
        CreationCommands --> PackSender
        PackSender --> FileServer
    end
```

<details>
<summary><b>Rôle de chaque fichier</b></summary>

| Fichier | Rôle |
|---|---|
| `ArmorCommand`, `LookMenu` | ce que le joueur utilise |
| `MenuPage`, `WornHistory` | pages d'une zone du menu, dernières tenues portées |
| `CreationCommands` | actions sur les armures des joueurs, et leurs messages |
| `Permissions`, `Settings` | permissions et réglages |
| `LookSelector` | délai entre deux changements et messages |
| `LookService` | tenue de chaque joueur : droits, mémorisation, API |
| `look/LookParser` | lit et valide les tenues de `config.yml` |
| `look/ItemDisguiser` | déguise un objet, et retrouve l'original |
| `packet/ArmorPacketHandler` | applique le déguisement aux paquets d'une connexion |
| `packet/ArmorBroadcaster` | renvoie l'armure aux joueurs concernés après un changement |
| `creation/CreationService` | création, validation et suppression des armures des joueurs |
| `creation/ImageDownloader`, `creation/PngReader` | téléchargement et lecture d'une image non fiable |
| `creation/CreationStore`, `creation/Preview` | enregistrement sur disque, aperçu pour les modérateurs |
| `pack/ResourcePack`, `pack/PackSender` | fabrique le pack et retient qui l'a chargé |
| `pack/FileServer`, `pack/HttpRequestHandler` | HTTP sur le port Minecraft, uniquement pour les fichiers publiés |

</details>

En mode créatif, le client renvoie l'objet entier au serveur. La copie envoyée au porteur contient donc une note
(`armorplus:original`) qui permet de rétablir la vraie apparence. Un client peut falsifier cette note : elle n'est
utilisée que pour quatre composants visuels (modèle, ornement, couleur, brillance), jamais pour les statistiques.

## Compiler

Un JDK 25 est nécessaire. Cette commande compile, lance les tests et produit le plugin et le pack d'exemple dans
`build/libs/` :

```bash
./gradlew build
```

### Passer à une autre version de Minecraft

Le plugin utilise le code interne du serveur. Change la version de `paperDevBundle` dans `build.gradle.kts` et
`api-version` dans `plugin.yml`, puis recompile et reteste en jeu.

### Intégration continue et versions

Le workflow [`build.yml`](../.github/workflows/build.yml) tourne sur les machines de GitHub. Pour chaque PR et chaque push
sur `main`, il compile, lance les tests et vérifie la documentation. Un push sur `main` remplace aussi la pré-version `dev`.

Ne rattache pas de machine personnelle au dépôt : comme il est public, une PR externe pourrait y exécuter son code.

Pour publier une version stable :

1. Change `version` dans `build.gradle.kts`, puis relance `python3 docs/tools/build.py` pour les badges.
2. Mets à jour la version dans les `alt` des deux README.
3. Dans [`CHANGELOG.md`](../CHANGELOG.md), remplace `## Unreleased` par `## X.Y.Z (date)`. Cette section devient les notes de la version.
4. Pousse sur `main`, puis pousse le tag `vX.Y.Z`. Le workflow refuse un tag qui ne correspond pas à la version du projet ou qui n'a pas de notes.

## Documentation

Le README existe en [anglais](../README.md) et en [français](../README.fr.md) : modifie toujours les deux. Les autres pages sont en français.

Les SVG sont autonomes. La bannière officielle est conservée à l’identique. Le générateur utilise la bibliothèque standard de Python pour les autres visuels. Depuis la racine du dépôt, lance ces commandes.

```bash
python3 docs/tools/build.py    # régénère les SVG de docs/assets/ et les modèles à colorier
python3 docs/tools/check.py    # compare la documentation au code, vérifie les liens et les images
docs/tools/export.sh           # exporte en PNG les visuels pour GitHub, Modrinth et Hangar (demande Chrome)
```

| Fichier | Rôle |
|---|---|
| `theme.py` | couleurs, dimensions ; les versions sont lues dans le projet |
| `svg.py`, `icons.py` | texte converti en tracés, formes, particules, icônes en pixels |
| `language.py` | textes anglais des visuels du README, enregistrés dans `assets/en/` |
| `components.py` | en-têtes, badges, boutons, cartes, séparateurs, illustrations et pied de page |
| `cavern.py` | parois en blocs, cristaux, socles et lumières de la galerie |
| `templates.py` | modèles `armure.png` et `jambieres.png` |
| `renders.py`, `png.py` | rendus des tenues, à partir des textures du client Minecraft |
| `extract_glyphs.py` | extrait les lettres des polices dans `glyphs.json` (demande `fontTools`) |

- **Bannière**. Le [SVG officiel](assets/branding/ArmorPlus.svg) sert de source au pied de page. Si tu le remplaces, conserve les identifiants `wordmark` et `diamond` et le cadre 2172 × 724, ou adapte `footer()` et la taille de l’export.
- **Changer une couleur ou un texte** : modifie `theme.py`, `build.py` ou `components.py`, puis relance `build.py`. Si le texte apparaît dans le README, ajoute sa traduction dans `language.py` : la génération s'arrête s'il en manque une.
- **Image de partage** : `assets/exports/social.png` s'envoie à la main dans les réglages du dépôt, rubrique « Social preview ».
- **Publier sur Modrinth ou Hangar** : suis [ce guide](platforms/README.md).

Les captures de `docs/assets/screenshots/` ont été prises en jeu. Les lettres viennent de Space Grotesk, Inter et
JetBrains Mono, sous [licence OFL](tools/licences).

<p align="center"><img src="assets/dividers/fragments.svg" width="100%" alt=""></p>

<p align="center"><a href="faq.md">← FAQ</a> · <a href="../README.fr.md">Accueil →</a></p>
