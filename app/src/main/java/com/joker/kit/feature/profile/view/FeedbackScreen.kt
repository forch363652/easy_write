package com.joker.kit.feature.profile.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.feature.profile.viewmodel.FeedbackViewModel

@Composable
internal fun FeedbackRoute(
    viewModel: FeedbackViewModel = hiltViewModel()
) {
    FeedbackScreen(
        onBackClick = viewModel::navigateBack,
        onSubmitClick = viewModel::submitFeedback
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FeedbackScreen(
    onBackClick: () -> Unit = {},
    onSubmitClick: (type: String, content: String, contact: String) -> Unit = { _, _, _ -> }
) {
    var type by rememberSaveable { mutableStateOf("功能建议") }
    var content by rememberSaveable { mutableStateOf("") }
    var contact by rememberSaveable { mutableStateOf("") }

    AppScaffold(
        titleText = "问题反馈",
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
                value = type,
                onValueChange = { type = it },
                label = { AppText(text = "反馈类型") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { AppText(text = "问题描述") },
                minLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = contact,
                onValueChange = { contact = it },
                label = { AppText(text = "联系方式（可选）") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onSubmitClick(type, content, contact) },
                modifier = Modifier.fillMaxWidth()
            ) {
                AppText(text = "提交反馈")
            }
            TextButton(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppText(text = "暂不反馈")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FeedbackScreenPreview() {
    AppThemePreview {
        FeedbackScreen()
    }
}
