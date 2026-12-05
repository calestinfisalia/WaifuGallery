package com.fisaliaproject.waifugallery.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class SearchSuggestionCacheEntry(
    val provider: String,
    val prefix: String,
    val suggestions: List<String>,
    val updatedAt: Long,
) {
    fun isFresh(now: Long = System.currentTimeMillis()): Boolean =
        now >= updatedAt && now - updatedAt < SUGGESTION_CACHE_TTL_MILLIS

    companion object {
        const val SUGGESTION_CACHE_TTL_MILLIS = 24L * 60 * 60 * 1000
    }
}

data class SearchSuggestion(val query: String, val fromHistory: Boolean)

class AppPreferences(context: Context) {
    private val store = context.getSharedPreferences("waifu_gallery", Context.MODE_PRIVATE)
    private val random = SecureRandom()

    data class PinVerification(val accepted: Boolean, val retryAfterSeconds: Int = 0)

    var allowNsfw: Boolean
        get() = store.getBoolean("nsfw", false)
        set(value) = store.edit().putBoolean("nsfw", value).apply()

    var ratingFilter: String
        get() = (store.getString("rating_filter", "sfw") ?: "sfw")
            .takeIf { it in setOf("sfw", "nsfw", "all") } ?: "sfw"
        set(value) {
            require(value in setOf("sfw", "nsfw", "all"))
            store.edit().putString("rating_filter", value).apply()
        }

    var useDoh: Boolean
        get() = store.getBoolean("doh", false)
        set(value) = store.edit().putBoolean("doh", value).apply()

    var selectedProvider: String
        get() = (store.getString("provider", "Auto") ?: "Auto").let { saved ->
            if (saved == "Konachan") "Auto" else saved
        }
        set(value) = store.edit().putString("provider", value).apply()

    var gelbooruUserId: String
        get() = store.getString("gelbooru_user_id", "") ?: ""
        set(value) = store.edit().putString("gelbooru_user_id", value.trim()).apply()

    var gelbooruApiKey: String
        get() = store.getString("gelbooru_api_key", "") ?: ""
        set(value) = store.edit().putString("gelbooru_api_key", value.trim()).apply()

    var rule34UserId: String
        get() = store.getString("rule34_user_id", "") ?: ""
        set(value) = store.edit().putString("rule34_user_id", value.trim()).apply()

    var rule34ApiKey: String
        get() = store.getString("rule34_api_key", "") ?: ""
        set(value) = store.edit().putString("rule34_api_key", value.trim()).apply()

    var dohProvider: String
        get() = store.getString("doh_provider", "Cloudflare") ?: "Cloudflare"
        set(value) = store.edit().putString("doh_provider", value).apply()

    var customDohEndpoint: String
        get() = store.getString("custom_doh_endpoint", "") ?: ""
        set(value) = store.edit().putString("custom_doh_endpoint", value.trim()).apply()

    var filterGore: Boolean
        get() = store.getBoolean("filter_gore", true)
        set(value) = store.edit().putBoolean("filter_gore", value).apply()

    var filterAiGenerated: Boolean
        get() = store.getBoolean("filter_ai_generated", false)
        set(value) = store.edit().putBoolean("filter_ai_generated", value).apply()

    var excludeMale: Boolean
        get() = store.getBoolean("exclude_male", true)
        set(value) = store.edit().putBoolean("exclude_male", value).apply()

    var customBlockTags: String
        get() = store.getString("custom_block_tags", "") ?: ""
        set(value) = store.edit().putString("custom_block_tags", value).apply()

    var mediaFilter: String
        get() = store.getString("media_filter", "image") ?: "image"
        set(value) = store.edit().putString("media_filter", value).apply()

    var videoMaxHeight: Int
        get() = store.getInt("video_max_height", 0)
        set(value) = store.edit().putInt("video_max_height", value.coerceAtLeast(0)).apply()

    var ambientMode: Boolean
        get() = store.getBoolean("ambient_mode", true)
        set(value) = store.edit().putBoolean("ambient_mode", value).apply()

    var autoLoadFullImage: Boolean
        get() = store.getBoolean("view/auto_load_full_image", false)
        set(value) = store.edit().putBoolean("view/auto_load_full_image", value).apply()

