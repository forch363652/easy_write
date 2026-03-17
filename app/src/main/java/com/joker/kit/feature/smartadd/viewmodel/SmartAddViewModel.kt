package com.joker.kit.feature.smartadd.viewmodel

import androidx.lifecycle.viewModelScope
import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.data.repository.BillRepository
import com.joker.kit.core.data.repository.SmartAddException
import com.joker.kit.core.data.repository.SmartAddRepository
import com.joker.kit.core.state.UserState
import com.joker.kit.feature.bill.BillEditableState
import com.joker.kit.feature.smartadd.mapper.toEditableState
import com.joker.kit.navigation.AppNavigator
import com.joker.kit.navigation.routes.AuthRoutes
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

data class SmartAddUiState(
    val inputText: String = "今天中午点外卖花了20",
    val isLoading: Boolean = false,
    val isRecording: Boolean = false,
    val editableState: BillEditableState? = null
)

@HiltViewModel
class SmartAddViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState,
    private val billRepository: BillRepository,
    private val smartAddRepository: SmartAddRepository
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {
    private val _uiState = MutableStateFlow(SmartAddUiState())
    val uiState: StateFlow<SmartAddUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        ensureLoggedIn()
    }

    fun updateInputText(text: String) {
        _uiState.value = _uiState.value.copy(inputText = text)
    }

    fun setRecording(isRecording: Boolean) {
        _uiState.value = _uiState.value.copy(isRecording = isRecording)
    }

    fun transcribeAudio(audioFile: File, durationMs: Long) {
        if (durationMs < 1_000L) {
            _messages.tryEmit("录音时间过短")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            runCatching {
                smartAddRepository.transcribeAudio(audioFile)
            }.onSuccess { text ->
                _uiState.value = _uiState.value.copy(
                    inputText = text,
                    isLoading = false
                )
            }.onFailure {
                _uiState.value = _uiState.value.copy(isLoading = false)
                _messages.emit(it.toSmartAddMessage())
            }
        }
    }

    fun parseToEditableBill() {
        val text = uiState.value.inputText.trim()
        if (text.isBlank()) {
            _messages.tryEmit("请先输入内容")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            runCatching {
                val outCategories = billRepository.getAllCategories(type = "out")
                val inCategories = billRepository.getAllCategories(type = "in")
                smartAddRepository.parseBillFromText(
                    text = text,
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
                _messages.emit(it.toSmartAddMessage())
            }
        }
    }

    fun dismissEditDialog() {
        _uiState.value = _uiState.value.copy(editableState = null)
    }

    fun confirmSaveBill() {
        val state = uiState.value.editableState ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            runCatching {
                billRepository.saveBillAndUpload(state.toBill())
            }.onSuccess { saveResult ->
                _uiState.value = _uiState.value.copy(
                    editableState = null,
                    isLoading = false
                )
                when {
                    saveResult.remoteUploaded -> _messages.emit("添加成功，已同步到云端")
                    saveResult.pendingSync -> _messages.emit("已添加到本地，待网络可用时自动上传")
                    else -> _messages.emit("添加成功")
                }
            }.onFailure {
                _uiState.value = _uiState.value.copy(isLoading = false)
                _messages.emit("添加失败: ${it.message}")
            }
        }
    }

    fun back() {
        navigateBack()
    }

    private fun ensureLoggedIn() {
        if (userState.isLoggedIn.value) return
        viewModelScope.launch {
            _messages.emit("请先登录后使用智能添加")
        }
        navigate(AuthRoutes.Login)
    }

    private fun Throwable.toSmartAddMessage(): String {
        return when (this) {
            is SmartAddException.EmptyTranscription -> "未识别到有效语音内容"
            is SmartAddException.TranscriptionFailed -> "语音识别失败，请检查网络后重试"
            is SmartAddException.ChatRequestFailed -> "智能解析请求失败，请稍后重试"
            is SmartAddException.EmptyChatContent -> "AI 未返回可用内容，请重试"
            is SmartAddException.JsonNotFound -> "AI 返回格式异常（未找到 JSON）"
            is SmartAddException.JsonParseFailed -> "AI 返回 JSON 解析失败，请重试"
            else -> message ?: "操作失败，请稍后重试"
        }
    }
}
