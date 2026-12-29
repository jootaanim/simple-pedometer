package com.jootaanim.pedometer

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

/**
 * 걸음 측정 센서 — GPS 를 쓰지 않고 기기 내장 센서만 사용한다(배터리 절약).
 *
 * - TYPE_STEP_COUNTER(하드웨어 걸음 센서)가 있으면 우선 사용한다. 부팅 후 누적값을
 *   [StepCounterTracker] 로 오늘 걸음 수로 환산하므로, 앱이 꺼져 있던 동안 걸은 양도
 *   다시 열었을 때 그대로 반영된다.
 * - 없으면 TYPE_ACCELEROMETER + [AccelerometerStepDetector] 리듬 필터로 센다.
 */
class PedometerSensor(
    context: Context,
    private val store: StepStore,
    private val onSteps: (Long) -> Unit,
) : SensorEventListener {

    enum class Mode { STEP_COUNTER, ACCELEROMETER, UNAVAILABLE }

    private val sensorManager = context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    var mode: Mode = Mode.UNAVAILABLE
        private set

    private var registered: Boolean = false
    private var tracker: StepCounterTracker? = null
    private var detector: AccelerometerStepDetector? = null
    private var fallbackDay: String = ""
    private val accelValues = FloatArray(3)

    fun start() {
        if (registered) return
        val sm = sensorManager ?: return
        val counter = try {
            sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        } catch (_: Throwable) {
            null
        }
        val accelerometer = try {
            sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        } catch (_: Throwable) {
            null
        }
        if (counter != null) {
            tracker = StepCounterTracker(store)
            registered = try {
                sm.registerListener(this, counter, SensorManager.SENSOR_DELAY_NORMAL)
            } catch (_: Throwable) {
                false
            }
            if (registered) {
                mode = Mode.STEP_COUNTER
                return
            }
        }
        if (accelerometer != null) {
            detector = AccelerometerStepDetector(StepCounterTracker.accelerationThreshold(store.sensitivity))
            fallbackDay = store.todayKey()
            registered = try {
                sm.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
            } catch (_: Throwable) {
                false
            }
            mode = if (registered) Mode.ACCELEROMETER else Mode.UNAVAILABLE
            return
        }
        mode = Mode.UNAVAILABLE
    }

    fun stop() {
        if (registered) {
            try {
                sensorManager?.unregisterListener(this)
            } catch (_: Throwable) {
            }
        }
        registered = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val e = event ?: return
        when (e.sensor?.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                val raw = e.values?.firstOrNull()?.toLong() ?: return
                val today = tracker?.onCounterEvent(raw, System.currentTimeMillis()) ?: return
                onSteps(today)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val det = detector ?: return
                val v = e.values ?: return
                if (v.size < 3) {
                    accelValues[0] = v.getOrElse(0) { 0f }
                    accelValues[1] = 0f
                    accelValues[2] = 0f
                } else {
                    accelValues[0] = v[0]
                    accelValues[1] = v[1]
                    accelValues[2] = v[2]
                }
                val now = System.currentTimeMillis()
                val key = StepStore.dateKey(now)
                if (fallbackDay != key) {
                    fallbackDay = key
                    det.reset()
                }
                if (det.onSample(now, accelValues[0], accelValues[1], accelValues[2])) {
                    val today = store.addSteps(key, 1)
                    onSteps(today)
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // 사용하지 않는다.
    }
}