    var favoritesSortOrder: String
        get() = store.getString("favorites/sort_order", "newest")?.takeIf {
            it in setOf("newest", "oldest")
        } ?: "newest"
        set(value) {
            require(value in setOf("newest", "oldest"))
            store.edit().putString("favorites/sort_order", value).apply()
        }

    var favoritesMediaFilter: String
        get() = store.getString("favorites/media_filter", "all")?.takeIf {
            it in setOf("all", "image", "video", "png")
        } ?: "all"
        set(value) {
            require(value in setOf("all", "image", "video", "png"))
            store.edit().putString("favorites/media_filter", value).apply()
        }

    var favoritesImageCacheEnabled: Boolean
        get() = store.getBoolean("favorites/image_cache_enabled", true)
        set(value) = store.edit().putBoolean("favorites/image_cache_enabled", value).apply()

    var favoritesLockEnabled: Boolean
        get() = store.getBoolean("favorites_lock/enabled", false)
        set(value) = store.edit().putBoolean("favorites_lock/enabled", value).apply()

    var parentalControlEnabled: Boolean
        get() = store.getBoolean("parent/enabled", false)
        set(value) = store.edit().putBoolean("parent/enabled", value).apply()

    var parentalMaximumRating: String
        get() = store.getString("parent/max_rating", "s")?.takeIf { it in setOf("s", "q", "e") } ?: "s"
        set(value) {
            require(value in setOf("s", "q", "e"))
            store.edit().putString("parent/max_rating", value).apply()
        }

    var parentalAllowedTags: List<String>
        get() = try {
            val array = JSONArray(store.getString("parent/allowed_tags", "[]"))
            (0 until array.length()).mapNotNull { array.optString(it).trim().takeIf(String::isNotBlank) }
        } catch (_: Exception) {
            emptyList()
        }
        set(value) {
            val normalized = value.map { it.trim().lowercase().replace(Regex("\\s+"), "_") }
                .filter(String::isNotBlank).distinct()
            val array = JSONArray()
            normalized.forEach(array::put)
            store.edit().putString("parent/allowed_tags", array.toString()).apply()
        }

    var downloadHistoryJson: String
        get() = store.getString("download_history", "[]") ?: "[]"
        set(value) = store.edit().putString("download_history", value).apply()

    var completedDownloadPostIdsJson: String
        get() = store.getString("completed_download_post_ids", "[]") ?: "[]"
        set(value) = store.edit().putString("completed_download_post_ids", value).apply()

    fun hasSafetyPin(scope: String): Boolean {
        require(scope in SAFETY_PIN_SCOPES)
        return !store.getString("$scope/pin_salt", "").isNullOrBlank() &&
            !store.getString("$scope/pin_hash", "").isNullOrBlank()
    }

    fun setSafetyPin(scope: String, pin: String) {
        require(scope in SAFETY_PIN_SCOPES)
        require(validPin(pin)) { "PIN must contain 4 to 12 digits." }
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val digest = derivePinHash(pin, salt)
        check(
            store.edit()
                .putString("$scope/pin_salt", salt.toHex())
                .putString("$scope/pin_hash", digest.toHex())
                .putInt("$scope/pin_failures", 0)
                .putLong("$scope/pin_locked_until", 0)
                .commit(),
        ) { "Could not save the PIN." }
    }

    fun verifySafetyPin(scope: String, pin: String): PinVerification {
        require(scope in SAFETY_PIN_SCOPES)
        if (!validPin(pin)) return PinVerification(false)
        val now = System.currentTimeMillis() / 1000
        val lockedUntil = store.getLong("$scope/pin_locked_until", 0)
        if (lockedUntil > now) {
            return PinVerification(false, (lockedUntil - now).toInt().coerceAtLeast(1))
        }
        val salt = store.getString("$scope/pin_salt", "").orEmpty().fromHexOrNull()
        val expected = store.getString("$scope/pin_hash", "").orEmpty().fromHexOrNull()
        if (salt == null || salt.isEmpty() || expected?.size != HASH_BYTES) {
            return PinVerification(false)
        }
        val accepted = MessageDigest.isEqual(derivePinHash(pin, salt), expected)
        if (accepted) {
            check(
                store.edit()
                    .putInt("$scope/pin_failures", 0)
                    .putLong("$scope/pin_locked_until", 0)
                    .commit(),
            ) { "Could not update PIN verification state." }
            return PinVerification(true)
        }
        val failures = store.getInt("$scope/pin_failures", 0).coerceAtLeast(0) + 1
        val delay = minOf(MAX_LOCK_SECONDS, BASE_LOCK_SECONDS * (1L shl (failures - 1).coerceAtMost(7)))
        check(
            store.edit()
                .putInt("$scope/pin_failures", failures)
                .putLong("$scope/pin_locked_until", now + delay)
                .commit(),
        ) { "Could not update PIN verification state." }
        return PinVerification(false, delay.toInt())
    }

