package com.joker.kit.feature.imagerecognize.viewmodel

import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class ImageRecognizeSessionStore @Inject constructor() {
    private val _files = MutableStateFlow<List<File>>(emptyList())
    val files: StateFlow<List<File>> = _files.asStateFlow()

    fun setFiles(files: List<File>) {
        _files.value = files
    }

    fun clear() {
        _files.value = emptyList()
    }
}
