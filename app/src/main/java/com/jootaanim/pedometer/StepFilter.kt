package com.jootaanim.pedometer

import kotlin.math.sqrt

/**
 * TYPE_STEP_COUNTER 원시 값(부팅 후 누적 걸음)을 "오늘 걸음 수"로 환산해 저장한다.
 *
 * - 그날 첫 이벤트: 기준값(baseline) = raw → 오늘 0걸음에서 시작(자정 리셋).
 * - 같은 날: 오늘 걸음 = raw - baseline. 값은 줄어들지 않으므로 저장된 값과 큰 쪽을 쓴다.
 * - 재부팅으로 raw가 이전 값보다 작아지면: 기준값을 -오늘걸음 으로 두어 기존 기록에 이어 더한다.
 */
class StepCounterTracker(private val store: StepStore) {

    fun onCounterEvent(raw: Long, now: Long): Long {
        val key = StepStore.dateKey(now)
        val stored = store.stepsOn(key)
        if (store.counterDate != key) {
            // 날짜가 바뀐 뒤 첫 센서 값 — 오늘은 이 값을 기준으로 0걸음부터.
            store.counterDate = key
            store.counterBaseline = raw
            store.counterLastRaw = raw
            return stored
        }
        val lastRaw = store.counterLastRaw
        var baseline = store.counterBaseline
        if (raw < lastRaw) {
            // 기기 재부팅으로 누적값이 0부터 다시 시작 — 기존 오늘 걸음에 이어서 더한다.
            baseline = -stored
            store.counterBaseline = baseline
        }
        store.counterLastRaw = raw
        val today = (raw - baseline).coerceAtLeast(0L)
        val next = maxOf(stored, today)
        if (next != stored) store.setSteps(key, next)
        return next
    }

    companion object {
        /** 가속도계 리듬 필터의 진동 임계값(m/s²) — 민감도 설정에 따라 달라진다. */
        fun accelerationThreshold(sensitivity: String): Float = when (sensitivity) {
            StepStore.SENS_LOW -> 2.0f
            StepStore.SENS_HIGH -> 0.8f
            else -> 1.2f
        }
    }
}

/**
 * 가속도계 폴백 걸음 감지기 — TYPE_STEP_COUNTER 가 없는 기기용 "리듬 필터".
 *
 * 1. 가속도 크기(|a|)에서 저역통과 중력 성분을 빼고 동적 성분을 만든다.
 * 2. 동적 성분이 임계값을 넘었다가 절반 아래로 내려오면 하나의 봉우리(peak)로 본다.
 * 3. 봉우리 간격이 250ms 미만이면 흔들기/진동으로 보고 리듬을 끊는다.
 *    1200ms 를 넘으면 걷기 리듬이 아니라고 보고 리듬을 끊는다(차량의 완만한 흔들림 등).
 * 4. 임계값을 넘는 봉우리가 좌우 진동처럼 과도하게 크면(> 9 m/s²) 흔들기로 보고 리듬을 끊는다.
 * 5. 간격이 유효한 봉우리가 두 번 연속 이어지면(리듬 확립) 그다음부터 1봉우리 = 1걸음으로 센다.
 */
class AccelerometerStepDetector(var threshold: Float = 1.2f) {

    private var gravity: Float = 9.80665f
    private var peakActive: Boolean = false
    private var peakMax: Float = 0f
    private var peakTime: Long = 0L
    private var lastPeakTime: Long = -1L
    private var validRun: Int = 0

    /** 샘플 하나를 넣고, 걸음으로 확정되면 true. */
    fun onSample(timeMs: Long, ax: Float, ay: Float, az: Float): Boolean {
        val mag = sqrt(ax * ax + ay * ay + az * az)
        gravity += LOW_PASS_ALPHA * (mag - gravity)
        val dynamic = mag - gravity
        if (!peakActive) {
            if (dynamic > threshold) {
                peakActive = true
                peakMax = dynamic
                peakTime = timeMs
            }
            return false
        }
        if (dynamic > peakMax) {
            peakMax = dynamic
            peakTime = timeMs
        }
        if (dynamic < threshold * 0.5f) {
            peakActive = false
            return completePeak(peakTime, peakMax)
        }
        return false
    }

    private fun completePeak(timeMs: Long, amplitude: Float): Boolean {
        if (amplitude > MAX_STEP_AMPLITUDE) {
            resetRhythm()
            return false
        }
        val prev = lastPeakTime
        lastPeakTime = timeMs
        if (prev < 0) {
            validRun = 0
            return false
        }
        val dt = timeMs - prev
        if (dt < MIN_STEP_INTERVAL_MS || dt > MAX_STEP_INTERVAL_MS) {
            validRun = 0
            return false
        }
        validRun++
        return validRun >= RHYTHM_WARMUP_PEAKS
    }

    fun resetRhythm() {
        lastPeakTime = -1L
        validRun = 0
        peakActive = false
        peakMax = 0f
    }

    fun reset() {
        resetRhythm()
        gravity = 9.80665f
    }

    companion object {
        const val LOW_PASS_ALPHA = 0.12f
        const val MIN_STEP_INTERVAL_MS = 250L
        const val MAX_STEP_INTERVAL_MS = 1200L
        const val MAX_STEP_AMPLITUDE = 9.0f
        const val RHYTHM_WARMUP_PEAKS = 2
    }
}
