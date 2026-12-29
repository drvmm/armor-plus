<p align="center">
  <img src="docs/assets/en/branding/ArmorPlus.svg" width="100%" alt="Armor+. Change your style, keep your protection.">
</p>

<p align="center">
  <img src="docs/assets/en/badges/version.svg" height="30" alt="Version 3.1.0">
  <img src="docs/assets/en/badges/minecraft.svg" height="30" alt="Minecraft 26.3">
  <img src="docs/assets/en/badges/paper.svg" height="30" alt="Paper server">
  <img src="docs/assets/en/badges/java.svg" height="30" alt="Java 25">
  <img src="docs/assets/en/badges/client.svg" height="30" alt="No client mod needed">
  <a href="LICENSE"><img src="docs/assets/en/badges/license.svg" height="30" alt="License GPL-3.0"></a>
</p>

<p align="center"><b>English</b> · <a href="README.fr.md">Français</a></p>

<p align="center">
  <a href="docs/installation.md"><img src="docs/assets/en/navigation/installation.svg" alt="Installation"></a>
  <a href="docs/commands.md"><img src="docs/assets/en/navigation/commands.svg" alt="Commands"></a>
  <a href="docs/permissions.md"><img src="docs/assets/en/navigation/permissions.svg" alt="Permissions"></a>
  <a href="docs/appearances.md"><img src="docs/assets/en/navigation/appearances.svg" alt="Appearances"></a>
  <a href="docs/configuration.md"><img src="docs/assets/en/navigation/configuration.svg" alt="Configuration"></a>
  <a href="docs/custom-armors.md"><img src="docs/assets/en/navigation/custom-armors.svg" alt="Creating armors"></a>
  <a href="docs/faq.md"><img src="docs/assets/en/navigation/faq.svg" alt="FAQ"></a>
</p>

**Change your style, keep your protection.** On Paper, Armor+ lets you show your skin or wear another outfit without taking your armor off. The server keeps your protection and your enchantments. Your armor wears down as usual.

Put on a piece of armor and type `/armor` to hide it. Type `/armor` again to show it, or open the wardrobe with `/armor menu`. Players have no mod to install.

> [!NOTE]
> This page is in English, but the detailed guides in `docs/` are in French for now. In-game messages, menu texts and outfit names are also in French by default: you can translate them all in [`config.yml`](docs/configuration.md).

<p align="center">
  <img src="docs/assets/en/illustrations/before-after.svg" width="100%" alt="The same player with diamond armor, with hidden armor, then as a golem. Same protection, same enchantments, normal wear.">
</p>

