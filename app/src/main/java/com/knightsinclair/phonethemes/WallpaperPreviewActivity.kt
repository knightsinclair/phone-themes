package com.knightsinclair.phonethemes

import android.app.Activity
import android.app.WallpaperManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.concurrent.Executors

class WallpaperPreviewActivity : Activity() {
    companion object {
        const val EXTRA_PATH = "path"
        const val EXTRA_GROUP = "group"
    }

    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var path: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        path = intent.getStringExtra(EXTRA_PATH) ?: return finish()
        val group = intent.getStringExtra(EXTRA_GROUP)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        val image = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
        root.addView(image, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        ImageLoader.load(image, "asset:$path", resources.displayMetrics.widthPixels)

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val gap = Ui.dp(this, 6)
        fun add(label: String, filled: Boolean, which: Int) {
            bar.addView(Ui.button(this, label, filled) { apply(which) },
                LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1f).apply { setMargins(gap, 0, gap, 0) })
        }
        // put the screen this set was designed for first
        if (group == "lock") {
            add("Lock screen", true, WallpaperManager.FLAG_LOCK)
            add("Home screen", false, WallpaperManager.FLAG_SYSTEM)
        } else {
            add("Home screen", true, WallpaperManager.FLAG_SYSTEM)
            add("Lock screen", false, WallpaperManager.FLAG_LOCK)
        }
        add("Both", false, WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)
        root.addView(bar, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
        ViewCompat.setOnApplyWindowInsetsListener(bar) { v, insets ->
            val b = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 10), b.bottom + Ui.dp(this, 20))
            insets
        }
        setContentView(root)
    }

    private fun apply(which: Int) {
        Toast.makeText(this, "Setting wallpaper…", Toast.LENGTH_SHORT).show()
        worker.execute {
            val ok = try {
                assets.open(path).use { WallpaperManager.getInstance(this).setStream(it, null, true, which) }
                true
            } catch (e: Exception) {
                false
            }
            runOnUiThread {
                Toast.makeText(this, if (ok) "Wallpaper set" else "Couldn't set the wallpaper", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
