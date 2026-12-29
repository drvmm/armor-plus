# Security policy

## Supported versions

Only the [latest stable release](https://github.com/drvmm/armor-plus/releases/latest) gets security fixes.

## Report a vulnerability

Please do not open a public issue. Use [**Report a vulnerability**](https://github.com/drvmm/armor-plus/security/advisories/new) instead: only the maintainer can read it. You can write in English or French.

Include the Armor+ and Paper versions, the steps to reproduce the problem, and what an attacker could do with it.

## Where to look first

- **Player images**: `/armor create` downloads a file from a link given by a player. Only HTTPS links to the sites listed in `config.yml` are accepted, redirects are not followed, and the download stops at 256 KiB or 15 seconds.
- **Resource pack server**: textures are sent over HTTP on the Minecraft port. Only published files should be reachable.
- **Creative mode**: the client sends whole items back to the server. A forged item must never change anything but its look.

A modified client that reads the real equipment type is a [known limit](docs/faq.md#limites), not a vulnerability.
