package com.jootaanim.pedometer

import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import java.time.LocalDate
import java.util.Locale

/** 기간(일별·주별·월별)에 따른 그래프 막대·요약 값. */
internal data class HistoryData(
    val bars: List<HistoryChartView.Bar>,
    val total: Long,
    val average: Long,
    val best: Long,
    val titleRes: Int,
)

internal fun buildHistoryData(
    period: Int,
    days: Map<String, Long>,
    today: LocalDate,
    locale: Locale,
    goal: Int,
): HistoryData {
    return when (period) {
        MainActivity.PERIOD_WEEK -> {
            val buckets = PedometerMath.weeklyBuckets(days, today, 8)
            val bars = buckets.mapIndexed { i, b -> HistoryChartView.Bar(b.label, b.steps, i == buckets.lastIndex) }
            HistoryData(bars, buckets.sumOf { it.steps }, buckets.sumOf { it.steps } / 8, buckets.maxOf { it.steps }, R.string.history_title_weekly)
        }
        MainActivity.PERIOD_MONTH -> {
            val buckets = PedometerMath.monthlyBuckets(days, today, 6, locale)
            val bars = buckets.mapIndexed { i, b -> HistoryChartView.Bar(b.label, b.steps, i == buckets.lastIndex) }
            HistoryData(bars, buckets.sumOf { it.steps }, buckets.sumOf { it.steps } / 6, buckets.maxOf { it.steps }, R.string.history_title_monthly)
        }
        else -> {
            val points = PedometerMath.lastDays(days, today, 7)
            val bars = points.map { p -> HistoryChartView.Bar(PedometerMath.dayLabel(p.date, locale), p.steps, p.date == today) }
            val total = points.sumOf { it.steps }
            HistoryData(bars, total, total / 7, points.maxOf { it.steps }, R.string.history_title_daily)
        }
    }
}

/**
 * 기록 탭 — 일별/주별/월별 막대 그래프 · 기간 요약(합계·평균·최고) · 일일 목표 설정 · 목표 달성 배지.
 */
