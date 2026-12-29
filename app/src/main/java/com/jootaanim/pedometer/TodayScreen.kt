package com.jootaanim.pedometer

import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

/**
 * 오늘 탭 — 권한 카드(필요할 때) · 원형 목표 링 카드 · 측정 상태 · 거리/칼로리/걷기 시간 카드.
 */
internal fun MainActivity.buildTodayScreen(): View {
    val scroll = ScrollView(this).apply {
        isFillViewport = true
        clipToPadding = false
        isVerticalScrollBarEnabled = false
        tag = "today_scroll"
    }
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20f), dp(4f), dp(20f), dp(18f))
        tag = "today_screen"
    }
    scroll.addView(col, FrameLayout.LayoutParams(MATCH, WRAP))

    if (needsActivityPermission()) {
        col.addView(buildPermissionCard(), matchWrap().apply { bottomMargin = dp(12f) })
    }

    val steps = store.todaySteps()
    val goal = store.goal
    val reached = PedometerMath.goalReached(steps, goal)

    // ── 원형 목표 링 카드 ──
    val ringCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        background = cardBackground(26f)
        setPadding(dp(16f), dp(16f), dp(16f), dp(18f))
        tag = "ring_card"
    }
    val ringSize = dp(236f)
    val ringBox = FrameLayout(this).apply {
        layoutParams = LinearLayout.LayoutParams(MATCH, ringSize)
    }
    val ring = GoalRingView(this).apply {
        fraction = PedometerMath.ringFraction(steps, goal)
        this.reached = reached
        tag = "goal_ring"
        layoutParams = FrameLayout.LayoutParams(ringSize, ringSize).apply { gravity = Gravity.CENTER }
    }
    ringView = ring
    ringBox.addView(ring)

    val center = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        layoutParams = FrameLayout.LayoutParams(MATCH, MATCH)
    }
    val stepsText = styledText(PedometerMath.formatNumber(steps), 40f, col(R.color.text_primary), bold = true).apply {
        gravity = Gravity.CENTER
        tag = "today_steps"
    }
    todayStepsView = stepsText
    center.addView(stepsText)
    center.addView(
        styledText(getString(R.string.unit_steps_label), 14f, col(R.color.text_secondary), medium = true).apply {
            gravity = Gravity.CENTER
            tag = "today_steps_unit"
        },
        LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = dp(4f) }
    )
    val percentChip = styledText(
        getString(R.string.goal_percent_label, PedometerMath.goalPercent(steps, goal)),
        13f, col(R.color.brand_deep), bold = true,
    ).apply {
        gravity = Gravity.CENTER
        setPadding(dp(12f), dp(5f), dp(12f), dp(5f))
        background = rounded(col(R.color.brand_soft), 13f)
        tag = "today_percent"
    }
    todayPercentView = percentChip
    center.addView(percentChip, LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = dp(12f) })
    ringBox.addView(center)
    ringCard.addView(ringBox)

    val summary = styledText(goalSummaryText(steps, goal), 15.5f, col(R.color.text_primary), medium = true).apply {
        gravity = Gravity.CENTER
        tag = "goal_summary"
    }
    goalSummaryView = summary
    ringCard.addView(summary, matchWrap().apply { topMargin = dp(10f) })

    val badge = styledText(getString(R.string.today_goal_badge), 13f, col(R.color.mint_deep), bold = true).apply {
        gravity = Gravity.CENTER
        setPadding(dp(14f), dp(7f), dp(14f), dp(7f))
        background = rounded(col(R.color.mint_soft), 14f)
        visibility = if (reached) View.VISIBLE else View.GONE
        tag = "goal_badge"
    }
    goalBadgeView = badge
    ringCard.addView(badge, LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = dp(10f) })
    col.addView(ringCard, matchWrap())

    // ── 측정 상태 칩 ──
    val status = styledText(sensorStatusText(), 12.5f, col(R.color.text_secondary), medium = true).apply {
        gravity = Gravity.CENTER
        setPadding(dp(14f), dp(8f), dp(14f), dp(8f))
        background = rounded(col(R.color.card), 14f, 1f, col(R.color.card_stroke))
        tag = "sensor_status"
    }
    sensorStatusView = status
    col.addView(status, LinearLayout.LayoutParams(WRAP, WRAP).apply {
        topMargin = dp(12f)
        leftMargin = dp(2f)
    })

    // ── 거리 · 칼로리 · 걷기 시간 ──
    val statsCard = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = cardBackground(22f)
        setPadding(dp(6f), dp(18f), dp(6f), dp(18f))
        tag = "stats_card"
    }
    val distanceText = String.format(Locale.US, "%.2f km", PedometerMath.distanceKm(steps, store.strideCm))
    val kcalText = getString(R.string.format_kcal, PedometerMath.caloriesKcal(steps, store.weightKg))
    val timeText = formatWalkingTime(PedometerMath.walkingMinutes(steps))
    statDistanceView = addStatCell(statsCard, "stat_distance", distanceText, getString(R.string.stat_distance))
    statCaloriesView = addStatCell(statsCard, "stat_calories", kcalText, getString(R.string.stat_calories))
    statTimeView = addStatCell(statsCard, "stat_time", timeText, getString(R.string.stat_walk_time))
    col.addView(statsCard, matchWrap().apply { topMargin = dp(12f) })

    // ── 안내 문구 ──
    col.addView(
        styledText(getString(R.string.notice_estimate), 12.5f, col(R.color.text_muted)).apply {
            setLineSpacing(dp(3f).toFloat(), 1f)
            tag = "today_notice"
        },
        matchWrap().apply { topMargin = dp(14f); leftMargin = dp(4f); rightMargin = dp(4f) }
    )
    return scroll
}

