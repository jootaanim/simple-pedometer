package com.jootaanim.pedometer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

/** 만보기 계산 — 거리·칼로리·걷기 시간·목표·연속 달성·주/월 집계·배지. */
class PedometerMathTest {

    private val today = LocalDate.of(2026, 12, 29) // 화요일

    @Test
    fun distanceKm_usesStrideCentimeters() {
        assertEquals(0.0, PedometerMath.distanceKm(0, 70), 1e-9)
        assertEquals(0.7, PedometerMath.distanceKm(1000, 70), 1e-9)
        assertEquals(4.368, PedometerMath.distanceKm(6240, 70), 1e-9)
        assertEquals(6.0, PedometerMath.distanceKm(10000, 60), 1e-9)
        assertEquals(8.5, PedometerMath.distanceKm(10000, 85), 1e-9)
    }

    @Test
    fun caloriesKcal_usesWeight() {
        assertEquals(0, PedometerMath.caloriesKcal(0, 65))
        // 6240 * 65 * 0.0005 = 202.8 → 203
        assertEquals(203, PedometerMath.caloriesKcal(6240, 65))
        // 10000 * 70 * 0.0005 = 350
        assertEquals(350, PedometerMath.caloriesKcal(10000, 70))
        assertEquals(225, PedometerMath.caloriesKcal(10000, 45))
    }

    @Test
    fun walkingMinutes_uses100StepsPerMinute() {
        assertEquals(0, PedometerMath.walkingMinutes(0))
        assertEquals(0, PedometerMath.walkingMinutes(40))
        assertEquals(1, PedometerMath.walkingMinutes(100))
        assertEquals(62, PedometerMath.walkingMinutes(6240))
        assertEquals(100, PedometerMath.walkingMinutes(10000))
    }

    @Test
    fun goalPercent_andRingFraction() {
        assertEquals(0, PedometerMath.goalPercent(0, 10000))
        assertEquals(62, PedometerMath.goalPercent(6240, 10000))
        assertEquals(100, PedometerMath.goalPercent(10000, 10000))
        assertEquals(120, PedometerMath.goalPercent(12000, 10000))
        assertEquals(0, PedometerMath.goalPercent(100, 0))
        assertEquals(0.624f, PedometerMath.ringFraction(6240, 10000), 0.001f)
        assertEquals(1f, PedometerMath.ringFraction(12000, 10000), 0.001f)
        assertEquals(0f, PedometerMath.ringFraction(100, 0), 0.001f)
    }

    @Test
    fun remainingToGoal_andGoalReached() {
        assertEquals(3760L, PedometerMath.remainingToGoal(6240, 10000))
        assertEquals(0L, PedometerMath.remainingToGoal(12000, 10000))
        assertFalse(PedometerMath.goalReached(9999, 10000))
        assertTrue(PedometerMath.goalReached(10000, 10000))
        assertTrue(PedometerMath.goalReached(10001, 10000))
        assertFalse(PedometerMath.goalReached(100, 0))
    }

    @Test
    fun formatNumber_groupsThousands() {
        assertEquals("0", PedometerMath.formatNumber(0))
        assertEquals("999", PedometerMath.formatNumber(999))
        assertEquals("6,240", PedometerMath.formatNumber(6240))
        assertEquals("10,000", PedometerMath.formatNumber(10000))
        assertEquals("1,234,567", PedometerMath.formatNumber(1234567))
    }

    @Test
    fun achievedDays_countsDaysAtOrAboveGoal() {
        val days = mapOf(
            "2026-12-25" to 10000L,
            "2026-12-26" to 9999L,
            "2026-12-27" to 12000L,
            "2026-12-28" to 10000L,
            "2026-12-29" to 500L,
        )
        assertEquals(3, PedometerMath.achievedDays(days, 10000))
        assertEquals(0, PedometerMath.achievedDays(days, 0))
        assertEquals(0, PedometerMath.achievedDays(emptyMap(), 10000))
    }

    @Test
    fun currentStreak_countsBackFromToday_orYesterdayWhenTodayNotYetReached() {
        val days = mapOf(
            "2026-12-26" to 11000L,
            "2026-12-27" to 10000L,
            "2026-12-28" to 10500L,
            "2026-12-29" to 4000L,
        )
        // 오늘 아직 목표 전 → 어제까지 3일 연속
        assertEquals(3, PedometerMath.currentStreak(days, 10000, today))
        // 오늘 달성하면 4일
        val done = days + ("2026-12-29" to 10100L)
        assertEquals(4, PedometerMath.currentStreak(done, 10000, today))
        // 중간에 빠진 날이 있으면 거기서 끊긴다
        val gap = mapOf(
            "2026-12-26" to 11000L,
            "2026-12-28" to 10500L,
            "2026-12-29" to 10100L,
        )
        assertEquals(2, PedometerMath.currentStreak(gap, 10000, today))
        // 기록 없음
        assertEquals(0, PedometerMath.currentStreak(emptyMap(), 10000, today))
        // 목표 0 이면 0
        assertEquals(0, PedometerMath.currentStreak(done, 0, today))
    }

