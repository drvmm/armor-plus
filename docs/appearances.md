<p align="center"><img src="assets/branding/header-appearances.svg" width="100%" alt="Apparences"></p>

<p align="center"><a href="../README.fr.md">Accueil</a> · <a href="installation.md">Installation</a> · <a href="commands.md">Commandes</a> · <a href="permissions.md">Permissions</a> · <b>Apparences</b> · <a href="configuration.md">Configuration</a> · <a href="custom-armors.md">Création</a> · <a href="faq.md">FAQ</a></p>

Une apparence ne s’affiche que sur les pièces équipées. Ton choix persiste après déconnexion. Les élytres, les têtes et les citrouilles restent visibles.

[Menu](#le-menu) · [Sans casque](#sans-casque) · [Garde royale](#garde-royale) · [Ombre](#ombre) · [Cité rouge](#cité-rouge) · [Cité bleue](#cité-bleue) · [Cité solaire](#cité-solaire) · [Golem](custom-armors.md#essayer-tout-de-suite)

## Armure réelle ou cachée

Tape `/armor hide` pour montrer ton skin et `/armor show` pour retrouver ton équipement. Si tu portes déjà une tenue, `/armor` revient d’abord à la vraie armure.

<p align="center">
  <img src="assets/armors/real.svg" width="260" alt="Armure réelle en diamant">
  <img src="assets/armors/hidden.svg" width="260" alt="Même joueur avec son armure masquée">
</p>

## Le menu

```
/armor menu
```

<p align="center"><img src="assets/illustrations/menu-zones.svg" width="100%" alt="Le menu Apparence de l'armure et ses trois zones, repérées par la couleur de leur première case."></p>

| Zone | Contenu |
|---|---|
| Jaune, **du serveur** | la vraie armure, l'armure cachée, puis les tenues de `config.yml` auxquelles tu as droit |
| Bleue, **ton historique** | les huit dernières tenues portées, pour y revenir en un clic |
| Verte, **tes créations** | tes armures uniquement, y compris celles qui attendent une validation |

Quand plusieurs pages sont nécessaires, la flèche **Suite** occupe la dernière case. L’historique retient huit tenues distinctes au maximum, hors masquage, puis filtre celles que tu ne peux plus choisir.

La zone verte disparaît si les créations sont désactivées. Une feuille de papier y indique une validation ou un pack en attente. Seul l’auteur peut choisir une création. Les joueurs qui ont chargé ses textures la voient sur lui.

## Les tenues fournies

Cinq tenues sont actives dans `config.yml`. La sixième, Cité solaire, demande un pack supplémentaire. Tu peux modifier ces tenues, les supprimer ou en [ajouter](configuration.md#ajouter-une-tenue). Les cartes utilisent les rendus du projet. Les [captures en jeu](#captures-en-jeu) permettent de les comparer.

### Sans casque

<img src="assets/armors/no-helmet.svg" width="32%" align="right" alt="Un joueur en armure de diamant, sans casque">

```
/armor wear no_helmet
```

Cache uniquement le casque. Les autres pièces gardent leur vraie apparence.

**Accès** : tout le monde.

<br clear="both">

### Garde royale

<img src="assets/armors/royal-guard.svg" width="32%" align="right" alt="Un joueur en armure dorée et jambières de netherite">

```
/armor wear royal_guard
```

Armure d'or à ornements de netherite, jambières de netherite à ornements d'or. Motif `silence`, sans reflet
d'enchantement.

**Accès** : tout le monde.

<br clear="both">

### Ombre

<img src="assets/armors/shadow.svg" width="32%" align="right" alt="Un joueur en cuir noir à ornements d'améthyste">

```
/armor wear shadow
```

Cuir presque noir à ornements d'améthyste. Motif `eye`, sans reflet d'enchantement.

**Accès** : tout le monde.

<br clear="both">

### Cité rouge

<img src="assets/armors/red-city.svg" width="32%" align="right" alt="Un joueur en cuir rouge et casque de fer">

```
/armor wear red_city
```

Cuir rouge à ornements d'or, casque de fer à ornements de redstone. Motif `sentry`.

**Accès** : permission `armorplus.look.red_city`, voir [comment la donner](permissions.md#réserver-une-tenue).

<br clear="both">

### Cité bleue

<img src="assets/armors/blue-city.svg" width="32%" align="right" alt="Un joueur en cuir bleu et casque de fer">

```
/armor wear blue_city
```

Cuir bleu à ornements de quartz, casque de fer à ornements de lapis. Motif `coast`.

**Accès** : permission `armorplus.look.blue_city`, voir [comment la donner](permissions.md#réserver-une-tenue).

<br clear="both">

### Cité solaire

<img src="assets/armors/solar-city.svg" width="32%" align="right" alt="Un joueur avec une armure aux textures personnalisées">

```
/armor wear solar_city
```

Textures dessinées par l'administrateur. Cette tenue est **désactivée par défaut** : elle demande le pack de ressources
du dossier [`example-pack`](../example-pack), décrit [juste en dessous](#dessiner-une-tenue-pour-son-serveur).

**Accès** : permission `armorplus.look.solar_city`.

<br clear="both">

## Dessiner une tenue pour son serveur

Les joueurs créent leurs armures avec [`/armor create`](custom-armors.md). L'administrateur peut aussi proposer ses
propres textures à tous, par le pack de ressources du serveur. [`example-pack`](../example-pack) est un pack complet pour
`solar_city` :

1. Pour essayer Cité solaire, conserve les noms des fichiers fournis. Le modèle `assets/myserver/equipment/solar_city.json` référence deux textures 64 × 32, `humanoid` pour le casque, le plastron et les bottes et `humanoid_leggings` pour les jambières. Pour une autre tenue, duplique ces fichiers et adapte aussi les références dans le JSON.
2. Compresse le contenu du dossier. `./gradlew assemble` le fait dans `build/libs/example-pack.zip`.
3. Héberge le zip et renseigne `resource-pack` et `resource-pack-sha1` dans `server.properties`.
4. Redémarre Paper après la modification de `server.properties`. Décommente `solar_city` sous la clé `looks` existante dans `config.yml` puis tape `/armor reload`.

```yaml
looks:
  solar_city:
    name: "<#E2A82C>Cité solaire"
    icon: golden_chestplate
    restricted: true
    pieces:
      all: { model: "myserver:solar_city", glint: false }
```

> [!WARNING]
> Un joueur qui refuse ce pack voit ces pièces invisibles. `require-resource-pack=true`, dans `server.properties`, le rend
> obligatoire.

## Chapeau, veste et cape

| Tenue à créer | De face | De dos |
|---|:---:|:---:|
| Chapeau de capitaine · casque | ![Chapeau de face](assets/screenshots/rp-chapeau-front.png) | ![Chapeau de dos](assets/screenshots/rp-chapeau-back.png) |
| Veste d’aviateur · plastron | ![Veste de face](assets/screenshots/rp-veste-front.png) | ![Veste de dos](assets/screenshots/rp-veste-back.png) |
| Cape rouge · plastron et jambières | ![Cape de face](assets/screenshots/rp-cape-front.png) | ![Cape de dos](assets/screenshots/rp-cape-back.png) |

Retrouve les textures et la commande de création de chaque tenue dans le [tutoriel de jeu de rôle](custom-armors.md#exemples-pour-le-jeu-de-rôle).

## Captures en jeu

<details>
<summary><b>Voir les captures prises en jeu</b></summary>

<p align="center"><img src="assets/screenshots/menu.png" alt="Capture en jeu du menu Apparence de l'armure"></p>

| Vraie armure | Cachée | Garde royale | Ombre |
|:---:|:---:|:---:|:---:|
| <img src="assets/screenshots/look-real.png" alt="Vraie armure, capture en jeu"> | <img src="assets/screenshots/look-hidden.png" alt="Cachée, capture en jeu"> | <img src="assets/screenshots/look-royal_guard.png" alt="Garde royale, capture en jeu"> | <img src="assets/screenshots/look-shadow.png" alt="Ombre, capture en jeu"> |
| **Cité rouge** | **Cité bleue** | **Cité solaire** | **Création : golem** |
| <img src="assets/screenshots/look-red_city.png" alt="Cité rouge, capture en jeu"> | <img src="assets/screenshots/look-blue_city.png" alt="Cité bleue, capture en jeu"> | <img src="assets/screenshots/look-solar_city.png" alt="Cité solaire, capture en jeu"> | <img src="assets/screenshots/look-golem.png" alt="Création : golem, capture en jeu"> |

</details>

<p align="center"><img src="assets/dividers/fragments.svg" width="100%" alt=""></p>

<p align="center"><a href="permissions.md">← Permissions</a> · <a href="configuration.md">Configuration →</a></p>
