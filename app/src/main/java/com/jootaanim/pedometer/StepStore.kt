package com.jootaanim.pedometer

import android.content.Context
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.TreeMap

/**
 * 걸음 기록과 설정을 기기 내부(SharedPreferences)에만 저장한다.
 *
 * - 날짜별 걸음 수: `day_yyyy-MM-dd` 키에 Long 으로 저장한다(서버 전송·계정 없음).
 * - 설정: 일일 목표, 보폭(cm), 체중(kg), 걸음 민감도, 포그라운드 알림, 테마, 앱 언어.
 * - TYPE_STEP_COUNTER 기준값: 그날 첫 센서 값(baseline)·마지막 원시 값·날짜를 보관해
 *   자정이 지나면 새 날 0걸음부터 다시 세고, 재부팅으로 값이 줄면 이어서 더한다.
 */
class StepStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ── 설정 ──

    var goal: Int
        get() = prefs.getInt(KEY_GOAL, DEFAULT_GOAL).let { if (it in GOAL_MIN..GOAL_MAX) it else DEFAULT_GOAL }
        set(value) = prefs.edit().putInt(KEY_GOAL, value.coerceIn(GOAL_MIN, GOAL_MAX)).apply()

    var strideCm: Int
        get() = prefs.getInt(KEY_STRIDE, DEFAULT_STRIDE).let { if (it in 30..150) it else DEFAULT_STRIDE }
        set(value) = prefs.edit().putInt(KEY_STRIDE, value.coerceIn(30, 150)).apply()

    var weightKg: Int
        get() = prefs.getInt(KEY_WEIGHT, DEFAULT_WEIGHT).let { if (it in 20..250) it else DEFAULT_WEIGHT }
        set(value) = prefs.edit().putInt(KEY_WEIGHT, value.coerceIn(20, 250)).apply()

    var sensitivity: String
        get() = prefs.getString(KEY_SENSITIVITY, SENS_NORMAL) ?: SENS_NORMAL
        set(value) = prefs.edit().putString(KEY_SENSITIVITY, if (value in SENSITIVITIES) value else SENS_NORMAL).apply()

    var foregroundEnabled: Boolean
        get() = prefs.getBoolean(KEY_FOREGROUND, false)
        set(value) = prefs.edit().putBoolean(KEY_FOREGROUND, value).apply()

    var theme: String
        get() = prefs.getString(KEY_THEME, THEME_SYSTEM) ?: THEME_SYSTEM
        set(value) = prefs.edit().putString(KEY_THEME, if (value in THEMES) value else THEME_SYSTEM).apply()

    var language: String
        get() = prefs.getString(KEY_LANGUAGE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    // ── TYPE_STEP_COUNTER 기준값 ──

    var counterDate: String
        get() = prefs.getString(KEY_COUNTER_DATE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_COUNTER_DATE, value).apply()

    var counterBaseline: Long
        get() = prefs.getLong(KEY_COUNTER_BASELINE, 0L)
        set(value) = prefs.edit().putLong(KEY_COUNTER_BASELINE, value).apply()

    var counterLastRaw: Long
        get() = prefs.getLong(KEY_COUNTER_LAST_RAW, 0L)
        set(value) = prefs.edit().putLong(KEY_COUNTER_LAST_RAW, value).apply()

    // ── 날짜별 걸음 수 ──

    fun stepsOn(key: String): Long = prefs.getLong(KEY_DAY_PREFIX + key, 0L).coerceAtLeast(0L)

    fun setSteps(key: String, value: Long): Long {
        val v = value.coerceAtLeast(0L)
        prefs.edit().putLong(KEY_DAY_PREFIX + key, v).apply()
        return v
    }

    fun addSteps(key: String, delta: Long): Long = setSteps(key, stepsOn(key) + delta)

    fun todayKey(now: Long = System.currentTimeMillis()): String = dateKey(now)

    fun todaySteps(now: Long = System.currentTimeMillis()): Long = stepsOn(todayKey(now))

    /** 날짜 오름차순으로 저장된 모든 날의 걸음 수. */
    fun allDays(): Map<String, Long> {
        val out = TreeMap<String, Long>()
        for ((k, v) in prefs.all) {
            if (!k.startsWith(KEY_DAY_PREFIX)) continue
            val key = k.removePrefix(KEY_DAY_PREFIX)
            if (parseDate(key) == null) continue
            val steps = (v as? Long) ?: continue
            if (steps >= 0L) out[key] = steps
        }
        return out
    }

    fun clearAll() = prefs.edit().clear().apply()

    companion object {
        const val PREFS_NAME = "pedometer_prefs"
        const val KEY_LANGUAGE = "language"
        const val KEY_THEME = "theme"
        const val KEY_GOAL = "goal_steps"
        const val KEY_STRIDE = "stride_cm"
        const val KEY_WEIGHT = "weight_kg"
        const val KEY_SENSITIVITY = "sensitivity"
        const val KEY_FOREGROUND = "foreground_notification"
        const val KEY_COUNTER_DATE = "counter_date"
        const val KEY_COUNTER_BASELINE = "counter_baseline"
        const val KEY_COUNTER_LAST_RAW = "counter_last_raw"
        const val KEY_DAY_PREFIX = "day_"

        const val DEFAULT_GOAL = 10000
        const val GOAL_MIN = 1000
        const val GOAL_MAX = 100000
        const val DEFAULT_STRIDE = 70
        const val DEFAULT_WEIGHT = 65

        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
        val THEMES = setOf(THEME_SYSTEM, THEME_LIGHT, THEME_DARK)

        const val SENS_LOW = "low"
        const val SENS_NORMAL = "normal"
        const val SENS_HIGH = "high"
        val SENSITIVITIES = setOf(SENS_LOW, SENS_NORMAL, SENS_HIGH)

        val GOAL_PRESETS = listOf(3000, 5000, 8000, 10000, 12000, 15000, 20000)
        val STRIDE_PRESETS = listOf(55, 60, 65, 70, 75, 80, 85)
        val WEIGHT_PRESETS = listOf(45, 50, 55, 60, 65, 70, 75, 80, 85, 90)

        fun dateKey(now: Long, zone: ZoneId = ZoneId.systemDefault()): String =
            Instant.ofEpochMilli(now).atZone(zone).toLocalDate().toString()

        fun dateKey(date: LocalDate): String = date.toString()

        fun parseDate(key: String): LocalDate? =
            try {
                LocalDate.parse(key)
            } catch (_: Throwable) {
                null
            }
    }
}