internal fun MainActivity.buildHistoryScreen(): View {
    val scroll = ScrollView(this).apply {
        isFillViewport = true
        clipToPadding = false
        isVerticalScrollBarEnabled = false
        tag = "history_scroll"
    }
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20f), dp(4f), dp(20f), dp(18f))
        tag = "history_screen"
    }
    scroll.addView(col, FrameLayout.LayoutParams(MATCH, WRAP))

    val days = store.allDays()
    val today = LocalDate.now()
    val goal = store.goal
    val locale = resources.configuration.locales.get(0) ?: Locale.getDefault()

    // ── 기간 선택 (일별 · 주별 · 월별) ──
    val seg = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = rounded(col(R.color.fill), 16f)
        setPadding(dp(4f), dp(4f), dp(4f), dp(4f))
        tag = "period_tabs"
    }
    val periodLabels = listOf(
        R.string.period_day to "period_day",
        R.string.period_week to "period_week",
        R.string.period_month to "period_month",
    )
    for ((i, entry) in periodLabels.withIndex()) {
        val selected = historyPeriod == i
        val tv = styledText(getString(entry.first), 14f, col(if (selected) R.color.brand_deep else R.color.text_secondary), bold = true).apply {
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            background = if (selected) rounded(col(R.color.card), 13f) else rounded(0x00000000, 13f)
            tag = entry.second
            layoutParams = LinearLayout.LayoutParams(0, dp(42f), 1f)
            setOnClickListener { selectHistoryPeriod(i) }
        }
        seg.addView(tv)
    }
    col.addView(seg, matchWrap().apply { topMargin = dp(4f) })

    val data = buildHistoryData(historyPeriod, days, today, locale, goal)

    // ── 요약 카드 (합계 · 평균 · 최고) ──
    col.addView(sectionTitle(data.titleRes))
    val summaryCard = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = cardBackground(22f)
        setPadding(dp(6f), dp(18f), dp(6f), dp(18f))
        tag = "history_summary_card"
    }
    addSummaryCell(summaryCard, "hist_total", PedometerMath.formatNumber(data.total), getString(R.string.sum_total))
    addSummaryCell(summaryCard, "hist_average", PedometerMath.formatNumber(data.average), getString(R.string.sum_average))
    addSummaryCell(summaryCard, "hist_best", PedometerMath.formatNumber(data.best), getString(R.string.sum_best))
    col.addView(summaryCard, matchWrap())

    // ── 막대 그래프 카드 ──
    val chartCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(22f)
        setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
        tag = "chart_card"
    }
    val chart = HistoryChartView(this).apply {
        bars = data.bars
        goalLine = goal.toLong()
        layoutParams = LinearLayout.LayoutParams(MATCH, dp(230f))
        tag = "history_chart"
    }
    chartCard.addView(chart)
    chartCard.addView(
        styledText(getString(R.string.chart_goal_line, PedometerMath.formatNumber(goal.toLong())), 11.5f, col(R.color.text_muted)).apply {
            tag = "chart_goal_legend"
        },
        matchWrap().apply { topMargin = dp(6f); leftMargin = dp(4f) }
    )
    col.addView(chartCard, matchWrap().apply { topMargin = dp(10f) })

    // ── 목표 달성 배지 카드 ──
    col.addView(sectionTitle(R.string.badges_title))
    val badgeCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(22f)
        tag = "badges_card"
    }

    // 일일 목표 설정 줄
    val goalRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(16f), dp(13f), dp(16f), dp(13f))
        tag = "history_goal_row"
    }
    goalRow.addView(
        styledText(getString(R.string.goal_label), 15.5f, col(R.color.text_primary), medium = true).apply {
            layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
        }
    )
    goalRow.addView(
        styledText(getString(R.string.goal_option, PedometerMath.formatNumber(goal.toLong())), 14f, col(R.color.text_secondary)).apply {
            tag = "history_goal_value"
        }
    )
    val changeBtn = pillButton(
        text = getString(R.string.goal_change),
        textColor = col(R.color.brand_deep),
        bg = col(R.color.brand_soft),
        tag = "goal_change_btn",
        heightDp = 34f,
        radiusDp = 11f,
        sizeSp = 12.5f,
        hPadDp = 12f,
    ).apply {
        minimumHeight = dp(34f)
        layoutParams = LinearLayout.LayoutParams(WRAP, dp(34f)).apply { marginStart = dp(10f) }
        setOnClickListener { showGoalDialog() }
    }
    goalRow.addView(changeBtn)
    badgeCard.addView(goalRow)
    badgeCard.addView(
        View(this).apply {
            setBackgroundColor(col(R.color.divider))
            layoutParams = LinearLayout.LayoutParams(MATCH, dp(1f)).apply {
                leftMargin = dp(16f)
                rightMargin = dp(16f)
            }
        }
    )

    // 총 달성 일수 · 연속 달성
    val achieved = PedometerMath.achievedDays(days, goal)
    val streak = PedometerMath.currentStreak(days, goal, today)
    badgeCard.addView(
        styledText(getString(R.string.badges_summary, achieved, streak), 14f, col(R.color.text_primary), medium = true).apply {
            setPadding(dp(16f), dp(13f), dp(16f), dp(4f))
            tag = "badges_summary"
        },
        matchWrap()
    )

    val flow = FlowLayout(this, 8f, 8f).apply {
        setPadding(dp(16f), dp(8f), dp(16f), dp(16f))
        tag = "badges_flow"
    }
    for (badge in PedometerMath.badges(days, goal, today)) {
        val chip = styledText(
            getString(badge.titleRes),
            12.5f,
            col(if (badge.earned) R.color.brand_deep else R.color.text_muted),
            bold = badge.earned,
        ).apply {
            setPadding(dp(12f), dp(7f), dp(12f), dp(7f))
            background = rounded(col(if (badge.earned) R.color.brand_soft else R.color.fill), 14f)
            tag = "badge_${badge.id}"
        }
        flow.addView(chip)
    }
    badgeCard.addView(flow)
    col.addView(badgeCard, matchWrap())
    return scroll
}

private fun MainActivity.addSummaryCell(parent: LinearLayout, tag: String, value: String, label: String) {
    val cell = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
        setPadding(dp(4f), 0, dp(4f), 0)
    }
    cell.addView(
        styledText(value, 18f, col(R.color.text_primary), bold = true).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            this.tag = tag
        }
    )
    cell.addView(
        styledText(label, 12.5f, col(R.color.text_secondary)).apply { gravity = Gravity.CENTER },
        LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = dp(5f) }
    )
    parent.addView(cell)
}
