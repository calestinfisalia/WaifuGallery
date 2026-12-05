package com.fisaliaproject.waifugallery

import com.fisaliaproject.waifugallery.data.ImagePost
import com.fisaliaproject.waifugallery.data.downloadIdentity
import org.junit.Assert.assertEquals
import org.junit.Test

class DownloadQueueOrderingTest {
    private fun post(id: String, dedupeKey: String = id) = ImagePost(
        id = id,
        dedupeKey = dedupeKey,
        provider = "Danbooru",
        imageUrl = "https://example.test/$id.jpg",
        thumbnailUrl = "https://example.test/preview/$id.jpg",
        thumbnailCandidates = emptyList(),
        extension = "jpg",
        rating = "s",
        tags = emptySet(),
        source = "",
        artists = emptyList(),
    )

    @Test
    fun queuedAndDownloadingItemsStayAboveFinishedItems() {
        val queued = DownloadItem("queued", post("queued"), DownloadStatus.QUEUED)
        val saved = DownloadItem("saved", post("saved"), DownloadStatus.SAVED)
        val downloading = DownloadItem("downloading", post("downloading"), DownloadStatus.DOWNLOADING)
        val failed = DownloadItem("failed", post("failed"), DownloadStatus.FAILED)

        val ordered = orderDownloadItems(listOf(saved, queued, failed, downloading))

        assertEquals(listOf(queued, downloading, saved, failed), ordered)
    }

    @Test
    fun completedIndexStillSkipsPostsAfterFinishedHistoryWasCleared() {
        val previouslySaved = post("danbooru_42", "md5-42")
        val retryable = post("danbooru_43", "md5-43")
        val failed = DownloadItem("failed", retryable, DownloadStatus.FAILED)

        val newPosts = filterNewDownloadPosts(
            posts = listOf(previouslySaved, retryable),
            downloads = listOf(failed),
            completedPostIds = setOf(previouslySaved.downloadIdentity()),
        )

        assertEquals(listOf(retryable), newPosts)
    }
}
