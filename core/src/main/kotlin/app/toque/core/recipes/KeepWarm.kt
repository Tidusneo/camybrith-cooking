package app.toque.core.recipes

import app.toque.core.i18n.tr
import app.toque.core.machine.JobKind
import app.toque.core.machine.JobSpec
import app.toque.core.machine.Programs
import app.toque.core.machine.SafetyPolicy
import app.toque.core.machine.TemperatureTable
import app.toque.core.machine.Violation
import app.toque.core.protocol.Direction
import app.toque.core.smart.SmartProgram

/*
 * Maintien au chaud après une cuisson : le plat reste dans le bol à une température de service,
 * pour une durée courte et choisie. Sur le Smart, c'est le programme « Mijoter » (déjà relevé sur le
 * robot : remue 30 s toutes les 2 min 30 pendant 10 min, puis sans remuer). Sur le Connect, une
 * cuisson manuelle à vitesse 1 en sens inverse. Logique pure, testée sans Android.
 */
object KeepWarm {
    /** Au-dessus de 63 °C, la température de maintien au chaud des plats cuisinés. */
    const val MIN_C = 65
    const val MAX_C = 80
    const val DEFAULT_C = 70

    /** Durées proposées, en minutes. Pas plus d'une heure : au-delà, mieux vaut refroidir et réchauffer. */
    val DURATIONS = listOf(15, 30, 60)
    const val DEFAULT_MINUTES = 30

    /** Programmes du Smart après lesquels le maintien a un sens (plat cuit dans le bol). */
    private val smartAfter = setOf(SmartProgram.SLOW_COOK.key, SmartProgram.RICE.key)

    /**
     * Proposer le maintien après ce travail : une cuisson dans le bol (manuelle, mijoter, riz) dont
     * la dernière phase chauffait à 60 °C ou plus. Pas après la vapeur (le plat est dans le panier),
     * le pétrin, le Turbo, le sous-vide, la fermentation, les œufs, la bouilloire ou le prélavage.
     */
    fun offeredAfter(job: JobSpec): Boolean {
        if (job.kind != JobKind.MANUAL) return false
        if (job.smartProgram.isNotEmpty()) return job.smartProgram in smartAfter && job.exactTemperatureC >= 60
        val last = job.phases.lastOrNull { !it.setting.isRest } ?: return false
        return last.setting.heated && last.setting.temperatureC >= 60
    }

    fun clampC(celsius: Int): Int = (celsius.coerceIn(MIN_C, MAX_C) / 5) * 5

    fun clampMinutes(minutes: Int): Int = minutes.coerceIn(DURATIONS.first(), DURATIONS.last())

    /** Travail à envoyer : Mijoter sur le Smart, vitesse 1 en sens inverse sur le Connect. */
    fun job(minutes: Int = DEFAULT_MINUTES, celsius: Int = DEFAULT_C, smart: Boolean = SmartProgram.available): JobSpec {
        val ms = clampMinutes(minutes) * 60_000L
        val c = clampC(celsius)
        val label = tr("Maintien au chaud")
        return if (smart) SmartProgram.SLOW_COOK.job(ms, c, label)
        else Programs.manual(1, TemperatureTable.current.levelAtMost(c), Direction.COUNTER_CLOCKWISE, ms, label = label)
    }

    /** Problèmes de sécurité du travail de maintien (vide : il peut partir). */
    fun violations(job: JobSpec): List<Violation> {
        val p = SmartProgram.of(job.smartProgram)
        return if (p != null) p.check(job.totalMs, job.exactTemperatureC) else SafetyPolicy.checkJob(job, null)
    }
}
