<p align="center"><img src="assets/branding/header-permissions.svg" width="100%" alt="Permissions"></p>

<p align="center"><a href="../README.fr.md">Accueil</a> · <a href="installation.md">Installation</a> · <a href="commands.md">Commandes</a> · <b>Permissions</b> · <a href="appearances.md">Apparences</a> · <a href="configuration.md">Configuration</a> · <a href="custom-armors.md">Création</a> · <a href="faq.md">FAQ</a></p>

<p align="center"><img src="assets/illustrations/permission-tree.svg" width="100%" alt="armorplus.admin inclut armorplus.hide, armorplus.wear et armorplus.create, données à tous, et armorplus.moderate, réservée aux opérateurs."></p>

## Toutes les permissions

Les cinq premiers nœuds sont déclarés dans [`plugin.yml`](../src/main/resources/plugin.yml). Pour une tenue réservée, le plugin vérifie aussi un nœud construit à partir de son identifiant.

| Permission | Rôle | Par défaut | Commandes associées |
|---|---|---|---|
| `armorplus.hide` | Cacher son armure | tous | `/armor`, `/armor hide` |
| `armorplus.wear` | Porter une tenue du serveur ou une de ses créations | tous | `/armor menu`, `/armor wear`, `/armor pack` |
| `armorplus.create` | Proposer ses propres armures | tous | `/armor create` |
| `armorplus.moderate` | Valider, refuser et supprimer les armures des joueurs | opérateurs | `/armor pending`, `/armor approve`, `/armor reject`, `/armor delete` |
| `armorplus.admin` | Recharger la configuration, changer l'apparence d'un autre joueur | opérateurs | `/armor reload`, et `hide`, `show`, `wear` avec un joueur |
| `armorplus.look.<nom>` | Porter la tenue `<nom>`, si elle est réservée | opérateurs | `/armor menu`, `/armor wear <nom>` |

`armorplus.admin` est la permission parente des quatre premières : la donner suffit. Elle ne donne pas les tenues
réservées, qui se règlent une par une.

## Bon à savoir

- `/armor show` ne demande aucune permission : on peut toujours retrouver sa vraie armure.
- Tant que les créations sont activées, un auteur peut supprimer les siennes sans `armorplus.create`.
- Retirer `armorplus.wear` empêche de choisir une nouvelle tenue, mais n'enlève pas celle déjà portée.
- Les armures d'un joueur qui a `armorplus.moderate` sont publiées sans attente, sans délai entre deux essais et sans
  limite par joueur. La limite du serveur (`max-total`) s'applique quand même.

## Réserver une tenue

1. Ajoute `restricted: true` à la tenue dans `config.yml`, puis tape `/armor reload`.
2. Donne `armorplus.look.<nom>` au groupe concerné.

Avec LuckPerms, pour la tenue `red_city` :

```
/lp group red_city permission set armorplus.look.red_city true
```

Avec la configuration fournie, les deux nœuds actifs sont `armorplus.look.red_city` et `armorplus.look.blue_city`. Si tu actives [Cité solaire](appearances.md#cité-solaire), ajoute `armorplus.look.solar_city` au groupe concerné.

Le serveur revérifie l’accès tous les 600 ticks, soit environ 30 secondes à 20 TPS. Si le joueur perd le droit à sa tenue, sa vraie armure réapparaît. Le choix reste enregistré et peut redevenir visible si le droit revient.

## Exemples avec LuckPerms

Réserver la création d'armures aux VIP :

```
/lp group default permission set armorplus.create false
/lp group vip permission set armorplus.create true
```

Laisser les modérateurs valider les armures sans être opérateurs :

```
/lp group moderator permission set armorplus.moderate true
```

<p align="center"><img src="assets/dividers/fragments.svg" width="100%" alt=""></p>

<p align="center"><a href="commands.md">← Commandes</a> · <a href="appearances.md">Apparences →</a></p>
