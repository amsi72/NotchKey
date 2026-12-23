package com.notchkey.app.action

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityNodeInfo

class ScrollToTopEngine(private val service: AccessibilityService) {

    private val handler = Handler(Looper.getMainLooper())

    fun scrollToTop() {
        val root = service.rootInActiveWindow
        if (root != null) {
            val scrollable = findScrollableNode(root)
            if (scrollable != null) {
                var attempts = 0
                fun step() {
                    if (attempts >= 10) return
                    val scrolled = scrollable.performAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)
                    attempts++
                    if (scrolled) {
                        handler.postDelayed({ step() }, 45L)
                    }
                }
                step()
                return
            }
        }
        dispatchSwipeDownFallback()
    }

    private fun findScrollableNode(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isScrollable && node.actionList.any { it.id == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD }) {
            return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val match = findScrollableNode(child)
            if (match != null) return match
        }
        return null
    }

    private fun dispatchSwipeDownFallback() {
        val dm = service.resources.displayMetrics
        val cx = dm.widthPixels / 2f
        val startY = dm.heightPixels * 0.28f
        val endY = dm.heightPixels * 0.85f
        val path = Path().apply {
            moveTo(cx, startY)
            lineTo(cx, endY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, 180L))
            .build()
        service.dispatchGesture(gesture, null, null)
    }
}
