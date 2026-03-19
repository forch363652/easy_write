package com.joker.kit.feature.profile.view

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.joker.kit.core.model.entity.AppVersionData
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.core.designsystem.theme.AppThemePreviewDark
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.core.ui.component.text.TextSize
import com.joker.kit.core.util.toast.ToastUtils
import com.joker.kit.feature.profile.viewmodel.ProfileViewModel

@Composable
internal fun ProfileRoute(
    viewModel: ProfileViewModel = hiltViewModel(),
    showBackIcon: Boolean = true,
    onBackClick: (() -> Unit)? = null
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val user by viewModel.currentUser.collectAsState()
    val notificationEnabled by viewModel.notificationPermission.collectAsState()
    val appVersion by viewModel.appVersion.collectAsState()

    LaunchedEffect(isLoggedIn, user?.id, user?.phone, user?.nickName) {
        if (isLoggedIn) {
            viewModel.refreshUserInfoIfNeeded()
        }
    }

    val displayName = if (isLoggedIn) {
        user?.nickName?.takeIf { it.isNotBlank() }
            ?: user?.phone?.takeIf { it.isNotBlank() }
            ?: "已登录用户"
    } else {
        "未登录"
    }
    val displaySubtitle = if (isLoggedIn) {
        user?.phone?.takeIf { it.isNotBlank() }
            ?: user?.nickName?.takeIf { it.isNotBlank() }
            ?: "已登录"
    } else {
        "点击登录"
    }

    ProfileScreen(
        isLoggedIn = isLoggedIn,
        userName = displayName,
        userPhone = displaySubtitle,
        notificationEnabled = notificationEnabled,
        appVersion = appVersion,
        showBackIcon = showBackIcon,
        onBackClick = onBackClick ?: viewModel::goBack,
        onHeaderClick = {
            if (isLoggedIn) {
                viewModel.openUserInfo()
            } else {
                viewModel.openLogin()
            }
        },
        onFeedbackClick = viewModel::openFeedback,
        onNotificationSwitch = viewModel::setNotificationPermission,
        onAboutAuthorClick = viewModel::openAboutAuthor,
        onFaqClick = viewModel::openFaq,
        onCheckUpdateClick = viewModel::getAppVersion,
        onLogoutClick = viewModel::logout,
        onDismissUpdate = viewModel::dismissUpdateDialog,
        onIgnoreUpdate = viewModel::hideCurrentUpdate
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProfileScreen(
    isLoggedIn: Boolean,
    userName: String,
    userPhone: String,
    notificationEnabled: Boolean,
    appVersion: AppVersionData?,
    showBackIcon: Boolean,
    onBackClick: () -> Unit,
    onHeaderClick: () -> Unit,
    onFeedbackClick: () -> Unit,
    onNotificationSwitch: (Boolean) -> Unit,
    onAboutAuthorClick: () -> Unit,
    onFaqClick: () -> Unit,
    onCheckUpdateClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onDismissUpdate: () -> Unit,
    onIgnoreUpdate: () -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var showCallBottomSheet by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onNotificationSwitch(granted)
        if (!granted) {
            ToastUtils.show("未授予通知权限")
        }
    }

    AppScaffold(
        titleText = "我的",
        showBackIcon = showBackIcon,
        onBackClick = onBackClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HeaderCard(
                userName = userName,
                userPhone = userPhone,
                onClick = onHeaderClick
            )

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                ProfileItem(
                    title = "客服电话",
                    desc = "10086",
                    onClick = { showCallBottomSheet = true }
                )
                HorizontalDivider()
                ProfileItem(
                    title = "问题反馈",
                    onClick = onFeedbackClick
                )
                HorizontalDivider()
                ProfileItem(
                    title = "应用详情",
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    }
                )
                HorizontalDivider()
                ProfileItemWithSwitch(
                    title = "通知权限",
                    checked = notificationEnabled,
                    onCheckedChange = { checked ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && checked) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onNotificationSwitch(true)
                            } else {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            onNotificationSwitch(checked)
                        }
                    }
                )
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                ProfileItem(
                    title = "作者相关",
                    onClick = onAboutAuthorClick
                )
                HorizontalDivider()
                ProfileItem(
                    title = "常见问题",
                    onClick = onFaqClick
                )
                HorizontalDivider()
                ProfileItem(
                    title = "下载地址",
                    desc = "蒲公英",
                    onClick = { uriHandler.openUri("https://www.pgyer.com/AndroidProject-Compose") }
                )
                HorizontalDivider()
                ProfileItem(
                    title = "退出应用",
                    onClick = { (context as? Activity)?.finishAffinity() }
                )
                HorizontalDivider()
                ProfileItem(
                    title = "检查更新",
                    onClick = onCheckUpdateClick
                )
            }

            if (isLoggedIn) {
                TextButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AppText(text = "退出登录")
                }
            } else {
                TextButton(
                    onClick = onHeaderClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AppText(text = "去登录")
                }
            }
        }
    }

    if (showCallBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCallBottomSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppText(text = "客服电话", size = TextSize.TITLE_MEDIUM)
                AppText(text = "10086", size = TextSize.BODY_LARGE)
                TextButton(
                    onClick = {
                        showCallBottomSheet = false
                        context.startActivity(
                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:10086"))
                        )
                    }
                ) {
                    AppText(text = "立即拨号")
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { AppText(text = "确认退出登录？", size = TextSize.TITLE_MEDIUM) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    }
                ) {
                    AppText(text = "确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    AppText(text = "取消")
                }
            }
        )
    }

    if (appVersion != null) {
        AlertDialog(
            onDismissRequest = onDismissUpdate,
            title = { AppText(text = "发现新版本 ${appVersion.versionName}") },
            text = { AppText(text = appVersion.updateContent) },
            confirmButton = {
                TextButton(
                    onClick = {
                        uriHandler.openUri(appVersion.downloadUrl)
                        onDismissUpdate()
                    }
                ) {
                    AppText(text = "立即更新")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = onIgnoreUpdate) {
                        AppText(text = "忽略此版本")
                    }
                    TextButton(onClick = onDismissUpdate) {
                        AppText(text = "稍后再说")
                    }
                }
            }
        )
    }
}

@Composable
private fun HeaderCard(
    userName: String,
    userPhone: String,
    onClick: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                AppText(
                    text = userName.take(1).ifEmpty { "我" },
                    size = TextSize.TITLE_LARGE,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                AppText(
                    text = userName,
                    size = TextSize.TITLE_MEDIUM,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                AppText(
                    text = userPhone,
                    size = TextSize.BODY_SMALL,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            AppText(
                text = "查看",
                size = TextSize.BODY_MEDIUM,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun ProfileItem(
    title: String,
    desc: String? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppText(
            text = title,
            size = TextSize.BODY_MEDIUM,
            modifier = Modifier.weight(1f)
        )
        if (!desc.isNullOrEmpty()) {
            AppText(
                text = desc,
                size = TextSize.BODY_SMALL,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProfileItemWithSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppText(
            text = title,
            size = TextSize.BODY_MEDIUM,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    AppThemePreview {
        Scaffold {
            ProfileScreen(
                isLoggedIn = true,
                userName = "演示用户",
                userPhone = "18800000000",
                notificationEnabled = false,
                appVersion = null,
                showBackIcon = false,
                onBackClick = {},
                onHeaderClick = {},
                onFeedbackClick = {},
                onNotificationSwitch = {},
                onAboutAuthorClick = {},
                onFaqClick = {},
                onCheckUpdateClick = {},
                onLogoutClick = {},
                onDismissUpdate = {},
                onIgnoreUpdate = {},
            )
        }
    }
}
