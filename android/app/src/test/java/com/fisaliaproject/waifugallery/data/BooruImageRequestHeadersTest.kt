package com.fisaliaproject.waifugallery.data

import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Test

class BooruImageRequestHeadersTest {
    private val api = BooruApi(
        useDoh = { false },
        gelbooruCredentials = { "" to "" },
    )

    @Test
    fun addsUserAgentAndDanbooruRefererForCdnRequests() {
        val request = Request.Builder()
            .url("https://cdn.donmai.us/original/test.jpg")
            .build()

        val prepared = api.imageRequestWithProviderHeaders(request)

        assertEquals(
            "Waifu Gallery/0.1 (Android image viewer)",
            prepared.header("User-Agent"),
        )
        assertEquals("https://danbooru.donmai.us/", prepared.header("Referer"))
    }

    @Test
    fun preservesExplicitRequestHeaders() {
        val request = Request.Builder()
            .url("https://cdn.donmai.us/original/test.jpg")
            .header("User-Agent", "custom-agent")
            .header("Referer", "https://example.test/")
            .build()

        val prepared = api.imageRequestWithProviderHeaders(request)

        assertEquals("custom-agent", prepared.header("User-Agent"))
        assertEquals("https://example.test/", prepared.header("Referer"))
    }

    @Test
    fun keepsExistingProviderReferers() {
        val request = Request.Builder()
            .url("https://img.rule34.xxx/images/test.jpg")
            .build()

        val prepared = api.imageRequestWithProviderHeaders(request)

        assertEquals("https://rule34.xxx/", prepared.header("Referer"))
        assertEquals(
            "Waifu Gallery/0.1 (Android image viewer)",
            prepared.header("User-Agent"),
        )
    }
}
