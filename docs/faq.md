<p align="center"><img src="assets/branding/header-faq.svg" width="100%" alt="FAQ"></p>

<p align="center"><a href="../README.fr.md">Accueil</a> · <a href="installation.md">Installation</a> · <a href="commands.md">Commandes</a> · <a href="permissions.md">Permissions</a> · <a href="appearances.md">Apparences</a> · <a href="configuration.md">Configuration</a> · <a href="custom-armors.md">Création</a> · <b>FAQ</b></p>

[Principe](#comment-ça-marche) · [Affichage](#rien-ne-change-en-jeu) · [Erreurs de création](#créer-une-armure) · [Limites](#limites)

## Comment ça marche

<p align="center"><img src="assets/illustrations/how-it-works.svg" width="100%" alt="Le serveur garde la vraie armure, Armor+ change son image dans le paquet envoyé, les joueurs voient l'apparence choisie."></p>

Le serveur conserve l’objet équipé. Il modifie la copie envoyée aux joueurs. Ta protection et tes enchantements restent actifs, et ton armure continue de s’user normalement.

## Questions fréquentes

<details>
<summary><b>Est-ce que je perds de la protection ?</b></summary>

Non. Le serveur calcule toujours les dégâts avec ta vraie armure, même cachée.

</details>

<details>
<summary><b>Les joueurs doivent-ils installer quelque chose ?</b></summary>

Non. Pour voir les armures créées par les joueurs, ils doivent seulement accepter le pack de ressources que le serveur
leur propose.

</details>

<details>
<summary><b>Les autres voient-ils mon apparence ?</b></summary>

Oui. Pour une création de joueur, les personnes sans le pack voient l’armure réelle. Une tenue comme Cité solaire utilise un autre pack, fourni par l’administrateur. Sans ce pack, les pièces correspondantes peuvent être invisibles.

</details>

<details>
<summary><b>Est-ce que mon choix est conservé après une déconnexion ?</b></summary>

Oui, jusqu'à ce que tu en changes ou que tu perdes l'accès à la tenue.

</details>

<details>
<summary><b>Puis-je porter la création d'un autre joueur ?</b></summary>

Non. Une création n'est portable que par son auteur. Tu peux en revanche créer la tienne, même sous le même nom.

</details>

<details>
<summary><b>Puis-je désactiver les armures des joueurs, ou tout sauf cacher et afficher ?</b></summary>

Oui, avec un seul réglage : voir [choisir ce qui est activé](configuration.md#choisir-ce-qui-est-activé).

</details>

## Rien ne change en jeu

<p align="center"><img src="assets/illustrations/pack-notice.svg" width="100%" alt="Recevoir les textures des créations avec /armor pack"></p>

<details>
<summary><b>Pourquoi le menu ou les créations sont-ils indisponibles ?</b></summary>

Vérifie `custom-armor`, puis `creations.enabled` et les [permissions du joueur](permissions.md). Une feuille de papier dans la zone verte signale une validation en attente ou un pack encore en préparation.

</details>

<details>
<summary><b>La tenue ne se voit pas</b></summary>

Porte une vraie armure : une tenue n'habille que les emplacements équipés.

</details>

<details>
<summary><b>Une armure de joueur ressemble à la vraie armure</b></summary>

Tape `/armor pack` et accepte les textures. Si rien ne se passe, autorise les packs de ressources : dans la liste des
serveurs, modifie ce serveur et active cette option.

</details>

<details>
<summary><b>Les textures des créations ne se chargent pour personne</b></summary>

Derrière un proxy, renseigne [`creations.public-address`](configuration.md#créations-des-joueurs) avec l'adresse directe
du serveur, puis tape `/armor reload`.

</details>

<details>
<summary><b>Une tenue <code>myserver:...</code> est invisible</b></summary>

Le joueur n'a pas chargé [le pack de l'administrateur](appearances.md#dessiner-une-tenue-pour-son-serveur).

</details>

<details>
<summary><b>Une tenue du serveur manque dans le menu</b></summary>

Lis la console après `/armor reload` : une tenue mal écrite y est signalée. Si elle est réservée, vérifie la permission
`armorplus.look.<nom>`.

</details>

<details>
<summary><b>Une création n'apparaît pas dans le menu</b></summary>

C'est normal si elle appartient à un autre joueur : chacun ne voit que les siennes.

</details>

## Créer une armure

<details>
<summary><b>Nom déjà utilisé ou plusieurs armures du même nom</b></summary>

Pour une nouvelle création, choisis un nom différent de tes créations et des tenues du serveur. Deux auteurs peuvent partager un nom. Pour modérer la bonne proposition, utilise les boutons de `/armor pending` ou l’identifiant complet proposé par Tab.

</details>

<details>
<summary><b>Envoi déjà en cours, délai ou quota atteint</b></summary>

Le plugin accepte une opération par joueur et huit simultanément sur le serveur. Attends la fin du transfert. Par défaut, laisse 30 secondes entre les demandes et garde au plus trois créations. Les propositions en attente comptent dans la limite. Vérifie aussi le [plafond du serveur](configuration.md#créations-des-joueurs).

</details>

<details>
<summary><b>La texture est vide ou les jambières sont refusées</b></summary>

Vérifie que les zones utiles contiennent des pixels visibles grâce aux [modèles de dessin](custom-armors.md#2-dessiner). Envoie un skin carré seul. Si tu ajoutes un deuxième lien, les deux images doivent être des textures au rapport 2:1.

</details>

<details>
<summary><b>« Image impossible à récupérer »</b></summary>

Utilise un lien direct vers un PNG de 256 Kio au plus. Un lien qui redirige vers un autre est refusé.

</details>

<details>
<summary><b>« Site non autorisé »</b></summary>

Dépose l'image sur un des sites cités par le message. L'administrateur règle cette liste dans
[`creations.sites`](configuration.md#créations-des-joueurs).

</details>

<details>
<summary><b>« Mauvaise taille »</b></summary>

Utilise un skin 64x64 ou une texture 64x32, éventuellement x2 ou x4. Avec deux liens, les deux images doivent être des
textures 64 × 32, 128 × 64 ou 256 × 128.

</details>

<details>
<summary><b>« Il faut un lien complet commençant par https:// »</b></summary>

Copie l'adresse entière de l'image. Avec deux liens, elle a pu être coupée : le tchat limite les commandes à
256 caractères. Utilise des liens plus courts.

</details>

<details>
<summary><b>La tête est toute noire</b></summary>

L'image est sans doute un ancien skin 64x32. Convertis-le d'abord en 64x64.

</details>

<details>
<summary><b>« Cette armure a été remplacée depuis ce message »</b></summary>

La création a été supprimée puis recréée depuis l’affichage du bouton. Retape `/armor pending` pour voir la nouvelle.

</details>

## Limites

- **C'est un effet visuel, pas un secret.** Un client modifié peut encore lire le vrai type d'objet, comme le diamant ou
  le fer.
- **L'inventaire garde l'icône de la vraie armure**, mais l'infobulle cite l'ornement de la tenue.
- **Les élytres, têtes et citrouilles restent visibles.**
- **La forme 3D ne change pas**, seulement le dessin.
- **Une seule version de Minecraft est visée** : la 26.3. Chaque mise à jour demande de
  [recompiler et retester](development.md#passer-à-une-autre-version-de-minecraft) le plugin.
- **Derrière un proxy**, les créations demandent de renseigner `public-address`.

<p align="center"><img src="assets/dividers/fragments.svg" width="100%" alt=""></p>

<p align="center"><a href="custom-armors.md">← Création</a> · <a href="development.md">Développement →</a></p>
