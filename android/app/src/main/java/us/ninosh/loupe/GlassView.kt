package us.ninosh.loupe

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View

/**
 * Glass pane over the magnified image: blue edge glow, bright rim, diagonal sheen and two glints.
 * It stays faint across the middle so text remains readable.
 */
class GlassView(context: Context) : View(context) {

    private val unit = resources.displayMetrics.density
    private val edge = GlassEdge(context)
    private val sheen = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sheenPath = Path()
    private val glint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            0f, 0f, GLINT_RADIUS * unit,
            intArrayOf(Color.WHITE, GlassEdge.RIM_SOFT, Color.TRANSPARENT), floatArrayOf(0f, 0.35f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        val w = width.toFloat()
        val h = height.toFloat()
        sheenPath.rewind()
        sheenPath.moveTo(0f, 0f)
        sheenPath.lineTo(w * 0.84f, 0f)
        sheenPath.cubicTo(w * 0.58f, h * 0.12f, w * 0.3f, h * 0.55f, w * 0.2f, h)
        sheenPath.lineTo(0f, h)
        sheenPath.close()
        sheen.shader = LinearGradient(
            0f, 0f, w * 0.3f, h * 0.8f, SHEEN_FAINT, SHEEN_BRIGHT, Shader.TileMode.CLAMP
        )
        edge.resize(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(TINT)
        edge.drawGlow(canvas, width, height, GLOW_STEP)
        canvas.drawPath(sheenPath, sheen)
        edge.drawRim(canvas, width, height)
        // Just inside the edge, or the pill outline would clip half of each glint away.
        drawGlint(canvas, width * 0.42f, GLINT_INSET * unit)
        drawGlint(canvas, width * 0.64f, height - GLINT_INSET * unit)
    }

    /** A long flare along the edge with a small bright spot just past it. */
    private fun drawGlint(canvas: Canvas, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(7f, 0.5f)
        canvas.drawCircle(0f, 0f, GLINT_RADIUS * unit, glint)
        canvas.restore()
        canvas.save()
        canvas.translate(x + GLINT_SPOT_OFFSET * unit, y)
        canvas.drawCircle(0f, 0f, GLINT_RADIUS * unit, glint)
        canvas.restore()
    }

    private companion object {
        const val TINT = 0x0F4F8DFD
        const val GLOW_STEP = 4f
        const val GLINT_RADIUS = 8f
        const val GLINT_INSET = 2f
        const val GLINT_SPOT_OFFSET = 46f
        const val SHEEN_FAINT = 0x0AFFFFFF
        const val SHEEN_BRIGHT = 0x45FFFFFF
    }
}
