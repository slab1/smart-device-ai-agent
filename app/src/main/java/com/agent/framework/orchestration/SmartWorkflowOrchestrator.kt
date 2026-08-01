package com.agent.framework.orchestration

import com.agent.framework.model.ModelClient
import com.agent.framework.model.ActionParser
import com.agent.framework.perception.TreeDumper
import com.agent.framework.service.AgentAccessibilityService
import android.content.Context
import org.json.JSONObject

/**
 * End-to-End Workflow Orchestrator:
 * 1. Checks smart home temp via HA API.
 * 2. If warm, triggers Phone Agent to open Home Assistant app to adjust.
 */
class SmartWorkflowOrchestrator(
    private val context: Context,
    private val haClient: com.agent.framework.iot.HomeAssistantClient,
    private val modelClient: ModelClient,
    private val orchestrator: AgentOrchestrator
) {

    fun executeClimateCorrection(targetTemp: Float) {
        // Step 1: Check IoT Temperature
        val entities = haClient.list_entities()
        val climateEntity = entities.find { it["entity_id"] == "climate.living_room" }
        
        val currentTemp = climateEntity?.get("attributes")?.let { 
            (it as Map<*, *>)["temperature"] as? Float 
        } ?: 25.0f

        if (currentTemp > targetTemp) {
            // Step 2: Use Agentic UI Automation if direct API fails
            val systemPrompt = "You are an assistant. Adjust the AC settings on the screen."
            val service = AgentAccessibilityService.getInstance()
            
            if (service != null) {
                val uiTree = TreeDumper.dumpTree(service.rootInActiveWindow, 1080, 2400)
                
                modelClient.chat("gpt-4o", systemPrompt, "The room is too hot (${currentTemp}C). Adjust settings.", null) { response ->
                    if (response != null) {
                        val action = ActionParser.parse(response)
                        orchestrator.executeWithRetry(action)
                    }
                }
            }
        }
    }
}
