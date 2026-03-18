package com.joker.kit.core.database.converter

import androidx.room3.TypeConverter
import kotlinx.serialization.json.Json

object StringListConverter {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    @JvmStatic
    @TypeConverter
    fun toString(stringList: List<String>?): String? {
        return stringList?.let { json.encodeToString(it) }
    }

    @JvmStatic
    @TypeConverter
    fun toStringList(jsonString: String?): List<String>? {
        return jsonString?.let {
            runCatching {
                json.decodeFromString<List<String>>(it)
            }.getOrNull()
        }
    }
}
