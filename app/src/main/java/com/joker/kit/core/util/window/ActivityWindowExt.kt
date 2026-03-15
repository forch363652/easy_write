package com.joker.kit.core.util.window

import android.app.Activity
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * 与 easy_write 首页一致的沉浸式窗口设置：
 * - 内容延伸到系统栏
 * - 状态栏/导航栏透明
 * - 可切换状态栏图标深浅
 */
@Keep
@JvmOverloads
fun Activity.setWindow(
    isDecorFitsSystemWindows: Boolean = false,
    isDarkStatusBarIcon: Boolean = false
) {
    WindowCompat.setDecorFitsSystemWindows(window, isDecorFitsSystemWindows)
    window.statusBarColor = Color.Transparent.toArgb()
    window.navigationBarColor = Color.Transparent.toArgb()
    WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars =
        isDarkStatusBarIcon
}
