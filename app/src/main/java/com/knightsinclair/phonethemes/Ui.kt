package com.knightsinclair.phonethemes

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** Shared colours and small view helpers so every screen looks the same. */
object Ui {
    val CREAM = Color.parseColor("#EDE7DC")
    val CARD = Color.parseColor("#F7F3EC")
    val INK = Color.parseColor("#2E2A33")
    val SOFT_INK = Color.parseColor("#6B6470")
    val BERRY = Color.parseColor("#7A1E3A")
    val SAGE = Color.parseColor("#7FA38F")

    fun dp(ctx: Context, v: Int) = (v * ctx.resources.displayMetrics.density).toInt()

    fun rounded(color: Int, radius: Float) = GradientDrawable().apply {
        setColor(color); cornerRadius = radius
    }

    /** A vertical page with system-bar padding applied. */
    fun page(activity: Activity): LinearLayout {
        val root = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(CREAM)
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        activity.setContentView(root)
        return root
    }

    fun title(ctx: Context, text: String, size: Float = 26f) = TextView(ctx).apply {
        this.text = text
        textSize = size
        setTextColor(INK)
        typeface = Typeface.create("serif", Typeface.BOLD)
        setPadding(dp(ctx, 20), dp(ctx, 18), dp(ctx, 20), dp(ctx, 4))
    }

    fun body(ctx: Context, text: String) = TextView(ctx).apply {
        this.text = text
        textSize = 15f
        setTextColor(SOFT_INK)
        setLineSpacing(0f, 1.15f)
        setPadding(dp(ctx, 20), dp(ctx, 4), dp(ctx, 20), dp(ctx, 10))
    }

    fun button(ctx: Context, text: String, filled: Boolean = true, onClick: () -> Unit) = Button(ctx).apply {
        this.text = text
        isAllCaps = false
        textSize = 15f
        setTextColor(if (filled) Color.WHITE else BERRY)
        background = rounded(if (filled) BERRY else CARD, dp(ctx, 22).toFloat())
        setPadding(dp(ctx, 18), 0, dp(ctx, 18), 0)
        stateListAnimator = null
        setOnClickListener { onClick() }
    }

    /** Horizontal row of selectable "chips". Calls onSelect with the index. */
    fun chips(ctx: Context, labels: List<String>, selected: Int, onSelect: (Int) -> Unit): View {
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(ctx, 14), dp(ctx, 6), dp(ctx, 14), dp(ctx, 6))
        }
        val views = labels.mapIndexed { i, label ->
            TextView(ctx).apply {
                text = label
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(dp(ctx, 14), dp(ctx, 8), dp(ctx, 14), dp(ctx, 8))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = dp(ctx, 8) }
            }.also(row::addView)
        }
        fun paint(sel: Int) = views.forEachIndexed { i, v ->
            v.background = rounded(if (i == sel) INK else CARD, dp(ctx, 18).toFloat())
            v.setTextColor(if (i == sel) Color.WHITE else INK)
        }
        paint(selected)
        views.forEachIndexed { i, v -> v.setOnClickListener { paint(i); onSelect(i) } }
        return HorizontalScrollView(ctx).apply {
            isHorizontalScrollBarEnabled = false
            addView(row)
        }
    }

    fun grid(ctx: Context, columns: Int): RecyclerView = RecyclerView(ctx).apply {
        layoutManager = GridLayoutManager(ctx, columns)
        clipToPadding = false
        setPadding(dp(ctx, 10), dp(ctx, 6), dp(ctx, 10), dp(ctx, 24))
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
    }
}

/** Grid of images. `key(item)` gives an ImageLoader key; `aspect` is height/width of each cell. */
class ImageGridAdapter<T>(
    private var items: List<T>,
    private val aspect: Float,
    private val maxPx: Int,
    private val key: (T) -> String,
    private val onClick: (T) -> Unit,
) : RecyclerView.Adapter<ImageGridAdapter.Holder>() {

    class Holder(val image: ImageView) : RecyclerView.ViewHolder(image)

    fun submit(newItems: List<T>) { items = newItems; notifyDataSetChanged() }

    override fun getItemCount() = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val ctx = parent.context
        val pad = Ui.dp(ctx, 4)
        val image = object : ImageView(ctx) {
            override fun onMeasure(w: Int, h: Int) {
                val width = MeasureSpec.getSize(w)
                setMeasuredDimension(width, (width * aspect).toInt())
            }
        }.apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            if (aspect <= 1.01f) scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { setMargins(pad, pad, pad, pad) }
            background = Ui.rounded(Ui.CARD, Ui.dp(ctx, 14).toFloat())
            clipToOutline = true
            setPadding(if (aspect <= 1.01f) Ui.dp(ctx, 10) else 0, if (aspect <= 1.01f) Ui.dp(ctx, 10) else 0,
                if (aspect <= 1.01f) Ui.dp(ctx, 10) else 0, if (aspect <= 1.01f) Ui.dp(ctx, 10) else 0)
        }
        return Holder(image)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        ImageLoader.load(holder.image, key(item), maxPx)
        holder.image.setOnClickListener { onClick(item) }
    }
}