    fun removeSafetyPin(scope: String) {
        require(scope in SAFETY_PIN_SCOPES)
        check(
            store.edit()
                .remove("$scope/pin_salt")
                .remove("$scope/pin_hash")
                .putInt("$scope/pin_failures", 0)
                .putLong("$scope/pin_locked_until", 0)
                .commit(),
        ) { "Could not remove the PIN." }
    }

    var customSearchIndex: Int
        get() = store.getInt("custom_search_index", 0)
        set(value) = store.edit().putInt("custom_search_index", value).apply()

    var saveFolderUri: String?
        get() = store.getString("save_folder_uri", null)
        set(value) { store.edit().putString("save_folder_uri", value).apply() }

    fun customSearchTerms(): List<String> = try {
        val array = JSONArray(store.getString("custom_search_terms", "[]"))
        (0 until array.length()).mapNotNull { array.optString(it).takeIf(String::isNotBlank) }
    } catch (_: Exception) {
        emptyList()
    }

    fun setCustomSearchTerms(terms: List<String>) {
        val array = JSONArray()
        terms.forEach(array::put)
        store.edit().putString("custom_search_terms", array.toString()).apply()
    }

    fun recentSearchHistory(): List<String> = try {
        val array = JSONArray(store.getString(RECENT_SEARCHES_KEY, "[]"))
        (0 until array.length())
            .mapNotNull { array.optString(it).trim().takeIf(String::isNotBlank) }
            .distinctBy { it.lowercase(Locale.ROOT) }
            .take(MAX_RECENT_SEARCHES)
    } catch (_: Exception) {
        emptyList()
    }

