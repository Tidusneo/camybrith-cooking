package app.toque.ui.screens

import android.graphics.drawable.ColorDrawable
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import app.toque.core.i18n.tr
import app.toque.core.recipes.TextNorm
import app.toque.recipes.Fridge
import app.toque.ui.Icon
import app.toque.ui.MainActivity
import app.toque.ui.RecipeCard
import app.toque.ui.Screen
import app.toque.ui.Section
import app.toque.ui.Ui
import app.toque.ui.tap

/** Mon frigo : rayons à gauche, ingrédients en grand à droite, recherche en haut (d'après l'écran de Bae best bae cuisine). */
class FridgeScreen(a: MainActivity) : Screen(a) {
    override val title = tr("Mon frigo")
    override val section = Section.HOME

    private val fridge = a.app.fridge
    /** Rayon affiché ; -1 : ce que j'ai. */
    private var shelf = if (fridge.items.isEmpty()) 0 else MINE
    private var query = ""
    private var unsub: (() -> Unit)? = null
    private lateinit var input: EditText
    private lateinit var shelves: LinearLayout
    private lateinit var grid: LinearLayout
    private lateinit var gridScroll: ScrollView
    private lateinit var note: TextView
    private lateinit var go: LinearLayout

    override fun build(): View {
        val root = Ui.vertical(c)
        root.setPadding(Ui.u(24), Ui.u(2), Ui.u(22), Ui.u(16))

        val bar = Ui.horizontal(c)
        val field = Ui.horizontal(c)
        field.setPadding(Ui.u(20), 0, Ui.u(16), 0)
        field.background = Ui.round(Ui.SURFACE, 27f)
        Ui.lift(field, 2f)
        field.addView(Icon(c, Icon.Kind.SEARCH, Ui.TEXT2).apply { strokeWidth = 2.1f }, LinearLayout.LayoutParams(Ui.u(23), Ui.u(23)).apply { rightMargin = Ui.u(12) })
        input = EditText(c).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_PX, Ui.uf(18.5f))
            setTextColor(Ui.TEXT)
            setHintTextColor(Ui.TEXT3)
            hint = tr("poulet, riz, crème…")
            background = null
            setPadding(0, 0, 0, 0)
            setSingleLine()
            imeOptions = EditorInfo.IME_ACTION_DONE or EditorInfo.IME_FLAG_NO_EXTRACT_UI
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, st: Int, c1: Int, a1: Int) {}
                override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c1: Int) {}
                override fun afterTextChanged(s: Editable?) { query = s?.toString() ?: ""; drawGrid() }
            })
            setOnEditorActionListener { _, _, _ -> addTyped(); true }
        }
        field.addView(input, LinearLayout.LayoutParams(0, Ui.MATCH, 1f))
        bar.addView(field, LinearLayout.LayoutParams(0, Ui.u(54), 1f).apply { rightMargin = Ui.u(12) })
        bar.addView(Ui.button(c, tr("Vider"), Ui.Style.SECONDARY, height = 54, textSize = 17f) {
            if (fridge.items.isNotEmpty()) a.confirm(tr("Vider le frigo ?"), tr("Tous les ingrédients seront retirés. Les recettes ne changent pas."), tr("Vider"), icon = Icon.Kind.FRIDGE) { fridge.clear() }
        })
        root.addView(bar)

        val middle = Ui.horizontal(c, Gravity.TOP)
        shelves = Ui.vertical(c)
        middle.addView(Ui.scroll(c, shelves), LinearLayout.LayoutParams(Ui.u(214), Ui.MATCH).apply { rightMargin = Ui.u(18) })
        grid = Ui.vertical(c)
        gridScroll = Ui.scroll(c, grid)
        middle.addView(gridScroll, LinearLayout.LayoutParams(0, Ui.MATCH, 1f))
        root.addView(middle, LinearLayout.LayoutParams(Ui.MATCH, 0, 1f).apply { topMargin = Ui.u(14); bottomMargin = Ui.u(12) })

        val bottom = Ui.horizontal(c)
        note = Ui.text(c, "", 16f, Ui.TEXT2)
        bottom.addView(note, LinearLayout.LayoutParams(0, Ui.WRAP, 1f))
        go = Ui.button(c, tr("Voir les recettes"), Ui.Style.PRIMARY, Icon.Kind.BOOK, height = 56) { a.push(FridgeResultsScreen(a)) }
        bottom.addView(go, Ui.lp(Ui.WRAP, Ui.WRAP, l = 16))
        root.addView(bottom)
        return root
    }

    /** « poulet, riz et crème » : tout d'un coup. Un mot inconnu est gardé tel quel. */
    private fun addTyped() {
        val words = query.split(',', ';', '\n').flatMap { it.split(" et ") }.map { it.trim() }.filter { it.length > 1 }.map { fridge.known(it) }
        a.hideKeyboard()
        if (words.isEmpty()) return
        shelf = MINE
        input.setText("")
        fridge.add(words)
        draw()
    }

    private fun draw() {
        drawShelves()
        drawGrid()
        drawNote()
    }

    private fun drawShelves() {
        shelves.removeAllViews()
        fun line(label: String, n: Int, at: Int) {
            val on = shelf == at && query.isBlank()
            val row = Ui.horizontal(c)
            row.setPadding(Ui.u(14), 0, Ui.u(13), 0)
            row.background = Ui.pressable(Ui.round(if (on) Ui.ACCENT_SOFT else 0, 14f), 14f)
            row.addView(Ui.ellipsize(Ui.text(c, label, 17f, if (on) Ui.ACCENT else Ui.TEXT, if (on) Ui.MEDIUM else Ui.REGULAR)), LinearLayout.LayoutParams(0, Ui.WRAP, 1f))
            if (n > 0) row.addView(Ui.text(c, "$n", 17f, Ui.ACCENT, Ui.MEDIUM))
            row.isClickable = true
            row.contentDescription = label
            row.tap {
                a.hideKeyboard()
                shelf = at
                if (query.isNotEmpty()) input.setText("")
                gridScroll.scrollTo(0, 0)
                draw()
            }
            shelves.addView(row, LinearLayout.LayoutParams(Ui.MATCH, Ui.u(46)))
        }
        line(tr("Ce que j'ai"), fridge.items.size, MINE)
        for ((i, s) in fridge.shelves.withIndex()) line(s.title, s.items.count { it in fridge.items }, i)
    }

    private fun drawGrid() {
        grid.removeAllViews()
        val typed = query.substringAfterLast(',').trim()
        val q = TextNorm.normalize(typed)
        val searching = q.length >= 2
        val items = when {
            searching -> fridge.all.filter { w -> val n = TextNorm.normalize(w); n.startsWith(q) || n.contains(" $q") }.take(24)
            shelf == MINE -> fridge.items.toList()
            else -> fridge.shelves.getOrNull(shelf)?.items.orEmpty()
        }
        if (searching && fridge.known(typed) !in items) {
            grid.addView(Ui.button(c, tr("Ajouter « %s »", fridge.known(typed)), Ui.Style.SECONDARY, Icon.Kind.PLUS, height = 54, textSize = 17f) { addTyped() },
                Ui.lp(Ui.WRAP, Ui.WRAP, b = 10))
        }
        if (items.isEmpty() && !searching) grid.addView(Ui.text(c, tr("Rien pour l'instant. Choisissez un rayon, ou tapez plusieurs ingrédients séparés par des virgules."), 18f, Ui.TEXT2)
            .apply { setLineSpacing(0f, 1.2f) }, Ui.lp(t = 10))
        for (four in items.chunked(4)) {
            val line = Ui.horizontal(c)
            for (k in 0..3) {
                val w = four.getOrNull(k)
                val v: View = if (w == null) View(c) else {
                    val on = w in fridge.items
                    Ui.ellipsize(Ui.text(c, w, if (w.length > 14) 15f else 17f, if (on) Ui.ON_ACCENT else Ui.TEXT, Ui.MEDIUM), 2).apply {
                        gravity = Gravity.CENTER
                        setPadding(Ui.u(6), 0, Ui.u(6), 0)
                        background = Ui.pressable(Ui.round(if (on) Ui.ACCENT else Ui.SURFACE, 16f), 16f)
                        isClickable = true
                        isSelected = on
                        contentDescription = w
                        tap {
                            if (query.isNotEmpty()) input.setText("")
                            fridge.toggle(w)
                            draw()
                        }
                    }
                }
                line.addView(v, LinearLayout.LayoutParams(0, Ui.u(56), 1f).apply { if (k < 3) rightMargin = Ui.u(10) })
            }
            grid.addView(line, Ui.lp(b = 10))
        }
    }

    private fun drawNote() {
        val full = fridge.found.count { it.missing.isEmpty() }
        val near = fridge.found.count { it.missing.size in 1..2 }
        note.text = when {
            fridge.items.isEmpty() -> tr("Sel, huile, farine, herbes et épices sont toujours comptés.")
            fridge.busy && fridge.found.isEmpty() -> tr("Recherche des recettes…")
            else -> tr("Tous les ingrédients sélectionnés : %d · il manque 1 ou 2 choses : %d", full, near)
        }
        Ui.setButtonEnabled(go, fridge.found.isNotEmpty())
    }

    override fun onShow() {
        draw()
        unsub = fridge.onChange { draw() }
        val repo = a.app.recipes.onChange { fridge.update() }
        val first = unsub
        unsub = { first?.invoke(); repo() }
        fridge.update()
    }

    override fun onHide() {
        unsub?.invoke()
        unsub = null
    }

    override fun onKnob(delta: Int): Boolean {
        gridScroll.smoothScrollBy(0, delta * Ui.u(120))
        return true
    }

    private companion object {
        const val MINE = -1
    }
}

