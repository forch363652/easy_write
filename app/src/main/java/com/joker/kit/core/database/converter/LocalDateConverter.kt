package com.joker.kit.core.database.converter

import androidx.room3.TypeConverter
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

object LocalDateConverter {

    @JvmStatic
    @TypeConverter
    fun toTimestamp(localDate: LocalDate?): Long? {
        return localDate?.atStartOfDay()?.toInstant(ZoneOffset.UTC)?.toEpochMilli()
    }

    @JvmStatic
    @TypeConverter
    fun toDate(timestamp: Long?): LocalDate? {
        return timestamp?.let {
            LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneId.of("UTC")).toLocalDate()
        }
    }
}
