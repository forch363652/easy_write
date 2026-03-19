package com.joker.kit.feature.auth.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.feature.auth.viewmodel.SignUpForm
import com.joker.kit.feature.auth.viewmodel.SignUpUiState
import com.joker.kit.feature.auth.viewmodel.SignUpViewModel

@Composable
internal fun SignUpRoute(
    viewModel: SignUpViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    SignUpScreen(
        uiState = uiState,
        onBackClick = viewModel::navigateBack,
        onAccountChange = viewModel::onAccountChange,
        onCodeChange = viewModel::onCodeChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSendCodeClick = viewModel::sendVerifyCode,
        onSignUpClick = viewModel::signUpAndLogin
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SignUpScreen(
    uiState: SignUpUiState = SignUpUiState.Idle(),
    onBackClick: () -> Unit = {},
    onAccountChange: (String) -> Unit = {},
    onCodeChange: (String) -> Unit = {},
    onPasswordChange: (String) -> Unit = {},
    onSendCodeClick: () -> Unit = {},
    onSignUpClick: () -> Unit = {}
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val form = when (uiState) {
        is SignUpUiState.Idle -> uiState.form
        is SignUpUiState.SendingCode -> uiState.form
        is SignUpUiState.Submitting -> uiState.form
    }
    val isSendingCode = uiState is SignUpUiState.SendingCode
    val isSubmitting = uiState is SignUpUiState.Submitting
    AppScaffold(
        titleText = "注册登录",
        onBackClick = onBackClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = form.account,
                onValueChange = onAccountChange,
                label = { AppText(text = "邮箱或账号") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = form.code,
                    onValueChange = onCodeChange,
                    label = { AppText(text = "验证码") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    enabled = !isSendingCode && form.countDownSeconds == 0,
                    onClick = onSendCodeClick,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    val text = if (form.countDownSeconds > 0) {
                        "${form.countDownSeconds}s"
                    } else if (isSendingCode) {
                        "发送中"
                    } else {
                        "获取验证码"
                    }
                    AppText(text = text)
                }
            }
            OutlinedTextField(
                value = form.password,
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
            AppText(
                text = "密码要求：至少8位，包含字母和数字",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                enabled = !isSubmitting,
                onClick = onSignUpClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppText(text = if (isSubmitting) "提交中..." else "注册并登录")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SignUpScreenPreview() {
    AppThemePreview {
        SignUpScreen()
    }
}
