# Veille de l'écran par Android

Après le délai « Mise en veille de l'écran » (sans activité, hors cuisson, alerte ou Turbo),
l'appli demande la veille à Android avec `KEYCODE_SLEEP` (`input keyevent 223`, via `RootShell`).
Android coupe lui-même l'écran et son rétroéclairage : il n'y a plus d'overlay noir ni de
`screenBrightness = 0`, et aucune écriture dans `/sys/kernel/debug`.

**Une fois endormi, seul un tour de molette réveille le robot** : le toucher de l'écran ne le
sort pas de veille, et l'appareil n'est plus joignable par le réseau. En contrepartie, l'écran et
son rétroéclairage restent complètement éteints pendant la veille. Aucun module Magisk n'est
nécessaire.

## Fonctionnement

- `sleepScreen()` n'endort l'appli que si la demande Android réussit. En cas de refus, l'écran
  reste allumé et `[veille] demande de veille refusée` est inscrit au journal ; il n'y a pas de
  repli sur le faux sommeil (overlay noir, rétroéclairage au minimum).
- Le délai d'inactivité utilise `SystemClock.elapsedRealtime()` : un saut de l'horloge murale
  (correction NTP) ne déclenche pas la veille. Les règles qui empêchent la veille (programme en
  cours, alerte, Turbo) sont inchangées.
- `onStop()` ne réveille pas l'appli lorsqu'elle est déjà en veille. La touche qui sort Android
  de veille est consommée par le système et n'atteint pas l'activité : c'est `onStart()` qui
  réveille l'appli (`wakeScreen("reprise")`).
- Le réglage « Molette pendant la veille » reste appliqué au moment de l'endormissement
  (`veilleuse`, `eteint` ou couleur habituelle) ; le réveil arrête la veilleuse et rend à
  l'anneau sa couleur normale.
- Les lignes de journal `[veille] écran éteint après N min`, `[veille] demande de veille
  refusée`, `[veille] réveil : reprise` et `[veille] activité : …` sont conservées pour le
  diagnostic.

## Tests

`app/src/test/kotlin/app/toque/VeilleTest.kt` couvre la demande de veille, le refus sans faux
sommeil, `onStop()`/`onStart()` pendant la veille, l'horloge monotone et le délai configuré.
La demande Android est injectée dans chaque test : aucune commande `su` n'est exécutée.

```bash
./gradlew :app:testDebugUnitTest --tests "app.toque.VeilleTest"
./gradlew :core:test :app:testDebugUnitTest
```
