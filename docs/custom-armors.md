<p align="center"><img src="assets/branding/header-custom-armors.svg" width="100%" alt="Création d'armures"></p>

<p align="center"><a href="../README.fr.md">Accueil</a> · <a href="installation.md">Installation</a> · <a href="commands.md">Commandes</a> · <a href="permissions.md">Permissions</a> · <a href="appearances.md">Apparences</a> · <a href="configuration.md">Configuration</a> · <b>Création</b> · <a href="faq.md">FAQ</a></p>

Crée une tenue à partir d’un skin ou d’une texture d’armure. Seul l’auteur peut la porter. Pour la voir sur lui, chaque joueur doit accepter le pack de ressources du serveur.

[Essayer le golem](#essayer-tout-de-suite) · [Dessiner](#2-dessiner) · [Envoyer](#4-envoyer-larmure) · [Modèles à télécharger](#exemples-pour-le-jeu-de-rôle) · [Modérer](#pour-les-modérateurs)

<p align="center"><img src="assets/illustrations/creation-flow.svg" width="100%" alt="Le joueur envoie une image avec /armor create, un modérateur la valide, puis l'auteur porte son armure."></p>

## Essayer tout de suite

<p align="center"><img src="assets/armors/custom.svg" width="268" alt="Golem personnalisé obtenu avec la texture fournie"></p>

Équipe un casque, un plastron et des bottes. Pour reproduire le rendu sans jambières visibles, laisse cet emplacement vide. Envoie le [PNG du golem](modeles/golem.png) avec la commande suivante si `textures.minecraft.net` est autorisé.

```
/armor create https://textures.minecraft.net/texture/1c6cd7202c34e78f3073090349f7d973b288af5e5b7334dd249010b3f27078f9 Golem
```

Une fois la création validée et le pack prêt, accepte les textures puis tape la commande suivante.

```
/armor wear Golem
```

La validation est automatique si tu as `armorplus.moderate` ou si la modération est désactivée. Si le lien est indisponible, télécharge le PNG ci-dessus et [héberge-le sur un site autorisé](#3-mettre-limage-en-ligne).

## 1. Choisir son image

Il faut une image **à plat**, dépliée comme un skin Minecraft. Une photo ou une capture d'écran de l'armure ne marche pas.

| Je veux... | Image à envoyer |
|---|---|
| **utiliser un skin**, le plus simple | le PNG 64x64 du skin, tel quel : il est découpé automatiquement en quatre pièces |
| **dessiner mon armure** | [`armure.png`](modeles/armure.png) colorié : casque, plastron et bottes |
| **dessiner aussi les jambières** | [`jambieres.png`](modeles/jambieres.png) colorié, en second lien |

## 2. Dessiner

Télécharge le modèle, puis dessine sur les zones de couleur. Chacune correspond à une partie du corps.

<p align="center"><img src="assets/illustrations/texture-armure.svg" width="100%" alt="Zones du modèle armure.png : casque, plastron, manches et bottes."></p>

<p align="center"><img src="assets/illustrations/texture-jambieres.svg" width="100%" alt="Zones du modèle jambieres.png : ceinture et jambes."></p>

- Utilise un éditeur qui garde la transparence et la taille exacte.
- Efface ce que tu ne dessines pas : une pièce vide garde l'apparence de la vraie armure.
- Pour plus de détails, travaille en x2 ou x4, par exemple 128x64 ou 256x128 pour une texture.

> [!NOTE]
> Seul le dessin change, pas la forme 3D. Une cape ne flotte pas, et un chapeau ne peut pas avoir de large bord.

### Repères pour dessiner à la main

Sur le modèle 64 × 32, compte les pixels à partir de zéro, depuis le coin supérieur gauche. Les bornes sont incluses. Double ou quadruple les dimensions de chaque zone si tu utilises un modèle agrandi.

| Fichier | Zone | Colonnes | Lignes |
|---|---|---|---|
| `armure.png` | Casque | 0 à 31 | 0 à 15 |
| `armure.png` | Plastron | 16 à 39 | 16 à 31 |
| `armure.png` | Manches | 40 à 55 | 16 à 31 |
| `armure.png` | Bottes | 0 à 15 | 26 à 31 |
| `jambieres.png` | Ceinture | 16 à 39 | 27 à 31 |
| `jambieres.png` | Jambes | 0 à 15 | 16 à 31 |

Pour un premier essai, garde seulement la zone jaune du casque. Efface le reste en conservant la transparence et dessine un bandeau sur la face avant. Tu pourras vérifier en jeu que le plastron reste intact.

## 3. Mettre l'image en ligne

1. Enregistre chaque image en PNG, **256 Kio maximum par fichier**.
2. Dépose-la sur un [site autorisé](configuration.md#créations-des-joueurs), par exemple
   [catbox.moe](https://catbox.moe), qui donne directement le bon lien.
3. Vérifie que le lien HTTPS renvoie directement l’image, sans redirection, identifiants ni port autre que 443.

## 4. Envoyer l'armure

Remplace les arguments entre chevrons par les URL complètes obtenues à l’étape précédente, sans conserver les chevrons.

```
/armor create <URL-du-PNG> Chevalier
```

Avec des jambières, ajoute le second lien. Les deux fichiers doivent alors être des textures au format 64 × 32, 128 × 64 ou 256 × 128.

```
/armor create <URL-du-PNG> Chevalier <URL-des-jambières>
```

- Sans nom, le serveur en choisit un à partir de ton pseudo. Tu peux aussi envoyer deux liens successifs sans nom.
- Le nom fait 2 à 24 caractères : lettres sans accent, chiffres, `_` ou `-`.
- Un autre joueur peut utiliser le même nom, mais personne ne peut prendre celui d'une tenue du serveur.
- Pour tester une variante, choisis un autre nom. `/armor create` ne remplace jamais une création existante.
- Le tchat coupe les commandes à 256 caractères : avec deux images, préfère des liens courts.

<p align="center"><img src="assets/screenshots/chat-author.png" alt="Message du tchat après l'envoi : l'armure attend la validation d'un modérateur"></p>

## 5. La porter

Une fois l'armure validée, tu reçois un bouton **[La porter]**. Elle apparaît aussi dans la zone verte de `/armor menu`.

```
/armor wear Chevalier
```

<p align="center"><img src="assets/illustrations/pack-notice.svg" width="100%" alt="Recevoir les textures avec /armor pack"></p>

Tu vois ta vraie armure à la place ? Tape `/armor pack` et accepte les textures.

<p align="center"><img src="assets/dividers/experience.svg" width="100%" alt=""></p>

## Exemples pour le jeu de rôle

Une création n'est pas forcément une armure complète : l'uniforme d'un métier, la cape d'une maison noble ou le chapeau
d'une guilde suffisent. Le reste garde l'apparence de ce que tu portes.

<p align="center"><img src="assets/illustrations/roleplay.svg" width="100%" alt="Trois tenues vues de face et de dos : un chapeau de capitaine, une veste d'aviateur et une longue cape rouge."></p>

<details>
<summary><b>Voir les captures prises en jeu</b></summary>

| Chapeau, face | Chapeau, dos | Veste, face | Veste, dos | Cape, face | Cape, dos |
|:---:|:---:|:---:|:---:|:---:|:---:|
| <img src="assets/screenshots/rp-chapeau-front.png" alt="Chapeau, face, capture en jeu"> | <img src="assets/screenshots/rp-chapeau-back.png" alt="Chapeau, dos, capture en jeu"> | <img src="assets/screenshots/rp-veste-front.png" alt="Veste, face, capture en jeu"> | <img src="assets/screenshots/rp-veste-back.png" alt="Veste, dos, capture en jeu"> | <img src="assets/screenshots/rp-cape-front.png" alt="Cape, face, capture en jeu"> | <img src="assets/screenshots/rp-cape-back.png" alt="Cape, dos, capture en jeu"> |

</details>

Télécharge les fichiers ci-dessous pour reproduire les tenues illustrées.

<p align="center"><img src="assets/illustrations/texture-files.svg" width="100%" alt="Les fichiers golem.png, chapeau.png, veste.png, cape.png et cape_jambieres.png, agrandis."></p>

| Tenue | Fichier à télécharger | Vraie pièce à porter | Commande, une fois le fichier en ligne |
|---|---|---|---|
| Golem | [`golem.png`](modeles/golem.png) | casque, plastron et bottes | `/armor create <lien de golem.png> Golem` |
| Chapeau | [`chapeau.png`](modeles/chapeau.png) | casque | `/armor create <lien de chapeau.png> Chapeau` |
| Veste | [`veste.png`](modeles/veste.png) | plastron | `/armor create <lien de veste.png> Veste` |
| Cape | [`cape.png`](modeles/cape.png) et [`cape_jambieres.png`](modeles/cape_jambieres.png) | plastron et jambières | `/armor create <lien de cape.png> Cape <lien de cape_jambieres.png>` |

La cape descend jusqu'aux chevilles grâce à sa seconde image, dessinée à l'arrière des jambes. Le golem est un ancien skin
64x32, lu comme une texture d'armure, sans jambières séparées.

## Pour les modérateurs

À la connexion, un message signale les armures à valider. `/armor pending` les affiche :

<p align="center"><img src="assets/screenshots/chat-review.png" alt="Message du tchat : Armure à valider, avec les boutons Voir l'aperçu, Valider et Refuser"></p>

**[Voir l'aperçu]** ouvre l'image de l'armure dans le navigateur :

<p align="center"><img src="assets/screenshots/preview.png" alt="Aperçu d'une armure ouvert par le bouton Voir l'aperçu"></p>

Après la validation, les joueurs sont prévenus et peuvent charger les nouvelles textures :

<p align="center"><img src="assets/screenshots/chat-approved.png" alt="Message du tchat : armure validée, avec un bouton pour charger les textures"></p>

> [!IMPORTANT]
> Aucun outil ne vérifie les droits d'auteur : c'est à toi de refuser une image copiée ou déplacée.

La validation se [désactive](configuration.md#désactiver-la-validation) dans la configuration.

## Ce que fait le serveur

- Il ne contacte que les sites autorisés, en HTTPS et sans suivre de redirection.
- Il vérifie les dimensions avant de décoder l'image, puis la réécrit avant de la distribuer.
- Il envoie lui-même les textures aux joueurs, par le port Minecraft : ni port à ouvrir, ni hébergement. Derrière un
  proxy, il faut renseigner [`public-address`](configuration.md#créations-des-joueurs).
- Un joueur qui refuse le pack de ressources, ou ne l'a pas encore rechargé, voit la vraie armure.

Un message d'erreur à l'envoi ? Voir les [erreurs courantes](faq.md#créer-une-armure).

<p align="center"><img src="assets/dividers/fragments.svg" width="100%" alt=""></p>

<p align="center"><a href="configuration.md">← Configuration</a> · <a href="faq.md">FAQ →</a></p>
