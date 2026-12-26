package app.toque.core

import app.toque.core.recipes.Ingredient
import app.toque.core.recipes.IngredientGroup
import app.toque.core.recipes.Portions
import app.toque.core.recipes.QtyUnit
import app.toque.core.recipes.Recipe
import app.toque.core.recipes.Step
import app.toque.core.recipes.StepMachine
import app.toque.core.recipes.Weigh
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class PortionsTest {
    private fun recipe(servings: Int = 4, vararg items: Ingredient, steps: List<Step> = emptyList()) =
        Recipe(id = "r", title = "Essai", servings = servings, ingredients = listOf(IngredientGroup("", items.toList())), steps = steps)

    @Test fun nombresLus() {
        assertEquals(1.5, Portions.parseAmount("1 ½")!!, 1e-9)
        assertEquals(1.5, Portions.parseAmount("1½")!!, 1e-9)
        assertEquals(1.5, Portions.parseAmount("1,5")!!, 1e-9)
        assertEquals(0.75, Portions.parseAmount("3/4")!!, 1e-9)
        assertEquals(120.0, Portions.parseAmount("120")!!, 1e-9)
        assertNull(Portions.parseAmount("quelques"))
        assertNull(Portions.parseAmount(""))
    }

    @Test fun arrondisLisibles() {
        assertEquals("375", Portions.format(373.0, QtyUnit.G))
        assertEquals("45", Portions.format(45.4, QtyUnit.G))
        assertEquals("2", Portions.format(2.1, QtyUnit.G))
        assertEquals("1 ½", Portions.format(1.5, null))
        assertEquals("¾", Portions.format(0.7, null))
        assertEquals("4 ½", Portions.format(4.5, null))
        assertEquals("¼", Portions.format(0.05, null))
    }

    @Test fun memesPortionsRienNeChange() {
        val r = recipe(4, Ingredient("200", "g", "farine"))
        assertSame(r, Portions.scale(r, 4).recipe)
        val sansPortions = recipe(0, Ingredient("200", "g", "farine"))
        assertSame(sansPortions, Portions.scale(sansPortions, 6).recipe)
        assertTrue(Portions.range(sansPortions).isEmpty())
    }

    @Test fun ingredientsMultiplies() {
        val r = recipe(4,
            Ingredient("200", "g", "farine"),
            Ingredient("3", "", "œufs"),
            Ingredient("1 ½", "c. à soupe", "huile"),
            Ingredient("2 - 3", "", "gousses d'ail"),
            Ingredient("", "", "sel"),
            Ingredient("quelques", "", "feuilles de basilic"),
        )
        val items = Portions.scale(r, 6).recipe.allIngredients
        assertEquals("300", items[0].qty)
        assertEquals("4 ½", items[1].qty)
        assertEquals("2 ¼", items[2].qty)
        assertEquals("3 - 4 ½", items[3].qty)
        assertEquals("", items[4].qty)
        assertEquals("quelques", items[5].qty)
        assertEquals(6, Portions.scale(r, 6).recipe.servings)
    }

    @Test fun texteEtPeseesDesEtapes() {
        val step = Step(
            "Mettre 200 g de farine et 25 cl de lait, mixer 30 sec/vitesse 5 puis cuire 10 min à 100 °C.",
            StepMachine(seconds = 600, speed = 1, tempC = 100),
            Weigh("farine", 200),
        )
        val s = Portions.scale(recipe(4, Ingredient("200", "g", "farine"), steps = listOf(step)), 2).recipe.steps.single()
        assertEquals("Mettre 100 g de farine et 12,5 cl de lait, mixer 30 sec/vitesse 5 puis cuire 10 min à 100 °C.", s.text)
        assertEquals(100, s.weigh!!.grams)
        assertEquals(600, s.machine!!.seconds)
        assertEquals(100, s.machine!!.tempC)
    }

    @Test fun avertissementBolTropPlein() {
        val r = recipe(4, Ingredient("1", "l", "bouillon de légumes"), Ingredient("600", "g", "pommes de terre"),
            steps = listOf(Step("Cuire", StepMachine(seconds = 1200, speed = 1, tempC = 100))))
        val ok = Portions.scale(r, 6)
        assertEquals(1, ok.warnings.size) // seulement « temps inchangés »
        val trop = Portions.scale(r, 10)
        assertTrue(trop.warnings.any { it.contains("3 litres") })
    }
}
