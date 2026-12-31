package us.ninosh.loupe

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View

/**
 * Aim ring around the magnified area, shaped and rimmed like the lens. Screen capture includes our
 * own windows, so the ring keeps a clear margin inside [pad] and is never sampled into the lens.
 */
class ReticleView(context: Context) : View(context) {

    /** Distance from the window edge to the magnified area. */
    val pad = context.dp(6)

    private val edge = GlassEdge(context)
    private val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = context.dp(4).toFloat()
        color = HALO
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        edge.resize(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        // Blue band under the white rim, so the ring reads on light and dark content.
        val inset = halo.strokeWidth / 2
        canvas.drawCapsule(width, height, inset, halo)
        edge.drawRim(canvas, width, height, inset)
    }

    private companion object {
        const val HALO = 0xB34F8DFD.toInt()
    }
}
