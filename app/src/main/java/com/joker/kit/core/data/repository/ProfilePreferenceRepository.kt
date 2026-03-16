package com.joker.kit.core.data.repository

import com.joker.kit.core.util.storage.MMKVUtils
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * “我的”页偏好设置仓库
 * 使用 MMKV 保存页面相关状态
 */
@Singleton
class ProfilePreferenceRepository @Inject constructor() {

    companion object {
        private const val KEY_NOTIFICATION_PERMISSION = "profile_notification_permission"
        private const val KEY_HIDE_UPDATE_VERSION_CODE = "profile_hide_update_version_code"
    }

    private val _notificationPermission = MutableStateFlow(
        MMKVUtils.getBoolean(KEY_NOTIFICATION_PERMISSION, false)
    )
    val notificationPermission: StateFlow<Boolean> = _notificationPermission.asStateFlow()

    private val _hideUpdateVersionCode = MutableStateFlow(
        MMKVUtils.getInt(KEY_HIDE_UPDATE_VERSION_CODE, 0)
    )
    val hideUpdateVersionCode: StateFlow<Int> = _hideUpdateVersionCode.asStateFlow()

    fun setNotificationPermission(enable: Boolean) {
        MMKVUtils.putBoolean(KEY_NOTIFICATION_PERMISSION, enable)
        _notificationPermission.value = enable
    }

    fun setHideUpdateVersionCode(versionCode: Int) {
        MMKVUtils.putInt(KEY_HIDE_UPDATE_VERSION_CODE, versionCode)
        _hideUpdateVersionCode.value = versionCode
    }
}
