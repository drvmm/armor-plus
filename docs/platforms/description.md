**Change de style, garde ta protection.** Sur Paper 26.3, Armor+ permet aux joueurs de montrer leur skin ou une tenue du serveur pendant que leurs pièces d'armure assurent normalement protection, enchantements et usure. Les clients Minecraft se connectent sans mod.

## Ce que tu peux faire

- **Cacher ton armure** pour montrer ton skin, puis la réafficher : `/armor`
- **Porter une tenue** préparée par le serveur : `/armor wear shadow`
- **Choisir dans un menu**, avec les tenues du serveur, les dernières portées et tes créations : `/armor menu`
- **Créer ta propre armure** à partir d'une image PNG : `/armor create <lien> [nom]`

## Installation

Il faut un serveur **Paper 26.3** et **Java 25**.

1. Copie le fichier `.jar` dans le dossier `plugins/`.
2. Redémarre le serveur.
3. Enfile une armure et tape `/armor`.

## Commandes

| Commande | Effet |
|---|---|
| `/armor` | cache l'armure, ou réaffiche la vraie |
| `/armor hide [joueur]` | cache l'armure |
| `/armor show [joueur]` | réaffiche la vraie armure |
| `/armor menu` | ouvre le choix des tenues |
| `/armor wear <nom> [joueur]` | porte une tenue |
| `/armor create <lien> [nom] [lien des jambières]` | crée ou remplace une armure |
| `/armor delete <nom>` | supprime une création |
| `/armor pack` | charge les textures des créations |
| `/armor pending` | liste les créations à valider |
| `/armor approve <nom>`, `/armor reject <nom>` | accepte ou refuse une création |
| `/armor reload` | relit la configuration |

Cibler un autre joueur avec `[joueur]` demande `armorplus.admin`.

## Permissions

| Permission | Rôle | Par défaut |
|---|---|---|
| `armorplus.hide` | cacher son armure | tous |
| `armorplus.wear` | porter une tenue | tous |
| `armorplus.create` | créer ses armures | tous |
| `armorplus.moderate` | valider, refuser et supprimer les créations | opérateurs |
| `armorplus.admin` | recharger la configuration, agir sur un autre joueur ; donne les quatre autres | opérateurs |
| `armorplus.look.<nom>` | porter la tenue `<nom>`, si elle est réservée | opérateurs |

## Créations des joueurs

Un skin 64x64 suffit : le plugin le découpe en quatre pièces. Seul l'auteur peut porter sa création, mais tout le monde
la voit sur lui. Un modérateur la valide d'abord, sauf si tu désactives cette étape.

Le serveur envoie lui-même les textures par le port Minecraft : ni hébergement, ni port à ouvrir. Les joueurs doivent
accepter le pack de ressources ; sans lui, ils voient la vraie armure.

`creations.enabled: false` coupe les créations. Avec `custom-armor: false`, les joueurs peuvent toujours masquer et réafficher leur équipement. Les administrateurs conservent la commande de rechargement.

## Limites

- L'effet est visuel : un client modifié peut encore lire le vrai type d'armure.
- Les élytres, têtes et citrouilles restent visibles.
- Seul le dessin change, pas la forme 3D.
- Le plugin vise Paper 26.3 uniquement.
- Derrière un proxy, renseigne `creations.public-address`.
