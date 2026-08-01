package com.agent.framework.memory

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Task-Summary Buffer: Stores successful workflows to prevent redundant reasoning.
 */
class AgentMemory(private val context: Context) {

    private val logFile = File(context.filesDir, "agent_task_log.json")

    init {
        if (!logFile.exists()) {
            logFile.writeText("[]")
        }
    }

    fun logTask(task: String, actionResult: String, wasSuccessful: Boolean) {
        val jsonArray = JSONArray(logFile.readText())
        val entry = JSONObject().apply {
            put("timestamp", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
            put("task", task)
            put("result", actionResult)
            put("success", wasSuccessful)
        }
        jsonArray.put(entry)
        
        // Keep only last 20 tasks to save context space
        val keptEntries = JSONArray()
        val startIndex = (jsonArray.length() - 20).coerceAtLeast(0)
        for (i in startIndex until jsonArray.length()) {
            keptEntries.put(jsonArray.get(i))
        }
        
        logFile.writeText(keptEntries.toString())
    }

    fun getMemoryContext(): String {
        val logs = logFile.readText()
        if (logs == "[]") return "No prior history."
        
        val jsonArray = JSONArray(logs)
        val summary = StringBuilder("Recent history:\n")
        for (i in 0 until jsonArray.length()) {
            val entry = jsonArray.getJSONObject(i)
            summary.append("- Task: ${entry.getString("task")} | Result: ${entry.getString("result")}\n")
        }
        return summary.toString()
    }
}
