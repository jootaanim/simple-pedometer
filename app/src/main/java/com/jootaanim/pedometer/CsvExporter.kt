package com.jootaanim.pedometer

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.util.Locale

/**
 * 걸음 기록 CSV 내보내기(무료).
 * Android 10+ 는 MediaStore 로 `Downloads/Pedometer/pedometer-YYYY-MM-DD.csv` 에 저장하고,
 * 그 밖의 환경(구버전·테스트)은 앱 전용 외부 저장소 exports 폴더에 저장한다.
 */
object CsvExporter {

    data class ExportResult(val ok: Boolean, val location: String)

    fun buildCsv(days: Map<String, Long>, goal: Int, strideCm: Int, weightKg: Int): String {
        val sb = StringBuilder()
        sb.append("date,steps,goal,goal_achieved,distance_km,calories_kcal,walking_minutes\n")
        for ((date, steps) in days.toSortedMap()) {
            val km = String.format(Locale.US, "%.2f", PedometerMath.distanceKm(steps, strideCm))
            sb.append(date).append(',')
                .append(steps).append(',')
                .append(goal).append(',')
                .append(if (PedometerMath.goalReached(steps, goal)) "true" else "false").append(',')
                .append(km).append(',')
                .append(PedometerMath.caloriesKcal(steps, weightKg)).append(',')
                .append(PedometerMath.walkingMinutes(steps)).append('\n')
        }
        return sb.toString()
    }

    fun export(context: Context, store: StepStore, now: Long = System.currentTimeMillis()): ExportResult {
        val csv = buildCsv(store.allDays(), store.goal, store.strideCm, store.weightKg)
        val name = "pedometer-" + StepStore.dateKey(now) + ".csv"
        val bytes = csv.toByteArray(Charsets.UTF_8)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, name)
                    put(MediaStore.Downloads.MIME_TYPE, "text/csv")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Pedometer")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out -> out.write(bytes) }
                    val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
                    context.contentResolver.update(uri, done, null, null)
                    return ExportResult(true, "Downloads/Pedometer/$name")
                }
            } catch (_: Throwable) {
                // MediaStore 저장이 안 되면 아래 앱 전용 폴더로 대체한다.
            }
        }
        return try {
            val base = context.getExternalFilesDir(null) ?: context.filesDir
            val dir = File(base, "exports").apply { mkdirs() }
            val file = File(dir, name)
            file.writeBytes(bytes)
            ExportResult(true, file.absolutePath)
        } catch (_: Throwable) {
            ExportResult(false, "")
        }
    }
}
