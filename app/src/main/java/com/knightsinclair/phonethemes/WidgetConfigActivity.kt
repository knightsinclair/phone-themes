package com.knightsinclair.phonethemes

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle

/** Lets the user choose the colourway and design for a widget (on placement, or when tapped). */
class WidgetConfigActivity : Activity() {
    private var colour = Catalog.colourways[0].key
    private lateinit var adapter: ImageGridAdapter<Int>
    private var widgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return finish()

        // Placed from the Widgets screen: the design was already chosen there.
        if (WidgetStore.get(this, widgetId) == null) {
            WidgetStore.takePending(this)?.let { return choose(it) }
        }

        val page = Ui.page(this)
        page.addView(Ui.title(this, "Choose a design"))
        page.addView(Ui.chips(this, Catalog.colourways.map { it.title }, 0) { i ->
            colour = Catalog.colourways[i].key
            adapter.notifyDataSetChanged()
        })
        val grid = Ui.grid(this, 2)
        adapter = ImageGridAdapter((1..Catalog.WIDGET_COUNT).toList(), 1f, 400,
            key = { "res:" + Catalog.widgetName(colour, it) },
            onClick = { n -> choose(Catalog.widgetName(colour, n)) })
        grid.adapter = adapter
        page.addView(grid)
    }

    private fun choose(design: String) {
        WidgetStore.set(this, widgetId, design)
        ThemeWidgetProvider.update(this, AppWidgetManager.getInstance(this), widgetId)
        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        finish()
    }
}
