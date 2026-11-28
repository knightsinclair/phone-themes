package com.knightsinclair.phonethemes

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

data class AppEntry(val label: String, val packageName: String, val activityName: String, val icon: Drawable)

/** Dialog listing the apps on the phone so the user can choose which one a shortcut opens. */
object AppPicker {
    fun show(activity: Activity, onPick: (AppEntry) -> Unit) {
        val pm = activity.packageManager
        val apps = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        ).map {
            AppEntry(it.loadLabel(pm).toString(), it.activityInfo.packageName, it.activityInfo.name, it.loadIcon(pm))
        }.sortedBy { it.label.lowercase() }

        val adapter = object : BaseAdapter() {
            override fun getCount() = apps.size
            override fun getItem(p: Int) = apps[p]
            override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, convert: View?, parent: ViewGroup): View {
                val row = (convert as? LinearLayout) ?: LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    val pad = Ui.dp(activity, 12)
                    setPadding(pad * 2, pad, pad, pad)
                    addView(ImageView(activity).apply {
                        layoutParams = LinearLayout.LayoutParams(Ui.dp(activity, 36), Ui.dp(activity, 36))
                    })
                    addView(TextView(activity).apply {
                        textSize = 16f; setTextColor(Ui.INK); setPadding(pad, 0, 0, 0)
                    })
                }
                (row.getChildAt(0) as ImageView).setImageDrawable(apps[p].icon)
                (row.getChildAt(1) as TextView).text = apps[p].label
                return row
            }
        }
        AlertDialog.Builder(activity)
            .setTitle("Which app should this icon open?")
            .setAdapter(adapter) { _, which -> onPick(apps[which]) }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
