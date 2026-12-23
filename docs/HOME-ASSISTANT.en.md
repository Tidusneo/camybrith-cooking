# Home Assistant (MQTT)

Camybrith Cooking can send the robot's state to Home Assistant over MQTT. It is **read only**:
Camybrith subscribes to no topic, so nothing coming from the network can start the motor or the
heater. Off by default.

## Getting started

1. In Home Assistant, install an MQTT broker (for example the *Mosquitto broker* add‑on) and the
   **MQTT** integration. Create a user for the robot.
2. On the robot: *Settings › Home Assistant*. Turn on *Send the state over MQTT*, enter the server
   address (Home Assistant's IP), the port (1883), the user and password, then *Save*. The status
   line should read "Connected to …".
3. In Home Assistant, a **Camybrith Cooking** device shows up on its own (MQTT discovery), with its
   sensors.

## Topics

All under `camybrith/` (can be changed in the settings), retained by the broker:

| Topic | Value |
|---|---|
| `availability` | `online` or `offline` (also published by the broker if the robot disappears) |
| `status` | `idle`, `running`, `paused`, `fault`, `disconnected` |
| `program` | name of the running program, or `none` |
| `temperature` | bowl temperature in °C (the Smart reports 0 below 37 °C) |
| `target_temperature` | requested temperature in °C, 0 when idle |
| `speed` | current speed, 0 when idle |
| `weight` | weight on the scale, in grams |
| `remaining` | time remaining, in seconds |
| `lid` | `ON` lid open, `OFF` closed |
| `fault` | current alert message, or `none` |
| `recipe` | title of the guided recipe, or `none` |
| `recipe_state` | `none` (no recipe), `running` (step in progress), `paused` (paused), `waiting` (waiting for you: ingredient to add, step to start…) |
| `recipe_step` | shown step, for example `3/12`, or `none` |
| `recipe_step_text` | step text (at most 255 characters), or `none` |
| `recipe_image` | recipe photo as JPEG (at most 400 px high), base64 encoded; empty with no recipe or no photo. `image` entity in Home Assistant |
| `shopping_list` | number of items still to buy on the robot's shopping list |
| `shopping_list_items` | those items as JSON, `{"items": ["550 g flour", "5 eggs"]}`: `items` attribute of the *Shopping list* sensor |

Values are sent at most once per second, only when they change. Sending runs while the app is
open on the robot.

The guided recipe is the one on screen or, otherwise, the one waiting to be resumed from the home
screen.

## Dashboard card

The [`home-assistant/camybrith-card.js`](../home-assistant/camybrith-card.js) card follows the look
of the app: guided recipe (photo, step, time remaining, steps already done), bowl temperature,
speed, scale, lid and alerts. It follows Home Assistant's light or dark theme. Its texts are in
French only.

![The card in Home Assistant, sample data](images/home-assistant-carte.png)

It is **read only** too: it reads the sensors and sends nothing to the robot.

### Check the sensors

The guided recipe needs Camybrith Cooking **1.5.5** or later.

1. In Home Assistant: *Settings › Devices & services › MQTT*, then the **Camybrith Cooking** device.
2. It should have 14 entities: *Status*, *Program*, *Temperature*, *Target temperature*, *Speed*,
   *Weight*, *Time remaining*, *Lid*, *Fault*, *Recipe*, *Recipe state*, *Recipe step*, *Recipe step
   text* and *Recipe photo*. When idle, `none` and `0` are normal.
3. Open a guided recipe on the robot, without starting anything: *Recipe* and *Recipe step* should
   change within a few seconds.

If the *Recipe…* entities are missing, update the app. If everything is "unavailable", check that
the app is open and that *Settings › Home Assistant* reads "Connected to …".

### Install the card

1. Copy `camybrith-card.js` into Home Assistant's `www` folder, next to `configuration.yaml` (for
   example with *Studio Code Server* or *File editor*). If you just created `www`, restart Home
   Assistant.
2. *Settings › Dashboards › ⋮ › Resources › Add resource*: URL `/local/camybrith-card.js?v=1`, type
   *JavaScript module*. If *Resources* is missing, turn on *Advanced mode* in your profile.
3. Create a *Panel* view with this card:

```yaml
type: custom:camybrith-card
```

4. Reload the page (Ctrl + F5), or close and reopen the Home Assistant app.

To update the card, replace the file and change the `?v=` number in *Resources*.

### Options

All optional:

```yaml
type: custom:camybrith-card
name: Camybrith Cooking                  # displayed name
logo: /local/my-logo.png                 # your logo, copied into www
theme: auto                              # auto, light or dark
editor_url: http://ROBOT-IP:8080         # button to the robot's recipe editor
actions:                                 # buttons for your other devices, not for the robot
  - name: Kitchen light
    entity: light.kitchen
```

### If the card can't find the robot

* **"Custom element doesn't exist: camybrith-card"**: the file isn't loaded. Open your Home
  Assistant address followed by `/local/camybrith-card.js`: you should see code. A 404 error means
  the file is in the wrong place or a restart is needed.
* **"Le robot n'est pas encore relié"** (robot not connected yet): the card looks for entities whose
  ID contains `camybrith`. If you renamed them, list them:

```yaml
type: custom:camybrith-card
entities:
  status: sensor.my_robot_status
  recipe: sensor.my_robot_recipe
```

Possible keys: the topic names in the table above, except `availability`.

## Example automation

A notification when cooking is done:

```yaml
automation:
  - alias: Camybrith, cooking done
    trigger:
      - platform: state
        entity_id: sensor.camybrith_camybrith_status
        from: running
        to: idle
    action:
      - service: notify.notify
        data:
          message: "The Monsieur Cuisine is done."
```

## Copying the shopping list into Home Assistant

A script that adds each line to a Home Assistant to-do list (here `todo.shopping_list`, the shopping
list that comes with Home Assistant). Run it once the list is ready on the robot:

```yaml
script:
  camybrith_courses:
    alias: Camybrith, copy the shopping list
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

The bridge stays read-only: Home Assistant reads the list, it cannot change it on the robot.
