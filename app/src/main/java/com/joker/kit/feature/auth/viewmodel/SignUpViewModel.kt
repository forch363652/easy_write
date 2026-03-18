package com.joker.kit.feature.auth.viewmodel

import androidx.lifecycle.viewModelScope
import com.joker.kit.core.auth.AuthStrictPolicy
import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.data.repository.AuthRepository
import com.joker.kit.core.data.repository.AuthStoreRepository
import com.joker.kit.core.data.repository.UserInfoRepository
import com.joker.kit.core.data.repository.UserInfoStoreRepository
import com.joker.kit.core.model.entity.Auth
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

/** 注册页表单数据 */
data class SignUpForm(
    val account: String = "",
    val code: String = "",
    val password: String = "",
    val countDownSeconds: Int = 0
)

/** 注册页 UI 状态：可编辑 / 发送验证码中 / 提交注册中 */
sealed interface SignUpUiState {
    data class Idle(val form: SignUpForm = SignUpForm()) : SignUpUiState
    data class SendingCode(val form: SignUpForm) : SignUpUiState
    data class Submitting(val form: SignUpForm) : SignUpUiState
}

@HiltViewModel
class SignUpViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState,
    private val authRepository: AuthRepository,
    private val userInfoRepository: UserInfoRepository,
    private val authStoreRepository: AuthStoreRepository,
    private val userInfoStoreRepository: UserInfoStoreRepository
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {
    private val _uiState = MutableStateFlow<SignUpUiState>(SignUpUiState.Idle())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    private fun currentForm(): SignUpForm = when (val s = _uiState.value) {
        is SignUpUiState.Idle -> s.form
        is SignUpUiState.SendingCode -> s.form
        is SignUpUiState.Submitting -> s.form
    }

    fun onAccountChange(value: String) {
        _uiState.value = SignUpUiState.Idle(form = currentForm().copy(account = value))
    }

    fun onCodeChange(value: String) {
        _uiState.value = SignUpUiState.Idle(form = currentForm().copy(code = value))
    }

    fun onPasswordChange(value: String) {
        _uiState.value = SignUpUiState.Idle(form = currentForm().copy(password = value))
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
            _uiState.value = SignUpUiState.SendingCode(form = form)
            runCatching {
                // 注册验证码 codeType 对齐旧项目 1001
                val response = authRepository.sendVerifyCodeForSignUp(account).first()
                val success = AuthStrictPolicy.isSuccess(response.code)
                if (!success) throw IllegalStateException(safeErrorMessage(response.message, "验证码发送失败"))
            }.onSuccess {
                ToastUtils.show("验证码已发送")
                _uiState.value = SignUpUiState.Idle(form = form.copy(countDownSeconds = 60))
                startCountDown(60)
            }.onFailure {
                ToastUtils.show(it.message ?: "验证码发送失败")
                _uiState.value = SignUpUiState.Idle(form = form)
            }
        }
    }

    fun signUpAndLogin() {
        val form = currentForm()
        val account = form.account.trim()
        if (account.isBlank()) {
            ToastUtils.show("账号不能为空")
            return
        }
        if (form.code.isBlank()) {
            ToastUtils.show("验证码不能为空")
            return
        }
        if (!isStrongPassword(form.password)) {
            ToastUtils.show("密码需至少8位，且包含字母和数字")
            return
        }
        if (_uiState.value is SignUpUiState.Submitting) return

        viewModelScope.launch {
            _uiState.value = SignUpUiState.Submitting(form = form)
            runCatching {
                val signUpResp = authRepository.signUp(account, form.code, form.password).first()
                val signUpSuccess = AuthStrictPolicy.isSuccess(signUpResp.code)
                if (!signUpSuccess) throw IllegalStateException(safeErrorMessage(signUpResp.message, "注册失败"))

                val loginResp = authRepository.loginWithDigest(account, form.password).first()
                val loginSuccess = AuthStrictPolicy.isSuccess(loginResp.code)
                val auth = loginResp.data
                if (!loginSuccess) throw IllegalStateException(safeErrorMessage(loginResp.message, "登录失败：账号或密码错误"))
                val resolvedAuth: Auth
                val user = if (auth != null && AuthStrictPolicy.hasValidToken(auth.token)) {
                    resolvedAuth = auth
                    fetchUserInfoOrThrow("注册后登录失败：获取用户信息失败")
                } else if (AuthStrictPolicy.isCookieSessionSuccess(loginResp.code, authDataPresent = auth != null)) {
                    resolvedAuth = Auth(
                        token = "cookie-session",
                        refreshToken = "cookie-session",
                        expire = 60L * 60L * 24L * 365L,
                        refreshExpire = 60L * 60L * 24L * 365L
                    )
                    fetchUserInfoOrFallback(account)
                } else {
                    throw IllegalStateException("登录失败：服务端未返回有效登录凭证")
                }
                userState.updateUserState(resolvedAuth, user)
            }.onSuccess {
                ToastUtils.show("注册并登录成功")
                navigateBack()
            }.onFailure {
                clearLocalSession()
                ToastUtils.show(it.message ?: "注册失败")
            }
            _uiState.value = SignUpUiState.Idle(form = currentForm())
        }
    }

    private fun startCountDown(totalSeconds: Int) {
        viewModelScope.launch {
            for (second in totalSeconds - 1 downTo 1) {
                delay(1000)
                _uiState.value = SignUpUiState.Idle(form = currentForm().copy(countDownSeconds = second))
            }
            delay(1000)
            _uiState.value = SignUpUiState.Idle(form = currentForm().copy(countDownSeconds = 0))
        }
    }

    private fun isStrongPassword(password: String): Boolean {
        if (password.length < 8) return false
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        return hasLetter && hasDigit
    }

    private fun safeErrorMessage(raw: String?, fallback: String): String {
        val msg = raw?.trim().orEmpty()
        if (msg.isBlank()) return fallback
        if (msg.equals("success", ignoreCase = true)) return fallback
        return msg
    }

    private suspend fun fetchUserInfoOrThrow(fallback: String): com.joker.kit.core.model.entity.User {
        val userResponse = userInfoRepository.getPersonInfo().first()
        if (AuthStrictPolicy.isSuccess(userResponse.code) && userResponse.data != null) {
            return userResponse.data
        }
        throw IllegalStateException(safeErrorMessage(userResponse.message, fallback))
    }

    private suspend fun fetchUserInfoOrFallback(account: String): com.joker.kit.core.model.entity.User {
        return runCatching { fetchUserInfoOrThrow("注册成功，但获取用户信息失败") }
            .getOrElse {
                com.joker.kit.core.model.entity.User(
                    nickName = account,
                    phone = account.takeIf { it.isNotBlank() }
                )
            }
    }

    private suspend fun clearLocalSession() {
        runCatching { authStoreRepository.clearAuth() }
        runCatching { userInfoStoreRepository.clearUserInfo() }
        runCatching { userState.logout() }
    }
}
