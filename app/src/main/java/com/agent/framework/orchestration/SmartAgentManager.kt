package com.agent.framework.orchestration

import android.os.Handler
import android.os.Looper
import com.agent.framework.perception.TreeDumper
import com.agent.framework.service.AgentAccessibilityService
import org.json.JSONObject

/**
 * Handles the perception-action-verification loop.
 */
class SmartAgentManager(private val screenWidth: Int, private val screenHeight: Int) {

    private val handler = Handler(Looper.getMainLooper())
    private var lastUiState: JSONObject? = null
    private var pendingCallback: Runnable? = null

    fun verifyAction(onResult: (Boolean) -> Unit) {
        val service = AgentAccessibilityService.getInstance()
        if (service == null) {
            onResult(false)
            return
        }

        val runnable = Runnable {
            val currentUiState = TreeDumper.dumpTree(service.rootInActiveWindow, screenWidth, screenHeight)

            if (lastUiState == null) {
                lastUiState = currentUiState
                onResult(true)
            } else {
                val isChanged = !currentUiState.toString().equals(lastUiState.toString())
                lastUiState = currentUiState
                onResult(isChanged)
            }
        }

        pendingCallback = runnable
        handler.postDelayed(runnable, 800)
    }

    /**
     * FIX 5: Must be called when the manager is no longer needed (e.g., onDestroy).
     * Removes all pending handler messages to prevent memory leaks.
     */
    fun destroy() {
        handler.removeCallbacksAndMessages(null)
        pendingCallback = null
        lastUiState = null
    }
}
