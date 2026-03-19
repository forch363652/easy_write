package com.joker.kit.feature.user.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.core.designsystem.theme.AppThemePreviewDark
import com.joker.kit.core.designsystem.theme.SpacePaddingLarge
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.feature.user.viewmodel.UserInfoViewModel

/**
 * 用户信息页面路由入口
 *
 * @param viewModel 用户信息页 ViewModel
 * @author Joker.X
 */
@Composable
internal fun UserInfoRoute(
    viewModel: UserInfoViewModel = hiltViewModel()
) {
    UserInfoScreen(
        onLogoutClick = viewModel::logout,
        onBackClick = viewModel::navigateBack
    )
}

/**
 * 用户信息页面
 *
 * @param onBackClick 返回按钮回调
 * @param onLogoutClick 退出登录回调
 * @author Joker.X
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UserInfoScreen(
    onBackClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
) {
    AppScaffold(
        titleText = "用户信息",
        onBackClick = onBackClick,
    ) {
        UserInfoContentView(
            modifier = Modifier.padding(SpacePaddingLarge),
            onLogoutClick = onLogoutClick
        )
    }
}

/**
 * 用户信息内容
 *
 * @param modifier 修饰符
 * @param onLogoutClick 退出登录回调
 * @author Joker.X
 */
@Composable
private fun UserInfoContentView(
    modifier: Modifier = Modifier,
    onLogoutClick: () -> Unit = {},
) {
    Column(modifier = modifier) {
        Button(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            AppText(text = "退出登录")
        }
    }
}

/**
 * 用户信息页浅色主题预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
private fun UserInfoScreenPreview() {
    AppThemePreview {
        UserInfoScreen()
    }
}

/**
 * 用户信息页深色主题预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
private fun UserInfoScreenPreviewDark() {
    AppThemePreviewDark {
        UserInfoScreen()
    }
}
