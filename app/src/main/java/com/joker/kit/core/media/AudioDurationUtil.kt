package com.joker.kit.core.media

import android.media.MediaMetadataRetriever

fun getAudioFileDurationMs(filePath: String): Long {
    val retriever = MediaMetadataRetriever()
    return runCatching {
        retriever.setDataSource(filePath)
        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
    }.getOrDefault(0L).also {
        retriever.release()
    }
}
