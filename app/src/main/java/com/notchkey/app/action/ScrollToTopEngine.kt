package com.notchkey.app.action

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper

class ScrollToTopEngine(private val service: AccessibilityService) {

    private val handler = Handler(Looper.getMainLooper())

    fun scrollToTop() {
        dispatchSwipeDown(remaining = 3)
    }

    private fun dispatchSwipeDown(remaining: Int) {
        if (remaining <= 0) return
        val dm = service.resources.displayMetrics
        val cx = dm.widthPixels / 2f
        val startY = dm.heightPixels * 0.28f
        val endY = dm.heightPixels * 0.85f
        val path = Path().apply {
            moveTo(cx, startY)
            lineTo(cx, endY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, 160L))
            .build()
        service.dispatchGesture(gesture, null, null)
        if (remaining > 1) {
            handler.postDelayed({ dispatchSwipeDown(remaining - 1) }, 190L)
        }
    }
}
