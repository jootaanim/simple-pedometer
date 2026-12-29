package com.jootaanim.pedometer

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

/** StepStore(기기 내 저장) · CSV 내보내기 · 위젯/알림 문구 · 기간별 기록 데이터. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko")
class StepStoreTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        StepStore(ctx).clearAll()
    }

    @After
    fun tearDown() {
        StepStore(ctx).clearAll()
    }

    @Test
    fun defaults_areSensible() {
        val s = StepStore(ctx)
        assertEquals(10000, s.goal)
        assertEquals(70, s.strideCm)
        assertEquals(65, s.weightKg)
        assertEquals(StepStore.SENS_NORMAL, s.sensitivity)
        assertFalse(s.foregroundEnabled)
        assertEquals(StepStore.THEME_SYSTEM, s.theme)
        assertEquals("", s.language)
        assertEquals(0L, s.todaySteps())
    }

    @Test
    fun setters_roundTrip_andInvalidValuesFallBack() {
        val s = StepStore(ctx)
        s.goal = 8000
        s.strideCm = 75
        s.weightKg = 80
        s.sensitivity = StepStore.SENS_HIGH
        s.foregroundEnabled = true
        s.theme = StepStore.THEME_DARK
        s.language = "ja"
        assertEquals(8000, s.goal)
        assertEquals(75, s.strideCm)
        assertEquals(80, s.weightKg)
        assertEquals(StepStore.SENS_HIGH, s.sensitivity)
        assertTrue(s.foregroundEnabled)
        assertEquals(StepStore.THEME_DARK, s.theme)
        assertEquals("ja", s.language)

        // 새 인스턴스에서도 같은 값(SharedPreferences)
        val again = StepStore(ctx)
        assertEquals(8000, again.goal)
        assertEquals("ja", again.language)

        // 잘못된 값은 만보기 범위로 보정하거나 기본값으로 막는다
        s.goal = 50
        assertEquals(StepStore.GOAL_MIN, s.goal)
        s.goal = 999999
        assertEquals(StepStore.GOAL_MAX, s.goal) // 범위로 보정
        s.sensitivity = "extreme"
        assertEquals(StepStore.SENS_NORMAL, s.sensitivity)
        s.theme = "neon"
        assertEquals(StepStore.THEME_SYSTEM, s.theme)
        s.strideCm = 5
        assertEquals(30, s.strideCm) // 허용 범위 30~150 으로 보정
        s.weightKg = 500
        assertEquals(250, s.weightKg) // 허용 범위 20~250 으로 보정
    }

    @Test
    fun stepsOn_addSet_andTodayKey() {
        val s = StepStore(ctx)
        val t = LocalDate.of(2026, 12, 29).atTime(15, 30).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        assertEquals("2026-12-29", s.todayKey(t))
        assertEquals(0L, s.stepsOn("2026-12-29"))
        assertEquals(120L, s.addSteps("2026-12-29", 120))
        assertEquals(100L, s.addSteps("2026-12-29", -20))
        assertEquals(0L, s.addSteps("2026-12-29", -500)) // 음수 방지
        s.setSteps("2026-12-28", 5000)
        assertEquals(5000L, s.todaySteps(t.minus(24 * 3600 * 1000L)))
        assertEquals(0L, s.todaySteps(t))
    }

    @Test
    fun allDays_returnsSortedRealDateKeysOnly_andIgnoresJunk() {
        val s = StepStore(ctx)
        s.setSteps("2026-12-29", 6240)
        s.setSteps("2026-12-27", 12050)
        s.setSteps("2026-12-28", 0)
        // 저장소에 이상한 값이 있어도 무시한다
        ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString("day_not-a-date", "abc")
            .putLong("day_2026-13-99", 999)
            .putString("day_2026-12-26", "oops")
            .apply()
        val days = s.allDays()
        assertEquals(listOf("2026-12-27", "2026-12-28", "2026-12-29"), days.keys.toList())
        assertEquals(12050L, days["2026-12-27"])
        assertEquals(6240L, days["2026-12-29"])
    }

    @Test
    fun csv_buildsHeaderAndRowPerDayWithComputedStats() {
        val days = mapOf(
            "2026-12-28" to 5000L,
            "2026-12-29" to 12000L,
        )
        val csv = CsvExporter.buildCsv(days, 10000, 70, 65)
        val lines = csv.trim().split("\n")
        assertEquals("date,steps,goal,goal_achieved,distance_km,calories_kcal,walking_minutes", lines[0])
        assertEquals(3, lines.size)
        // 5000 * 70 / 100000 = 3.50 km, 5000*65*0.0005 = 162.5 → 163, 5000/100 = 50분
        assertEquals("2026-12-28,5000,10000,false,3.50,163,50", lines[1])
        // 12000 → 8.40 km, 390 kcal, 120분, 목표 달성
        assertEquals("2026-12-29,12000,10000,true,8.40,390,120", lines[2])
        // 기록이 없어도 헤더는 있다
        assertEquals("date,steps,goal,goal_achieved,distance_km,calories_kcal,walking_minutes", CsvExporter.buildCsv(emptyMap(), 10000, 70, 65).trim())
    }

    @Test
    fun csvExport_writesFileAndSucceeds() {
        val s = StepStore(ctx)
        s.setSteps("2026-12-28", 5000)
        s.setSteps("2026-12-29", 12000)
        val now = LocalDate.of(2026, 12, 29).atTime(21, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val result = CsvExporter.export(ctx, s, now)
        assertTrue("CSV 내보내기 성공: ${result.location}", result.ok)
        assertTrue(result.location.contains("pedometer-2026-12-29.csv"))
        // 앱 전용 폴더로 저장됐다면 파일 내용까지 확인한다
        if (result.location.startsWith("/")) {
            val file = File(result.location)
            assertTrue(file.isFile)
            val text = file.readText(Charsets.UTF_8)
            assertTrue(text.contains("2026-12-29,12000,10000,true,8.40,390,120"))
            file.delete()
        }
    }

    @Test
    fun widgetContent_showsStepsAndGoalSummary() {
        val c = PedometerWidgetProvider.contentFor(ctx, 6240, 10000)
        assertEquals("6,240", c.stepsText)
        assertEquals("목표 10,000 · 62%", c.goalText)
        assertEquals(62, c.percent)

        val done = PedometerWidgetProvider.contentFor(ctx, 12000, 10000)
        assertEquals("12,000", done.stepsText)
        assertEquals("목표 10,000 달성!", done.goalText)
        assertEquals(100, done.percent)

        val zero = PedometerWidgetProvider.contentFor(ctx, 0, 10000)
        assertEquals("0", zero.stepsText)
        assertEquals("목표 10,000 · 0%", zero.goalText)
        assertEquals(0, zero.percent)

        // 위젯 갱신 호출은 위젯이 없어도 예외 없이 지나간다
        PedometerWidgetProvider.updateAll(ctx)
    }

    @Test
    fun notificationText_showsProgressOrGoalReached() {
        assertEquals("오늘 6,240걸음 · 목표 62%", PedometerService.notificationText(ctx, 6240, 10000))
        assertEquals("오늘 12,000걸음 · 목표 달성!", PedometerService.notificationText(ctx, 12000, 10000))
        val n = PedometerService.buildNotification(ctx, 6240, 10000)
        assertNotNull(n)
        assertTrue(n!!.extras.getString("android.title")!!.contains("초간단만보기"))
        assertTrue(n.extras.getString("android.text")!!.contains("6,240"))
        assertEquals(PedometerService.CHANNEL_ID, n.channelId)
    }

    @Test
    fun historyData_dailyWeeklyMonthly() {
        val today = LocalDate.of(2026, 12, 29)
        val days = HashMap<String, Long>()
        for (back in 0..20) {
            days[today.minusDays(back.toLong()).toString()] = if (back == 0) 6240L else 9000L
        }
        val locale = Locale.KOREA
        val d = buildHistoryData(MainActivity.PERIOD_DAY, days, today, locale, 10000)
        assertEquals(7, d.bars.size)
        assertEquals("화", d.bars.last().label)
        assertEquals(6240L, d.bars.last().value)
        assertTrue("오늘 막대 강조", d.bars.last().highlight)
        assertTrue(d.bars.dropLast(1).none { it.highlight })
        assertEquals(6240L + 9000L * 6, d.total)
        assertEquals(d.total / 7, d.average)
        assertEquals(9000L, d.best)
        assertEquals(R.string.history_title_daily, d.titleRes)

        val w = buildHistoryData(MainActivity.PERIOD_WEEK, days, today, locale, 10000)
        assertEquals(8, w.bars.size)
        assertTrue(w.bars.last().highlight)
        assertTrue(w.total > 0)
        assertEquals(R.string.history_title_weekly, w.titleRes)

        val m = buildHistoryData(MainActivity.PERIOD_MONTH, days, today, locale, 10000)
        assertEquals(6, m.bars.size)
        assertTrue(m.bars.last().highlight)
        assertEquals("12월", m.bars.last().label)
        assertEquals(R.string.history_title_monthly, m.titleRes)
    }
}
