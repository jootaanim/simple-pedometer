package com.jootaanim.pedometer

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.test.core.app.ApplicationProvider
import com.google.android.gms.ads.RequestConfiguration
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
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowToast
import java.io.File
import java.util.Locale

/**
 * v1.0.2 — 가이드 13번 · 14번 · 15번 · 16번 일괄 적용 검증.
 *  · 13번: `MobileAds.initialize(...)` 직전에 `MobileAds.setRequestConfiguration(adRequestConfiguration())` —
 *          `MAX_AD_CONTENT_RATING_G` (18세 이상 성인 광고 제외)
 *  · 14번: 설정 탭 제일 위(헤더 바로 아래 첫 카드)에 ‘앱 공유하기’(ACTION_SEND) · ‘개발자의 다른 앱 보기’(ACTION_VIEW)
 *  · 15번: 모든 화면 헤더의 i(정보) · 문의 버튼 제거 — 문의하기는 설정 탭의 ‘문의하기 · 앱 정보’ 행에서만 연다
 *  · 16번: 설정의 불필요한 회색 부제(공유·다른 앱·CSV·개인정보처리방침 행) 제거, 꼭 필요한 설명만 유지
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Rule13To16Test {

    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")
    private val storeUrl = "https://play.google.com/store/apps/details?id=com.jootaanim.pedometer"
    private val devPageUrl = "https://jootaanim.github.io/"

    @Before
    fun setUp() {
        ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        shadowOf(ctx as Application).grantPermissions(Manifest.permission.ACTIVITY_RECOGNITION)
    }

    @After
    fun tearDown() {
        ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
        try {
            ShadowDialog.getLatestDialog()?.dismiss()
        } catch (_: Throwable) {
        }
    }

    private fun idle(rounds: Int = 3) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun launchMain(): MainActivity {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    private fun decor(act: MainActivity): View = act.window.decorView

    private fun requireTag(act: MainActivity, tag: String): View =
        findTagIn(decor(act), tag) ?: error("뷰를 찾을 수 없음: $tag")

    private fun click(act: MainActivity, tag: String) {
        val v = requireTag(act, tag)
        assertTrue("clickable: $tag", v.isClickable)
        v.performClick()
        idle()
    }

    private fun layoutFull(act: MainActivity, w: Int = 1080, h: Int = 1920) {
        val d = decor(act)
        d.measure(
            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY),
        )
        d.layout(0, 0, w, h)
        idle(2)
    }

    private fun textsIn(v: View): List<String> {
        val out = ArrayList<String>()
        fun walk(view: View) {
            if (view is TextView && !view.text.isNullOrEmpty()) out.add(view.text.toString())
            if (view is ViewGroup) for (i in 0 until view.childCount) walk(view.getChildAt(i))
        }
        walk(v)
        return out
    }

    private fun allTexts(act: MainActivity): List<String> = textsIn(decor(act))

    private fun localized(tag: String): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }

    private fun projectRoot(): File {
        var dir: File? = File("").absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile) return dir
            dir = dir.parentFile
        }
        return File("").absoluteFile
    }

    // ───────────── 가이드 13번: 18세 이상 성인 광고 제외 (G 등급 상한) ─────────────

    @Test
    fun rule13_adRequestConfiguration_isGOnly_andAppliedRightBeforeInitialize() {
        val act = launchMain()
        val config = act.adRequestConfiguration()
        assertEquals(RequestConfiguration.MAX_AD_CONTENT_RATING_G, config.maxAdContentRating)
        assertEquals("G", config.maxAdContentRating)

        // MainActivity 소스 — setRequestConfiguration 이 MobileAds.initialize 보다 먼저(바로 직전) 호출된다.
        val src = File(projectRoot(), "app/src/main/java/com/jootaanim/pedometer/MainActivity.kt")
            .readText(Charsets.UTF_8)
        val setIdx = src.indexOf("MobileAds.setRequestConfiguration(")
        val initIdx = src.indexOf("MobileAds.initialize(this)")
        assertTrue("setRequestConfiguration 호출이 있다", setIdx >= 0)
        assertTrue("MobileAds.initialize 호출이 있다", initIdx >= 0)
        assertTrue("setRequestConfiguration 이 initialize 직전에 호출된다", setIdx < initIdx)
        val between = src.substring(setIdx, initIdx)
        assertEquals(
            "setRequestConfiguration 인자는 곧바로 adRequestConfiguration() 이어야 한다",
            "adRequestConfiguration())",
            between.removePrefix("MobileAds.setRequestConfiguration(").trim(),
        )
        // adRequestConfiguration() 안에 G 등급 상한이 있다
        val fnStart = src.indexOf("internal fun adRequestConfiguration()")
        assertTrue(fnStart >= 0)
        val fnEnd = src.indexOf("private fun setupBanner()", fnStart)
        assertTrue(fnEnd > fnStart)
        val fnBody = src.substring(fnStart, fnEnd)
        assertTrue(fnBody.contains("MAX_AD_CONTENT_RATING_G"))
        assertTrue(fnBody.contains("setMaxAdContentRating"))
        assertFalse("PG 등 완화 등급 없음", fnBody.contains("MAX_AD_CONTENT_RATING_PG"))
    }

    // ───────────── 가이드 14번: 설정 제일 위 ‘앱 공유하기’ · ‘개발자의 다른 앱 보기’ ─────────────

    @Test
    fun rule14_shareAndMoreCard_isFirstCardRightUnderSettingsTop() {
        val act = launchMain()
        click(act, "tab_settings")

        val col = requireTag(act, "settings_screen") as ViewGroup
        // 맨 위: ‘앱 공유 · 더 보기’ 섹션 제목 → 바로 아래 첫 카드가 공유 · 더 보기 카드
        assertEquals(
            "앱 공유 · 더 보기",
            (col.getChildAt(0) as TextView).text.toString(),
        )
        assertEquals("settings_share_more_card", col.getChildAt(1).tag)
        val cardTags = (0 until col.childCount)
            .mapNotNull { col.getChildAt(it).tag as? String }
            .filter { it.endsWith("_card") }
        assertEquals("맨 위 카드", "settings_share_more_card", cardTags.first())
        assertTrue(cardTags.indexOf("settings_share_more_card") < cardTags.indexOf("measure_card"))
        assertTrue(cardTags.indexOf("settings_share_more_card") < cardTags.indexOf("goal_card"))
        assertTrue(cardTags.indexOf("settings_share_more_card") < cardTags.indexOf("display_card"))
        assertTrue(cardTags.indexOf("settings_share_more_card") < cardTags.indexOf("data_card"))
        assertTrue(cardTags.indexOf("settings_share_more_card") < cardTags.indexOf("about_card"))

        val share = requireTag(act, "btn_share_app") as ViewGroup
        val more = requireTag(act, "btn_dev_apps") as ViewGroup
        // 회색 부제 없이 제목 + 화살표만
        assertEquals(listOf("앱 공유하기", "›"), textsIn(share))
        assertEquals(listOf("개발자의 다른 앱 보기", "›"), textsIn(more))
        assertTrue(share.isClickable)
        assertTrue(more.isClickable)

        layoutFull(act)
        assertTrue("공유 행 높이=${share.height}", share.height in act.dp(46f)..act.dp(64f))
        assertTrue("다른 앱 행 높이=${more.height}", more.height in act.dp(46f)..act.dp(64f))
    }

    @Test
    fun rule14_shareAppButton_opensSystemShareSheetWithNameTaglineAndStoreUrl() {
        val act = launchMain()
        click(act, "tab_settings")
        assertNull("아직 아무 것도 열지 않았다", shadowOf(act).nextStartedActivity)

        click(act, "btn_share_app")
        val chooser = shadowOf(act).nextStartedActivity
        assertNotNull("공유 시트가 열려야 한다", chooser)
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        assertEquals("앱 공유하기", chooser.getStringExtra(Intent.EXTRA_TITLE))

        @Suppress("DEPRECATION")
        val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertNotNull("공유 시트 안에 ACTION_SEND 가 들어 있다", send)
        assertEquals(Intent.ACTION_SEND, send!!.action)
        assertEquals("text/plain", send.type)
        assertEquals("초간단만보기", send.getStringExtra(Intent.EXTRA_SUBJECT))
        val tagline = ctx.getString(R.string.share_app_tagline)
        val text = send.getStringExtra(Intent.EXTRA_TEXT)
        assertEquals("초간단만보기\n$tagline\n$storeUrl", text)
        assertTrue(text!!.contains(storeUrl))
    }

    @Test
    fun rule14_devAppsButton_opensDeveloperPageWithActionView() {
        val act = launchMain()
        click(act, "tab_settings")
        click(act, "btn_dev_apps")

        val view = shadowOf(act).nextStartedActivity
        assertNotNull("개발자 페이지가 열려야 한다", view)
        assertEquals(Intent.ACTION_VIEW, view.action)
        assertEquals(devPageUrl, view.dataString)
    }

    @Test
    fun rule14_activityNotFound_isCaughtAndShownAsToast() {
        val act = launchMain()
        click(act, "tab_settings")
        // 공유 시트/브라우저를 받을 앱이 하나도 없게 만든다 → startActivity 가 ActivityNotFoundException
        shadowOf(act.application).checkActivities(true)

        click(act, "btn_share_app")
        assertEquals("공유할 앱을 찾을 수 없어요", ShadowToast.getTextOfLatestToast())

        click(act, "btn_dev_apps")
        assertEquals("브라우저를 열지 못했어요.", ShadowToast.getTextOfLatestToast())
        assertEquals("화면은 그대로 살아 있다", MainActivity.TAB_SETTINGS, act.tab)
    }

    @Test
    fun rule14_strings_allTenLocales_translatedAndFormatted() {
        val ko = localized("ko")
        assertEquals("앱 공유하기", ko.getString(R.string.btn_share_app))
        assertEquals("개발자의 다른 앱 보기", ko.getString(R.string.btn_dev_apps))
        assertEquals("앱 공유 · 더 보기", ko.getString(R.string.section_share_more))

        for (tag in locales) {
            val c = localized(tag)
            for (id in listOf(
                R.string.section_share_more, R.string.btn_share_app, R.string.btn_dev_apps,
                R.string.share_app_tagline, R.string.share_app_message, R.string.share_app_chooser_title,
                R.string.toast_share_app_failed,
            )) {
                assertTrue("non-blank $tag", c.getString(id).isNotBlank())
            }
            // 링크는 번역하지 않는다 — 모든 언어에서 같은 값
            assertEquals("play_store_url $tag", storeUrl, c.getString(R.string.play_store_url))
            assertEquals("dev_page_url $tag", devPageUrl, c.getString(R.string.dev_page_url))
            // 앱 이름·간단 소개·Play 스토어 링크 세 가지가 그대로 들어간 공유 문구
            val name = c.getString(R.string.app_name)
            val msg = c.getString(
                R.string.share_app_message, name, c.getString(R.string.share_app_tagline), storeUrl
            )
            assertEquals("$name\n${c.getString(R.string.share_app_tagline)}\n$storeUrl", msg)
            assertTrue("store url in message $tag", msg.contains(storeUrl))
            if (tag != "ko") {
                assertFalse("btn_share_app translated $tag", c.getString(R.string.btn_share_app) == "앱 공유하기")
                assertFalse("btn_dev_apps translated $tag", c.getString(R.string.btn_dev_apps) == "개발자의 다른 앱 보기")
            }
            if (tag != "en") {
                assertFalse("btn_share_app not English $tag", c.getString(R.string.btn_share_app) == "Share app")
            }
        }
        val en = localized("en")
        assertEquals("Share app", en.getString(R.string.btn_share_app))
        assertEquals("See developer's other apps", en.getString(R.string.btn_dev_apps))
    }

    // ───────────── 가이드 15번: 헤더 i(정보) · 문의 버튼 없음 ─────────────

    @Test
    fun rule15_noHeaderInfoOrContactButton_onAnyTab() {
        val act = launchMain()

        // 헤더는 앱 이름·부제 묶음 하나 — 오른쪽 위 i 버튼이 없다.
        val header = requireTag(act, "header_row") as ViewGroup
        assertEquals("헤더 자식은 제목 묶음 하나", 1, header.childCount)
        assertNull(findTagIn(decor(act), "header_info"))
        val headerTexts = textsIn(header)
        assertTrue(headerTexts.contains("초간단만보기"))
        assertTrue(headerTexts.contains("GPS 없이 배터리 절약 · 배너 광고만"))
        assertTrue("헤더에 i·문의 버튼 없음: $headerTexts", headerTexts.none { it == "i" || it == "ⓘ" || it == "문의" || it == "문의하기" })

        // 모든 탭에서 헤더 i 버튼이 없다.
        for (tab in listOf("tab_today", "tab_history", "tab_settings")) {
            click(act, tab)
            assertNull("$tab 헤더 i 없음", findTagIn(decor(act), "header_info"))
            val texts = allTexts(act)
            assertFalse("$tab 헤더에 i 버튼 없음", texts.contains("i") || texts.contains("ⓘ"))
            assertFalse("$tab 헤더에 문의 버튼 없음", texts.any { it == "문의" || it == "문의하기" })
        }

        // 문의하기 · 앱 정보는 설정 탭의 행으로만 연다.
        val settingsTexts = textsIn(requireTag(act, "settings_screen"))
        assertTrue("문의하기 · 앱 정보 행 유지", settingsTexts.contains("문의하기 · 앱 정보"))
        click(act, "row_contact")
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertNotNull("설정 행으로 문의 다이얼로그가 열린다", findTagIn(dialog.window!!.decorView, "contact_content"))

        // 소스에도 헤더 i 관련 코드가 남아 있지 않다.
        val src = File(projectRoot(), "app/src/main/java/com/jootaanim/pedometer/MainActivity.kt")
            .readText(Charsets.UTF_8)
        assertFalse("header_info 태그 제거", src.contains("header_info"))
        assertFalse("헤더 i contentDescription 제거", src.contains("header_info_desc"))
    }

    // ───────────── 가이드 16번: 설정의 불필요한 회색 부제 제거 ─────────────

    @Test
    fun rule16_settingsTab_hidesRedundantSubtitles_andKeepsEssentialDescriptions() {
        val act = launchMain()
        click(act, "tab_settings")
        val texts = allTexts(act)

        // ① CSV 내보내기처럼 제목만으로 기능을 아는 행의 회색 부제·‘무료’ 표기는 표시하지 않는다.
        assertEquals(listOf("CSV 내보내기", "›"), textsIn(requireTag(act, "row_csv_export")))
        assertFalse("옛 CSV 부제 숨김", texts.any { it.contains("모든 날짜 기록") })
        assertFalse("옛 ‘무료’ 표기 없음", texts.any { it.contains("CSV 내보내기 (무료)") })

        // ② 개인정보처리방침 같은 단순 링크 행은 제목 하나뿐 — URL 회색 부제 없음.
        assertEquals(listOf("개인정보처리방침", "›"), textsIn(requireTag(act, "row_privacy")))
        assertFalse("URL 부제 없음", texts.contains(act.getString(R.string.privacy_policy_url)))

        // ③ 공유 · 더 보기 두 행도 제목 한 줄뿐 — 부제 없음.
        assertEquals(listOf("앱 공유하기", "›"), textsIn(requireTag(act, "btn_share_app")))
        assertEquals(listOf("개발자의 다른 앱 보기", "›"), textsIn(requireTag(act, "btn_dev_apps")))

        // ④ 꼭 필요한 설명은 남긴다 — 포그라운드 알림 스위치 설명 · 문의 운영자 · 기기 저장/광고 안내 · 버전.
        for (id in listOf(
            R.string.settings_foreground_desc,
            R.string.settings_local_only, R.string.settings_admob_notice,
            R.string.settings_contact, R.string.settings_privacy, R.string.settings_version,
        )) {
            assertTrue("유지 설명: ${act.getString(id)}", texts.contains(act.getString(id)))
        }
        assertEquals("운영자 값 유지", "psdus", (requireTag(act, "row_contact_value") as TextView).text.toString())
        assertTrue("버전 유지", texts.contains("v1.0.2"))
        assertTrue("기기 보관 안내 유지", texts.any { it.contains("기기 안에만 저장") })
        assertTrue("광고 안내 유지", texts.any { it.contains("Google AdMob") })
    }

    // ───────────── 버전 · 광고 전용 · 브랜드 위생 ─────────────

    @Test
    fun version_is1_0_2_code3_andNoBillingRemains() {
        assertEquals("1.0.2", BuildConfig.VERSION_NAME)
        assertEquals(3, BuildConfig.VERSION_CODE)
        assertEquals("v1.0.2", ctx.getString(R.string.app_version_label))

        // 무료 + AdMob 광고 전용 — 인앱 결제·광고 제거 흔적 0건
        val root = projectRoot()
        val forbidden = listOf("billing", "remove_ads", "in-app purchase", "인앱 결제")
        val hits = ArrayList<String>()
        File(root, "app/src/main").walkTopDown()
            .filter { it.isFile && it.extension in setOf("kt", "java", "xml") }
            .forEach { f ->
                val t = f.readText(Charsets.UTF_8).lowercase()
                forbidden.forEach { if (t.contains(it)) hits.add("${f.name}: $it") }
            }
        assertTrue("인앱 결제 흔적: $hits", hits.isEmpty())

        // 금지 브랜드명 0건 (이번에 추가한 리소스 포함)
        val banned = listOf("토스", "toss", "피클", "pickle")
        for (tag in locales) {
            val c = localized(tag)
            for (name in listOf(
                "section_share_more", "btn_share_app", "btn_dev_apps", "share_app_tagline",
                "share_app_chooser_title", "toast_share_app_failed",
            )) {
                val id = c.resources.getIdentifier(name, "string", c.packageName)
                assertTrue("$tag $name id", id != 0)
                val v = c.getString(id)
                assertTrue("$tag $name 금지어: $v", banned.none { v.contains(it, ignoreCase = true) })
            }
        }
    }
}
