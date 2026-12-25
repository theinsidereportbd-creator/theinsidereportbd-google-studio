package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.EditorialRepository
import com.example.data.PhotocardFormat
import com.example.data.PhotocardTheme
import com.example.data.RssSyncService
import com.example.util.PhotocardRenderer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `default sources include official Blogger RSS feed`() {
        val blogger = EditorialRepository.defaultSources().firstOrNull { it.id == "tirbd_blogger" }
        assertTrue("Expected tirbd_blogger source", blogger != null)
        assertTrue(RssSyncService.isBloggerFeedUrl(blogger!!.rss))
        assertEquals("https://theinsidereportbd.blogspot.com", blogger.url)
    }

    @Test
    fun `parseBloggerJson extracts Bengali post and upgrades thumbnail`() {
        val source = EditorialRepository.defaultSources().first { it.id == "tirbd_blogger" }
        val sampleJson = """
            {
              "feed": {
                "entry": [
                  {
                    "title": { "${'$'}t": "রাজশাহীতে বিশেষ অনুসন্ধানী প্রতিবেদন" },
                    "published": { "${'$'}t": "2026-12-24T10:15:00.000+06:00" },
                    "link": [
                      { "rel": "self", "href": "https://theinsidereportbd.blogspot.com/feeds/1" },
                      { "rel": "alternate", "href": "https://theinsidereportbd.blogspot.com/2026/12/report.html" }
                    ],
                    "media${'$'}thumbnail": {
                      "url": "http://blogger.googleusercontent.com/img/b/test/s72-c/photo.jpg"
                    }
                  }
                ]
              }
            }
        """.trimIndent()

        val parsed = RssSyncService.parseBloggerJson(sampleJson, source, "2026-12-25")
        assertEquals(1, parsed.size)
        val post = parsed.first()
        assertEquals("রাজশাহীতে বিশেষ অনুসন্ধানী প্রতিবেদন", post.title)
        assertEquals("2026-12-24", post.date)
        assertEquals("https://theinsidereportbd.blogspot.com/2026/12/report.html", post.url)
        assertEquals("https://blogger.googleusercontent.com/img/b/test/w640/photo.jpg", post.imageUrl)
    }

    @Test
    fun `photocard renderer outputs exact Blogger 16x9 and Facebook 9x16 dimensions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bloggerCard = PhotocardRenderer.render(
            context = context,
            category = "অনুসন্ধানী প্রতিবেদন",
            headline = "তথ্য-প্রমাণ ভিত্তিক অনুসন্ধানী শিরোনাম",
            subline = "The Inside Report BD",
            theme = PhotocardTheme.NAVY_GOLD,
            format = PhotocardFormat.BLOGGER_16_9,
        )
        assertEquals(1600, bloggerCard.width)
        assertEquals(900, bloggerCard.height)

        val fbCard = PhotocardRenderer.render(
            context = context,
            category = "ব্রেকিং নিউজ",
            headline = "ফেসবুকে শেয়ার করার জন্য লম্বা ৯:১৬ শিরোনাম কার্ড",
            subline = "theinsidereportbd.blogspot.com",
            theme = PhotocardTheme.CRIMSON_GOLD,
            format = PhotocardFormat.FACEBOOK_9_16,
        )
        assertEquals(1080, fbCard.width)
        assertEquals(1920, fbCard.height)
    }
}
