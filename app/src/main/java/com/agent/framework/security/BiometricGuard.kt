package com.agent.framework.security

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.util.concurrent.Executor

class BiometricGuard(private val activity: FragmentActivity) {

    private val executor: Executor = ContextCompat.getMainExecutor(activity)

    fun authenticate(onSuccess: () -> Unit, onError: (Int) -> Unit) {
        val biometricManager = BiometricManager.from(activity)
        
        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                showPrompt(onSuccess, onError)
            }
            else -> onError(-1) // Hardware not available or not set up
        }
    }

    private fun showPrompt(onSuccess: () -> Unit, onError: (Int) -> Unit) {
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Agent Security Verification")
            .setSubtitle("Authenticate to unlock unrestricted agent autonomy")
            .setNegativeButtonText("Cancel")
            .build()

        val biometricPrompt = BiometricPrompt(activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onError(errorCode)
                }

                override fun onAuthenticationFailed() {
                    // Fail count or retry UI logic here
                }
            })

        biometricPrompt.authenticate(promptInfo)
    }
}
