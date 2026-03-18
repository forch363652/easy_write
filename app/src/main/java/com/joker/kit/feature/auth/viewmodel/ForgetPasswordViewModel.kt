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

/** 忘记密码页表单数据 */
data class ForgetPasswordForm(
    val account: String = "",
    val code: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val countDownSeconds: Int = 0
)

/** 忘记密码页 UI 状态：可编辑 / 发送验证码中 / 提交重置中 */
sealed interface ForgetPasswordUiState {
    data class Idle(val form: ForgetPasswordForm = ForgetPasswordForm()) : ForgetPasswordUiState
    data class SendingCode(val form: ForgetPasswordForm) : ForgetPasswordUiState
    data class Submitting(val form: ForgetPasswordForm) : ForgetPasswordUiState
}

@HiltViewModel
class ForgetPasswordViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState,
    private val authRepository: AuthRepository
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {
    private val _uiState = MutableStateFlow<ForgetPasswordUiState>(ForgetPasswordUiState.Idle())
    val uiState: StateFlow<ForgetPasswordUiState> = _uiState.asStateFlow()

    private fun currentForm(): ForgetPasswordForm = when (val s = _uiState.value) {
        is ForgetPasswordUiState.Idle -> s.form
        is ForgetPasswordUiState.SendingCode -> s.form
        is ForgetPasswordUiState.Submitting -> s.form
    }

    fun onAccountChange(value: String) {
        _uiState.value = ForgetPasswordUiState.Idle(form = currentForm().copy(account = value))
    }

    fun onCodeChange(value: String) {
        _uiState.value = ForgetPasswordUiState.Idle(form = currentForm().copy(code = value))
    }

    fun onNewPasswordChange(value: String) {
        _uiState.value = ForgetPasswordUiState.Idle(form = currentForm().copy(newPassword = value))
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.value = ForgetPasswordUiState.Idle(form = currentForm().copy(confirmPassword = value))
    }

    fun sendVerifyCode() {
        val form = currentForm()
        val account = form.account.trim()
        if (account.isBlank()) {
            ToastUtils.show("请输入邮箱或账号")
            return
        }
        if (form.countDownSeconds > 0) {
            ToastUtils.show("请稍后再试")
            return
        }
        viewModelScope.launch {
            _uiState.value = ForgetPasswordUiState.SendingCode(form = form)
            runCatching {
                val response = authRepository.sendVerifyCode(account).first()
                val success = response.code == 1000 || response.code == 200
                if (!success) throw IllegalStateException(response.message ?: "验证码发送失败")
            }.onSuccess {
                ToastUtils.show("验证码已发送")
                _uiState.value = ForgetPasswordUiState.Idle(form = form.copy(countDownSeconds = 60))
                startCountDown(60)
            }.onFailure {
                ToastUtils.show(it.message ?: "验证码发送失败")
                _uiState.value = ForgetPasswordUiState.Idle(form = form)
            }
        }
    }

    fun resetPassword() {
        val form = currentForm()
        val account = form.account.trim()
        if (account.isBlank()) {
            ToastUtils.show("请输入邮箱或账号")
            return
        }
        if (form.code.isBlank()) {
            ToastUtils.show("请输入验证码")
            return
        }
        if (form.newPassword.isBlank()) {
            ToastUtils.show("请输入新密码")
            return
        }
        if (!isStrongPassword(form.newPassword)) {
            ToastUtils.show("密码需至少8位，且包含字母和数字")
            return
        }
        if (form.newPassword != form.confirmPassword) {
            ToastUtils.show("两次密码输入不一致")
            return
        }
        if (_uiState.value is ForgetPasswordUiState.Submitting) return

        viewModelScope.launch {
            _uiState.value = ForgetPasswordUiState.Submitting(form = form)
            runCatching {
                val response = authRepository.resetPassword(
                    account = account,
                    code = form.code,
                    newPassword = form.newPassword
                ).first()
                val success = response.code == 1000 || response.code == 200
                if (!success) throw IllegalStateException(response.message ?: "重置密码失败")
            }.onSuccess {
                ToastUtils.show("重置密码成功，请重新登录")
                navigateBack()
            }.onFailure {
                ToastUtils.show(it.message ?: "重置密码失败")
            }
            _uiState.value = ForgetPasswordUiState.Idle(form = currentForm())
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
            for (second in totalSeconds - 1 downTo 1) {
                delay(1000)
                _uiState.value = ForgetPasswordUiState.Idle(form = currentForm().copy(countDownSeconds = second))
            }
            delay(1000)
            _uiState.value = ForgetPasswordUiState.Idle(form = currentForm().copy(countDownSeconds = 0))
        }
    }
}
