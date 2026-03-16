package com.joker.kit.core.model.entity

/**
 * 应用版本信息
 *
 * @param versionCode 版本号
 * @param versionName 版本名称
 * @param updateContent 更新说明
 * @param downloadUrl 下载地址
 * @param forceUpdate 是否强制更新
 */
data class AppVersionData(
    val versionCode: Int,
    val versionName: String,
    val updateContent: String,
    val downloadUrl: String,
    val forceUpdate: Boolean = false,
)
