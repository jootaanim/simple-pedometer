package com.jootaanim.pedometer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * 기기 재부팅 후 위젯을 새 날짜·걸음 수로 갱신하고,
 * 포그라운드 알림 측정을 켜 둔 사용자는 서비스를 다시 시작한다.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        val ctx = context ?: return
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        try {
            PedometerWidgetProvider.updateAll(ctx)
            if (StepStore(ctx).foregroundEnabled) PedometerService.start(ctx)
        } catch (_: Throwable) {
        }
    }
}
