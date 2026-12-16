package com.kudratov.quietlauncher.gestures

/**
 * The navigation actions the gesture companion can perform.
 *
 * Each maps to a single [android.accessibilityservice.AccessibilityService
 * .performGlobalAction], so the enum never grows an action the platform
 * cannot honour.
 */
enum class GestureAction {
    /** Left or right edge swipe towards the screen centre. */
    BACK,

    /** Bottom edge swipe up: a short flick. */
    HOME,

    /** Bottom edge swipe up that pauses at the top: the recents gesture. */
    RECENTS,
}

/** The screen edges a touch strip can sit on. */
enum class EdgeStrip {
    LEFT,
    RIGHT,
    BOTTOM,
}

/**
 * Turns a raw touch drag on an edge strip into a [GestureAction].
 *
 * The classifier is pure Kotlin with no Android imports, so thresholds and
 * directions can be unit-tested on the JVM. The accessibility service feeds it
 * touch coordinates; it answers what the gesture means, or null while the
 * gesture is still too short or pointing the wrong way.
 *
 * Geometry, in view coordinates (x to the right, y downwards):
 *  - Left strip: a drag to the *right* (positive dx) is a back swipe.
 *  - Right strip: a drag to the *left* (negative dx) is a back swipe.
 *  - Bottom strip: an upward drag (negative dy) is home; pausing at the top
 *    of the drag for longer than [Tracker.HOLD_MILLIS] turns it into recents,
 *    mirroring gesture navigation where the hold opens recents rather than
 *    the distance.
 *
 * @property sensitivity 0..1. Higher means shorter gestures still count: it
 *   scales the minimum travel distance.
 */
class EdgeGestureClassifier(
    private val sensitivity: Float = DEFAULT_SENSITIVITY,
) {

    init {
        require(sensitivity in 0f..1f) { "sensitivity must be within 0..1, was $sensitivity" }
    }

    /**
     * Per-strip swipe state. The service owns exactly one tracker per edge
     * strip.
     */
    class Tracker(
        private val edge: EdgeStrip,
        sensitivity: Float,
    ) {
        private val classifier = EdgeGestureClassifier(sensitivity)
        private var startX = Float.NaN
        private var startY = Float.NaN
        private var holding = false

        /** True while a finger is down on this strip. */
        val isTracking: Boolean get() = !startX.isNaN() && !startY.isNaN()

        /** Starts a gesture. Resets any leftovers from the previous one. */
        fun onTouchDown(x: Float, y: Float) {
            startX = x
            startY = y
            holding = false
        }

        /**
         * Feeds a touch move. Returns [GestureAction.RECENTS] once a bottom
         * swipe has turned into a hold, or null while nothing is committed
         * yet.
         */
        fun onTouchMove(x: Float, y: Float): GestureAction? {
            if (!isTracking) return null
            if (holding) return GestureAction.RECENTS
            return null
        }

        /**
         * Feeds a touch up. Returns the action to perform, or null when the
         * gesture never committed: a stray tap, or a swipe the other way.
         */
        fun onTouchUp(x: Float, y: Float): GestureAction? {
            if (!isTracking) return null
            val dx = x - startX
            val dy = y - startY

            val result = when (edge) {
                EdgeStrip.LEFT, EdgeStrip.RIGHT ->
                    if (classifier.isBackSwipe(edge, dx, dy)) GestureAction.BACK else null

                EdgeStrip.BOTTOM -> when {
                    // Held at the top of the swipe: recents.
                    holding -> GestureAction.RECENTS
                    // A short flick: home.
                    classifier.hasTravelled(dy) -> GestureAction.HOME
                    else -> null
                }
            }

            cancel()
            return result
        }

        /**
         * Called while the finger rests on the bottom strip. Once it has been
         * still long enough after travelling far enough, the gesture becomes
         * recents and [onTouchMove]/[onTouchUp] report it.
         *
         * @return true when this call turned the gesture into recents.
         */
        fun onHoldDetected(x: Float, y: Float): Boolean {
            if (edge != EdgeStrip.BOTTOM || !isTracking) return false
            if (!classifier.hasTravelled(y - startY)) return false
            holding = true
            return true
        }

        /** Drops the current gesture without performing anything. */
        fun cancel() {
            startX = Float.NaN
            startY = Float.NaN
            holding = false
        }

        companion object {
            /**
             * How long the finger must rest at the top of a bottom swipe for
             * it to count as recents rather than a plain home flick.
             */
            const val HOLD_MILLIS = 120L
        }
    }

    /**
     * True when a drag on [edge] is a back swipe: enough sideways travel in
     * the direction pointing towards the screen centre, with no meaningful
     * vertical component (a vertical drag on an edge is a scroll).
     */
    fun isBackSwipe(edge: EdgeStrip, dx: Float, dy: Float): Boolean {
        if (edge == EdgeStrip.BOTTOM) return false
        val towardsCentre = if (edge == EdgeStrip.LEFT) dx > 0 else dx < 0
        if (!towardsCentre) return false
        if (!meetsTravel(kotlin.math.abs(dx))) return false
        return kotlin.math.abs(dy) <= TRAVEL_TOLERANCE * kotlin.math.abs(dx)
    }

    /** True when an upward bottom drag has covered enough ground to be home. */
    fun hasTravelled(dy: Float): Boolean = dy < 0 && meetsTravel(-dy)

    /**
     * Travel, in px, needed to commit a gesture. A forgiving sensitivity
     * accepts a shorter swipe.
     */
    private fun meetsTravel(distancePx: Float): Boolean = distancePx >= minimumTravelPx()

    /**
     * The distance floor. At sensitivity 0 it is [BASE_MINIMUM_PX]; at
     * sensitivity 1 it drops to [MINIMUM_PX_AT_MAX_SENSITIVITY], short enough
     * for a deliberate flick but still above the noise of a resting finger.
     */
    private fun minimumTravelPx(): Float =
        BASE_MINIMUM_PX -
            (BASE_MINIMUM_PX - MINIMUM_PX_AT_MAX_SENSITIVITY) * sensitivity.coerceIn(0f, 1f)

    companion object {
        const val DEFAULT_SENSITIVITY = 0.5f

        private const val BASE_MINIMUM_PX = 96f
        private const val MINIMUM_PX_AT_MAX_SENSITIVITY = 32f

        /**
         * How much vertical drift a back swipe tolerates relative to its
         * horizontal travel. 1.0 keeps the check loose enough for a slightly
         * diagonal thumb swipe while still rejecting a straight vertical drag.
         */
        private const val TRAVEL_TOLERANCE = 1.0f
    }
}
