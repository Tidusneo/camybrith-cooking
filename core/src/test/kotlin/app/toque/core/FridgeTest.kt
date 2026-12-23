package app.toque.core

import app.toque.core.recipes.FridgeMatch
import app.toque.core.recipes.FridgeRecipe
import app.toque.core.recipes.FridgeShelf
import app.toque.core.recipes.Ingredient
import app.toque.core.recipes.IngredientGroup
import app.toque.core.recipes.Recipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File

class FridgeTest {
    private fun recipe(id: String, vararg names: String) =
        FridgeRecipe.of(Recipe(id, id, ingredients = listOf(IngredientGroup(items = names.map { Ingredient(name = it) }))))

    /** « J'ai [have] » : l'ingrédient [name] d'une recette est-il couvert ? (« zzz » est toujours en trop) */
    private fun covers(have: String, name: String): Boolean =
        FridgeMatch.search(listOf(recipe("r", name, "zzz")!!), listOf(have)).any { it.got == 1 }

    @Test fun pluralsAccentsAndWording() {
        assertTrue(covers("Oignon", "oignons, rouges, coupés en deux"))
        assertTrue(covers("Œuf", "œufs"))
        assertTrue(covers("Œuf", "blancs d'œufs"))
        assertTrue(covers("Ail", "Gousses d’ail"))
        assertTrue(covers("Citron", "jus de citron"))
        assertTrue(covers("Pomme de terre", "pommes de terre (à chair ferme)"))
        assertTrue(covers("Yaourt", "yaourt nature (3,5 % M.G.)"))
        assertTrue(covers("Pâtes", "pâtes"))
        assertTrue(covers("Chou-fleur", "choux-fleurs"))
        assertTrue(covers("Noix", "noix"))
        assertTrue(covers("Lardons", "lardons fumés"))
        assertTrue(covers("Fruit de la passion", "fruits de la passion"))
    }

    @Test fun sameWordOtherProduct() {
        assertFalse(covers("Pomme", "pommes de terre"))
        assertFalse(covers("Lait", "lait de coco"))
        assertFalse(covers("Crème", "crème de coco"))
        assertFalse(covers("Noix", "noix de cajou"))
        assertFalse(covers("Riz", "vermicelles de riz"))
        assertFalse(covers("Beurre", "beurre de cacahuètes"))
        assertFalse(covers("Citron", "citron vert"))
        assertFalse(covers("Pâtes", "pâte feuilletée"))
        assertFalse(covers("Ail", "volaille"))
        assertFalse(covers("Chou", "choux de Bruxelles"))
        assertTrue(covers("Lait", "lait demi-écrémé"))
        assertTrue(covers("Riz", "riz arborio"))
    }

    @Test fun pantryIsNeverMissing() {
        for (n in listOf("sel", "gros sel", "cube bouillon de légumes", "huile d'olive", "brins de thym", "c. à soupe de farine", "eau tiède", "sucre", "feuilles de laurier", "papier cuisson", "moule à cake"))
            assertNull(n, recipe("r", n, "oignon"))
        // Le mot est là, mais ce n'est pas du sel ni de l'huile.
        for (n in listOf("beurre demi-sel", "thon à l'huile d'olive", "moules", "fromage frais aux herbes")) assertEquals(n, 2, recipe("r", n, "oignon")!!.names.size)
    }

    @Test fun bestFirst() {
        val rs = listOfNotNull(
            recipe("manque2", "poulet", "riz", "poivron", "courgette"),
            recipe("tout", "poulet", "riz"),
            recipe("manque1", "poulet", "riz", "carotte"),
            recipe("un-seul", "poulet", "navet"),
            recipe("trop", "poulet", "riz", "a1", "b1", "c1", "d1", "e1"),
        )
        val f = FridgeMatch.search(rs, listOf("Poulet", "Riz"))
        assertEquals(listOf("tout", "manque1", "manque2"), f.map { it.recipe.id })
        assertEquals(listOf("carotte"), f[1].missing)
        assertTrue(FridgeMatch.search(rs, emptyList()).isEmpty())
        // Un seul ingrédient : les recettes qui n'utilisent que lui comptent aussi.
        assertTrue(FridgeMatch.search(rs, listOf("Navet")).any { it.recipe.id == "un-seul" })
    }

    @Test fun savedFile() {
        val rs = listOfNotNull(recipe("a", "œufs", "crème"), recipe("b", "riz", "thon"))
        val bytes = ByteArrayOutputStream().also { FridgeRecipe.write(DataOutputStream(it), rs) }.toByteArray()
        val back = FridgeRecipe.read(DataInputStream(ByteArrayInputStream(bytes)))!!
        assertEquals(rs.map { Triple(it.id, it.names, it.norms) }, back.map { Triple(it.id, it.names, it.norms) })
        assertNull(FridgeRecipe.read(DataInputStream(ByteArrayInputStream(ByteArray(8) { 9 }))))
    }

    @Test fun shelves() {
        val s = FridgeShelf.parse(File("../app/src/main/assets/frigo.json").readText())
        assertTrue(s.size >= 10 && s.all { it.title.isNotBlank() && it.items.isNotEmpty() })
        val all = s.flatMap { it.items }
        assertEquals("ingrédients en double", all.size, all.map { FridgeMatch.key(it) }.toSet().size)
        assertTrue(FridgeMatch.same("pommes de terre", "Pomme de terre"))
    }
}
