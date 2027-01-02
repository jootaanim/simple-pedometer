package com.jootaanim.pedometer

import android.Manifest
import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowToast
import java.time.LocalDate
import java.time.ZoneId

/**
 * 메인 화면 — 3단 비겹침 레이아웃 · 오늘(링·통계·권한) · 기록(그래프·배지·목표) · 설정(측정·CSV·문의).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MainActivityTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        shadowOf(ctx as Application).denyPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
    }

    @After
    fun tearDown() {
        ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        try {
            ShadowDialog.getLatestDialog()?.dismiss()
        } catch (_: Throwable) {
        }
    }

    private fun idle(rounds: Int = 3) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun grantActivity() {
        shadowOf(ctx as Application).grantPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
    }

    private fun launch(): MainActivity {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    private fun layoutFull(act: MainActivity, w: Int = 1080, h: Int = 1920) {
        val decor = act.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, w, h)
        idle(2)
    }

    private fun find(act: MainActivity, tag: String): View? = findTagIn(act.window.decorView, tag)

    private fun textsOf(root: View): List<String> {
        val out = ArrayList<String>()
        fun walk(v: View) {
            if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
            if (v is ViewGroup) for (i in 0 until v.childCount) walk(v.getChildAt(i))
        }
        walk(root)
        return out
    }

    private fun textOf(act: MainActivity, tag: String): String =
        (find(act, tag) as? TextView)?.text?.toString() ?: error("태그 없음: $tag")

    private fun click(act: MainActivity, tag: String) {
        val v = find(act, tag) ?: error("클릭할 뷰 없음: $tag")
        v.performClick()
        idle()
    }

    private fun todayKey(): String = StepStore.dateKey(System.currentTimeMillis())

    private fun seedToday(steps: Long) {
        StepStore(ctx).setSteps(todayKey(), steps)
    }

    private fun clickDialogItem(act: MainActivity, position: Int) {
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        val lv = dialog.listView
        lv.onItemClickListener?.onItemClick(lv, null, position, position.toLong())
        idle()
    }

    // ───────────── 레이아웃(비겹침 3단) ─────────────

    @Test
    fun root_isThreePartColumn_bannerSlotGoneByDefault() {
        val act = launch()
        val root = act.root
        assertEquals("root_column", root.tag)
        assertEquals(3, root.childCount)
        assertEquals("page_host", root.getChildAt(0).tag)
        assertEquals("banner_slot", root.getChildAt(1).tag)
        assertEquals("tab_bar", root.getChildAt(2).tag)
        assertEquals(View.GONE, act.bannerSlot.visibility)
        assertTrue((root.getChildAt(0).layoutParams as android.widget.LinearLayout.LayoutParams).weight > 0f)

        layoutFull(act)
        val pageHost = act.pageHost
        val tabBar = act.tabBar
        val banner = act.bannerSlot
        assertEquals(0, banner.height)
        assertTrue("tab_bar 가 page_host 위에 있다", pageHost.bottom <= tabBar.top + 1)
        assertTrue("tab_bar 가 화면 아래쪽에 고정", tabBar.bottom <= 1920 && tabBar.height > 0)
    }

    @Test
    fun bannerVisible_shrinksContentInsteadOfCovering() {
        val act = launch()
        layoutFull(act)
        val hostBefore = act.pageHost.height
        act.showMockBanner(60)
        layoutFull(act)
        assertEquals(View.VISIBLE, act.bannerSlot.visibility)
        assertTrue("배너 높이 > 0", act.bannerSlot.height > 0)
        assertTrue("본문이 배너 높이만큼 줄어든다", act.pageHost.height < hostBefore)
        assertTrue("본문이 배너를 가리지 않는다", act.pageHost.bottom <= act.bannerSlot.top + 1)
        assertTrue("배너가 탭바를 가리지 않는다", act.bannerSlot.bottom <= act.tabBar.top + 1)
    }

    @Test
    fun threeTabs_switchScreens() {
        val act = launch()
        assertEquals("today_screen", find(act, "today_screen")!!.tag)
        click(act, "tab_history")
        assertNotNull(find(act, "history_screen"))
        assertNull(find(act, "today_screen"))
        click(act, "tab_settings")
        assertNotNull(find(act, "settings_screen"))
        click(act, "tab_today")
        assertNotNull(find(act, "today_screen"))
        assertEquals(MainActivity.TAB_TODAY, act.tab)
    }

    // ───────────── 권한 ─────────────

    @Test
    fun withoutActivityPermission_showsPermissionCard_andWaitingStatus() {
        val act = launch()
        assertNotNull(find(act, "permission_card"))
        assertEquals("걸음 수를 세려면 권한이 필요해요", textOf(act, "permission_title"))
        assertEquals("권한 허용", textOf(act, "permission_grant"))
        assertEquals("권한을 허용하면 측정을 시작해요", textOf(act, "sensor_status"))
    }

    @Test
    fun grantingActivityPermission_hidesCard_removesIt_onNextRender() {
        val act = launch()
        assertNotNull(find(act, "permission_card"))
        grantActivity()
        act.onActivityPermissionResult(true)
        idle()
        assertNull(find(act, "permission_card"))
        assertEquals("권한이 허용됐어요. 이제 걸음 수를 자동으로 세요.", ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun denyingActivityPermission_keepsCardAndShowsToast() {
        val act = launch()
        act.onActivityPermissionResult(false)
        idle()
        assertNotNull(find(act, "permission_card"))
        assertEquals("권한이 없으면 걸음 수를 셀 수 없어요.", ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun permissionGrantButton_requestsActivityRecognition() {
        val act = launch()
        find(act, "permission_grant")!!.performClick()
        idle()
        val started = shadowOf(act).nextStartedActivityForResult
        assertNotNull("권한 요청 인텐트가 시작돼야 한다", started)
        assertEquals("android.content.pm.action.REQUEST_PERMISSIONS", started.intent.action)
        assertTrue(started.intent.getStringArrayExtra("android.content.pm.extra.REQUEST_PERMISSIONS_NAMES")!!.contains(Manifest.permission.ACTIVITY_RECOGNITION))
    }

    // ───────────── 오늘 화면 ─────────────

    @Test
    fun todayScreen_showsStepsRingPercentStatsAndRemaining() {
        grantActivity()
        seedToday(6240)
        val act = launch()
        act.sensorStatusOverrideForTest = PedometerSensor.Mode.STEP_COUNTER
        act.render()
        idle()

        assertEquals("6,240", textOf(act, "today_steps"))
        assertEquals("걸음", textOf(act, "today_steps_unit"))
        assertEquals("목표의 62%", textOf(act, "today_percent"))
        assertEquals("목표까지 3,760걸음 남았어요", textOf(act, "goal_summary"))
        assertEquals(View.GONE, find(act, "goal_badge")!!.visibility)
        // 6240 * 70 / 100000 = 4.368 km → 4.37 km
        assertEquals("4.37 km", textOf(act, "stat_distance"))
        // 6240 * 65 * 0.0005 = 202.8 → 203 kcal
        assertEquals("203 kcal", textOf(act, "stat_calories"))
        // 6240 / 100 = 62분 → 1시간 2분
        assertEquals("1시간 2분", textOf(act, "stat_time"))
        assertEquals("측정 중 · GPS 없이 배터리 절약", textOf(act, "sensor_status"))

        val ring = find(act, "goal_ring") as GoalRingView
        assertEquals(0.624f, ring.fraction, 0.002f)
        assertFalse(ring.reached)
    }

    @Test
    fun todayScreen_goalReached_showsBadgeFullRingAndAchievedSummary() {
        grantActivity()
        seedToday(12000)
        val act = launch()
        act.sensorStatusOverrideForTest = PedometerSensor.Mode.STEP_COUNTER
        act.render()
        idle()

        assertEquals("12,000", textOf(act, "today_steps"))
        assertEquals("목표의 120%", textOf(act, "today_percent"))
        assertEquals("오늘 목표 10,000걸음을 채웠어요!", textOf(act, "goal_summary"))
        assertEquals(View.VISIBLE, find(act, "goal_badge")!!.visibility)
        assertTrue(textOf(act, "goal_badge").contains("목표 달성"))
        val ring = find(act, "goal_ring") as GoalRingView
        assertEquals(1f, ring.fraction, 0.0001f)
        assertTrue(ring.reached)
        // 12000 * 70 / 100000 = 8.40 km, 390 kcal, 120분 = 2시간 0분
        assertEquals("8.40 km", textOf(act, "stat_distance"))
        assertEquals("390 kcal", textOf(act, "stat_calories"))
        assertEquals("2시간 0분", textOf(act, "stat_time"))
    }

    @Test
    fun zeroSteps_showsZeroStatsAndMinutesFormat() {
        grantActivity()
        val act = launch()
        act.sensorStatusOverrideForTest = PedometerSensor.Mode.STEP_COUNTER
        act.render()
        idle()
        assertEquals("0", textOf(act, "today_steps"))
        assertEquals("목표의 0%", textOf(act, "today_percent"))
        assertEquals("목표까지 10,000걸음 남았어요", textOf(act, "goal_summary"))
        assertEquals("0.00 km", textOf(act, "stat_distance"))
        assertEquals("0 kcal", textOf(act, "stat_calories"))
        assertEquals("0분", textOf(act, "stat_time"))
    }

    @Test
    fun onStepsChanged_updatesTodayViewsWithoutRerender() {
        grantActivity()
        val act = launch()
        act.sensorStatusOverrideForTest = PedometerSensor.Mode.STEP_COUNTER
        act.render()
        idle()
        assertEquals("0", textOf(act, "today_steps"))

        val store = StepStore(ctx)
        store.setSteps(todayKey(), 10120)
        act.onStepsChanged(10120)
        idle()
        assertEquals("10,120", textOf(act, "today_steps"))
        assertEquals("목표의 101%", textOf(act, "today_percent"))
        assertEquals(View.VISIBLE, find(act, "goal_badge")!!.visibility)
        assertEquals("오늘 목표 10,000걸음을 채웠어요!", textOf(act, "goal_summary"))
        assertEquals("7.08 km", textOf(act, "stat_distance"))
        assertTrue((find(act, "goal_ring") as GoalRingView).reached)
    }

    @Test
    fun sensorStatus_reflectsMode_fallbackAndUnavailable() {
        grantActivity()
        val act = launch()
        act.sensorStatusOverrideForTest = PedometerSensor.Mode.ACCELEROMETER
        act.render()
        idle()
        assertEquals("가속도계 리듬 필터로 측정 중", textOf(act, "sensor_status"))
        act.sensorStatusOverrideForTest = PedometerSensor.Mode.UNAVAILABLE
        act.render()
        idle()
        assertEquals("이 기기에서 걸음 센서를 찾지 못했어요", textOf(act, "sensor_status"))
    }

    @Test
    fun customGoalAndBodySettings_changeStatsAndSummary() {
        grantActivity()
        seedToday(5000)
        val store = StepStore(ctx)
        store.goal = 5000
        store.strideCm = 80
        store.weightKg = 80
        val act = launch()
        act.sensorStatusOverrideForTest = PedometerSensor.Mode.STEP_COUNTER
        act.render()
        idle()
        assertEquals("목표의 100%", textOf(act, "today_percent"))
        assertEquals(View.VISIBLE, find(act, "goal_badge")!!.visibility)
        // 5000 * 80 / 100000 = 4.00 km, 5000 * 80 * 0.0005 = 200 kcal, 50분
        assertEquals("4.00 km", textOf(act, "stat_distance"))
        assertEquals("200 kcal", textOf(act, "stat_calories"))
        assertEquals("50분", textOf(act, "stat_time"))
    }

    // ───────────── 기록 화면 ─────────────

    private fun seedWeek() {
        val s = StepStore(ctx)
        val today = LocalDate.now()
        val values = listOf(5230L, 8100L, 9240L, 12050L, 7420L, 10120L, 6240L)
        for ((i, v) in values.withIndex()) {
            s.setSteps(today.minusDays((6 - i).toLong()).toString(), v)
        }
    }

    @Test
    fun historyScreen_daily_showsSevenBarsSummaryAndEarnedBadges() {
        grantActivity()
        seedWeek()
        val act = launch()
        click(act, "tab_history")

        val chart = find(act, "history_chart") as HistoryChartView
        assertEquals(7, chart.bars.size)
        assertEquals(6240L, chart.bars.last().value)
        assertTrue(chart.bars.last().highlight)
        assertEquals(10000L, chart.goalLine)
        // 합계 58400, 평균 8342, 최고 12050
        assertEquals("58,400", textOf(act, "hist_total"))
        assertEquals("8,342", textOf(act, "hist_average"))
        assertEquals("12,050", textOf(act, "hist_best"))
        assertEquals("점선: 일일 목표 10,000걸음", textOf(act, "chart_goal_legend"))
        // 달성일: 12050, 10120 → 2일. 오늘은 6240 이라 연속은 어제의 10120 하루.
        assertEquals("총 2일 달성 · 연속 1일", textOf(act, "badges_summary"))
        assertEquals("10,000걸음", textOf(act, "history_goal_value"))

        // 배지: 첫 걸음·첫 목표 달성·7일 기록·10만 걸음(58,400 은 미달)
        val earnedColor = act.col(R.color.brand_deep)
        val lockedColor = act.col(R.color.text_muted)
        assertEquals(earnedColor, (find(act, "badge_first_step") as TextView).currentTextColor)
        assertEquals(earnedColor, (find(act, "badge_goal_once") as TextView).currentTextColor)
        assertEquals(lockedColor, (find(act, "badge_streak_3") as TextView).currentTextColor)
        assertEquals(lockedColor, (find(act, "badge_streak_7") as TextView).currentTextColor)
        assertEquals(earnedColor, (find(act, "badge_days_7") as TextView).currentTextColor)
        assertEquals(lockedColor, (find(act, "badge_total_100k") as TextView).currentTextColor)
    }

    @Test
    fun historyScreen_weekAndMonthPeriods_rebuildChart() {
        grantActivity()
        seedWeek()
        val act = launch()
        click(act, "tab_history")

        click(act, "period_week")
        assertEquals(MainActivity.PERIOD_WEEK, act.historyPeriod)
        val weekChart = find(act, "history_chart") as HistoryChartView
        assertEquals(8, weekChart.bars.size)
        assertTrue(weekChart.bars.last().highlight)
        assertEquals("58,400", textOf(act, "hist_total"))

        click(act, "period_month")
        assertEquals(MainActivity.PERIOD_MONTH, act.historyPeriod)
        val monthChart = find(act, "history_chart") as HistoryChartView
        assertEquals(6, monthChart.bars.size)
        assertTrue(monthChart.bars.last().highlight)
        // 마지막 막대는 ‘이번 달’ — 날짜에 따라 달라지므로 오늘 날짜의 월 표기와 비교한다.
        val thisMonthLabel = LocalDate.now().month.getDisplayName(
            java.time.format.TextStyle.SHORT, java.util.Locale.KOREA
        )
        assertEquals("이번 달 막대 라벨", thisMonthLabel, monthChart.bars.last().label)

        click(act, "period_day")
        assertEquals(7, (find(act, "history_chart") as HistoryChartView).bars.size)
    }

    @Test
    fun goalChangeFromHistory_updatesGoalRingChartAndWidget() {
        grantActivity()
        seedWeek()
        val act = launch()
        click(act, "tab_history")
        click(act, "goal_change_btn")
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertTrue(textsOf(dialog.window!!.decorView).contains("일일 목표 설정"))
        assertEquals(7, dialog.listView.adapter.count)
        // 3,000 / 5,000 / 8,000 / 10,000 ... → index 2 (8,000) 선택
        clickDialogItem(act, 2)
        assertEquals(8000, StepStore(ctx).goal)
        assertEquals("8,000걸음", textOf(act, "history_goal_value"))
        assertEquals("일일 목표를 8,000걸음으로 바꿨어요.", ShadowToast.getTextOfLatestToast())
        assertEquals(8000L, (find(act, "history_chart") as HistoryChartView).goalLine)
        // 이제 8,000 이상인 날: 8100, 9240, 12050, 10120 → 4일, 연속은 어제·오늘 기준?
        // 어제 10120 달성, 오늘 6240 미달 → 어제부터 거꾸로: 10120(어제), 7420(미달) → 연속 1일
        assertEquals("총 4일 달성 · 연속 1일", textOf(act, "badges_summary"))

        // 오늘 탭에도 새 목표가 반영된다
        click(act, "tab_today")
        assertEquals("목표의 78%", textOf(act, "today_percent"))
        assertEquals("목표까지 1,760걸음 남았어요", textOf(act, "goal_summary"))
    }

    // ───────────── 설정 화면 ─────────────

    @Test
    fun settingsScreen_showsSectionsValuesAndVersion() {
        grantActivity()
        val act = launch()
        click(act, "tab_settings")
        assertEquals("보통", textOf(act, "row_sensitivity_value"))
        assertEquals("10,000걸음", textOf(act, "row_goal_value"))
        assertEquals("70 cm", textOf(act, "row_stride_value"))
        assertEquals("65 kg", textOf(act, "row_weight_value"))
        assertEquals("시스템 기본", textOf(act, "row_language_value"))
        assertEquals("시스템 설정 따르기", textOf(act, "row_theme_value"))
        assertEquals("v1.0.2", textOf(act, "row_version_value"))
        // 가이드 16번 — CSV 내보내기 행은 제목 하나뿐(회색 부제·‘무료’ 표기 없음)
        assertEquals("", textOf(act, "row_csv_export_value"))
        val csvTexts = textsOf(find(act, "row_csv_export")!!)
        assertEquals(listOf("CSV 내보내기", "›"), csvTexts)
        val texts = textsOf(act.window.decorView)
        assertTrue(texts.any { it.contains("기기 안에만 저장") })
        assertTrue(texts.any { it.contains("Google AdMob") })
        assertTrue(texts.any { it.contains("CSV 내보내기") })
        // 광고 전용 빌드 — 설정 맨 위에 인앱 결제(광고 제거) 카드가 없다
        assertNull(find(act, "remove_ads_card"))
        assertNull(find(act, "remove_ads_price_btn"))
        assertNull(find(act, "remove_ads_restore_btn"))
        assertTrue(texts.none { it.contains("광고 제거") || it.contains("구매 복원") || it.contains("결제") })
    }

    @Test
    fun adOnlyBuild_bannerWorks_andSettingsHasNoPurchaseUi() {
        grantActivity()
        val act = launch()
        // 배너 슬롯은 광고 로드 시 본문 위 전용 줄로 펼쳐진다
        layoutFull(act)
        act.showMockBanner(60)
        layoutFull(act)
        assertEquals(View.VISIBLE, act.bannerSlot.visibility)
        assertTrue(act.bannerSlot.height > 0)
        act.selectTab(MainActivity.TAB_SETTINGS)
        idle()
        val texts = textsOf(act.window.decorView)
        assertTrue(texts.none { it.contains("₩2,900") || it.contains("Google Play") })
    }

    @Test
    fun foregroundSwitch_togglesSettingAndShowsToast() {
        grantActivity()
        val act = launch()
        click(act, "tab_settings")
        val sw = find(act, "switch_foreground") as androidx.appcompat.widget.SwitchCompat
        assertFalse(sw.isChecked)

        sw.performClick()
        idle()
        assertTrue(StepStore(ctx).foregroundEnabled)
        assertEquals("알림에 오늘 걸음 수를 표시해요.", ShadowToast.getTextOfLatestToast())

        sw.performClick()
        idle()
        assertFalse(StepStore(ctx).foregroundEnabled)
        assertEquals("포그라운드 알림을 껐어요. 걸음 수는 센서가 계속 세요.", ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun sensitivityDialog_updatesSettingAndRow() {
        grantActivity()
        val act = launch()
        click(act, "tab_settings")
        click(act, "row_sensitivity")
        // 낮음 / 보통 / 높음 → index 2 (높음)
        clickDialogItem(act, 2)
        assertEquals(StepStore.SENS_HIGH, StepStore(ctx).sensitivity)
        assertEquals("높음", textOf(act, "row_sensitivity_value"))
        assertEquals("걸음 민감도를 바꿨어요.", ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun strideAndWeightDialogs_updateSettingAndRow() {
        grantActivity()
        val act = launch()
        click(act, "tab_settings")

        click(act, "row_stride")
        // 55/60/65/70/75/80/85 → index 5 (80)
        clickDialogItem(act, 5)
        assertEquals(80, StepStore(ctx).strideCm)
        assertEquals("80 cm", textOf(act, "row_stride_value"))
        assertEquals("보폭을 80 cm로 바꿨어요.", ShadowToast.getTextOfLatestToast())

        click(act, "row_weight")
        // 45/50/55/60/65/70/75/80/85/90 → index 7 (80)
        clickDialogItem(act, 7)
        assertEquals(80, StepStore(ctx).weightKg)
        assertEquals("80 kg", textOf(act, "row_weight_value"))
        assertEquals("체중을 80 kg로 바꿨어요.", ShadowToast.getTextOfLatestToast())
    }

    @Test
    fun goalRowInSettings_opensGoalDialog() {
        grantActivity()
        val act = launch()
        click(act, "tab_settings")
        click(act, "row_goal")
        // 3,000 / 5,000 / 8,000 / 10,000 / 12,000 / 15,000 / 20,000 → index 1 (5,000)
        clickDialogItem(act, 1)
        assertEquals(5000, StepStore(ctx).goal)
        assertEquals("5,000걸음", textOf(act, "row_goal_value"))
    }

    @Test
    fun csvExport_writesFileAndShowsToast() {
        grantActivity()
        seedWeek()
        val act = launch()
        click(act, "tab_settings")
        click(act, "row_csv_export")
        val toast = ShadowToast.getTextOfLatestToast()
        assertTrue("CSV 저장 토스트: $toast", toast.startsWith("CSV를 저장했어요: "))
        assertTrue(toast.contains("pedometer-"))
    }

    @Test
    fun languageAndThemeDialogs_openWithCorrectChoices() {
        grantActivity()
        val act = launch()
        click(act, "tab_settings")
        click(act, "row_language")
        var dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertEquals(11, dialog.listView.adapter.count)
        dialog.dismiss()
        idle()

        click(act, "row_theme")
        dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertEquals(3, dialog.listView.adapter.count)
        dialog.dismiss()
        idle()

        // 테마 선택: 다크(index 2) → 저장되고 화면이 다시 그려진다(recreate)
        click(act, "row_theme")
        clickDialogItem(act, 2)
        assertEquals(StepStore.THEME_DARK, StepStore(ctx).theme)
        try {
            val again = launch()
            click(again, "tab_settings")
            assertEquals("다크", textOf(again, "row_theme_value"))
            again.finish()
        } finally {
            // 같은 JVM 의 다른 테스트에 영향을 주지 않도록 기본(시스템 추종)으로 되돌린다
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }

    @Test
    fun headerHasNoInfoButton_andSettingsContactOpensContactDialog_withOperatorAndEmail() {
        grantActivity()
        val act = launch()
        // 가이드 15번 — 헤더의 i(정보) 버튼은 없고, 문의하기는 설정 탭 행으로만 연다
        assertNull(find(act, "header_info"))
        assertEquals("header_row", find(act, "header_row")?.tag)
        assertEquals(1, (find(act, "header_row") as ViewGroup).childCount)

        click(act, "tab_settings")
        click(act, "row_contact")
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        val decor = dialog.window!!.decorView
        val texts = textsOf(decor)
        assertTrue(texts.contains("문의하기 · 앱 정보"))
        assertTrue(texts.contains("psdus"))
        assertTrue(texts.contains("psdus0331@gmail.com"))
        assertTrue(texts.contains("초간단만보기 · v1.0.2"))

        // 이메일 복사
        findTagIn(decor, "contact_copy")!!.performClick()
        idle()
        val cm = act.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        assertEquals("psdus0331@gmail.com", cm.primaryClip?.getItemAt(0)?.text?.toString())
        assertEquals("이메일을 복사했어요.", ShadowToast.getTextOfLatestToast())

        // 메일 보내기 → mailto 인텐트
        findTagIn(decor, "contact_mail")!!.performClick()
        idle()
        val mail = shadowOf(act).nextStartedActivity
        assertNotNull(mail)
        assertEquals(Intent.ACTION_SENDTO, mail.action)
        assertEquals("mailto:psdus0331@gmail.com", mail.data.toString())
        dialog.dismiss()
        idle()

        // 설정 탭으로 이동해야 개인정보처리방침·문의하기 행이 있다
        click(act, "tab_settings")

        // 개인정보처리방침 링크
        click(act, "row_privacy")
        val privacy = shadowOf(act).nextStartedActivity
        assertNotNull(privacy)
        assertTrue(privacy.data.toString().contains("privacy-policy.html"))

        // 설정의 문의하기 행도 같은 다이얼로그를 연다
        click(act, "row_contact")
        val second = ShadowDialog.getLatestDialog() as AlertDialog
        assertEquals("contact_content", findTagIn(second.window!!.decorView, "contact_content")?.tag)
    }

    @Test
    fun contactLinks_openWebPages() {
        grantActivity()
        val act = launch()
        click(act, "tab_settings")
        click(act, "row_contact")
        val decor = (ShadowDialog.getLatestDialog() as AlertDialog).window!!.decorView
        findTagIn(decor, "contact_page")!!.performClick()
        idle()
        val open = shadowOf(act).nextStartedActivity
        assertNotNull(open)
        assertTrue(open.data.toString().startsWith("https://jootaanim.github.io/simple-pedometer/contact.html"))
    }

    // ───────────── 다크 모드 ─────────────

    @Test
    @Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-night-xxhdpi")
    fun nightMode_usesDarkPalette() {
        grantActivity()
        val act = launch()
        assertTrue(act.isNight())
        assertEquals(android.graphics.Color.parseColor("#101012"), act.col(R.color.ground))
        assertEquals(android.graphics.Color.parseColor("#1C1C21"), act.col(R.color.card))
        layoutFull(act)
        assertTrue(act.tabBar.height > 0)
        assertNotNull(find(act, "today_screen"))
    }
}
