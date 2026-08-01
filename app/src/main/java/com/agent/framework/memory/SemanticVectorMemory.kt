package com.agent.framework.memory

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.sqrt

/**
 * Lightweight semantic vector memory simulation using keyword overlap and cosine similarity over historical task logs.
 */
class SemanticVectorMemory(private val context: Context) {

    private val dbFile = File(context.filesDir, "agent_vector_memory.json")

    init {
        if (!dbFile.exists()) {
            dbFile.writeText("[]")
        }
    }

    fun storeMemory(taskDescription: String, actionPlan: String) {
        val array = JSONArray(dbFile.readText())
        val embeddingVector = textToVector(taskDescription)
        
        val entry = JSONObject().apply {
            put("task", taskDescription)
            put("plan", actionPlan)
            put("vector", JSONArray(embeddingVector))
        }
        array.put(entry)
        dbFile.writeText(array.toString())
    }

    fun recallSimilarTask(query: String, topK: Int = 1): List<String> {
        val array = JSONArray(dbFile.readText())
        if (array.length() == 0) return emptyList()

        val queryVector = textToVector(query)
        val scoredTasks = mutableListOf<Pair<String, Double>>()

        for (i in 0 until array.length()) {
            const val obj = array.getJSONObject(i)
            val task = obj.getString("task")
            val plan = obj.getString("plan")
            val vecJson = obj.getJSONArray("vector")
            val storedVector = DoubleArray(vecJson.length()) { vecJson.getDouble(it) }

            val similarity = cosineSimilarity(queryVector, storedVector)
            scoredTasks.add(Pair("Task: $task -> Plan: $plan", similarity))
        }

        return scoredTasks.sortedByDescending { it.second }
            .take(topK)
            .map { it.first }
    }

    private fun textToVector(text: String): DoubleArray {
        // Simple hashed bag-of-words vector simulation for on-device lightweight matching
        val vectorSize = 32
        val vector = DoubleArray(vectorSize) { 0.0 }
        val words = text.lowercase().split(Regex("\\s+"))
        for (word in words) {
            val hash = Math.abs(word.hashCode()) % vectorSize
            vector[hash] += 1.0
        }
        // Normalize vector magnitude
        var magnitude = 0.0
        for (v in vector) { magnitude += v * v }
        magnitude = sqrt(magnitude)
        if (magnitude > 0) {
            for (i in vector.indices) { vector[i] /= magnitude }
        }
        return vector
    }

    private fun cosineSimilarity(v1: DoubleArray, v2: DoubleArray): Double {
        var dotProduct = 0.0
        var mag1 = 0.0
        var mag2 = 0.0
        for (i in v1.indices) {
            dotProduct += v1[i] * v2[i]
            mag1 += v1[i] * v1[i]
            mag2 += v2[i] * v2[i]
        }
        val denom = sqrt(mag1) * sqrt(mag2)
        return if (denom == 0.0) 0.0 else dotProduct / denom
    }
}
