package com.knightsinclair.phonethemes

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.LinearLayout

class WallpapersActivity : Activity() {
    private var group = Catalog.wallpaperGroups[0].first
    private var set = ""
    private lateinit var adapter: ImageGridAdapter<String>
    private lateinit var setHolder: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = Ui.page(this)
        page.addView(Ui.title(this, "Wallpapers"))
        page.addView(Ui.chips(this, Catalog.wallpaperGroups.map { it.second }, 0) { i ->
            group = Catalog.wallpaperGroups[i].first
            showSets()
        })
        setHolder = FrameLayout(this)
        page.addView(setHolder)
        val grid = Ui.grid(this, 3)
        adapter = ImageGridAdapter(emptyList(), 2.1f, 360,
            key = { "asset:thumbs/$group/$set/$it" },
            onClick = { file ->
                startActivity(Intent(this, WallpaperPreviewActivity::class.java)
                    .putExtra(WallpaperPreviewActivity.EXTRA_PATH, "wallpapers/$group/$set/$file")
                    .putExtra(WallpaperPreviewActivity.EXTRA_GROUP, group))
            })
        grid.adapter = adapter
        page.addView(grid)
        showSets()
    }

    private fun showSets() {
        val sets = Catalog.wallpaperSets(this, group)
        setHolder.removeAllViews()
        set = sets.firstOrNull() ?: ""
        setHolder.addView(Ui.chips(this, sets.map(Catalog::prettySet), 0) { i ->
            set = sets[i]
            refresh()
        })
        refresh()
    }

    private fun refresh() {
        adapter.submit(if (set.isEmpty()) emptyList() else Catalog.wallpapers(this, group, set))
    }
}
