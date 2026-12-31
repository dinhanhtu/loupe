package us.ninosh.loupe

import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.graphics.Point
import android.hardware.display.DisplayManager
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.os.Handler
import android.os.Looper

/** Mirrors the screen into an ImageReader and hands out frames as bitmaps. */
class ScreenCapture(
    private val projection: MediaProjection,
    private val size: Point,
    densityDpi: Int,
    onStopped: () -> Unit
) {
    private val handler = Handler(Looper.getMainLooper())
    private val reader = ImageReader.newInstance(size.x, size.y, PixelFormat.RGBA_8888, 3)
    private var lastFrameMs = 0L
    private var pending: Runnable? = null

    private val callback = object : MediaProjection.Callback() {
        override fun onStop() = onStopped()
    }

    // Android 14+ rejects createVirtualDisplay unless a callback is registered first.
    private val display = run {
        projection.registerCallback(callback, handler)
        projection.createVirtualDisplay(
            "LoupeCapture", size.x, size.y, densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface, null, handler
        )
    }

    fun startLive(onFrame: (Bitmap) -> Unit) {
        val deliver = Runnable {
            lastFrameMs = System.currentTimeMillis()
            latestFrame()?.let(onFrame)
        }
        pending = deliver
        // Frames inside the interval are delayed, not dropped: on a still screen no newer one
        // would follow, leaving the lens on an outdated picture.
        reader.setOnImageAvailableListener({
            handler.removeCallbacks(deliver)
            val wait = lastFrameMs + FRAME_INTERVAL_MS - System.currentTimeMillis()
            handler.postDelayed(deliver, wait.coerceIn(0, FRAME_INTERVAL_MS))
        }, handler)
        // A full queue never signals again, so drain what piled up while nobody was listening.
        latestFrame()?.let(onFrame)
    }

    fun stopLive() {
        reader.setOnImageAvailableListener(null, null)
        pending?.let(handler::removeCallbacks)
        pending = null
    }

    fun discardPending() {
        reader.acquireLatestImage()?.close()
    }

    fun latestFrame(): Bitmap? = reader.acquireLatestImage()?.use(::toBitmap)

    fun pause() {
        stopLive()
        display?.surface = null
    }

    fun resume() {
        discardPending()
        display?.surface = reader.surface
    }

    fun release() {
        stopLive()
        display?.release()
        reader.close()
        projection.unregisterCallback(callback)
        projection.stop()
    }

    private fun toBitmap(image: Image): Bitmap {
        val plane = image.planes[0]
        val buffer = plane.buffer
        buffer.rewind()
        val rowPadding = (plane.rowStride - plane.pixelStride * size.x).coerceAtLeast(0)
        val paddedWidth = size.x + (rowPadding + plane.pixelStride - 1) / plane.pixelStride
        val raw = Bitmap.createBitmap(paddedWidth, size.y, Bitmap.Config.ARGB_8888)
        raw.copyPixelsFromBuffer(buffer)
        val frame = if (paddedWidth == size.x) raw else Bitmap.createBitmap(raw, 0, 0, size.x, size.y)
        if (frame !== raw) raw.recycle()
        frame.setHasAlpha(false)
        return frame
    }

    private companion object {
        const val FRAME_INTERVAL_MS = 33L // ~30 fps cap
    }
}
