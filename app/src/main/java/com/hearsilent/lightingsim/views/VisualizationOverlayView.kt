package com.hearsilent.lightingsim.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class VisualizationOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var intensity: Float = 1.5f
        set(value) {
            field = value
            invalidate()
        }

    var disperse: Float = 0.5f
        set(value) {
            field = value
            invalidate()
        }

    var beamRotation: Float = 0f
        set(value) {
            field = value
            invalidate()
        }

    var radius: Float = 30f
        set(value) {
            field = value
            invalidate()
        }

    private val radarLinePaint = Paint().apply {
        color = 0x0DFFFFFF.toInt() // white with 0.05 alpha
        style = Paint.Style.STROKE
        strokeWidth = 1f
        isAntiAlias = true
    }

    private val radarRadialPaint = Paint().apply {
        color = 0x08FFFFFF.toInt() // white with 0.03 alpha
        style = Paint.Style.STROKE
        strokeWidth = 1f
        isAntiAlias = true
    }

    private val beamLinePaint = Paint().apply {
        color = 0x80FFEB3B.toInt() // yellow with 0.5 alpha
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
        isAntiAlias = true
        pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
    }

    private val haloLinePaint = Paint().apply {
        color = 0x80FFFFFF.toInt() // white with 0.5 alpha
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
        isAntiAlias = true
        pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()

        // Light source position at bottom (Canvas Y increases downward)
        val centerX = viewWidth * 0.5f
        val centerY = viewHeight * 0.9f

        // Draw background radar - concentric circles centered at light source
        // Radius extends from light source to top edge
        val maxRadius = centerY // Distance from light source to top
        var r = maxRadius / 10f
        while (r <= maxRadius) {
            canvas.drawCircle(centerX, centerY, r, radarLinePaint)
            r += maxRadius / 10f
        }

        // Draw radial grid lines extending upward from light source
        for (i in 0 until 12) {
            val angle = i * (Math.PI / 6).toFloat()
            // Lines extend upward (negative Y direction)
            val endX = centerX + cos(angle) * maxRadius
            val endY = centerY - sin(angle) * maxRadius
            canvas.drawLine(centerX, centerY, endX, endY, radarRadialPaint)
        }

        // Draw beam boundary lines
        drawBeamBoundaries(canvas, centerX, centerY, viewWidth, viewHeight)
    }

    private fun drawBeamBoundaries(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        viewWidth: Float,
        viewHeight: Float
    ) {
        // beamLength should extend from light source to top edge
        val beamLength = centerY // Distance from light source at bottom to top edge
        val baseAngle = (Math.PI / 2.0).toFloat()
        val angle = baseAngle + beamRotation

        // Direction vectors (negate Y because Canvas Y increases downward, but we want beam pointing up)
        val dirX = cos(angle)
        val dirY = -sin(angle) // Negate to point upward
        val perpX = -dirY
        val perpY = dirX

        val spreadFactor = 2.0f * disperse
        val outerSpreadFactor = spreadFactor * 4.0f

        // Draw main beam boundaries
        drawBeamEdges(
            canvas,
            centerX,
            centerY,
            dirX,
            dirY,
            perpX,
            perpY,
            beamLength,
            spreadFactor,
            beamLinePaint
        )

        // Draw halo boundaries
        drawBeamEdges(
            canvas,
            centerX,
            centerY,
            dirX,
            dirY,
            perpX,
            perpY,
            beamLength,
            outerSpreadFactor,
            haloLinePaint
        )
    }

    private fun drawBeamEdges(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        dirX: Float,
        dirY: Float,
        perpX: Float,
        perpY: Float,
        beamLength: Float,
        spread: Float,
        paint: Paint
    ) {
        val steps = 100
        val leftPath = Path()
        val rightPath = Path()

        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val dist = t * beamLength

            // Smoothstep(0.0, 0.2, t)
            val tMapped = t / 0.2f
            val clampedT = min(1f, tMapped.coerceAtLeast(0f))
            val startSmoothing = clampedT * clampedT * (3f - 2f * clampedT)

            val currentWidth = radius + dist * spread * startSmoothing

            val pointOnAxisX = centerX + dirX * dist
            val pointOnAxisY = centerY + dirY * dist

            val leftX = pointOnAxisX + perpX * currentWidth
            val leftY = pointOnAxisY + perpY * currentWidth
            val rightX = pointOnAxisX - perpX * currentWidth
            val rightY = pointOnAxisY - perpY * currentWidth

            if (i == 0) {
                leftPath.moveTo(leftX, leftY)
                rightPath.moveTo(rightX, rightY)
            } else {
                leftPath.lineTo(leftX, leftY)
                rightPath.lineTo(rightX, rightY)
            }
        }

        canvas.drawPath(leftPath, paint)
        canvas.drawPath(rightPath, paint)
    }
}
