package app.toque.core.recipes

import app.toque.core.i18n.tr
import app.toque.core.json.Json
import app.toque.core.json.int
import app.toque.core.json.list
import app.toque.core.json.obj
import app.toque.core.json.str
import kotlin.math.roundToInt

/*
 * Liste de courses : les ingrédients de plusieurs recettes (avec leurs portions), regroupés.
 * « 200 g de farine » et « 0,3 kg de farine » donnent « 500 g farine » ; les pièces s'additionnent
 * (« 2 œufs » + « 3 œufs ») ; ce qui ne s'additionne pas reste côte à côte (« 1 c. à soupe + 1 pincée »).
 * L'eau du robinet n'y figure pas. Logique pure, testée sans Android.
 */

/** Une recette dans la liste, pour [servings] personnes (0 : celles de la recette). */
data class ShopEntry(val recipeId: String, val servings: Int = 0)

/** Une ligne de la liste. [key] reste stable d'un calcul à l'autre (pour cocher). */
data class ShopItem(val key: String, val name: String, val amount: String, val recipes: List<String>) {
    val display: String get() = if (amount.isBlank()) name else "$amount $name"
}

/** État enregistré : recettes choisies et lignes déjà cochées. */
data class ShopState(val entries: List<ShopEntry> = emptyList(), val checked: Set<String> = emptySet())

object ShoppingList {
    /** Ingrédients qu'on n'achète pas. */
    private val notBought by lazy {
        setOf("eau", "eau froide", "eau chaude", "eau tiede", "eau bouillante", "eau du robinet", "glacons").map { keyOf(it) }.toSet()
    }

    private enum class Kind { MASS, VOLUME, COUNT, OTHER }

    private class Acc(val name: String) {
        var grams = 0.0
        var ml = 0.0
        var count = 0.0
        /** Unité libre normalisée → (unité telle qu'écrite, total). */
        val other = LinkedHashMap<String, Pair<String, Double>>()
        /** Quantités qu'on ne sait pas lire (« quelques », « 1 botte »…), gardées telles quelles. */
        val loose = LinkedHashSet<String>()
        val recipes = LinkedHashSet<String>()
    }

    fun build(recipes: List<Recipe>): List<ShopItem> {
        val acc = LinkedHashMap<String, Acc>()
        for (r in recipes) for (i in r.allIngredients) {
            val name = i.name.trim()
            val key = keyOf(name)
            if (key.isEmpty() || key in notBought) continue
            val a = acc.getOrPut(key) { Acc(name) }
            a.recipes += r.title
            val qty = i.qty.trim().split(Regex("\\s*[-–]\\s*")).last() // fourchette : on prend le haut
            val amount = Portions.parseAmount(qty)
            val unit = QtyUnit.of(i.unit.trim())
            when {
                qty.isBlank() && i.unit.isBlank() -> {}
                amount == null -> a.loose += listOf(i.qty, i.unit).filter { it.isNotBlank() }.joinToString(" ")
                unit != null && !unit.volume -> a.grams += unit.base(amount)
                unit != null -> a.ml += unit.base(amount)
                i.unit.isBlank() -> a.count += amount
                else -> {
                    val u = Ingredients.norm(i.unit)
                    val prev = a.other[u]
                    a.other[u] = (prev?.first ?: i.unit.trim()) to ((prev?.second ?: 0.0) + amount)
                }
            }
        }
        return acc.map { (key, a) ->
            val parts = ArrayList<String>()
            if (a.grams > 0) parts += if (a.grams >= 1000) Portions.format(a.grams / 1000, QtyUnit.KG) + " kg" else Portions.format(a.grams, QtyUnit.G) + " g"
            if (a.ml > 0) parts += when {
                a.ml >= 1000 -> Portions.format(a.ml / 1000, QtyUnit.L) + " l"
                a.ml >= 10 && (a.ml % 10).roundToInt() == 0 -> Portions.format(a.ml / 10, QtyUnit.CL) + " cl"
                else -> Portions.format(a.ml, QtyUnit.ML) + " ml"
            }
            if (a.count > 0) parts += Portions.format(a.count, null)
            for ((unit, total) in a.other.values) parts += Portions.format(total, null) + " " + unit
            parts += a.loose
            ShopItem(key, a.name, parts.joinToString(" + "), a.recipes.toList())
        }.sortedBy { Ingredients.norm(it.name) }
    }

    /** Clé de regroupement : sans accents ni majuscules, au singulier (« Tomates » = « tomate »). */
    fun keyOf(name: String): String =
        Ingredients.norm(name).split(Regex("[^a-z0-9']+")).filter { it.isNotEmpty() }
            .joinToString(" ") { w -> if (w.length > 3) w.trimEnd('s', 'x') else w }

    /** Texte à envoyer sur un téléphone (QR code, copier-coller). */
    fun text(items: List<ShopItem>, checked: Set<String> = emptySet()): String = buildString {
        append(tr("Liste de courses")).append('\n')
        for (i in items) if (i.key !in checked) append("• ").append(i.display).append('\n')
    }.trimEnd()

    // ------------------------------------------------------------------ enregistrement

    fun encode(s: ShopState): String = Json.write(linkedMapOf(
        "recipes" to s.entries.map { linkedMapOf("id" to it.recipeId, "servings" to it.servings) },
        "checked" to s.checked.sorted(),
    ))

    fun decode(text: String): ShopState = try {
        val m = Json.parse(text).obj()
        ShopState(
            m["recipes"].list().mapNotNull { e ->
                val o = e.obj()
                val id = o.str("id")?.trim().orEmpty()
                if (id.isEmpty()) null else ShopEntry(id, (o.int("servings") ?: 0).coerceAtLeast(0))
            }.distinctBy { it.recipeId },
            m["checked"].list().mapNotNull { (it as? String)?.takeIf { k -> k.isNotBlank() } }.toSet(),
        )
    } catch (_: Exception) {
        ShopState()
    }

    /** Ajoute (ou met à jour les portions d') une recette. */
    fun add(s: ShopState, e: ShopEntry): ShopState = s.copy(entries = s.entries.filter { it.recipeId != e.recipeId } + e)

    fun remove(s: ShopState, recipeId: String): ShopState = s.copy(entries = s.entries.filter { it.recipeId != recipeId })

    fun toggle(s: ShopState, key: String): ShopState = s.copy(checked = if (key in s.checked) s.checked - key else s.checked + key)
}
