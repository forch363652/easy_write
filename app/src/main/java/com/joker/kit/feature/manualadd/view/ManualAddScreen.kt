package com.joker.kit.feature.manualadd.view

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.joker.kit.R
import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.feature.manualadd.viewmodel.ManualAddForm
import com.joker.kit.feature.manualadd.viewmodel.ManualAddUiState
import com.joker.kit.feature.manualadd.viewmodel.ManualAddViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.tooling.preview.Preview
import com.joker.kit.core.designsystem.theme.AppThemePreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private val headerDateFormatter = DateTimeFormatter.ofPattern("M月d日")
private val headerColor = Color(0xFFFFBB51)
private val headerTextColor = Color(0xFFFFE6AE)
private val panelColor = Color(0xFFFFF9EC)
private val noteBackgroundColor = Color(0xFFFFF2D4)
private val inactiveTextColor = Color(0xFFFFE2A8)
private val categoryLabelColor = Color(0xFF8C6239)

@Composable
internal fun ManualAddRoute(
    viewModel: ManualAddViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    ManualAddScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = viewModel::back,
        onTypeChanged = viewModel::onTypeChanged,
        onCategorySelected = viewModel::onCategorySelected,
        onNameChanged = viewModel::onNameChanged,
        onCommentChanged = viewModel::onCommentChanged,
        onDateChanged = viewModel::onDateChanged,
        onShowAmountDialog = viewModel::showAmountDialog,
        onAmountDraftChanged = viewModel::onAmountDraftChanged,
        onCalculatorInput = viewModel::onCalculatorInput,
        onCalculatorDelete = viewModel::onCalculatorDelete,
        onCalculatorClear = viewModel::onCalculatorClear,
        onCompleteTrailingDot = viewModel::completeTrailingDotIfNeeded,
        onConfirmAmount = viewModel::confirmAmount,
        onSave = viewModel::save,
        onClear = viewModel::clearForm
    )
}

