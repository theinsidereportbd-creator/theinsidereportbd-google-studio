package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class EditorialRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadLang(): AppLang =
        if (prefs.getString(KEY_LANG, AppLang.BN.code) == AppLang.EN.code) AppLang.EN else AppLang.BN

    fun saveLang(lang: AppLang) {
        prefs.edit().putString(KEY_LANG, lang.code).apply()
    }

    fun loadFontScale(): Float = prefs.getFloat(KEY_FONT_SCALE, 1f).coerceIn(0.85f, 1.25f)

    fun saveFontScale(scale: Float) {
        prefs.edit().putFloat(KEY_FONT_SCALE, scale.coerceIn(0.85f, 1.25f)).apply()
    }

    fun loadHighContrast(): Boolean = prefs.getBoolean(KEY_HIGH_CONTRAST, false)

    fun saveHighContrast(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HIGH_CONTRAST, enabled).apply()
    }

    fun loadSources(): List<MediaSource> {
        val defaults = defaultSources()
        val raw = prefs.getString(KEY_SOURCE_OVERRIDES, null) ?: return defaults
        return try {
            val overrides = JSONObject(raw)
            defaults.map { source ->
                val obj = overrides.optJSONObject(source.id)
                if (obj != null) {
                    source.copy(
                        rss = obj.optString("rss", source.rss),
                        embed = obj.optString("embed", source.embed),
                    )
                } else {
                    source
                }
            }
        } catch (_: Exception) {
            defaults
        }
    }

    fun saveSourceOverride(sourceId: String, rss: String, embed: String) {
        val overrides = try {
            val raw = prefs.getString(KEY_SOURCE_OVERRIDES, null)
            if (raw != null) JSONObject(raw) else JSONObject()
        } catch (_: Exception) {
            JSONObject()
        }
        overrides.put(
            sourceId,
            JSONObject().apply {
                put("rss", rss.trim())
                put("embed", embed.trim())
            },
        )
        prefs.edit().putString(KEY_SOURCE_OVERRIDES, overrides.toString()).apply()
    }

    fun loadDrafts(): List<DraftItem> {
        val raw = prefs.getString(KEY_DRAFTS, null) ?: return defaultDrafts()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        DraftItem(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            title = obj.optString("title"),
                            titleEn = obj.optString("titleEn"),
                            source = obj.optString("source"),
                            date = obj.optString("date"),
                            views = obj.optInt("views", 100),
                            url = obj.optString("url"),
                            isCustom = obj.optBoolean("isCustom", false),
                            imageUrl = obj.optString("imageUrl", ""),
                        ),
                    )
                }
            }.ifEmpty { defaultDrafts() }
        } catch (_: Exception) {
            defaultDrafts()
        }
    }

    fun saveDrafts(drafts: List<DraftItem>) {
        val arr = JSONArray()
        drafts.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("title", d.title)
                    put("titleEn", d.titleEn)
                    put("source", d.source)
                    put("date", d.date)
                    put("views", d.views)
                    put("url", d.url)
                    put("isCustom", d.isCustom)
                    put("imageUrl", d.imageUrl)
                },
            )
        }
        prefs.edit().putString(KEY_DRAFTS, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "inside_report_bd_prefs"
        private const val KEY_LANG = "lang"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_HIGH_CONTRAST = "high_contrast"
        private const val KEY_SOURCE_OVERRIDES = "source_overrides"
        private const val KEY_DRAFTS = "drafts"

        const val ONE_HOUR_MS = 60L * 60L * 1000L

        fun isSafeWebUrl(raw: String): Boolean {
            val trimmed = raw.trim().lowercase()
            return trimmed.startsWith("https://") || trimmed.startsWith("http://")
        }

        fun toEmbedUrl(raw: String): String {
            val url = raw.trim()
            if (url.isEmpty()) return ""
            if (url.contains("youtube.com/embed/") || url.contains("youtube-nocookie.com/embed/")) {
                return url
            }
            val watchMatch = Regex("[?&]v=([A-Za-z0-9_-]{6,})").find(url)
            if (watchMatch != null) {
                return "https://www.youtube.com/embed/${watchMatch.groupValues[1]}?autoplay=1&playsinline=1&rel=0"
            }
            val liveMatch = Regex("youtube\\.com/live/([A-Za-z0-9_-]{6,})").find(url)
            if (liveMatch != null) {
                return "https://www.youtube.com/embed/${liveMatch.groupValues[1]}?autoplay=1&playsinline=1&rel=0"
            }
            val shortMatch = Regex("youtu\\.be/([A-Za-z0-9_-]{6,})").find(url)
            if (shortMatch != null) {
                return "https://www.youtube.com/embed/${shortMatch.groupValues[1]}?autoplay=1&playsinline=1&rel=0"
            }
            return if (isSafeWebUrl(url)) url else ""
        }

        fun defaultDrafts(): List<DraftItem> = listOf(
            DraftItem(
                id = "seed-1",
                title = "মানবিক পুনর্লিখন নীতি: মূল সোর্স থেকে আইডিয়া নিয়ে নিজস্ব ভাষায় প্রতিবেদন",
                titleEn = "Human Rewrite Policy: Original reporting from verified ideas, no copy-paste",
                source = "The Inside Report BD Desk",
                date = "2026-12-19",
                views = 420,
                url = "https://theinsidereportbd.blogspot.com",
            ),
            DraftItem(
                id = "seed-2",
                title = "রাজশাহী ও সারাদেশের অনুসন্ধানী ড্রাফট যাচাইয়ের চেকলিস্ট",
                titleEn = "Investigative draft verification checklist for Rajshahi & nationwide desk",
                source = "Editorial Board",
                date = "2026-12-19",
                views = 310,
                url = "https://theinsidereportbd.blogspot.com",
            ),
            DraftItem(
                id = "seed-3",
                title = "আন্তর্জাতিক ব্রেকিং মনিটরিং: RSS ফিড যুক্ত করে ১ ঘণ্টার সিঙ্ক চালু করুন",
                titleEn = "Global breaking monitor: Add RSS feeds for hourly draft sync",
                source = "News Hub",
                date = "2026-12-19",
                views = 540,
                url = "https://theinsidereportbd.blogspot.com",
            ),
        )

        fun defaultSources(): List<MediaSource> = listOf(
            MediaSource(
                id = "tirbd_blogger",
                name = "দ্য ইনসাইড রিপোর্ট বিডি (Blogger)",
                categoryKey = "online",
                url = "https://theinsidereportbd.blogspot.com",
                rss = "https://theinsidereportbd.blogspot.com/feeds/posts/default?alt=rss",
                watch = "https://youtube.com/@TheInsideReportBD",
            ),
            MediaSource("somoy", "সময় টিভি (Somoy TV)", "tv-news", url = "https://somoytelevision.com/", watch = "https://www.youtube.com/@somoytv"),
            MediaSource("jamuna", "যমুনা টেলিভিশন (Jamuna TV)", "tv-news", url = "https://www.jamuna.tv/", watch = "https://www.youtube.com/@JamunaTVbd"),
            MediaSource("ekattor", "একাত্তর টিভি (Ekattor TV)", "tv-news", watch = "https://www.youtube.com/@EkattorTV"),
            MediaSource("independent", "ইন্ডিপেনডেন্ট টিভি (Independent TV)", "tv-news", watch = "https://www.youtube.com/@IndependentTelevision"),
            MediaSource("channel24", "চ্যানেল ২৪ (Channel 24)", "tv-news", watch = "https://www.youtube.com/@channel24youtube"),
            MediaSource("dbc", "ডিবিসি নিউজ (DBC News)", "tv-news", watch = "https://www.youtube.com/@dbcnewsbd"),
            MediaSource("news24", "নিউজ২৪ (News24)", "tv-news"),
            MediaSource("atn", "এটিএন নিউজ (ATN News)", "tv-news"),
            MediaSource("ekhon", "এখন টিভি (Ekhon TV)", "economy"),
            MediaSource("btv", "বিটিভি (BTV)", "national"),
            MediaSource("tsports", "টি স্পোর্টস (T Sports)", "sports"),
            MediaSource("prothomalo", "প্রথম আলো (Prothom Alo)", "press-bn", url = "https://www.prothomalo.com"),
            MediaSource("bdpratidin", "বাংলাদেশ প্রতিদিন (Bangladesh Pratidin)", "press-bn"),
            MediaSource("kalerkantho", "কালের কণ্ঠ (Kaler Kantho)", "press-bn"),
            MediaSource("jugantor", "যুগান্তর (Jugantor)", "press-bn"),
            MediaSource("ittefaq", "ইত্তেফাক (The Daily Ittefaq)", "press-bn"),
            MediaSource("bonikbarta", "বণিক বার্তা (Bonik Barta)", "economy"),
            MediaSource("dailystar", "দ্য ডেইলি স্টার (The Daily Star)", "press-en", url = "https://www.thedailystar.net/"),
            MediaSource("dhakatribune", "ঢাকা ট্রিবিউন (Dhaka Tribune)", "press-en"),
            MediaSource("tbs", "দ্য বিজনেস স্ট্যান্ডার্ড (TBS)", "economy"),
            MediaSource("bss", "বাসস (BSS)", "online"),
            MediaSource("unb", "ইউএনবি (UNB)", "online"),
            MediaSource("bdnews24", "বিডিনিউজ২৪ (bdnews24.com)", "online"),
            MediaSource("dhakapost", "ঢাকা পোস্ট (Dhaka Post)", "district"),
            MediaSource("bbc", "বিবিসি নিউজ (BBC News)", "intl", watch = "https://www.youtube.com/@BBCNews"),
            MediaSource("cnn", "সিএনএন (CNN)", "intl", watch = "https://www.youtube.com/@CNN"),
            MediaSource("aljazeera", "আল জাজিরা (Al Jazeera)", "intl", watch = "https://www.youtube.com/@AlJazeeraEnglish"),
            MediaSource("reuters", "রয়টার্স (Reuters)", "intl"),
            MediaSource("afp", "এএফপি (AFP)", "intl"),
            MediaSource("nyt", "দ্য নিউ ইয়র্ক টাইমস (NYT)", "intl"),
        )
    }
}
