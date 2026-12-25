package app.toque

import android.os.SystemClock
import app.toque.ui.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowSystemClock
import java.util.concurrent.TimeUnit

/**
 * Veille de l'écran : la demande Android est injectée dans chaque test,
 * aucune commande `su` / RootShell n'est exécutée.
 *
 * Robolectric tourne ici en mode Looper PAUSED : `System.currentTimeMillis()` est l'horloge
 * murale réelle, tandis que `SystemClock.elapsedRealtime()` est une horloge monotone séparée
 * que [ShadowSystemClock.advanceBy] fait avancer. C'est cette dernière, et elle seule, qui
 * pilote le timer d'inactivité.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [28], qualifiers = "w1280dp-h800dp-land-mdpi")
class VeilleTest : Captures() {

    private fun activityWithSleep(
        sleepMin: Int = 5,
        request: () -> Boolean,
    ): MainActivity {
        val a = activity { p -> p.screenSleepMin = sleepMin }
        a.requestDeviceSleep = request
        a.app.log.clear()
        return a
    }

    @Test
    fun sleepScreenDemandeUneSeuleFoisEtEndort() {
        var calls = 0
        val a = activityWithSleep { calls++; true }

        a.sleepScreen()

        assertEquals(1, calls)
        assertTrue(a.sleeping)
        assertTrue(a.app.log.read().contains("[veille] écran éteint après 5 min"))
    }

    @Test
    fun demandeRefuseeLaisseEveilleSansFauxSommeil() {
        var calls = 0
        val a = activityWithSleep { calls++; false }
        val brightness = a.window.attributes.screenBrightness

        a.sleepScreen()

        assertEquals(1, calls)
        assertFalse(a.sleeping)
        val journal = a.app.log.read()
        assertFalse(journal.contains("écran éteint"))
        assertTrue(journal.contains("[veille] demande de veille refusée"))
        // Pas de repli sur le faux sommeil (superposition noire / rétroéclairage à 0).
        assertEquals(brightness, a.window.attributes.screenBrightness)
        assertFalse(a.window.attributes.screenBrightness == 0f)
    }

    @Test
    fun stopPendantLaVeilleGardeSleeping() {
        val a = activityWithSleep { true }
        a.sleepScreen()
        assertTrue(a.sleeping)
        a.app.log.clear()

        controller.stop()

        assertTrue(a.sleeping)
        assertFalse(a.app.log.read().contains("appli en arrière-plan"))
    }

    @Test
    fun startApresLaVeilleReveilleEtJournalise() {
        val a = activityWithSleep { true }
        a.sleepScreen()
        controller.stop()
        assertTrue(a.sleeping)
        a.app.log.clear()

        controller.start()

        assertFalse(a.sleeping)
        assertTrue(a.app.log.read().contains("[veille] réveil : reprise"))
    }

    @Test
    fun sautDeLHorlogeMuraleNeDeclenchePasLaVeilleSeuleElapsedRealtimeCompte() {
        var calls = 0
        val a = activityWithSleep { calls++; true }

        // L'horloge murale est très en avance sur l'horloge monotone : un saut NTP du genre
        // « l'heure saute de plusieurs minutes/heures en avant » ne doit pas déclencher la
        // veille. checkSleep() ne lit que SystemClock.elapsedRealtime().
        assertTrue(System.currentTimeMillis() - SystemClock.elapsedRealtime() > 5 * 60_000L)
        a.checkSleep()
        assertFalse(a.sleeping)
        assertFalse(a.app.log.read().contains("écran éteint"))
        assertEquals(0, calls)

        // elapsedRealtime, lui, fait avancer le timer d'inactivité jusqu'au seuil de 5 min.
        ShadowSystemClock.advanceBy(6, TimeUnit.MINUTES)
        a.checkSleep()
        assertTrue(a.sleeping)
        assertTrue(calls > 0)
        assertTrue(a.app.log.read().contains("écran éteint"))
    }

    @Test
    fun cinqMinutesElapsedRealtimeDeclenchentLeSleep() {
        var calls = 0
        val a = activityWithSleep(sleepMin = 5) { calls++; true }
        val debut = SystemClock.elapsedRealtime()

        ShadowSystemClock.advanceBy(5, TimeUnit.MINUTES)
        assertTrue(SystemClock.elapsedRealtime() - debut >= 5 * 60_000L)
        a.checkSleep()

        assertTrue(calls > 0)
        assertTrue(a.sleeping)
        assertTrue(a.app.log.read().contains("[veille] écran éteint après 5 min"))
    }

    @Test
    fun stopAppEveilleeJournaliseLePassageEnArrierePlan() {
        var calls = 0
        val a = activityWithSleep { calls++; true }

        controller.stop()

        assertEquals(0, calls)
        assertFalse(a.sleeping)
        assertTrue(a.app.log.read().contains("[veille] activité : appli en arrière-plan"))
    }
}