@Composable
private fun ManualAddScreen(
    uiState: ManualAddUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onTypeChanged: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onNameChanged: (String) -> Unit,
    onCommentChanged: (String) -> Unit,
    onDateChanged: (LocalDate) -> Unit,
    onShowAmountDialog: (Boolean) -> Unit,
    onAmountDraftChanged: (String) -> Unit,
    onCalculatorInput: (String) -> Unit,
    onCalculatorDelete: () -> Unit,
    onCalculatorClear: () -> Unit,
    onCompleteTrailingDot: () -> Unit,
    onConfirmAmount: () -> Unit,
    onSave: () -> Unit,
    onClear: () -> Unit
) {
    val form = when (uiState) {
        is ManualAddUiState.Editing -> uiState.form
        is ManualAddUiState.Saving -> uiState.form
    }
    val isSaving = uiState is ManualAddUiState.Saving
    val categoryList = if (form.selectedType == Bill.TYPE_OUT) form.outCategories else form.inCategories
    val selectedCategory = if (form.selectedCategory.isNotBlank()) form.selectedCategory else categoryList.firstOrNull().orEmpty()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(form.showAmountDialog, form.amountDraft) {
        if (!form.showAmountDialog) return@LaunchedEffect
        if (!form.amountDraft.endsWith('.')) return@LaunchedEffect
        delay(1200)
        onCompleteTrailingDot()
    }
    LaunchedEffect(form.showAmountDialog) {
        if (!form.showAmountDialog) return@LaunchedEffect
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }
    LaunchedEffect(categoryList, form.selectedCategory) {
        if (categoryList.isNotEmpty() && form.selectedCategory !in categoryList) {
            onCategorySelected(categoryList.first())
        }
    }

    if (form.showAmountDialog) {
        AlertDialog(
            onDismissRequest = { onShowAmountDialog(false) },
            title = { AppText(text = "输入金额") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = form.amountDraft,
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false,
                        singleLine = true,
                        readOnly = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        label = { AppText(text = "金额/表达式") }
                    )
                    CalculatorPad(
                        onInput = onCalculatorInput,
                        onDelete = onCalculatorDelete,
                        onClear = onCalculatorClear
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onConfirmAmount) { AppText(text = "确定") }
            },
            dismissButton = {
                TextButton(onClick = { onShowAmountDialog(false) }) { AppText(text = "取消") }
            }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = panelColor
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                HeaderSection(
                    form = form,
                    selectedCategory = selectedCategory,
                    onBack = onBack,
                    onTypeChanged = onTypeChanged,
                    onNameChanged = onNameChanged,
                    onCommentChanged = onCommentChanged,
                    onDateChanged = onDateChanged,
                    onShowAmountDialog = onShowAmountDialog,
                    onSave = onSave,
                    onClear = onClear
                )
                CategorySection(
                    categories = categoryList,
                    selectedCategory = selectedCategory,
                    onCategorySelected = onCategorySelected,
                    onShowAmountDialog = onShowAmountDialog,
                    modifier = Modifier.weight(1f)
                )
            }

            if (isSaving) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(
    form: ManualAddForm,
    selectedCategory: String,
    onBack: () -> Unit,
    onTypeChanged: (String) -> Unit,
    onNameChanged: (String) -> Unit,
    onCommentChanged: (String) -> Unit,
    onDateChanged: (LocalDate) -> Unit,
    onShowAmountDialog: (Boolean) -> Unit,
    onSave: () -> Unit,
    onClear: () -> Unit
) {
    val context = LocalContext.current
    val iconPair = categoryIcons(selectedCategory)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerColor)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.outline_arrow_back_ios_new_24),
                    contentDescription = "返回",
                    tint = Color.White
                )
            }
            ExpenseIncomeTabs(
                selectedType = form.selectedType,
                onTypeChanged = onTypeChanged,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onSave,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.outline_done_24),
                    contentDescription = "保存",
                    tint = Color.White
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .size(75.dp)
                    .background(noteBackgroundColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconPair.second),
                    contentDescription = selectedCategory,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(42.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BasicTextField(
                    value = form.name,
                    onValueChange = { onNameChanged(it.take(4)) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = headerTextColor,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        if (form.name.isBlank()) {
                            Text("账目名称", color = inactiveTextColor, style = MaterialTheme.typography.titleMedium)
                        }
                        innerTextField()
                    }
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = form.date.format(headerDateFormatter),
                        color = Color.White,
                        modifier = Modifier.clickable {
                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    onDateChanged(LocalDate.of(year, month + 1, dayOfMonth))
                                },
                                form.date.year,
                                form.date.monthValue - 1,
                                form.date.dayOfMonth
                            ).show()
                        }
                    )
                    Text(text = "  ▾", color = Color.White)
                    Spacer(modifier = Modifier.size(12.dp))
                    Text(
                        text = selectedCategory.ifBlank { "账目类别" },
                        color = inactiveTextColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(noteBackgroundColor, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    BasicTextField(
                        value = form.comment,
                        onValueChange = onCommentChanged,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = categoryLabelColor),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { innerTextField ->
                            if (form.comment.isBlank()) {
                                Text("请输入备注", color = categoryLabelColor.copy(alpha = 0.8f))
                            }
                            innerTextField()
                        }
                    )
                }
            }

            Column(
                modifier = Modifier.padding(top = 2.dp),
                horizontalAlignment = Alignment.End
            ) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.restar_ui),
                        contentDescription = "清空",
                        tint = Color.White
                    )
                }
                Text(
                    text = form.amount,
                    color = headerTextColor,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .widthIn(min = 86.dp)
                        .padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun CategorySection(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onShowAmountDialog: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(panelColor, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 14.dp)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val iconPair = categoryIcons(category)
                CategoryGridItem(
                    name = category,
                    iconRes = if (category == selectedCategory) iconPair.second else iconPair.first,
                    selected = category == selectedCategory,
                    onClick = {
                        onCategorySelected(category)
                        onShowAmountDialog(true)
                    }
                )
            }
        }
    }
}