    fun recordRecentSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.isBlank()) return
        val updated = listOf(cleaned) + recentSearchHistory().filterNot {
            it.equals(cleaned, ignoreCase = true)
        }
        writeRecentSearchHistory(updated.take(MAX_RECENT_SEARCHES))
    }

    fun removeRecentSearch(query: String) {
        writeRecentSearchHistory(recentSearchHistory().filterNot {
            it.equals(query, ignoreCase = true)
        })
    }

    fun clearRecentSearchHistory() = writeRecentSearchHistory(emptyList())

    private fun writeRecentSearchHistory(queries: List<String>) {
        val array = JSONArray()
        queries.forEach(array::put)
        store.edit().putString(RECENT_SEARCHES_KEY, array.toString()).apply()
    }

    fun searchSuggestionCacheEntries(): List<SearchSuggestionCacheEntry> {
        val entries = readSuggestionCache()
        return entries.keys().asSequence().mapNotNull { key ->
            val entry = entries.optJSONObject(key) ?: return@mapNotNull null
            val provider = entry.optString("provider").takeIf(String::isNotBlank) ?: return@mapNotNull null
            val prefix = entry.optString("prefix").takeIf(String::isNotBlank) ?: return@mapNotNull null
            val rawSuggestions = entry.optJSONArray("suggestions") ?: return@mapNotNull null
            val suggestions = (0 until rawSuggestions.length())
                .mapNotNull { rawSuggestions.optString(it).takeIf(String::isNotBlank) }
            SearchSuggestionCacheEntry(
                provider = provider,
                prefix = prefix,
                suggestions = suggestions,
                updatedAt = entry.optLong("updated_at", 0L),
            )
        }.sortedByDescending(SearchSuggestionCacheEntry::updatedAt).toList()
    }

    fun getSearchSuggestionCache(provider: String, prefix: String): SearchSuggestionCacheEntry? =
        searchSuggestionCacheEntries().firstOrNull {
            it.provider.equals(provider, ignoreCase = true) &&
                it.prefix.equals(normalizeSuggestionPrefix(prefix), ignoreCase = true)
        }

    fun findSearchSuggestionCache(provider: String, prefix: String): SearchSuggestionCacheEntry? {
        val normalizedPrefix = normalizeSuggestionPrefix(prefix)
        return searchSuggestionCacheEntries()
            .asSequence()
            .filter { it.provider.equals(provider, ignoreCase = true) }
            .filter { normalizedPrefix.startsWith(it.prefix, ignoreCase = true) }
            .maxByOrNull { it.prefix.length }
    }

    fun setSearchSuggestionCache(provider: String, prefix: String, suggestions: List<String>) {
        val normalizedProvider = provider.trim().ifBlank { "All" }
        val normalizedPrefix = normalizeSuggestionPrefix(prefix)
        if (normalizedPrefix.isBlank()) return
        val entries = readSuggestionCache()
        val key = suggestionCacheKey(normalizedProvider, normalizedPrefix)
        val array = JSONArray()
        suggestions.map(String::trim).filter(String::isNotBlank).distinct().forEach(array::put)
        entries.put(
            key,
            JSONObject()
                .put("provider", normalizedProvider)
                .put("prefix", normalizedPrefix)
                .put("suggestions", array)
                .put("updated_at", System.currentTimeMillis()),
        )
        if (entries.length() > MAX_SUGGESTION_CACHE_ENTRIES) {
            val ordered = searchSuggestionCacheEntriesFrom(entries)
                .sortedByDescending(SearchSuggestionCacheEntry::updatedAt)
                .take(MAX_SUGGESTION_CACHE_ENTRIES)
            val trimmed = JSONObject()
            ordered.forEach { entry ->
                trimmed.put(suggestionCacheKey(entry.provider, entry.prefix), entry.toJson())
            }
            store.edit().putString(SUGGESTION_CACHE_KEY, trimmed.toString()).apply()
        } else {
            store.edit().putString(SUGGESTION_CACHE_KEY, entries.toString()).apply()
        }
    }

    fun clearSearchSuggestionCache() {
        store.edit().putString(SUGGESTION_CACHE_KEY, "{}").apply()
    }

    fun clearSearchCacheAndHistory() {
        store.edit()
            .putString(SUGGESTION_CACHE_KEY, "{}")
            .putString(RECENT_SEARCHES_KEY, "[]")
            .apply()
    }

    private fun readSuggestionCache(): JSONObject = try {
        JSONObject(store.getString(SUGGESTION_CACHE_KEY, "{}") ?: "{}")
    } catch (_: Exception) {
        JSONObject()
    }

    private fun searchSuggestionCacheEntriesFrom(entries: JSONObject): List<SearchSuggestionCacheEntry> =
        entries.keys().asSequence().mapNotNull { key ->
            val entry = entries.optJSONObject(key) ?: return@mapNotNull null
            val provider = entry.optString("provider").takeIf(String::isNotBlank) ?: return@mapNotNull null
            val prefix = entry.optString("prefix").takeIf(String::isNotBlank) ?: return@mapNotNull null
            val suggestions = entry.optJSONArray("suggestions") ?: return@mapNotNull null
            SearchSuggestionCacheEntry(
                provider,
                prefix,
                (0 until suggestions.length()).mapNotNull { suggestions.optString(it).takeIf(String::isNotBlank) },
                entry.optLong("updated_at", 0L),
            )
        }.toList()

    private fun SearchSuggestionCacheEntry.toJson(): JSONObject {
        val suggestionsJson = JSONArray()
        suggestions.forEach(suggestionsJson::put)
        return JSONObject()
            .put("provider", provider)
            .put("prefix", prefix)
            .put("suggestions", suggestionsJson)
            .put("updated_at", updatedAt)
    }

    private fun suggestionCacheKey(provider: String, prefix: String): String =
        "${provider.lowercase(Locale.ROOT)}|${normalizeSuggestionPrefix(prefix)}"

    private fun normalizeSuggestionPrefix(prefix: String): String =
        prefix.trim().replace(Regex("\\s+"), "_").lowercase(Locale.ROOT)

    private fun validPin(pin: String): Boolean =
        pin.length in MIN_PIN_LENGTH..MAX_PIN_LENGTH && pin.all { it in '0'..'9' }

    private fun derivePinHash(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, PIN_ITERATIONS, HASH_BYTES * 8)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.fromHexOrNull(): ByteArray? {
        if (length % 2 != 0 || any { it.digitToIntOrNull(16) == null }) return null
        return runCatching { chunked(2).map { it.toInt(16).toByte() }.toByteArray() }.getOrNull()
    }

    private companion object {
        const val RECENT_SEARCHES_KEY = "search/recent_queries"
        const val SUGGESTION_CACHE_KEY = "search/suggestion_cache"
        const val MAX_RECENT_SEARCHES = 10
        const val MAX_SUGGESTION_CACHE_ENTRIES = 256
        val SAFETY_PIN_SCOPES = setOf("favorites_lock", "parent")
        const val PIN_ITERATIONS = 310_000
        const val MIN_PIN_LENGTH = 4
        const val MAX_PIN_LENGTH = 12
        const val SALT_BYTES = 16
        const val HASH_BYTES = 32
        const val BASE_LOCK_SECONDS = 30L
        const val MAX_LOCK_SECONDS = 3600L
    }

    fun favoritePosts(): List<ImagePost> = try {
        val array = JSONArray(store.getString("favorite_posts", "[]"))
        (0 until array.length()).mapNotNull { index ->
            runCatching {
                val item = array.getJSONObject(index)
                val imageUrl = item.getString("imageUrl")
                val thumbnailCandidates = item.optJSONArray("thumbnailCandidates").toStringList()
                val mediaType = item.optString("mediaType", "image")
                ImagePost(
                    id = item.getString("id"),
                    dedupeKey = item.optString("dedupeKey"),
                    provider = item.getString("provider"),
                    imageUrl = if (mediaType == "video") imageUrl else originalImageUrl(imageUrl, thumbnailCandidates),
                    thumbnailUrl = item.getString("thumbnailUrl"),
                    thumbnailCandidates = thumbnailCandidates,
                    extension = item.optString("extension", "jpg"),
                    rating = item.optString("rating"),
                    tags = item.optJSONArray("tags").toStringList().toSet(),
                    source = item.optString("source"),
                    artists = item.optJSONArray("artists").toStringList(),
                    mediaType = mediaType,
                    title = item.optString("title", ""),
                    width = item.optInt("width", 0),
                    height = item.optInt("height", 0),
                    sampleUrl = item.optString("sampleUrl", ""),
                    characterTags = item.optJSONArray("characterTags").toStringList().toSet(),
                    seriesTags = item.optJSONArray("seriesTags").toStringList().toSet(),
                    videoVariants = item.optJSONArray("videoVariants")?.let { variants ->
                        (0 until variants.length()).mapNotNull { variantIndex ->
                            val variant = variants.optJSONObject(variantIndex) ?: return@mapNotNull null
                            val url = variant.optString("url")
                            if (url.isBlank()) null else VideoVariant(
                                url = url,
                                width = variant.optInt("width", 0),
                                height = variant.optInt("height", 0),
                            )
                        }
                    }.orEmpty(),
                )
            }.getOrNull()
        }
    } catch (_: Exception) {
        emptyList()
    }

    fun backupFavoritePosts(): List<ImagePost> {
        val saved = store.getString("favorite_posts", "[]") ?: "[]"
        val count = try {
            JSONArray(saved).length()
        } catch (error: Exception) {
            throw IllegalStateException("Saved favorites could not be read for backup.", error)
        }
        val favorites = favoritePosts()
        if (favorites.size != count) {
            throw IllegalStateException("Some saved favorites could not be read for backup.")
        }
        return favorites
    }

    fun setFavoritePosts(posts: List<ImagePost>) {
        store.edit().putString("favorite_posts", favoritePostsJson(posts)).apply()
    }

    private fun favoriteIdentityKeys(post: ImagePost): Set<String> = buildSet {
        val provider = post.provider.trim().lowercase(Locale.ROOT)
        val id = post.id.trim().lowercase(Locale.ROOT)
        if (provider.isNotEmpty() && id.isNotEmpty()) add("post:$provider:$id")

        fun addFingerprint(value: String) {
            val normalized = value.trim()
            if (normalized.isEmpty()) return
            if (normalized.startsWith("http://", true) || normalized.startsWith("https://", true)) {
                add("url:${normalized.substringBefore('#').substringBefore('?').lowercase(Locale.ROOT)}")
            } else {
                add("digest:${normalized.lowercase(Locale.ROOT)}")
            }
        }

        addFingerprint(post.dedupeKey)
        addFingerprint(post.imageUrl)
    }

    private fun uniqueFavorites(posts: List<ImagePost>): List<ImagePost> {
        val unique = mutableListOf<ImagePost>()
        val seen = mutableSetOf<String>()
        posts.forEach { post ->
            val keys = favoriteIdentityKeys(post)
            if (keys.isNotEmpty() && keys.any(seen::contains)) return@forEach
            unique += post
            seen += keys
        }
        return unique
    }

    fun applyUserData(data: UserDataBackup, mergeFavorites: Boolean): List<ImagePost> {
        val sections = data.includedSections
        val currentFavorites = favoritePosts()
        val favorites = if ("favorites" !in sections) {
            currentFavorites
        } else if (mergeFavorites) {
            uniqueFavorites(currentFavorites + data.favorites)
        } else {
            uniqueFavorites(data.favorites)
        }

        val editor = store.edit()
        if ("favorites" in sections) {
            editor.putString("favorite_posts", favoritePostsJson(favorites))
        }
        if ("providers" in sections) {
            val gelbooruCredentials = if (hasCredentials(gelbooruUserId, gelbooruApiKey)) {
                gelbooruUserId to gelbooruApiKey
            } else data.gelbooruUserId to data.gelbooruApiKey
            val rule34Credentials = if (hasCredentials(rule34UserId, rule34ApiKey)) {
                rule34UserId to rule34ApiKey
            } else data.rule34UserId to data.rule34ApiKey
            editor
                .putString("gelbooru_user_id", gelbooruCredentials.first.trim())
                .putString("gelbooru_api_key", gelbooruCredentials.second.trim())
                .putString("rule34_user_id", rule34Credentials.first.trim())
                .putString("rule34_api_key", rule34Credentials.second.trim())
        }
        if ("settings" in sections) {
            editor
                .putString("provider", if (data.provider == "All") "Auto" else data.provider)
                .putBoolean("nsfw", data.allowNsfw)
                .putString("rating_filter", if (data.allowNsfw) data.rating else "sfw")
                .putBoolean("doh", data.useDoh)
                .putString("doh_provider", data.dohProvider)
                .putString("custom_doh_endpoint", data.customDohEndpoint.trim())
                .putBoolean("filter_gore", data.filterGore)
                .putBoolean("filter_ai_generated", data.filterAiGenerated)
                .putBoolean("exclude_male", data.excludeMale)
                .putString("custom_block_tags", data.customBlockTags)
                .putString("media_filter", data.mediaFilter)
                .putInt("video_max_height", data.videoMaxHeight)
                .putBoolean("ambient_mode", data.ambientMode)
                .putString("custom_search_terms", JSONArray(data.customTerms).toString())
                .putInt("custom_search_index", 0)
        }
        if (!editor.commit()) {
            throw IllegalStateException("Could not save imported user data.")
        }
        return favorites
    }

    private fun favoritePostsJson(posts: List<ImagePost>): String {
        val array = JSONArray()
        posts.forEach { post ->
            array.put(JSONObject().apply {
                put("id", post.id)
                put("dedupeKey", post.dedupeKey)
                put("provider", post.provider)
                put("imageUrl", post.imageUrl)
                put("thumbnailUrl", post.thumbnailUrl)
                put("thumbnailCandidates", JSONArray(post.thumbnailCandidates))
                put("extension", post.extension)
                put("rating", post.rating)
                put("tags", JSONArray(post.tags))
                put("characterTags", JSONArray(post.characterTags))
                put("seriesTags", JSONArray(post.seriesTags))
                put("source", post.source)
                put("artists", JSONArray(post.artists))
                put("mediaType", post.mediaType)
                put("title", post.title)
                put("width", post.width)
                put("height", post.height)
                put("sampleUrl", post.sampleUrl)
                put("videoVariants", JSONArray().apply {
                    post.videoVariants.forEach { variant ->
                        put(JSONObject().apply {
                            put("url", variant.url)
                            put("width", variant.width)
                            put("height", variant.height)
                        })
                    }
                })
            })
        }
        return array.toString()
    }

    private fun hasCredentials(userId: String, apiKey: String): Boolean =
        userId.isNotBlank() && apiKey.isNotBlank()

    private fun JSONArray?.toStringList(): List<String> = this?.let { array ->
        (0 until array.length()).mapNotNull { array.optString(it).takeIf(String::isNotBlank) }
    }.orEmpty()
}
