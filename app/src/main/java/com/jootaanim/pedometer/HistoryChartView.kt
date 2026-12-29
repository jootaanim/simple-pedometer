package com.jootaanim.pedometer

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

/**
 * 일별·주별·월별 걸음 수 막대 그래프.
 * - 막대: 현재 기간(오늘/이번 주/이번 달)은 진한 브랜드 색, 목표를 넘긴 기간은 진한 색, 나머지는 연한 색.
 * - 점선: 일일 목표(주별·월별은 같은 높이 기준선).
 * - 현재 기간 막대 위에는 실제 숫자를 적는다.
 */
class HistoryChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    data class Bar(val label: String, val value: Long, val highlight: Boolean)

    var bars: List<Bar> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    var goalLine: Long = 0L
        set(value) {
            field = value
            invalidate()
        }

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = context.sp(11f)
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = context.sp(11.5f)
        typeface = context.boldTypeface()
    }
    private val goalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = context.dpf(1.2f)
        pathEffect = DashPathEffect(floatArrayOf(context.dpf(6f), context.dpf(5f)), 0f)
    }
    private val rect = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (bars.isEmpty()) return
        val w = width.toFloat()
        val h = height.toFloat()
        val padH = context.dpf(6f)
        val top = context.dpf(22f)
        val bottom = h - context.dpf(24f)
        val chartH = bottom - top
        if (chartH <= 0f) return

        val maxBar = bars.maxOf { it.value }
        val scaleMax = max(max(maxBar, goalLine), 1L).toFloat()

        // 목표 점선
        if (goalLine > 0) {
            val gy = bottom - chartH * (goalLine.toFloat() / scaleMax)
            goalPaint.color = context.col(R.color.brand_border)
            canvas.drawLine(padH, gy, w - padH, gy, goalPaint)
        }

        val left = padH
        val usable = w - padH * 2f
        val slot = usable / bars.size
        val barW = (slot * 0.54f).coerceAtLeast(context.dpf(6f))
        val radius = barW * 0.32f
        val minBarH = context.dpf(4f)

        for ((i, bar) in bars.withIndex()) {
            val cx = left + slot * i + slot / 2f
            val ratio = bar.value / scaleMax
            val bh = if (bar.value > 0L) max(chartH * ratio, minBarH) else minBarH
            rect.set(cx - barW / 2f, bottom - bh, cx + barW / 2f, bottom)
            barPaint.color = when {
                bar.highlight -> context.col(R.color.brand)
                goalLine > 0 && bar.value >= goalLine -> context.col(R.color.brand_deep)
                bar.value > 0L -> context.col(R.color.brand_border)
                else -> context.col(R.color.brand_track)
            }
            canvas.drawRoundRect(rect, radius, radius, barPaint)

            if (bar.highlight) {
                valuePaint.color = context.col(R.color.brand_deep)
                val text = PedometerMath.formatNumber(bar.value)
                canvas.drawText(text, cx, bottom - bh - context.dpf(6f), valuePaint)
            }

            labelPaint.color = if (bar.highlight) context.col(R.color.text_primary) else context.col(R.color.text_secondary)
            canvas.drawText(bar.label, cx, h - context.dpf(6f), labelPaint)
        }
    }
}
