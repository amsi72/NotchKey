package com.notchkey.app.service

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.ViewConfiguration
import com.notchkey.app.data.model.GestureType
import kotlin.math.abs

class GestureDetectorEngine(
    context: Context,
    private val onGestureDetected: (GestureType) -> Unit
) {

    private val handler = Handler(Looper.getMainLooper())
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    private val swipeThreshold = touchSlop * 2.6f
    private val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong().coerceAtLeast(420L)
    private val doubleTapTimeout = ViewConfiguration.getDoubleTapTimeout().toLong().coerceIn(220L, 320L)

    private var downX = 0f
    private var downY = 0f
    private var isLongPressTriggered = false
    private var isSwipeTriggered = false
    private var waitingForSecondTap = false

    private val longPressRunnable = Runnable {
        if (!isSwipeTriggered) {
            isLongPressTriggered = true
            waitingForSecondTap = false
            handler.removeCallbacks(singleTapRunnable)
            onGestureDetected(GestureType.LONG_PRESS)
        }
    }

    private val singleTapRunnable = Runnable {
        if (waitingForSecondTap) {
            waitingForSecondTap = false
            onGestureDetected(GestureType.SINGLE_TAP)
        }
    }

    fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX
                downY = event.rawY
                isLongPressTriggered = false
                isSwipeTriggered = false
                handler.removeCallbacks(longPressRunnable)
                handler.postDelayed(longPressRunnable, longPressTimeout)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (isLongPressTriggered || isSwipeTriggered) return true
                val dx = event.rawX - downX
                val dy = event.rawY - downY
                if (abs(dx) > swipeThreshold && abs(dx) > abs(dy) * 1.2f) {
                    isSwipeTriggered = true
                    waitingForSecondTap = false
                    handler.removeCallbacks(longPressRunnable)
                    handler.removeCallbacks(singleTapRunnable)
                    if (dx < 0) {
                        onGestureDetected(GestureType.SWIPE_RIGHT_TO_LEFT)
                    } else {
                        onGestureDetected(GestureType.SWIPE_LEFT_TO_RIGHT)
                    }
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                handler.removeCallbacks(longPressRunnable)
                if (isLongPressTriggered || isSwipeTriggered) {
                    return true
                }
                if (waitingForSecondTap) {
                    waitingForSecondTap = false
                    handler.removeCallbacks(singleTapRunnable)
                    onGestureDetected(GestureType.DOUBLE_TAP)
                } else {
                    waitingForSecondTap = true
                    handler.postDelayed(singleTapRunnable, doubleTapTimeout)
                }
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                handler.removeCallbacks(longPressRunnable)
                return true
            }
        }
        return false
    }

    fun clear() {
        handler.removeCallbacksAndMessages(null)
    }
}
