package com.fisaliaproject.waifugallery.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ImagePostDownloadFilenameTest {
    @Test
    fun compoundCharacterTagBeatsGenericCompoundTagAndMatchesDesktopHash() {
        val post = ImagePost(
            id = "rule34.xxx_19134530",
            dedupeKey = "post-19134530",
            provider = "Rule34.xxx",
            imageUrl = "https://example.test/image.png",
            thumbnailUrl = "https://example.test/preview.png",
            thumbnailCandidates = emptyList(),
            extension = "png",
            rating = "s",
            tags = setOf(
                "alternate_breast_size_(larger)",
                "seed_(zenless_zone_zero)",
            ),
            source = "",
            artists = emptyList(),
        )

        assertEquals(
            "waifu-seed-zenless-zone-zero-bdfaf15952.png",
            post.downloadFilename(),
        )
    }

    @Test
    fun categorizedCharacterAndSeriesTagsAreUsedWhenAvailable() {
        val post = ImagePost(
            id = "danbooru_42",
            dedupeKey = "42",
            provider = "Danbooru",
            imageUrl = "https://example.test/image.jpg",
            thumbnailUrl = "https://example.test/preview.jpg",
            thumbnailCandidates = emptyList(),
            extension = "jpg",
            rating = "s",
            tags = setOf("kafka"),
            source = "",
            artists = emptyList(),
            characterTags = setOf("Kafka"),
            seriesTags = setOf("Honkai: Star Rail"),
        )

        assertEquals(
            "waifu-kafka-honkai-star-rail-42466e3f9c.jpg",
            post.downloadFilename(),
        )
    }
}
