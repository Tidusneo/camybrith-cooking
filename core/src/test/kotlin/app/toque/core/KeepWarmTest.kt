package app.toque.core

import app.toque.core.machine.Accessory
import app.toque.core.machine.JobState
import app.toque.core.machine.Programs
import app.toque.core.machine.TemperatureTable
import app.toque.core.protocol.Direction
import app.toque.core.protocol.Mcs
import app.toque.core.recipes.KeepWarm
import app.toque.core.smart.SmartProgram
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeepWarmTest {
    private fun <T> withTable(t: TemperatureTable, block: () -> T): T {
        val before = TemperatureTable.current
        TemperatureTable.current = t
        try { return block() } finally { TemperatureTable.current = before }
    }

    @Test fun proposeSeulementApresUneCuissonChaudeDansLeBol() = withTable(TemperatureTable.CONNECT) {
        val hot = Programs.manual(1, TemperatureTable.CONNECT.levelAtMost(100), Direction.COUNTER_CLOCKWISE, 600_000L)
        val tiede = Programs.manual(1, TemperatureTable.CONNECT.levelAtMost(50), Direction.CLOCKWISE, 600_000L)
        val froid = Programs.manual(5, 0, Direction.CLOCKWISE, 30_000L, Accessory.BLADE)
        assertTrue(KeepWarm.offeredAfter(hot))
        assertFalse(KeepWarm.offeredAfter(tiede))
        assertFalse(KeepWarm.offeredAfter(froid))
        assertFalse(KeepWarm.offeredAfter(Programs.knead()))
        assertFalse(KeepWarm.offeredAfter(Programs.steam(600_000L)))
    }

    @Test fun programmesDuSmart() = withTable(TemperatureTable.SMART) {
        assertTrue(KeepWarm.offeredAfter(SmartProgram.SLOW_COOK.job(3_600_000L, 90)))
        assertTrue(KeepWarm.offeredAfter(SmartProgram.RICE.job(2_400_000L, 100)))
        assertFalse(KeepWarm.offeredAfter(SmartProgram.SOUS_VIDE.job(3_600_000L, 60)))
        assertFalse(KeepWarm.offeredAfter(SmartProgram.FERMENT.job(28_800_000L, 40)))
        assertFalse(KeepWarm.offeredAfter(SmartProgram.CLEANING.job(90_000L, 37)))
        assertFalse(KeepWarm.offeredAfter(SmartProgram.EGGS.job(480_000L, 130)))
    }

    @Test fun reglagesBornes() {
        assertEquals(65, KeepWarm.clampC(40))
        assertEquals(80, KeepWarm.clampC(100))
        assertEquals(70, KeepWarm.clampC(72))
        assertEquals(15, KeepWarm.clampMinutes(5))
        assertEquals(60, KeepWarm.clampMinutes(240))
    }

    @Test fun travailSurLeSmartEstMijoterA70() = withTable(TemperatureTable.SMART) {
        val job = KeepWarm.job(30, 70, smart = true)
        assertEquals(SmartProgram.SLOW_COOK.key, job.smartProgram)
        assertEquals(70, job.exactTemperatureC)
        assertEquals(30 * 60_000L, job.totalMs)
        assertTrue(KeepWarm.violations(job).isEmpty())
        // Vrai ici aussi : c'est l'écran qui évite de le reproposer après un maintien.
        assertTrue(KeepWarm.offeredAfter(job))
    }

    @Test fun travailSurLeConnectEstVitesse1Inverse() = withTable(TemperatureTable.CONNECT) {
        val job = KeepWarm.job(60, 70, smart = false)
        val s = job.phases.single().setting
        assertEquals(1, s.speed)
        assertEquals(Direction.COUNTER_CLOCKWISE, s.direction)
        assertEquals(70, s.temperatureC)
        assertTrue(KeepWarm.violations(job).isEmpty())
    }

    @Test fun leSmartAccepteEtTermineLeMaintien() = withTable(TemperatureTable.SMART) {
        val b = SmartBench().ready()
        val v = b.c.startJob(KeepWarm.job(15, 70, smart = true))
        assertTrue(v.message, v.ok)
        b.step(15 * 60_000L + 5_000L)
        assertEquals(JobState.FINISHED.name, b.snap.jobState)
        assertEquals("", b.snap.faultCode)
        assertTrue(b.tx.any { it.function == Mcs.FN_SLOW_COOK })
    }
}
