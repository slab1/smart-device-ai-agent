package com.agent.framework.server

import fi.iki.elonen.NanoHTTPD
import com.agent.framework.service.AgentAccessibilityService
import com.agent.framework.perception.TreeDumper
import org.json.JSONObject

class AgentWebServer(port: Int = 8080) : NanoHTTPD(port) {

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri
        
        when (uri) {
            "/api/status" -> {
                val json = JSONObject().apply {
                    put("status", "online")
                    put("accessibility_active", AgentAccessibilityService.isEnabled())
                }
                return newFixedLengthResponse(Response.Status.OK, "application/json", json.toString())
            }
            "/api/tree" -> {
                val service = AgentAccessibilityService.getInstance()
                val metrics = service?.resources?.displayMetrics
                val width = metrics?.widthPixels ?: 1080
                val height = metrics?.heightPixels ?: 2400
                
                val tree = TreeDumper.dumpTree(service?.rootInActiveWindow, width, height)
                return newFixedLengthResponse(Response.Status.OK, "application/json", tree.toString())
            }
            else -> {
                val html = """
                    <!DOCTYPE html>
                    <html>
                    <head><title>Smart Device Agent Companion</title></head>
                    <body style="font-family: sans-serif; text-align: center; padding-top: 50px;">
                        <h1>Smart Device AI Agent Companion</h1>
                        <p>Remote control and monitoring server running on device.</p>
                        <a href="/api/status"><button style="padding: 10px 20px;">Check Status</button></a>
                        <a href="/api/tree"><button style="padding: 10px 20px;">Dump UI Tree</button></a>
                    </body>
                    </html>
                """.trimIndent()
                return newFixedLengthResponse(Response.Status.OK, "text/html", html)
            }
        }
    }
}
