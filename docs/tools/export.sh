#!/bin/bash
# Exporte en PNG les visuels à envoyer sur GitHub, Modrinth et Hangar, dans docs/assets/exports/.
# Demande Google Chrome ou Chromium (variable CHROME pour un autre chemin).
set -euo pipefail

assets="$(cd "$(dirname "$0")/../assets" && pwd)"
chrome="${CHROME:-$(command -v google-chrome || command -v chromium)}"
page="$(mktemp --suffix=.html)"
trap 'rm -f "$page"' EXIT
mkdir -p "$assets/exports"

# export_png <nom> <largeur> <hauteur> <html>
export_png() {
  echo "<style>img{vertical-align:top}</style><body style='margin:0;line-height:0;overflow:hidden;font-size:0;background:#030716'>$4</body>" > "$page"
  "$chrome" --headless=new --no-sandbox --disable-gpu --hide-scrollbars --allow-file-access-from-files \
    --force-prefers-reduced-motion --virtual-time-budget=1500 --window-size="$2,$3" \
    --screenshot="$assets/exports/$1.png" "file://$page" 2> /dev/null
  echo "$1.png"
}

image() { echo "<img src='file://$assets/$1.svg' width='$2'>"; }

# Image de partage du dépôt GitHub : la bannière anglaise, centrée dans le format demandé (1 Mo maximum).
export_png social 1280 640 "<div style='padding-top:107px'>$(image en/branding/ArmorPlus 1280)</div>"
export_png icon 512 512 "$(image branding/logo 512)"
export_png banner 1200 400 "$(image branding/ArmorPlus 1200)"
export_png before-after 1200 672 "$(image illustrations/before-after 1200)"
export_png menu 1200 550 "$(image illustrations/menu-zones 1200)"
export_png roleplay 1200 484 "$(image illustrations/roleplay 1200)"
export_png creation 1200 316 "$(image illustrations/creation-flow 1200)"

looks=""
for look in real hidden no-helmet royal-guard shadow red-city blue-city solar-city custom; do looks+="$(image "armors/$look" 400)"; done
export_png looks 1200 1620 "$looks"
