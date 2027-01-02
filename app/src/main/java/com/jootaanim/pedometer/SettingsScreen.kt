package com.jootaanim.pedometer

import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat

const val OPERATOR_NAME = "psdus"
const val CONTACT_EMAIL = "psdus0331@gmail.com"

/**
 * 설정 탭 — 앱 공유 · 측정 설정 · 목표/신체 · 화면(언어·테마) · 데이터(CSV) · 정보(문의·방침).
 * 가이드 16번 — 제목만 봐도 아는 항목(공유·다른 앱·CSV·개인정보처리방침 행)에는 회색 부제를 넣지 않는다.
 */
internal fun MainActivity.buildSettingsScreen(): View {
    val scroll = ScrollView(this).apply {
        isFillViewport = true
        clipToPadding = false
        isVerticalScrollBarEnabled = false
        tag = "settings_scroll"
    }
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20f), dp(4f), dp(20f), dp(18f))
        tag = "settings_screen"
    }
    scroll.addView(col, FrameLayout.LayoutParams(MATCH, WRAP))

    // ── 가이드 14번: 설정 제일 위(헤더 바로 아래 첫 카드) — 앱 공유하기 · 개발자의 다른 앱 보기
    col.addView(sectionTitle(R.string.section_share_more))
    val shareCard = sectionCard("settings_share_more_card")
    shareCard.addView(
        valueRow(
            title = getString(R.string.btn_share_app),
            value = "",
            tag = "btn_share_app",
            valueTag = "btn_share_app_value",
        ) { shareApp() }
    )
    shareCard.addView(divider())
    shareCard.addView(
        valueRow(
            title = getString(R.string.btn_dev_apps),
            value = "",
            tag = "btn_dev_apps",
            valueTag = "btn_dev_apps_value",
        ) { openDeveloperApps() }
    )
    col.addView(shareCard)

    // ── 측정: 포그라운드 알림 · 걸음 민감도
    col.addView(sectionTitle(R.string.settings_section_measure))
    val measureCard = sectionCard("measure_card")
    measureCard.addView(
        switchRow(
            title = getString(R.string.settings_foreground),
            desc = getString(R.string.settings_foreground_desc),
            checked = store.foregroundEnabled,
            tag = "switch_foreground",
        ) { on -> onForegroundToggled(on) }
    )
    measureCard.addView(divider())
    measureCard.addView(
        valueRow(
            title = getString(R.string.settings_sensitivity),
            value = sensitivityLabel(store.sensitivity),
            tag = "row_sensitivity",
            valueTag = "row_sensitivity_value",
        ) { showSensitivityDialog() }
    )
    col.addView(measureCard)

    // ── 목표 · 신체: 일일 목표 · 보폭 · 체중
    col.addView(sectionTitle(R.string.settings_section_goal))
    val goalCard = sectionCard("goal_card")
    goalCard.addView(
        valueRow(
            title = getString(R.string.settings_goal),
            value = getString(R.string.goal_option, PedometerMath.formatNumber(store.goal.toLong())),
            tag = "row_goal",
            valueTag = "row_goal_value",
        ) { showGoalDialog() }
    )
    goalCard.addView(divider())
    goalCard.addView(
        valueRow(
            title = getString(R.string.settings_stride),
            value = getString(R.string.stride_value, store.strideCm),
            tag = "row_stride",
            valueTag = "row_stride_value",
        ) { showStrideDialog() }
    )
    goalCard.addView(divider())
    goalCard.addView(
        valueRow(
            title = getString(R.string.settings_weight),
            value = getString(R.string.weight_value, store.weightKg),
            tag = "row_weight",
            valueTag = "row_weight_value",
        ) { showWeightDialog() }
    )
    col.addView(goalCard)

    // ── 화면: 언어 · 테마
    col.addView(sectionTitle(R.string.settings_section_display))
    val displayCard = sectionCard("display_card")
    displayCard.addView(
        valueRow(
            title = getString(R.string.settings_language),
            value = currentLanguageLabel(),
            tag = "row_language",
            valueTag = "row_language_value",
        ) { showLanguageDialog() }
    )
    displayCard.addView(divider())
    val themeLabel = when (store.theme) {
        StepStore.THEME_LIGHT -> getString(R.string.theme_light)
        StepStore.THEME_DARK -> getString(R.string.theme_dark)
        else -> getString(R.string.theme_system)
    }
    displayCard.addView(
        valueRow(
            title = getString(R.string.settings_theme),
            value = themeLabel,
            tag = "row_theme",
            valueTag = "row_theme_value",
        ) { showThemeDialog() }
    )
    col.addView(displayCard)

    // ── 데이터: CSV 내보내기 (무료 · 제목만 있는 단순 링크 행)
    col.addView(sectionTitle(R.string.settings_section_data))
    val dataCard = sectionCard("data_card")
    dataCard.addView(
        valueRow(
            title = getString(R.string.settings_csv_export),
            value = "",
            tag = "row_csv_export",
            valueTag = "row_csv_export_value",
        ) { exportCsv() }
    )
    col.addView(dataCard)

    // ── 정보: 문의하기 · 개인정보처리방침 · 버전
    col.addView(sectionTitle(R.string.settings_section_about))
    val aboutCard = sectionCard("about_card")
    aboutCard.addView(
        valueRow(
            title = getString(R.string.settings_contact),
            value = OPERATOR_NAME,
            tag = "row_contact",
            valueTag = "row_contact_value",
        ) { showContactDialog() }
    )
    aboutCard.addView(divider())
    aboutCard.addView(
        valueRow(
            title = getString(R.string.settings_privacy),
            value = "",
            tag = "row_privacy",
            valueTag = "row_privacy_value",
        ) { openPrivacyPolicy() }
    )
    aboutCard.addView(divider())
    aboutCard.addView(
        valueRow(
            title = getString(R.string.settings_version),
            value = getString(R.string.app_version_label),
            tag = "row_version",
            valueTag = "row_version_value",
            clickable = false,
        ) { }
    )
    col.addView(aboutCard)

    // ── 고지 문구
    col.addView(
        styledText(getString(R.string.settings_local_only), 12.5f, col(R.color.text_secondary)).apply {
            setLineSpacing(dp(3f).toFloat(), 1f)
            tag = "notice_local_only"
        },
        LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(14f); leftMargin = dp(4f); rightMargin = dp(4f) }
    )
    col.addView(
        styledText(getString(R.string.settings_admob_notice), 12.5f, col(R.color.text_muted)).apply {
            setLineSpacing(dp(3f).toFloat(), 1f)
            tag = "notice_admob"
        },
        LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(8f); leftMargin = dp(4f); rightMargin = dp(4f) }
    )
    return scroll
}

