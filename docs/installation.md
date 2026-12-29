<p align="center"><img src="assets/branding/header-installation.svg" width="100%" alt="Installation"></p>

<p align="center"><a href="../README.fr.md">Accueil</a> · <b>Installation</b> · <a href="commands.md">Commandes</a> · <a href="permissions.md">Permissions</a> · <a href="appearances.md">Apparences</a> · <a href="configuration.md">Configuration</a> · <a href="custom-armors.md">Création</a> · <a href="faq.md">FAQ</a></p>

[Prérequis](#1-vérifier-les-prérequis) · [Compilation](#2-obtenir-le-plugin) · [Premier essai](#5-premier-essai) · [Sauvegarde](#sauvegarder) · [Migration](#mettre-à-jour)

## 1. Vérifier les prérequis

| Élément | Version |
|---|---|
| Serveur | Paper 26.3 |
| Java | 25 |
| Joueurs | client sans mod, pack de ressources à accepter pour voir les créations |
| Compilation | JDK 25 et Git, avec le wrapper Gradle fourni |

> [!IMPORTANT]
> Le plugin utilise le code interne du serveur. Il vise **uniquement** Minecraft 26.3 : une autre version demande de le
> [recompiler et de le retester](development.md#passer-à-une-autre-version-de-minecraft).

## 2. Obtenir le plugin

Télécharge le jar compilé, puis [passe à l’installation](#3-linstaller) :

- version stable : [`ArmorPlus.jar`](https://github.com/drvmm/armor-plus/releases/latest/download/ArmorPlus.jar), publiée à chaque tag `vX.Y.Z` ;
- dernière version de `main` : [`ArmorPlus.jar`](https://github.com/drvmm/armor-plus/releases/download/dev/ArmorPlus.jar), recompilée à chaque push.

Les deux sont compilées par le workflow [`build`](../.github/workflows/build.yml) sur un runner auto-hébergé. Il ne se déclenche jamais pour une pull request, pour que le code d’un contributeur externe ne s’exécute pas sur ce serveur.

Pour compiler toi-même la version 3.1.0 :

```bash
git clone https://github.com/drvmm/armor-plus.git
cd armor-plus
./gradlew build
```

Sous Windows, remplace la dernière ligne par `.\gradlew.bat build` dans PowerShell.

La compilation produit `build/libs/ArmorPlus-3.1.0.jar`. Le fichier `example-pack.zip` sert uniquement à [Cité solaire](appearances.md#cité-solaire). Tu peux le laisser de côté pour le premier essai.

## 3. L'installer

1. Arrête le serveur. Pour une [mise à jour](#mettre-à-jour), sauvegarde les données avant de retirer l’ancien JAR.
2. Copie `ArmorPlus.jar` (ou `ArmorPlus-3.1.0.jar` si tu l’as compilé) dans le dossier `plugins/` du serveur.
3. Démarre Paper et surveille la console.

## 4. Vérifier

Au premier démarrage, le plugin crée `plugins/ArmorPlus/config.yml`. Dans la console, `plugins` doit afficher `ArmorPlus`
en vert.

## 5. Premier essai

En jeu, avec une armure sur toi :

```
/armor
/armor menu
```

1. `/armor` cache ton armure. Attends une seconde et retape-la pour la revoir.
2. `/armor menu` ouvre le choix des tenues : clique sur l'une d'elles.

> [!TIP]
> Rien ne change à l'écran ? Une tenue n'habille que les emplacements où tu portes une vraie pièce d'armure.

## 6. Adapter à ton serveur

Modifie `plugins/ArmorPlus/config.yml`, puis applique les changements sans redémarrer :

```
/armor reload
```

- Choisir ce que les joueurs peuvent faire : [configuration](configuration.md#choisir-ce-qui-est-activé).
- Réserver une tenue à une cité ou à un grade : [permissions](permissions.md#réserver-une-tenue).
- Derrière un proxy (Velocity, TCPShield...) : renseigner
  [`creations.public-address`](configuration.md#créations-des-joueurs).

## Sauvegarder

Inclus le dossier `plugins/ArmorPlus/` dans tes sauvegardes : il contient la configuration et, dans `creations/`, les
armures des joueurs. La tenue choisie par un joueur est enregistrée avec ses données de joueur, dans le monde.

## Mettre à jour

Retire l'ancien `.jar` de `plugins/` avant d'ajouter le nouveau, puis redémarre.

<details>
<summary><b>Depuis la 3.0</b></summary>

Rien d'autre à faire. Une création n'est plus portable que par son auteur : les autres joueurs qui la portaient
retrouvent leur vraie armure. Les dossiers de `creations/` sont renommés au démarrage : gardes-en une copie pour pouvoir
revenir à la 3.0.

</details>

<details>
<summary><b>Depuis la 2.0</b></summary>

Les commandes, permissions, réglages et noms de tenues sont passés en anglais. **L'ancien `config.yml` n'est plus lu
correctement.**

1. Renomme l'ancien `config.yml`, puis redémarre pour obtenir le nouveau.
2. Reportes-y tes réglages et tes tenues.
3. Redonne les [permissions](permissions.md), dont les noms ont changé.

Un joueur dont la tenue a changé de nom doit la choisir à nouveau.

</details>

<details>
<summary><b>Depuis la 1</b></summary>

Suis les étapes de la 2.0. Les joueurs doivent en plus refaire leur choix une fois.

</details>

<p align="center"><img src="assets/dividers/fragments.svg" width="100%" alt=""></p>

<p align="center"><a href="../README.fr.md">← Accueil</a> · <a href="commands.md">Commandes →</a></p>
