package app.toque.ui.screens

import android.graphics.Paint
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import app.toque.core.i18n.tr
import app.toque.core.recipes.Ingredients
import app.toque.core.recipes.ShoppingList
import app.toque.ui.Icon
import app.toque.ui.MainActivity
import app.toque.ui.Qr
import app.toque.ui.Screen
import app.toque.ui.Section
import app.toque.ui.Ui
import app.toque.ui.tap

/**
 * Liste de courses : les recettes choisies à gauche, les ingrédients regroupés à droite. Un appui
 * coche une ligne ; « Sur le téléphone » affiche la liste en QR code (texte simple).
 */
class ShoppingScreen(a: MainActivity) : Screen(a) {
    override val title = tr("Liste de courses")
    override val section = Section.RECIPES
    override val subtitle: String
        get() = a.app.shopping.state.entries.size.let { n -> if (n == 0) "" else tr("%d recettes", n) }

    private lateinit var left: LinearLayout
    private lateinit var right: LinearLayout

    override fun build(): View {
        val root = Ui.horizontal(c, Gravity.TOP)
        root.setPadding(Ui.u(24), Ui.u(4), Ui.u(22), Ui.u(18))
        left = Ui.vertical(c)
        root.addView(left, LinearLayout.LayoutParams(0, Ui.MATCH, 0.38f).apply { rightMargin = Ui.u(20) })
        val pane = FrameLayout(c)
        pane.background = Ui.round(Ui.SURFACE, 22f)
        Ui.lift(pane)
        right = Ui.vertical(c)
        right.setPadding(Ui.u(22), Ui.u(10), Ui.u(22), Ui.u(18))
        pane.addView(Ui.scroll(c, right), Ui.flp())
        root.addView(pane, LinearLayout.LayoutParams(0, Ui.MATCH, 0.62f))
        refresh()
        return root
    }

