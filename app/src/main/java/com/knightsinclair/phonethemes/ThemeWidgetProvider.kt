package com.knightsinclair.phonethemes

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class ThemeWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) {
            if (WidgetStore.get(context, id) == null) {
                // a widget pinned from inside the app arrives here without going through the picker
                WidgetStore.takePending(context)?.let { WidgetStore.set(context, id, it) }
            }
            update(context, manager, id)
        }
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        ids.forEach { WidgetStore.remove(context, it) }
    }

    companion object {
        fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val design = WidgetStore.get(context, id) ?: Catalog.widgetName("main", 1)
            val views = RemoteViews(context.packageName, R.layout.widget_image)
            views.setImageViewResource(R.id.widget_image, Catalog.drawableId(context, design))
            // tapping the widget re-opens the picker so the design can be changed
            val tap = Intent(context, WidgetConfigActivity::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .setData(android.net.Uri.parse("phonethemes://widget/$id"))
            views.setOnClickPendingIntent(R.id.widget_image,
                PendingIntent.getActivity(context, id, tap, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            manager.updateAppWidget(id, views)
        }
    }
}
