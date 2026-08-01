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

    fun verifyAction(onResult: (Boolean) -> Unit) {
        val service = AgentAccessibilityService.getInstance()
        if (service == null) {
            onResult(false)
            return
        }

        // Wait for UI to settle
        handler.postDelayed({
            val currentUiState = TreeDumper.dumpTree(service.rootInActiveWindow, screenWidth, screenHeight)
            
            if (lastUiState == null) {
                lastUiState = currentUiState
                onResult(true) // Nothing to compare against yet
            } else {
                val isChanged = !currentUiState.toString().equals(lastUiState.toString())
                lastUiState = currentUiState
                onResult(isChanged)
            }
        }, 800) // Verification delay
    }
}
