package app.toque.core.recipes

import app.toque.core.json.Json
import app.toque.core.json.list
import app.toque.core.json.obj
import app.toque.core.json.str
import java.io.DataInputStream
import java.io.DataOutputStream

/**
 * « Mon frigo » : que cuisiner avec ce qu'on a. Rayons d'ingrédients et principe du classement repris
 * de Bae best bae cuisine (rhaiza93, licence MIT, https://github.com/rhaiza93/bae-cuisine).
 * Les règles portent sur des ingrédients écrits en français.
 */
class FridgeShelf(val title: String, val items: List<String>) {
    companion object {
        /** `[{"t": "Légumes", "l": ["Oignon", …]}, …]` */
        fun parse(json: String): List<FridgeShelf> = Json.parse(json).list().map { e ->
            FridgeShelf(e.obj().str("t").orEmpty(), e.obj()["l"].list().mapNotNull { it as? String })
        }
    }
}

/**
 * Ce qu'il faut avoir pour une recette : sans ce qu'on a toujours (sel, huile, épices…) ni les ustensiles.
 * [names] : à afficher ; [norms] : les mêmes sans accents, entourés d'espaces, pour la comparaison.
 */
class FridgeRecipe(val id: String, val names: List<String>, val norms: List<String>) {
    companion object {
        private const val FILE_VERSION = 1

        /** null si la recette ne dit pas assez d'ingrédients pour être proposée. */
        fun of(r: Recipe): FridgeRecipe? {
            val names = ArrayList<String>()
            val norms = ArrayList<String>()
            for (i in r.allIngredients) {
                val name = i.name.substringBefore(',').substringBefore('(').trim()
                val n = TextNorm.normalize(name)
                if (n.isEmpty() || FridgeMatch.alwaysThere(n)) continue
                val padded = " $n "
                if (padded in norms) continue
                names += name
                norms += padded
            }
            return if (names.size < 2) null else FridgeRecipe(r.id, names, norms)
        }

        fun write(out: DataOutputStream, list: List<FridgeRecipe>) {
            out.writeInt(FILE_VERSION)
            out.writeInt(list.size)
            for (r in list) {
                out.writeUTF(r.id)
                out.writeInt(r.names.size)
                for (k in r.names.indices) {
                    out.writeUTF(r.names[k])
                    out.writeUTF(r.norms[k])
                }
            }
        }

        /** null si le fichier vient d'une autre version. */
        fun read(input: DataInputStream): List<FridgeRecipe>? {
            if (input.readInt() != FILE_VERSION) return null
            return List(input.readInt()) {
                val id = input.readUTF()
                val names = ArrayList<String>()
                val norms = ArrayList<String>()
                for (k in 0 until input.readInt()) {
                    names += input.readUTF()
                    norms += input.readUTF()
                }
                FridgeRecipe(id, names, norms)
            }
        }
    }
}

object FridgeMatch {
    class Found(val recipe: FridgeRecipe, val got: Int, val missing: List<String>)

    /** Mots qui précèdent souvent l'ingrédient : « brins de », « c. à soupe de », « gros ». */
    private const val BEFORE = "^(?:(?:[a-z0-9]+ ){1,3}(?:de |d )|gros |cubes? |un peu de )?"
    private val PANTRY = Regex(
        BEFORE + "(?:sel|poivre|huile|eau|sucre|farine|epices?|bouillon|vinaigre|levure|cumin|paprika|curry|curcuma|cannelle|muscade|origan|thym" +
            "|laurier|romarin|moutarde|sauce soja|concentre|maizena|fecule|bicarbonate|vanille|piment|herbes|ail en poudre|gingembre moulu" +
            "|coriandre|glacons?|matiere grasse|persil|ciboulette|basilic|aneth|menthe|cerfeuil|estragon)\\b",
    )
    private val TOOLS = Regex("^(?:plat a gratin|moules? (?:a|en|de|pour)\\b|papier|film|sachet pour|bocaux|bocal|steamtop|soudeuse|en plus|egalement|aussi)")

