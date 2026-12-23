package com.notchkey.app.overlay

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.notchkey.app.R
import com.notchkey.app.data.icons.IconPackManager
import com.notchkey.app.data.model.AppThemeMode
import com.notchkey.app.data.model.DrawerConfig

class MiniAppDrawerOverlay(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val iconPackManager = IconPackManager(context)
    private var rootView: View? = null

    fun isShowing(): Boolean = rootView != null

    fun toggle(config: DrawerConfig, themeMode: AppThemeMode) {
        if (isShowing()) {
            dismiss()
        } else {
            show(config, themeMode)
        }
    }

    fun show(config: DrawerConfig, themeMode: AppThemeMode) {
        dismiss()
        val density = context.resources.displayMetrics.density
        val padH = (14 * density).toInt()
        val padV = (10 * density).toInt()
        val dockTopMargin = (46 * density).toInt()
        val iconPx = (config.iconSizeDp.coerceIn(32, 64) * density).toInt()

        val backdrop = FrameLayout(context).apply {
            setBackgroundColor(Color.TRANSPARENT)
            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_DOWN) {
                    dismiss()
                    true
                } else {
                    false
                }
            }
        }

        val dockBackground = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 26 * density
            when (themeMode) {
                AppThemeMode.LIGHT -> {
                    setColor(Color.argb(245, 255, 255, 255))
                    setStroke((1.5f * density).toInt(), Color.rgb(203, 213, 225))
                }
                AppThemeMode.AMOLED -> {
                    setColor(Color.argb(250, 8, 12, 20))
                    setStroke((1.5f * density).toInt(), Color.rgb(59, 130, 246))
                }
                AppThemeMode.LIQUID_GLASS -> {
                    setColor(Color.argb(170, 15, 23, 42))
                    setStroke((1.5f * density).toInt(), Color.argb(180, 147, 197, 253))
                }
                AppThemeMode.DARK -> {
                    setColor(Color.argb(242, 22, 30, 46))
                    setStroke((1.5f * density).toInt(), Color.rgb(59, 130, 246))
                }
            }
        }

        val scrollView = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            background = dockBackground
            setPadding(padH, padV, padH, padV)
            elevation = 14 * density
        }

        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        if (config.packages.isEmpty()) {
            val emptyLabel = TextView(context).apply {
                text = context.getString(R.string.drawer_empty_hint)
                setTextColor(if (themeMode == AppThemeMode.LIGHT) Color.DKGRAY else Color.WHITE)
                textSize = 13f
                setPadding((8 * density).toInt(), (4 * density).toInt(), (8 * density).toInt(), (4 * density).toInt())
            }
            row.addView(emptyLabel)
        } else {
            config.packages.forEach { pkg ->
                val iconView = ImageView(context).apply {
                    val lp = LinearLayout.LayoutParams(iconPx, iconPx).apply {
                        marginStart = (6 * density).toInt()
                        marginEnd = (6 * density).toInt()
                    }
                    layoutParams = lp
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setImageDrawable(iconPackManager.loadAppIcon(pkg, config.iconPackPackage))
                    setOnClickListener {
                        dismiss()
                        val launch = context.packageManager.getLaunchIntentForPackage(pkg)
                        if (launch != null) {
                            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            runCatching { context.startActivity(launch) }
                        }
                    }
                }
                row.addView(iconView)
            }
        }

        scrollView.addView(row)
        val dockParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            topMargin = dockTopMargin
            marginStart = (16 * density).toInt()
            marginEnd = (16 * density).toInt()
        }
        backdrop.addView(scrollView, dockParams)

        val windowParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        runCatching {
            windowManager.addView(backdrop, windowParams)
            rootView = backdrop
        }
    }

    fun dismiss() {
        rootView?.let { view ->
            runCatching { windowManager.removeView(view) }
        }
        rootView = null
    }
}
