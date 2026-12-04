package app.toque.core.ring

/**
 * Filtre des crans de la molette. Tournée vite, la molette du Smart envoie parfois un ou deux crans
 * dans le mauvais sens (relevé : « LLLRLLRLLLL », 20 à 50 ms d'écart) : la valeur réglée reculait.
 * Un changement de sens n'est donc retenu qu'après [confirm] crans dans le nouveau sens, ou après
 * une pause de [pauseMs] ; les crans retenus sont alors appliqués d'un coup, rien n'est perdu.
 */
class KnobDebounce(private val pauseMs: Long = 250, private val confirm: Int = 3) {
    private var dir = 0
    private var last = 0L
    private var pending = 0

    /** Un cran (+1 ou −1) à l'instant [nowMs] ; renvoie les crans à appliquer (0 : en attente). */
    fun feed(step: Int, nowMs: Long): Int {
        val d = if (step > 0) 1 else -1
        val idle = dir == 0 || nowMs - last > pauseMs
        last = nowMs
        if (idle || d == dir) {
            dir = d
            pending = 0
            return d
        }
        if (++pending < confirm) return 0
        dir = d
        return (d * pending).also { pending = 0 }
    }
}