private fun MainActivity.sensitivityLabel(value: String): String = when (value) {
    StepStore.SENS_LOW -> getString(R.string.sensitivity_low_short)
    StepStore.SENS_HIGH -> getString(R.string.sensitivity_high_short)
    else -> getString(R.string.sensitivity_normal_short)
}

internal fun MainActivity.sectionTitle(res: Int): TextView =
    styledText(getString(res), 13f, col(R.color.text_secondary), bold = true).apply {
        layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply {
            topMargin = dp(14f)
            bottomMargin = dp(8f)
            leftMargin = dp(4f)
        }
    }

// ───────────────────────── 공통 위젯 ─────────────────────────

internal fun MainActivity.sectionCard(tag: String): LinearLayout =
    LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = cardBackground(22f)
        this.tag = tag
    }

internal fun MainActivity.divider(): View = View(this).apply {
    setBackgroundColor(col(R.color.divider))
    layoutParams = LinearLayout.LayoutParams(MATCH, dp(1f)).apply {
        leftMargin = dp(16f)
        rightMargin = dp(16f)
    }
}

internal fun MainActivity.valueRow(
    title: String,
    value: String,
    tag: String,
    valueTag: String,
    clickable: Boolean = true,
    onClick: () -> Unit,
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(16f), dp(15f), dp(16f), dp(15f))
        this.tag = tag
        if (clickable) {
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
    }
    row.addView(
        styledText(title, 15.5f, col(R.color.text_primary), medium = true).apply {
            layoutParams = LinearLayout.LayoutParams(0, WRAP, 1f)
        }
    )
    row.addView(
        styledText(value, 14f, col(R.color.text_secondary)).apply {
            this.tag = valueTag
        }
    )
    if (clickable) {
        row.addView(
            styledText("›", 19f, col(R.color.text_faint), bold = true),
            LinearLayout.LayoutParams(WRAP, WRAP).apply { leftMargin = dp(6f) }
        )
    }
    return row
}

