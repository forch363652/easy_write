package com.joker.kit.feature.main.view.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import androidx.compose.ui.tooling.preview.Preview
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.core.ui.component.text.TextSize

@Composable
internal fun SectionPlaceholderPage(
    title: String,
    sectionTitle: String,
    sectionDescription: String,
    topBarActions: @Composable (RowScope.() -> Unit) = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    emptyStateIcon: (@Composable () -> Unit)? = null
) {
    AppScaffold(
        titleText = title,
        showBackIcon = false,
        onBackClick = {},
        topBarActions = topBarActions,
        snackbarHostState = snackbarHostState
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    emptyStateIcon?.let { icon ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                icon()
                            }
                        }
                    }
                    AppText(
                        text = sectionTitle,
                        size = TextSize.TITLE_MEDIUM,
                        color = MaterialTheme.colorScheme.primary
                    )
                    AppText(
                        text = sectionDescription,
                        size = TextSize.BODY_SMALL,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SectionPlaceholderPagePreview() {
    AppThemePreview {
        SectionPlaceholderPage(
            title = "发现",
            sectionTitle = "发现页能力建设中",
            sectionDescription = "当前已接入统一主题色，后续可扩展推荐、活动与内容模块。"
        )
    }
}
