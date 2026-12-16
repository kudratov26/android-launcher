package com.kudratov.quietlauncher.gestures

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Threshold math for the pure-Kotlin classifier.
 *
 * At the default sensitivity (0.5) the minimum travel is 64 px: the base is
 * 96 px and the most forgiving setting halves it to 32 px. Tests use those
 * numbers directly so a change to the curve is a deliberate test change.
 */
class EdgeGestureClassifierTest {

    private fun tracker(edge: EdgeStrip, sensitivity: Float = 0.5f) =
        EdgeGestureClassifier.Tracker(edge, sensitivity)

    // --- Direction checks ---------------------------------------------------

    @Test
    fun `left edge swipe to the right is back`() {
        val tracker = tracker(EdgeStrip.LEFT)
        tracker.onTouchDown(0f, 500f)
        assertEquals(GestureAction.BACK, tracker.onTouchUp(80f, 500f))
    }

    @Test
    fun `left edge swipe to the left is rejected`() {
        val tracker = tracker(EdgeStrip.LEFT)
        tracker.onTouchDown(100f, 500f)
        assertNull(tracker.onTouchUp(20f, 500f))
    }

    @Test
    fun `right edge swipe to the left is back`() {
        val tracker = tracker(EdgeStrip.RIGHT)
        tracker.onTouchDown(1080f, 500f)
        assertEquals(GestureAction.BACK, tracker.onTouchUp(1000f, 500f))
    }

    @Test
    fun `right edge swipe to the right is rejected`() {
        val tracker = tracker(EdgeStrip.RIGHT)
        tracker.onTouchDown(1000f, 500f)
        assertNull(tracker.onTouchUp(1080f, 500f))
    }

    @Test
    fun `vertical drag on an edge is not back`() {
        val tracker = tracker(EdgeStrip.LEFT)
        tracker.onTouchDown(0f, 500f)
        assertNull(tracker.onTouchUp(20f, 700f))
    }

    @Test
    fun `slightly diagonal back swipe is accepted`() {
        val tracker = tracker(EdgeStrip.LEFT)
        tracker.onTouchDown(0f, 500f)
        assertEquals(GestureAction.BACK, tracker.onTouchUp(100f, 550f))
    }

    @Test
    fun `bottom edge never yields a back swipe`() {
        val classifier = EdgeGestureClassifier()
        assertFalse(classifier.isBackSwipe(EdgeStrip.BOTTOM, 100f, 0f))
    }

    // --- Travel thresholds --------------------------------------------------

    @Test
    fun `short swipe is rejected at default sensitivity`() {
        val tracker = tracker(EdgeStrip.LEFT)
        tracker.onTouchDown(0f, 500f)
        assertNull(tracker.onTouchUp(40f, 500f))
    }

    @Test
    fun `short swipe is accepted at maximum sensitivity`() {
        val tracker = tracker(EdgeStrip.LEFT, sensitivity = 1f)
        tracker.onTouchDown(0f, 500f)
        assertEquals(GestureAction.BACK, tracker.onTouchUp(40f, 500f))
    }

    @Test
    fun `long swipe is needed at minimum sensitivity`() {
        val tracker = tracker(EdgeStrip.LEFT, sensitivity = 0f)
        tracker.onTouchDown(0f, 500f)
        assertNull(tracker.onTouchUp(70f, 500f))
        tracker.onTouchDown(0f, 500f)
        assertEquals(GestureAction.BACK, tracker.onTouchUp(100f, 500f))
    }

    @Test
    fun `sensitivity outside 0 to 1 is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { EdgeGestureClassifier(1.5f) }
        assertThrows(IllegalArgumentException::class.java) { EdgeGestureClassifier(-0.1f) }
    }

    // --- Bottom edge: home and recents --------------------------------------

    @Test
    fun `bottom swipe up is home`() {
        val tracker = tracker(EdgeStrip.BOTTOM)
        tracker.onTouchDown(500f, 2000f)
        assertEquals(GestureAction.HOME, tracker.onTouchUp(500f, 1900f))
    }

    @Test
    fun `short bottom swipe does nothing`() {
        val tracker = tracker(EdgeStrip.BOTTOM)
        tracker.onTouchDown(500f, 2000f)
        assertNull(tracker.onTouchUp(500f, 1950f))
    }

    @Test
    fun `downward bottom drag does nothing`() {
        val tracker = tracker(EdgeStrip.BOTTOM)
        tracker.onTouchDown(500f, 1900f)
        assertNull(tracker.onTouchUp(500f, 2000f))
    }

    @Test
    fun `hold after travelling up is recents`() {
        val tracker = tracker(EdgeStrip.BOTTOM)
        tracker.onTouchDown(500f, 2000f)
        assertTrue(tracker.onHoldDetected(500f, 1900f))
        assertEquals(GestureAction.RECENTS, tracker.onTouchUp(500f, 1900f))
    }

    @Test
    fun `hold without travelling is not recents`() {
        val tracker = tracker(EdgeStrip.BOTTOM)
        tracker.onTouchDown(500f, 2000f)
        assertFalse(tracker.onHoldDetected(500f, 1980f))
    }

    @Test
    fun `hold only applies to the bottom edge`() {
        val tracker = tracker(EdgeStrip.LEFT)
        tracker.onTouchDown(0f, 500f)
        assertFalse(tracker.onHoldDetected(80f, 500f))
    }

    @Test
    fun `move reports recents only once holding`() {
        val tracker = tracker(EdgeStrip.BOTTOM)
        tracker.onTouchDown(500f, 2000f)
        assertNull(tracker.onTouchMove(500f, 1900f))
        tracker.onHoldDetected(500f, 1900f)
        assertEquals(GestureAction.RECENTS, tracker.onTouchMove(500f, 1900f))
    }

    // --- Lifecycle ----------------------------------------------------------

    @Test
    fun `touch up resets the tracker`() {
        val tracker = tracker(EdgeStrip.LEFT)
        tracker.onTouchDown(0f, 500f)
        assertEquals(GestureAction.BACK, tracker.onTouchUp(80f, 500f))
        assertFalse(tracker.isTracking)
        // A stray move after the gesture must not replay it.
        assertNull(tracker.onTouchMove(80f, 500f))
    }

    @Test
    fun `cancel drops an in-flight gesture`() {
        val tracker = tracker(EdgeStrip.LEFT)
        tracker.onTouchDown(0f, 500f)
        tracker.cancel()
        assertFalse(tracker.isTracking)
        assertNull(tracker.onTouchUp(80f, 500f))
    }
}
