package app.toque.core

import app.toque.core.ring.KnobDebounce
import org.junit.Assert.assertEquals
import org.junit.Test

class KnobDebounceTest {
    /** Crans "L"/"R" avec l'écart en ms avant chacun ; renvoie la somme appliquée. */
    private fun run(f: KnobDebounce, seq: String): Int {
        var t = 1000L
        var sum = 0
        for (tok in seq.trim().split(Regex("\\s+"))) {
            t += tok.drop(1).toLong()
            sum += f.feed(if (tok[0] == 'R') 1 else -1, t)
        }
        return sum
    }

    @Test fun strayStepsWhileTurningFastAreIgnored() {
        // Relevé sur le robot, tourné vite vers la gauche : 11 vrais crans, 3 parasites.
        assertEquals(-11, run(KnobDebounce(), "L0 L70 L51 R47 L52 L47 R43 L5 L42 L47 L34 R30 L1 L38"))
        // Vers la droite, avec deux crans parasites d'affilée.
        assertEquals(10, run(KnobDebounce(), "R24 R19 R4 L23 L23 R22 R25 R27 R28 R23 R21 R3"))
    }

    @Test fun reversalAfterPauseIsImmediate() {
        val f = KnobDebounce()
        assertEquals(3, run(f, "R0 R30 R30"))
        assertEquals(-1, f.feed(-1, 1060 + 400))
    }

    @Test fun fastRealReversalLosesNoStep() {
        // Trois crans dans l'autre sens sans pause : le changement est confirmé et les trois comptent.
        assertEquals(4 - 5, run(KnobDebounce(), "R0 R30 R30 R30 L30 L30 L30 L30 L30"))
    }

    @Test fun slowTurningIsUntouched() {
        assertEquals(0, run(KnobDebounce(), "R0 R300 L300 L300 R300 L300"))
    }
}
