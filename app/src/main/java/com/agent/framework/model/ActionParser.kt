package com.agent.framework.model

data class AgentAction(
    val type: String,
    val params: Map<String, Any>
)

object ActionParser {
    private val ANSWER_REGEX = Regex("<answer>(.*?)</answer>", RegexOption.DOT_MATCHES_ALL)
    private val DO_REGEX = Regex("""do\(action="([^"]+)"(?:,\s*(.*))?\)""")
    private val FINISH_REGEX = Regex("""finish\(message="([^"]+)"\)""")

    fun parse(llmOutput: String): AgentAction {
        val match = ANSWER_REGEX.find(llmOutput) ?: return AgentAction("Unknown", emptyMap())
        val inner = match.groupValues[1].trim()

        val finishMatch = FINISH_REGEX.find(inner)
        if (finishMatch != null) {
            return AgentAction("finish", mapOf("message" to finishMatch.groupValues[1]))
        }

        val doMatch = DO_REGEX.find(inner)
        if (doMatch != null) {
            val actionType = doMatch.groupValues[1]
            val paramsStr = doMatch.groupValues[2]
            val paramsMap = mutableMapOf<String, Any>()

            if (paramsStr.contains("element=[")) {
                val coordsMatch = Regex("""element=\[(\d+),\s*(\d+)\]""").find(paramsStr)
                if (coordsMatch != null) {
                    paramsMap["x"] = coordsMatch.groupValues[1].toInt()
                    paramsMap["y"] = coordsMatch.groupValues[2].toInt()
                }
            }
            if (paramsStr.contains("text=")) {
                val textMatch = Regex("""text="([^"]+)"""").find(paramsStr)
                if (textMatch != null) {
                    paramsMap["text"] = textMatch.groupValues[1]
                }
            }
            if (paramsStr.contains("app=")) {
                val appMatch = Regex("""app="([^"]+)"""").find(paramsStr)
                if (appMatch != null) {
                    paramsMap["app"] = appMatch.groupValues[1]
                }
            }
            return AgentAction(actionType, paramsMap)
        }

        return AgentAction("Unknown", emptyMap())
    }
}
