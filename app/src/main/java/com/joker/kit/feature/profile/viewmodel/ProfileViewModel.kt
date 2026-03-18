package com.joker.kit.feature.profile.viewmodel

import androidx.lifecycle.viewModelScope
import com.joker.kit.BuildConfig
import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.data.repository.AppVersionRepository
import com.joker.kit.core.data.repository.AuthRepository
import com.joker.kit.core.data.repository.ProfilePreferenceRepository
import com.joker.kit.core.model.entity.AppVersionData
import com.joker.kit.core.model.entity.User
import com.joker.kit.core.state.UserState
import com.joker.kit.core.util.toast.ToastUtils
import com.joker.kit.navigation.AppNavigator
import com.joker.kit.navigation.routes.AboutMeRoutes
import com.joker.kit.navigation.routes.AuthRoutes
import com.joker.kit.navigation.routes.ProfileRoutes
import com.joker.kit.navigation.routes.UserRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * “我的”页面 ViewModel
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState,
    private val authRepository: AuthRepository,
    private val appVersionRepository: AppVersionRepository,
    private val profilePreferenceRepository: ProfilePreferenceRepository,
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {

    val isLoggedIn: StateFlow<Boolean> = userState.isLoggedIn
    val currentUser: StateFlow<User?> = userState.userInfo
    val notificationPermission = profilePreferenceRepository.notificationPermission

    private val _appVersion = MutableStateFlow<AppVersionData?>(null)
    val appVersion: StateFlow<AppVersionData?> = _appVersion.asStateFlow()

    fun refreshUserInfoIfNeeded() {
        val user = currentUser.value
        if (!isLoggedIn.value) return
        if (!user?.phone.isNullOrBlank() && !user?.nickName.isNullOrBlank()) return
        userState.refreshUserInfo()
    }

    fun setNotificationPermission(enable: Boolean) {
        profilePreferenceRepository.setNotificationPermission(enable)
    }

    fun openLogin() {
        navigate(AuthRoutes.Login)
    }

    fun openUserInfo() {
        navigate(UserRoutes.Info)
    }

    fun openAboutAuthor() {
        navigate(AboutMeRoutes.AboutMe)
    }

    fun openFeedback() {
        navigate(ProfileRoutes.Feedback)
    }

    fun openFaq() {
        navigate(ProfileRoutes.Faq)
    }

    fun goBack() {
        navigateBack()
    }

    fun logout() {
        viewModelScope.launch {
            kotlin.runCatching {
                authRepository.logout().collect {
                    // 兼容不同后端 code：1000/200 都视为成功
                    val success = it.code == 1000 || it.code == 200
                    if (!success) throw IllegalStateException(it.message ?: "退出登录失败")
                }
            }
            userState.logout()
            ToastUtils.show("已退出登录")
        }
    }

    fun hideCurrentUpdate() {
        val version = _appVersion.value ?: return
        profilePreferenceRepository.setHideUpdateVersionCode(version.versionCode)
        _appVersion.value = null
    }

    fun dismissUpdateDialog() {
        _appVersion.value = null
    }

    fun getAppVersion() {
        viewModelScope.launch {
            val remoteVersion = appVersionRepository.getAppVersion()
            val hideVersionCode = profilePreferenceRepository.hideUpdateVersionCode.value
            val hasNewVersion = remoteVersion.versionCode > BuildConfig.VERSION_CODE

            if (hasNewVersion && hideVersionCode != remoteVersion.versionCode) {
                _appVersion.value = remoteVersion
            } else {
                ToastUtils.show("当前已是最新版本")
            }
        }
    }
}
