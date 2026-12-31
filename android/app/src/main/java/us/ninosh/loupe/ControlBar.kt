package us.ninosh.loupe

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Floating settings bar below the lens: Live/Direct toggle, zoom presets, refresh, minimise and close.
 * Navy glass with the lens's rim; the selected choices are filled blue.
 */
class ControlBar(
    context: Context,
    initialZoom: Float,
    onToggleMode: () -> Unit,
    private val onZoom: (Float) -> Unit,
    onRefresh: () -> Unit,
    onMinimise: () -> Unit,
    onClose: () -> Unit
) : LinearLayout(context) {

    private val edge = GlassEdge(context)
    private val modeButton = button("", 12f, Color.WHITE, onToggleMode)
    private val refreshButton: TextView
    private val chips = mutableListOf<Pair<Float, TextView>>()

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(context.dp(10), context.dp(6), context.dp(10), context.dp(6))
        background = roundedBackground("#E61E2460")
        // ViewGroups skip onDraw by default.
        setWillNotDraw(false)
        addView(modeButton)
        for (level in floatArrayOf(1.5f, 2f, 3f, 4f)) {
            val label = if (level % 1f == 0f) "${level.toInt()}x" else "${level}x"
            val chip = button(label, 13f, Color.WHITE) {
                highlight(level)
                onZoom(level)
            }
            chips.add(level to chip)
            addView(chip)
        }
        refreshButton = button("↻", 16f, Color.WHITE, onRefresh)
        addView(refreshButton)
        addView(button("–", 16f, Color.WHITE, onMinimise))
        addView(button("✕", 15f, Color.parseColor("#FF8A80"), onClose))
        highlight(initialZoom)
    }

    fun showMode(live: Boolean) {
        modeButton.text = if (live) "Live" else "Direct"
        select(modeButton, live)
        refreshButton.visibility = if (live) View.GONE else View.VISIBLE
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        edge.resize(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        edge.drawGlow(canvas, width, height, GLOW_STEP)
        edge.drawRim(canvas, width, height)
    }

    private fun highlight(zoom: Float) {
        chips.forEach { (level, chip) -> select(chip, level == zoom) }
    }

    private fun select(chip: TextView, selected: Boolean) {
        chip.background = if (selected) roundedBackground("#4F8DFD") else null
    }

    private fun button(label: String, size: Float, color: Int, onClick: () -> Unit) =
        TextView(context).apply {
            text = label
            textSize = size
            setTextColor(color)
            setPadding(context.dp(10), context.dp(4), context.dp(10), context.dp(4))
            setOnClickListener { onClick() }
        }

    private companion object {
        const val GLOW_STEP = 2f
    }
}
