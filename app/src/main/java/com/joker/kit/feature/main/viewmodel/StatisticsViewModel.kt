package com.joker.kit.feature.main.viewmodel

import androidx.lifecycle.viewModelScope
import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.data.repository.BillRepository
import com.joker.kit.core.state.UserState
import com.joker.kit.navigation.AppNavigator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StatisticsUiState(
    val isRefreshing: Boolean = false
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState,
    private val billRepository: BillRepository
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {
    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)

            val message = if (!userState.isLoggedIn.value) {
                navigate(routeInterceptor.getLoginRoute())
                "请先登录后再刷新统计页，正在跳转登录"
            } else {
                runCatching {
                    billRepository.syncPendingBills()
                    billRepository.syncBills()
                }.fold(
                    onSuccess = { "统计页数据已刷新" },
                    onFailure = { "刷新失败: ${it.message ?: "未知错误"}" }
                )
            }

            _snackbarMessages.emit(message)
            _uiState.value = _uiState.value.copy(isRefreshing = false)
        }
    }
}
