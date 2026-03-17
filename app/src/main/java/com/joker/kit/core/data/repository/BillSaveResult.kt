package com.joker.kit.core.data.repository

data class BillSaveResult(
    val localSaved: Boolean,
    val remoteUploaded: Boolean,
    val pendingSync: Boolean
)
