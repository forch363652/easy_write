package com.joker.kit.feature.imagerecognize.viewmodel

import androidx.lifecycle.viewModelScope
import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.data.repository.BillRepository
import com.joker.kit.core.data.repository.ImageRecognizeRepository
import com.joker.kit.core.data.repository.SmartAddRepository
import com.joker.kit.core.state.UserState
import com.joker.kit.feature.bill.BillEditableState
import com.joker.kit.feature.smartadd.mapper.toEditableState
import com.joker.kit.navigation.AppNavigator
import com.joker.kit.navigation.routes.AuthRoutes
import com.joker.kit.navigation.routes.ImageRecognizeRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import java.time.LocalDateTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 图片识别页 UI 状态：无图 / 已选图 / 加载中 / 编辑账单弹窗 */
sealed interface ImageRecognizeUiState {
    data object Empty : ImageRecognizeUiState
    data class Content(
        val imageFiles: List<File>,
        val currentIndex: Int = 0
    ) : ImageRecognizeUiState
    data class Loading(val underlying: ImageRecognizeUiState) : ImageRecognizeUiState
    data class Editing(
        val editableState: BillEditableState,
        val underlying: ImageRecognizeUiState
    ) : ImageRecognizeUiState
}

internal fun ImageRecognizeUiState.contentOrNull(): ImageRecognizeUiState.Content? = when (this) {
    is ImageRecognizeUiState.Content -> this
    is ImageRecognizeUiState.Loading -> underlying.contentOrNull()
    is ImageRecognizeUiState.Editing -> underlying.contentOrNull()
    ImageRecognizeUiState.Empty -> null
}

internal fun ImageRecognizeUiState.displayImageFiles(): List<File> = contentOrNull()?.imageFiles ?: emptyList()
internal fun ImageRecognizeUiState.displayCurrentIndex(): Int = contentOrNull()?.currentIndex ?: 0

@HiltViewModel
class ImageRecognizeViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState,
    private val billRepository: BillRepository,
    private val smartAddRepository: SmartAddRepository,
    private val imageRecognizeRepository: ImageRecognizeRepository,
    private val sessionStore: ImageRecognizeSessionStore
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {
    private val _uiState = MutableStateFlow<ImageRecognizeUiState>(ImageRecognizeUiState.Empty)
    val uiState: StateFlow<ImageRecognizeUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        ensureLoggedIn()
        val files = sessionStore.files.value
        _uiState.value = if (files.isEmpty()) ImageRecognizeUiState.Empty
        else ImageRecognizeUiState.Content(imageFiles = files)
    }

    fun addImageFiles(files: List<File>) {
        if (files.isEmpty()) return
        val current = _uiState.value.contentOrNull()?.imageFiles ?: emptyList()
        val merged = (current + files).distinctBy { it.absolutePath }
        sessionStore.setFiles(merged)
        _uiState.value = ImageRecognizeUiState.Content(imageFiles = merged)
    }

    fun openPreview() {
        if (_uiState.value.contentOrNull()?.imageFiles?.isEmpty() != false) {
            _messages.tryEmit("请先拍照或选择图片")
            return
        }
        navigateAndCloseCurrent(
            route = ImageRecognizeRoutes.Preview,
            currentRoute = ImageRecognizeRoutes.Picker
        )
    }

    fun openPicker() {
        navigate(ImageRecognizeRoutes.Picker)
    }

    fun updateCurrentIndex(index: Int) {
        val content = _uiState.value.contentOrNull() ?: return
        val max = (content.imageFiles.size - 1).coerceAtLeast(0)
        _uiState.value = ImageRecognizeUiState.Content(
            imageFiles = content.imageFiles,
            currentIndex = index.coerceIn(0, max)
        )
    }

    fun enhanceCurrentImage() {
        val content = _uiState.value.contentOrNull() ?: return
        val currentFile = content.imageFiles.getOrNull(content.currentIndex) ?: return
        viewModelScope.launch {
            _uiState.value = ImageRecognizeUiState.Loading(underlying = content)
            runCatching {
                imageRecognizeRepository.cropEnhanceImage(currentFile)
            }.onSuccess { enhancedFile ->
                val list = content.imageFiles.toMutableList()
                list[content.currentIndex] = enhancedFile
                _uiState.value = ImageRecognizeUiState.Content(imageFiles = list, currentIndex = content.currentIndex)
                _messages.emit("图片增强成功")
            }.onFailure {
                _uiState.value = content
                _messages.emit("图片增强失败: ${it.message ?: "请稍后重试"}")
            }
        }
    }

    fun recognizeCurrentImage() {
        val content = _uiState.value.contentOrNull() ?: return
        val currentFile = content.imageFiles.getOrNull(content.currentIndex) ?: return
        viewModelScope.launch {
            _uiState.value = ImageRecognizeUiState.Loading(underlying = content)
            runCatching {
                val ocrText = imageRecognizeRepository.recognizeBillText(currentFile)
                val outCategories = billRepository.getAllCategories(type = "out")
                val inCategories = billRepository.getAllCategories(type = "in")
                smartAddRepository.parseBillFromText(
                    text = ocrText,
                    outCategories = outCategories,
                    inCategories = inCategories,
                    now = LocalDateTime.now()
                )
            }.onSuccess { draft ->
                _uiState.value = ImageRecognizeUiState.Editing(
                    editableState = draft.toEditableState(),
                    underlying = content
                )
            }.onFailure {
                _uiState.value = content
                _messages.emit("识别失败: ${it.message ?: "请检查网络或图片后重试"}")
            }
        }
    }

    fun dismissEditDialog() {
        _uiState.value = (_uiState.value as? ImageRecognizeUiState.Editing)?.underlying ?: _uiState.value
    }

    fun confirmSaveBill() {
        val state = _uiState.value as? ImageRecognizeUiState.Editing ?: return
        val editable = state.editableState
        val underlying = state.underlying
        viewModelScope.launch {
            _uiState.value = ImageRecognizeUiState.Loading(underlying = underlying)
            runCatching {
                billRepository.saveBillAndUpload(editable.toBill())
            }.onSuccess { result ->
                _uiState.value = underlying
                when {
                    result.remoteUploaded -> _messages.emit("添加成功，已同步到云端")
                    result.pendingSync -> _messages.emit("已添加到本地，待网络可用时自动上传")
                    else -> _messages.emit("添加成功")
                }
            }.onFailure {
                _uiState.value = ImageRecognizeUiState.Editing(editableState = editable, underlying = underlying)
                _messages.emit("保存失败: ${it.message ?: "请稍后重试"}")
            }
        }
    }

    fun back() {
        navigateBack()
    }

    private fun ensureLoggedIn() {
        if (userState.isLoggedIn.value) return
        _messages.tryEmit("请先登录后再使用图片识别")
        navigate(AuthRoutes.Login)
    }
}
