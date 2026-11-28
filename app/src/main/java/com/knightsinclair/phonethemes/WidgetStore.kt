package com.knightsinclair.phonethemes

import android.content.Context

/** Remembers which design each placed widget shows. */
object WidgetStore {
    private const val PREFS = "widgets"
    private const val PENDING = "pending"

    fun get(ctx: Context, id: Int): String? = prefs(ctx).getString("w$id", null)
    fun set(ctx: Context, id: Int, design: String) = prefs(ctx).edit().putString("w$id", design).apply()
    fun remove(ctx: Context, id: Int) = prefs(ctx).edit().remove("w$id").apply()

    fun setPending(ctx: Context, design: String) = prefs(ctx).edit().putString(PENDING, design).apply()
    fun takePending(ctx: Context): String? =
        prefs(ctx).getString(PENDING, null)?.also { prefs(ctx).edit().remove(PENDING).apply() }

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
