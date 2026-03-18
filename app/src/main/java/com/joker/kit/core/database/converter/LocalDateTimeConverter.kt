package com.joker.kit.core.database.converter

import androidx.room3.TypeConverter
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

object LocalDateTimeConverter {

    @JvmStatic
    @TypeConverter
    fun toTimestamp(localDateTime: LocalDateTime?): Long? {
        return localDateTime?.toInstant(ZoneOffset.UTC)?.toEpochMilli()
    }

    @JvmStatic
    @TypeConverter
    fun toDateTime(timestamp: Long?): LocalDateTime? {
        return timestamp?.let {
            LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneId.of("UTC"))
        }
    }
}
