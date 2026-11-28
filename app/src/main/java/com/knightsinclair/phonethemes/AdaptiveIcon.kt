package com.knightsinclair.phonethemes

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect

/** Places artwork inside the safe zone of an adaptive icon on a cream backdrop. */
object AdaptiveIcon {
    fun pad(art: Bitmap): Bitmap {
        val size = 432
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        c.drawColor(Ui.CREAM)
        // the visible circle of an adaptive icon is the middle 66%; keep art a little inside that
        val inner = (size * 0.56f).toInt()
        val off = (size - inner) / 2
        c.drawBitmap(art, null, Rect(off, off, off + inner, off + inner), null)
        return out
    }
}
