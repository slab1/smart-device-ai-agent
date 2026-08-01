package com.agent.framework.ar

import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

/**
 * AR Overlay HUD: Projects agent bounding boxes and execution status
 * directly over system windows using a transparent system overlay.
 */
class AROverlayHUD(context: Context) {

    // FIX 4: Use ApplicationContext to prevent Activity leak
    private val appContext = context.applicationContext
    private val windowManager = appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var overlayView: TextView? = null

    fun showHUD(statusText: String) {
        if (overlayView != null) {
            overlayView?.text = statusText
            return
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or CENTER_HORIZONTAL
            y = 100
        }

        overlayView = TextView(appContext).apply {
            text = statusText
            setTextColor(android.graphics.Color.GREEN)
            setBackgroundColor(android.graphics.Color.parseColor("#99000000"))
            setPadding(24, 12, 24, 12)
            textSize = 14f
        }

        try {
            windowManager.addView(overlayView, params)
        } catch (e: Exception) {
            // Requires SYSTEM_ALERT_WINDOW permission
        }
    }

    fun hideHUD() {
        if (overlayView != null) {
            try {
                windowManager.removeView(overlayView)
            } catch (e: Exception) {}
            overlayView = null
        }
    }
}
