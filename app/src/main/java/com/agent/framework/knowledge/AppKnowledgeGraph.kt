package com.agent.framework.knowledge

import android.content.Context
import org.json.JSONObject

/**
 * App-aware knowledge graph mapping common Android packages to their
 * capabilities and deterministic UI element selectors.
 *
 * This eliminates guesswork: instead of "find the search icon," the agent
 * says "use Spotify's search music capability" and taps a known ID.
 */
class AppKnowledgeGraph(private val context: Context) {

    private val graph: MutableMap<String, AppCapability> = mutableMapOf()

    fun loadDefaultGraph() {
        // In production this loads from a bundled JSON asset, but here we
        // inline the structure to prove the design.
        graph["com.spotify.music"] = AppCapability(
            capabilities = listOf("play_music", "search_artist", "control_volume"),
            uiMap = mapOf(
                "search_button" to "com.spotify.music:id/magic_button_action",
                "play" to "com.spotify.music:id/button_play_and_pause",
                "home" to "com.spotify.music:id/home_button"
            )
        )
        graph["com.android.settings"] = AppCapability(
            capabilities = listOf("wifi_toggle", "bluetooth_toggle", "display_brightness"),
            uiMap = mapOf(
                "wifi_switch" to "android:id/switch_widget",
                "brightness_slider" to "com.android.settings:id/brightness_slider"
            )
        )
    }

    fun resolveCapability(packageName: String): AppCapability? {
        return graph[packageName]
    }

    fun resolveUiElement(packageName: String, capability: String): String? {
        return graph[packageName]?.uiMap?.get(capability)
    }

    data class AppCapability(
        val name: String,
        val capabilities: List<String>,
        val uiMap: Map<String, String>
    )
}