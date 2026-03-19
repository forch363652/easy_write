package com.joker.kit.feature.aboutme.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.joker.kit.R
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.core.designsystem.theme.AppThemePreviewDark
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.core.ui.component.text.TextSize
import com.joker.kit.core.util.toast.ToastUtils
import com.joker.kit.feature.aboutme.viewmodel.AboutMeViewModel

private data class AuthorItem(
    val avatarRes: Int,
    val nickname: String,
    val qq: String,
    val github: String,
)

private val codeAuthors = listOf(
    AuthorItem(
        avatarRes = R.drawable.ic_launcher_foreground,
        nickname = "wilinz",
        qq = "3397733901",
        github = "https://github.com/wilinz"
    ),
    AuthorItem(
        avatarRes = R.drawable.ic_launcher_foreground,
        nickname = "jixiuy",
        qq = "2439923973",
        github = "https://github.com/jixiuy"
    ),
    AuthorItem(
        avatarRes = R.drawable.ic_launcher_foreground,
        nickname = "GuMu-Cat GuMu",
        qq = "1813211082",
        github = "https://github.com/GuMu-Cat"
    ),
    AuthorItem(
        avatarRes = R.drawable.ic_launcher_foreground,
        nickname = "KWJYES KjWei",
        qq = "1610017676",
        github = "https://github.com/KWJYES"
    ),
    AuthorItem(
        avatarRes = R.drawable.ic_launcher_foreground,
        nickname = "UI设计：Doggie",
        qq = "1078106886",
        github = ""
    )
)

/**
 * 关于我 路由
 *
 * @param viewModel 关于我 ViewModel
 * @author Joker.X
 */
@Composable
internal fun AboutMeRoute(
    viewModel: AboutMeViewModel = hiltViewModel()
) {

    AboutMeScreen(
        onBackClick = viewModel::navigateBack,
    )
}

/**
 * 关于我 界面
 *
 * @param uiState UI 状态
 * @param onBackClick 返回按钮回调
 * @param onRetry 重试请求回调
 * @author Joker.X
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AboutMeScreen(
    onBackClick: () -> Unit = {},
) {
    AppScaffold(
        titleText = "关于我",
        onBackClick = onBackClick,
    ) {
        AboutMeContentView()
    }
}

/**
 * 关于我 内容视图
 *
 * @author Joker.X
 */
@Composable
private fun AboutMeContentView() {
    val clipboardManager = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, top = 4.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        itemsIndexed(codeAuthors) { _, author ->
            ElevatedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.Image(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(50)),
                        painter = painterResource(id = author.avatarRes),
                        contentDescription = "头像"
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = author.nickname,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(onClick = {
                            clipboardManager.setText(AnnotatedString(author.qq))
                            ToastUtils.show("QQ号已经复制到剪切板")
                        }) {
                            Text(text = "QQ: ${author.qq}")
                        }
                        if (author.github.isNotEmpty()) {
                            TextButton(onClick = { uriHandler.openUri(author.github) }) {
                                Text(text = "Github: ${author.github}")
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 关于我 界面浅色主题预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
private fun AboutMeScreenPreview() {
    AppThemePreview {
        AboutMeScreen()
    }
}

/**
 * 关于我 界面深色主题预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
private fun AboutMeScreenPreviewDark() {
    AppThemePreviewDark {
        AboutMeScreen()
    }
}
