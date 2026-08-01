package com.agent.framework.perception

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import org.json.JSONArray
import org.json.JSONObject

object TreeDumper {

    fun dumpTree(rootNode: AccessibilityNodeInfo?, screenWidth: Int, screenHeight: Int): JSONObject {
        val result = JSONObject()
        val elements = JSONArray()

        if (rootNode != null) {
            traverse(rootNode, elements, screenWidth, screenHeight)
        }

        result.put("width", screenWidth)
        result.put("height", screenHeight)
        result.put("elements", elements)
        return result
    }

    private fun traverse(
        node: AccessibilityNodeInfo,
        elements: JSONArray,
        screenWidth: Int,
        screenHeight: Int
    ) {
        if (!node.isVisibleToUser) return

        val text = node.text?.toString() ?: ""
        val contentDesc = node.contentDescription?.toString() ?: ""

        if (node.isClickable || node.isEditable || text.isNotEmpty() || contentDesc.isNotEmpty()) {
            val rect = Rect()
            node.getBoundsInScreen(rect)

            val normLeft = if (screenWidth > 0) (rect.left * 1000) / screenWidth else 0
            val normTop = if (screenHeight > 0) (rect.top * 1000) / screenHeight else 0
            val normRight = if (screenWidth > 0) (rect.right * 1000) / screenWidth else 0
            val normBottom = if (screenHeight > 0) (rect.bottom * 1000) / screenHeight else 0

            val obj = JSONObject().apply {
                put("text", text)
                put("desc", contentDesc)
                put("class", node.className?.toString()?.substringAfterLast('.'))
                put("clickable", node.isClickable)
                put("editable", node.isEditable)
                put("bounds", JSONArray(listOf(normLeft, normTop, normRight, normBottom)))
            }
            elements.put(obj)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            traverse(child, elements, screenWidth, screenHeight)
        }
    }

    fun normalizeCoordinate(value: Int, totalSize: Int): Int {
        if (totalSize <= 0) return 0
        return (value * 1000) / totalSize
    }
}
