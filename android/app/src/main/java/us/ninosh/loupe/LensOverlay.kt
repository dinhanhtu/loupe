package us.ninosh.loupe

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import kotlin.math.hypot

/**
 * Owns the floating windows. The magnified point (focus) is the single source of truth;
 * the pill, settings bar and aim ring are placed from it.
 */
class LensOverlay(
    private val context: Context,
    private val capture: ScreenCapture,
    onClose: () -> Unit
) {
    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private val screen = wm.screenSize()

    private val pill = PillLens(context)
    private val bubble = LensBubble(context, ::expand)
    private val reticle = ReticleView(context)
    private val bar = ControlBar(
        context,
        pill.lens.zoom,
        ::toggleMode,
        ::setZoom,
        ::refreshSnapshot,
        ::minimise,
        onClose
    )

    private val pillW = LensGeometry.pillWidth(screen.x)
    private val pillH = context.dp(140)
    private val barGap = context.dp(8)
    private val gap = context.dp(24)

    private val pillParams = overlayParams(pillW + 2 * pill.pad, pillH + 2 * pill.pad)
    private val reticleParams = overlayParams(0, 0)
    private val barParams = overlayParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT
    )
    private val bubbleSize = context.dp(56) + 2 * bubble.pad
    private val bubbleParams = overlayParams(bubbleSize, bubbleSize).apply {
        x = screen.x - bubbleSize - context.dp(6)
        y = screen.y - bubbleSize - context.dp(48)
    }

    private var live = true
    private var focusX = screen.x / 2f
    private var focusY = screen.y / 2f
    private var startX = 0f
    private var startY = 0f
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

    fun show() {
        wm.addView(pill, pillParams)
        wm.addView(reticle, reticleParams)
        wm.addView(bar, barParams)
        wm.addView(bubble, bubbleParams)
        bubble.visibility = View.GONE
        makeBubbleMovable()
        listOf(pill.lens, reticle).forEach { handle ->
            handle.onDrag(
                start = { startX = focusX; startY = focusY },
                move = { dx, dy -> moveFocus(startX + dx, startY + dy) },
                end = { if (!live) refreshSnapshot() }
            )
        }
        bar.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            moveFocus(focusX, focusY)
        }
        applyMode()
    }

    fun remove() {
        handler.removeCallbacksAndMessages(null)
        listOf(pill, reticle, bar, bubble).forEach { if (it.isAttachedToWindow) wm.removeView(it) }
    }

    /** Drag moves the minimised circle anywhere on screen; a short tap expands the lens. */
    private fun makeBubbleMovable() {
        var fromX = 0
        var fromY = 0
        var dragged = false
        bubble.onDrag(
            start = { fromX = bubbleParams.x; fromY = bubbleParams.y; dragged = false },
            move = { dx, dy ->
                dragged = dragged || hypot(dx, dy) > touchSlop
                if (dragged) {
                    bubbleParams.x = LensGeometry.dragStart(fromX, dx, bubbleSize, screen.x, -bubble.pad)
                    bubbleParams.y = LensGeometry.dragStart(fromY, dy, bubbleSize, screen.y, context.dp(32))
                    wm.updateViewLayout(bubble, bubbleParams)
                }
            },
            end = { if (!dragged) bubble.performClick() }
        )
    }

    private fun toggleMode() {
        live = !live
        applyMode()
    }

    private fun applyMode() {
        bar.showMode(live)
        reticle.visibility = if (live) View.VISIBLE else View.GONE
        moveFocus(focusX, focusY)
        if (live) {
            capture.startLive(pill.lens::updateFrame)
        } else {
            capture.stopLive()
            refreshSnapshot()
        }
    }

    private fun setZoom(zoom: Float) {
        pill.lens.zoom = zoom
        moveFocus(focusX, focusY)
    }

    private fun moveFocus(x: Float, y: Float) {
        // Same size and rounding as the area LensView samples, so the ring stays just outside it.
        val cropW = (pillW / pill.lens.zoom).toInt()
        val cropH = (pillH / pill.lens.zoom).toInt()
        focusX = LensGeometry.clampCenter(x, cropW.toFloat(), screen.x.toFloat())
        focusY = LensGeometry.clampCenter(y, cropH.toFloat(), screen.y.toFloat())

        val barH = if (bar.height > 0) bar.height else context.dp(40)
        val barW = if (bar.width > 0) bar.width else pillW

        reticleParams.width = cropW + 2 * reticle.pad
        reticleParams.height = cropH + 2 * reticle.pad
        reticleParams.x = LensGeometry.spanStart(focusX, cropW, screen.x) - reticle.pad
        reticleParams.y = LensGeometry.spanStart(focusY, cropH, screen.y) - reticle.pad
        val pillTop = if (live) {
            // The bar sits between the lens and the ring, keeping both out of the capture.
            LensGeometry.liveTop(reticleParams.y, reticleParams.height, pillH, gap + barH, screen.y)
        } else {
            LensGeometry.spanStart(focusY, pillH, screen.y)
        }
        val pillLeft = LensGeometry.spanStart(focusX, pillW, screen.x)
        pillParams.x = pillLeft - pill.pad
        pillParams.y = pillTop - pill.pad

        barParams.x = LensGeometry.spanStart(focusX, barW, screen.x)
        barParams.y = LensGeometry.barTop(pillTop, pillH, barH, barGap, screen.y)

        pill.lens.setFocus(focusX, focusY)
        wm.updateViewLayout(pill, pillParams)
        wm.updateViewLayout(bar, barParams)
        wm.updateViewLayout(reticle, reticleParams)
    }

    /** Direct mode: hides the lens and bar while grabbing a frame so they do not magnify themselves. */
    private fun refreshSnapshot() {
        capture.discardPending()
        pill.visibility = View.INVISIBLE
        bar.visibility = View.INVISIBLE
        handler.postDelayed({
            capture.latestFrame()?.let(pill.lens::updateFrame)
            pill.visibility = View.VISIBLE
            bar.visibility = View.VISIBLE
        }, SNAPSHOT_DELAY_MS)
    }

    private fun minimise() {
        handler.removeCallbacksAndMessages(null)
        capture.pause()
        listOf(pill, reticle, bar).forEach { it.visibility = View.GONE }
        bubble.visibility = View.VISIBLE
    }

    private fun expand() {
        bubble.visibility = View.GONE
        pill.visibility = View.VISIBLE
        bar.visibility = View.VISIBLE
        capture.resume()
        applyMode()
    }

    private companion object {
        // Long enough for hidden windows to leave the mirrored frame; 120 ms still caught them.
        const val SNAPSHOT_DELAY_MS = 300L
    }
}
