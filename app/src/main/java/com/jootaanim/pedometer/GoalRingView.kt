package com.jootaanim.pedometer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

/**
 * 오늘의 목표 달성 원형 링 — 트랙 원 위에 달성률만큼 진행 호를 그린다.
 * 달성하면 진행 호 색이 민트(초록)로 바뀐다. 숫자와 문구는 가운데 겹쳐 놓은 TextView 가 그린다.
 */
class GoalRingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var fraction: Float = 0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    var reached: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val rect = RectF()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = MeasureSpec.getSize(heightMeasureSpec)
        val size = if (w > 0 && h > 0) min(w, h) else context.dp(236f)
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        if (size <= 0f) return
        val stroke = size * 0.085f
        val inset = stroke / 2f + size * 0.035f
        val left = (width - size) / 2f + inset
        val top = (height - size) / 2f + inset
        rect.set(left, top, left + size - inset * 2f, top + size - inset * 2f)

        trackPaint.strokeWidth = stroke
        trackPaint.color = context.col(R.color.brand_track)
        canvas.drawArc(rect, -90f, 360f, false, trackPaint)

        if (fraction <= 0f) return
        val color = if (reached) context.col(R.color.mint) else context.col(R.color.brand)
        // 부드러운 외곽 광택(같은 호를 살짝 넓고 옅게)
        glowPaint.strokeWidth = stroke + size * 0.03f
        glowPaint.color = (color and 0x00FFFFFF) or (0x22 shl 24)
        canvas.drawArc(rect, -90f, 360f * fraction, false, glowPaint)

        progressPaint.strokeWidth = stroke
        progressPaint.color = color
        canvas.drawArc(rect, -90f, 360f * fraction, false, progressPaint)
    }
}
