package com.agent.framework.mesh

import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import kotlin.concurrent.thread

/**
 * Decentralized Multi-Agent Mesh: UDP-based local peer discovery and task delegation.
 */
class AgentMeshNetwork(private val nodeId: String, private val port: Int = 8888) {

    private var isRunning = false
    // FIX 3: Use nullable instead of lateinit to prevent UninitializedPropertyAccessException
    private var socket: DatagramSocket? = null

    fun startListening(onTaskReceived: (String, String) -> Unit) {
        isRunning = true
        thread(true) {
            try {
                socket = DatagramSocket(port)
                val buffer = ByteArray(1024)
                while (isRunning) {
                    val packet = DatagramPacket(buffer, buffer.size)
                    socket?.receive(packet)
                    val message = String(packet.data, 0, packet.length)
                    val json = JSONObject(message)
                    
                    val targetId = json.optString("targetId", "")
                    if (targetId == nodeId || targetId == "broadcast") {
                        val sender = json.optString("senderId", "unknown")
                        val task = json.optString("task", "")
                        onTaskReceived(sender, task)
                    }
                }
            } catch (e: Exception) {
                // Socket closed or error
            }
        }
    }

    fun broadcastTask(task: String, broadcastIp: String = "255.255.255.255") {
        thread(true) {
            try {
                val ds = DatagramSocket()
                ds.broadcast = true
                val json = JSONObject().apply {
                    put("senderId", nodeId)
                    put("targetId", "broadcast")
                    put("task", task)
                }
                val data = json.toString().toByteArray()
                val packet = DatagramPacket(data, data.size, InetAddress.getByName(broadcastIp), port)
                ds.send(packet)
                ds.close()
            } catch (e: Exception) {
                // Handle network error
            }
        }
    }

    fun stop() {
        isRunning = false
        // FIX 3: Safe null check instead of ::socket.isInitialized (lateinit)
        socket?.let {
            if (!it.isClosed) {
                it.close()
            }
        }
        socket = null
    }
}
