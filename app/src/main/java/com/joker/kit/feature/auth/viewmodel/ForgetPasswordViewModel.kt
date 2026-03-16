package com.joker.kit.feature.auth.viewmodel

import androidx.lifecycle.viewModelScope
import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.data.repository.AuthRepository
import com.joker.kit.core.state.UserState
import com.joker.kit.core.util.toast.ToastUtils
import com.joker.kit.navigation.AppNavigator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgetPasswordViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState,
    private val authRepository: AuthRepository
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {
    private val _uiState = MutableStateFlow(ForgetPasswordUiState())
    val uiState: StateFlow<ForgetPasswordUiState> = _uiState.asStateFlow()

    fun onAccountChange(value: String) {
        _uiState.value = _uiState.value.copy(account = value)
    }

    fun onCodeChange(value: String) {
        _uiState.value = _uiState.value.copy(code = value)
    }

    fun onNewPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(newPassword = value)
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = value)
    }

    fun sendVerifyCode() {
        val account = _uiState.value.account.trim()
        if (account.isBlank()) {
            ToastUtils.show("请输入邮箱或账号")
            return
        }
        if (_uiState.value.countDownSeconds > 0) {
            ToastUtils.show("请稍后再试")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSendingCode = true)
            runCatching {
                val response = authRepository.sendVerifyCode(account).first()
                val success = response.code == 1000 || response.code == 200
                if (!success) throw IllegalStateException(response.message ?: "验证码发送失败")
            }.onSuccess {
                ToastUtils.show("验证码已发送")
                startCountDown(60)
            }.onFailure {
                ToastUtils.show(it.message ?: "验证码发送失败")
            }
            _uiState.value = _uiState.value.copy(isSendingCode = false)
        }
    }

    fun resetPassword() {
        val state = _uiState.value
        val account = state.account.trim()
        if (account.isBlank()) {
            ToastUtils.show("请输入邮箱或账号")
            return
        }
        if (state.code.isBlank()) {
            ToastUtils.show("请输入验证码")
            return
        }
        if (state.newPassword.isBlank()) {
            ToastUtils.show("请输入新密码")
            return
        }
        if (!isStrongPassword(state.newPassword)) {
            ToastUtils.show("密码需至少8位，且包含字母和数字")
            return
        }
        if (state.newPassword != state.confirmPassword) {
            ToastUtils.show("两次密码输入不一致")
            return
        }
        if (state.isSubmitting) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true)
            runCatching {
                val response = authRepository.resetPassword(
                    account = account,
                    code = state.code,
                    newPassword = state.newPassword
                ).first()
                val success = response.code == 1000 || response.code == 200
                if (!success) throw IllegalStateException(response.message ?: "重置密码失败")
            }.onSuccess {
                ToastUtils.show("重置密码成功，请重新登录")
                navigateBack()
            }.onFailure {
                ToastUtils.show(it.message ?: "重置密码失败")
            }
            _uiState.value = _uiState.value.copy(isSubmitting = false)
        }
    }

    private fun isStrongPassword(password: String): Boolean {
        if (password.length < 8) return false
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        return hasLetter && hasDigit
    }

    private fun startCountDown(totalSeconds: Int) {
        viewModelScope.launch {
            for (second in totalSeconds downTo 1) {
                _uiState.value = _uiState.value.copy(countDownSeconds = second)
                delay(1000)
            }
            _uiState.value = _uiState.value.copy(countDownSeconds = 0)
        }
    }
}

data class ForgetPasswordUiState(
    val account: String = "",
    val code: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val countDownSeconds: Int = 0,
    val isSendingCode: Boolean = false,
    val isSubmitting: Boolean = false
)
