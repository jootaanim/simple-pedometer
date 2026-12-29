package com.jootaanim.pedometer

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

class MainActivity : AppCompatActivity() {

    internal lateinit var store: StepStore
    internal var tab: Int = TAB_TODAY
    internal var historyPeriod: Int = PERIOD_DAY

    internal lateinit var root: LinearLayout
    internal lateinit var pageHost: FrameLayout
    internal lateinit var bannerSlot: FrameLayout
    internal lateinit var bannerAdContainer: FrameLayout
    internal lateinit var tabBar: LinearLayout
    internal val tabViews = ArrayList<TextView>()
    internal var bannerAdView: AdView? = null
    internal var bannerLoaded: Boolean = false

    // 인앱 결제: 광고 제거 (remove_ads, 1회성 영구)
    internal lateinit var billing: BillingManager
    internal var adsRemoved = false
    internal var removeAdsCard: LinearLayout? = null
    internal var removeAdsBadge: TextView? = null
    internal var removeAdsSub: TextView? = null
    internal var removeAdsPriceBtn: TextView? = null
    internal var removeAdsRestoreBtn: TextView? = null
    internal var removeAdsPlayNote: TextView? = null
    internal var removeAdsStatus: TextView? = null

    // 걸음 센서
    internal var sensor: PedometerSensor? = null
    internal var sensorStatusOverrideForTest: PedometerSensor.Mode? = null
    internal var renderedDayKey: String = ""

    // 오늘 화면 참조(걸음이 늘 때 부분 갱신용)
    internal var todayStepsView: TextView? = null
    internal var todayPercentView: TextView? = null
    internal var ringView: GoalRingView? = null
    internal var goalSummaryView: TextView? = null
    internal var goalBadgeView: TextView? = null
    internal var statDistanceView: TextView? = null
    internal var statCaloriesView: TextView? = null
    internal var statTimeView: TextView? = null
    internal var sensorStatusView: TextView? = null

