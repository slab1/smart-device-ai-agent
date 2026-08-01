package com.agent.framework.action

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import com.agent.framework.service.AgentAccessibilityService

object GestureDispatcher {

    fun tap(xNorm: Int, yNorm: Int, screenWidth: Int, screenHeight: Int, onComplete: (Boolean) -> Unit) {
        val service = AgentAccessibilityService.getInstance()
        if (service == null) {
            onComplete(false)
            return
        }

        val realX = (xNorm * screenWidth) / 1000f
        val realY = (yNorm * screenHeight) / 1000f

        val path = Path().apply { moveTo(realX, realY) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 50)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()

        service.dispatchGesture(gesture, object : AccessibilityService.GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) = onComplete(true)
            override fun onCancelled(gestureDescription: GestureDescription?) = onComplete(false)
        }, null)
    }

    fun swipe(x1: Int, y1: Int, x2: Int, y2: Int, screenWidth: Int, screenHeight: Int, duration: Long = 300, onComplete: (Boolean) -> Unit) {
        val service = AgentAccessibilityService.getInstance()
        if (service == null) {
            onComplete(false)
            return
        }

        val startX = (x1 * screenWidth) / 1000f
        val startY = (y1 * screenHeight) / 1000f
        val endX = (x2 * screenWidth) / 1000f
        val endY = (y2 * screenHeight) / 1000f

        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, duration)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()

        service.dispatchGesture(gesture, object : AccessibilityService.GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) = onComplete(true)
            override fun onCancelled(gestureDescription: GestureDescription?) = onComplete(false)
        }, null)
    }

    fun back(onComplete: (Boolean) -> Unit) {
        val service = AgentAccessibilityService.getInstance()
        val success = service?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK) ?: false
        onComplete(success)
    }

    fun home(onComplete: (Boolean) -> Unit) {
        val service = AgentAccessibilityService.getInstance()
        val success = service?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME) ?: false
        onComplete(success)
    }
}
