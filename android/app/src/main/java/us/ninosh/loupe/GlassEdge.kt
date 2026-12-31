package us.ninosh.loupe

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader

fun Canvas.drawCapsule(width: Int, height: Int, inset: Float, paint: Paint) {
    val radius = height / 2f - inset
    drawRoundRect(inset, inset, width - inset, height - inset, radius, radius, paint)
}

/** Bright rim and blue edge glow shared by every overlay piece, so they read as one set. */
class GlassEdge(context: Context) {

    private val unit = context.resources.displayMetrics.density
    private val rim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * unit
    }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = GLOW
    }
    private val clip = Path()

    fun resize(width: Int, height: Int) {
        rim.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(), intArrayOf(Color.WHITE, RIM_SOFT, Color.WHITE), null,
            Shader.TileMode.CLAMP
        )
        clip.rewind()
        val radius = height / 2f
        clip.addRoundRect(0f, 0f, width.toFloat(), height.toFloat(), radius, radius, Path.Direction.CW)
    }

    /** Overlapping strokes build up a glow that fades towards the middle; [step] is in dp. */
    fun drawGlow(canvas: Canvas, width: Int, height: Int, step: Float) {
        canvas.save()
        canvas.clipPath(clip)
        for (layer in 1..GLOW_LAYERS) {
            glow.strokeWidth = layer * step * unit
            canvas.drawCapsule(width, height, 0f, glow)
        }
        canvas.restore()
    }

    fun drawRim(canvas: Canvas, width: Int, height: Int, inset: Float = rim.strokeWidth / 2) {
        canvas.drawCapsule(width, height, inset, rim)
    }

    companion object {
        const val RIM_SOFT = 0x80FFFFFF.toInt()
        private const val GLOW = 0x144F8DFD
        private const val GLOW_LAYERS = 5
    }
}
