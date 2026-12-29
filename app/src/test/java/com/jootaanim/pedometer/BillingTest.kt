package com.jootaanim.pedometer

import android.content.Context
import android.content.res.Configuration
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.zip.ZipFile

/**
 * v1.0.0 인앱 결제(Billing 8.3.0) — 광고 제거(remove_ads, ₩2,900) 검증.
 * - AdFreeStore 캐시(SharedPreferences) 왕복
 * - BillingManager 상태 전이·실시간 가격·자동 복원·환불 시 광고 재표시
 * - Play 미연결(Robolectric) 환경에서 크래시 0건
 * - 설정 탭 '광고 제거' 카드·구매 즉시 배너 숨김·재로드 차단·`광고 제거 완료 ✓` 배지·재시작 유지
 * - 10개 언어 결제 문자열·금지 브랜드명 0건·Billing 8.3.0 API·DEX("8.3.0" 확인 / "7.1.1" 0건)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
class BillingTest {

    private val ctx: Context get() = appContext()

    private val billingStrings = listOf(
        R.string.remove_ads_title, R.string.remove_ads_sub, R.string.remove_ads_button,
        R.string.remove_ads_done_badge, R.string.remove_ads_done_sub, R.string.remove_ads_restore,
        R.string.remove_ads_play_note, R.string.remove_ads_status_connecting,
        R.string.remove_ads_status_connected, R.string.remove_ads_status_unavailable,
        R.string.remove_ads_status_product_unavailable, R.string.remove_ads_status_purchasing,
        R.string.remove_ads_status_pending, R.string.remove_ads_status_purchased,
        R.string.remove_ads_status_restored, R.string.remove_ads_status_restore_empty,
        R.string.remove_ads_status_canceled, R.string.remove_ads_status_failed,
        R.string.remove_ads_status_already_owned,
    )
    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")
    private val banned = listOf("토스", "toss", "피클", "pickle")

    @Before
    fun setUp() {
        BillingManager.latestForTest?.destroy()
        BillingManager.latestForTest = null
        clearPrefs()
    }

    @After
    fun tearDown() {
        BillingManager.latestForTest?.destroy()
        BillingManager.latestForTest = null
        clearPrefs()
    }

    // ───────────── 도우미 ─────────────

    private fun appContext(): Context = ApplicationProvider.getApplicationContext()

    private fun clearPrefs() {
        appContext().getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        appContext().getSharedPreferences("billing_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun ok(): BillingResult =
        BillingResult.newBuilder().setResponseCode(BillingClient.BillingResponseCode.OK).build()

    private fun code(c: Int): BillingResult =
        BillingResult.newBuilder().setResponseCode(c).build()

    private fun purchase(
        productId: String = AdFreeStore.PRODUCT_ID,
        token: String = "tok-remove-ads-1",
        state: Int = 0,
        acknowledged: Boolean = false,
    ): Purchase {
        // Play 결제 응답 JSON 의 purchaseState 는 0=구매 완료, 4=승인 대기(PENDING).
        val json = buildString {
            append("{")
            append("\"orderId\":\"GPA.0000-0000-0000-00000\",")
            append("\"packageName\":\"com.jootaanim.pedometer\",")
            append("\"productId\":\"").append(productId).append("\",")
            append("\"purchaseTime\":1767000000000,")
            append("\"purchaseState\":").append(state).append(",")
            append("\"purchaseToken\":\"").append(token).append("\",")
            append("\"acknowledged\":").append(acknowledged).append(",")
            append("\"quantity\":1")
            append("}")
        }
        return Purchase(json, "test-signature")
    }

    private fun localized(tag: String): Context {
        val base = appContext()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }

    private fun containsBanned(text: String): Boolean = banned.any { text.contains(it, ignoreCase = true) }

    private fun projectRoot(): File {
        val cwd = File("").absoluteFile
        return if (File(cwd, "app/src/main").isDirectory) cwd else cwd.parentFile
    }

    private fun idle(rounds: Int = 3) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun findTag(root: View, tag: String): View? = findTagIn(root, tag)

    private fun requireTag(act: MainActivity, tag: String): View =
        findTag(act.window.decorView, tag) ?: error("뷰를 찾을 수 없음: $tag")

    private fun collectTexts(v: View, out: MutableList<String>) {
        if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
        if (v is ViewGroup) for (i in 0 until v.childCount) collectTexts(v.getChildAt(i), out)
    }

    private fun textOf(act: MainActivity, tag: String): String =
        (requireTag(act, tag) as TextView).text.toString()

    private fun allTexts(act: MainActivity): List<String> {
        val out = ArrayList<String>()
        collectTexts(act.window.decorView, out)
        return out
    }

    private fun launchMain(): MainActivity {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    private fun layoutActivity(act: MainActivity) {
        val decor = act.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1080, 1920)
        idle(2)
    }

    private fun clickTag(root: View, tag: String) {
        val v = findTag(root, tag) ?: error("클릭할 뷰를 찾을 수 없음: $tag")
        v.performClick()
        idle()
    }

    private fun newManager(states: MutableList<BillingManager.State> = mutableListOf()): BillingManager =
        BillingManager(ctx, object : BillingManager.Listener {
            override fun onBillingStateChanged(state: BillingManager.State) {
                states.add(state)
            }
        })

    // ───────────── AdFreeStore · BillingManager 단위 ─────────────

    @Test
    fun productId_andDefaultPrice_matchPlayConsoleItem() {
        assertEquals("remove_ads", AdFreeStore.PRODUCT_ID)
        assertEquals("₩2,900", AdFreeStore.DEFAULT_PRICE)
    }

    @Test
    fun adFreeStore_roundTrip_persistsPurchaseToken_andNewManagerReadsCache() {
        assertFalse(AdFreeStore.isAdFree(ctx))
        assertNull(AdFreeStore.purchaseToken(ctx))

        AdFreeStore.setAdFree(ctx, true, "tok-persist-1")
        assertTrue(AdFreeStore.isAdFree(ctx))
        assertEquals("tok-persist-1", AdFreeStore.purchaseToken(ctx))

        // 새 매니저(재시작)도 캐시를 그대로 읽는다.
        val fresh = newManager()
        assertTrue("캐시된 광고 제거 상태로 시작", fresh.state.adFree)
        assertEquals(AdFreeStore.DEFAULT_PRICE, fresh.state.priceText)
        fresh.destroy()

        AdFreeStore.setAdFree(ctx, false)
        assertFalse(AdFreeStore.isAdFree(ctx))
        assertNull("환불·취소 시 구매 토큰 제거", AdFreeStore.purchaseToken(ctx))
    }

    @Test
    fun manager_robolectricEnv_startDoesNotCrash_andReportsUnavailable() {
        val states = ArrayList<BillingManager.State>()
        val m = newManager(states)
        assertEquals(BillingManager.Status.IDLE, m.state.status)
        assertEquals("₩2,900", m.state.priceText)

        m.start()
        assertEquals(BillingManager.Status.UNAVAILABLE, m.state.status)
        assertFalse(m.state.connected)
        assertFalse(m.state.adFree)
        assertTrue(states.isNotEmpty())

        // Play 미연결 환경에서 복귀·복원·파괴 호출이 모두 크래시 없이 끝난다.
        m.onResume()
        m.restore()
        assertEquals(BillingManager.Status.UNAVAILABLE, m.state.status)
        m.destroy()
    }

    @Test
    fun manager_restore_usesCachedPurchase_whenPlayUnavailable() {
        AdFreeStore.setAdFree(ctx, true, "tok-cached")
        val m = newManager()
        assertTrue(m.state.adFree)
        m.start()
        m.restore()
        assertEquals(BillingManager.Status.RESTORED, m.state.status)
        assertTrue(m.state.adFree)
        m.destroy()
    }

    @Test
    fun manager_simulatedPurchase_setsAdFree_andCachesToken() {
        val states = ArrayList<BillingManager.State>()
        val m = newManager(states)
        m.start()
        m.simulatePurchasesUpdatedForTest(ok(), listOf(purchase(token = "tok-purchased")))
        assertEquals(BillingManager.Status.PURCHASED, m.state.status)
        assertTrue(m.state.adFree)
        assertTrue(AdFreeStore.isAdFree(ctx))
        assertEquals("tok-purchased", AdFreeStore.purchaseToken(ctx))
        assertTrue(states.any { it.status == BillingManager.Status.PURCHASED && it.adFree })
        m.destroy()
    }

    @Test
    fun manager_simulatedPending_doesNotRemoveAds() {
        val m = newManager()
        m.start()
        m.simulatePurchasesUpdatedForTest(ok(), listOf(purchase(state = 4, token = "tok-pending")))
        assertEquals(BillingManager.Status.PENDING, m.state.status)
        assertFalse(m.state.adFree)
        assertFalse(AdFreeStore.isAdFree(ctx))
        m.destroy()
    }

    @Test
    fun manager_userCanceled_andError_setStatusWithoutAdFree() {
        val m = newManager()
        m.start()
        m.simulatePurchasesUpdatedForTest(code(BillingClient.BillingResponseCode.USER_CANCELED), emptyList())
        assertEquals(BillingManager.Status.CANCELED, m.state.status)
        assertFalse(m.state.adFree)

        m.simulatePurchasesUpdatedForTest(code(BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE), emptyList())
        assertEquals(BillingManager.Status.FAILED, m.state.status)
        assertFalse(m.state.adFree)
        m.destroy()
    }

    @Test
    fun manager_otherProductPurchase_isIgnored() {
        val m = newManager()
        m.start()
        m.simulatePurchasesUpdatedForTest(ok(), listOf(purchase(productId = "other_item")))
        assertEquals(BillingManager.Status.FAILED, m.state.status)
        assertFalse(m.state.adFree)
        assertFalse(AdFreeStore.isAdFree(ctx))
        m.destroy()
    }

    @Test
    fun manager_priceText_usesLiveFormattedPriceFromPlay() {
        val m = newManager()
        m.start()
        m.simulateProductPriceForTest("$1.99")
        assertEquals("$1.99", m.state.priceText)
        assertTrue(m.state.productReady)

        m.simulateConnectedForTest("₩2,900")
        assertEquals(BillingManager.Status.CONNECTED, m.state.status)
        assertEquals("₩2,900", m.state.priceText)
        m.destroy()
    }

    @Test
    fun manager_queryPurchases_withOwnedProduct_restoresAdFree() {
        val m = newManager()
        m.start()
        m.simulatePurchaseQueryForTest(ok(), listOf(purchase(token = "tok-restore")), manual = true)
        assertEquals(BillingManager.Status.RESTORED, m.state.status)
        assertTrue(m.state.adFree)
        assertEquals("tok-restore", AdFreeStore.purchaseToken(ctx))
        m.destroy()
    }

    @Test
    fun manager_queryPurchases_withEmptyList_afterRefundShowsAdsAgain() {
        AdFreeStore.setAdFree(ctx, true, "tok-old")
        val m = newManager()
        m.start()
        assertTrue(m.state.adFree)

        m.simulatePurchaseQueryForTest(ok(), emptyList(), manual = true)
        assertFalse("환불·취소 확인 시 광고 제거 해제", m.state.adFree)
        assertFalse(AdFreeStore.isAdFree(ctx))
        assertEquals(BillingManager.Status.RESTORE_EMPTY, m.state.status)
        m.destroy()
    }

    @Test
    fun manager_restoreWithoutCache_inTestEnv_reportsUnavailable() {
        val m = newManager()
        m.restore()
        assertEquals(BillingManager.Status.UNAVAILABLE, m.state.status)
        assertFalse(m.state.adFree)
        m.destroy()
    }

    @Test
    fun purchaseJson_parsesProductIdStateAndToken() {
        val p = purchase(token = "tok-parse")
        assertTrue(p.products.contains("remove_ads"))
        assertEquals(Purchase.PurchaseState.PURCHASED, p.purchaseState)
        assertEquals("tok-parse", p.purchaseToken)
        assertFalse(p.isAcknowledged)
    }

    @Test
    fun latestForTest_tracksCreatedManager_andClearsOnDestroy() {
        val m = newManager()
        assertTrue(BillingManager.latestForTest === m)
        assertNotNull(BillingManager.latestForTest)
        m.destroy()
        assertNull(BillingManager.latestForTest)
    }

    // ───────────── Billing 8.3.0 · 버전 검증 ─────────────

    @Test
    fun billingLibrary_is8_3_0_andExposes8xApi() {
        // 런타임에 실제로 로드된 Billing 라이브러리 버전
        assertEquals("8.3.0", com.android.billingclient.BuildConfig.VERSION_NAME)
        // 8.x에서 새로 생긴 QueryProductDetailsResult — 7.x에는 없는 클래스다.
        val queryResult = Class.forName("com.android.billingclient.api.QueryProductDetailsResult")
        assertNotNull(queryResult.getMethod("getProductDetailsList"))
        // 8.x 1회성 상품 오퍼 목록과 offerToken
        val details = Class.forName("com.android.billingclient.api.ProductDetails")
        assertNotNull(details.getMethod("getOneTimePurchaseOfferDetailsList"))
        val offer = Class.forName("com.android.billingclient.api.ProductDetails\$OneTimePurchaseOfferDetails")
        assertNotNull(offer.getMethod("getOfferToken"))
        assertNotNull(offer.getMethod("getFormattedPrice"))
        // 8.x 자동 재연결·1회성 상품 pending 구매 파라미터
        val builder = Class.forName("com.android.billingclient.api.BillingClient\$Builder")
        assertNotNull(builder.getMethod("enableAutoServiceReconnection"))
        assertNotNull(Class.forName("com.android.billingclient.api.PendingPurchasesParams"))

        // BillingManager 가 8.x API 를 실제로 쓰는지(소스 기준)
        val manager = File(projectRoot(), "app/src/main/java/com/jootaanim/pedometer/BillingManager.kt")
            .readText(Charsets.UTF_8)
        assertTrue(manager.contains("QueryProductDetailsResult"))
        assertTrue(manager.contains("oneTimePurchaseOfferDetailsList"))
        assertTrue(manager.contains("enableAutoServiceReconnection()"))
        assertTrue(manager.contains("setOfferToken("))

        // build.gradle: billing-ktx 8.3.0, 7.1.1 0건
        val gradle = File(projectRoot(), "app/build.gradle.kts").readText(Charsets.UTF_8)
        assertTrue(gradle.contains("com.android.billingclient:billing-ktx:8.3.0"))
        assertFalse("7.1.1 흔적 없음", gradle.contains("billing-ktx:7.1.1"))

        // 버전: v1.0.0 (versionCode 1)
        assertEquals("1.0.0", BuildConfig.VERSION_NAME)
        assertEquals(1, BuildConfig.VERSION_CODE)
    }

    /** DEX 문자열 검사 — 빌드된 APK/AAB/DEX 가 있으면 그 안에 "8.3.0"이 있고 "7.1.1"이 0건인지 확인한다. */
    @Test
    fun dexContainsBilling8_3_0_andNo7_1_1() {
        val root = projectRoot()
        val dexBlobs = ArrayList<Pair<String, ByteArray>>()

        fun scanFile(f: File) {
            if (!f.isFile || f.length() < 1000) return
            val lower = f.name.lowercase()
            try {
                if (lower.endsWith(".apk") || lower.endsWith(".aab") || lower.endsWith(".zip")) {
                    ZipFile(f).use { zip ->
                        val entries = zip.entries()
                        while (entries.hasMoreElements()) {
                            val e = entries.nextElement()
                            if (e.name.endsWith(".dex")) {
                                zip.getInputStream(e).use { ins ->
                                    val out = ByteArrayOutputStream()
                                    ins.copyTo(out)
                                    dexBlobs.add("${f.name}/${e.name}" to out.toByteArray())
                                }
                            }
                        }
                    }
                } else if (lower.endsWith(".dex")) {
                    dexBlobs.add(f.name to f.readBytes())
                }
            } catch (_: Throwable) {
                // 깨진 중간 산출물은 건너뛴다
            }
        }

        // app/build 아래의 DEX·APK·AAB — 병합 DEX(큰 dex)와 outputs
        File(root, "app/build").walkTopDown().forEach { f ->
            if (!f.isFile) return@forEach
            val n = f.name.lowercase()
            val len = f.length()
            if (n.endsWith(".apk") || n.endsWith(".aab")) {
                scanFile(f)
            } else if (n.endsWith(".dex") && len > 200_000) {
                scanFile(f)
            }
        }
        val downloads = File("/workspace/downloads")
        if (downloads.isDirectory) {
            downloads.listFiles()
                ?.filter { it.name.startsWith("pedometer-v1.0.0") && (it.name.endsWith(".apk") || it.name.endsWith(".aab")) }
                ?.forEach { scanFile(it) }
        }

        println("DEX_SCAN blobs=${dexBlobs.size} " + dexBlobs.joinToString { it.first })
        if (dexBlobs.isEmpty()) {
            // 단위 테스트만 먼저 도는 CI(클린 체크아웃)에서는 아직 DEX가 없다 — 라이브러리 버전으로 대체 확인한다.
            assertEquals("8.3.0", com.android.billingclient.BuildConfig.VERSION_NAME)
            return
        }
        assertTrue("DEX 안에 Billing 8.3.0 문자열이 있다 (${dexBlobs.size} dex)", dexBlobs.any { (_, b) ->
            String(b, Charsets.ISO_8859_1).contains("8.3.0")
        })
        assertTrue("DEX 안에 billing@@8.3.0 마커가 있다", dexBlobs.any { (_, b) ->
            String(b, Charsets.ISO_8859_1).contains("billing@@8.3.0")
        })
        val hits711 = dexBlobs.filter { (_, b) ->
            val t = String(b, Charsets.ISO_8859_1)
            t.contains("7.1.1") || t.contains("billing@@7.1.1")
        }.map { it.first }
        assertTrue("DEX 안에 7.1.1 이 0건: $hits711", hits711.isEmpty())
    }

    // ───────────── 설정 탭 '광고 제거' 카드 ─────────────

    @Test
    fun settings_removeAdsCard_showsDefaultPriceRestoreAndFallback_noCrash() {
        val act = launchMain()
        assertTrue("스토어 빌드는 결제 사용", act.resources.getBoolean(R.bool.billing_enabled))
        // 오늘 탭에는 결제 카드가 없다
        assertNull(findTag(act.window.decorView, "remove_ads_card"))

        clickTag(act.window.decorView, "tab_settings")
        assertNotNull(findTag(act.window.decorView, "remove_ads_card"))
        assertTrue(allTexts(act).contains("광고 제거"))
        assertEquals("광고 제거 · ₩2,900", textOf(act, "remove_ads_price_btn"))
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_price_btn").visibility)
        assertEquals("구매 복원", textOf(act, "remove_ads_restore_btn"))
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_restore_btn").visibility)
        assertEquals(View.GONE, requireTag(act, "remove_ads_badge").visibility)
        assertTrue(textOf(act, "remove_ads_sub").contains("영구히"))
        assertTrue(textOf(act, "remove_ads_play_note").contains("Google Play"))
        // Play 스토어가 없는 Robolectric 에서는 연결할 수 없다는 안내만 남는다(크래시 0건)
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_status").visibility)
        assertEquals("Google Play 스토어에 연결할 수 없어요. 잠시 후 다시 시도해 주세요.", textOf(act, "remove_ads_status"))
        assertFalse(act.billing.state.connected)
        assertFalse(act.billing.state.productReady)
        assertFalse(act.billing.state.adFree)
        assertEquals(BillingManager.Status.UNAVAILABLE, act.billing.state.status)

        // 버튼을 눌러도 예외 없이 안내 상태를 유지한다
        clickTag(act.window.decorView, "remove_ads_price_btn")
        assertEquals(BillingManager.Status.UNAVAILABLE, act.billing.state.status)
        clickTag(act.window.decorView, "remove_ads_restore_btn")
        assertEquals(BillingManager.Status.UNAVAILABLE, act.billing.state.status)
        assertFalse(AdFreeStore.isAdFree(act))
        act.finish()
    }

    @Test
    fun formattedPriceFromPlay_isShownOnButton() {
        val act = launchMain()
        clickTag(act.window.decorView, "tab_settings")
        act.billing.simulateProductPriceForTest("$2.99")
        idle()
        assertEquals("광고 제거 · $2.99", textOf(act, "remove_ads_price_btn"))
        assertTrue(act.billing.state.productReady)
        act.finish()
    }

    // ───────────── 구매 → 즉시 배너 숨김 · 배지 · 재시작 유지 ─────────────

    @Test
    fun purchase_hidesBannerImmediately_blocksReload_showsBadge_persistsAndSurvivesRelaunch() {
        val act = launchMain()
        layoutActivity(act)
        // 배너가 떠 있던 상태를 흉내 낸다(테스트 환경에서는 AdMob SDK를 부르지 않음)
        act.showMockBanner(60)
        assertEquals(View.VISIBLE, requireTag(act, "banner_slot").visibility)
        val container = requireTag(act, "banner_ad_container") as FrameLayout
        assertTrue(container.childCount > 0)

        clickTag(act.window.decorView, "tab_settings")
        act.billing.simulatePurchasesUpdatedForTest(ok(), listOf(purchase(token = "tok-purchase-001")))
        idle()

        assertTrue(act.billing.state.adFree)
        assertEquals(BillingManager.Status.PURCHASED, act.billing.state.status)
        assertTrue(AdFreeStore.isAdFree(act))
        assertEquals("tok-purchase-001", AdFreeStore.purchaseToken(act))
        assertEquals("구매 완료 안내 토스트", "광고 제거가 완료됐어요.", ShadowToast.getTextOfLatestToast())

        // 즉시 배너 슬롯 숨김 + 배너 뷰 제거(destroy, 여백 복구)
        assertEquals(View.GONE, requireTag(act, "banner_slot").visibility)
        assertEquals(0, container.childCount)
        assertNull(act.bannerAdView)

        // 재로드 차단 — 로드 콜백이 와도, 모의 배너를 다시 펼쳐도 표시되지 않는다
        act.handleBannerLoaded()
        assertEquals(View.GONE, requireTag(act, "banner_slot").visibility)
        act.showMockBanner(60)
        assertEquals(View.GONE, requireTag(act, "banner_slot").visibility)

        // 설정 카드: 완료 배지 표시, 가격 버튼 숨김
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_badge").visibility)
        assertEquals("광고 제거 완료 ✓", textOf(act, "remove_ads_badge"))
        assertEquals(View.GONE, requireTag(act, "remove_ads_price_btn").visibility)
        assertEquals("광고가 더 이상 표시되지 않아요.", textOf(act, "remove_ads_sub"))
        assertEquals("광고 제거가 완료됐어요.", textOf(act, "remove_ads_status"))
        assertTrue(allTexts(act).contains("광고 제거 완료 ✓"))
        // 구매 복원 버튼은 계속 보인다
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_restore_btn").visibility)
        act.finish()

        // 앱을 껐다 켜도(재시작) 캐시로 광고 숨김 유지 — 배너 슬롯은 GONE
        val again = launchMain()
        assertTrue(again.billing.state.adFree)
        assertTrue(again.adsRemoved)
        assertEquals(View.GONE, requireTag(again, "banner_slot").visibility)
        clickTag(again.window.decorView, "tab_settings")
        assertEquals(View.VISIBLE, requireTag(again, "remove_ads_badge").visibility)
        assertEquals(View.GONE, requireTag(again, "remove_ads_price_btn").visibility)
        again.finish()
    }

    @Test
    fun cachedAdFree_removesBannerAtLaunch_andBlocksReload() {
        AdFreeStore.setAdFree(ctx, true, "tok-cached")
        idle()
        val act = launchMain()
        assertTrue(act.adsRemoved)
        assertEquals(View.GONE, requireTag(act, "banner_slot").visibility)

        // 로드가 끝나거나 모의 배너가 와도 다시 표시되지 않는다
        act.handleBannerLoaded()
        assertEquals(View.GONE, requireTag(act, "banner_slot").visibility)
        act.showMockBanner(60)
        assertEquals(View.GONE, requireTag(act, "banner_slot").visibility)

        clickTag(act.window.decorView, "tab_settings")
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_badge").visibility)
        assertEquals(View.GONE, requireTag(act, "remove_ads_price_btn").visibility)
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_restore_btn").visibility)
        act.finish()
    }

    @Test
    fun pendingPurchase_showsPendingMessage_andKeepsAds() {
        val act = launchMain()
        clickTag(act.window.decorView, "tab_settings")
        act.billing.simulatePurchasesUpdatedForTest(ok(), listOf(purchase(token = "tok-pending", state = 4)))
        idle()
        assertFalse(act.billing.state.adFree)
        assertEquals(BillingManager.Status.PENDING, act.billing.state.status)
        assertEquals("결제를 승인하고 있어요. 승인되면 광고가 자동으로 사라져요.", textOf(act, "remove_ads_status"))
        assertEquals(View.GONE, requireTag(act, "remove_ads_badge").visibility)
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_price_btn").visibility)
        assertFalse(AdFreeStore.isAdFree(act))
        act.finish()
    }

    @Test
    fun canceledPurchase_showsCanceledMessage() {
        val act = launchMain()
        clickTag(act.window.decorView, "tab_settings")
        act.billing.simulatePurchasesUpdatedForTest(
            code(BillingClient.BillingResponseCode.USER_CANCELED), emptyList()
        )
        idle()
        assertFalse(act.billing.state.adFree)
        assertEquals(BillingManager.Status.CANCELED, act.billing.state.status)
        assertEquals("결제가 취소됐어요.", textOf(act, "remove_ads_status"))
        act.finish()
    }

    @Test
    fun restoreWithCachedPurchase_reportsRestored() {
        AdFreeStore.setAdFree(ctx, true, "tok-restore")
        idle()
        val act = launchMain()
        clickTag(act.window.decorView, "tab_settings")
        clickTag(act.window.decorView, "remove_ads_restore_btn")
        assertEquals(BillingManager.Status.RESTORED, act.billing.state.status)
        assertTrue(act.billing.state.adFree)
        assertEquals("기존 구매를 복원했어요.", textOf(act, "remove_ads_status"))
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_badge").visibility)
        act.finish()
    }

    @Test
    fun refundedPurchase_clearsCacheAndTurnsAdsBackOn() {
        AdFreeStore.setAdFree(ctx, true, "tok-refund")
        idle()
        val act = launchMain()
        assertTrue(act.adsRemoved)
        // Play 구매 내역 조회 결과 구매가 사라진 것이 확인된다(환불·취소)
        act.billing.simulatePurchaseQueryForTest(ok(), emptyList(), manual = false)
        idle()
        assertFalse(act.billing.state.adFree)
        assertFalse(act.adsRemoved)
        assertFalse(AdFreeStore.isAdFree(act))
        clickTag(act.window.decorView, "tab_settings")
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_price_btn").visibility)
        assertEquals(View.GONE, requireTag(act, "remove_ads_badge").visibility)
        act.finish()
    }

    @Test
    fun restoreFromPlayQuery_restoresPurchaseAndHidesAds() {
        val act = launchMain()
        clickTag(act.window.decorView, "tab_settings")
        // 재설치·기기 변경 후: 캐시는 비어 있지만 Play에 구매가 남아 있다
        act.billing.simulatePurchaseQueryForTest(
            ok(),
            listOf(purchase(token = "tok-restored-002", acknowledged = true)),
            manual = true,
        )
        idle()
        assertTrue(act.billing.state.adFree)
        assertEquals(BillingManager.Status.RESTORED, act.billing.state.status)
        assertTrue(AdFreeStore.isAdFree(act))
        assertEquals("tok-restored-002", AdFreeStore.purchaseToken(act))
        assertEquals(View.GONE, requireTag(act, "banner_slot").visibility)
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_badge").visibility)
        assertEquals("기존 구매를 복원했어요.", textOf(act, "remove_ads_status"))
        act.finish()
    }

    @Test
    fun restoreQuery_empty_showsNoPurchaseMessage() {
        val act = launchMain()
        clickTag(act.window.decorView, "tab_settings")
        act.billing.simulatePurchaseQueryForTest(ok(), emptyList(), manual = true)
        idle()
        assertFalse(act.billing.state.adFree)
        assertEquals(BillingManager.Status.RESTORE_EMPTY, act.billing.state.status)
        assertEquals("복원할 구매 내역이 없어요.", textOf(act, "remove_ads_status"))
        assertEquals(View.VISIBLE, requireTag(act, "remove_ads_price_btn").visibility)
        act.finish()
    }

    @Test
    fun pendingQuery_showsPendingMessage() {
        val act = launchMain()
        clickTag(act.window.decorView, "tab_settings")
        act.billing.simulatePurchaseQueryForTest(
            ok(),
            listOf(purchase(token = "tok-pending-query", state = 4)),
            manual = false,
        )
        idle()
        assertFalse(act.billing.state.adFree)
        assertEquals(BillingManager.Status.PENDING, act.billing.state.status)
        assertEquals("결제를 승인하고 있어요. 승인되면 광고가 자동으로 사라져요.", textOf(act, "remove_ads_status"))
        act.finish()
    }

    // ───────────── 10개 언어 결제 문자열 ─────────────

    @Test
    fun billingStrings_existInAllTenLocales_andAreTranslated() {
        val en = localized("en")
        for (tag in locales) {
            val c = localized(tag)
            for (id in billingStrings) {
                assertTrue("non-blank $tag ${c.resources.getResourceEntryName(id)}", c.getString(id).isNotBlank())
            }
            assertTrue("button has price $tag", c.getString(R.string.remove_ads_button, "₩2,900").contains("₩2,900"))
            if (tag != "en") {
                for (id in listOf(
                    R.string.remove_ads_title, R.string.remove_ads_button,
                    R.string.remove_ads_done_badge, R.string.remove_ads_restore,
                )) {
                    assertTrue(
                        "translated $tag ${c.resources.getResourceEntryName(id)}",
                        c.getString(id) != en.getString(id),
                    )
                }
            }
            for (id in billingStrings) {
                assertFalse("banned $tag", containsBanned(c.getString(id)))
            }
        }
        // 한국어 대표 문구
        val ko = localized("ko")
        assertEquals("광고 제거", ko.getString(R.string.remove_ads_title))
        assertEquals("광고 제거 완료 ✓", ko.getString(R.string.remove_ads_done_badge))
        assertEquals("구매 복원", ko.getString(R.string.remove_ads_restore))
    }

    @Test
    fun billingStrings_sameKeysInAllTenLocaleFiles() {
        val res = File(projectRoot(), "app/src/main/res")
        fun keys(f: File): Set<String> = Regex("<string name=\"([^\"]+)\"").findAll(f.readText(Charsets.UTF_8))
            .map { it.groupValues[1] }.toSet()
        val baseKeys = keys(File(res, "values/strings.xml"))
        val untranslated = setOf(
            "privacy_policy_url", "contact_url", "admob_banner_unit_id",
            "app_version_label", "operator_name", "contact_email", "app_package",
        )
        val translatable = baseKeys - untranslated
        val billingKeys = listOf(
            "remove_ads_title", "remove_ads_sub", "remove_ads_button", "remove_ads_done_badge",
            "remove_ads_done_sub", "remove_ads_restore", "remove_ads_play_note",
            "remove_ads_status_connecting", "remove_ads_status_connected",
            "remove_ads_status_unavailable", "remove_ads_status_product_unavailable",
            "remove_ads_status_purchasing", "remove_ads_status_pending",
            "remove_ads_status_purchased", "remove_ads_status_restored",
            "remove_ads_status_restore_empty", "remove_ads_status_canceled",
            "remove_ads_status_failed", "remove_ads_status_already_owned",
        )
        assertTrue(baseKeys.containsAll(billingKeys))
        assertEquals(19, billingKeys.size)
        for (d in listOf(
            "values-ko", "values-ja", "values-zh-rTW", "values-es", "values-pt-rBR",
            "values-de", "values-fr", "values-in", "values-vi",
        )) {
            val k = keys(File(res, "$d/strings.xml"))
            assertTrue("$d has billing keys", k.containsAll(billingKeys))
            assertEquals("$d same keys as default", translatable, k)
        }
    }

    @Test
    fun removeAdsBannerSource_guardsReloadAndDestroysAdView() {
        val main = File(projectRoot(), "app/src/main/java/com/jootaanim/pedometer/MainActivity.kt")
            .readText(Charsets.UTF_8)
        assertTrue("기존 AdView destroy", main.contains("ad.destroy()"))
        assertTrue("배너 컨테이너 정리", main.contains("bannerAdContainer.removeAllViews()"))
        assertTrue("배너 로드 차단", main.contains("if (adsRemoved || AdFreeStore.isAdFree(this))"))
    }

    @Test
    fun privacyPolicy_documentsInAppPurchase() {
        val html = File(projectRoot(), "docs/privacy-policy.html").readText(Charsets.UTF_8)
        assertTrue(html.contains("remove_ads"))
        assertTrue(html.contains("인앱 결제"))
        assertTrue(html.contains("Google Play"))
        assertTrue(html.contains("com.android.vending.BILLING"))
        assertTrue(html.contains("1.0.0"))
    }
}
