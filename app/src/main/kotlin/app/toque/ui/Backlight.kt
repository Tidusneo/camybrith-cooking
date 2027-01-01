package app.toque.ui

import app.toque.core.machine.RootShell
import java.util.concurrent.Executors

/**
 * Rétroéclairage éteint pendant la veille de l'écran (root).
 *
 * La veille met l'écran au noir avec une luminosité de fenêtre à 0, mais Android la remonte à son
 * minimum (10 sur 255 sur le Smart) : l'écran reste faiblement éclairé. On écrit donc 0 dans la LED
 * du rétroéclairage, sans endormir Android : l'écran tactile et la molette réveillent comme avant.
 *
 * Au réveil, Android réécrit sa luminosité dès que la fenêtre rend la main ; si la LED est encore à
 * 0 peu après (luminosité réglée au minimum, rien n'a changé pour Android), on la remet nous-mêmes.
 */
object Backlight {
    private const val LED = "/sys/class/leds/lcd-backlight/brightness"
    /** Attente avant d'éteindre : la fenêtre passe d'abord à la luminosité minimale d'Android. */
    private const val OFF_DELAY_MS = 1_500L
    /** Attente au réveil avant de vérifier qu'Android a bien rallumé. */
    private const val CHECK_DELAY_MS = 800L

    private val worker = Executors.newSingleThreadExecutor { r -> Thread(r, "backlight").apply { isDaemon = true } }
    @Volatile private var generation = 0
    @Volatile private var dark = false

    /** Journal de l'appli (posé par l'activité). */
    var log: ((String) -> Unit)? = null

    fun off() {
        val g = ++generation
        worker.execute {
            Thread.sleep(OFF_DELAY_MS)
            if (g != generation) return@execute
            val r = RootShell.run("[ -w $LED ] || exit 3; echo 0 > $LED", 5_000)
            dark = r.ok
            log?.invoke(if (r.ok) "rétroéclairage éteint" else "rétroéclairage : échec (${r.code} ${r.err.trim()})")
        }
    }

    /** [level] : luminosité d'Android (0 à 255), remise si Android ne l'a pas fait lui-même. */
    fun on(level: Int) {
        val g = ++generation
        worker.execute {
            if (!dark) return@execute
            Thread.sleep(CHECK_DELAY_MS)
            if (g != generation) return@execute
            val v = level.coerceIn(10, 255)
            RootShell.run("[ \"$(cat $LED)\" = 0 ] && echo $v > $LED", 5_000)
            dark = false
        }
    }
}
