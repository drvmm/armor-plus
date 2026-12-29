<p align="center"><img src="assets/branding/header-configuration.svg" width="100%" alt="Configuration"></p>

<p align="center"><a href="../README.fr.md">Accueil</a> · <a href="installation.md">Installation</a> · <a href="commands.md">Commandes</a> · <a href="permissions.md">Permissions</a> · <a href="appearances.md">Apparences</a> · <b>Configuration</b> · <a href="custom-armors.md">Création</a> · <a href="faq.md">FAQ</a></p>

[Fonctions actives](#choisir-ce-qui-est-activé) · [Tenues](#ajouter-une-tenue) · [Créations](#créations-des-joueurs) · [Messages](#messages)

Modifie `plugins/ArmorPlus/config.yml` à partir du [fichier fourni](../src/main/resources/config.yml). Fusionne les exemples avec les sections existantes pour éviter les clés en double. Applique les changements avec la commande suivante.

```
/armor reload
```

Si le fichier est illisible, la configuration précédente reste active et la console indique l'erreur. Au démarrage, un YAML illisible désactive le plugin. Les réglages absents reprennent leurs valeurs par défaut, sauf les tenues supprimées.

## Choisir ce qui est activé

| Réglage | Ce qui reste disponible |
|---|---|
| par défaut | tout |
| `creations.enabled: false` | cacher, afficher et porter les tenues de la configuration |
| `creations.moderation: false` | tout, et les armures des joueurs sont publiées **sans validation** |
| `custom-armor: false` | `/armor`, `/armor hide`, `/armor show` et la commande administrative `/armor reload` |

Le serveur conserve les fichiers des créations désactivées. Réactive la fonction avec `true` puis `/armor reload`.

## Réglages généraux

```yaml
# false : seulement cacher et afficher l'armure
custom-armor: true

# Secondes entre deux changements d'un même joueur
change-cooldown: 1.0
```

| Réglage | Valeurs | Par défaut | Conséquence |
|---|---|---|---|
| `custom-armor` | `true`, `false` | `true` | `false` retire les tenues, le menu et les créations |
| `change-cooldown` | secondes, décimales permises | `1.0` | `0` supprime l'attente |
| `looks` | liste de tenues | 5 tenues | voir [ci-dessous](#ajouter-une-tenue) |
| `creations` | section | activée | voir [créations des joueurs](#créations-des-joueurs) |
| `messages` | section | en français | voir [messages](#messages) |

Le délai `change-cooldown` concerne tes propres changements via le menu ou les commandes, retour à l’armure réelle compris. Les actions d’administration sur une cible passent directement par le service d’apparences. Le serveur ramène un délai négatif à zéro.

## Ajouter une tenue

Pour essayer cet exemple, ajoute `green_city` sous `looks`, recharge la configuration et donne `armorplus.look.green_city` au joueur. Il peut alors taper `/armor wear green_city`.

```yaml
looks:
  green_city:                       # nom utilisé dans /armor wear : a-z, 0-9, _ et -
    name: "<green>Cité verte"       # nom affiché, avec couleurs MiniMessage
    icon: leather_chestplate        # objet affiché dans le menu
    restricted: true                # demande la permission armorplus.look.green_city
    pieces:
      all:                          # toutes les pièces
        model: leather
        color: "#2E7D32"
        trim: { pattern: wild, material: gold }
        glint: false
      helmet: hidden                # puis les exceptions
```

| Champ sous `looks` | Valeur par défaut | Règle |
|---|---|---|
| Identifiant de la tenue | obligatoire | 1 à 32 caractères parmi `a-z`, `0-9`, `_` et `-`. Le nom `hidden` est réservé. |
| `name` | identifiant | Libellé MiniMessage affiché aux joueurs |
| `icon` | `leather_chestplate` | Objet Minecraft valide pour le menu, hors air |
| `restricted` | `false` | Avec `true`, vérifie aussi `armorplus.look.<nom>` |
| `pieces` | obligatoire | Au moins une pièce doit changer d’apparence |

Si une tenue est invalide, le plugin indique la raison dans la console et charge les autres.

### Pièces

`all` fournit la règle commune. Les clés `helmet`, `chestplate`, `leggings` et `boots` la remplacent chacune pour leur emplacement. Sans règle commune, une pièce omise reste réelle.

Chaque pièce accepte trois formes.

- `hidden` masque la pièce.
- `real` rétablit la vraie pièce, même si `all` contient un modèle.
- Une section avec `model` définit une autre apparence. Sans `color` ni `trim`, la copie affichée perd sa teinte et ses ornements. Si tu ajoutes `trim`, indique à la fois le motif et le matériau.

| Clé | Valeurs |
|---|---|
| `model` | `leather` `copper` `chainmail` `iron` `gold` `diamond` `netherite`, `turtle_scute` (casque), ou un [modèle de pack](appearances.md#dessiner-une-tenue-pour-son-serveur) : `"myserver:city"` |
| `color` | `"#RRGGBB"`, pour `leather` ou un modèle teintable d'un pack |
| `trim.pattern` | `bolt` `coast` `dune` `eye` `flow` `host` `raiser` `rib` `sentry` `shaper` `silence` `snout` `spire` `tide` `vex` `ward` `wayfinder` `wild` |
| `trim.material` | `amethyst` `copper` `diamond` `emerald` `gold` `iron` `lapis` `netherite` `quartz` `redstone` `resin` |
| `glint` | `true` ou `false` : reflet d'enchantement ; sans cette clé, celui du vrai objet |

## Créations des joueurs

```yaml
creations:
  enabled: true           # autorise les armures des joueurs
  moderation: true        # un modérateur valide chaque armure
  max-per-player: 3       # armures par joueur
  max-total: 100          # armures pour tout le serveur
  cooldown: 30            # secondes entre deux essais d'un même joueur
  sites:                  # seuls sites d'où le serveur télécharge
    - textures.minecraft.net
    - i.imgur.com
    - i.ibb.co
    - cdn.discordapp.com
    - media.discordapp.net
    - raw.githubusercontent.com
    - files.catbox.moe
  public-address: ""      # à remplir seulement derrière un proxy
```

| Réglage | Valeurs | Par défaut | Conséquence |
|---|---|---|---|
| `enabled` | `true`, `false` | `true` | `false` coupe `create`, `delete`, `pack`, `pending`, `approve` et `reject` |
| `moderation` | `true`, `false` | `true` | `false` publie chaque armure dès sa création |
| `max-per-player` | nombre entier | `3` | au-delà, le joueur doit supprimer une armure |
| `max-total` | nombre entier | `100` | au-delà, plus personne ne peut créer |
| `cooldown` | secondes entières | `30` | `0` supprime l'attente |
| `sites` | noms de domaine | 7 sites | un lien vers un autre site est refusé |
| `public-address` | URL HTTP ou HTTPS | vide | adresse directe du serveur, utilisée pour envoyer les textures |

Le serveur compte les propositions en attente dans les quotas, ainsi que les envois en cours dans le plafond global. Un quota nul ou négatif bloque les créations concernées. Le délai `cooldown` est ramené à zéro si sa valeur est négative. Une liste `sites: []` refuse tous les hôtes. Autorise le domaine exact du fichier, sans protocole ni chemin.

Laisse `public-address` vide pour utiliser l’adresse de connexion du joueur. Si tu indiques une URL, utilise une base sans barre finale, paramètre ni fragment. Une URL HTTPS nécessite une terminaison TLS qui relaie les requêtes vers le serveur.

Un joueur qui a `armorplus.moderate` n'est soumis ni à `moderation`, ni à `max-per-player`, ni à `cooldown`.

> [!CAUTION]
> N'ajoute jamais une adresse de ton réseau interne à `sites` : les joueurs pourraient la faire visiter par le serveur.

> [!IMPORTANT]
> Derrière un proxy (Velocity, TCPShield...), renseigne `public-address` avec l'adresse directe du serveur, par exemple
> `"http://203.0.113.5:25565"`. Une adresse mal écrite est ignorée, avec un avertissement dans la console.

### Désactiver la validation

```yaml
creations:
  moderation: false
```

Plus personne ne contrôle alors ce que montrent les images : à éviter sur un serveur public. Les armures déjà en attente
le restent : traite-les avec `/armor pending`.

## Messages

Les textes de `messages` utilisent le format [MiniMessage](https://docs.papermc.io/adventure/minimessage/format/). Un message
vide n'est ni envoyé ni affiché. Les clés `menu-…` sont les textes du menu :

```yaml
messages:
  armor-hidden: "<gray>Ton armure est maintenant invisible."
  armor-shown: ""
```

Garde les variables du texte d'origine, comme `<look>` ou `<player>`, surtout dans les boutons cliquables.

<details>
<summary><b>Tous les messages</b></summary>

| Message | Texte par défaut | Variables |
|---|---|---|
| `armor-hidden` | Armure cachée. Elle te protège toujours. | aucune |
| `armor-shown` | Ta vraie armure est visible. | aucune |
| `look-applied` | Tenue appliquée : `<look>` | `<look>` |
| `unknown-look` | Cette tenue n'existe pas. Essaie /armor menu. | aucune |
| `look-restricted` | Cette tenue est réservée. | aucune |
| `too-fast` | Attends un peu avant de changer encore. | aucune |
| `help` | /armor [hide \| show \| wear &lt;nom&gt; \| menu] | aucune |
| `help-simple` | /armor [hide \| show] | aucune |
| `feature-disabled` | Cette fonction est désactivée sur ce serveur. | aucune |
| `no-permission` | Tu n'as pas la permission. | aucune |
| `player-required` | Précise un joueur. | aucune |
| `player-not-found` | Joueur introuvable. | aucune |
| `player-changed` | Apparence de `<player>` modifiée. | `<player>` |
| `player-no-access` | `<player>` n'a pas accès à cette tenue. | `<player>` |
| `config-reloaded` | Configuration rechargée. | aucune |
| `config-invalid` | config.yml est invalide : rien n'a changé, voir la console. | aucune |
| `creation-help` | /armor create &lt;lien https vers un PNG&gt; [nom] [lien des jambières] | aucune |
| `creation-downloading` | Téléchargement de l'image... | aucune |
| `creation-preview` | [Voir l'aperçu] | `<url>` |
| `creation-submitted` | Armure `<name>` envoyée. Elle attend la validation d’un modérateur. | `<name>` |
| `creation-published` | Armure `<name>` publiée ! [La porter] | `<name>` `<id>` |
| `creation-new` | Nouvelle armure : `<name>` par `<author>`. [Charger les textures] | `<name>` `<author>` |
| `creation-rejected` | Ton armure `<name>` a été refusée. | `<name>` |
| `creation-to-review` | Armure à valider : `<name>` par `<author>` [Valider] [Refuser] | `<name>` `<author>` `<id>` `<code>` |
| `creations-pending` | Armures à valider : `<count>` [Voir] | `<count>` |
| `creation-approved` | Armure `<name>` validée. | `<name>` |
| `creation-deleted` | Armure `<name>` supprimée. | `<name>` |
| `creation-replaced` | Cette armure a été remplacée depuis ce message. Revois-la avec /armor pending. | aucune |
| `creation-not-found` | Aucune armure de joueur ne correspond à ce nom. | aucune |
| `creation-pack-prompt` | Textures des armures créées par les joueurs. Sans elles, tu verras les vraies armures. | aucune |
| `creation-pack-sent` | Envoi des textures. Si rien ne se passe, autorise les packs de ressources de ce serveur. | aucune |
| `creation-invalid-link` | Il faut un lien complet commençant par https:// | aucune |
| `creation-site-not-allowed` | Site non autorisé. Sites acceptés : `<sites>` | `<sites>` |
| `creation-download-failed` | Image impossible à récupérer. Il faut un lien direct vers un PNG de 256 Ko au plus. | aucune |
| `creation-invalid-image` | Ce fichier n'est pas une image PNG valide. | aucune |
| `creation-wrong-size` | Mauvaise taille : il faut une texture d'armure 64x32 ou un skin 64x64 (ou x2, x4). | aucune |
| `creation-invalid-leggings` | Avec deux liens, les deux images doivent être des textures d'armure 64x32 (ou x2, x4). | aucune |
| `creation-empty-image` | Cette image ne contient rien à l'emplacement de l'armure. | aucune |
| `creation-invalid-name` | Nom invalide : 2 à 24 lettres sans accent, chiffres, _ ou -. | aucune |
| `creation-name-taken` | Tu as déjà une armure de ce nom, ou le serveur propose une tenue qui le porte. | aucune |
| `creation-ambiguous` | Plusieurs joueurs ont une armure de ce nom. Précise laquelle : `<choices>` | `<choices>` |
| `creation-quota` | Tu as déjà `<maximum>` armures. Supprime-en une avec /armor delete &lt;nom&gt;. | `<maximum>` |
| `creation-server-full` | Le serveur a atteint son nombre maximal d'armures. | aucune |
| `creation-in-progress` | Une création est déjà en cours, réessaie dans un instant. | aucune |
| `creation-disabled` | La création d'armures est désactivée. | aucune |
| `menu-title` | Apparence de l'armure | aucune |
| `menu-server` | Tenues du serveur | aucune |
| `menu-real-armor` | Vraie armure | aucune |
| `menu-hidden` | Armure cachée | aucune |
| `menu-current` | Tenue actuelle | aucune |
| `menu-history` | Dernières tenues portées | aucune |
| `menu-history-empty` | Aucune pour l'instant | aucune |
| `menu-creations` | Mes créations | aucune |
| `menu-creations-empty` | Ajoute la tienne : /armor create &lt;lien&gt; | aucune |
| `menu-pending` | En attente de validation | aucune |
| `menu-unavailable` | Pas encore disponible | aucune |
| `menu-next` | Suite | aucune |
| `menu-page` | Page `<page>` sur `<pages>` | `<page>`, `<pages>` |

</details>

<p align="center"><img src="assets/dividers/fragments.svg" width="100%" alt=""></p>

<p align="center"><a href="appearances.md">← Apparences</a> · <a href="custom-armors.md">Création →</a></p>
