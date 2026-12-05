package com.fisaliaproject.waifugallery.data

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class BooruApiCategorizedTagsTest {
    @Test
    fun parsesCharacterAndSeriesCategoriesFromFieldsAndTagObjects() {
        val post = JSONObject()
            .put("tag_string_character", "Kafka")
            .put(
                "tags",
                JSONArray()
                    .put(JSONObject().put("name", "seed").put("category", 4))
                    .put(JSONObject().put("name", "zenless_zone_zero").put("category", 3))
                    .put(JSONObject().put("name", "blue_hair").put("category", 0)),
            )

        assertEquals(
            setOf("kafka", "seed"),
            categorizedTags(post, listOf("tag_string_character"), setOf("4", "character")),
        )
        assertEquals(
            setOf("zenless_zone_zero"),
            categorizedTags(post, emptyList(), setOf("3", "copyright", "series")),
        )
    }
}
