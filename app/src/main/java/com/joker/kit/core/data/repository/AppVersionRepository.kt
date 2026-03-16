package com.joker.kit.core.data.repository

import com.joker.kit.BuildConfig
import com.joker.kit.core.model.entity.AppVersionData
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 版本信息仓库
 *
 * 先提供统一数据入口，后续可平滑替换为网络实现。
 */
@Singleton
class AppVersionRepository @Inject constructor() {

    suspend fun getAppVersion(): AppVersionData {
        return AppVersionData(
            versionCode = BuildConfig.VERSION_CODE,
            versionName = BuildConfig.VERSION_NAME,
            updateContent = "当前版本已是最新版本。",
            downloadUrl = "https://www.pgyer.com/AndroidProject-Compose",
            forceUpdate = false
        )
    }
}
