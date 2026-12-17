package app.toque.core.recipes

import app.toque.core.i18n.I18n
import app.toque.core.i18n.tr
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/*
 * Recalcul des portions : une recette pour 4 devient une recette pour 6. Les quantités de la liste
 * d'ingrédients, les pesées et les quantités écrites dans le texte des étapes (« 200 g de farine »)
 * sont multipliées ; les temps, vitesses et températures restent ceux de la recette. Logique pure,
 * testée sans Android.
 */

/** Recette recalculée, avec ses avertissements (à afficher tels quels). */
data class ScaledRecipe(val recipe: Recipe, val factor: Double, val warnings: List<String>)

object Portions {
    /** Volume utile du bol (Monsieur Cuisine Smart et Connect : 4,5 l au total, 3 l utiles). */
    const val BOWL_USEFUL_ML = 3000

    const val MIN = 1
    const val MAX = 12

    /** Portions qu'on peut choisir pour cette recette (vide si la recette ne dit pas pour combien). */
    fun range(r: Recipe): IntRange = if (r.servings > 0) MIN..maxOf(MAX, r.servings) else IntRange.EMPTY

    fun scale(r: Recipe, servings: Int): ScaledRecipe {
        if (r.servings <= 0 || servings <= 0 || servings == r.servings) return ScaledRecipe(r, 1.0, emptyList())
        val f = servings.toDouble() / r.servings
        val groups = r.ingredients.map { g -> g.copy(items = g.items.map { scaleIngredient(it, f) }) }
        val steps = r.steps.map { s ->
            s.copy(
                text = scaleText(s.text, f),
                weigh = s.weigh?.let { w -> w.copy(grams = maxOf(1, roundMass(w.grams * f).roundToInt())) },
            )
        }
        val scaled = r.copy(servings = servings, ingredients = groups, steps = steps)
        val warnings = ArrayList<String>()
        if (r.machineSteps > 0) warnings += tr("Temps, vitesses et températures restent ceux de la recette : surveillez la cuisson.")
        if (f > 1) {
            val ml = estimatedMl(scaled.allIngredients)
            if (ml > BOWL_USEFUL_ML) warnings += tr("Environ %s d'ingrédients : plus que les 3 litres utiles du bol. Préparez en deux fois.", litres(ml))
        }
        return ScaledRecipe(scaled, f, warnings)
    }

    // ------------------------------------------------------------------ ingrédients

    fun scaleIngredient(i: Ingredient, f: Double): Ingredient {
        if (i.qty.isBlank()) return i
        val unit = QtyUnit.of(i.unit.trim())
        val parts = i.qty.trim().split(Regex("\\s*[-–]\\s*"))
        val scaled = parts.map { p -> parseAmount(p)?.let { format(it * f, unit) } ?: return i }
        return i.copy(qty = scaled.distinct().joinToString(" - "))
    }

    /** « 120 », « 1 ½ », « 1,5 », « 3/4 » ; null si ce n'est pas un nombre. */
    fun parseAmount(s: String): Double? {
        val t = s.trim()
        if (t.isEmpty()) return null
        var total = 0.0
        for (tok in t.split(Regex("\\s+"))) total += parseToken(tok) ?: return null
        return total
    }

    private fun parseToken(raw: String): Double? {
        // « 1½ » collé
        val glued = Regex("^(\\d+)([½¼¾⅓⅔])$").find(raw)
        if (glued != null) return glued.groupValues[1].toDouble() + (parseToken(glued.groupValues[2]) ?: return null)
        return when (raw) {
            "½" -> 0.5
            "¼" -> 0.25
            "¾" -> 0.75
            "⅓" -> 1.0 / 3
            "⅔" -> 2.0 / 3
            else -> if (raw.contains('/')) {
                val (a, b) = raw.split('/', limit = 2)
                val n = a.toDoubleOrNull()
                val d = b.toDoubleOrNull()
                if (n == null || d == null || d == 0.0) null else n / d
            } else raw.replace(',', '.').toDoubleOrNull()
        }
    }

    /**
     * Quantité lisible : grammes et millilitres arrondis à 5 au-dessus de 100, à l'unité au-dessus
     * de 10 ; centilitres au demi ; kilos et litres à deux décimales ; pièces et cuillères au quart (« 1 ½ », « ¾ »).
     */
    fun format(x: Double, unit: QtyUnit?): String = when (unit) {
        QtyUnit.G, QtyUnit.ML -> number(roundMass(x))
        QtyUnit.CL, QtyUnit.DL -> number(maxOf(0.5, (x * 2).roundToInt() / 2.0))
        QtyUnit.KG, QtyUnit.L -> number((x * 100).roundToInt() / 100.0)
        null -> fraction(x)
    }

    private fun roundMass(x: Double): Double = when {
        x >= 100 -> (x / 5).roundToInt() * 5.0
        x >= 10 -> x.roundToInt().toDouble()
        x >= 1 -> (x * 2).roundToInt() / 2.0
        else -> maxOf(0.5, (x * 10).roundToInt() / 10.0)
    }

    private fun number(x: Double): String {
        if (abs(x - x.roundToInt()) < 1e-9) return x.roundToInt().toString()
        val s = String.format(I18n.locale, "%.2f", x).trimEnd('0')
        return s.trimEnd('.', ',')
    }

    private fun fraction(x: Double): String {
        val q = maxOf(0.25, (x * 4).roundToInt() / 4.0)
        val whole = floor(q).toInt()
        val frac = when (((q - whole) * 4).roundToInt()) { 1 -> "¼"; 2 -> "½"; 3 -> "¾"; else -> "" }
        return when {
            whole == 0 -> frac
            frac.isEmpty() -> whole.toString()
            else -> "$whole $frac"
        }
    }

    // ------------------------------------------------------------------ texte des étapes

    private val inText = Regex(
        "(?<![\\w,.])(\\d+(?:[.,]\\d+)?|\\d+\\s?/\\s?\\d+|½|¼|¾)(\\s*)" +
            "(kilogrammes?|kilos?|kg|grammes?|gr|g|millilitres?|ml|centilitres?|cl|décilitres?|decilitres?|dl|litres?|l)(?![\\w])",
        RegexOption.IGNORE_CASE,
    )

    /** Multiplie les masses et volumes écrits dans un texte ; le reste (°C, minutes, vitesse) ne bouge pas. */
    fun scaleText(text: String, f: Double): String = inText.replace(text) { m ->
        val amount = parseToken(m.groupValues[1].replace(" ", "")) ?: return@replace m.value
        val unit = QtyUnit.of(m.groupValues[3]) ?: return@replace m.value
        format(amount * f, unit) + m.groupValues[2] + m.groupValues[3]
    }

    // ------------------------------------------------------------------ volume dans le bol

    /** Volume approximatif de tout ce qui a une masse ou un volume dans la liste, en ml. */
    fun estimatedMl(ingredients: List<Ingredient>): Int =
        Quantities.weighable(ingredients).sumOf { (_, t) -> if (t.unit.volume) t.unit.base(t.amount) else t.grams / (t.info?.density ?: 1.0) }
            .roundToInt()

    private fun litres(ml: Int): String = String.format(I18n.locale, "%.1f l", ml / 1000.0)
}
