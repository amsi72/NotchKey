package com.notchkey.app.overlay

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.notchkey.app.data.model.GestureType
import com.notchkey.app.data.model.TouchAreaConfig
import com.notchkey.app.data.model.TouchAreaMode
import com.notchkey.app.service.GestureDetectorEngine

class TouchOverlayController(
    private val context: Context,
    private val onGestureDetected: (GestureType) -> Unit
) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val gestureEngine = GestureDetectorEngine(context, onGestureDetected)
    private var overlayView: View? = null
    private var currentConfig: TouchAreaConfig = TouchAreaConfig()
    private var isPausedForLandscape = false

    fun attachOrUpdate(config: TouchAreaConfig, pauseInLandscape: Boolean) {
        currentConfig = config
        val isLandscape = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        isPausedForLandscape = pauseInLandscape && isLandscape

        if (isPausedForLandscape) {
            detach()
            return
        }

        val params = buildLayoutParams(config)
        val view = overlayView
        if (view == null) {
            val newView = View(context).apply {
                background = createOverlayBackground(config.showHighlight)
                setOnTouchListener { _, event -> gestureEngine.onTouchEvent(event) }
            }
            runCatching {
                windowManager.addView(newView, params)
                overlayView = newView
            }
        } else {
            view.background = createOverlayBackground(config.showHighlight)
            runCatching {
                windowManager.updateViewLayout(view, params)
            }
        }
    }

    fun onConfigurationChanged(pauseInLandscape: Boolean) {
        attachOrUpdate(currentConfig, pauseInLandscape)
    }

    fun detach() {
        gestureEngine.clear()
        overlayView?.let { view ->
            runCatching { windowManager.removeView(view) }
        }
        overlayView = null
    }

    private fun buildLayoutParams(config: TouchAreaConfig): WindowManager.LayoutParams {
        val density = context.resources.displayMetrics.density
        val screenWidth = getDisplayWidthPx()
        val cutoutRect = getDisplayCutoutCenterRect()

        val widthPx: Int
        val heightPx: Int
        val posX: Int
        val posY: Int

        when (config.mode) {
            TouchAreaMode.TOUCH_BAR -> {
                widthPx = screenWidth
                heightPx = (config.heightDp.coerceIn(20, 120) * density).toInt()
                posX = config.offsetX
                posY = config.offsetY.coerceAtLeast(0)
            }
            TouchAreaMode.NOTCH -> {
                if (cutoutRect != null && config.offsetX == 0 && config.offsetY == 0) {
                    val minW = (config.widthDp * density).toInt()
                    val minH = (config.heightDp * density).toInt()
                    widthPx = maxOf(cutoutRect.width(), minW)
                    heightPx = maxOf(cutoutRect.height(), minH)
                    posX = (cutoutRect.centerX() - widthPx / 2).coerceIn(0, (screenWidth - widthPx).coerceAtLeast(0))
                    posY = cutoutRect.top.coerceAtLeast(0)
                } else {
                    widthPx = (config.widthDp * density).toInt()
                    heightPx = (config.heightDp * density).toInt()
                    posX = ((screenWidth - widthPx) / 2 + config.offsetX).coerceIn(0, (screenWidth - widthPx).coerceAtLeast(0))
                    posY = config.offsetY.coerceAtLeast(0)
                }
            }
            TouchAreaMode.VIRTUAL_HOLE -> {
                widthPx = (config.widthDp * density).toInt()
                heightPx = (config.heightDp * density).toInt()
                posX = ((screenWidth - widthPx) / 2 + config.offsetX).coerceIn(0, (screenWidth - widthPx).coerceAtLeast(0))
                posY = (config.offsetY + (12 * density).toInt()).coerceAtLeast(0)
            }
        }

        val flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS

        return WindowManager.LayoutParams(
            widthPx,
            heightPx,
            posX,
            posY,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            flags,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    private fun getDisplayWidthPx(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager.currentWindowMetrics.bounds.width()
        } else {
            context.resources.displayMetrics.widthPixels
        }
    }

    private fun getDisplayCutoutCenterRect(): android.graphics.Rect? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cutout = windowManager.currentWindowMetrics.windowInsets.displayCutout
            return cutout?.boundingRectTop?.takeIf { !it.isEmpty }
        }
        return null
    }

    private fun createOverlayBackground(highlight: Boolean): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 999f
            if (highlight) {
                setColor(Color.argb(125, 59, 130, 246))
                setStroke(4, Color.rgb(96, 165, 250))
            } else {
                setColor(Color.TRANSPARENT)
            }
        }
    }
}
