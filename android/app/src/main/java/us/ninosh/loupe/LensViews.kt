package us.ninosh.loupe

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

fun roundedBackground(color: String): GradientDrawable = GradientDrawable().apply {
    setColor(Color.parseColor(color))
    cornerRadius = 999f
}

/**
 * Glass pill holding the magnified image (no inner button overlay).
 * [pad] leaves room inside the overlay window for the soft shadow.
 */
class PillLens(context: Context) : FrameLayout(context) {

    val pad = context.dp(12)
    val lens = LensView(context)

    init {
        setPadding(pad, pad, pad, pad)
        clipToPadding = false

        val pill = FrameLayout(context).apply {
            elevation = context.dp(6).toFloat()
            clipToOutline = true
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, view.height / 2f)
                }
            }
        }
        pill.addView(lens, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        pill.addView(GlassView(context), LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(pill, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }
}

/** The app icon as a floating circle with the shared glass edge, shown while the lens is minimised. */
class LensBubble(context: Context, onExpand: () -> Unit) : FrameLayout(context) {

    val pad = context.dp(10)

    private val edge = GlassEdge(context)

    init {
        setPadding(pad, pad, pad, pad)
        clipToPadding = false
        val icon = ImageView(context).apply {
            setImageResource(R.drawable.ic_loupe)
            background = context.getDrawable(R.drawable.loupe_bubble)
            elevation = context.dp(6).toFloat()
        }
        addView(icon, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        // Click lives on the container, which also receives the drag touches.
        contentDescription = "Open lens"
        setOnClickListener { onExpand() }
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        edge.resize(width - 2 * pad, height - 2 * pad)
    }

    // After the children, so the edge lies on top of the icon.
    override fun dispatchDraw(canvas: Canvas) {
        super.dispatchDraw(canvas)
        canvas.save()
        canvas.translate(pad.toFloat(), pad.toFloat())
        edge.drawGlow(canvas, width - 2 * pad, height - 2 * pad, 2f)
        edge.drawRim(canvas, width - 2 * pad, height - 2 * pad)
        canvas.restore()
    }
}