internal fun MainActivity.switchRow(
    title: String,
    desc: String,
    checked: Boolean,
    tag: String,
    onChanged: (Boolean) -> Unit,
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(16f), dp(13f), dp(12f), dp(13f))
        this.tag = tag + "_row"
    }
    val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    texts.addView(
        styledText(title, 15.5f, col(R.color.text_primary), medium = true).apply {
            this.tag = tag + "_title"
        }
    )
    texts.addView(
        styledText(desc, 12.5f, col(R.color.text_secondary)).apply {
            this.tag = tag + "_desc"
        },
        LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(3f) }
    )
    row.addView(texts, LinearLayout.LayoutParams(0, WRAP, 1f))

    val sw = SwitchCompat(this).apply {
        isChecked = checked
        this.tag = tag
        setOnCheckedChangeListener { _, isChecked -> onChanged(isChecked) }
    }
    row.addView(sw, LinearLayout.LayoutParams(WRAP, WRAP).apply { marginStart = dp(10f) })
    return row
}

/** 설정의 ‘문의하기 · 앱 정보’ 행에서 여는 문의하기 · 앱 정보 내용. */
internal fun MainActivity.buildContactDialogView(): View {
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(24f), dp(20f), dp(24f), dp(4f))
        tag = "contact_content"
    }
    col.addView(styledText(getString(R.string.contact_title), 19f, col(R.color.text_primary), bold = true))
    col.addView(
        styledText(
            getString(R.string.app_name) + " · " + getString(R.string.app_version_label),
            13f, col(R.color.text_secondary)
        ),
        LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(4f) }
    )

    col.addView(
        styledText(getString(R.string.contact_operator_label), 12f, col(R.color.text_muted), medium = true),
        LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(16f) }
    )
    col.addView(
        styledText(OPERATOR_NAME, 16f, col(R.color.text_primary), bold = true).apply {
            tag = "contact_operator"
        },
        LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(3f) }
    )

    col.addView(
        styledText(getString(R.string.contact_email_label), 12f, col(R.color.text_muted), medium = true),
        LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(12f) }
    )
    col.addView(
        styledText(CONTACT_EMAIL, 16f, col(R.color.text_primary), bold = true).apply {
            tag = "contact_email"
        },
        LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(3f) }
    )

    val btnRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val mailBtn = TextView(this).apply {
        text = getString(R.string.contact_mail)
        gravity = Gravity.CENTER
        setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13.5f)
        setTextColor(col(R.color.brand_deep))
        typeface = boldTypeface()
        includeFontPadding = false
        isClickable = true
        isFocusable = true
        background = rippleBg(col(R.color.brand_soft), 12f)
        tag = "contact_mail"
        setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + CONTACT_EMAIL))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
            } catch (_: Throwable) {
                toast(getString(R.string.toast_open_failed))
            }
        }
    }
    val copyBtn = TextView(this).apply {
        text = getString(R.string.contact_copy_email)
        gravity = Gravity.CENTER
        setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13.5f)
        setTextColor(col(R.color.text_secondary))
        typeface = boldTypeface()
        includeFontPadding = false
        isClickable = true
        isFocusable = true
        background = rippleBg(col(R.color.fill), 12f)
        tag = "contact_copy"
        setOnClickListener { copyToClipboard(CONTACT_EMAIL) }
    }
    btnRow.addView(mailBtn, LinearLayout.LayoutParams(0, dp(40f), 1f))
    btnRow.addView(copyBtn, LinearLayout.LayoutParams(0, dp(40f), 1f).apply { marginStart = dp(8f) })
    col.addView(btnRow, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(10f) })

    val d = View(this).apply {
        setBackgroundColor(col(R.color.divider))
    }
    col.addView(d, LinearLayout.LayoutParams(MATCH, dp(1f)).apply { topMargin = dp(14f) })

    val pageLink = linkRow(getString(R.string.contact_page), "contact_page") { openContactPage() }
    col.addView(pageLink)
    val privacyLink = linkRow(getString(R.string.privacy_policy), "contact_privacy") { openPrivacyPolicy() }
    col.addView(privacyLink)
    return col
}

private fun MainActivity.linkRow(label: String, tag: String, onClick: () -> Unit): TextView =
    TextView(this).apply {
        text = label
        gravity = Gravity.CENTER_VERTICAL
        setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15f)
        setTextColor(col(R.color.brand_deep))
        typeface = boldTypeface()
        includeFontPadding = false
        isClickable = true
        isFocusable = true
        background = rippleBg(0x00000000, 12f)
        setPadding(dp(4f), dp(13f), dp(4f), dp(13f))
        this.tag = tag
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(MATCH, WRAP)
    }
