package com.example.data

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class RssSyncService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchFromSources(sources: List<MediaSource>): List<DraftItem> = withContext(Dispatchers.IO) {
        val active = sources.filter { it.rss.isNotBlank() && EditorialRepository.isSafeWebUrl(it.rss) }
        if (active.isEmpty()) return@withContext emptyList()

        val collected = mutableListOf<DraftItem>()
        val today = todayIso()

        for (source in active) {
            val isBlogger = isBloggerFeedUrl(source.rss)
            val maxItems = if (isBlogger) 20 else 4
            val items = when {
                isBlogger -> {
                    fetchBloggerJson(source, today, maxItems)
                        .ifEmpty { fetchDirectXml(source, today, maxItems) }
                        .ifEmpty { fetchViaRss2Json(source, today, maxItems) }
                }

                else -> {
                    fetchDirectXml(source, today, maxItems)
                        .ifEmpty { fetchViaRss2Json(source, today, maxItems) }
                }
            }
            collected.addAll(items)
        }
        collected
    }

    private fun fetchBloggerJson(source: MediaSource, today: String, maxItems: Int): List<DraftItem> {
        return try {
            val baseUrl = source.rss.trim().substringBefore("?")
            val jsonFeedUrl = "$baseUrl?alt=json&max-results=$maxItems"
            val request = Request.Builder()
                .url(jsonFeedUrl)
                .header("User-Agent", "InsideReportBD/1.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val body = response.body?.string().orEmpty()
                parseBloggerJson(body, source, today, maxItems)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchViaRss2Json(source: MediaSource, today: String, maxItems: Int): List<DraftItem> {
        return try {
            val encoded = URLEncoder.encode(source.rss.trim(), "UTF-8")
            val request = Request.Builder()
                .url("https://api.rss2json.com/v1/api.json?rss_url=$encoded&_=${System.currentTimeMillis()}")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val items = json.optJSONArray("items") ?: return emptyList()
                buildList {
                    val count = minOf(items.length(), maxItems)
                    for (i in 0 until count) {
                        val obj = items.optJSONObject(i) ?: continue
                        val title = obj.optString("title").trim()
                        val link = obj.optString("link").trim()
                        val pubDate = obj.optString("pubDate").take(10).ifBlank { today }
                        val thumb = obj.optString("thumbnail").trim()
                            .let { if (EditorialRepository.isSafeWebUrl(it)) it else "" }
                        if (title.isNotEmpty() && EditorialRepository.isSafeWebUrl(link)) {
                            add(
                                DraftItem(
                                    id = "rss-${source.id}-$i-${link.hashCode()}",
                                    title = title,
                                    titleEn = title,
                                    source = source.name,
                                    date = pubDate,
                                    views = 120 + i * 35,
                                    url = link,
                                    imageUrl = thumb,
                                ),
                            )
                        }
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchDirectXml(source: MediaSource, today: String, maxItems: Int): List<DraftItem> {
        return try {
            val request = Request.Builder()
                .url(source.rss.trim())
                .header("User-Agent", "InsideReportBD/1.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val xml = response.body?.string().orEmpty()
                parseRssOrAtom(xml, source, today, maxItems)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseRssOrAtom(
        xml: String,
        source: MediaSource,
        today: String,
        maxItems: Int,
    ): List<DraftItem> {
        val results = mutableListOf<DraftItem>()
        try {
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(StringReader(xml))

            var inItem = false
            var currentTag = ""
            var title = ""
            var link = ""
            var date = today
            var imageUrl = ""

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT && results.size < maxItems) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        val name = parser.name.lowercase(Locale.ROOT)
                        currentTag = name
                        if (name == "item" || name == "entry") {
                            inItem = true
                            title = ""
                            link = ""
                            date = today
                            imageUrl = ""
                        } else if (inItem && name == "link") {
                            val rel = parser.getAttributeValue(null, "rel")
                            val href = parser.getAttributeValue(null, "href")
                            if (!href.isNullOrBlank() && (rel.isNullOrBlank() || rel == "alternate")) {
                                link = href.trim()
                            }
                        } else if (inItem && (name == "media:thumbnail" || name == "enclosure")) {
                            val urlAttr = parser.getAttributeValue(null, "url").orEmpty().trim()
                            if (imageUrl.isBlank() && EditorialRepository.isSafeWebUrl(urlAttr)) {
                                imageUrl = normalizeBloggerThumb(urlAttr)
                            }
                        }
                    }

                    XmlPullParser.TEXT -> {
                        if (inItem) {
                            val text = parser.text.orEmpty().trim()
                            if (text.isNotEmpty()) {
                                when (currentTag) {
                                    "title" -> title += text
                                    "link" -> if (link.isBlank()) link = text
                                    "pubdate", "updated", "published" -> {
                                        val isoMatch = Regex("\\d{4}-\\d{2}-\\d{2}").find(text)
                                        if (isoMatch != null) date = isoMatch.value
                                    }
                                }
                            }
                        }
                    }

                    XmlPullParser.END_TAG -> {
                        val name = parser.name.lowercase(Locale.ROOT)
                        if (name == "item" || name == "entry") {
                            val cleanTitle = title.trim()
                            val cleanLink = link.trim()
                            if (cleanTitle.isNotEmpty() && EditorialRepository.isSafeWebUrl(cleanLink)) {
                                results.add(
                                    DraftItem(
                                        id = "xml-${source.id}-${results.size}-${cleanLink.hashCode()}",
                                        title = cleanTitle,
                                        titleEn = cleanTitle,
                                        source = source.name,
                                        date = date,
                                        views = 110 + results.size * 30,
                                        url = cleanLink,
                                        imageUrl = imageUrl,
                                    ),
                                )
                            }
                            inItem = false
                        }
                        currentTag = ""
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {
            // Return whatever valid items were parsed before any malformed XML.
        }
        return results
    }

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    companion object {
        fun isBloggerFeedUrl(rawUrl: String): Boolean {
            val lower = rawUrl.trim().lowercase(Locale.ROOT)
            return lower.contains("blogspot.com/feeds/posts/default") ||
                lower.contains("/feeds/posts/default")
        }

        fun normalizeBloggerThumb(rawUrl: String): String {
            var cleaned = rawUrl.trim()
            if (cleaned.startsWith("http://")) {
                cleaned = "https://" + cleaned.removePrefix("http://")
            }
            if (!EditorialRepository.isSafeWebUrl(cleaned)) return ""
            return cleaned
                .replace("/s72-c/", "/w640/")
                .replace("/s72-w", "/w640-w")
                .replace("=s72-c", "=w640")
        }

        fun parseBloggerJson(
            rawJson: String,
            source: MediaSource,
            today: String,
            maxItems: Int = 20,
        ): List<DraftItem> {
            return try {
                val root = JSONObject(rawJson)
                val feed = root.optJSONObject("feed") ?: return emptyList()
                val entries = feed.optJSONArray("entry") ?: return emptyList()
                buildList {
                    val count = minOf(entries.length(), maxItems)
                    for (i in 0 until count) {
                        val entry = entries.optJSONObject(i) ?: continue
                        val title = entry.optJSONObject("title")?.optString("\$t").orEmpty().trim()
                        val published = entry.optJSONObject("published")?.optString("\$t").orEmpty()
                        val date = Regex("\\d{4}-\\d{2}-\\d{2}").find(published)?.value ?: today
                        val links = entry.optJSONArray("link")
                        var articleUrl = ""
                        if (links != null) {
                            for (j in 0 until links.length()) {
                                val linkObj = links.optJSONObject(j) ?: continue
                                if (linkObj.optString("rel") == "alternate") {
                                    articleUrl = linkObj.optString("href").trim()
                                    break
                                }
                            }
                        }
                        val rawThumb = entry.optJSONObject("media\$thumbnail")?.optString("url").orEmpty()
                        val thumb = if (rawThumb.isNotBlank()) normalizeBloggerThumb(rawThumb) else ""
                        if (title.isNotEmpty() && EditorialRepository.isSafeWebUrl(articleUrl)) {
                            add(
                                DraftItem(
                                    id = "blogger-${source.id}-$i-${articleUrl.hashCode()}",
                                    title = title,
                                    titleEn = title,
                                    source = source.name,
                                    date = date,
                                    views = maxOf(100, 300 - i * 10),
                                    url = articleUrl,
                                    imageUrl = thumb,
                                ),
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
