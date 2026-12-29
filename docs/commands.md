<p align="center"><img src="assets/branding/header-commands.svg" width="100%" alt="Commandes"></p>

<p align="center"><a href="../README.fr.md">Accueil</a> · <a href="installation.md">Installation</a> · <b>Commandes</b> · <a href="permissions.md">Permissions</a> · <a href="appearances.md">Apparences</a> · <a href="configuration.md">Configuration</a> · <a href="custom-armors.md">Création</a> · <a href="faq.md">FAQ</a></p>

`/armor` est la seule commande racine. Remplace les arguments entre `< >`, omets ceux entre `[ ]` si tu n’en as pas besoin et retire les délimiteurs. **Tab** propose les actions activées et autorisées.

[Affichage](#cacher-et-afficher) · [Tenues](#choisir-une-tenue) · [Création](#créer-une-armure) · [Modération](#valider-les-créations) · [Administration](#administrer) · [Console](#depuis-la-console)

<details>
<summary><b>Aide-mémoire des permissions</b></summary>

- `armorplus.hide` autorise `/armor hide` et le masquage via `/armor`. Pour revenir à l’équipement réel, `/armor show` reste libre.
- `armorplus.wear` ouvre le menu, permet de porter une tenue autorisée et de redemander les textures.
- `armorplus.create` permet de proposer un PNG. L’auteur peut supprimer ses propres créations quand la fonction est active.
- `armorplus.moderate` donne accès aux propositions et à la suppression des créations de tous les joueurs.
- `armorplus.admin` inclut ces quatre droits et permet de cibler un joueur ou de recharger la configuration.

</details>

## Cacher et afficher

| Commande | Description | Arguments | Permission | Exemple |
|---|---|---|---|---|
| `/armor` | Retire la tenue active ou masque l’armure réelle | aucun | `armorplus.hide` pour cacher | `/armor` |
| `/armor hide` | Cache l'armure | aucun | `armorplus.hide` | `/armor hide` |
| `/armor show` | Réaffiche la vraie armure | aucun | aucune | `/armor show` |

```
/armor
/armor hide
/armor show
```

Attends une seconde entre deux changements avec les réglages par défaut. `/armor show` reste soumis à ce délai.

## Choisir une tenue

| Commande | Description | Arguments | Permission | Exemple |
|---|---|---|---|---|
| `/armor menu` | Ouvre le [menu des tenues](appearances.md#le-menu) | aucun | `armorplus.wear` | `/armor menu` |
| `/armor wear <nom>` | Porte une tenue du serveur ou une de tes créations | nom de la tenue | `armorplus.wear`, plus `armorplus.look.<nom>` si elle est réservée | `/armor wear shadow` |

```
/armor menu
/armor wear royal_guard
```

## Créer une armure

| Commande | Description | Arguments | Permission | Exemple |
|---|---|---|---|---|
| `/armor create <lien> [nom] [lien des jambières]` | Envoie une [armure dessinée](custom-armors.md) | URL HTTPS du PNG, nom de 2 à 24 caractères, URL du PNG des jambières | `armorplus.create` | [Golem](custom-armors.md#essayer-tout-de-suite) |
| `/armor delete <nom>` | Supprime une de tes armures | nom de l'armure | en être l'auteur | `/armor delete Golem` |
| `/armor pack` | Renvoie les textures des armures de joueurs | aucun | `armorplus.wear` | `/armor pack` |

Avec deux images, tu peux aussi omettre le nom et coller directement le second lien après le premier. Le serveur choisit alors un nom libre à partir de ton pseudo. Pour essayer avec une seule image, utilise cette commande.

```
/armor create https://textures.minecraft.net/texture/1c6cd7202c34e78f3073090349f7d973b288af5e5b7334dd249010b3f27078f9 Golem
```

Une fois la création approuvée et le pack prêt, utilise `/armor wear Golem`. La [procédure complète](custom-armors.md#4-envoyer-larmure) explique comment fournir des jambières séparées.

Deux joueurs peuvent donner le même nom à leur armure : `/armor wear golem` désigne alors, pour chacun, la sienne.

## Valider les créations

| Commande | Description | Arguments | Permission | Exemple |
|---|---|---|---|---|
| `/armor pending` | Liste les armures à valider, dix au plus | aucun | `armorplus.moderate` | `/armor pending` |
| `/armor approve <nom> [code]` | Publie une armure en attente | nom, code du bouton facultatif | `armorplus.moderate` | `/armor approve Golem` |
| `/armor reject <nom> [code]` | Supprime une proposition et prévient l’auteur connecté | nom, code du bouton facultatif | `armorplus.moderate` | `/armor reject Golem` |
| `/armor delete <nom>` | Supprime l'armure de n'importe quel joueur | nom de l'armure | `armorplus.moderate` | `/armor delete Golem` |

Commence par `/armor pending`. Après avoir vérifié l’image, choisis **une seule** des deux actions.

```
/armor approve Chevalier
```

```
/armor reject Chevalier
```

`/armor pending` affiche des boutons cliquables, plus simples que les commandes :

<p align="center"><img src="assets/screenshots/chat-review.png" alt="Message du tchat : Armure à valider, avec les boutons Voir l'aperçu, Valider et Refuser"></p>

Les boutons **Valider** et **Refuser** ajoutent un code. Si la création a été supprimée puis recréée, le bouton périmé est refusé. Une commande tapée à la main, sans code, agit sur l'image actuelle.

Quand plusieurs joueurs ont une armure du même nom, le plugin affiche les noms complets, comme `golem.1a2b3c4d`. La
touche Tab les propose.

## Administrer

| Commande | Description | Arguments | Permission | Exemple |
|---|---|---|---|---|
| `/armor hide <joueur>` | Cache l'armure d'un joueur | joueur connecté | `armorplus.admin` et `armorplus.hide` | `/armor hide Steve` |
| `/armor show <joueur>` | Réaffiche la vraie armure d'un joueur | joueur connecté | `armorplus.admin` | `/armor show Steve` |
| `/armor wear <nom> <joueur>` | Change la tenue d'un joueur | nom de la tenue, joueur connecté | `armorplus.admin` et `armorplus.wear` | `/armor wear shadow Steve` |
| `/armor reload` | Relit `config.yml` | aucun | `armorplus.admin` | `/armor reload` |

```
/armor hide Steve
/armor wear shadow Steve
/armor reload
```

Même un administrateur ne peut pas donner une tenue réservée à un joueur qui n'y a pas droit, ni la création d'un joueur à
un autre.

## Depuis la console

Dans la console, retire le `/` initial. Pour `hide`, `show` et `wear`, précise un joueur connecté. La modération et `reload` fonctionnent sans cible joueur avec les permissions nécessaires. La commande seule, `menu`, `create` et `pack` exigent un joueur en jeu.

```
armor wear royal_guard Steve
```

## Ce que propose la touche Tab

| Un joueur | Un modérateur |
|:---:|:---:|
| <img src="assets/screenshots/completion-player.png" alt="Complétion d'un joueur"> | <img src="assets/screenshots/completion-moderator.png" alt="Complétion d'un modérateur"> |

Minecraft affiche dix lignes à la fois : fais défiler la liste pour voir la suite.

> [!NOTE]
> Une commande indisponible l'est peut-être par réglage : voir
> [ce qui est activé](configuration.md#choisir-ce-qui-est-activé).

<p align="center"><img src="assets/dividers/fragments.svg" width="100%" alt=""></p>

<p align="center"><a href="installation.md">← Installation</a> · <a href="permissions.md">Permissions →</a></p>
