package us.ninosh.loupe

/** Pure placement math for the pill lens and settings bar. All values are screen pixels. */
object LensGeometry {

    private const val PILL_WIDTH_FRACTION = 0.9f

    fun pillWidth(screenW: Int): Int = (screenW * PILL_WIDTH_FRACTION).toInt()

    /**
     * Keeps a span of [size] centred on [center] inside 0..[bound]; returns the clamped centre.
     * A span wider than the bound stays centred.
     */
    fun clampCenter(center: Float, size: Float, bound: Float): Float =
        if (size >= bound) bound / 2f else center.coerceIn(size / 2f, bound - size / 2f)

    /** Start of a span of [size] that follows [center] as far as 0..[bound] allows. */
    fun spanStart(center: Float, size: Int, bound: Int): Int =
        (clampCenter(center, size.toFloat(), bound.toFloat()) - size / 2f).toInt()

    /** Window start after dragging by [delta], kept [margin] inside 0..[bound]. */
    fun dragStart(start: Int, delta: Float, size: Int, bound: Int, margin: Int): Int =
        (start + delta).toInt().coerceIn(margin, (bound - size - margin).coerceAtLeast(margin))

    /** Top of the live-mode pill: above the magnified target, or below it when there is no room. */
    fun liveTop(targetTop: Int, targetSize: Int, pillH: Int, gap: Int, screenH: Int): Int {
        val above = targetTop - pillH - gap
        return if (above >= gap) above
        else (targetTop + targetSize + gap).coerceAtMost((screenH - pillH).coerceAtLeast(0))
    }

    /** Top of the settings bar: directly below the pill, flipping above when near the bottom edge. */
    fun barTop(pillTop: Int, pillH: Int, barH: Int, gap: Int, screenH: Int): Int {
        val below = pillTop + pillH + gap
        return if (below + barH <= screenH - gap) below
        else (pillTop - barH - gap).coerceAtLeast(gap)
    }
}
