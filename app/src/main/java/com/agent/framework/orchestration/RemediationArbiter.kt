package com.agent.framework.orchestration

import android.content.Context
import android.content.Intent
import com.agent.framework.action.GestureDispatcher
import kotlinx.coroutines.delay

/**
 * Remediation Arbiter: executes pre-defined recovery strategies when the
 * self-healing orchestrator (SmartAgentManager) signals a persistent failure.
 *
 * Strategies:
 *   UI_ESCAPE      — send BACK four times, then HOME (modal/dialog escape)
 *   APP_RESTART    — force-stop target package, then relaunch via intent
 *   FALLBACK_WEB   — open a URL in the browser as a last resort
 */
class RemediationArbiter(
    private val context: Context,
    private val displayWidth: Int,
    private val displayHeight: Int
) {
    enum class Strategy {
        UI_ESCAPE, APP_RESTART, FALLBACK_WEB
    }

    suspend fun remediate(strategy: Strategy, targetPackage: String? = null) {
        when (strategy) {
            Strategy.UI_ESCAPE -> {
                GestureDispatcher.back(displayWidth, displayHeight)
                kotlinx.coroutines.delay(200L)
                GestureDispatcher.back(displayWidth, displayHeight)
                kotlinx.coroutines.delay(200L)
                GestureDispatcher.pressHome(displayWidth, displayHeight)
            }
            Strategy.APP_RESTART -> {
                targetPackage?.let { pkg ->
                    val killIntent = Intent(Intent.ACTION_VIEW).apply { data = android.net.Uri.parse("package:$pkg") }
                    context.startActivity(killIntent)
                }
            }
            Strategy.FALLBACK_WEB -> {
                val url = "https://homeassistant.local/lovelace/default_view"
                val browserIntent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(browserIntent)
            }
        }
    }
}