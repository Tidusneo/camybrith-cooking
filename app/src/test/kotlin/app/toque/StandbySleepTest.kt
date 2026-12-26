package app.toque

import android.os.SystemClock
import android.view.WindowManager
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
 * Tests de régression de la veille de l'écran : les appels matériels (ScreenPower)
 * sont injectés dans chaque test, aucune commande `su` / RootShell n'est exécutée.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [28], qualifiers = "w1280dp-h800dp-land-mdpi")
class StandbySleepTest : Captures() {

    private class Harness(val activity: MainActivity) {
        var interactive = true
        var sleepCalls = 0
        var wakeCalls = 0
    }

    private fun setupHarness(sleepMin: Int = 5): Harness {
        val a = activity { p -> p.screenSleepMin = sleepMin }
        val h = Harness(a)
        a.requestDeviceSleep = { h.sleepCalls++; h.interactive = false }
        a.requestDeviceWake = { h.wakeCalls++; h.interactive = true }
        a.isDeviceInteractive = { h.interactive }
        a.app.log.clear()
        return h
    }

    private fun hasKeepScreenOn(a: MainActivity): Boolean =
        (a.window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0

    @Test
    fun sleepScreenRequestsHardwareSleepAndClearsKeepScreenOn() {
        val h = setupHarness(sleepMin = 5)

        h.activity.sleepScreen()

        assertEquals(1, h.sleepCalls)
        assertTrue(h.activity.sleeping)
        assertFalse(hasKeepScreenOn(h.activity))
        assertTrue(h.activity.app.log.read().contains("[veille] écran éteint après 5 min"))
    }

    @Test
    fun stopWhileHardwareAsleepPreservesSleepingState() {
        val h = setupHarness()
        h.activity.sleepScreen()
        assertFalse(h.interactive)
        h.activity.app.log.clear()

        controller.stop()

        assertTrue(h.activity.sleeping)
        assertFalse(h.activity.app.log.read().contains("appli en arrière-plan"))
    }

    @Test
    fun startWhenInteractiveWakesAndRestoresKeepScreenOn() {
        val h = setupHarness()
        h.activity.sleepScreen()
        controller.stop()
        h.interactive = true
        h.activity.app.log.clear()

        controller.start()

        assertFalse(h.activity.sleeping)
        assertTrue(hasKeepScreenOn(h.activity))
        assertTrue(h.activity.app.log.read().contains("[veille] réveil : écran rallumé"))
    }

    @Test
    fun wallClockJumpDoesNotTriggerSleepOnlyElapsedRealtimeCounts() {
        val h = setupHarness(sleepMin = 5)

        assertTrue(System.currentTimeMillis() - SystemClock.elapsedRealtime() > 5 * 60_000L)
        h.activity.checkSleep()
        assertFalse(h.activity.sleeping)
        assertEquals(0, h.sleepCalls)

        ShadowSystemClock.advanceBy(6, TimeUnit.MINUTES)
        h.activity.checkSleep()
        assertTrue(h.activity.sleeping)
        assertEquals(1, h.sleepCalls)
    }

    @Test
    fun programmaticWakeWhileScreenOffCallsRequestDeviceWake() {
        val h = setupHarness()
        h.activity.sleepScreen()
        assertFalse(h.interactive)
        h.activity.app.log.clear()

        h.activity.wakeScreen("couvercle")

        assertEquals(1, h.wakeCalls)
        assertFalse(h.activity.sleeping)
        assertTrue(h.activity.app.log.read().contains("[veille] réveil : couvercle"))
    }
}
