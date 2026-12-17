package app.toque.core

import app.toque.core.recipes.Ingredient
import app.toque.core.recipes.IngredientGroup
import app.toque.core.recipes.Recipe
import app.toque.core.recipes.ShopEntry
import app.toque.core.recipes.ShopState
import app.toque.core.recipes.ShoppingList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoppingListTest {
    private fun r(title: String, vararg items: Ingredient) =
        Recipe(id = title, title = title, servings = 4, ingredients = listOf(IngredientGroup("", items.toList())))

    @Test fun regroupeEtAdditionne() {
        val items = ShoppingList.build(listOf(
            r("Crêpes", Ingredient("250", "g", "Farine"), Ingredient("3", "", "œufs"), Ingredient("50", "cl", "lait"), Ingredient("", "", "sel")),
            r("Gâteau", Ingredient("0,3", "kg", "farine"), Ingredient("2", "", "Oeufs"), Ingredient("250", "ml", "Lait"),
                Ingredient("1", "c. à soupe", "sucre"), Ingredient("1", "pincée", "sucre"), Ingredient("200", "ml", "eau")),
        ))
        val byKey = items.associateBy { it.key }
        assertEquals("550 g", byKey.getValue("farine").amount)
        assertEquals("5", byKey.getValue("oeuf").amount)
        assertEquals("75 cl", byKey.getValue("lait").amount)
        assertEquals("1 c. à soupe + 1 pincée", byKey.getValue("sucre").amount)
        assertEquals("", byKey.getValue("sel").amount)
        assertFalse("l'eau ne s'achète pas", byKey.containsKey("eau"))
        assertEquals(listOf("Crêpes", "Gâteau"), byKey.getValue("farine").recipes)
    }

    @Test fun kilosEtLitres() {
        val items = ShoppingList.build(listOf(
            r("Soupe", Ingredient("800", "g", "pommes de terre"), Ingredient("1", "l", "bouillon")),
            r("Purée", Ingredient("700", "g", "Pommes de terre"), Ingredient("2 - 3", "", "gousses d'ail"), Ingredient("1", "botte", "persil")),
        )).associateBy { it.key }
        assertEquals("1,5 kg", items.getValue("pomme de terre").amount)
        assertEquals("1 l", items.getValue("bouillon").amount)
        assertEquals("3", items.getValue("gousse d'ail").amount)
        assertEquals("1 botte", items.getValue("persil").amount)
    }

    @Test fun texteSansLesLignesCochees() {
        val items = ShoppingList.build(listOf(r("A", Ingredient("200", "g", "riz"), Ingredient("1", "", "oignon"))))
        val t = ShoppingList.text(items, setOf("riz"))
        assertTrue(t.contains("• 1 oignon"))
        assertFalse(t.contains("riz"))
    }

    @Test fun enregistrementAllerRetour() {
        var s = ShopState()
        s = ShoppingList.add(s, ShopEntry("crepes", 6))
        s = ShoppingList.add(s, ShopEntry("gateau"))
        s = ShoppingList.add(s, ShopEntry("crepes", 8)) // mise à jour, pas de doublon
        s = ShoppingList.toggle(s, "farine")
        val back = ShoppingList.decode(ShoppingList.encode(s))
        assertEquals(listOf(ShopEntry("gateau", 0), ShopEntry("crepes", 8)), back.entries)
        assertEquals(setOf("farine"), back.checked)
        assertEquals(ShopState(), ShoppingList.decode("pas du json"))
        assertEquals(1, ShoppingList.remove(back, "crepes").entries.size)
    }
}