    private val activityPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            onActivityPermissionResult(granted)
        }

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
            // 알림 권한을 거부해도 측정은 계속되고, 알림만 표시되지 않는다.
        }

    override fun attachBaseContext(newBase: Context) {
        val wrapped = wrapLanguage(newBase)
        AppCompatDelegate.setDefaultNightMode(themeMode(StepStore(newBase).theme))
        super.attachBaseContext(wrapped)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = StepStore(this)
        adsRemoved = AdFreeStore.isAdFree(this)
        billing = BillingManager(this, object : BillingManager.Listener {
            override fun onBillingStateChanged(state: BillingManager.State) {
                this@MainActivity.onBillingStateChanged(state)
            }
        })
        savedInstanceState?.let { st ->
            tab = st.getInt("tab", TAB_TODAY).coerceIn(0, TAB_SETTINGS)
            historyPeriod = st.getInt("historyPeriod", PERIOD_DAY).coerceIn(0, PERIOD_MONTH)
        }
        renderedDayKey = StepStore.dateKey(System.currentTimeMillis())

        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(buildRoot())
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            root.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isNight()
            isAppearanceLightNavigationBars = !isNight()
        }
        startMeasuring()
        render()
        setupBanner()
        if (billingEnabled()) billing.start()
        if (store.foregroundEnabled && !isTestEnvironment()) PedometerService.start(this)
    }

    /** 스토어용 빌드는 true, 광고 없는 개인용 빌드는 false로 두어 결제 UI를 분리한다. */
    internal fun billingEnabled(): Boolean = resources.getBoolean(R.bool.billing_enabled)

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("tab", tab)
        outState.putInt("historyPeriod", historyPeriod)
    }

    override fun onResume() {
        super.onResume()
        if (!adsRemoved && bannerLoaded) bannerAdView?.resume()
        // 앱으로 돌아올 때마다 Play 구매 내역을 다시 확인해 기기 변경·재설치 구매를 자동 복원한다.
        if (::billing.isInitialized && billingEnabled()) billing.onResume()
        // 날짜가 바뀌었으면(자정 리셋) 화면을 다시 그린다.
        val todayKey = StepStore.dateKey(System.currentTimeMillis())
        if (todayKey != renderedDayKey) {
            renderedDayKey = todayKey
            if (::pageHost.isInitialized) render()
        }
        // 설정에서 권한을 허용하고 돌아온 경우 센서를 시작한다.
        if (!isTestEnvironment() && !needsActivityPermission() && sensor == null) {
            startMeasuring()
            if (::pageHost.isInitialized) updateSensorStatusChip()
        }
        if (store.foregroundEnabled && !isTestEnvironment()) PedometerService.start(this)
        if (::pageHost.isInitialized && tab == TAB_TODAY) updateTodayViews()
    }

    override fun onPause() {
        bannerAdView?.pause()
        sensor?.stop()
        super.onPause()
    }

    override fun onDestroy() {
        sensor?.stop()
        sensor = null
        bannerAdView?.destroy()
        bannerAdView = null
        if (::billing.isInitialized) billing.destroy()
        super.onDestroy()
    }

    // ───────────────────────── 탭 · 공통 화면 ─────────────────────────

    internal fun selectTab(index: Int) {
        if (tab == index) return
        tab = index
        render()
    }

    internal fun selectHistoryPeriod(period: Int) {
        if (historyPeriod == period) return
        historyPeriod = period
        render()
    }

    internal fun render() {
        if (!::pageHost.isInitialized) return
        pageHost.removeAllViews()
        removeAdsCard = null
        removeAdsBadge = null
        removeAdsSub = null
        removeAdsPriceBtn = null
        removeAdsRestoreBtn = null
        removeAdsPlayNote = null
        removeAdsStatus = null
        todayStepsView = null
        todayPercentView = null
        ringView = null
        goalSummaryView = null
        goalBadgeView = null
        statDistanceView = null
        statCaloriesView = null
        statTimeView = null
        sensorStatusView = null
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            tag = "page_column"
        }
        page.addView(buildHeader(), LinearLayout.LayoutParams(MATCH, WRAP))
        val body: View = when (tab) {
            TAB_TODAY -> buildTodayScreen()
            TAB_HISTORY -> buildHistoryScreen()
            else -> buildSettingsScreen()
        }
        page.addView(body, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })
        pageHost.addView(page, FrameLayout.LayoutParams(MATCH, MATCH))
        updateTabBar()
        renderedDayKey = StepStore.dateKey(System.currentTimeMillis())
    }

    private fun buildHeader(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(22f), dp(14f), dp(18f), dp(8f))
            tag = "header_row"
        }
        val titles = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        titles.addView(
            styledText(getString(R.string.app_name), 22f, col(R.color.text_primary), bold = true).apply {
                tag = "header_title"
            }
        )
        titles.addView(
            styledText(getString(R.string.header_tagline), 13f, col(R.color.text_secondary)).apply {
                tag = "header_tagline"
            },
            LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(4f) }
        )
        row.addView(titles, LinearLayout.LayoutParams(0, WRAP, 1f))

        val info = TextView(this).apply {
            text = "i"
            gravity = Gravity.CENTER
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 17f)
            setTextColor(col(R.color.brand_deep))
            typeface = boldTypeface()
            includeFontPadding = false
            contentDescription = getString(R.string.header_info_desc)
            background = rippleBg(col(R.color.brand_soft), 18f)
            isClickable = true
            isFocusable = true
            tag = "header_info"
            layoutParams = LinearLayout.LayoutParams(dp(36f), dp(36f))
            setOnClickListener { showContactDialog() }
        }
        row.addView(info)
        return row
    }

    private fun updateTabBar() {
        for ((i, v) in tabViews.withIndex()) {
            val selected = i == tab
            v.setTextColor(col(if (selected) R.color.brand_deep else R.color.text_secondary))
            v.background = rounded(col(if (selected) R.color.brand_soft else R.color.card), 15f)
        }
    }

    // ───────────────────────── 걸음 센서 · 권한 ─────────────────────────

    internal fun needsActivityPermission(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED

    internal fun requestActivityPermission() {
        try {
            activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        } catch (_: Throwable) {
            toast(getString(R.string.permission_denied_toast))
        }
    }

    internal fun onActivityPermissionResult(granted: Boolean) {
        if (granted) {
            startMeasuring()
            if (::pageHost.isInitialized) render()
            toast(getString(R.string.permission_granted_toast))
        } else {
            toast(getString(R.string.permission_denied_toast))
        }
    }

    internal fun startMeasuring() {
        if (isTestEnvironment()) return
        if (needsActivityPermission()) return
        if (sensor != null) return
        val s = PedometerSensor(this, store) { today -> onStepsChanged(today) }
        sensor = s
        s.start()
        updateSensorStatusChip()
    }

    internal fun onStepsChanged(today: Long) {
        if (::pageHost.isInitialized && tab == TAB_TODAY) updateTodayViews()
        PedometerWidgetProvider.updateAll(this)
    }

    internal fun currentSensorMode(): PedometerSensor.Mode =
        sensorStatusOverrideForTest ?: sensor?.mode ?: PedometerSensor.Mode.UNAVAILABLE

    internal fun sensorStatusText(): String = when {
        needsActivityPermission() -> getString(R.string.sensor_status_waiting)
        currentSensorMode() == PedometerSensor.Mode.STEP_COUNTER -> getString(R.string.sensor_status_measuring)
        currentSensorMode() == PedometerSensor.Mode.ACCELEROMETER -> getString(R.string.sensor_status_fallback)
        else -> getString(R.string.sensor_status_none)
    }

    internal fun updateSensorStatusChip() {
        sensorStatusView?.text = sensorStatusText()
    }

    // ───────────────────────── 오늘 화면 갱신 ─────────────────────────

    internal fun formatWalkingTime(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return if (h > 0) getString(R.string.time_hours_minutes, h, m) else getString(R.string.time_minutes, m)
    }

    internal fun goalSummaryText(steps: Long, goal: Int): String =
        if (PedometerMath.goalReached(steps, goal)) {
            getString(R.string.today_goal_achieved_summary, PedometerMath.formatNumber(goal.toLong()))
        } else {
            getString(
                R.string.today_goal_remaining,
                PedometerMath.formatNumber(PedometerMath.remainingToGoal(steps, goal)),
            )
        }

    internal fun updateTodayViews() {
        val steps = store.todaySteps()
        val goal = store.goal
        val reached = PedometerMath.goalReached(steps, goal)
        todayStepsView?.text = PedometerMath.formatNumber(steps)
        todayPercentView?.text = getString(R.string.goal_percent_label, PedometerMath.goalPercent(steps, goal))
        ringView?.let {
            it.fraction = PedometerMath.ringFraction(steps, goal)
            it.reached = reached
        }
        goalSummaryView?.text = goalSummaryText(steps, goal)
        goalBadgeView?.visibility = if (reached) View.VISIBLE else View.GONE
        statDistanceView?.text = String.format(Locale.US, "%.2f km", PedometerMath.distanceKm(steps, store.strideCm))
        statCaloriesView?.text = getString(R.string.format_kcal, PedometerMath.caloriesKcal(steps, store.weightKg))
        statTimeView?.text = formatWalkingTime(PedometerMath.walkingMinutes(steps))
        sensorStatusView?.text = sensorStatusText()
    }

    // ───────────────────────── 목표 · 민감도 · 보폭 · 체중 설정 ─────────────────────────

    internal fun showGoalDialog() {
        val presets = StepStore.GOAL_PRESETS
        val labels = presets.map { getString(R.string.goal_option, PedometerMath.formatNumber(it.toLong())) }.toTypedArray()
        val checked = presets.indexOf(store.goal).let { if (it < 0) presets.indexOf(StepStore.DEFAULT_GOAL) else it }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.goal_dialog_title)
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                dialog.dismiss()
                applyGoal(presets[which])
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    internal fun applyGoal(value: Int) {
        store.goal = value
        if (::pageHost.isInitialized) render()
        PedometerWidgetProvider.updateAll(this)
        toast(getString(R.string.goal_updated_toast, PedometerMath.formatNumber(store.goal.toLong())))
    }

    internal fun showSensitivityDialog() {
        val values = listOf(StepStore.SENS_LOW, StepStore.SENS_NORMAL, StepStore.SENS_HIGH)
        val labels = arrayOf(
            getString(R.string.sensitivity_low),
            getString(R.string.sensitivity_normal),
            getString(R.string.sensitivity_high),
        )
        val checked = values.indexOf(store.sensitivity).let { if (it < 0) 1 else it }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.sensitivity_dialog_title)
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                dialog.dismiss()
                applySensitivity(values[which])
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    internal fun applySensitivity(value: String) {
        store.sensitivity = value
        sensor?.stop()
        sensor = null
        startMeasuring()
        if (::pageHost.isInitialized) render()
        toast(getString(R.string.sensitivity_updated_toast))
    }

    internal fun showStrideDialog() {
        val presets = StepStore.STRIDE_PRESETS
        val labels = presets.map { getString(R.string.stride_value, it) }.toTypedArray()
        val checked = presets.indexOf(store.strideCm).let { if (it < 0) presets.indexOf(StepStore.DEFAULT_STRIDE).coerceAtLeast(0) else it }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.stride_dialog_title)
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                dialog.dismiss()
                applyStride(presets[which])
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    internal fun applyStride(value: Int) {
        store.strideCm = value
        if (::pageHost.isInitialized) render()
        toast(getString(R.string.stride_updated_toast, store.strideCm))
    }

    internal fun showWeightDialog() {
        val presets = StepStore.WEIGHT_PRESETS
        val labels = presets.map { getString(R.string.weight_value, it) }.toTypedArray()
        val checked = presets.indexOf(store.weightKg).let { if (it < 0) presets.indexOf(StepStore.DEFAULT_WEIGHT).coerceAtLeast(0) else it }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.weight_dialog_title)
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                dialog.dismiss()
                applyWeight(presets[which])
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    internal fun applyWeight(value: Int) {
        store.weightKg = value
        if (::pageHost.isInitialized) render()
        toast(getString(R.string.weight_updated_toast, store.weightKg))
    }

    // ───────────────────────── 포그라운드 알림 · CSV ─────────────────────────

    internal fun onForegroundToggled(enabled: Boolean) {
        store.foregroundEnabled = enabled
        if (enabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                try {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } catch (_: Throwable) {
                }
            }
            if (!isTestEnvironment()) PedometerService.start(this)
            toast(getString(R.string.settings_foreground_on_toast))
        } else {
            PedometerService.stop(this)
            toast(getString(R.string.settings_foreground_off_toast))
        }
        PedometerWidgetProvider.updateAll(this)
    }

    internal fun exportCsv() {
        val result = CsvExporter.export(this, store, System.currentTimeMillis())
        if (result.ok) {
            toast(getString(R.string.csv_export_success, result.location))
        } else {
            toast(getString(R.string.csv_export_failed))
        }
    }

    // ───────────────────────── 언어 · 테마 ─────────────────────────

    internal fun showLanguageDialog() {
        val tags = LANGUAGE_TAGS
        val labels = arrayOf(
            getString(R.string.settings_language_system),
            "한국어", "English", "日本語", "繁體中文", "Español",
            "Português (Brasil)", "Deutsch", "Français", "Bahasa Indonesia", "Tiếng Việt",
        )
        val current = store.language
        val checked = tags.indexOf(current).let { if (it < 0) 0 else it }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_language_title)
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                dialog.dismiss()
                if (tags[which] != current) applyLanguage(tags[which])
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    internal fun applyLanguage(tag: String) {
        store.language = tag
        try {
            recreate()
        } catch (_: Throwable) {
            // 테스트 환경 등에서 recreate 가 지원되지 않아도 저장은 끝났다.
        }
    }

    internal fun showThemeDialog() {
        val values = arrayOf(
            StepStore.THEME_SYSTEM,
            StepStore.THEME_LIGHT,
            StepStore.THEME_DARK,
        )
        val labels = arrayOf(
            getString(R.string.theme_system),
            getString(R.string.theme_light),
            getString(R.string.theme_dark),
        )
        val checked = values.indexOf(store.theme).let { if (it < 0) 0 else it }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_theme_title)
            .setSingleChoiceItems(labels, checked) { dialog, which ->
                dialog.dismiss()
                applyTheme(values[which])
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    internal fun applyTheme(value: String) {
        store.theme = value
        try {
            AppCompatDelegate.setDefaultNightMode(themeMode(value))
            recreate()
        } catch (_: Throwable) {
        }
    }

    internal fun currentLanguageLabel(): String {
        val tag = store.language
        if (tag.isEmpty()) return getString(R.string.settings_language_system)
        return LANGUAGE_LABELS[tag] ?: tag
    }

    // ───────────────────────── 문의하기 · 링크 ─────────────────────────

    internal fun openUrl(url: String) {
        val uri = Uri.parse(url)
        try {
            CustomTabsIntent.Builder().build().launchUrl(this, uri)
        } catch (_: Throwable) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Throwable) {
                toast(getString(R.string.toast_cant_open_browser))
            }
        }
    }

    internal fun openPrivacyPolicy() = openUrl(getString(R.string.privacy_policy_url))

    internal fun openContactPage() = openUrl(getString(R.string.contact_url))

    internal fun openAppSettings() {
        try {
            startActivity(
                Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Throwable) {
            toast(getString(R.string.toast_open_failed))
        }
    }

    internal fun copyToClipboard(text: String) {
        try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            cm.setPrimaryClip(android.content.ClipData.newPlainText("pedometer", text))
        } catch (_: Throwable) {
        }
        toast(getString(R.string.contact_email_copied))
    }

    internal fun showContactDialog() {
        val content = buildContactDialogView()
        MaterialAlertDialogBuilder(this)
            .setView(content)
            .setNegativeButton(R.string.action_close, null)
            .create()
            .show()
    }

    internal fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    // ───────────────────────── 하단 광고 (Google AdMob) ─────────────────────────

    private fun setupBanner() {
        // 광고 제거를 구매했으면(오프라인 캐시 포함) 배너를 새로 불러오지 않고 슬롯을 접는다.
        if (adsRemoved || AdFreeStore.isAdFree(this)) {
            adsRemoved = true
            bannerSlot.visibility = View.GONE
            return
        }
        if (isTestEnvironment()) return
        try {
            MobileAds.initialize(this) {}
            val widthDp = resources.configuration.screenWidthDp
            val adView = AdView(this).apply {
                adUnitId = getString(R.string.admob_banner_unit_id)
                setAdSize(
                    if (widthDp > 0) AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this@MainActivity, widthDp)
                    else AdSize.BANNER
                )
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        handleBannerLoaded()
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        // 로드 실패·광고 없음 상태에서는 슬롯을 접어(높이 0) 빈 공간을 남기지 않는다.
                        bannerLoaded = false
                        if (!adsRemoved) bannerSlot.visibility = View.GONE
                    }
                }
            }
            bannerAdContainer.addView(
                adView,
                FrameLayout.LayoutParams(WRAP, WRAP).apply { gravity = Gravity.CENTER }
            )
            bannerAdView = adView
            adView.loadAd(AdRequest.Builder().build())
        } catch (_: Throwable) {
            bannerSlot.visibility = View.GONE
        }
    }

    /** 테스트용 — 실제 AdView 없이 배너 슬롯을 모의 높이로 펼쳐 비겹침 레이아웃을 검증한다. */
    internal fun showMockBanner(heightDp: Int) {
        // 광고 제거 상태에서는 배너를 다시 로드·표시하지 않는다(재로드 차단).
        if (adsRemoved || AdFreeStore.isAdFree(this)) {
            bannerSlot.visibility = View.GONE
            return
        }
        bannerLoaded = true
        bannerAdContainer.removeAllViews()
        val mock = View(this).apply {
            setBackgroundColor(col(R.color.fill))
            tag = "mock_banner"
        }
        bannerAdContainer.addView(
            mock,
            FrameLayout.LayoutParams(MATCH, dp(heightDp.toFloat())).apply { gravity = Gravity.CENTER }
        )
        bannerSlot.visibility = View.VISIBLE
    }

    // ───────────────────────── 인앱 결제: 광고 제거 (remove_ads) ─────────────────────────

    /** 배너 로드 완료 처리 — 로드가 끝나는 사이에 광고 제거를 구매했을 수 있으므로 표시 전에 막는다. */
    internal fun handleBannerLoaded() {
        if (adsRemoved || AdFreeStore.isAdFree(this)) {
            bannerSlot.visibility = View.GONE
            return
        }
        bannerLoaded = true
        bannerSlot.visibility = View.VISIBLE
    }

    /** BillingManager 상태가 바뀔 때마다 호출 — 구매 즉시 배너를 숨기고 설정 탭의 결제 카드를 갱신한다. */
    internal fun onBillingStateChanged(state: BillingManager.State) {
        if (state.adFree && !adsRemoved) {
            hideBannerForAdFree()
        } else if (!state.adFree && adsRemoved) {
            // 환불·취소로 Play 구매 내역이 사라진 것이 확인된 경우 — 광고를 다시 불러온다.
            adsRemoved = false
            if (bannerAdView == null) setupBanner()
        }
        renderRemoveAdsCard()
        if (state.status == BillingManager.Status.PURCHASED) {
            toast(getString(R.string.remove_ads_status_purchased))
        }
    }

    /** 광고 제거 구매가 확인되면 배너 영역을 즉시 숨기고 다시 로드되지 않게 막는다. */
    private fun hideBannerForAdFree() {
        adsRemoved = true
        bannerLoaded = false
        bannerSlot.visibility = View.GONE
        val ad = bannerAdView
        if (ad != null) {
            try {
                ad.destroy()
            } catch (_: Throwable) {
                // 이미 해제된 AdView 정리는 실패해도 화면을 막지 않는다.
            }
        }
        bannerAdView = null
        try {
            bannerAdContainer.removeAllViews()
        } catch (_: Throwable) {
            // 배너 뷰 정리 실패가 화면을 막지 않는다.
        }
    }

    /** 설정 탭의 '광고 제거 · 가격' 버튼 — Play 결제 화면을 연다. */
    internal fun onRemoveAdsBuyClick() {
        if (::billing.isInitialized) billing.buy(this)
    }

    /** 설정 탭의 '구매 복원' 버튼 — Play 구매 내역을 다시 조회한다. */
    internal fun onRemoveAdsRestoreClick() {
        if (::billing.isInitialized) billing.restore()
    }

    /** 설정 탭의 '광고 제거' 카드 상태를 갱신한다 — 구매 전에는 가격 버튼+구매 복원, 구매 후에는 완료 배지. */
    internal fun renderRemoveAdsCard() {
        val card = removeAdsCard ?: return
        if (!billingEnabled() || !::billing.isInitialized) {
            card.visibility = View.GONE
            return
        }
        val st = billing.state
        val price = st.priceText.ifBlank { AdFreeStore.DEFAULT_PRICE }
        removeAdsBadge?.visibility = if (st.adFree) View.VISIBLE else View.GONE
        removeAdsSub?.text = getString(if (st.adFree) R.string.remove_ads_done_sub else R.string.remove_ads_sub)
        removeAdsPriceBtn?.apply {
            visibility = if (st.adFree) View.GONE else View.VISIBLE
            text = getString(R.string.remove_ads_button, price)
            val enabled = st.status != BillingManager.Status.PURCHASING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        removeAdsRestoreBtn?.apply {
            val enabled = st.status != BillingManager.Status.PURCHASING && st.status != BillingManager.Status.CONNECTING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        val msg = removeAdsStatusMessage(st)
        removeAdsStatus?.apply {
            visibility = if (msg == null) View.GONE else View.VISIBLE
            text = msg ?: ""
            setTextColor(
                if (st.status == BillingManager.Status.PURCHASED ||
                    st.status == BillingManager.Status.RESTORED ||
                    st.status == BillingManager.Status.CONNECTED
                ) col(R.color.brand_deep) else col(R.color.text_secondary)
            )
        }
    }

    private fun removeAdsStatusMessage(st: BillingManager.State): String? = when (st.status) {
        BillingManager.Status.IDLE -> null
        BillingManager.Status.CONNECTING -> getString(R.string.remove_ads_status_connecting)
        BillingManager.Status.CONNECTED -> getString(R.string.remove_ads_status_connected)
        BillingManager.Status.UNAVAILABLE -> getString(R.string.remove_ads_status_unavailable)
        BillingManager.Status.PRODUCT_UNAVAILABLE -> getString(R.string.remove_ads_status_product_unavailable)
        BillingManager.Status.PURCHASING -> getString(R.string.remove_ads_status_purchasing)
        BillingManager.Status.PENDING -> getString(R.string.remove_ads_status_pending)
        BillingManager.Status.PURCHASED -> getString(R.string.remove_ads_status_purchased)
        BillingManager.Status.RESTORED -> getString(R.string.remove_ads_status_restored)
        BillingManager.Status.RESTORE_EMPTY -> getString(R.string.remove_ads_status_restore_empty)
        BillingManager.Status.CANCELED -> getString(R.string.remove_ads_status_canceled)
        BillingManager.Status.FAILED -> getString(R.string.remove_ads_status_failed)
        BillingManager.Status.ALREADY_OWNED -> getString(R.string.remove_ads_status_already_owned)
    }

    /** Robolectric 같은 테스트 환경인지 — 테스트에서는 광고 SDK·센서·서비스를 초기화하지 않는다. */
    internal fun isTestEnvironment(): Boolean =
        Build.FINGERPRINT.contains("robolectric", ignoreCase = true) ||
            Build.MODEL.contains("robolectric", ignoreCase = true)

    // ───────────────────────── 기본 레이아웃 ─────────────────────────

    private fun buildRoot(): View {
        // 세로 3단 구조 — [본문(weight 1)] / [배너 슬롯] / [하단 탭바]
        // 각자 전용 줄을 차지하므로 배너가 떠 있거나 닫혀도(GONE) 본문·버튼을 가리지 않는다.
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(col(R.color.ground))
            tag = "root_column"
        }

        // 1) 본문 — 남는 높이 전부. 배너가 뜨면 그 높이만큼 줄어든다.
        pageHost = FrameLayout(this).apply { tag = "page_host" }
        root.addView(pageHost, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })

        // 2) AdMob 적응형 배너 슬롯 — 로드 전·실패 시 GONE(높이 0). 위쪽에 얇은 1dp 구분선.
        bannerSlot = FrameLayout(this).apply {
            visibility = View.GONE
            setBackgroundColor(col(R.color.card))
            tag = "banner_slot"
        }
        root.addView(bannerSlot, LinearLayout.LayoutParams(MATCH, WRAP))

        val topLine = View(this).apply {
            setBackgroundColor(col(R.color.divider))
            tag = "banner_top_line"
        }
        bannerSlot.addView(topLine, FrameLayout.LayoutParams(MATCH, dp(1f)).apply { gravity = Gravity.TOP })

        bannerAdContainer = FrameLayout(this).apply {
            setPadding(0, dp(4f), 0, dp(2f))
            tag = "banner_ad_container"
        }
        bannerSlot.addView(
            bannerAdContainer,
            FrameLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(1f) }
        )

        // 3) 하단 탭 내비게이션 — 본문·배너 아래 전용 줄.
        tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(col(R.color.card), 21f)
            elevation = dp(10f).toFloat()
            clipToOutline = true
            setPadding(dp(6f), 0, dp(6f), 0)
            tag = "tab_bar"
        }
        root.addView(
            tabBar,
            LinearLayout.LayoutParams(MATCH, dp(56f)).apply {
                setMargins(dp(16f), dp(6f), dp(16f), dp(10f))
            }
        )

        val entries = listOf(
            R.string.tab_today to "tab_today",
            R.string.tab_history to "tab_history",
            R.string.tab_settings to "tab_settings",
        )
        for ((i, entry) in entries.withIndex()) {
            val tv = TextView(this).apply {
                text = getString(entry.first)
                gravity = Gravity.CENTER
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14.5f)
                typeface = boldTypeface()
                includeFontPadding = false
                isClickable = true
                isFocusable = true
                maxLines = 1
                tag = entry.second
                layoutParams = LinearLayout.LayoutParams(0, dp(44f), 1f).apply {
                    topMargin = dp(6f)
                    bottomMargin = dp(6f)
                }
                setOnClickListener { selectTab(i) }
            }
            tabViews.add(tv)
            tabBar.addView(tv)
        }
        return root
    }

    companion object {
        const val TAB_TODAY = 0
        const val TAB_HISTORY = 1
        const val TAB_SETTINGS = 2

        const val PERIOD_DAY = 0
        const val PERIOD_WEEK = 1
        const val PERIOD_MONTH = 2

        /** 언어 선택지 — "" 은 시스템 기본. */
        val LANGUAGE_TAGS = listOf("", "ko", "en", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")
        val LANGUAGE_LABELS = mapOf(
            "ko" to "한국어", "en" to "English", "ja" to "日本語", "zh-TW" to "繁體中文", "es" to "Español",
            "pt-BR" to "Português (Brasil)", "de" to "Deutsch", "fr" to "Français", "id" to "Bahasa Indonesia", "vi" to "Tiếng Việt",
        )

        fun themeMode(value: String): Int = when (value) {
            StepStore.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            StepStore.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }

        /** 저장된 앱 언어 설정이 있으면 그 로케일로 리소스를 감싼다. */
        fun wrapLanguage(base: Context): Context {
            val tag = base.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE)
                .getString(StepStore.KEY_LANGUAGE, "") ?: ""
            if (tag.isEmpty()) return base
            val locale = Locale.forLanguageTag(tag)
            val config = Configuration(base.resources.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            return base.createConfigurationContext(config)
        }
    }
}
