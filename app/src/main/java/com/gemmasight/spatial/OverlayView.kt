package com.gemmasight.spatial

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetectorResult

/**
 * OverlayView draws bounding boxes and labels for detected objects.
 * Updated to support high-quality labels from Gemini Nano v2.
 */
class OverlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private var results: ObjectDetectorResult? = null
    private var boxPaint = Paint()
    private var textPaint = Paint()
    
    private var imageWidth: Int = 640
    private var imageHeight: Int = 480
    
    // Optional refined labels from Gemini
    private var refinedLabels: Map<Int, String> = emptyMap()

    init {
        initPaints()
    }

    private fun initPaints() {
        boxPaint.color = Color.GREEN
        boxPaint.strokeWidth = 6f
        boxPaint.style = Paint.Style.STROKE

        textPaint.color = Color.WHITE
        textPaint.textSize = 38f
        textPaint.style = Paint.Style.FILL
        textPaint.setShadowLayer(5f, 2f, 2f, Color.BLACK)
    }

    fun updateResults(
        detectionResults: ObjectDetectorResult?,
        width: Int,
        height: Int,
        newRefinedLabels: Map<Int, String> = emptyMap()
    ) {
        results = detectionResults
        imageWidth = width
        imageHeight = height
        refinedLabels = newRefinedLabels
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val scaleX = width.toFloat() / imageWidth
        val scaleY = height.toFloat() / imageHeight

        results?.detections()?.forEachIndexed { index, detection ->
            val boundingBox = detection.boundingBox()
            
            val left = boundingBox.left * scaleX
            val top = boundingBox.top * scaleY
            val right = boundingBox.right * scaleX
            val bottom = boundingBox.bottom * scaleY

            canvas.drawRect(left, top, right, bottom, boxPaint)

            // Use Gemini refined label if available for this index
            val label = refinedLabels[index] ?: detection.categories().firstOrNull()?.categoryName() ?: "Unknown"
            val score = detection.categories().firstOrNull()?.score() ?: 0f
            val text = "$label ${(score * 100).toInt()}%"
            
            canvas.drawText(text, left, top - 10f, textPaint)
        }
    }
}
