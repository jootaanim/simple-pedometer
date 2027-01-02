package com.jootaanim.pedometer

import android.Manifest
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

/**
 * Robolectric API 35 · 360×640dp xxhdpi(1080×1920) 환경에서 스토어 스크린샷 3장을 렌더해 PNG 로 저장한다.
 * (v1.0.2 광고 전용 — 인앱 결제 UI 없음 · 설정 맨 위 공유 카드 · 헤더 i 버튼 없음. 배너 슬롯 GONE → 광고 없음)
 * 저장 위치: downloads/pedometer-store-v1.0.2/screenshots/
 *  01_today.png     — 오늘: 헤더에 i 버튼 없음, 원형 목표 링(6,240 / 10,000 · 62%), 거리·칼로리·걷기 시간
 *  02_history.png   — 기록: 최근 7일 막대 그래프, 합계·평균·최고, 목표 달성 배지
 *  03_settings.png  — 설정: 맨 위 앱 공유하기 · 개발자의 다른 앱 보기 → 측정·목표·화면·데이터·정보
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotRenderTest {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()

    private val outDir: File
        get() {
            val env = System.getenv("SCREENSHOT_OUT_DIR")
            val candidates = listOfNotNull(
                env?.takeIf { it.isNotBlank() }?.let { File(it) },
                File("/workspace/downloads/pedometer-store-v1.0.2/screenshots")
                    .takeIf { File("/workspace/downloads").isDirectory },
                File("build/screenshots"),
            )
            for (dir in candidates) {
                if (dir.isDirectory || dir.mkdirs()) return dir
            }
            return File("build/screenshots").apply { mkdirs() }
        }

    @Before
    fun setUp() {
        ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear()
            .putString(StepStore.KEY_LANGUAGE, "ko")
            .commit()
        shadowOf(ctx as Application).grantPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
    }

    @After
    fun tearDown() {
        ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun idle(rounds: Int = 3) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun layoutFull(act: MainActivity) {
        val decor = act.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1080, 1920)
        idle(2)
    }

    private fun captureBase(act: MainActivity): Bitmap {
        layoutFull(act)
        val decor = act.window.decorView
        val bmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(act.col(R.color.ground))
        decor.draw(canvas)
        return bmp
    }

    private fun save(bmp: Bitmap, name: String): File {
        val file = File(outDir, name)
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
        assertEquals(1080, bmp.width)
        assertEquals(1920, bmp.height)
        assertTrue(file.length() > 10_000)
        println("SCREENSHOT ${file.absolutePath} ${bmp.width}x${bmp.height} ${file.length()} bytes")
        return file
    }

    @Test
    fun renderStoreScreenshots() {
        val store = StepStore(ctx)
        val today = LocalDate.now()
        // 최근 7일 기록 — 오늘 6,240걸음(62%), 이틀 목표 달성(12,050·10,120)
        val week = listOf(5230L, 8100L, 9240L, 12050L, 7420L, 10120L, 6240L)
        for ((i, v) in week.withIndex()) {
            store.setSteps(today.minusDays((6 - i).toLong()).toString(), v)
        }

        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        val act = controller.get()
        act.sensorStatusOverrideForTest = PedometerSensor.Mode.STEP_COUNTER
        act.render()
        idle()

        // 01 오늘 — 원형 목표 링 + 통계
        val todayBmp = captureBase(act)
        save(todayBmp, "01_today.png")

        // 02 기록 — 일별 막대 그래프 + 요약 + 배지
        act.selectTab(MainActivity.TAB_HISTORY)
        idle()
        save(captureBase(act), "02_history.png")

        // 03 설정 — 측정·목표·화면·데이터·정보 (인앱 결제 카드 없음)
        act.selectTab(MainActivity.TAB_SETTINGS)
        idle()
        save(captureBase(act), "03_settings.png")

        // 배너 슬롯은 테스트(광고 없음)에서 GONE → 스크린샷에 광고 없음
        assertEquals(View.GONE, act.bannerSlot.visibility)
        act.finish()
    }
}
