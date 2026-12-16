package com.kudratov.quietlauncher.gestures

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View

/**
 * One invisible touch strip laid over a screen edge.
 *
 * The view is deliberately dumb: it owns a [EdgeGestureClassifier.Tracker],
 * turns motion events into a [GestureAction] and reports committed actions
 * through [onAction]. The accessibility service creates one per edge and
 * decides where it goes.
 *
 * A short hold on the bottom strip is timed here rather than in the
 * classifier because a resting finger produces no further motion events; the
 * hold timer re-arms after every move so "swipe up, then pause" is what opens
 * recents.
 */
@SuppressLint("ViewConstructor")
class EdgeStripView(
    context: Context,
    private val edge: EdgeStrip,
    sensitivity: Float,
    private val onAction: (GestureAction) -> Unit,
) : View(context) {

    private val tracker = EdgeGestureClassifier.Tracker(edge, sensitivity)
    private val handler = Handler(Looper.getMainLooper())

    private var performed = false
    private var lastX = 0f
    private var lastY = 0f

    private val holdRunnable = Runnable {
        if (!performed && tracker.onHoldDetected(lastX, lastY)) {
            performed = true
            onAction(GestureAction.RECENTS)
        }
    }

    init {
        isClickable = true
        isFocusable = false
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                performed = false
                lastX = event.x
                lastY = event.y
                tracker.onTouchDown(event.x, event.y)
                armHoldTimer()
            }

            MotionEvent.ACTION_MOVE -> {
                lastX = event.x
                lastY = event.y
                if (!performed) {
                    val action = tracker.onTouchMove(event.x, event.y)
                    if (action != null) {
                        performed = true
                        onAction(action)
                    }
                }
                // A pause after the swipe is what turns home into recents.
                armHoldTimer()
            }

            MotionEvent.ACTION_UP -> {
                handler.removeCallbacks(holdRunnable)
                if (!performed) {
                    tracker.onTouchUp(event.x, event.y)?.let(onAction)
                }
                tracker.cancel()
            }

            MotionEvent.ACTION_CANCEL -> {
                handler.removeCallbacks(holdRunnable)
                tracker.cancel()
            }
        }
        return true
    }

    private fun armHoldTimer() {
        if (edge != EdgeStrip.BOTTOM || performed) return
        handler.removeCallbacks(holdRunnable)
        handler.postDelayed(holdRunnable, EdgeGestureClassifier.Tracker.HOLD_MILLIS)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(holdRunnable)
        super.onDetachedFromWindow()
    }
}
