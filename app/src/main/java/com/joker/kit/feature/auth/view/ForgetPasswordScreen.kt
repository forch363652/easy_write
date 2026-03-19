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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.feature.auth.viewmodel.ForgetPasswordUiState
import com.joker.kit.feature.auth.viewmodel.ForgetPasswordViewModel

@Composable
internal fun ForgetPasswordRoute(
    viewModel: ForgetPasswordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    ForgetPasswordScreen(
        uiState = uiState,
        onBackClick = viewModel::navigateBack,
        onAccountChange = viewModel::onAccountChange,
        onCodeChange = viewModel::onCodeChange,
        onNewPasswordChange = viewModel::onNewPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onSendCodeClick = viewModel::sendVerifyCode,
        onSubmitClick = viewModel::resetPassword
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ForgetPasswordScreen(
    uiState: ForgetPasswordUiState = ForgetPasswordUiState.Idle(),
    onBackClick: () -> Unit = {},
    onAccountChange: (String) -> Unit = {},
    onCodeChange: (String) -> Unit = {},
    onNewPasswordChange: (String) -> Unit = {},
    onConfirmPasswordChange: (String) -> Unit = {},
    onSendCodeClick: () -> Unit = {},
    onSubmitClick: () -> Unit = {}
) {
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    val form = when (uiState) {
        is ForgetPasswordUiState.Idle -> uiState.form
        is ForgetPasswordUiState.SendingCode -> uiState.form
        is ForgetPasswordUiState.Submitting -> uiState.form
    }
    val isSendingCode = uiState is ForgetPasswordUiState.SendingCode
    val isSubmitting = uiState is ForgetPasswordUiState.Submitting
    AppScaffold(
        titleText = "忘记密码",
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
                value = form.newPassword,
                onValueChange = onNewPasswordChange,
                label = { AppText(text = "新密码") },
                singleLine = true,
                visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                        Icon(
                            imageVector = if (newPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (newPasswordVisible) "隐藏密码" else "显示密码"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            AppText(
                text = "密码要求：至少8位，包含字母和数字",
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.confirmPassword,
                onValueChange = onConfirmPasswordChange,
                label = { AppText(text = "确认新密码") },
                singleLine = true,
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        Icon(
                            imageVector = if (confirmPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (confirmPasswordVisible) "隐藏密码" else "显示密码"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                enabled = !isSubmitting,
                onClick = onSubmitClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppText(text = if (isSubmitting) "提交中..." else "重置密码")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ForgetPasswordScreenPreview() {
    AppThemePreview {
        ForgetPasswordScreen()
    }
}
