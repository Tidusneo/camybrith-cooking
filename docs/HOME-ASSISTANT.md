# Home Assistant (MQTT)

Camybrith Cooking peut envoyer l'état du robot à Home Assistant par MQTT. C'est **en lecture
seule** : Camybrith n'écoute aucun sujet, rien venant du réseau ne peut démarrer le moteur ou la
chauffe. Désactivé par défaut.

## Mise en route

1. Dans Home Assistant, installe un courtier MQTT (par exemple le module complémentaire
   *Mosquitto broker*) et l'intégration **MQTT**. Crée un utilisateur pour le robot.
2. Sur le robot : *Réglages › Home Assistant*. Active *Envoyer l'état en MQTT*, indique l'adresse
   du serveur (l'IP de Home Assistant), le port (1883), l'utilisateur et le mot de passe, puis
   *Enregistrer*. La ligne d'état doit afficher « Connecté à … ».
3. Dans Home Assistant, un appareil **Camybrith Cooking** apparaît tout seul (découverte MQTT),
   avec ses capteurs.

## Sujets

Tous sous `camybrith/` (modifiable dans les réglages), conservés par le courtier :

| Sujet | Valeur |
|---|---|
| `availability` | `online` ou `offline` (aussi publié par le courtier si le robot disparaît) |
| `status` | `idle`, `running`, `paused`, `fault`, `disconnected` |
| `program` | nom du programme en cours, ou `none` |
| `temperature` | température du bol en °C (le Smart renvoie 0 sous 37 °C) |
| `target_temperature` | température demandée en °C, 0 au repos |
| `speed` | vitesse en cours, 0 au repos |
| `weight` | poids sur la balance, en grammes |
| `remaining` | temps restant, en secondes |
| `lid` | `ON` couvercle ouvert, `OFF` fermé |
| `fault` | message de l'alerte en cours, ou `none` |
| `recipe` | titre de la recette guidée, ou `none` |
| `recipe_state` | `none` (pas de recette), `running` (étape en cours), `paused` (en pause), `waiting` (attend une action : ingrédient à ajouter, étape à lancer…) |
| `recipe_step` | étape affichée, par exemple `3/12`, ou `none` |
| `recipe_step_text` | texte de l'étape (255 caractères au plus), ou `none` |
| `recipe_image` | photo de la recette en JPEG (400 px de haut au plus), en base64 ; vide sans recette ou sans photo. Entité `image` dans Home Assistant |
| `shopping_list` | nombre de lignes encore à acheter dans la liste de courses du robot |
| `shopping_list_items` | ces lignes en JSON, `{"items": ["550 g farine", "5 œufs"]}` : attribut `items` du capteur *Shopping list* |

Les valeurs partent au plus une fois par seconde, seulement quand elles changent. L'envoi tourne
tant que l'appli est ouverte sur le robot.

La recette guidée est celle affichée à l'écran ou, sinon, celle qui attend d'être reprise depuis
l'accueil.

## Carte pour le tableau de bord

La carte [`home-assistant/camybrith-card.js`](../home-assistant/camybrith-card.js) reprend le style
de l'appli : recette guidée (photo, étape, temps restant, étapes déjà faites), température du bol,
vitesse, balance, couvercle et alertes. Elle suit le thème clair ou sombre de Home Assistant. Ses
textes sont en français.

![La carte dans Home Assistant, données d'exemple](images/home-assistant-carte.png)

Elle est, elle aussi, **en lecture seule** : elle lit les capteurs et n'envoie rien au robot.

### Vérifier les capteurs

La recette guidée demande Camybrith Cooking **1.5.5** ou plus.

1. Dans Home Assistant : *Paramètres › Appareils et services › MQTT*, puis l'appareil **Camybrith
   Cooking**.
2. Il doit avoir 14 entités : *Status*, *Program*, *Temperature*, *Target temperature*, *Speed*,
   *Weight*, *Time remaining*, *Lid*, *Fault*, *Recipe*, *Recipe state*, *Recipe step*, *Recipe step
   text* et *Recipe photo*. Au repos, `none` et `0` sont normaux.
3. Ouvre une recette guidée sur le robot, sans rien démarrer : *Recipe* et *Recipe step* doivent
   changer en quelques secondes.

S'il manque les entités *Recipe…*, mets l'appli à jour. Si tout est « indisponible », vérifie que
l'appli est ouverte et que *Réglages › Home Assistant* affiche « Connecté à … ».

### Installer la carte

1. Copie `camybrith-card.js` dans le dossier `www` de Home Assistant, à côté de
   `configuration.yaml` (par exemple avec *Studio Code Server* ou *File editor*). Si tu viens de
   créer `www`, redémarre Home Assistant.
2. *Paramètres › Tableaux de bord › ⋮ › Ressources › Ajouter une ressource* : URL
   `/local/camybrith-card.js?v=1`, type *Module JavaScript*. Si *Ressources* n'apparaît pas, active
   le *Mode avancé* dans ton profil.
3. Crée une vue de type *Panneau* avec cette carte :

```yaml
type: custom:camybrith-card
```

4. Recharge la page (Ctrl + F5), ou ferme et rouvre l'appli Home Assistant.

Pour mettre la carte à jour, remplace le fichier et change le numéro `?v=` dans *Ressources*.

### Options

Toutes sont facultatives :

```yaml
type: custom:camybrith-card
name: Camybrith Cooking                  # nom affiché
logo: /local/mon-logo.png                # ton logo, copié dans www
theme: auto                              # auto, light ou dark
editor_url: http://IP-DU-ROBOT:8080      # bouton vers l'éditeur de recettes du robot
actions:                                 # boutons pour tes autres appareils, pas pour le robot
  - name: Lumière cuisine
    entity: light.cuisine
```

### Si la carte ne trouve pas le robot

* **« Custom element doesn't exist: camybrith-card »** : le fichier n'est pas chargé. Ouvre
  l'adresse de ton Home Assistant suivie de `/local/camybrith-card.js` : tu dois voir du code. Une
  erreur 404 veut dire que le fichier est mal placé ou qu'il faut redémarrer.
* **« Le robot n'est pas encore relié »** : la carte cherche les entités dont l'identifiant contient
  `camybrith`. Si tu les as renommées, indique-les :

```yaml
type: custom:camybrith-card
entities:
  status: sensor.mon_robot_etat
  recipe: sensor.mon_robot_recette
```

Clés possibles : les noms de sujets du tableau ci-dessus, sauf `availability`.

## Exemple d'automatisation

Une notification quand la cuisson est terminée :

```yaml
automation:
  - alias: Camybrith, cuisson terminée
    trigger:
      - platform: state
        entity_id: sensor.camybrith_camybrith_status
        from: running
        to: idle
    action:
      - service: notify.notify
        data:
          message: "Le Monsieur Cuisine a terminé."
```

## Copier la liste de courses dans Home Assistant

Un script qui ajoute chaque ligne à une liste de tâches de Home Assistant (ici `todo.shopping_list`,
la liste de courses fournie avec Home Assistant). Lance-le quand la liste est prête sur le robot :

```yaml
script:
  camybrith_courses:
    alias: Camybrith, copier la liste de courses
    sequence:
      - repeat:
          for_each: "{{ state_attr('sensor.camybrith_camybrith_shopping_list', 'items') or [] }}"
          sequence:
            - service: todo.add_item
              target:
                entity_id: todo.shopping_list
              data:
                item: "{{ repeat.item }}"
```

Le pont reste en lecture seule : Home Assistant lit la liste, il ne peut pas la modifier sur le robot.
