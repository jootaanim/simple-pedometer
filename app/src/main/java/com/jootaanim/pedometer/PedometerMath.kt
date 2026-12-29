package com.jootaanim.pedometer

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 만보기 계산 — 거리·칼로리·걷기 시간·목표 달성률·연속 달성·주/월 집계·배지.
 *
 * 모두 참고용 추정치다(의료적 진단·치료 목적 아님).
 * - 거리(km) = 걸음 수 × 보폭(cm) ÷ 100,000
 * - 칼로리(kcal) = 걸음 수 × 체중(kg) × 0.0005
 * - 걷기 시간(분) = 걸음 수 ÷ 분당 100걸음
 */
object PedometerMath {

    const val CADENCE_STEPS_PER_MIN = 100.0
    const val KCAL_PER_STEP_PER_KG = 0.0005

    fun distanceKm(steps: Long, strideCm: Int): Double = steps * strideCm / 100_000.0

    fun caloriesKcal(steps: Long, weightKg: Int): Int = (steps * weightKg * KCAL_PER_STEP_PER_KG).roundToInt()

    fun walkingMinutes(steps: Long): Int = (steps / CADENCE_STEPS_PER_MIN).roundToInt()

    fun goalPercent(steps: Long, goal: Int): Int =
        if (goal <= 0) 0 else ((steps * 100.0) / goal).roundToInt()

    fun ringFraction(steps: Long, goal: Int): Float =
        if (goal <= 0) 0f else (steps.toFloat() / goal).coerceIn(0f, 1f)

    fun remainingToGoal(steps: Long, goal: Int): Long = (goal - steps).coerceAtLeast(0L)

    fun goalReached(steps: Long, goal: Int): Boolean = goal > 0 && steps >= goal

    fun formatNumber(value: Long): String = String.format(Locale.US, "%,d", value)

    // ── 달성 일수 · 연속 달성 ──

    fun achievedDays(days: Map<String, Long>, goal: Int): Int =
        if (goal <= 0) 0 else days.values.count { it >= goal }

    private fun stepsFor(days: Map<String, Long>, date: LocalDate): Long = days[date.toString()] ?: 0L

    /**
     * 오늘부터 거꾸로 세는 연속 목표 달성 일수.
     * 오늘 아직 목표에 못 미쳤으면 어제까지의 기록으로 센다(하루가 아직 끝나지 않았으므로).
     */
    fun currentStreak(days: Map<String, Long>, goal: Int, today: LocalDate): Int {
        if (goal <= 0) return 0
        var cursor = if (stepsFor(days, today) >= goal) today else today.minusDays(1)
        var count = 0
        while (stepsFor(days, cursor) >= goal) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    /** 저장된 기록 전체에서 가장 길게 이어진 목표 달성 일수. */
    fun bestStreak(days: Map<String, Long>, goal: Int): Int {
        if (goal <= 0) return 0
        val hitDates = days.entries
            .filter { it.value >= goal }
            .mapNotNull { StepStore.parseDate(it.key) }
            .sorted()
        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (d in hitDates) {
            run = if (prev != null && d == prev.plusDays(1)) run + 1 else 1
            if (run > best) best = run
            prev = d
        }
        return best
    }

    // ── 그래프용 집계 ──

    data class DayPoint(val date: LocalDate, val steps: Long)

    data class Bucket(val start: LocalDate, val label: String, val steps: Long)

    fun lastDays(days: Map<String, Long>, today: LocalDate, count: Int): List<DayPoint> =
        (count - 1 downTo 0).map { back ->
            val date = today.minusDays(back.toLong())
            DayPoint(date, stepsFor(days, date))
        }

    fun dayLabel(date: LocalDate, locale: Locale): String =
        date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)

    /** 이번 주(월요일 시작)를 포함한 최근 count주 주별 합계. 이번 주는 오늘까지만 더한다. */
    fun weeklyBuckets(days: Map<String, Long>, today: LocalDate, count: Int = 8): List<Bucket> {
        val thisMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return (count - 1 downTo 0).map { back ->
            val start = thisMonday.minusWeeks(back.toLong())
            val end = minOf(start.plusDays(6), today)
            var sum = 0L
            var d = start
            while (!d.isAfter(end)) {
                sum += stepsFor(days, d)
                d = d.plusDays(1)
            }
            Bucket(start, "${start.monthValue}/${start.dayOfMonth}", sum)
        }
    }

    /** 이번 달을 포함한 최근 count개월 월별 합계. 이번 달은 오늘까지만 더한다. */
    fun monthlyBuckets(days: Map<String, Long>, today: LocalDate, count: Int = 6, locale: Locale): List<Bucket> {
        val thisMonth = today.withDayOfMonth(1)
        return (count - 1 downTo 0).map { back ->
            val start = thisMonth.minusMonths(back.toLong())
            val end = minOf(start.plusMonths(1).minusDays(1), today)
            var sum = 0L
            var d = start
            while (!d.isAfter(end)) {
                sum += stepsFor(days, d)
                d = d.plusDays(1)
            }
            Bucket(start, start.month.getDisplayName(TextStyle.SHORT, locale), sum)
        }
    }

    // ── 목표 달성 배지 ──

    data class Badge(val id: String, val titleRes: Int, val earned: Boolean)

    fun badges(days: Map<String, Long>, goal: Int, today: LocalDate): List<Badge> {
        val recordedDays = days.values.count { it > 0 }
        val totalSteps = days.values.sum()
        val achieved = achievedDays(days, goal)
        val best = bestStreak(days, goal)
        return listOf(
            Badge("first_step", R.string.badge_first_step, recordedDays >= 1),
            Badge("goal_once", R.string.badge_goal_once, achieved >= 1),
            Badge("streak_3", R.string.badge_streak_3, best >= 3),
            Badge("streak_7", R.string.badge_streak_7, best >= 7),
            Badge("days_7", R.string.badge_days_7, recordedDays >= 7),
            Badge("total_100k", R.string.badge_total_100k, totalSteps >= 100_000L),
        )
    }
}
