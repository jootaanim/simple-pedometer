package com.jootaanim.pedometer

import android.content.Context
import android.content.res.Configuration
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.util.Locale

/**
 * 10개 언어 리소스 · 앱 이름 · 브랜드 표기 0건 · locales_config · 실제 발급 AdMob ID 검증 · 인앱 결제(Billing/remove_ads) 0건 검증.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class BrandingAndLocaleTest {

    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")

    // 브랜드·내부명 금지 목록(대소문자 무시)
    private val banned = listOf("토스", "toss", "피클", "pickle")

    @Before
    fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun idle(rounds: Int = 2) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun localized(tag: String): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }

    private fun sourceRoot(): File {
        var dir: File? = File("").absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile) return dir
            dir = dir.parentFile
        }
        return File("").absoluteFile
    }

    private fun resDir(): File = File(sourceRoot(), "app/src/main/res")

    private fun collectTexts(v: View, out: MutableList<String>) {
        if (v is TextView && !v.text.isNullOrEmpty()) out.add(v.text.toString())
        if (v is ViewGroup) for (i in 0 until v.childCount) collectTexts(v.getChildAt(i), out)
    }

    private fun containsBanned(text: String): Boolean = banned.any { text.contains(it, ignoreCase = true) }

    // ───────────── 브랜드 표기 0건 ─────────────

    @Test
    fun noBannedBranding_inAnyLocaleStringResource() {
        val stringFields = R.string::class.java.declaredFields.map { it.getInt(null) as Int }
        assertTrue("문자열 리소스가 충분히 많다", stringFields.size > 110)
        val hits = ArrayList<String>()
        for (tag in locales) {
            val c = localized(tag)
            for (id in stringFields) {
                val value = runCatching { c.getString(id) }.getOrNull() ?: continue
                if (containsBanned(value)) hits.add("$tag: $value")
            }
        }
        assertTrue("브랜드명 흔적: $hits", hits.isEmpty())
    }

    @Test
    fun noBannedBranding_inAppSourceDocsAndStoreTexts() {
        val hits = ArrayList<String>()
        val res = resDir()
        res.walkTopDown().filter { it.isFile && it.extension == "xml" }.forEach { f ->
            if (containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        val srcRoot = sourceRoot()
        val mainSrc = File(srcRoot, "app/src/main").takeIf { it.isDirectory } ?: File(srcRoot, "src/main")
        mainSrc.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "xml") }.forEach { f ->
            if (containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        val docsDir = File(srcRoot, "docs")
        if (docsDir.isDirectory) {
            docsDir.walkTopDown().filter { it.isFile && it.extension == "html" }.forEach { f ->
                if (containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
            }
        }
        val extras = listOf(
            File(srcRoot, "README.md"),
            File("/workspace/downloads/pedometer-store-v1.0.2/playstore_listings_10lang.json"),
            File("/workspace/downloads/pedometer-store-v1.0.2/playstore_listings_10lang.md"),
            File("/workspace/downloads/pedometer-store-v1.0.2/NOTES.md"),
            File("/workspace/downloads/pedometer-store-v1.0.1/playstore_listings_10lang.json"),
            File("/workspace/downloads/pedometer-store-v1.0.1/playstore_listings_10lang.md"),
            File("/workspace/downloads/pedometer-store-v1.0.1/NOTES.md"),
        )
        for (f in extras) {
            if (f.isFile && containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        assertTrue("브랜드명 흔적: $hits", hits.isEmpty())
    }

    // ───────────── 10개 언어 ─────────────

    @Test
    fun allTenLocales_haveExactAppNameAndTranslatedUi() {
        val expectedNames = mapOf(
            "en" to "Simple Pedometer",
            "ko" to "초간단만보기",
            "ja" to "シンプル万歩計",
            "zh-TW" to "簡易計步器",
            "es" to "Podómetro Simple",
            "pt-BR" to "Pedômetro Simples",
            "de" to "Einfacher Schrittzähler",
            "fr" to "Podomètre Simple",
            "id" to "Penghitung Langkah Sederhana",
            "vi" to "Máy Đếm Bước Đơn Giản",
        )
        val ko = localized("ko")
        val requiredKeys = listOf(
            R.string.tab_today, R.string.tab_history, R.string.tab_settings,
            R.string.header_tagline, R.string.unit_steps_label, R.string.goal_percent_label,
            R.string.today_goal_remaining, R.string.today_goal_achieved_summary, R.string.today_goal_badge,
            R.string.stat_distance, R.string.stat_calories, R.string.stat_walk_time,
            R.string.time_minutes, R.string.time_hours_minutes,
            R.string.sensor_status_waiting, R.string.sensor_status_measuring,
            R.string.sensor_status_fallback, R.string.sensor_status_none,
            R.string.permission_title, R.string.permission_desc, R.string.permission_grant,
            R.string.permission_open_settings, R.string.permission_granted_toast, R.string.permission_denied_toast,
            R.string.notice_estimate,
            R.string.period_day, R.string.period_week, R.string.period_month,
            R.string.history_title_daily, R.string.history_title_weekly, R.string.history_title_monthly,
            R.string.sum_total, R.string.sum_average, R.string.sum_best, R.string.chart_goal_line,
            R.string.badges_title, R.string.badges_summary, R.string.badge_first_step, R.string.badge_goal_once,
            R.string.badge_streak_3, R.string.badge_streak_7, R.string.badge_days_7, R.string.badge_total_100k,
            R.string.goal_label, R.string.goal_change, R.string.goal_dialog_title, R.string.goal_option,
            R.string.goal_updated_toast,
            R.string.settings_section_measure, R.string.settings_foreground, R.string.settings_foreground_desc,
            R.string.settings_sensitivity, R.string.sensitivity_low, R.string.sensitivity_normal,
            R.string.sensitivity_high, R.string.settings_section_goal, R.string.settings_goal,
            R.string.settings_stride, R.string.settings_weight, R.string.settings_section_display,
            R.string.settings_language, R.string.settings_theme, R.string.theme_system, R.string.theme_light,
            R.string.theme_dark, R.string.settings_section_data, R.string.settings_csv_export,
            R.string.csv_export_success, R.string.settings_section_about, R.string.settings_contact,
            R.string.settings_privacy, R.string.settings_local_only, R.string.settings_admob_notice,
            R.string.contact_title, R.string.contact_operator_label, R.string.contact_mail,
            R.string.contact_copy_email, R.string.contact_page, R.string.widget_label,
            R.string.widget_description, R.string.widget_today_label, R.string.widget_goal_summary,
            R.string.notification_channel_name, R.string.notification_title, R.string.notification_text,
            R.string.notification_text_goal,
            R.string.section_share_more, R.string.btn_share_app, R.string.btn_dev_apps,
            R.string.share_app_tagline, R.string.share_app_message, R.string.share_app_chooser_title,
            R.string.toast_share_app_failed,
        )
        for ((tag, expected) in expectedNames) {
            val c = localized(tag)
            assertEquals("app_name $tag", expected, c.getString(R.string.app_name))
            assertTrue("app_name <= 30자 $tag", c.getString(R.string.app_name).length <= 30)
            for (id in requiredKeys) {
                assertTrue("non-blank $tag ${c.resources.getResourceEntryName(id)}", c.getString(id).isNotBlank())
            }
            assertEquals("v1.0.2", c.getString(R.string.app_version_label))
            assertTrue("pmc: $tag", c.getString(R.string.goal_option, "10,000").contains("10,000"))
            assertTrue("percent: $tag", c.getString(R.string.goal_percent_label, 62).contains("62"))
            if (tag != "en") {
                assertFalse("tab_today translated $tag", c.getString(R.string.tab_today) == "Today" && tag != "en")
                assertFalse("tab_history translated $tag", c.getString(R.string.tab_history) == "History")
                assertFalse("tab_settings translated $tag", c.getString(R.string.tab_settings) == "Settings")
                if (tag != "ko") {
                    assertFalse("app_name differs from ko $tag", c.getString(R.string.app_name) == ko.getString(R.string.app_name))
                }
            }
        }
        // 한국어 앱 이름·대표 문구
        assertEquals("초간단만보기", ko.getString(R.string.app_name))
        assertTrue(ko.getString(R.string.app_name).contains("만보기"))
        assertEquals("오늘", ko.getString(R.string.tab_today))
        assertEquals("기록", ko.getString(R.string.tab_history))
        assertEquals("설정", ko.getString(R.string.tab_settings))
    }

    @Test
    fun localeXmlFiles_coverSameKeysAsDefault() {
        val res = resDir()
        val untranslated = setOf(
            "privacy_policy_url", "contact_url", "admob_banner_unit_id",
            "app_version_label", "operator_name", "contact_email", "app_package",
            "play_store_url", "dev_page_url",
        )
        val defaultKeys = stringKeys(File(res, "values/strings.xml")) - untranslated
        assertTrue("default keys > 110", defaultKeys.size > 110)
        val dirs = listOf("values-ko", "values-ja", "values-zh-rTW", "values-es", "values-pt-rBR", "values-de", "values-fr", "values-in", "values-vi")
        for (d in dirs) {
            val f = File(res, "$d/strings.xml")
            assertTrue("$d exists", f.isFile)
            val keys = stringKeys(f)
            assertEquals("$d has same keys", defaultKeys, keys)
        }
        val base = File(res, "values/strings.xml").readText(Charsets.UTF_8)
        assertTrue(base.contains("https://jootaanim.github.io/simple-pedometer/privacy-policy.html"))
        assertTrue(base.contains("https://jootaanim.github.io/simple-pedometer/contact.html"))
        // 실제 발급된 AdMob 배너 ID — placeholder·테스트 ID 금지
        assertTrue(base.contains("ca-app-pub-4656291081553950/6160436707"))
        assertFalse(base.contains("3940256099942544"))
        val debug = File(sourceRoot(), "app/src/debug/res/values/strings.xml").readText(Charsets.UTF_8)
        assertTrue("디버그 빌드만 Google 테스트 배너", debug.contains("ca-app-pub-3940256099942544/6300978111"))
        val gradle = File(sourceRoot(), "app/build.gradle.kts").readText(Charsets.UTF_8)
        assertTrue(gradle.contains("ca-app-pub-4656291081553950~5422070105"))
        assertTrue(gradle.contains("ca-app-pub-3940256099942544~3347511713"))
    }

    private fun stringKeys(file: File): Set<String> {
        val out = HashSet<String>()
        val p = android.util.Xml.newPullParser()
        file.inputStream().use { input ->
            p.setInput(input, "utf-8")
            var ev = p.eventType
            while (ev != XmlPullParser.END_DOCUMENT) {
                if (ev == XmlPullParser.START_TAG && p.name == "string") {
                    p.getAttributeValue(null, "name")?.let { out.add(it) }
                }
                ev = p.next()
            }
        }
        return out
    }

    // ───────────── 인앱 결제(Billing / remove_ads) 0건 ─────────────

    @Test
    fun noBillingOrRemoveAds_anywhereInApp() {
        val srcRoot = sourceRoot()
        val manifest = File(srcRoot, "app/src/main/AndroidManifest.xml").readText(Charsets.UTF_8)
        assertFalse("매니페스트에 BILLING 권한 없음", manifest.contains("com.android.vending.BILLING"))
        assertFalse("매니페스트에 billingclient 없음", manifest.contains("billing", ignoreCase = true))

        val gradle = File(srcRoot, "app/build.gradle.kts").readText(Charsets.UTF_8)
        assertFalse("build.gradle 에 billingclient 없음", gradle.contains("billing", ignoreCase = true))
        assertTrue("버전 1.0.2", gradle.contains("versionName = \"1.0.2\""))
        assertTrue("버전코드 3", gradle.contains("versionCode = 3"))
        assertTrue("AdMob 실제 앱 ID 유지", gradle.contains("ca-app-pub-4656291081553950~5422070105"))

        val bannedTokens = listOf("billingclient", "BillingManager", "AdFreeStore", "remove_ads", "billing_enabled", "com.android.vending.BILLING")
        val hits = ArrayList<String>()
        val mainDirs = listOf(File(srcRoot, "app/src/main"), File(srcRoot, "app/src/debug"))
        for (dir in mainDirs) {
            if (!dir.isDirectory) continue
            dir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "xml") }.forEach { f ->
                val text = f.readText(Charsets.UTF_8)
                for (t in bannedTokens) if (text.contains(t, ignoreCase = true)) hits.add("${f.name}: $t")
            }
        }
        assertTrue("앱 소스에 결제 흔적: $hits", hits.isEmpty())

        val stringFields = R.string::class.java.declaredFields.map { it.name }
        assertTrue("remove_ads 문자열 리소스 0건", stringFields.none { it.contains("remove_ads", ignoreCase = true) })
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("billing_enabled 불리언 0건", 0, ctx.resources.getIdentifier("billing_enabled", "bool", ctx.packageName))

        val docsDir = File(srcRoot, "docs")
        val docHits = ArrayList<String>()
        docsDir.walkTopDown().filter { it.isFile && it.extension == "html" }.forEach { f ->
            val text = f.readText(Charsets.UTF_8)
            for (t in listOf("remove_ads", "billing", "인앱 결제", "인앱결제", "광고 제거", "구매 복원")) {
                if (text.contains(t, ignoreCase = true)) docHits.add("${f.name}: $t")
            }
        }
        assertTrue("공개 문서에 결제 조항: $docHits", docHits.isEmpty())
        val readme = File(srcRoot, "README.md").readText(Charsets.UTF_8)
        for (t in listOf("remove_ads", "billing", "인앱 결제", "광고 제거")) {
            assertFalse("README 에 $t 없음", readme.contains(t, ignoreCase = true))
        }
    }

    @Test
    fun localesConfig_listsAllTenSupportedLanguages() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val parser = ctx.resources.getXml(R.xml.locales_config)
        val tags = ArrayList<String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "locale") {
                parser.getAttributeValue("http://schemas.android.com/apk/res/android", "name")?.let { tags.add(it) }
            }
            event = parser.next()
        }
        assertEquals(10, tags.size)
        assertTrue(tags.containsAll(locales))
    }

    // ───────────── 기기/앱 언어별 화면 ─────────────

    private fun launchWith(tag: String): MainActivity {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        if (tag.isEmpty()) ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().remove(StepStore.KEY_LANGUAGE).commit()
        else ctx.getSharedPreferences(StepStore.PREFS_NAME, Context.MODE_PRIVATE).edit().putString(StepStore.KEY_LANGUAGE, tag).commit()
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        idle()
        return controller.get()
    }

    @Test
    @Config(sdk = [35], qualifiers = "ko")
    fun inAppLanguage_japanese_showsJapaneseUi() {
        val act = launchWith("ja")
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("シンプル万歩計"))
        assertTrue(texts.contains("今日"))
        assertTrue(texts.contains("記録"))
        assertTrue(texts.contains("設定"))
        assertTrue(texts.contains("歩数を数えるには権限が必要です"))
    }

    @Test
    @Config(sdk = [35], qualifiers = "ko")
    fun inAppLanguage_vietnameseAndTraditionalChinese() {
        val vi = launchWith("vi")
        val viTexts = ArrayList<String>()
        collectTexts(vi.window.decorView, viTexts)
        assertTrue(viTexts.contains("Máy Đếm Bước Đơn Giản"))
        assertTrue(viTexts.contains("Hôm nay"))
        assertTrue(viTexts.contains("Lịch sử"))
        assertTrue(viTexts.contains("Cài đặt"))

        val zh = launchWith("zh-TW")
        val zhTexts = ArrayList<String>()
        collectTexts(zh.window.decorView, zhTexts)
        assertTrue(zhTexts.contains("簡易計步器"))
        assertTrue(zhTexts.contains("今天"))
        assertTrue(zhTexts.contains("紀錄"))
        assertTrue(zhTexts.contains("設定"))
    }

    @Test
    @Config(sdk = [35], qualifiers = "en-rUS")
    fun deviceEnglish_showsEnglishByDefault() {
        val act = launchWith("")
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("Simple Pedometer"))
        assertTrue(texts.contains("Today"))
        assertTrue(texts.contains("History"))
        assertTrue(texts.contains("Settings"))
        assertTrue(texts.contains("Allow activity permission to count steps"))
        assertTrue(texts.contains("No GPS, battery saving · banner ads only"))
    }

    @Test
    @Config(sdk = [35], qualifiers = "ko")
    fun koreanUi_showsKoreanScreenTexts() {
        val act = launchWith("ko")
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("초간단만보기"))
        assertTrue(texts.contains("오늘"))
        assertTrue(texts.contains("기록"))
        assertTrue(texts.contains("설정"))
        assertTrue(texts.contains("걸음 수를 세려면 권한이 필요해요"))
        assertTrue(texts.contains("GPS 없이 배터리 절약 · 배너 광고만"))
    }
}
