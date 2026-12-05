package com.fisaliaproject.waifugallery.data

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale

data class ImagePost(
    val id: String,
    val dedupeKey: String,
    val provider: String,
    val imageUrl: String,
    val thumbnailUrl: String,
    val thumbnailCandidates: List<String>,
    val extension: String,
    val rating: String,
    val tags: Set<String>,
    val source: String,
    val artists: List<String>,
    val mediaType: String = "image",
    val title: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val videoVariants: List<VideoVariant> = emptyList(),
    val sampleUrl: String = "",
    val characterTags: Set<String> = emptySet(),
    val seriesTags: Set<String> = emptySet(),
)

data class VideoVariant(val url: String, val width: Int, val height: Int)

private val AI_GENERATED_TAGS =
    setOf("ai-generated", "ai_generated", "ai-assisted", "ai_assisted")

fun ImagePost.hasAiGeneratedTag(): Boolean =
    tags.any { it.lowercase() in AI_GENERATED_TAGS }

internal fun ImagePost.downloadIdentity(): String =
    "${provider.lowercase(Locale.ROOT)}:${id.lowercase(Locale.ROOT)}"

fun ImagePost.downloadFilename(): String {
    val compoundTag = tags.mapNotNull { tag ->
        COMPOUND_CHARACTER_TAG.matchEntire(tag)?.let { match ->
            CompoundCharacterTag(
                raw = tag,
                character = match.groupValues[1],
                series = match.groupValues[2],
            )
        }
    }.maxWithOrNull(
        compareBy<CompoundCharacterTag> { it.series.count { char -> char == '_' } + 1 }
            .thenBy { it.series.length }
            .thenBy { it.character.length }
            .thenBy { it.raw.lowercase(Locale.ROOT) },
    )

    var character = compoundTag?.character
        ?: characterTags.minByOrNull { it.lowercase(Locale.ROOT) }.orEmpty()
    var series = seriesTags.minByOrNull { it.lowercase(Locale.ROOT) }.orEmpty()
    val embeddedSeries = COMPOUND_CHARACTER_TAG.matchEntire(character)
    if (embeddedSeries != null) {
        character = embeddedSeries.groupValues[1]
        if (series.isBlank()) series = embeddedSeries.groupValues[2]
    } else if (compoundTag != null && series.isBlank()) {
        series = compoundTag.series
    }

    if (character.isBlank()) {
        character = title.ifBlank { artists.firstOrNull().orEmpty() }.ifBlank { provider }
    }

    val providerKey = provider.lowercase(Locale.ROOT)
    val providerIdPrefix = "${providerKey}_"
    val remoteId = if (id.startsWith(providerIdPrefix, ignoreCase = true)) {
        id.drop(providerIdPrefix.length)
    } else {
        id
    }
    val canonicalPostId = "${providerKey}-${remoteId}".lowercase(Locale.ROOT)
    val digest = MessageDigest.getInstance("SHA-256")
        .digest("$providerKey:$canonicalPostId".toByteArray(StandardCharsets.UTF_8))
        .take(5)
        .joinToString("") { byte -> "%02x".format(byte) }
    val extensionName = extension.lowercase(Locale.ROOT)
        .removePrefix(".")
        .takeIf { it.matches(Regex("[a-z0-9]{1,8}")) }
        ?: "jpg"
    val nameParts = listOfNotNull(
        "waifu",
        downloadNameSlug(character).takeIf(String::isNotEmpty),
        downloadNameSlug(series).takeIf(String::isNotEmpty),
        digest,
    )
    return "${nameParts.joinToString("-")}.$extensionName"
}

private fun downloadNameSlug(value: String): String =
    value.lowercase(Locale.ROOT)
        .replace('_', '-')
        .replace(Regex("[^\\p{L}\\p{N}-]+"), "-")
        .replace(Regex("-{2,}"), "-")
        .trim('-', '.', '_', ' ')
        .take(48)
        .trimEnd('-')

private data class CompoundCharacterTag(
    val raw: String,
    val character: String,
    val series: String,
)

private val COMPOUND_CHARACTER_TAG = Regex("""(.+?)_\(([^()]+)\)""")

fun ImagePost.mediumPreviewCandidates(): List<String> {
    val mediumUrl = sampleUrl.takeIf(String::isNotBlank)
        ?: thumbnailCandidates.firstOrNull {
            it.isNotBlank() && it != thumbnailUrl && it != imageUrl
        }.orEmpty()
    return (listOf(mediumUrl) + thumbnailCandidates)
        .filter { it.isNotBlank() && it != imageUrl }
        .distinct()
}

fun orderedFavorites(posts: List<ImagePost>, newestFirst: Boolean): List<ImagePost> =
    if (newestFirst) posts.asReversed() else posts

fun originalImageUrl(imageUrl: String, thumbnailCandidates: List<String>): String =
    if (imageUrl in thumbnailCandidates) {
        thumbnailCandidates.lastOrNull { it != imageUrl } ?: imageUrl
    } else {
        imageUrl
    }

data class SearchPage(
    val posts: List<ImagePost>,
    val hasMore: Boolean,
    val totalPages: Int? = null,
    val totalResults: Int? = null,
    val providerErrors: List<String> = emptyList(),
)

enum class RatingFilter(val label: String) {
    ALL("Show All"), SFW("Only SFW"), NSFW("Only NSFW"),
}
