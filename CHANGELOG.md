# Nouveautés · Changelog

🇫🇷 Français, puis 🇬🇧 English.

## 1.6.1

### Portions, maintien au chaud et liste de courses

* **Recalcul des portions** : sur une fiche recette, les boutons − et + changent le nombre de
  personnes (de 1 à 12). Les quantités de la liste, les pesées et les quantités écrites dans les
  étapes (« 200 g de farine ») suivent ; les temps, vitesses et températures ne changent pas. Un
  avertissement s'affiche si l'on dépasse les 3 litres utiles du bol.
* **Maintien au chaud** : à la fin de la dernière cuisson chaude d'une recette, Camybrith propose de
  garder le plat au chaud à 70 °C pendant 15, 30 ou 60 minutes. Rien ne part sans appui. Sur le
  Smart, c'est le programme « Mijoter » (remue de temps en temps) ; sur le Connect, vitesse 1 en sens
  inverse.
* **Liste de courses** : bouton « Courses » sur une fiche recette (avec les portions choisies), et
  écran « Courses » depuis les recettes. Les ingrédients de plusieurs recettes sont regroupés et
  additionnés (« 250 g » + « 0,3 kg » de farine = « 550 g »), on coche ce qu'on a déjà, et la liste
  passe sur le téléphone par QR code. Home Assistant reçoit aussi la liste (capteur *Shopping list*).

### Recettes de la communauté

