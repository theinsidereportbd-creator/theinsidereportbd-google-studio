package com.example

import com.example.data.EditorialRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun safeWebUrl_acceptsHttpAndHttpsOnly() {
        assertTrue(EditorialRepository.isSafeWebUrl("https://theinsidereportbd.blogspot.com"))
        assertTrue(EditorialRepository.isSafeWebUrl("http://example.com/feed.xml"))
        assertFalse(EditorialRepository.isSafeWebUrl("javascript:alert(1)"))
        assertFalse(EditorialRepository.isSafeWebUrl("file:///etc/passwd"))
        assertFalse(EditorialRepository.isSafeWebUrl(""))
    }

    @Test
    fun toEmbedUrl_convertsYouTubeWatchLiveAndShortLinks() {
        assertEquals(
            "https://www.youtube.com/embed/dQw4w9WgXcQ?autoplay=1&playsinline=1&rel=0",
            EditorialRepository.toEmbedUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ"),
        )
        assertEquals(
            "https://www.youtube.com/embed/abcDEF12345?autoplay=1&playsinline=1&rel=0",
            EditorialRepository.toEmbedUrl("https://www.youtube.com/live/abcDEF12345"),
        )
        assertEquals(
            "https://www.youtube.com/embed/xyz98765432?autoplay=1&playsinline=1&rel=0",
            EditorialRepository.toEmbedUrl("https://youtu.be/xyz98765432"),
        )
        assertEquals(
            "https://www.youtube.com/embed/already123",
            EditorialRepository.toEmbedUrl("https://www.youtube.com/embed/already123"),
        )
        assertEquals("", EditorialRepository.toEmbedUrl("javascript:void(0)"))
    }
}
