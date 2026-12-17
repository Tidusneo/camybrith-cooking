package app.toque.recipes

import app.toque.ToqueApp
import app.toque.core.recipes.Portions
import app.toque.core.recipes.Recipe
import app.toque.core.recipes.ShopEntry
import app.toque.core.recipes.ShopItem
import app.toque.core.recipes.ShopState
import app.toque.core.recipes.ShoppingList

/** Liste de courses enregistrée sur le robot (recettes choisies, lignes cochées). */
class Shopping(private val app: ToqueApp) {
    @Volatile var state: ShopState = ShoppingList.decode(app.prefs.shoppingList)
        private set

    /** Change à chaque modification (pour Home Assistant). */
    @Volatile var revision = 0
        private set

    private fun save(s: ShopState) {
        state = s
        revision++
        app.prefs.shoppingList = ShoppingList.encode(s)
    }

    fun add(recipeId: String, servings: Int) = save(ShoppingList.add(state, ShopEntry(recipeId, servings)))

    fun remove(recipeId: String) = save(ShoppingList.remove(state, recipeId))

    fun toggle(key: String) = save(ShoppingList.toggle(state, key))

    fun clear() = save(ShopState())

    fun contains(recipeId: String): Boolean = state.entries.any { it.recipeId == recipeId }

    /** Recettes de la liste, recalculées pour leurs portions (les recettes supprimées sont ignorées). */
    fun recipes(): List<Pair<ShopEntry, Recipe>> = state.entries.mapNotNull { e ->
        val r = try { app.recipes.get(e.recipeId) } catch (_: Exception) { null } ?: return@mapNotNull null
        e to Portions.scale(r, e.servings).recipe
    }

    fun items(): List<ShopItem> = ShoppingList.build(recipes().map { it.second })

    /** Lignes encore à acheter. */
    fun remaining(): List<ShopItem> = items().filter { it.key !in state.checked }
}
