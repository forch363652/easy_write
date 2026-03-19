package com.joker.kit.feature.auth.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.core.designsystem.theme.AppThemePreviewDark
import com.joker.kit.core.designsystem.theme.SpacePaddingLarge
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.feature.auth.viewmodel.LoginUiState
import com.joker.kit.feature.auth.viewmodel.LoginViewModel

/**
 * 登录页面路由入口
 *
 * @param viewModel 登录页 ViewModel
 * @author Joker.X
 */
@Composable
internal fun LoginRoute(
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    LoginScreen(
        uiState = uiState,
        onAccountChange = viewModel::onAccountChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLoginClick = viewModel::loginByPassword,
        onForgetClick = viewModel::openForgetPassword,
        onSignUpClick = viewModel::openSignUp,
        onBackClick = viewModel::navigateBack,
    )
}

/**
 * 登录页面
 *
 * @param onBackClick 返回按钮回调
 * @param onLoginClick 登录按钮回调
 * @author Joker.X
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LoginScreen(
    uiState: LoginUiState = LoginUiState.Ready(),
    onAccountChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    onLoginClick: () -> Unit = {},
    onForgetClick: () -> Unit = {},
    onSignUpClick: () -> Unit = {},
) {
    AppScaffold(
        titleText = "登录",
        onBackClick = onBackClick,
    ) {
        LoginContentView(
            uiState = uiState,
            onAccountChange = onAccountChange,
            onPasswordChange = onPasswordChange,
            onLoginClick = onLoginClick,
            onForgetClick = onForgetClick,
            onSignUpClick = onSignUpClick
        )
    }
}

/**
 * 登录页面内容
 *
 * @param onLoginClick 登录按钮回调
 * @author Joker.X
 */
@Composable
private fun LoginContentView(
    uiState: LoginUiState = LoginUiState.Ready(),
    onAccountChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onLoginClick: () -> Unit = {},
    onForgetClick: () -> Unit = {},
    onSignUpClick: () -> Unit = {},
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val (account, password, isLoading) = when (uiState) {
        is LoginUiState.Ready -> Triple(uiState.account, uiState.password, false)
        is LoginUiState.Loading -> Triple(uiState.account, uiState.password, true)
    }
    Column(
        modifier = Modifier.padding(SpacePaddingLarge),
    ) {
        OutlinedTextField(
            value = account,
            onValueChange = onAccountChange,
            label = { AppText(text = "账号") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { AppText(text = "密码") },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (passwordVisible) "隐藏密码" else "显示密码"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            enabled = !isLoading,
            onClick = onLoginClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            AppText(text = if (isLoading) "登录中..." else "立即登录")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = onForgetClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            AppText(text = "忘记密码")
        }
        TextButton(
            onClick = onSignUpClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            AppText(text = "注册登录")
        }
    }
}

/**
 * 登录页浅色主题预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    AppThemePreview {
        LoginScreen()
    }
}

/**
 * 登录页深色主题预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
private fun LoginScreenPreviewDark() {
    AppThemePreviewDark {
        LoginScreen()
    }
}
