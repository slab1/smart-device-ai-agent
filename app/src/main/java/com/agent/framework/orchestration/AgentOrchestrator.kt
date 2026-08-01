package com.agent.framework.orchestration

import com.agent.framework.action.GestureDispatcher
import com.agent.framework.model.AgentAction

/**
 * Orchestrator that uses verification to handle retries.
 */
class AgentOrchestrator(private val screenWidth: Int, private val screenHeight: Int) {

    private val manager = SmartAgentManager(screenWidth, screenHeight)
    private lateinit var memory: com.agent.framework.memory.AgentMemory

    fun initMemory(context: android.content.Context) {
        memory = com.agent.framework.memory.AgentMemory(context)
    }

    fun getAgentContext(): String {
        return "Memory: ${memory.getMemoryContext()}"
    }

    fun finishTask(task: String, result: String) {
        memory.logTask(task, result, true)
    }

    fun executeWithRetry(action: AgentAction, retries: Int = 2) {
        val x = action.params["x"] as? Int ?: return
        val y = action.params["y"] as? Int ?: return

        GestureDispatcher.tap(x, y, screenWidth, screenHeight) { success ->
            if (success) {
                manager.verifyAction { changed ->
                    if (!changed && retries > 0) {
                        // Action failed (UI didn't change), retry with offset
                        executeWithRetry(action.copy(params = action.params.toMutableMap().apply {
                            put("x", x + 20) 
                        }), retries - 1)
                    }
                }
            }
        }
    }
}
