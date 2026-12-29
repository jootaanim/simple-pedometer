package com.jootaanim.pedometer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlin.math.abs

/**
 * 걸음 측정 포그라운드 서비스 — 설정에서 "포그라운드 알림으로 계속 측정"을 켜면 동작한다.
 *
 * - 상태 알림(중요도 LOW, 소리·진동 없음)에 오늘 걸음 수와 달성률을 계속 보여 준다.
 * - [PedometerSensor] 로 센서를 듣고 걸음이 늘면 [StepStore] · 홈 화면 위젯 · 알림을 갱신한다.
 * - `FOREGROUND_SERVICE_HEALTH` 타입으로 선언하며, 알림 권한이 없거나 Play 환경이 아니어도
 *   예외를 삼켜 앱을 막지 않는다.
 */
class PedometerService : Service() {

    private lateinit var store: StepStore
    private var sensor: PedometerSensor? = null
    private var lastNotifiedSteps: Long = -1L
    private var lastNotifyAt: Long = 0L

    override fun onCreate() {
        super.onCreate()
        store = StepStore(this)
        createChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        val steps = store.todaySteps()
        lastNotifiedSteps = steps
        try {
            val notification = buildNotification(this, steps, store.goal)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (_: Throwable) {
            // 권한·기기 제한 등으로 포그라운드 시작이 거부되면 조용히 넘어간다(앱 화면은 계속 동작).
        }
        startSensor()
        return START_STICKY
    }

    private fun startSensor() {
        if (sensor != null) return
        val s = PedometerSensor(this, store) { today -> onSteps(today) }
        sensor = s
        s.start()
    }

    private fun onSteps(today: Long) {
        val now = System.currentTimeMillis()
        if (today == lastNotifiedSteps) return
        val changed = abs(today - lastNotifiedSteps)
        if (now - lastNotifyAt < NOTIFY_MIN_INTERVAL_MS && changed < NOTIFY_MIN_DELTA) return
        lastNotifiedSteps = today
        lastNotifyAt = now
        try {
            NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, buildNotification(this, today, store.goal))
        } catch (_: Throwable) {
        }
        PedometerWidgetProvider.updateAll(this)
    }

    override fun onDestroy() {
        sensor?.stop()
        sensor = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_ID = "pedometer_measure"
        const val NOTIFICATION_ID = 1001
        const val ACTION_STOP = "com.jootaanim.pedometer.action.STOP_SERVICE"
        const val NOTIFY_MIN_INTERVAL_MS = 1500L
        const val NOTIFY_MIN_DELTA = 5L

        fun start(context: Context) {
            try {
                ContextCompat.startForegroundService(context, Intent(context, PedometerService::class.java))
            } catch (_: Throwable) {
            }
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, PedometerService::class.java))
            } catch (_: Throwable) {
            }
        }

        fun notificationText(context: Context, steps: Long, goal: Int): String {
            val stepsText = PedometerMath.formatNumber(steps)
            return if (PedometerMath.goalReached(steps, goal)) {
                context.getString(R.string.notification_text_goal, stepsText)
            } else {
                context.getString(R.string.notification_text, stepsText, PedometerMath.goalPercent(steps, goal))
            }
        }

        fun createChannel(context: Context) {
            try {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.notification_channel_name),
                        NotificationManager.IMPORTANCE_LOW,
                    ).apply {
                        description = context.getString(R.string.notification_channel_desc)
                        setShowBadge(false)
                        enableVibration(false)
                        setSound(null, null)
                    }
                    nm.createNotificationChannel(channel)
                }
            } catch (_: Throwable) {
            }
        }

        fun buildNotification(context: Context, steps: Long, goal: Int): Notification {
            createChannel(context)
            val openFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val openIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                openFlags,
            )
            return NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_pedometer)
                .setContentTitle(context.getString(R.string.notification_title))
                .setContentText(notificationText(context, steps, goal))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setShowWhen(false)
                .setCategory(NotificationCompat.CATEGORY_STATUS)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setContentIntent(openIntent)
                .build()
        }
    }
}
