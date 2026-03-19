package com.joker.kit.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

/**
 * Preview 统一包裹容器，注入 AppTheme（浅色）。
 *
 * 用法：
 * ```
 * @Preview(showBackground = true)
 * @Composable
 * private fun FooPreview() {
 *     AppThemePreview { FooScreen() }
 * }
 * ```
 *
 * @author Joker.X
 */
@Composable
fun AppThemePreview(content: @Composable () -> Unit) {
    AppTheme(content = content)
}

/**
 * Preview 统一包裹容器，注入 AppTheme（深色）。
 *
 * @author Joker.X
 */
@Composable
fun AppThemePreviewDark(content: @Composable () -> Unit) {
    AppTheme(darkTheme = true, content = content)
}

/**
 * Preview 统一包裹容器，注入 AppTheme（浅色）并包裹 Surface 以正确显示背景色。
 * 适用于内容本身不带背景、需要主题背景色衬托的场景。
 *
 * @author Joker.X
 */
@Composable
fun AppThemeSurfacePreview(content: @Composable () -> Unit) {
    AppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}

/**
 * Preview 统一包裹容器，注入 AppTheme（深色）并包裹 Surface 以正确显示背景色。
 *
 * @author Joker.X
 */
@Composable
fun AppThemeSurfacePreviewDark(content: @Composable () -> Unit) {
    AppTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}
