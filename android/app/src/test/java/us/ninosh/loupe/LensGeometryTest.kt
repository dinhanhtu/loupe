package us.ninosh.loupe

import org.junit.Assert.assertEquals
import org.junit.Test

class LensGeometryTest {

    @Test
    fun pillIsNinetyPercentOfScreenWidth() {
        assertEquals(972, LensGeometry.pillWidth(1080))
    }

    @Test
    fun magnifiedRegionReachesBothScreenEdges() {
        val crop = 972f / 2f
        val left = LensGeometry.clampCenter(-500f, crop, 1080f) - crop / 2f
        val right = LensGeometry.clampCenter(5000f, crop, 1080f) + crop / 2f
        assertEquals(0f, left, 0.01f)
        assertEquals(1080f, right, 0.01f)
    }

    @Test
    fun spanWiderThanBoundStaysCentred() {
        assertEquals(540f, LensGeometry.clampCenter(0f, 2000f, 1080f), 0.01f)
    }

    @Test
    fun pillStaysOnScreenWhileFocusMovesToTheEdges() {
        assertEquals(0, LensGeometry.spanStart(0f, 972, 1080))
        assertEquals(108, LensGeometry.spanStart(1080f, 972, 1080))
    }

    @Test
    fun draggedBubbleFollowsFingerButStaysOnScreen() {
        assertEquals(600, LensGeometry.dragStart(500, 100f, 200, 1080, -10))
        assertEquals(890, LensGeometry.dragStart(500, 5000f, 200, 1080, -10))
        assertEquals(-10, LensGeometry.dragStart(500, -5000f, 200, 1080, -10))
    }

    @Test
    fun livePillSitsAboveTargetAndFlipsNearTop() {
        assertEquals(1000 - 300 - 60, LensGeometry.liveTop(1000, 150, 300, 60, 2400))
        assertEquals(100 + 150 + 60, LensGeometry.liveTop(100, 150, 300, 60, 2400))
    }

    @Test
    fun barSitsBelowLensOrFlipsAboveNearTheBottomEdge() {
        assertEquals(530, LensGeometry.barTop(200, 300, 100, 30, 2400))
        assertEquals(2200 - 100 - 30, LensGeometry.barTop(2200, 300, 100, 30, 2400))
        assertEquals(30, LensGeometry.barTop(10, 2400, 100, 30, 2400))
    }
}
