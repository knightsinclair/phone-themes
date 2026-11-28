package com.knightsinclair.phonethemes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.widget.ImageView
import java.util.concurrent.Executors

/** Tiny background image loader with a memory cache, enough for the grids in this app. */
object ImageLoader {
    private val pool = Executors.newFixedThreadPool(3)
    private val main = Handler(Looper.getMainLooper())
    private val cache = object : LruCache<String, Bitmap>((Runtime.getRuntime().maxMemory() / 8).toInt()) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount
    }

    /** key "res:<name>" loads a drawable, "asset:<path>" loads from assets. */
    fun load(view: ImageView, key: String, maxPx: Int) {
        view.tag = key
        cache.get(key)?.let { view.setImageBitmap(it); return }
        view.setImageDrawable(null)
        val ctx = view.context.applicationContext
        pool.execute {
            val bmp = try { decode(ctx, key, maxPx) } catch (e: Exception) { null } ?: return@execute
            cache.put(key, bmp)
            main.post { if (view.tag == key) view.setImageBitmap(bmp) }
        }
    }

    fun decode(ctx: Context, key: String, maxPx: Int): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        read(ctx, key, opts)
        var sample = 1
        while (opts.outWidth / (sample * 2) >= maxPx && opts.outHeight / (sample * 2) >= maxPx) sample *= 2
        return read(ctx, key, BitmapFactory.Options().apply { inSampleSize = sample })
    }

    private fun read(ctx: Context, key: String, opts: BitmapFactory.Options): Bitmap? = when {
        key.startsWith("res:") ->
            BitmapFactory.decodeResource(ctx.resources, Catalog.drawableId(ctx, key.removePrefix("res:")), opts)
        key.startsWith("asset:") ->
            ctx.assets.open(key.removePrefix("asset:")).use { BitmapFactory.decodeStream(it, null, opts) }
        else -> null
    }
}
