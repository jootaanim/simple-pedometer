package com.jootaanim.pedometer

import android.Manifest
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.test.core.app.ApplicationProvider
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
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
 * Robolectric API 35 · 360×640dp xxhdpi(1080×1920) 환경에서 스토어 스크린샷 4장을 렌더해 PNG 로 저장한다.
 * 저장 위치: downloads/pedometer-store-v1.0.0/screenshots/ (광고 없음 — 테스트에서는 배너 슬롯 GONE)
 *  01_today.png     — 오늘: 원형 목표 링(6,240 / 10,000 · 62%), 거리·칼로리·걷기 시간
 *  02_history.png   — 기록: 최근 7일 막대 그래프, 합계·평균·최고, 목표 달성 배지
 *  03_settings.png  — 설정: 광고 제거 카드(구매 전 ₩2,900) + 측정·목표 설정
 *  04_purchased.png — 광고 제거 구매 완료(배지 ✓ · 가격 버튼 숨김)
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
                File("/workspace/downloads/pedometer-store-v1.0.0/screenshots")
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
        ctx.getSharedPreferences("billing_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        shadowOf(ctx as Application).grantPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
    }

    @After
    fun tearDown() {
        ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        ctx.getSharedPreferences("billing_prefs", Context.MODE_PRIVATE).edit().clear().commit()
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

        // 03 설정 — 광고 제거 카드(구매 전 ₩2,900) + 측정·목표 설정
        act.selectTab(MainActivity.TAB_SETTINGS)
        idle()
        act.billing.simulateConnectedForTest("₩2,900")
        idle()
        save(captureBase(act), "03_settings.png")

        // 04 구매 완료 — '광고 제거 완료 ✓' 배지, 가격 버튼 숨김
        val json = "{\"orderId\":\"GPA.0000-0000-0000-00000\",\"packageName\":\"com.jootaanim.pedometer\"," +
            "\"productId\":\"remove_ads\",\"purchaseTime\":1767000000000,\"purchaseState\":0," +
            "\"purchaseToken\":\"tok-screenshot\",\"acknowledged\":false,\"quantity\":1}"
        val purchase = Purchase(json, "test-signature")
        val result = BillingResult.newBuilder().setResponseCode(BillingClient.BillingResponseCode.OK).build()
        act.billing.simulatePurchasesUpdatedForTest(result, listOf(purchase))
        idle()
        save(captureBase(act), "04_purchased.png")

        // 배너 슬롯은 테스트(광고 없음)에서 GONE → 스크린샷에 광고 없음
        assertEquals(View.GONE, act.bannerSlot.visibility)
        act.finish()
    }
}