/** Recettes possibles avec le frigo : tous les ingrédients sélectionnés, puis ce qui manque le moins. */
class FridgeResultsScreen(a: MainActivity) : Screen(a) {
    override val title = tr("Avec ce que j'ai")
    override val section = Section.HOME

    private val fridge = a.app.fridge
    private var tab = -1
    private var groups: List<List<Fridge.Found>> = List(3) { emptyList() }
    private var unsub: (() -> Unit)? = null
    private lateinit var tabs: FrameLayout
    private lateinit var grid: GridView
    private lateinit var empty: TextView
    private val adapter = Adapter()

    override fun build(): View {
        val root = Ui.vertical(c)
        root.setPadding(Ui.u(24), Ui.u(2), Ui.u(22), 0)
        tabs = FrameLayout(c)
        root.addView(tabs, Ui.lp(Ui.WRAP, Ui.WRAP, b = 12))
        val body = FrameLayout(c)
        grid = GridView(c).apply {
            numColumns = 4
            horizontalSpacing = Ui.u(14)
            verticalSpacing = Ui.u(14)
            stretchMode = GridView.STRETCH_COLUMN_WIDTH
            selector = ColorDrawable(0)
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            setPadding(Ui.u(2), Ui.u(2), Ui.u(2), Ui.u(20))
            clipToPadding = false
            adapter = this@FridgeResultsScreen.adapter
            setOnItemClickListener { _, _, pos, _ ->
                val f = shown().getOrNull(pos) ?: return@setOnItemClickListener
                a.app.recipes.get(f.entry.id)?.let { a.push(RecipeScreen(a, it)) }
            }
        }
        body.addView(grid, Ui.flp())
        empty = Ui.text(c, "", 18f, Ui.TEXT2).apply { gravity = Gravity.CENTER }
        body.addView(empty, Ui.flp())
        root.addView(body, LinearLayout.LayoutParams(Ui.MATCH, 0, 1f))
        return root
    }