private fun MainActivity.buildPermissionCard(): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(22f)
        setPadding(dp(18f), dp(16f), dp(18f), dp(16f))
        tag = "permission_card"
    }
    card.addView(
        styledText(getString(R.string.permission_title), 16f, col(R.color.text_primary), bold = true).apply {
            tag = "permission_title"
        }
    )
    card.addView(
        styledText(getString(R.string.permission_desc), 13f, col(R.color.text_secondary)).apply {
            setLineSpacing(dp(3f).toFloat(), 1f)
            tag = "permission_desc"
        },
        matchWrap().apply { topMargin = dp(6f) }
    )
    val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    val grant = pillButton(
        text = getString(R.string.permission_grant),
        textColor = col(R.color.white),
        bg = col(R.color.brand),
        tag = "permission_grant",
        heightDp = 52f,
        radiusDp = 16f,
        sizeSp = 15f,
        hPadDp = 14f,
    )
    grant.setOnClickListener { requestActivityPermission() }
    row.addView(grant, LinearLayout.LayoutParams(0, dp(52f), 1f))
    val settingsBtn = pillButton(
        text = getString(R.string.permission_open_settings),
        textColor = col(R.color.text_primary),
        bg = col(R.color.fill),
        tag = "permission_settings",
        heightDp = 52f,
        radiusDp = 16f,
        sizeSp = 14f,
        hPadDp = 10f,
    )
    settingsBtn.setOnClickListener { openAppSettings() }
    row.addView(settingsBtn, LinearLayout.LayoutParams(0, dp(52f), 1f).apply { marginStart = dp(8f) })
    card.addView(row, matchWrap().apply { topMargin = dp(12f) })
    return card
}

private fun MainActivity.addStatCell(parent: LinearLayout, tag: String, value: String, label: String): TextView {
    val cell = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
        setPadding(dp(4f), 0, dp(4f), 0)
    }
    val valueView = styledText(value, 18f, col(R.color.text_primary), bold = true).apply {
        gravity = Gravity.CENTER
        maxLines = 1
        this.tag = tag
    }
    cell.addView(valueView)
    cell.addView(
        styledText(label, 12.5f, col(R.color.text_secondary)).apply {
            gravity = Gravity.CENTER
        },
        LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = dp(5f) }
    )
    parent.addView(cell)
    return valueView
}
