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
import com.joker.kit.navigation.routes.AuthRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 登录页 ViewModel
 *
 * @param navigator 导航管理器
 * @param userState 全局用户状态
 * @author Joker.X
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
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
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Ready())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onAccountChange(value: String) {
        _uiState.value = when (val s = _uiState.value) {
            is LoginUiState.Ready -> s.copy(account = value)
            is LoginUiState.Loading -> LoginUiState.Loading(account = value, password = s.password)
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.value = when (val s = _uiState.value) {
            is LoginUiState.Ready -> s.copy(password = value)
            is LoginUiState.Loading -> LoginUiState.Loading(account = s.account, password = value)
        }
    }

    fun openForgetPassword() {
        navigate(AuthRoutes.ForgetPassword)
    }

    fun openSignUp() {
        navigate(AuthRoutes.SignUp)
    }

    /**
     * 基于旧项目迁移：账号密码登录前先做 SHA-256 摘要，再接当前项目仓库层
     */
    fun loginByPassword() {
        val account = when (val s = _uiState.value) { is LoginUiState.Ready -> s.account; is LoginUiState.Loading -> s.account }.trim()
        val password = when (val s = _uiState.value) { is LoginUiState.Ready -> s.password; is LoginUiState.Loading -> s.password }
        if (account.isEmpty()) {
            ToastUtils.show("用户名不能为空")
            return
        }
        if (password.isEmpty()) {
            ToastUtils.show("密码不能为空")
            return
        }
        if (_uiState.value is LoginUiState.Loading) return

        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading(account = account, password = password)
            runCatching {
                val loginResponse = authRepository.loginWithDigest(account.trim(), password).first()
                val isSuccess = AuthStrictPolicy.isSuccess(loginResponse.code)
                val auth = loginResponse.data
                if (!isSuccess) {
                    throw IllegalStateException(safeErrorMessage(loginResponse.message, "登录失败：账号或密码错误"))
                }
                val resolvedAuth: Auth
                val user = if (auth != null && AuthStrictPolicy.hasValidToken(auth.token)) {
                    resolvedAuth = auth
                    fetchUserInfoOrThrow("登录失败：获取用户信息失败")
                } else if (AuthStrictPolicy.isCookieSessionSuccess(loginResponse.code, authDataPresent = auth != null)) {
                    // Cookie 会话模式：旧后端返回 data=null，但 Set-Cookie 已建立会话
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
                ToastUtils.show("登录成功")
                _uiState.value = LoginUiState.Ready(account = account, password = "")
                navigateBack()
            }.onFailure {
                clearLocalSession()
                ToastUtils.show(it.message ?: "登录失败")
            }
            _uiState.value = LoginUiState.Ready(account = account, password = password)
        }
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
        return runCatching { fetchUserInfoOrThrow("登录成功，但获取用户信息失败") }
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

/** 登录页 UI 状态：可编辑 / 登录请求中 */
sealed interface LoginUiState {
    data class Ready(
        val account: String = "",
        val password: String = ""
    ) : LoginUiState
    data class Loading(
        val account: String = "",
        val password: String = ""
    ) : LoginUiState
}
