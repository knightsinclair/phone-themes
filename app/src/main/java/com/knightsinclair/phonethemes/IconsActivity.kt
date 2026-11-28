package com.knightsinclair.phonethemes

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast

class IconsActivity : Activity() {
    private var colour = Catalog.colourways[0].key
    private lateinit var adapter: ImageGridAdapter<Int>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = Ui.page(this)
        page.addView(Ui.title(this, "Icons"))
        page.addView(Ui.body(this,
            "Tap an icon to put a shortcut with it on your home screen for any app. " +
            "To theme all your apps at once, choose Phone Themes as the icon pack in your launcher's settings."))
        page.addView(LinearLayout(this).apply {
            setPadding(Ui.dp(this@IconsActivity, 16), 0, Ui.dp(this@IconsActivity, 16), Ui.dp(this@IconsActivity, 4))
            addView(Ui.button(this@IconsActivity, "How to apply the icon pack", filled = false) { showHowTo() })
        })
        page.addView(Ui.chips(this, Catalog.colourways.map { it.title }, 0) { i ->
            colour = Catalog.colourways[i].key
            adapter.notifyDataSetChanged()
        })
        val grid = Ui.grid(this, 4)
        adapter = ImageGridAdapter((1..Catalog.ICON_COUNT).toList(), 1f, 256,
            key = { "res:" + Catalog.iconName(colour, it) },
            onClick = { n -> pickApp(Catalog.iconName(colour, n)) })
        grid.adapter = adapter
        page.addView(grid)
    }

    private fun showHowTo() {
        AlertDialog.Builder(this)
            .setTitle("Apply the icon pack")
            .setMessage(
                "Nothing launcher: long-press an empty spot on the home screen, open Customisation (or Home settings), " +
                "then Icon pack, and choose Phone Themes.\n\n" +
                "Nova, Lawnchair, Niagara and similar: Settings, then Look & feel or Icon style, then Icon pack, then Phone Themes.\n\n" +
                "Apps without a matching icon keep their normal icon. For those, tap any icon here to pin a shortcut " +
                "with your own artwork.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun pickApp(iconName: String) {
        AppPicker.show(this) { app ->
            val sm = getSystemService(ShortcutManager::class.java)
            if (sm == null || !sm.isRequestPinShortcutSupported) {
                Toast.makeText(this, "Your launcher doesn't allow pinned shortcuts.", Toast.LENGTH_LONG).show()
                return@show
            }
            val bmp = ImageLoader.decode(this, "res:$iconName", 256) ?: return@show
            val launch = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setClassName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            val info = ShortcutInfo.Builder(this, "pin_${app.packageName}_${System.currentTimeMillis()}")
                .setShortLabel(app.label)
                .setIcon(Icon.createWithAdaptiveBitmap(AdaptiveIcon.pad(bmp)))
                .setIntent(launch)
                .build()
            sm.requestPinShortcut(info, null)
        }
    }
}