* **Recettes de la communauté** : Réglages › Recettes Lidl › « Inclure les recettes de la communauté »
  ajoute les recettes publiées par les membres de monsieur-cuisine.com, étiquetées « Communauté ».
  Désactivé par défaut. Merci à @ShonoxyX (issue #8).
* **Abandonner une recette** : nouvelle croix sur la carte « En cours » de l'accueil (issue #7).

### Corrections

* **Monsieur Cuisine Connect** : la molette est reconnue sans réglage, et une option remet dans le bon
  sens un capteur de bol inversé (Réglages › Sécurité). Merci à @theTitanhunter (issue #26).
* **Éditeur de recettes** : les fichiers envoyés avec `adb push` sont tous repris, quelle que soit leur
  date. Un fichier trop gros ou illisible est ignoré et noté au journal au lieu de bloquer l'éditeur,
  et l'appli dispose de plus de mémoire. Merci à @ShonoxyX (issue #15).
* **Horloge de l'accueil** : plus de plantage possible juste après une mise à jour (issue #15).
* **Installation** : `installer.sh` bloque les mises à jour système de Lidl, qui effaceraient le root ;
  la clé ADB créée sous Windows est bien lue ; une coupure de courant juste après l'installation ne la
  fait plus perdre (issue #7).

🇬🇧

### Servings, keep warm and shopping list

* **Servings**: on a recipe page, the − and + buttons change the number of people (1 to 12). Ingredient
  amounts, weighing targets and amounts written in the steps ("200 g flour") follow; times, speeds and
  temperatures stay the same. A warning shows when the bowl's 3 usable litres would be exceeded.
* **Keep warm**: when a recipe's last hot cooking step ends, Camybrith offers to keep the dish warm at
  70 °C for 15, 30 or 60 minutes. Nothing starts without a tap. On the Smart it uses the "Slow cook"
  program (stirs from time to time); on the Connect, speed 1 in reverse.
* **Shopping list**: "Shopping" button on a recipe page (with the chosen servings), and a "Shopping"
  screen from the recipes. Ingredients from several recipes are grouped and added up ("250 g" +
  "0.3 kg" flour = "550 g"), you tick what you already have, and the list goes to your phone with a QR
  code. Home Assistant also receives the list (*Shopping list* sensor).

### Community recipes

* **Community recipes**: Settings › Lidl recipes › "Include community recipes" adds the recipes published
  by members of monsieur-cuisine.com, tagged "Community". Off by default. Thanks to @ShonoxyX (issue #8).
* **Discard a recipe**: new cross on the "In progress" card of the home screen (issue #7).

### Fixes

* **Monsieur Cuisine Connect**: the knob works without any setting, and an option corrects an inverted
  bowl sensor (Settings › Safety). Thanks to @theTitanhunter (issue #26).
* **Recipe editor**: files sent with `adb push` are all picked up, whatever their date. A file that is too
  big or unreadable is skipped and logged instead of blocking the editor, and the app gets more memory.
  Thanks to @ShonoxyX (issue #15).
* **Home screen clock**: no more possible crash right after an update (issue #15).
* **Installation**: `installer.sh` blocks Lidl's system updates, which would remove the root; an ADB key
  created on Windows is read properly; a power cut right after installing no longer loses it (issue #7).

## 1.6.0

### Mon frigo, programmes et Home Assistant

* **Mon frigo** (en français seulement) : touche ce que tu as, rayon par rayon, et l'appli montre
  les recettes dont tous les ingrédients sont sélectionnés, puis celles où il manque une ou deux
  choses. Accès depuis l'accueil, où les favoris restent à un appui. Merci à @pierredf31-tech
  (PR #24), d'après Bae best bae cuisine (@rhaiza93).
* **Programmes** : garde le doigt sur − ou + pour changer la durée plus vite. L'heure de fin estimée
  s'affiche sous la durée, préchauffage compris. Merci à @miguelangellv (PR #18).
* **Home Assistant** : une carte pour le tableau de bord, avec la recette guidée, le bol et la
  balance. Elle lit les capteurs et n'envoie rien au robot. Installation dans
  [docs/HOME-ASSISTANT.md](https://github.com/Tidusneo/camybrith-cooking/blob/main/docs/HOME-ASSISTANT.md).
  Merci à @pierredf31-tech (PR #25).
* **Son « compte »** (facultatif, à fournir toi-même) : un compte à rebours qui se termine pile avec
  le programme. Voir
  [les sons personnels](https://github.com/Tidusneo/camybrith-cooking/blob/main/personnalisation/sons/LISEZMOI.md).
* **Recevoir les bêtas** : une option dans *Réglages › Mises à jour* pour essayer les nouveautés
  avant tout le monde. Désactivée par défaut.
* **Allemand** : traductions corrigées. Merci à @theTitanhunter (PR #27).

🇬🇧

### My fridge, programmes and Home Assistant

* **My fridge** (French only for now): pick what you have, aisle by aisle, and see the recipes whose
  ingredients are all selected, then those missing one or two things. It opens from the home screen,
  where favourites stay one tap away. Thanks to @pierredf31-tech (PR #24), adapted from Bae best bae
  cuisine (@rhaiza93).
* **Programmes**: hold − or + to change the duration faster. The estimated end time is shown below
  the duration, preheating included. Thanks to @miguelangellv (PR #18).
* **Home Assistant**: a dashboard card with the guided recipe, the bowl and the scale. It reads the
  sensors and sends nothing to the robot. Setup in
  [docs/HOME-ASSISTANT.en.md](https://github.com/Tidusneo/camybrith-cooking/blob/main/docs/HOME-ASSISTANT.en.md).
  Thanks to @pierredf31-tech (PR #25).
* **"compte" sound** (optional, bring your own): a countdown that ends exactly with the programme. See
  [custom sounds](https://github.com/Tidusneo/camybrith-cooking/blob/main/personnalisation/README.en.md).
* **Get beta versions**: an option in the update settings to try new features early. Off by default.
* **German**: corrected translations. Thanks to @theTitanhunter (PR #27).

## 1.5.5

### Pesée, veille et Home Assistant

* **Pesée à plusieurs quantités** : la fenêtre ne passe plus toute seule à la quantité suivante.
  Quand la quantité est atteinte, le bouton « Ensuite » est mis en avant, et c'est toi qui valides :
  tu peux encore ajouter ou retirer quelques grammes. Merci à @ShonoxyX (issue #21).
* **Thème automatique** : l'écran ne se rallume plus à 7 h et à 20 h. Le changement de thème attend
  le prochain réveil, et une reconstruction de l'interface ne compte plus comme un réveil. Merci à
  @ShonoxyX pour le diagnostic (issue #20).
* **Home Assistant** : la recette guidée en cours est publiée en MQTT (titre, état, étape, texte de
  l'étape et photo). Merci à @miguelangellv (PR #12).
* **Guide** : écran « Swipe to Unlock » de TWRP (sans danger), choix de l'écran d'accueil après
  l'animation, fenêtre « Autoriser le débogage ? ». Merci à @pierredf31-tech (issue #19).
* **Smart C1** : le README renvoie vers le suivi de la méthode de root de la communauté.

🇬🇧

### Weighing, sleep and Home Assistant

* **Multi-quantity weighing**: the popup no longer moves to the next quantity on its own. Once the
  quantity is reached, the "Next" button is highlighted and you confirm it yourself, so you can still
  add or remove a few grams. Thanks to @ShonoxyX (issue #21).
* **Automatic theme**: the screen no longer wakes up at 7:00 and 20:00. The theme switch waits for
  the next wake-up, and rebuilding the interface no longer counts as a wake-up. Thanks to @ShonoxyX
  for the diagnosis (issue #20).
* **Home Assistant**: the guided recipe in progress is published over MQTT (title, state, step,
  step text and photo). Thanks to @miguelangellv (PR #12).
* **Guide**: TWRP "Swipe to Unlock" screen (safe), choosing the home app after the boot animation,
  the "Allow USB debugging?" dialog. Thanks to @pierredf31-tech (issue #19).
* **Smart C1**: the README links to the community's root method tracking.

## 1.5.4

### Molette, vapeur et sous-vide

* La molette filtre les crans parasites qui partent dans le sens inverse quand on tourne vite, sans perdre une vraie inversion rapide. Merci à @Silverquark (PR #11).
* La vapeur peut préchauffer 10 minutes avant de démarrer son minuteur. Le sous-vide affiche son préchauffage, le met en pause avec le programme et le saute si le bol est déjà à température.
* Merci à @Silverquark d'avoir signalé le problème du préchauffage vapeur et contribué aux corrections vapeur/sous-vide (PR #13).

🇬🇧

### Knob, steam and sous-vide

* Stray reverse steps are filtered when turning the knob quickly, while genuine fast reversals keep all their steps. Thanks to @Silverquark (PR #11).
* Steam can preheat for 10 minutes before its cooking timer starts. Sous-vide now shows preheating, pauses it with the program, and skips it when the bowl is already at target temperature.
* Thanks to @Silverquark for reporting the missing steam preheat behavior and contributing the steam/sous-vide fixes (PR #13).

## 1.5.3

### Molette plus fiable

* Les crans parasites qui partent brièvement dans le sens inverse quand on tourne vite sont filtrés,
  sans perdre une vraie inversion rapide. Merci à @Silverquark (PR #11).

🇬🇧

### More reliable knob

* Brief stray steps in the opposite direction are filtered when turning quickly, while genuine fast
  reversals keep all their steps. Thanks to @Silverquark (PR #11).

## 1.5.2

### Balance : réveils d'écran, suite

* En plus du filtre de la 1.5.1, un réveil « balance » n'est compté qu'après deux lectures qui
  confirment le même changement. Un pic d'un instant, même avec une valeur d'apparence réaliste, ne
  réveille plus l'écran au repos. Toujours grâce au suivi de @ShonoxyX (issue #2).

🇬🇧

### Scale: screen wakes, continued

* On top of the 1.5.1 filter, a "scale" wake is only counted after two readings confirm the same
  change. A one-off spike, even with a realistic-looking value, no longer wakes the screen at rest.
  Still thanks to @ShonoxyX's follow-up (issue #2).

## 1.5.1

### Balance plus fiable

* L'appli ignore maintenant les poids irréalistes (au-delà de 10 kg ou en dessous de −1 kg) venus
  d'une trame parasite de la base, et garde le dernier poids valable. Fini l'écran qui se rallumait
  tout seul au repos, et la pesée, l'écran Balance et l'envoi MQTT ne sautent plus sur un pic d'un
  instant. Diagnostic détaillé et piste du correctif par @ShonoxyX (issue #2), merci à lui !

🇬🇧

### More reliable scale

* The app now ignores implausible weights (over 10 kg or below −1 kg) from a stray board frame and
  keeps the last valid weight. No more screen waking up on its own at rest, and weighing, the Scale
  screen and the MQTT export no longer jump on a one-off spike. Detailed diagnosis and fix lead by
  @ShonoxyX (issue #2), thanks!

## 1.5.0

### ⭐ Éditeur de recettes, depuis ton téléphone ou ton ordinateur

**Écris tes recettes dans un navigateur, elles arrivent sur le robot.** Active l'éditeur dans
*Réglages › Éditeur de recettes*, scanne le QR code avec ton téléphone : c'est tout.

| | |
|---|---|
| <img src="https://raw.githubusercontent.com/Tidusneo/camybrith-cooking/main/docs/images/editeur-reglages.png" width="420"> | <img src="https://raw.githubusercontent.com/Tidusneo/camybrith-cooking/main/docs/images/editeur-liste.png" width="200"> <img src="https://raw.githubusercontent.com/Tidusneo/camybrith-cooking/main/docs/images/editeur-pesee.png" width="200"> |
| Sur le robot : le QR code et la clé d'accès | Sur le téléphone : tes recettes et leurs étapes |

* **Créer, modifier, supprimer** tes recettes : ingrédients, étapes avec le réglage du robot ou
  une pesée, photo.
* **Importer depuis un lien** : colle l'adresse d'une recette, le robot récupère le titre, les
  ingrédients et les étapes. Pour les recettes écrites pour le Thermomix (Cookomix, Yummix…), les
  réglages sont convertis automatiquement pour le Monsieur Cuisine Smart. Pour les autres sites,
  la conversion est partielle : tu choisis toi‑même les réglages du robot.
* **Coller une recette** : même conversion à partir d'un texte copié.
* **Conversion soignée** : « Mettre 100 g de farine » devient une pesée guidée, les étapes au four
  restent des étapes sans le robot, et « Thermomix » devient « robot ». Tu relis tout avant
  d'enregistrer, avec les réglages adaptés marqués « à vérifier ».
* **Aperçu « Sur le robot »** : ce que le robot fera vraiment de chaque étape. Un réglage
  impossible ne pourra jamais être lancé.
* **Accès protégé** : désactivé par défaut, clé aléatoire dans le QR code, blocage après 10
  mauvaises clés. Fonctionne uniquement sur ton Wi‑Fi, sans compte.

| | |
|---|---|
| <img src="https://raw.githubusercontent.com/Tidusneo/camybrith-cooking/main/docs/images/recette-importee.png" width="420"> | <img src="https://raw.githubusercontent.com/Tidusneo/camybrith-cooking/main/docs/images/pesee-importee.png" width="420"> |
| Une recette Cookomix importée par lien, avec ses pesées | La pesée guidée sur le robot |

Les recettes de l'éditeur s'affichent dans l'onglet **Thermomix** du robot, avec un filtre
**Éditeur** pour les retrouver d'un coup d'œil.

<img src="https://raw.githubusercontent.com/Tidusneo/camybrith-cooking/main/docs/images/onglet-editeur.png" width="420">

Éditeur proposé et programmé par @miguelangellv, merci à lui ! Mode d'emploi :
[docs/RECETTES.md](docs/RECETTES.md).

### 🇩🇪 L'appli parle allemand

*Réglages › Langue › Deutsch*. Les recettes Lidl arrivent alors en allemand.

<img src="https://raw.githubusercontent.com/Tidusneo/camybrith-cooking/main/docs/images/accueil-deutsch.png" width="420">

### Monsieur Cuisine Smart C1 (carte Allwinner R818)

L'appli sait maintenant piloter le Smart C1, grâce au travail de @topes1. Il n'existe pas
encore de méthode publique pour rooter un C1 : pour l'instant, ça ne concerne que les robots déjà
rootés.

### Plus solide

* Après une installation manuelle, la version rapide vérifie qu'Android l'a bien préparée, et le
  fait elle‑même sinon (écran « Préparation de l'appli… » une ou deux minutes). Fini l'appli qui
  redémarre en boucle.
* Plus de fausse alerte « Anomalie du compilateur » en changeant de langue.
* Après une mise à jour, le téléphone charge automatiquement la nouvelle version de l'éditeur.

> Mise à jour directement depuis le robot, *Réglages › Mises à jour*.

🇬🇧

### ⭐ Recipe editor, from your phone or computer

**Write your recipes in a browser, they land on the robot.** Turn the editor on in *Settings ›
Recipe editor*, scan the QR code with your phone: that's it.

* **Create, edit, delete** your recipes: ingredients, steps with the robot's setting or a
  weighing, photo.
* **Import from a link**: paste a recipe's address, the robot gets the title, ingredients and
  steps. For recipes written for the Thermomix (Cookomix, Yummix…), settings are converted
  automatically for the Monsieur Cuisine Smart. For other sites the conversion is partial: you
  choose the robot settings yourself.
* **Paste a recipe**: same conversion from copied text.
* **Careful conversion**: "Put 100 g of flour" becomes a guided weighing, oven steps stay steps
  without the robot, and "Thermomix" becomes "robot". You review everything before saving, with
  adapted settings marked "to check".
* **"On the robot" preview**: what the robot will really do with each step. An impossible setting
  can never be started.
* **Protected access**: off by default, random key inside the QR code, blocked after 10 wrong
  keys. Works only on your Wi‑Fi, no account.

Editor recipes show up in the robot's **Thermomix** tab, with an **Editor** filter.

Editor suggested and built by @miguelangellv, many thanks! How‑to:
[docs/RECIPES.en.md](docs/RECIPES.en.md).

### 🇩🇪 The app speaks German

*Settings › Language › Deutsch*. Lidl recipes then come in German.

### Monsieur Cuisine Smart C1 (Allwinner R818 board)

The app can now drive the Smart C1, thanks to @topes1. There's no public way to root a C1 yet,
so for now this only helps robots that are already rooted.

### Sturdier

* After a manual install, the fast version checks that Android prepared it, and does it itself
  otherwise ("Preparing the app…" screen for a minute or two). No more restart loop.
* No more false "Compiler anomaly" alert when switching language.
* After an update, the phone loads the new version of the editor by itself.

> Update straight from the robot, *Settings › Updates*.

## 1.4.2

* **Nouvelle adresse du projet** : [github.com/Tidusneo/camybrith-cooking](https://github.com/Tidusneo/camybrith-cooking).
  Les mises à jour depuis le robot, les guides et les scripts pointent vers elle.
* **Mises à jour plus sûres** : le robot ne télécharge plus que des fichiers publiés par ce dépôt.
* Après l'installation, le robot redémarre tout seul (nouveauté de la 1.4.1, dont c'est le premier
  essai en vrai).

> Si tu as cloné le projet sur ton ordinateur, mets son adresse à jour une fois :
> `git remote set-url origin https://github.com/Tidusneo/camybrith-cooking`

🇬🇧
* **New project address**: [github.com/Tidusneo/camybrith-cooking](https://github.com/Tidusneo/camybrith-cooking).
  Updates from the robot, the guides and the scripts now point to it.
* **Safer updates**: the robot only downloads files published by this repository.
* After installing, the robot restarts on its own (new in 1.4.1, first real test here).

> If you cloned the project on your computer, update its address once:
> `git remote set-url origin https://github.com/Tidusneo/camybrith-cooking`

## 1.4.1

* **Mise à jour depuis le robot plus fiable** : après l'installation, le robot redémarre tout seul
  au lieu de relancer seulement l'appli. Avant, la liaison avec la base pouvait rester coupée
  (« Base absente ») jusqu'à un redémarrage à la main.

> Cette correction joue à partir de la mise à jour **suivante**. Si « Base absente » s'affiche
> après avoir installé la 1.4.1, éteins et rallume le robot une fois.

🇬🇧
* **More reliable updates from the robot**: after installing, the robot now restarts on its own
  instead of only relaunching the app. Before, the link with the base could stay down ("No base")
  until a manual restart.

> This fix applies from the **next** update on. If "No base" shows after installing 1.4.1, switch
> the robot off and on once.

## 1.4.0

### ⭐ Home Assistant

**Le robot envoie son état à Home Assistant par MQTT**, et ses capteurs apparaissent tout seuls
grâce à la découverte MQTT : état (au repos, en cours, en pause, alerte), programme, température,
vitesse, poids sur la balance, temps restant, couvercle, alerte. De quoi recevoir une notification
quand la cuisson est terminée, par exemple.

* *Réglages › Home Assistant* : adresse du serveur, port, utilisateur, mot de passe.
* **Lecture seule** : rien venant du réseau ne peut démarrer le moteur ou la chauffe.
* Désactivé par défaut. Mode d'emploi : [docs/HOME-ASSISTANT.md](docs/HOME-ASSISTANT.md).

> Mise à jour directement depuis le robot, *Réglages › Mises à jour*, si tu es déjà en 1.3.0 ou
> plus. Sinon, une dernière fois depuis l'ordinateur (`git pull`, `bash outils/telecharger.sh`,
> `bash outils/installer.sh`).

🇬🇧

### ⭐ Home Assistant

**The robot sends its state to Home Assistant over MQTT**, and its sensors show up on their own
through MQTT discovery: status (idle, running, paused, fault), program, temperature, speed, weight
on the scale, time remaining, lid, alert. Handy for a notification when cooking is done, for
example.

* *Settings › Home Assistant*: server address, port, user, password.
* **Read only**: nothing coming from the network can start the motor or the heater.
* Off by default. How‑to: [docs/HOME-ASSISTANT.en.md](docs/HOME-ASSISTANT.en.md).

> Update straight from the robot, *Settings › Updates*, if you're already on 1.3.0 or later.
> Otherwise, one last time from the computer (`git pull`, `bash outils/telecharger.sh`,
> `bash outils/installer.sh`).

## 1.3.1

* **Veille de l'écran corrigée** : le choix du délai s'affiche bien quand on appuie dessus, et
  l'écran s'éteint vraiment. Il restait allumé à cause des petits changements d'état de la liaison
  avec la base et des quelques grammes de variation de la balance au repos. Seul un vrai ajout ou
  retrait (30 g) le rallume maintenant.
* **Journal** : chaque mise en veille et chaque réveil y est noté avec sa raison, pour comprendre
  facilement si l'écran ne s'éteint pas.
* **Résumé des nouveautés** dans *Réglages › Mises à jour*, dans la langue de l'appli.
* Tous les sélecteurs des réglages montrent le nouveau choix dès l'appui.

> **Tu es sur une version d'avant la 1.3.0 ?** Fais cette mise à jour une dernière fois depuis
> l'ordinateur (`git pull`, `bash outils/telecharger.sh`, `bash outils/installer.sh`). C'est
> indispensable pour profiter ensuite des mises à jour directement depuis le robot, par son Wi‑Fi,
> sans ordinateur. Déjà en 1.3.0 ? Elle t'attend dans *Réglages › Mises à jour*.

🇬🇧
* **Screen sleep fixed**: the delay selector now shows your choice when you tap it, and the screen
  really turns off. It stayed on because of small link state changes with the base and the few
  grams the scale drifts at rest. Only a real addition or removal (30 g) wakes it now.
* **Log**: every sleep and wake is written to the log with its reason, to make it easy to see why
  the screen stays on.
* **What's new summary** in *Settings › Updates*, in the app's language.
* All settings selectors show the new choice as soon as you tap.

> **On a version older than 1.3.0?** Do this update one last time from the computer (`git pull`,
> `bash outils/telecharger.sh`, `bash outils/installer.sh`). It's required to get all future
> updates straight from the robot, over its Wi‑Fi, with no computer. Already on 1.3.0? It's waiting
> for you in *Settings › Updates*.

## 1.3.0

### ⭐ Plus besoin de l'ordinateur pour les mises à jour

**Le robot se met à jour tout seul, depuis son Wi‑Fi, ordinateur éteint.** Plus de câble, plus
d'ADB, plus de commandes à taper.

* **Il vérifie tout seul** : à l'ouverture de l'appli (au plus toutes les 6 h), il regarde s'il y a
  une nouvelle version et te le signale.
* **Un appui pour installer** dans *Réglages › Mises à jour*, avec le résumé des nouveautés. L'appli
  télécharge la bonne variante (rapide ou prudente), met à jour le pilote moteur s'il a changé,
  installe le tout avec le root, recompile et se relance.
* **Sans risque** : jamais pendant une cuisson, jamais sans ton accord, et en cas d'échec l'ancienne
  version reste en place.

> **Tu as une version plus ancienne ?** Il faut une toute dernière mise à jour depuis l'ordinateur
> pour recevoir cette nouveauté (`git pull`, `bash outils/telecharger.sh`,
> `bash outils/installer.sh`). Ensuite, tout se fait depuis le robot.

### Aussi dans cette version

* **Couleurs sur la molette** : l'anneau montre l'état du robot. Rouge pour un problème, orange en
  pause, vert quand c'est à toi (cuisson terminée, ou recette guidée qui attend que tu pèses ou que
  tu lances l'étape), cyan pendant la cuisson. Pendant la veille de l'écran, il reste normal, passe
  en veilleuse ou s'éteint. *Réglages › Affichage et sons › Molette.* Code repris de Toque 0.9.0
  (Wuki60) : le Smart a les mêmes LED que le Connect.

🇬🇧

### ⭐ No more computer needed for updates

**The robot now updates itself over its Wi‑Fi, with the computer switched off.** No cable, no ADB,
no commands to type.

* **It checks on its own**: when the app opens (at most every 6 hours), it looks for a new version
  and lets you know.
* **One tap to install** in *Settings › Updates*, with a summary of what's new. The app downloads
  the right variant (fast or safe), updates the motor pilot if it changed, installs everything with
  root, recompiles and restarts.
* **Safe**: never while cooking, never without your OK, and if anything fails the previous version
  stays.

> **On an older version?** One very last update from the computer is needed to get this
> (`git pull`, `bash outils/telecharger.sh`, `bash outils/installer.sh`). From then on, everything
> happens on the robot.

### Also in this version

* **Colours on the knob**: the ring shows the robot's state. Red for a problem, orange when paused,
  green when it's your turn (cooking finished, or a guided recipe waiting for you to weigh or start
  the step), cyan while cooking. During screen sleep it stays normal, dims to a night light or turns
  off. *Settings › Display and sounds › Knob.* Code taken from Toque 0.9.0 (Wuki60): the Smart has
  the same LEDs as the Connect.

## 1.2.0

* **Mise en veille de l'écran** : sans cuisson en cours, l'écran passe au noir après 2, 5, 10 ou
  30 minutes (ou jamais). Un appui sur l'écran ou un tour de molette le rallume, sans déclencher de
  bouton. Une cuisson, une pause, une alerte, le couvercle ou une pesée le rallument.
  *Réglages › Affichage et sons.* Avant, l'écran restait toujours allumé.

🇬🇧
* **Screen sleep**: when nothing is cooking, the screen goes dark after 2, 5, 10 or 30 minutes (or
  never). A touch or a turn of the knob wakes it, without pressing any button. Cooking, a pause, an
  alert, the lid or weighing wake it up. *Settings › Display and sounds.* Before, the screen never
  turned off.

## 1.1.0

* **L'appli en espagnol**, en entier. Avec l'appli en espagnol, les recettes Lidl sont téléchargées
  en espagnol. Présentation du projet en espagnol (`README.es.md`).
* **Monsieur Cuisine Connect, en bêta** : Camybrith Cooking peut aussi tourner sur le Connect, avec
  son guide (`docs/CONNECT.md`). Pas encore essayé sur un vrai Connect.
* **Assistant Claude prêt à l'emploi** (`camybrith-assistant-claude.zip`) : il guide l'installation
  étape par étape, vérifie les tailles et les photos d'écran, et parle français, anglais ou espagnol.
* **Documentation en anglais**, captures d'écran, animation de démarrage et animation de la pesée
  dans la présentation.
* Installateur : pas de compilation à l'avance sous Android 6 (Connect).

🇬🇧
* **The app in Spanish**, fully. With the app in Spanish, Lidl recipes are downloaded in Spanish.
  Project overview in Spanish (`README.es.md`).
* **Monsieur Cuisine Connect, beta**: Camybrith Cooking can also run on the Connect, with its guide
  (`docs/CONNECT.en.md`). Not tried on a real Connect yet.
* **Ready-to-use Claude assistant** (`camybrith-assistant-claude.zip`): it guides the install step
  by step, checks file sizes and screen photos, and speaks French, English or Spanish.
* **English documentation**, screenshots, boot animation and weighing animation in the overview.
* Installer: no ahead-of-time compile on Android 6 (Connect).

## 1.0.0

Première version publique : Toque (Wuki60) adapté au Monsieur Cuisine Smart.

* Protocole du Smart relevé sur un vrai robot : trames de 38 et 53 octets, programmes, table des
  températures, chien de garde de la base.
* **Pilote moteur dans une appli séparée** : si l'interface plante, la cuisson continue.
* **Couvercle ouvert = pause**, reprise d'un appui.
* Interface **rapide** (compilée à l'avance) ou **prudente**.
* Recettes Monsieur Cuisine du Smart, recherche tolérante aux fautes, cuisson guidée avec pesée à
  la molette, cuisson manuelle, programmes, balance.
* Import de tes propres recettes écrites pour un autre robot.
* Sons et animation de démarrage personnalisables.
* Guide de root pas à pas pour débutants, et scripts d'installation par le Wi-Fi.

🇬🇧
First public version: Toque (Wuki60) ported to the Monsieur Cuisine Smart.

* Smart protocol captured on a real robot: 38 and 53 byte frames, programs, temperature table,
  base watchdog.
* **Motor pilot in a separate app**: if the interface crashes, cooking keeps going.
* **Lid open = pause**, resumed with one tap.
* **Fast** (ahead-of-time compiled) or **safe** interface.
* Monsieur Cuisine recipes for the Smart, typo-tolerant search, guided cooking with knob weighing,
  manual cooking, programs, scale.
* Import your own recipes written for another robot.
* Customizable sounds and boot animation.
* Step by step rooting guide for beginners, and install scripts over Wi-Fi.
