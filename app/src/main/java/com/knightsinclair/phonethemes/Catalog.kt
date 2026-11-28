package com.knightsinclair.phonethemes

import android.content.Context

data class Colourway(val key: String, val title: String)

/** Everything the app knows about the bundled artwork. */
object Catalog {
    val colourways = listOf(
        Colourway("main", "Main"),
        Colourway("bw", "Black & white"),
        Colourway("bluepurple", "Blue & purple"),
        Colourway("greenred", "Green & red"),
        Colourway("redgrey", "Red & grey"),
    )
    const val ICON_COUNT = 63
    const val WIDGET_COUNT = 10

    val wallpaperGroups = listOf(
        "home" to "Home screen",
        "lock" to "Lock screen",
        "illustrated" to "Illustrated",
    )

    fun iconName(colour: String, n: Int) = "icon_%s_%02d".format(colour, n)
    fun widgetName(colour: String, n: Int) = "widget_%s_%02d".format(colour, n)

    fun drawableId(context: Context, name: String): Int =
        context.resources.getIdentifier(name, "drawable", context.packageName)

    /** Sub-folders (e.g. "black", "cream") of a wallpaper group, in a stable order. */
    fun wallpaperSets(context: Context, group: String): List<String> =
        (context.assets.list("wallpapers/$group") ?: emptyArray()).sorted()

    /** Asset file names inside one wallpaper set, numerically sorted. */
    fun wallpapers(context: Context, group: String, set: String): List<String> =
        (context.assets.list("wallpapers/$group/$set") ?: emptyArray())
            .filter { it.endsWith(".webp") }
            .sortedBy { it.substringBefore('.').toIntOrNull() ?: 0 }

    fun prettySet(set: String) = set.replace('_', ' ').replaceFirstChar { it.uppercase() }
}
