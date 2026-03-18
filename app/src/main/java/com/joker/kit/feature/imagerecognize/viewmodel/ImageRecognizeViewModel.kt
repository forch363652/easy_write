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

data class ImageRecognizeUiState(
    val imageFiles: List<File> = emptyList(),
    val currentIndex: Int = 0,
    val isLoading: Boolean = false,
    val editableState: BillEditableState? = null
)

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
    private val _uiState = MutableStateFlow(ImageRecognizeUiState())
    val uiState: StateFlow<ImageRecognizeUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        ensureLoggedIn()
        _uiState.value = _uiState.value.copy(imageFiles = sessionStore.files.value)
    }

    fun addImageFiles(files: List<File>) {
        if (files.isEmpty()) return
        val current = _uiState.value.imageFiles
        val merged = (current + files).distinctBy { it.absolutePath }
        sessionStore.setFiles(merged)
        _uiState.value = _uiState.value.copy(imageFiles = merged)
    }

    fun openPreview() {
        if (_uiState.value.imageFiles.isEmpty()) {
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
        val max = (_uiState.value.imageFiles.size - 1).coerceAtLeast(0)
        _uiState.value = _uiState.value.copy(currentIndex = index.coerceIn(0, max))
    }

    fun enhanceCurrentImage() {
        val currentFile = _uiState.value.imageFiles.getOrNull(_uiState.value.currentIndex) ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            runCatching {
                imageRecognizeRepository.cropEnhanceImage(currentFile)
            }.onSuccess { enhancedFile ->
                val list = _uiState.value.imageFiles.toMutableList()
                list[_uiState.value.currentIndex] = enhancedFile
                _uiState.value = _uiState.value.copy(
                    imageFiles = list,
                    isLoading = false
                )
                _messages.emit("图片增强成功")
            }.onFailure {
                _uiState.value = _uiState.value.copy(isLoading = false)
                _messages.emit("图片增强失败: ${it.message ?: "请稍后重试"}")
            }
        }
    }

    fun recognizeCurrentImage() {
        val currentFile = _uiState.value.imageFiles.getOrNull(_uiState.value.currentIndex) ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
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
                _uiState.value = _uiState.value.copy(
                    editableState = draft.toEditableState(),
                    isLoading = false
                )
            }.onFailure {
                _uiState.value = _uiState.value.copy(isLoading = false)
                _messages.emit("识别失败: ${it.message ?: "请检查网络或图片后重试"}")
            }
        }
    }

    fun dismissEditDialog() {
        _uiState.value = _uiState.value.copy(editableState = null)
    }

    fun confirmSaveBill() {
        val editable = _uiState.value.editableState ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            runCatching {
                billRepository.saveBillAndUpload(editable.toBill())
            }.onSuccess { result ->
                _uiState.value = _uiState.value.copy(
                    editableState = null,
                    isLoading = false
                )
                when {
                    result.remoteUploaded -> _messages.emit("添加成功，已同步到云端")
                    result.pendingSync -> _messages.emit("已添加到本地，待网络可用时自动上传")
                    else -> _messages.emit("添加成功")
                }
            }.onFailure {
                _uiState.value = _uiState.value.copy(isLoading = false)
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
