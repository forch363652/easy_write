package com.joker.kit.feature.${FEATURE_NAME}.view

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.joker.kit.core.base.state.BaseNetWorkUiState
import com.joker.kit.core.designsystem.theme.AppTheme
import com.joker.kit.core.ui.component.network.BaseNetWorkView
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.core.ui.component.text.TextSize
import com.joker.kit.feature.${FEATURE_NAME}.viewmodel.${PAGE_NAME}ViewModel

/**
 * ${CN_NAME} 路由
 *
 * @param viewModel ${CN_NAME} ViewModel
 * @author Joker.X
 */
@Composable
internal fun ${PAGE_NAME}Route(
    viewModel: ${PAGE_NAME}ViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ${PAGE_NAME}Screen(
        uiState = uiState,
        onBackClick = viewModel::navigateBack,
        onRetry = viewModel::retryRequest
    )
}

/**
 * ${CN_NAME} 界面
 *
 * @param uiState UI 状态
 * @param onBackClick 返回按钮回调
 * @param onRetry 重试请求回调
 * @author Joker.X
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ${PAGE_NAME}Screen(
    uiState: BaseNetWorkUiState<Any> = BaseNetWorkUiState.Loading,
    onBackClick: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    AppScaffold(
        titleText = "${CN_NAME}",
        onBackClick = onBackClick,
    ) {
        BaseNetWorkView(
            uiState = uiState,
            onRetry = onRetry
        ) { data ->
            ${PAGE_NAME}ContentView(data = data)
        }
    }
}

/**
 * ${CN_NAME} 内容视图
 *
 * @param data 页面数据
 * @author Joker.X
 */
@Composable
private fun ${PAGE_NAME}ContentView(data: Any) {
    AppText(
        text = "${CN_NAME}",
        size = TextSize.TITLE_MEDIUM
    )
}

/**
 * ${CN_NAME} 界面浅色主题预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
private fun ${PAGE_NAME}ScreenPreview() {
    AppTheme {
        ${PAGE_NAME}Screen(
            uiState = BaseNetWorkUiState.Success(
                data = Any()
            )
        )
    }
}

/**
 * ${CN_NAME} 界面深色主题预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
private fun ${PAGE_NAME}ScreenPreviewDark() {
    AppTheme(darkTheme = true) {
        ${PAGE_NAME}Screen(
            uiState = BaseNetWorkUiState.Success(
                data = Any()
            )
        )
    }
}
