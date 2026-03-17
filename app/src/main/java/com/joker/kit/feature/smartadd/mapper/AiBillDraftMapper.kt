package com.joker.kit.feature.smartadd.mapper

import com.joker.kit.core.model.entity.AiBillDraft
import com.joker.kit.feature.bill.BillEditableState
import java.time.format.DateTimeFormatter

private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

fun AiBillDraft.toEditableState(): BillEditableState {
    return BillEditableState(
        amount = amount.toPlainString(),
        comment = comment,
        datetime = datetime.format(dateTimeFormatter),
        category = category,
        name = name,
        transactionPartner = transactionPartner,
        type = type
    )
}
