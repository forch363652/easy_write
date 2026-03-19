package com.joker.kit.feature.smartadd.view

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.joker.kit.core.media.getAudioFileDurationMs
import com.joker.kit.core.media.recorder.AppAudioRecorder
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.feature.bill.BillEditAction
import com.joker.kit.feature.bill.BillEditDialog
import com.joker.kit.feature.smartadd.viewmodel.SmartAddUiState
import com.joker.kit.feature.smartadd.viewmodel.SmartAddViewModel
import java.io.File
import java.time.LocalDateTime
import androidx.compose.ui.tooling.preview.Preview
import com.joker.kit.core.designsystem.theme.AppThemePreview
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.collectLatest

@Composable
internal fun SmartAddRoute(
    viewModel: SmartAddViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    SmartAddScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = viewModel::back,
        onInputChange = viewModel::updateInputText,
        onGenerateClick = viewModel::parseToEditableBill,
        onSetRecording = viewModel::setRecording,
        onAudioRecognized = viewModel::transcribeAudio,
        onDismissEditDialog = viewModel::dismissEditDialog,
        onConfirmSave = viewModel::confirmSaveBill
    )
}

@Composable
internal fun SmartAddScreen(
    uiState: SmartAddUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onInputChange: (String) -> Unit,
    onGenerateClick: () -> Unit,
    onSetRecording: (Boolean) -> Unit,
    onAudioRecognized: (File, Long) -> Unit,
    onDismissEditDialog: () -> Unit,
    onConfirmSave: () -> Unit
) {
    val context = LocalContext.current
    val recorder = remember { AppAudioRecorder() }
    var currentAudioFile by remember { mutableStateOf<File?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            recorder.stop()
            currentAudioFile?.delete()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) return@rememberLauncherForActivityResult
        val file = createAudioFile(context.cacheDir)
        currentAudioFile = file
        runCatching { recorder.start(context, file) }
            .onSuccess { onSetRecording(true) }
            .onFailure { onSetRecording(false) }
    }

    val editableState = (uiState as? SmartAddUiState.Editing)?.editableState
    if (editableState != null) {
        BillEditDialog(
            billEditableState = editableState,
            billEditAction = BillEditAction.ADD,
            onDismissRequest = onDismissEditDialog,
            onConfirm = onConfirmSave
        )
    }

    val inputText = when (uiState) {
        is SmartAddUiState.Idle -> uiState.inputText
        is SmartAddUiState.Recording -> uiState.inputText
        is SmartAddUiState.Loading -> uiState.inputText
        is SmartAddUiState.Editing -> uiState.inputText
    }
    val isRecording = uiState is SmartAddUiState.Recording
    val isLoading = uiState is SmartAddUiState.Loading

    AppScaffold(
        titleText = "智能添加",
        onBackClick = onBack,
        snackbarHostState = snackbarHostState
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AppText(
                    text = "例如：今天中午点外卖花了20",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    label = { AppText(text = "输入描述后自动生成账单") },
                    trailingIcon = {
                        IconButton(
                            onClick = onGenerateClick,
                            enabled = inputText.isNotBlank() && !isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "生成账单"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .background(
                                color = if (isRecording) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                shape = CircleShape
                            )
                            .pointerInput(isRecording) {
                                detectTapGestures(
                                    onPress = {
                                        if (!isRecording) {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                val file = createAudioFile(context.cacheDir)
                                                currentAudioFile = file
                                                runCatching { recorder.start(context, file) }
                                                    .onSuccess { onSetRecording(true) }
                                                    .onFailure { onSetRecording(false) }
                                            } else {
                                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                        try {
                                            awaitRelease()
                                        } finally {
                                            if (isRecording) {
                                                recorder.stop()
                                                onSetRecording(false)
                                                currentAudioFile?.let { file ->
                                                    onAudioRecognized(file, getAudioFileDurationMs(file.absolutePath))
                                                }
                                            }
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AppText(
                            text = if (isRecording) "松开识别" else "按住语音",
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SmartAddScreenPreview() {
    AppThemePreview {
        SmartAddScreen(
            uiState = SmartAddUiState.Idle(inputText = "今天中午点外卖花了20"),
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onInputChange = {},
            onGenerateClick = {},
            onSetRecording = {},
            onAudioRecognized = { _, _ -> },
            onDismissEditDialog = {},
            onConfirmSave = {}
        )
    }
}

private fun createAudioFile(cacheDir: File): File {
    val fileName = "audio-${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"))}.m4a"
    return File(cacheDir, "audio/$fileName").apply {
        parentFile?.mkdirs()
        if (exists()) delete()
        createNewFile()
    }
}
