package com.kgameguy.statusscreen.data.remote

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive

fun JsonObject.requireString(key: String): String {
    return getValue(key).jsonPrimitive.content
}

fun JsonObject.requireInt(key: String): Int {
    return getValue(key).jsonPrimitive.int
}

fun JsonObject.optionalString(key: String): String? {
    return (this[key] as? JsonPrimitive)?.contentOrNull
}

fun JsonObject.optionalInt(key: String): Int? {
    return (this[key] as? JsonPrimitive)?.intOrNull
}

fun JsonObject.optionalBoolean(key: String): Boolean? {
    return (this[key] as? JsonPrimitive)?.booleanOrNull
}
