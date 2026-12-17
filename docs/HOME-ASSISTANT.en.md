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