    private fun refresh() {
        a.refreshTitle()
        val shop = a.app.shopping
        val recipes = shop.recipes()
        left.removeAllViews()
        left.addView(Ui.label(c, tr("Recettes"), Ui.TEXT2, 12.5f), Ui.lp(t = 6, b = 4))
        val list = Ui.vertical(c)
        for ((entry, r) in recipes) {
            val row = Ui.horizontal(c, Gravity.CENTER_VERTICAL)
            row.background = Ui.round(Ui.SURFACE, 18f)
            row.setPadding(Ui.u(16), Ui.u(10), Ui.u(8), Ui.u(10))
            val col = Ui.vertical(c)
            col.addView(Ui.ellipsize(Ui.text(c, r.title, 17f, Ui.TEXT, Ui.MEDIUM)))
            if (r.servings > 0) col.addView(Ui.text(c, tr("%d pers.", r.servings), 14f, if (entry.servings > 0) Ui.ACCENT else Ui.TEXT3))
            row.addView(col, LinearLayout.LayoutParams(0, Ui.WRAP, 1f))
            val del = FrameLayout(c)
            del.background = Ui.pressable(Ui.round(Ui.SURFACE2, 19f), 19f)
            del.addView(Icon(c, Icon.Kind.CLOSE, Ui.TEXT2).apply { strokeWidth = 2.2f }, Ui.flp(Ui.u(15), Ui.u(15), Gravity.CENTER))
            del.isClickable = true
            del.contentDescription = tr("Retirer de la liste")
            del.tap {
                shop.remove(entry.recipeId)
                refresh()
            }
            row.addView(del, LinearLayout.LayoutParams(Ui.u(38), Ui.u(38)))
            list.addView(row, Ui.lp(b = 8))
        }
        if (recipes.isEmpty()) {
            list.addView(Ui.text(c, tr("Aucune recette. Sur une fiche recette, choisissez le nombre de personnes puis touchez « Courses »."), 16f, Ui.TEXT2)
                .apply { setLineSpacing(0f, 1.15f) }, Ui.lp(t = 6))
        }
        left.addView(Ui.scroll(c, list), LinearLayout.LayoutParams(Ui.MATCH, 0, 1f))
        val phone = Ui.button(c, tr("Sur le téléphone"), Ui.Style.PRIMARY, Icon.Kind.LINK, height = 56, textSize = 17f) { showQr() }
        Ui.setButtonEnabled(phone, recipes.isNotEmpty())
        left.addView(phone, Ui.lp(t = 10))
        val empty = Ui.button(c, tr("Vider la liste"), Ui.Style.GHOST, Icon.Kind.CLOSE, height = 50, textSize = 16f) {
            a.confirm(tr("Vider la liste ?"), tr("Toutes les recettes et les lignes cochées seront retirées."), tr("Vider")) {
                shop.clear()
                refresh()
            }
        }
        Ui.setButtonEnabled(empty, recipes.isNotEmpty())
        left.addView(empty, Ui.lp(t = 8))

        right.removeAllViews()
        val items = shop.items()
        val checked = shop.state.checked
        val todo = items.count { it.key !in checked }
        right.addView(Ui.label(c, if (items.isEmpty()) tr("Ingrédients") else tr("Ingrédients · %d à acheter", todo), Ui.TEXT2, 12.5f), Ui.lp(t = 6, b = 2))
        for (item in items.sortedBy { i -> if (i.key in checked) 1 else 0 }) {
            val done = item.key in checked
            val row = Ui.horizontal(c, Gravity.CENTER_VERTICAL)
            row.setPadding(0, Ui.u(10), 0, Ui.u(10))
            val box = FrameLayout(c)
            box.background = if (done) Ui.round(Ui.OK, 7f) else Ui.round(0, 7f, Ui.TEXT3, 1.6f)
            if (done) box.addView(Icon(c, Icon.Kind.CHECK, Ui.ON_ACCENT).apply { strokeWidth = 2.6f }, Ui.flp(Ui.u(14), Ui.u(14), Gravity.CENTER))
            row.addView(box, LinearLayout.LayoutParams(Ui.u(24), Ui.u(24)).apply { rightMargin = Ui.u(12) })
            val color = Ingredients.lookup(item.name)?.color
            if (color != null && !done) {
                row.addView(View(c).apply { background = Ui.round(color, 6f, Ui.shade(color, 0.72f), 1.2f) },
                    LinearLayout.LayoutParams(Ui.u(12), Ui.u(12)).apply { rightMargin = Ui.u(10) })
            }
            if (item.amount.isNotBlank()) {
                row.addView(Ui.text(c, item.amount, 17f, if (done) Ui.TEXT3 else Ui.TEXT, Ui.MEDIUM), Ui.lp(Ui.WRAP, Ui.WRAP, r = 8))
            }
            val name = Ui.text(c, item.name, 17f, if (done) Ui.TEXT3 else Ui.TEXT)
            if (done) name.paintFlags = name.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            row.addView(name, LinearLayout.LayoutParams(0, Ui.WRAP, 1f))
            if (item.recipes.size > 1) row.addView(Ui.text(c, tr("%d recettes", item.recipes.size), 13.5f, Ui.TEXT3))
            row.isClickable = true
            row.contentDescription = item.display
            row.tap {
                shop.toggle(item.key)
                refresh()
            }
            right.addView(row)
            right.addView(Ui.divider(c))
        }
        if (items.isEmpty()) right.addView(Ui.text(c, tr("La liste est vide."), 16f, Ui.TEXT3), Ui.lp(t = 8))
    }

    /** QR code du texte de la liste (lignes non cochées), à lire avec l'appareil photo du téléphone. */
    private fun showQr() {
        val shop = a.app.shopping
        val text = ShoppingList.text(shop.items(), shop.state.checked)
        val bmp = Qr.bitmap(text, Ui.u(380))
        if (bmp == null) {
            a.toast(tr("Liste trop longue pour un QR code : retirez une recette."), Ui.WARN)
            return
        }
        val card = Ui.vertical(c, Gravity.CENTER_HORIZONTAL)
        card.background = Ui.round(Ui.BG, 28f)
        card.setPadding(Ui.u(26), Ui.u(22), Ui.u(26), Ui.u(22))
        card.addView(Ui.title(c, tr("Liste de courses"), 25f))
        card.addView(Ui.text(c, tr("Visez ce code avec l'appareil photo du téléphone : la liste s'affiche en texte, à copier dans vos notes."),
            16f, Ui.TEXT2).apply { gravity = Gravity.CENTER; setLineSpacing(0f, 1.12f) }, Ui.lp(t = 8, b = 14))
        val img = ImageView(c).apply { setImageBitmap(bmp); scaleType = ImageView.ScaleType.FIT_CENTER }
        card.addView(img, LinearLayout.LayoutParams(Ui.u(380), Ui.u(380)))
        card.addView(Ui.button(c, tr("Fermer"), Ui.Style.SECONDARY, height = 52, textSize = 16f) { a.closeOverlay() }, Ui.lp(Ui.WRAP, Ui.WRAP, t = 16))
        a.showOverlay(card, 560)
    }

    override fun onShow() {
        if (::right.isInitialized) refresh()
    }
}
