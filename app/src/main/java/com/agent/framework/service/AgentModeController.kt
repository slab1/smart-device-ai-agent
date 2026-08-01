package com.agent.framework.service

import android.content.Context
import android.content.SharedPreferences

/**
 * Orchestrates the active "Path" or personality of the agent with security state.
 */
class AgentModeController(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("agent_modes", Context.MODE_PRIVATE)

    enum class OperatingPath {
        RELIABILITY,  // Self-healing, slow, careful
        USER_OBSERVED, // Overlay HUD active, waits for user confirmation
        PERSONALIZED  // Memory driven, predictive
    }

    enum class SecurityLevel {
        LOCKED,       // Read-only perception (no gestures allowed)
        PROTECTED,    // Requires fingerprint for system/financial actions
        UNRESTRICTED  // Autonomous gesture execution
    }

    fun setPath(path: OperatingPath) {
        prefs.edit().putString("active_path", path.name).apply()
    }

    fun getActivePath(): OperatingPath {
        return OperatingPath.valueOf(prefs.getString("active_path", OperatingPath.USER_OBSERVED.name)!!)
    }

    fun setSecurityLevel(level: SecurityLevel) {
        // In a real implementation, this would involve BiometricManager validation
        prefs.edit().putString("security_level", level.name).apply()
    }

    fun getSecurityLevel(): SecurityLevel {
        return SecurityLevel.valueOf(prefs.getString("security_level", SecurityLevel.LOCKED.name)!!)
    }

    /**
     * Policy check: Can the agent execute a gesture right now?
     */
    fun canExecuteAction(actionType: String): Boolean {
        val level = getSecurityLevel()
        if (level == SecurityLevel.LOCKED) return false
        
        // Sensitive actions require PROTECTED at minimum
        val sensitiveActions = listOf("Type", "Payment", "Install")
        if (sensitiveActions.contains(actionType) && level != SecurityLevel.UNRESTRICTED) {
            // In PROTECTED mode, return false to trigger a "Human Takeover" or Auth UI
            return false
        }
        
        return true
    }
}
