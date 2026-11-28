package com.knightsinclair.phonethemes

import android.app.Activity
import android.app.AlertDialog
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.LinearLayout

class WidgetsActivity : Activity() {
    private var colour = Catalog.colourways[0].key
    private lateinit var adapter: ImageGridAdapter<Int>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = Ui.page(this)
        page.addView(Ui.title(this, "Widgets"))
        page.addView(Ui.body(this,
            "Tap a design to add it to your home screen. You can resize it there, and tap it later to change the design."))
        page.addView(Ui.chips(this, Catalog.colourways.map { it.title }, 0) { i ->
            colour = Catalog.colourways[i].key
            adapter.notifyDataSetChanged()
        })
        val grid = Ui.grid(this, 2)
        adapter = ImageGridAdapter((1..Catalog.WIDGET_COUNT).toList(), 1f, 400,
            key = { "res:" + Catalog.widgetName(colour, it) },
            onClick = { n -> pin(Catalog.widgetName(colour, n)) })
        grid.adapter = adapter
        page.addView(grid)
    }

    private fun pin(design: String) {
        val awm = AppWidgetManager.getInstance(this)
        if (!awm.isRequestPinAppWidgetSupported) {
            AlertDialog.Builder(this)
                .setTitle("Add it from the home screen")
                .setMessage("Long-press an empty spot on your home screen, tap Widgets, find Phone Themes and drag it out. " +
                    "You'll then be asked which design to show.")
                .setPositiveButton("OK", null).show()
            return
        }
        // Remember the choice; the provider picks it up when the launcher confirms the new widget.
        WidgetStore.setPending(this, design)
        awm.requestPinAppWidget(ComponentName(this, ThemeWidgetProvider::class.java), null, null)
    }
}