The [golem](docs/custom-armors.md#essayer-tout-de-suite) is an example of a player-made armor. To see it, accept the server resource pack.

## What you can do

<p align="center">
  <a href="docs/commands.md#cacher-et-afficher"><img src="docs/assets/en/features/hide.svg" width="405" alt="Hide your armor: /armor hide"></a>
  <a href="docs/commands.md#cacher-et-afficher"><img src="docs/assets/en/features/show.svg" width="405" alt="Show the real one: /armor show"></a>
  <a href="docs/appearances.md"><img src="docs/assets/en/features/wear.svg" width="405" alt="Wear an outfit: /armor wear shadow"></a>
  <a href="docs/appearances.md#le-menu"><img src="docs/assets/en/features/menu.svg" width="405" alt="Open the wardrobe: /armor menu"></a>
  <a href="docs/custom-armors.md"><img src="docs/assets/en/features/create.svg" width="405" alt="Create an armor: /armor create"></a>
  <a href="docs/faq.md#comment-ça-marche"><img src="docs/assets/en/features/kept.svg" width="405" alt="Keep your protection: the item you wear is never modified"></a>
</p>

<p align="center"><img src="docs/assets/dividers/diamond.svg" width="100%" alt=""></p>

## Appearances

Pick a card to see its pieces and who can wear it. The commands are also listed in the [table below the gallery](#appearance-commands).

<p align="center">
  <a href="docs/appearances.md#armure-réelle-ou-cachée"><img src="docs/assets/en/armors/real.svg" width="272" alt="Real armor"></a>
  <a href="docs/appearances.md#armure-réelle-ou-cachée"><img src="docs/assets/en/armors/hidden.svg" width="272" alt="Hidden armor"></a>
  <a href="docs/appearances.md#sans-casque"><img src="docs/assets/en/armors/no-helmet.svg" width="272" alt="No helmet"></a>
  <a href="docs/appearances.md#garde-royale"><img src="docs/assets/en/armors/royal-guard.svg" width="272" alt="Royal Guard"></a>
  <a href="docs/appearances.md#ombre"><img src="docs/assets/en/armors/shadow.svg" width="272" alt="Shadow"></a>
  <a href="docs/appearances.md#cité-rouge"><img src="docs/assets/en/armors/red-city.svg" width="272" alt="Red City"></a>
  <a href="docs/appearances.md#cité-bleue"><img src="docs/assets/en/armors/blue-city.svg" width="272" alt="Blue City"></a>
  <a href="docs/appearances.md#cité-solaire"><img src="docs/assets/en/armors/solar-city.svg" width="272" alt="Solar City"></a>
  <a href="docs/custom-armors.md#essayer-tout-de-suite"><img src="docs/assets/en/armors/custom.svg" width="272" alt="Your own creation, here a golem"></a>
</p>

### Appearance commands

| Appearance | Command | Default access |
|---|---|---|
| Real armor | `/armor show` | no permission needed |
| Hidden armor | `/armor hide` | everyone |
| No helmet | `/armor wear no_helmet` | everyone |
| Royal Guard | `/armor wear royal_guard` | everyone |
| Shadow | `/armor wear shadow` | everyone |
| Red City | `/armor wear red_city` | [restricted outfit](docs/permissions.md#réserver-une-tenue) |
| Blue City | `/armor wear blue_city` | [restricted outfit](docs/permissions.md#réserver-une-tenue) |
| Solar City | `/armor wear solar_city` | by permission, enabled together with [its resource pack](docs/appearances.md#cité-solaire) |
| Golem | `/armor wear Golem` | [create it first](docs/custom-armors.md#essayer-tout-de-suite), only its author can wear it |

### Hat, jacket and cape

<p align="center"><a href="docs/appearances.md#chapeau-veste-et-cape"><img src="docs/assets/en/illustrations/roleplay.svg" width="100%" alt="Captain's hat, aviator jacket and red cape, front and back."></a></p>

You can create these three outfits with the [PNG templates from the tutorial](docs/custom-armors.md#exemples-pour-le-jeu-de-rôle).

<p align="center"><img src="docs/assets/dividers/amethyst.svg" width="100%" alt=""></p>

## Install it on your server

1. Download [`ArmorPlus.jar`](https://github.com/drvmm/armor-plus/releases/latest/download/ArmorPlus.jar) (stable) or [the latest build of `main`](https://github.com/drvmm/armor-plus/releases/download/dev/ArmorPlus.jar).
2. Put `ArmorPlus.jar` in the `plugins/` folder of **Paper 26.3** and restart the server.
3. In game, put on some armor and run these commands one by one.

```
/armor hide
/armor show
/armor menu
```

By default, players wait one second between two changes. If the menu does not open, check the [permissions](docs/permissions.md) and the [enabled options](docs/configuration.md#choisir-ce-qui-est-activé).

## Main commands

| Goal | Command |
|---|---|
| Hide your armor, or go back to your real equipment | `/armor` |
| Find your last eight outfits | `/armor menu` |
| Wear an outfit | `/armor wear <name>` |
| Submit a PNG texture | `/armor create <link> [name]` |
| Get the textures of player creations | `/armor pack` |
| Review pending creations | `/armor pending` |
| Reload the configuration | `/armor reload` |

[See every command, with examples](docs/commands.md)

## Manage appearances

By default, a moderator approves player creations. To keep only the outfits you defined, set `enabled` to `false` under `creations`. To keep only hiding and showing the real armor, use `custom-armor: false`. Then apply your changes with `/armor reload`.

> [!NOTE]
> A modified client can read the real equipment type. Read about the [display limits](docs/faq.md#limites) before using Armor+ for PvP.

## Help and contributing

- A bug or an idea: [open an issue](https://github.com/drvmm/armor-plus/issues/new/choose), in English or French.
- A security flaw: follow [SECURITY.md](SECURITY.md), without opening a public issue.
- What changed in each version: [CHANGELOG.md](CHANGELOG.md).
- API, build and architecture: [development guide](docs/development.md).

## License

Copyright 2026 drvm. Armor+ is released under the [GNU GPL v3.0](LICENSE). The fonts used in the images are under the [OFL](docs/tools/licences). The outfit renders use Minecraft textures, which belong to Mojang. Armor+ is not an official Minecraft product, and is not approved by or associated with Mojang or Microsoft.

<p align="center">
  <a href="#what-you-can-do"><img src="docs/assets/en/branding/footer.svg" width="100%" alt="Armor+ · Back to the features"></a>
</p>
