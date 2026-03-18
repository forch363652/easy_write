package com.joker.kit.core.database.converter

import androidx.room3.TypeConverter
import java.math.BigDecimal

object BigDecimalConverter {

    @JvmStatic
    @TypeConverter
    fun toLong(bigDecimal: BigDecimal?): Long? {
        return bigDecimal?.multiply(100.toBigDecimal())?.toLong()
    }

    @JvmStatic
    @TypeConverter
    fun toBigDecimal(long: Long?): BigDecimal? {
        return long?.toBigDecimal()?.divide(100.toBigDecimal())
    }
}
