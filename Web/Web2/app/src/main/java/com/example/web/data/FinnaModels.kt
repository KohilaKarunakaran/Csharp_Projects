package com.example.web.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

// Minimal response structure we need
@Serializable
data class FinnaResponse(
    @SerialName("records") val records: List<JsonObject> = emptyList()
)

// -------- Helpers to safely read fields from each record --------
fun JsonObject.titleOrNull(): String? =
    this["title"]?.jsonPrimitive?.contentOrNull
        ?: this["title_full"]?.jsonPrimitive?.contentOrNull

fun JsonObject.idOrNull(): String? =
    this["id"]?.jsonPrimitive?.contentOrNull

fun JsonObject.thumbUrlOrNull(): String? {
    this["thumbnail"]?.jsonPrimitive?.contentOrNull?.let { return it }
    val imgs = this["images"] as? JsonArray
    val firstId = imgs?.firstOrNull()?.jsonPrimitive?.contentOrNull
    return firstId?.let { id -> "https://api.finna.fi/Cover/Show?id=$id&index=0&size=small" }
}

/** Try common places Finna puts author names; return list of names */
fun JsonObject.authorNames(): List<String> {
    (this["authors"] as? JsonArray)?.let { arr ->
        val names = arr.mapNotNull { it.jsonObject["name"]?.jsonPrimitive?.contentOrNull }
        if (names.isNotEmpty()) return names
    }
    (this["nonPresenterAuthors"] as? JsonArray)?.let { arr ->
        val names = arr.mapNotNull { it.jsonObject["name"]?.jsonPrimitive?.contentOrNull }
        if (names.isNotEmpty()) return names
    }
    this["author"]?.jsonPrimitive?.contentOrNull?.let { single ->
        if (single.isNotBlank()) return listOf(single)
    }
    return emptyList()
}
fun JsonObject.yearOrNull(): String? =
    this["year"]?.jsonPrimitive?.contentOrNull

fun JsonObject.publisherOrNull(): String? {
    val prod = this["production"] as? JsonArray
    return prod?.firstOrNull()?.jsonPrimitive?.contentOrNull
}

fun JsonObject.summaryOrNull(): String? =
    this["abstract"]?.jsonPrimitive?.contentOrNull

