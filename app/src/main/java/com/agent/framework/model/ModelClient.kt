package com.agent.framework.model

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class ModelClient(private val apiKey: String, private val baseUrl: String = "https://api.openai.com/v1") {

    private val client = OkHttpClient()

    fun chat(
        model: String,
        systemPrompt: String,
        userPrompt: String,
        base64Image: String? = null,
        onResponse: (String?) -> Unit
    ) {
        val messages = JSONArray()
        
        // System Message
        messages.put(JSONObject().apply {
            put("role", "system")
            put("content", systemPrompt)
        })

        // User Message
        val userContent = JSONArray()
        userContent.put(JSONObject().apply {
            put("type", "text")
            put("text", userPrompt)
        })

        if (base64Image != null) {
            userContent.put(JSONObject().apply {
                put("type", "image_url")
                put("image_url", JSONObject().apply {
                    put("url", "data:image/jpeg;base64,$base64Image")
                })
            })
        }

        messages.put(JSONObject().apply {
            put("role", "user")
            put("content", userContent)
        })

        val json = JSONObject().apply {
            put("model", model)
            put("messages", messages)
            put("temperature", 0.0)
        }

        val request = Request.Builder()
            .url("$baseUrl/chat/completions")
            .header("Authorization", "Bearer $apiKey")
            .post(json.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                onResponse(null)
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                if (response.isSuccessful && body != null) {
                    try {
                        val choices = JSONObject(body).getJSONArray("choices")
                        val content = choices.getJSONObject(0).getJSONObject("message").getString("content")
                        onResponse(content)
                    } catch (e: Exception) {
                        onResponse(null)
                    }
                } else {
                    onResponse(null)
                }
            }
        })
    }
}
