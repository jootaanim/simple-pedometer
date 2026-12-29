package com.jootaanim.pedometer

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSensor
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 걸음 센서 필터 —
 * 1) TYPE_STEP_COUNTER → 오늘 걸음 수 환산(자정 리셋·재부팅 이어 세기)
 * 2) 가속도계 리듬 필터의 걸음 감지·흔들기/차량/정지 오측 억제·민감도 3단계
 * 3) 센서 선택(TYPE_STEP_COUNTER 우선, 없으면 가속도계)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class StepFilterTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        StepStore(ctx).clearAll()
    }

    @After
    fun tearDown() {
        StepStore(ctx).clearAll()
    }

    private fun millisOf(date: LocalDate, hour: Int = 12): Long =
        date.atTime(hour, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    // ───────────── 가속도계 리듬 감지기 ─────────────

    /** |a| = |9.80665 + amp·sin(2π·freq·t)| 인 가속도 샘플을 50Hz 로 흘려보내 걸음 수를 돌려준다. */
    private fun feedSinusoid(
        detector: AccelerometerStepDetector,
        seconds: Double,
        freqHz: Double,
        amp: Double,
        startMs: Long = 0L,
        sampleMs: Int = 20,
    ): Int {
        var steps = 0
        var t = 0
        val end = (seconds * 1000).toInt()
        while (t <= end) {
            val phase = 2.0 * PI * freqHz * (t / 1000.0)
            val s = amp * sin(phase)
            // 화면에 수직인 z축 방향의 가속도 성분만 흔든다: |a| = |9.80665 + s| (큰 흔들기에서는 부호가 바뀔 수 있다)
            val az = 9.80665 + s
            if (detector.onSample(startMs + t, 0f, 0f, az.toFloat())) steps++
            t += sampleMs
        }
        return steps
    }

    @Test
    fun accelerometer_walking_2Hz_isCounted_afterShortRhythmWarmup() {
        val d = AccelerometerStepDetector(1.2f)
        // 10초 동안 2Hz(분당 120걸음) = 20봉우리 → 앞의 2봉우리는 리듬 확립용이라 18걸음
        val steps = feedSinusoid(d, 10.0, 2.0, 3.0)
        assertTrue("걷기 걸음 수가 충분히 세어져야 한다: $steps", steps in 14..20)
        assertEquals(18, steps)
    }

    @Test
    fun accelerometer_shaking_highFrequency_isRejected() {
        val d = AccelerometerStepDetector(1.2f)
        // 6Hz 흔들기(간격 83ms < 250ms) → 0걸음
        assertEquals(0, feedSinusoid(d, 8.0, 6.0, 3.0))
        // 4.5Hz(간격 222ms)도 흔들기로 거부
        assertEquals(0, feedSinusoid(AccelerometerStepDetector(0.8f), 5.0, 4.5, 3.0))
    }

    @Test
    fun accelerometer_violent_shaking_amplitude_isRejected() {
        val d = AccelerometerStepDetector(1.2f)
        // 진폭 12 m/s² (> 9) 의 큰 흔들기 → 리듬이 끊겨 0걸음
        assertEquals(0, feedSinusoid(d, 6.0, 2.0, 12.0))
    }

    @Test
    fun accelerometer_vehicle_gentle_sway_and_bumps_areRejected() {
        // 차 안의 완만한 흔들림: 0.4Hz, 진폭 3 → 봉우리 간격 2500ms > 1200ms → 0걸음
        assertEquals(0, feedSinusoid(AccelerometerStepDetector(1.2f), 12.0, 0.4, 3.0))
        // 도로 진동: 3Hz, 진폭 0.5 → 동적 성분 < 임계값 → 0걸음
        assertEquals(0, feedSinusoid(AccelerometerStepDetector(0.8f), 10.0, 3.0, 0.5))
        // 울퉁불퉁한 길의 느린 충격: 0.5Hz, 진폭 3 → 간격 2000ms → 0걸음
        assertEquals(0, feedSinusoid(AccelerometerStepDetector(1.2f), 10.0, 0.5, 3.0))
    }

    @Test
    fun accelerometer_still_phone_countsNothing() {
        val d = AccelerometerStepDetector(0.8f)
        var steps = 0
        for (i in 0 until 500) {
            // 가만히 들고 있으면 |a| ≈ 9.80665 그대로
            if (d.onSample(i * 20L, 0f, 0f, 9.80665f)) steps++
        }
        assertEquals(0, steps)
        // 살짝 떨림(진폭 0.2)도 세지 않는다
        assertEquals(0, feedSinusoid(AccelerometerStepDetector(0.8f), 5.0, 2.0, 0.2))
    }

    @Test
    fun accelerometer_sensitivity_changes_threshold() {
        // 가벼운 걸음(2Hz, 진폭 1.0 → 동적 성분 ≈ 0.9)
        assertEquals(0, feedSinusoid(AccelerometerStepDetector(StepCounterTracker.accelerationThreshold(StepStore.SENS_LOW)), 8.0, 2.0, 1.0))
        assertEquals(0, feedSinusoid(AccelerometerStepDetector(StepCounterTracker.accelerationThreshold(StepStore.SENS_NORMAL)), 8.0, 2.0, 1.0))
        val high = feedSinusoid(AccelerometerStepDetector(StepCounterTracker.accelerationThreshold(StepStore.SENS_HIGH)), 8.0, 2.0, 1.0)
        assertTrue("높음 민감도에서는 가벼운 걸음도 세야 한다: $high", high >= 10)
        // 중간 세기의 걸음(진폭 1.5 → 동적 ≈ 1.35): 보통·높음은 세고 낮음은 안 센다
        assertEquals(0, feedSinusoid(AccelerometerStepDetector(StepCounterTracker.accelerationThreshold(StepStore.SENS_LOW)), 8.0, 2.0, 1.5))
        assertTrue(feedSinusoid(AccelerometerStepDetector(StepCounterTracker.accelerationThreshold(StepStore.SENS_NORMAL)), 8.0, 2.0, 1.5) >= 10)
    }

    @Test
    fun accelerometer_shortWalk_needsThreeConsecutivePeaks() {
        // 2Hz 1초 = 봉우리 2개 → 리듬 확립 전이라 0걸음
        assertEquals(0, feedSinusoid(AccelerometerStepDetector(1.2f), 1.0, 2.0, 3.0))
        // 1.5초 = 봉우리 3개 → 마지막 1개가 걸음으로 인정
        assertEquals(1, feedSinusoid(AccelerometerStepDetector(1.2f), 1.5, 2.0, 3.0))
    }

    @Test
    fun accelerometer_pauseBreaksRhythm_andResetClearsState() {
        val d = AccelerometerStepDetector(1.2f)
        val first = feedSinusoid(d, 5.0, 2.0, 3.0) // 10봉우리 → 8걸음
        assertEquals(8, first)
        // 3초 멈춤(리듬 초기화)
        var again = 0
        for (i in 0 until 150) {
            if (d.onSample(10_000L + i * 20L, 0f, 0f, 9.80665f)) again++
        }
        assertEquals(0, again)
        // 다시 걷기 시작하면 앞 2봉우리는 다시 리듬 확립용
        val second = feedSinusoid(d, 2.5, 2.0, 3.0, startMs = 20_000L)
        assertEquals(3, second) // 봉우리 5개 - 예열 2개
        d.reset()
        assertEquals(1, feedSinusoid(d, 1.5, 2.0, 3.0, startMs = 40_000L))
    }

    // ───────────── TYPE_STEP_COUNTER → 오늘 걸음 수 ─────────────

    @Test
    fun stepCounter_firstEventSetsBaseline_thenCountsIncreasesOnly() {
        val store = StepStore(ctx)
        val tracker = StepCounterTracker(store)
        val day1 = LocalDate.of(2026, 12, 29)
        val t1 = millisOf(day1, 9)

        // 부팅 후 누적 5,000걸음 상태에서 앱을 처음 열었다 → 오늘은 0걸음부터
        assertEquals(0L, tracker.onCounterEvent(5000, t1))
        assertEquals(0L, store.todaySteps(t1))

        assertEquals(120L, tracker.onCounterEvent(5120, t1 + 60_000))
        assertEquals(120L, store.todaySteps(t1 + 60_000))

        // 같은 값이 다시 와도(센서 반복) 늘어나지 않는다
        assertEquals(120L, tracker.onCounterEvent(5120, t1 + 61_000))
        // 중복·역행이 아닌 정상 증가
        assertEquals(420L, tracker.onCounterEvent(5420, t1 + 120_000))
        assertEquals("2026-12-29", store.counterDate)
        assertEquals(5000L, store.counterBaseline)
    }

    @Test
    fun stepCounter_midnightRollover_startsNewDayFromZero() {
        val store = StepStore(ctx)
        val tracker = StepCounterTracker(store)
        val day1 = LocalDate.of(2026, 12, 29)
        val day2 = LocalDate.of(2026, 12, 30)

        tracker.onCounterEvent(1000, millisOf(day1, 22))
        assertEquals(300L, tracker.onCounterEvent(1300, millisOf(day1, 23)))
        assertEquals(300L, store.stepsOn("2026-12-29"))

        // 자정이 지나 첫 이벤트(이전 누적 1,350) → 새 날의 기준값이 되고 오늘은 0걸음
        assertEquals(0L, tracker.onCounterEvent(1350, millisOf(day2, 0)))
        assertEquals(300L, store.stepsOn("2026-12-29"))
        assertEquals(0L, store.stepsOn("2026-12-30"))
        // 그 뒤로는 새 날 기준으로 센다
        assertEquals(250L, tracker.onCounterEvent(1600, millisOf(day2, 8)))
        assertEquals(250L, store.stepsOn("2026-12-30"))
        assertEquals("2026-12-30", store.counterDate)
        assertEquals(1350L, store.counterBaseline)
    }

    @Test
    fun stepCounter_rebootReset_continuesAddingOnTopOfTodaysSteps() {
        val store = StepStore(ctx)
        val tracker = StepCounterTracker(store)
        val day = LocalDate.of(2026, 12, 29)
        val t = millisOf(day, 10)

        tracker.onCounterEvent(8000, t)
        assertEquals(1500L, tracker.onCounterEvent(9500, t + 60_000))

        // 기기 재부팅 → TYPE_STEP_COUNTER 가 0부터 다시 셈. 재부팅 후 80걸음 걸었다.
        assertEquals(1580L, tracker.onCounterEvent(80, t + 300_000))
        assertEquals(1580L, store.stepsOn("2026-12-29"))
        // 이어서 더 걸으면 그대로 누적
        assertEquals(1800L, tracker.onCounterEvent(300, t + 360_000))
        assertEquals(1800L, store.stepsOn("2026-12-29"))
    }

    @Test
    fun stepCounter_negativeOrZeroReadings_neverProduceNegativeSteps() {
        val store = StepStore(ctx)
        val tracker = StepCounterTracker(store)
        val day = LocalDate.of(2026, 12, 29)
        val t = millisOf(day, 10)
        tracker.onCounterEvent(100, t)
        assertEquals(0L, tracker.onCounterEvent(0, t + 1000))
        assertTrue(store.stepsOn("2026-12-29") >= 0L)
    }

    // ───────────── 센서 선택 ─────────────

    @Test
    fun sensorMode_prefersStepCounter_whenAvailable() {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val shadow = shadowOf(sm)
        shadow.addSensor(ShadowSensor.newInstance(Sensor.TYPE_STEP_COUNTER))
        shadow.addSensor(ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER))

        val sensor = PedometerSensor(ctx, StepStore(ctx)) { }
        sensor.start()
        assertEquals(PedometerSensor.Mode.STEP_COUNTER, sensor.mode)
        sensor.stop()
    }

    @Test
    fun sensorMode_fallsBackToAccelerometer_whenNoStepCounter() {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val shadow = shadowOf(sm)
        shadow.addSensor(ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER))

        val sensor = PedometerSensor(ctx, StepStore(ctx)) { }
        sensor.start()
        assertEquals(PedometerSensor.Mode.ACCELEROMETER, sensor.mode)
        sensor.stop()
    }

    @Test
    fun sensorMode_unavailable_whenNoSensors() {
        val sensor = PedometerSensor(ctx, StepStore(ctx)) { }
        sensor.start()
        assertEquals(PedometerSensor.Mode.UNAVAILABLE, sensor.mode)
        sensor.stop()
        // 다시 시작해도 예외 없음
        sensor.start()
        sensor.stop()
        assertFalse(sensor.mode == PedometerSensor.Mode.STEP_COUNTER)
    }
}
