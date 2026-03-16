package com.joker.kit.core.network.mapper

import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.model.network.NetworkBill
import java.math.BigDecimal
import kotlinx.serialization.json.JsonPrimitive
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

private val zone: ZoneId = ZoneId.systemDefault()

fun NetworkBill.toModel(): Bill {
    return Bill(
        localId = localId,
        cloudId = id,
        thirdPartyId = thirdPartyId,
        username = username,
        amount = amount.toBigDecimalSafe(),
        comment = comment,
        datetime = if (datetime > 0L) {
            Instant.ofEpochMilli(datetime).atZone(zone).toLocalDateTime()
        } else {
            LocalDateTime.now()
        },
        date = if (date > 0L) {
            Instant.ofEpochMilli(date).atZone(zone).toLocalDate()
        } else {
            LocalDate.now()
        },
        category = category,
        transactionPartner = transactionPartner,
        name = name,
        type = type,
        createdAt = createdAt?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDateTime() },
        updatedAt = updatedAt?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDateTime() },
        deletedAt = deletedAt?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDateTime() },
        isSynced = true,
        imagesComment = imagesComment
    )
}

fun Bill.toNetworkModel(): NetworkBill {
    return NetworkBill(
        localId = localId,
        id = cloudId,
        thirdPartyId = thirdPartyId,
        username = username,
        amount = amount.toJsonAmount(),
        comment = comment,
        datetime = datetime.atZone(zone).toInstant().toEpochMilli(),
        date = date.atStartOfDay(zone).toInstant().toEpochMilli(),
        category = category,
        transactionPartner = transactionPartner,
        name = name,
        type = type,
        createdAt = createdAt?.atZone(zone)?.toInstant()?.toEpochMilli(),
        updatedAt = updatedAt?.atZone(zone)?.toInstant()?.toEpochMilli(),
        deletedAt = deletedAt?.atZone(zone)?.toInstant()?.toEpochMilli(),
        imagesComment = imagesComment ?: emptyList()
    )
}

private fun kotlinx.serialization.json.JsonElement.toBigDecimalSafe(): BigDecimal {
    val primitive = this as? JsonPrimitive ?: return BigDecimal.ZERO
    return primitive.content.toBigDecimalOrNull() ?: BigDecimal.ZERO
}

private fun BigDecimal.toJsonAmount(): JsonPrimitive {
    val normalized = stripTrailingZeros()
    return if (normalized.scale() <= 0) {
        JsonPrimitive(normalized.toLong())
    } else {
        JsonPrimitive(this.toDouble())
    }
}