    private fun shown(): List<Fridge.Found> = groups.getOrNull(tab).orEmpty()

    private fun refresh() {
        val all = fridge.found
        groups = listOf(all.filter { it.missing.isEmpty() }, all.filter { it.missing.size in 1..2 }, all.filter { it.missing.size > 2 })
        // Au premier affichage : la première liste qui n'est pas vide.
        if (tab < 0 && all.isNotEmpty()) tab = groups.indexOfFirst { it.isNotEmpty() }
        tabs.removeAllViews()
        tabs.addView(Ui.segmented(c, listOf(
            Icon.Kind.CHECK to tr("Tous les ingrédients sélectionnés (%d)", groups[0].size),
            null to tr("Il manque 1 ou 2 choses (%d)", groups[1].size),
            null to tr("3 ou 4 choses (%d)", groups[2].size),
        ), maxOf(0, tab)) { tab = it; show(); grid.setSelection(0) })
        show()
    }

    private fun show() {
        adapter.notifyDataSetChanged()
        empty.text = if (fridge.busy) tr("Recherche des recettes…") else tr("Aucune recette ici pour l'instant.")
        empty.visibility = if (shown().isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onShow() {
        refresh()
        val first = fridge.onChange { refresh() }
        val second = a.app.recipes.onChange { fridge.update(); adapter.notifyDataSetChanged() }
        unsub = { first(); second() }
        fridge.update()
    }

    override fun onHide() {
        unsub?.invoke()
        unsub = null
    }

    override fun onKnob(delta: Int): Boolean {
        grid.smoothScrollBy(delta * Ui.u(240), 150)
        return true
    }

    private inner class Adapter : BaseAdapter() {
        override fun getCount() = shown().size
        override fun getItem(position: Int) = shown()[position]
        override fun getItemId(position: Int) = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val card = (convertView as? RecipeCard) ?: RecipeCard(c, 104).apply {
                layoutParams = AbsListView.LayoutParams(AbsListView.LayoutParams.MATCH_PARENT, AbsListView.LayoutParams.WRAP_CONTENT)
            }
            val f = shown()[position]
            card.bindFridge(f.entry, f.missing, a.app.recipes.isFavorite(f.entry.id), a.app.recipes.imageFile(f.entry.image))
            return card
        }
    }
}
