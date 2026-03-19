package com.joker.kit.feature.profile.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.core.ui.component.text.TextSize
import com.joker.kit.feature.profile.viewmodel.FaqViewModel

private data class FaqItem(
    val question: String,
    val answer: String
)

private val defaultFaqList = listOf(
    FaqItem(
        question = "Q1：如何登录账号？",
        answer = "点击“我的”页头像区域，进入登录页后一键登录。"
    ),
    FaqItem(
        question = "Q2：如何退出登录？",
        answer = "在“我的”页底部点击“退出登录”，确认后即可清除当前登录状态。"
    ),
    FaqItem(
        question = "Q3：通知权限开关不生效怎么办？",
        answer = "Android 13+ 需要系统授权通知权限，可在“应用详情”里手动开启。"
    ),
    FaqItem(
        question = "Q4：检查更新在哪里？",
        answer = "在“我的”页点击“检查更新”，会提示是否有新版本。"
    )
)

@Composable
internal fun FaqRoute(
    viewModel: FaqViewModel = hiltViewModel()
) {
    FaqScreen(
        onBackClick = viewModel::navigateBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FaqScreen(
    onBackClick: () -> Unit = {}
) {
    AppScaffold(
        titleText = "常见问题",
        onBackClick = onBackClick
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(defaultFaqList) { item ->
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppText(
                            text = item.question,
                            size = TextSize.TITLE_MEDIUM
                        )
                        AppText(
                            text = item.answer,
                            size = TextSize.BODY_MEDIUM
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FaqScreenPreview() {
    AppThemePreview {
        FaqScreen()
    }
}