@Composable
private fun CategoryGridItem(
    name: String,
    iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = name,
            tint = Color.Unspecified,
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = name,
            color = if (selected) headerColor else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun ExpenseIncomeTabs(
    selectedType: String,
    onTypeChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderTabItem(
            text = "支出",
            selected = selectedType == Bill.TYPE_OUT,
            onClick = { onTypeChanged(Bill.TYPE_OUT) }
        )
        Spacer(modifier = Modifier.size(24.dp))
        HeaderTabItem(
            text = "收入",
            selected = selectedType == Bill.TYPE_IN,
            onClick = { onTypeChanged(Bill.TYPE_IN) }
        )
    }
}

@Composable
private fun HeaderTabItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else inactiveTextColor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .size(width = 30.dp, height = 2.dp)
                .background(if (selected) Color.White else Color.Transparent)
        )
    }
}

@Composable
private fun CalculatorPad(
    onInput: (String) -> Unit,
    onDelete: () -> Unit,
    onClear: () -> Unit
) {
    val rows = listOf(
        listOf("7", "8", "9", "/"),
        listOf("4", "5", "6", "*"),
        listOf("1", "2", "3", "-"),
        listOf("0", ".", "+", "⌫")
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                row.forEach { token ->
                    Button(
                        onClick = {
                            when (token) {
                                "⌫" -> onDelete()
                                else -> onInput(token)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        AppText(text = token)
                    }
                }
            }
        }
        Button(onClick = onClear, modifier = Modifier.fillMaxWidth()) {
            AppText(text = "清空")
        }
    }
}

private fun categoryIcons(category: String): Pair<Int, Int> {
    return when (category) {
        "保险" -> R.drawable.baoxian1 to R.drawable.baoxian
        "餐饮" -> R.drawable.canying1 to R.drawable.canying
        "服饰" -> R.drawable.fushi1 to R.drawable.fushi
        "服务" -> R.drawable.fuwu1 to R.drawable.fuwu
        "公益" -> R.drawable.gongyi1 to R.drawable.gongyi
        "购物" -> R.drawable.gouwu1 to R.drawable.gouwu
        "交通" -> R.drawable.jiaotong1 to R.drawable.jiaotong
        "教育" -> R.drawable.jiaoyu to R.drawable.jiaoyu1
        "旅行" -> R.drawable.lvxing1 to R.drawable.lvxing
        "医疗" -> R.drawable.yiliao1 to R.drawable.yiliao
        "娱乐" -> R.drawable.yule1 to R.drawable.yule
        "运动" -> R.drawable.yundong1 to R.drawable.yundong
        "工资" -> R.drawable.gongzi to R.drawable.gongzi1
        "兼职" -> R.drawable.jianzhi to R.drawable.jianzhi1
        "理财" -> R.drawable.licai to R.drawable.licai1
        "礼金" -> R.drawable.lijin to R.drawable.lijin1
        "转账" -> R.drawable.zhuanzhang to R.drawable.zhuanzhang1
        else -> R.drawable.category to R.drawable.category
    }
}

@Preview(showBackground = true)
@Composable
private fun ManualAddScreenPreview() {
    val mockForm = ManualAddForm(
        outCategories = listOf("餐饮", "交通", "购物"),
        inCategories = listOf("工资", "兼职"),
        selectedCategory = "餐饮"
    )
    val mockState = ManualAddUiState.Editing(form = mockForm)
    AppThemePreview {
        ManualAddScreen(
            uiState = mockState,
            snackbarHostState = remember { SnackbarHostState() },
            onBack = {},
            onTypeChanged = {},
            onCategorySelected = {},
            onNameChanged = {},
            onCommentChanged = {},
            onDateChanged = {},
            onShowAmountDialog = {},
            onAmountDraftChanged = {},
            onCalculatorInput = {},
            onCalculatorDelete = {},
            onCalculatorClear = {},
            onCompleteTrailingDot = {},
            onConfirmAmount = {},
            onSave = {},
            onClear = {}
        )
    }
}
