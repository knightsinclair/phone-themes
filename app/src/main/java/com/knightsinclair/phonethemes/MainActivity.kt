package com.knightsinclair.phonethemes

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = Ui.page(this)
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(col)
        page.addView(scroll)

        col.addView(Ui.title(this, "Phone Themes", 30f))
        col.addView(Ui.body(this, "Your icons, wallpapers and widgets, ready to use."))

        card(col, "icon_main_02", "Icons",
            "Apply the icon pack, or pin a shortcut with any of your 63 icons in 5 colourways.") {
            startActivity(Intent(this, IconsActivity::class.java))
        }
        card(col, "icon_main_25", "Wallpapers",
            "Browse home-screen, lock-screen and illustrated wallpapers and set them in one tap.") {
            startActivity(Intent(this, WallpapersActivity::class.java))
        }
        card(col, "icon_main_05", "Widgets",
            "Put any of your 10 widget designs on the home screen, in the colourway you like.") {
            startActivity(Intent(this, WidgetsActivity::class.java))
        }
    }

    private fun card(parent: LinearLayout, icon: String, title: String, text: String, onClick: () -> Unit) {
        val m = Ui.dp(this, 16)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = Ui.rounded(Ui.CARD, Ui.dp(this@MainActivity, 20).toFloat())
            setPadding(m, m, m, m)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { setMargins(m, Ui.dp(this@MainActivity, 8), m, Ui.dp(this@MainActivity, 8)) }
            setOnClickListener { onClick() }
        }
        val img = ImageView(this).apply {
            setImageResource(Catalog.drawableId(this@MainActivity, icon))
            layoutParams = LinearLayout.LayoutParams(Ui.dp(this@MainActivity, 72), Ui.dp(this@MainActivity, 72))
        }
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(m, 0, 0, 0)
            addView(TextView(this@MainActivity).apply {
                this.text = title; textSize = 20f; setTextColor(Ui.INK)
                typeface = android.graphics.Typeface.create("serif", android.graphics.Typeface.BOLD)
            })
            addView(TextView(this@MainActivity).apply {
                this.text = text; textSize = 14f; setTextColor(Ui.SOFT_INK)
            })
        }
        row.addView(img)
        row.addView(texts)
        parent.addView(row)
    }
}