    /** Ce qu'on a toujours chez soi, ou qui n'est pas un ingrédient : ne compte ni comme « j'ai » ni comme « il manque ». */
    fun alwaysThere(norm: String): Boolean = PANTRY.containsMatchIn(norm) || TOOLS.containsMatchIn(norm)

    /** Produits différents malgré le même mot : avoir des pommes ne donne pas des pommes de terre. */
    private val NOT = mapOf(
        "pomme" to Regex("pommes? de terre"),
        "lait" to Regex("laits? (?:de (?:coco|soja|riz)|d (?:amandes?|avoine)|concentre|fermente)|au lait"),
        "creme" to Regex("cremes? (?:de (?:coco|marrons?|cassis|cacao|sesame)|glacee?|patissiere)"),
        "beurre" to Regex("beurre de (?:cacahuetes?|cacao|coco)|petits? beurre"),
        "noix" to Regex("noix (?:de (?:coco|cajou|pecan|macadamia|veau|saint|st)|st|saint)"),
        "riz" to Regex("(?:vermicelles?|galettes?|nouilles?|feuilles?|pates|papier|lait) de riz"),
        "citron" to Regex("citrons? verts?"),
        "tomate" to Regex("tomates? sechees?"),
        "chou" to Regex("choux? (?:fleurs?|raves?|de bruxelles)|a choux"),
        "celeri" to Regex("celeris? raves?"),
        "pates" to Regex("pates? (?:feuilletee?s?|brisee?s?|sablee?s?|filo|phyllo|a |d |de (?:curry|piment|miso|sesame|crevettes?|haricots?))"),
        "pain" to Regex("pains? d epices?"),
        "raisin" to Regex("raisins? secs?"),
        "saumon" to Regex("oeufs? de saumon"),
        "oeuf" to Regex("oeufs? de (?:saumon|lump|truite)"),
    )

    /** Un ingrédient du frigo : mots entiers, pluriels compris. */
    private class Word(val start: String, val re: Regex, val not: Regex?) {
        fun inside(n: String): Boolean {
            if (!n.contains(start)) return false
            return re.containsMatchIn(if (not == null) n else not.replace(n, " "))
        }
    }

    private fun word(w: String): Word? {
        val n = TextNorm.normalize(w)
        val parts = n.split(' ').filter { it.length > 1 }
        if (parts.isEmpty()) return null
        val stems = parts.map { trim(it) }
        return Word(" " + stems[0], Regex(stems.joinToString(" (?:[a-z]+ )?", " ", " ") { it + "[sx]?" }), NOT[n] ?: NOT[trim(n)])
    }

    private fun trim(w: String) = if (w.endsWith('s') || w.endsWith('x')) w.dropLast(1) else w

    /** Même ingrédient, au pluriel ou aux accents près. */
    fun same(a: String, b: String): Boolean = key(a) == key(b)

    fun key(w: String): String = TextNorm.normalize(w).split(' ').joinToString(" ") { trim(it) }

    /**
     * Recettes possibles avec [have], les meilleures d'abord : tout y est, puis celles où il manque le moins.
     * Avec deux ingrédients ou plus, une recette doit en utiliser au moins deux.
     */
    fun search(recipes: List<FridgeRecipe>, have: Collection<String>): List<Found> {
        val words = have.mapNotNull { word(it) }
        if (words.isEmpty()) return emptyList()
        val need = if (words.size >= 2) 2 else 1
        val out = ArrayList<Found>()
        for (r in recipes) {
            var missing: ArrayList<String>? = null
            for (k in r.norms.indices) {
                val n = r.norms[k]
                if (words.none { it.inside(n) }) (missing ?: ArrayList<String>().also { missing = it }) += r.names[k]
            }
            val gone: List<String> = missing ?: emptyList()
            val got = r.norms.size - gone.size
            if (got < need || gone.size > MAX_MISSING) continue
            out += Found(r, got, gone)
        }
        return out.sortedWith(compareBy({ it.missing.isNotEmpty() }, { it.missing.size * 1.6 - it.got * 3 }))
    }

    const val MAX_MISSING = 4
}
