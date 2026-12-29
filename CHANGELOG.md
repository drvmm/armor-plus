# Changelog

The release workflow publishes the section of a version as its release notes.
Update steps for each version are in the [installation guide](docs/installation.md#mettre-à-jour) (in French).

## Unreleased

- The texts of the `/armor menu` window can now be translated: see the `menu-…` messages in `config.yml`. Without a change, the menu stays in French, and an older `config.yml` keeps working.
- Armor+ is now released under the GNU GPL v3.0.
- The README is available in English and in French.

## 3.1.0 (2026-12-28)

First public release, for Paper 26.3 and Java 25. Players do not need any mod.

- `/armor` hides or shows your armor. Protection, enchantments and wear do not change.
- `/armor menu` opens a wardrobe with your last eight outfits and your own creations.
- `/armor wear <name>` puts on an outfit: No helmet, Royal Guard, Shadow, Red City, Blue City, or one you define in `config.yml`. Solar City also needs its resource pack.
- `/armor create <link> [name]` submits a skin or a PNG texture. A moderator approves it, then only its author can wear it.
- Other plugins can read and change a player's outfit with the `ArmorLooks` API.

If you used a private version before this one:

- **From 3.0**: a creation can now be worn only by its author. The folders in `creations/` are renamed at startup, so keep a copy if you may go back to 3.0.
- **From 1 or 2.0**: commands, permissions, settings and outfit names are now in English. Rename your old `config.yml`, restart, then copy your settings into the new file and grant the permissions again.
