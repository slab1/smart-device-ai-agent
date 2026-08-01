package com.agent.framework.perception

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect

object VisualGrounding {

    /**
     * Overlays Set-of-Mark (SoM) numbered bounding boxes onto a screenshot bitmap
     * corresponding to interactable elements parsed from the UI tree.
     */
    fun drawSoMMarkers(originalBitmap: Bitmap, elements: List<UiElementNode>): Bitmap {
        val mutableBitmap = originalBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(mutableBitmap)
        
        val boxPaint = Paint().apply {
            color = Color.RED
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }

        val textPaint = Paint().apply {
            color = Color.WHITE
            textSize = 28f
            isAntiAlias = true
        }

        val bgPaint = Paint().apply {
            color = Color.RED
            style = Paint.Style.FILL
        }

        elements.forEachIndexed { index, element ->
            val rect = element.bounds
            // Draw red bounding box
            canvas.drawRect(rect, boxPaint)

            // Draw label background badge for index number
            val label = "[${index + 1}]"
            val textWidth = textPaint.measureText(label)
            canvas.drawRect(
                rect.left.toFloat(),
                (rect.top - 36).coerceAtLeast(0).toFloat(),
                rect.left + textWidth + 12f,
                rect.top.toFloat(),
                bgPaint
            )

            // Draw index number
            canvas.drawText(
                label,
                rect.left.toFloat() + 6f,
                (rect.top - 10).coerceAtLeast(24).toFloat(),
                textPaint
            )
        }

        return mutableBitmap
    }
}

data class UiElementNode(
    val id: Int,
    val text: String,
    val bounds: Rect
)
