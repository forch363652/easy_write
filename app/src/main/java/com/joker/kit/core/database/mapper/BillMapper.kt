package com.joker.kit.core.database.mapper

import com.joker.kit.core.database.entity.BillEntity
import com.joker.kit.core.database.entity.BillUserEntity
import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.model.entity.BillUser

fun BillEntity.toModel(): Bill = Bill(
    localId = localId,
    cloudId = cloudId,
    thirdPartyId = thirdPartyId,
    username = username,
    amount = amount,
    comment = comment,
    datetime = datetime,
    date = date,
    category = category,
    transactionPartner = transactionPartner,
    name = name,
    type = type,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    isSynced = isSynced,
    imagesComment = imagesComment
)

fun Bill.toEntity(): BillEntity = BillEntity(
    localId = localId,
    cloudId = cloudId,
    thirdPartyId = thirdPartyId,
    username = username,
    amount = amount,
    comment = comment,
    datetime = datetime,
    date = date,
    category = category,
    transactionPartner = transactionPartner,
    name = name,
    type = type,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    isSynced = isSynced,
    imagesComment = imagesComment
)

fun BillUserEntity.toModel(): BillUser = BillUser(
    id = id,
    username = username,
    nickname = nickname,
    avatar = avatar,
    isActive = isActive
)

fun BillUser.toEntity(): BillUserEntity = BillUserEntity(
    id = id,
    username = username,
    nickname = nickname,
    avatar = avatar,
    isActive = isActive
)
