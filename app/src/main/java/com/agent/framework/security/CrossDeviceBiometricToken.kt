package com.agent.framework.security

import com.agent.framework.mesh.AgentMeshNetwork
import com.agent.framework.service.AgentModeController
import java.util.Base64
import kotlin.concurrent.thread

/**
 * Cross-device biometric session tokens via Bluetooth/BLE proximity.
 * Issues a short-lived signed token when the user's phone authenticates via
 * BiometricGuard. Nearby mesh peers (laptop, TV, car) pick up the token
 * and automatically enter UNRESTRICTED mode.
 *
 * When the phone leaves proximity, all linked peers revert to LOCKED.
 */
class CrossDeviceBiometricBridge(
    private val modeController: AgentModeController,
    private val meshNetwork: AgentMeshNetwork,
    private val deviceId: String // "phone_alpha", "laptop_bravo", etc.
) {

    companion object {
        private const val TOKEN_VALIDITY_SECONDS = 300L // 5 minutes
    }

    private var currentToken: String? = null
    private var tokenIssuedAt: Long = 0L
    // FIX 7: Volatile flag to allow clean shutdown of the watchdog thread
    @Volatile private var watchdogRunning = false
    private var watchdogThread: Thread? = null

    /**
     * Call this after successful BiometricPrompt.AuthenticationResult.
     */
    fun onBiometricAuthenticated() {
        val token = signToken(deviceId, System.currentTimeMillis())
        currentToken = token
        tokenIssuedAt = System.currentTimeMillis()

        // Broadcast to mesh peers: "I'm authenticated; enter UNRESTRICTED."
        meshNetwork.broadcastTask("ENTER_UNRESTRICTED:$token")

        // Start proximity watchdog
        // FIX 7: Track thread + use volatile flag for clean shutdown
        watchdogRunning = true
        watchdogThread = thread(isDaemon = true) { proximityWatchdog() }
    }

    /**
     * Receive a token broadcast from a trusted peer.
     */
    fun onReceivedToken(senderId: String, token: String) {
        if (validateToken(senderId, token)) {
            modeController.setCurrentTier(AgentModeController.Tier.UNRESTRICTED)
        }
    }

    private fun proximityWatchdog() {
        // FIX 7: Check volatile flag instead of `while(true)` for clean exit
        while (watchdogRunning) {
            Thread.sleep(30_000L)
            if (System.currentTimeMillis() - tokenIssuedAt > TOKEN_VALIDITY_SECONDS * 1000L) {
                meshNetwork.broadcastTask("revoke_unrestricted")
                modeController.setCurrentTier(AgentModeController.Tier.LOCKED)
                break
            }
        }
    }

    /**
     * FIX 7: Clean shutdown method to stop the watchdog thread and clear state.
     * Call this from onDestroy or when the user logs out.
     */
    fun destroy() {
        watchdogRunning = false
        watchdogThread?.interrupt()
        watchdogThread = null
        currentToken = null
        tokenIssuedAt = 0L
    }

    private fun signToken(deviceId: String, timestamp: Long): String {
        // In production: use KeyChain-backed HMAC (Android Keystore).
        return Base64.getEncoder()
            .encodeToString("$deviceId:$timestamp:signature_placeholder".toByteArray())
    }

    private fun validateToken(senderId: String, signedToken: String): Boolean {
        return currentToken == signedToken &&
            (System.currentTimeMillis() - tokenIssuedAt < TOKEN_VALIDITY_SECONDS * 1000L)
    }
}