    @Test
    fun bestStreak_findsLongestRunAnywhere() {
        val days = mapOf(
            "2026-12-01" to 10000L,
            "2026-12-02" to 10000L,
            "2026-12-03" to 10000L,
            "2026-12-04" to 10000L,
            "2026-12-10" to 11000L,
            "2026-12-11" to 12000L,
            "2026-12-12" to 5000L,
            "2026-12-20" to 10100L,
        )
        assertEquals(4, PedometerMath.bestStreak(days, 10000))
        assertEquals(0, PedometerMath.bestStreak(emptyMap(), 10000))
        assertEquals(0, PedometerMath.bestStreak(days, 0))
    }

    @Test
    fun lastDays_returnsSevenDaysEndingToday() {
        val days = mapOf(
            "2026-12-22" to 100L,
            "2026-12-23" to 5230L,
            "2026-12-29" to 6240L,
        )
        val points = PedometerMath.lastDays(days, today, 7)
        assertEquals(7, points.size)
        assertEquals(LocalDate.of(2026, 12, 23), points.first().date)
        assertEquals(today, points.last().date)
        assertEquals(5230L, points.first().steps)
        assertEquals(0L, points[1].steps)
        assertEquals(6240L, points.last().steps)
        // 오늘보다 뒤의 미래 키는 그래프에 들어가지 않는다
        val future = days + ("2026-12-30" to 9999L)
        assertEquals(7, PedometerMath.lastDays(future, today, 7).size)
        assertTrue(PedometerMath.lastDays(future, today, 7).none { it.steps == 9999L })
    }

    @Test
    fun weeklyBuckets_startOnMonday_includingCurrentPartialWeek() {
        // 2026-12-29 는 화요일 → 이번 주 월요일은 2026-12-28
        val days = mapOf(
            "2026-12-27" to 1000L, // 지난주 일요일
            "2026-12-28" to 2000L, // 이번 주 월요일
            "2026-12-29" to 3000L, // 이번 주 화요일(오늘)
            "2026-12-30" to 9999L, // 미래는 포함하지 않는다
        )
        val buckets = PedometerMath.weeklyBuckets(days, today, 8)
        assertEquals(8, buckets.size)
        val last = buckets.last()
        assertEquals(LocalDate.of(2026, 12, 28), last.start)
        assertEquals("12/28", last.label)
        assertEquals(5000L, last.steps)
        val prev = buckets[buckets.lastIndex - 1]
        assertEquals(LocalDate.of(2026, 12, 21), prev.start)
        assertEquals(1000L, prev.steps)
        assertEquals(0L, buckets.first().steps)
    }

    @Test
    fun monthlyBuckets_coverSixMonthsEndingThisMonth() {
        val days = mapOf(
            "2026-07-15" to 4000L,
            "2026-11-30" to 5000L,
            "2026-12-01" to 6000L,
            "2026-12-29" to 3000L,
            "2027-01-01" to 9999L, // 다음 달은 제외
        )
        val buckets = PedometerMath.monthlyBuckets(days, today, 6, Locale.KOREA)
        assertEquals(6, buckets.size)
        assertEquals(LocalDate.of(2026, 7, 1), buckets.first().start)
        assertEquals(4000L, buckets.first().steps)
        assertEquals(LocalDate.of(2026, 11, 1), buckets[4].start)
        assertEquals(5000L, buckets[4].steps)
        assertEquals(LocalDate.of(2026, 12, 1), buckets.last().start)
        assertEquals(9000L, buckets.last().steps)
        assertEquals("12월", buckets.last().label)
    }

    @Test
    fun dayLabel_isLocalizedWeekdayShortName() {
        assertEquals("화", PedometerMath.dayLabel(today, Locale.KOREA))
        assertEquals("Tue", PedometerMath.dayLabel(today, Locale.US))
    }

    @Test
    fun badges_unlockByRecordedDaysGoalStreakAndTotal() {
        val none = PedometerMath.badges(emptyMap(), 10000, today)
        assertTrue(none.none { it.earned })

        val oneDay = PedometerMath.badges(mapOf("2026-12-29" to 500L), 10000, today)
        assertTrue(oneDay.first { it.id == "first_step" }.earned)
        assertFalse(oneDay.first { it.id == "goal_once" }.earned)

        // 목표 3일 연속 + 총 10만 걸음 이상 → 목표·3일 연속·10만 걸음 배지
        val strong = mapOf(
            "2026-12-27" to 40000L,
            "2026-12-28" to 40000L,
            "2026-12-29" to 40000L,
        )
        val badges = PedometerMath.badges(strong, 10000, today)
        assertTrue(badges.first { it.id == "first_step" }.earned)
        assertTrue(badges.first { it.id == "goal_once" }.earned)
        assertTrue(badges.first { it.id == "streak_3" }.earned)
        assertFalse(badges.first { it.id == "streak_7" }.earned)
        assertFalse(badges.first { it.id == "days_7" }.earned)
        assertTrue(badges.first { it.id == "total_100k" }.earned)

        // 7일 연속 + 7일 기록
        val week = (0..6).associate { back ->
            today.minusDays(back.toLong()).toString() to 12000L
        }
        val weekBadges = PedometerMath.badges(week, 10000, today)
        assertTrue(weekBadges.first { it.id == "streak_7" }.earned)
        assertTrue(weekBadges.first { it.id == "days_7" }.earned)

        // 배지 6종 고정 순서
        assertEquals(
            listOf("first_step", "goal_once", "streak_3", "streak_7", "days_7", "total_100k"),
            none.map { it.id },
        )
    }
}
