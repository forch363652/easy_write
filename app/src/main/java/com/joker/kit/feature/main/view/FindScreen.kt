package com.joker.kit.feature.main.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.ui.tooling.preview.Preview
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.core.designsystem.theme.AppThemePreviewDark
import com.joker.kit.feature.main.view.component.SectionPlaceholderPage
import com.joker.kit.feature.main.viewmodel.FindUiState
import com.joker.kit.feature.main.viewmodel.FindViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
internal fun FindRoute(
    viewModel: FindViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    SectionPlaceholderPage(
        title = "发现",
        sectionTitle = "发现页能力建设中",
        sectionDescription = "当前已接入统一主题色，后续可扩展推荐、活动与内容模块。",
        snackbarHostState = snackbarHostState,
        topBarActions = {
            IconButton(
                onClick = viewModel::refresh
            ) {
                if (uiState is FindUiState.Refreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "刷新发现页"
                    )
                }
            }
        },
        emptyStateIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun FindScreenPreview() {
    AppThemePreview {
        SectionPlaceholderPage(
            title = "发现",
            sectionTitle = "发现页能力建设中",
            sectionDescription = "当前已接入统一主题色，后续可扩展推荐、活动与内容模块。",
            topBarActions = {
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "刷新发现页"
                    )
                }
            },
            emptyStateIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )
    }
}
