package us.ninosh.loupe

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.view.View

/**
 * Draws the screen region centred at (focusX, focusY) scaled by [zoom].
 * The pill shape and shadow come from the view outline; [GlassView] adds the rim and shine.
 */
class LensView(context: Context) : View(context) {

    var zoom: Float = 2f
        set(value) {
            field = value
            invalidate()
        }

    private var focusX = 0f
    private var focusY = 0f
    private var frameBitmap: Bitmap? = null

    private val srcRect = Rect()
    private val dstRect = RectF()
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    init {
        // Opaque, so text underneath never bleeds through the lens.
        setBackgroundColor(Color.WHITE)
    }

    fun setFocus(x: Float, y: Float) {
        focusX = x
        focusY = y
        invalidate()
    }

    fun updateFrame(bitmap: Bitmap) {
        // Live capture allocates per frame; free the old one right away.
        frameBitmap?.takeIf { it !== bitmap }?.recycle()
        frameBitmap = bitmap
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val bmp = frameBitmap ?: return
        val cropW = (width / zoom).toInt().coerceIn(1, bmp.width)
        val cropH = (height / zoom).toInt().coerceIn(1, bmp.height)
        val left = LensGeometry.spanStart(focusX, cropW, bmp.width)
        val top = LensGeometry.spanStart(focusY, cropH, bmp.height)
        srcRect.set(left, top, left + cropW, top + cropH)
        dstRect.set(0f, 0f, width.toFloat(), height.toFloat())
        canvas.drawBitmap(bmp, srcRect, dstRect, bitmapPaint)
    }
}
