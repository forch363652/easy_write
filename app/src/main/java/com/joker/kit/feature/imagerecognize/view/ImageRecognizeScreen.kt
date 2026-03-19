package com.joker.kit.feature.imagerecognize.view

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.feature.bill.BillEditAction
import com.joker.kit.feature.bill.BillEditDialog
import com.joker.kit.feature.imagerecognize.viewmodel.ImageRecognizeUiState
import com.joker.kit.feature.imagerecognize.viewmodel.ImageRecognizeViewModel
import java.io.File
import java.time.LocalDateTime
import androidx.compose.ui.tooling.preview.Preview
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.feature.imagerecognize.viewmodel.displayImageFiles
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.collectLatest

@Composable
internal fun ImageRecognizePickerRoute(
    viewModel: ImageRecognizeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var pendingTakePhoto by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20)
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        val files = uris.mapNotNull { uri ->
            runCatching { uri.copyToCacheFile(context) }.getOrNull()
        }
        viewModel.addImageFiles(files)
    }

    val takePhotoPreview = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap == null) return@rememberLauncherForActivityResult
        val file = runCatching { bitmap.saveToCacheFile(context.cacheDir) }.getOrNull() ?: return@rememberLauncherForActivityResult
        viewModel.addImageFiles(listOf(file))
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingTakePhoto) {
            takePhotoPreview.launch(null)
        }
        pendingTakePhoto = false
    }

    AppScaffold(
        titleText = "图片识别",
        onBackClick = viewModel::back,
        snackbarHostState = snackbarHostState
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Collections,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            AppText(text = "拍照或多选图片后进入识别预览")
            AppText(
                text = "已选 ${uiState.displayImageFiles().size} 张",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
            Row(
                modifier = Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        takePhotoPreview.launch(null)
                    } else {
                        pendingTakePhoto = true
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }) {
                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null)
                    AppText(text = " 拍照")
                }
                Button(onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(imageVector = Icons.Default.Collections, contentDescription = null)
                    AppText(text = " 相册")
                }
            }
            Button(
                onClick = viewModel::openPreview,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = null)
                AppText(text = " 下一步")
            }
        }
    }
}

@Composable
internal fun ImageRecognizePreviewRoute(
    viewModel: ImageRecognizeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val imageFiles = uiState.displayImageFiles()
    val pagerState = rememberPagerState(pageCount = { imageFiles.size })

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(pagerState.currentPage, imageFiles.size) {
        if (imageFiles.isNotEmpty()) {
            viewModel.updateCurrentIndex(pagerState.currentPage.coerceIn(0, imageFiles.lastIndex))
        }
    }

    val editableState = (uiState as? ImageRecognizeUiState.Editing)?.editableState
    if (editableState != null) {
        BillEditDialog(
            billEditableState = editableState,
            billEditAction = BillEditAction.ADD,
            onDismissRequest = viewModel::dismissEditDialog,
            onConfirm = viewModel::confirmSaveBill
        )
    }

    AppScaffold(
        titleText = "识别预览",
        onBackClick = viewModel::back,
        snackbarHostState = snackbarHostState
    ) {
        if (imageFiles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AppText(text = "当前没有图片，请先添加")
                    Button(onClick = viewModel::openPicker, modifier = Modifier.padding(top = 8.dp)) {
                        AppText(text = "返回选图")
                    }
                }
            }
            return@AppScaffold
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) { page ->
                    val file = imageFiles[page]
                    AsyncImage(
                        model = file,
                        contentDescription = "票据图片",
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(8.dp)
                    )
                }
                AppText(
                    text = "第 ${pagerState.currentPage + 1}/${imageFiles.size} 张",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = viewModel::openPicker,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Collections, contentDescription = null)
                        AppText(text = " 继续选图")
                    }
                    Button(onClick = viewModel::enhanceCurrentImage, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Star, contentDescription = null)
                    }
                    Button(onClick = viewModel::recognizeCurrentImage, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Search, contentDescription = null)
                    }
                }
            }

            if (uiState is ImageRecognizeUiState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.12f)),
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
private fun ImageRecognizePickerPreview() {
    AppThemePreview {
        AppScaffold(
            titleText = "图片识别",
            onBackClick = {},
            snackbarHostState = remember { SnackbarHostState() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Collections,
                    contentDescription = null,
                    modifier = Modifier.size(56.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                AppText(text = "拍照或多选图片后进入识别预览")
                AppText(
                    text = "已选 0 张",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Row(
                    modifier = Modifier.padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(onClick = {}) {
                        Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null)
                        AppText(text = " 拍照")
                    }
                    Button(onClick = {}) {
                        Icon(imageVector = Icons.Default.Collections, contentDescription = null)
                        AppText(text = " 相册")
                    }
                }
                Button(onClick = {}, modifier = Modifier.padding(top = 12.dp)) {
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                    AppText(text = " 下一步")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ImageRecognizeEmptyPreview() {
    AppThemePreview {
        AppScaffold(
            titleText = "识别预览",
            onBackClick = {},
            snackbarHostState = remember { SnackbarHostState() }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AppText(text = "当前没有图片，请先添加")
                    Button(onClick = {}, modifier = Modifier.padding(top = 8.dp)) {
                        AppText(text = "返回选图")
                    }
                }
            }
        }
    }
}

private fun android.net.Uri.copyToCacheFile(context: android.content.Context): File {
    val input = context.contentResolver.openInputStream(this) ?: throw IllegalStateException("无法读取所选图片")
    val fileName = "picked-${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"))}.jpg"
    val file = File(context.cacheDir, "image-recognize/$fileName")
    file.parentFile?.mkdirs()
    input.use { source ->
        file.outputStream().use { target ->
            source.copyTo(target)
        }
    }
    return file
}

private fun Bitmap.saveToCacheFile(cacheDir: File): File {
    val fileName = "camera-${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"))}.jpg"
    val file = File(cacheDir, "image-recognize/$fileName")
    file.parentFile?.mkdirs()
    file.outputStream().use { output ->
        compress(Bitmap.CompressFormat.JPEG, 95, output)
    }
    return file
}
