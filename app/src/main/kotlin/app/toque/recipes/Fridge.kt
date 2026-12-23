package app.toque.recipes

import android.content.Context
import android.os.Handler
import android.os.Looper
import app.toque.ToqueApp
import app.toque.core.i18n.I18n
import app.toque.core.recipes.FridgeMatch
import app.toque.core.recipes.FridgeShelf
import app.toque.core.recipes.SearchIndex
import java.util.concurrent.Executors

/**
 * Mon frigo : ce qu'on a, gardé d'une fois sur l'autre, et les recettes possibles.
 * Enregistré dans son propre fichier (« frigo ») : ni la base des recettes ni les réglages ne changent.
 * À utiliser depuis le fil principal ; la recherche se fait à côté.
 */
class Fridge(private val app: ToqueApp) {
    class Found(val entry: SearchIndex.Entry, val missing: List<String>)

    private val store = app.getSharedPreferences("frigo", Context.MODE_PRIVATE)
    private val main = Handler(Looper.getMainLooper())
    private val exec = Executors.newSingleThreadExecutor { r -> Thread(r, "toque-frigo").apply { priority = Thread.NORM_PRIORITY - 1 } }
    private val listeners = ArrayList<() -> Unit>()
    private val have = LinkedHashSet((store.getString("items", "") ?: "").split('\n').filter { it.isNotBlank() })

    /** Les ingrédients des rayons et les règles sont en français : pas de frigo dans les autres langues. */
    val available: Boolean get() = I18n.code == "fr"

    val shelves: List<FridgeShelf> by lazy {
        try {
            FridgeShelf.parse(app.assets.open("frigo.json").use { it.readBytes().toString(Charsets.UTF_8) })
        } catch (e: Exception) {
            app.log.write("frigo", "rayons illisibles : $e")
            emptyList()
        }
    }
    val all: List<String> by lazy { shelves.flatMap { it.items } }

    val items: Set<String> get() = have

    /** Choix de l'accueil quand le frigo est rempli : les favoris plutôt que « Avec ce que j'ai ». */
    var homeFavorites: Boolean
        get() = store.getBoolean("homeFavorites", false)
        set(v) { store.edit().putBoolean("homeFavorites", v).apply() }

    /** Recettes possibles, les meilleures d'abord. */
    var found: List<Found> = emptyList()
        private set
    /** Vrai pendant la recherche (longue la première fois : tout le catalogue est lu). */
    var busy = false
        private set

    @Volatile private var generation = 0
    private var doneFor: Any? = null

    fun onChange(l: () -> Unit): () -> Unit {
        listeners += l
        return { listeners -= l }
    }

    private fun notifyChanged() { for (l in ArrayList(listeners)) l() }

    fun toggle(w: String) {
        if (!have.remove(w)) have += w
        changed()
    }

    fun add(words: Collection<String>) {
        if (have.addAll(words)) changed()
    }

    fun clear() {
        have.clear()
        changed()
    }

    /** Le nom du rayon pour ce mot (« pommes de terre » → « Pomme de terre »), sinon le mot tel quel. */
    fun known(w: String): String {
        val k = FridgeMatch.key(w)
        return all.firstOrNull { FridgeMatch.key(it) == k } ?: w.trim().take(40).replaceFirstChar { it.uppercaseChar() }
    }

    private fun changed() {
        store.edit().putString("items", have.joinToString("\n")).apply()
        update()
    }

    /** Refait la recherche si le frigo ou le catalogue a changé, puis prévient les écrans. */
    fun update() {
        val repo = app.recipes
        if (!available || !repo.loaded) return
        val list = have.toList()
        val index = repo.index
        val key = Triple(list, index.entries.size, repo.revision)
        if (key == doneFor) return
        doneFor = key
        val gen = ++generation
        if (list.isEmpty()) {
            found = emptyList()
            busy = false
            notifyChanged()
            return
        }
        busy = true
        notifyChanged()
        repo.runInBackground {
            val recipes = try { repo.fridgeRecipes() } catch (e: Exception) { app.log.write("frigo", "ingrédients illisibles : $e"); emptyList() }
            exec.execute {
                if (gen != generation) return@execute
                val result = try {
                    val byId = index.entries.associateBy { it.id }
                    FridgeMatch.search(recipes, list).mapNotNull { f -> byId[f.recipe.id]?.let { Found(it, f.missing) } }
                } catch (e: Exception) {
                    app.log.write("frigo", "recherche impossible : $e")
                    emptyList()
                }
                main.post {
                    if (gen != generation) return@post
                    found = result
                    busy = false
                    notifyChanged()
                }
            }
        }
    }
}
