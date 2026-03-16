package com.joker.kit.feature.homepage.view

import android.app.DatePickerDialog as SystemDatePickerDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.joker.kit.R
import com.joker.kit.core.designsystem.theme.AppTheme
import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.util.toast.ToastUtils
import com.joker.kit.feature.bill.BillEditAction
import com.joker.kit.feature.bill.BillEditDialog
import com.joker.kit.feature.bill.Categories
import com.joker.kit.feature.bill.CategoryPickerDialog
import com.joker.kit.feature.bill.getEditableState
import com.joker.kit.feature.homepage.viewmodel.HomePageUiState
import com.joker.kit.feature.homepage.viewmodel.HomePageViewModel
import com.leinardi.android.speeddial.compose.FabWithLabel
import com.leinardi.android.speeddial.compose.SpeedDial
import com.leinardi.android.speeddial.compose.SpeedDialOverlay
import com.leinardi.android.speeddial.compose.SpeedDialState
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

@Composable
internal fun HomePageRoute(
    viewModel: HomePageViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val totalOut by viewModel.totalOutAmount.collectAsState()
    val totalIn by viewModel.totalInAmount.collectAsState()
    val bills = viewModel.pagingBills.collectAsLazyPagingItems()

    HomePageScreen(
        uiState = uiState,
        totalOut = totalOut,
        totalIn = totalIn,
        bills = bills,
        isLoading = bills.loadState.refresh is LoadState.Loading,
        onTypeChanged = viewModel::onTypeChanged,
        onCategoryChanged = viewModel::onCategoryChanged,
        onToggleOnlyUnsynced = viewModel::toggleOnlyUnsynced,
        onStartDateChanged = viewModel::onStartDateChanged,
        onEndDateChanged = viewModel::onEndDateChanged,
        onSetRecentSevenDays = viewModel::setRecentSevenDays,
        onClearDateRange = viewModel::clearDateRange,
        onAddSampleBill = viewModel::addSampleBill,
        onDeleteBill = viewModel::deleteBill,
        onUpdateBill = viewModel::updateBillWithFeedback,
        onSync = viewModel::syncBills,
        loadCategoryGroups = viewModel::getAllCategoryGroups
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomePageScreen(
    uiState: HomePageUiState = HomePageUiState(),
    totalOut: BigDecimal = BigDecimal.ZERO,
    totalIn: BigDecimal = BigDecimal.ZERO,
    bills: LazyPagingItems<Bill>? = null,
    isLoading: Boolean = false,
    onTypeChanged: (String?) -> Unit = {},
    onCategoryChanged: (String?) -> Unit = {},
    onToggleOnlyUnsynced: () -> Unit = {},
    onStartDateChanged: (LocalDate?) -> Unit = {},
    onEndDateChanged: (LocalDate) -> Unit = {},
    onSetRecentSevenDays: () -> Unit = {},
    onClearDateRange: () -> Unit = {},
    onAddSampleBill: () -> Unit = {},
    onDeleteBill: (Bill) -> Unit = {},
    onUpdateBill: (Bill) -> Unit = {},
    onSync: () -> Unit = {},
    loadCategoryGroups: suspend () -> Categories = { Categories() }
) {
    val scope = rememberCoroutineScope()
    var showCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var categoryGroups by remember { mutableStateOf(Categories()) }
    var speedDialState by rememberSaveable { mutableStateOf(SpeedDialState.Collapsed) }
    var overlayVisible by rememberSaveable { mutableStateOf(speedDialState.isExpanded()) }

    if (showCategoryDialog) {
        CategoryPickerDialog(
            currentType = uiState.filters.type,
            currentCategory = uiState.filters.category,
            categories = categoryGroups,
            onDismissRequest = { showCategoryDialog = false },
            onSelected = { type, category ->
                showCategoryDialog = false
                onTypeChanged(type)
                onCategoryChanged(category)
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Text(
                        text = "账单",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                categoryGroups = loadCategoryGroups()
                                showCategoryDialog = true
                            }
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = uiState.filters.category ?: "全部类别",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    IconButton(onClick = onSync) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "同步",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    TextButton(onClick = onToggleOnlyUnsynced) {
                        Text(
                            text = if (uiState.filters.onlyUnsynced) "仅看待同步" else "全部",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            HomeFabMinimal(
                speedDialState = speedDialState,
                onSpeedDialStateChange = { speedDialState = it },
                onOverlayVisible = { overlayVisible = it },
                onManualAdd = onAddSampleBill
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderSection(
                topPadding = innerPadding.calculateTopPadding(),
                totalOut = totalOut,
                totalIn = totalIn
            )
            DateAndTypeSection(
                startDate = uiState.filters.startDate,
                endDate = uiState.filters.endDate,
                onStartDateChanged = onStartDateChanged,
                onEndDateChanged = onEndDateChanged
            )
            BillList(
                bills = bills,
                isLoading = isLoading,
                onDeleteBill = onDeleteBill,
                onUpdateBill = onUpdateBill
            )
        }
        SpeedDialOverlay(
            visible = overlayVisible,
            onClick = {
                overlayVisible = false
                speedDialState = speedDialState.toggle()
            }
        )
    }
}

@Composable
@OptIn(ExperimentalMaterialApi::class, ExperimentalAnimationApi::class,
    ExperimentalMaterial3Api::class
)
private fun HomeFabMinimal(
    speedDialState: SpeedDialState,
    onSpeedDialStateChange: (SpeedDialState) -> Unit,
    onOverlayVisible: (Boolean) -> Unit,
    onManualAdd: () -> Unit
) {
    fun collapseMenu() {
        onOverlayVisible(false)
        onSpeedDialStateChange(SpeedDialState.Collapsed)
    }

    SpeedDial(
        state = speedDialState,
        onFabClick = { expanded ->
            onOverlayVisible(!expanded)
            onSpeedDialStateChange(
                if (expanded) SpeedDialState.Collapsed else SpeedDialState.Expanded
            )
        },
        fabClosedContent = { Icon(Icons.Default.Add, contentDescription = "展开") },
        fabOpenedContent = { Icon(Icons.Default.Close, contentDescription = "收起") }
    ) {
        item {
            FabWithLabel(
                onClick = {
                    collapseMenu()
                    ToastUtils.showWarning("支付宝导入待接入")
                },
                labelContent = { Text("支付宝导入") },
                labelBorder = AssistChipDefaults.assistChipBorder(
                    borderColor = Color.Transparent,
                    borderWidth = 0.dp
                )
            ) {
                Icon(painterResource(id = R.drawable.alipay), contentDescription = null)
            }
        }
        item {
            FabWithLabel(
                onClick = {
                    collapseMenu()
                    ToastUtils.showWarning("微信导入待接入")
                },
                labelContent = { Text("微信导入") },
                labelBorder = AssistChipDefaults.assistChipBorder(
                    borderColor = Color.Transparent,
                    borderWidth = 0.dp
                )
            ) {
                Icon(painterResource(id = R.drawable.wechat), contentDescription = null)
            }
        }
        item {
            FabWithLabel(
                onClick = {
                    collapseMenu()
                    onManualAdd()
                },
                labelContent = { Text("手动添加") },
                labelBorder = AssistChipDefaults.assistChipBorder(
                    borderColor = Color.Transparent,
                    borderWidth = 0.dp
                )
            ) {
                Icon(painterResource(id = R.drawable.edit), contentDescription = null)
            }
        }
        item {
            FabWithLabel(
                onClick = {
                    collapseMenu()
                    ToastUtils.showWarning("图片识别待接入")
                },
                labelContent = { Text("图片识别") },
                labelBorder = AssistChipDefaults.assistChipBorder(
                    borderColor = Color.Transparent,
                    borderWidth = 0.dp
                )
            ) {
                Icon(Icons.Outlined.PhotoCamera, contentDescription = null)
            }
        }
        item {
            FabWithLabel(
                onClick = {
                    collapseMenu()
                    ToastUtils.showWarning("智能添加待接入")
                },
                labelContent = { Text("智能添加") },
                labelBorder = AssistChipDefaults.assistChipBorder(
                    borderColor = Color.Transparent,
                    borderWidth = 0.dp
                )
            ) {
                Icon(painterResource(id = R.drawable.ai), contentDescription = null)
            }
        }
    }
}

@Composable
private fun HeaderSection(
    topPadding: androidx.compose.ui.unit.Dp,
    totalOut: BigDecimal,
    totalIn: BigDecimal
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.bill_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = topPadding + 12.dp, start = 28.dp, end = 28.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("总支出", color = MaterialTheme.colorScheme.onPrimary)
                Text(
                    "￥${"%.2f".format(totalOut)}",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            Text("|", color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.padding(horizontal = 8.dp))
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("总收入", color = MaterialTheme.colorScheme.onPrimary)
                Text(
                    "￥${"%.2f".format(totalIn)}",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun DateTimeSelect(
    date: LocalDate?,
    defaultDisplay: String,
    onDateChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    TextButton(
        onClick = {
            showSystemDatePicker(context, date ?: LocalDate.now(), onDateChange)
        },
//        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary),
        modifier = modifier
    ) {
        val dateText = remember(date) {
            date?.format(dateFormatter) ?: defaultDisplay
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = dateText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFFFFBB51)
            )
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = null,
                tint = Color(0xFFFFBB51)
            )
        }
    }
}


@Composable
private fun DateAndTypeSection(
    startDate: LocalDate?,
    endDate: LocalDate,
    onStartDateChanged: (LocalDate?) -> Unit,
    onEndDateChanged: (LocalDate) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        DateTimeSelect(
            date = startDate,
            defaultDisplay = "开始日期",
            onDateChange = { onStartDateChanged(it) }
        )
        Text(" -> ", color = Color(0xFFFFBB51), fontWeight = FontWeight.Bold)
        DateTimeSelect(
            date = endDate,
            defaultDisplay = "结束日期",
            onDateChange = onEndDateChanged
        )
    }
}

@Composable
private fun BillList(
    bills: LazyPagingItems<Bill>?,
    isLoading: Boolean,
    onDeleteBill: (Bill) -> Unit,
    onUpdateBill: (Bill) -> Unit
) {
    val billCount = bills?.itemCount ?: 0
    when {
        isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        billCount == 0 -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.empty),
                    contentDescription = "暂无数据",
                    modifier = Modifier.size(84.dp)
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text("暂无数据, 快去添加吧！", style = MaterialTheme.typography.titleMedium)
            }
        }

        else -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(billCount) { index ->
                    val bill = bills?.get(index) ?: return@items
                    BillItem(
                        bill = bill,
                        onDeleteBill = onDeleteBill,
                        onUpdateBill = onUpdateBill
                    )
                }
                if (bills?.loadState?.append is LoadState.Loading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.padding(vertical = 12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BillItem(
    bill: Bill,
    onDeleteBill: (Bill) -> Unit,
    onUpdateBill: (Bill) -> Unit
) {
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var editableState by remember(bill) { mutableStateOf(bill.getEditableState()) }

    if (showEditDialog) {
        BillEditDialog(
            billEditableState = editableState,
            billEditAction = BillEditAction.EDIT,
            onDismissRequest = { showEditDialog = false },
            onConfirm = {
                onUpdateBill(editableState.toBill())
                showEditDialog = false
            },
            moreButton = {
                TextButton(onClick = { showDeleteDialog = true }) {
                    Text("删除")
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("确定删除") },
            text = { Text("删除账单") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteBill(bill)
                    showDeleteDialog = false
                }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    val datetimeText = remember(bill.datetime) {
        bill.datetime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    }
    val amountPrefix = if (bill.type == Bill.TYPE_OUT) "-" else "+"
    val amountColor = if (bill.type == Bill.TYPE_OUT) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                editableState = bill.getEditableState()
                showEditDialog = true
            },
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (bill.isSynced == false) {
                        Text(
                            text = "待同步",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9A6700),
                            modifier = Modifier
                                .background(
                                    color = Color(0xFFFFF3E0),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = bill.name.ifBlank { "未命名账单" },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "$amountPrefix${"%.2f".format(bill.amount)}",
                    color = amountColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "类别：${bill.category}${if (bill.transactionPartner.isBlank()) "" else " | ${bill.transactionPartner}"}",
                style = MaterialTheme.typography.bodySmall
            )
            if (bill.comment.isNotBlank()) {
                Text(text = "备注：${bill.comment}", style = MaterialTheme.typography.bodySmall)
            }
            Text(text = datetimeText, style = MaterialTheme.typography.labelSmall)
            HorizontalDivider(modifier = Modifier.padding(top = 8.dp, bottom = 2.dp))
            TextButton(
                onClick = {
                    editableState = bill.getEditableState()
                    showEditDialog = true
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("编辑")
            }
        }
    }
}

private fun showSystemDatePicker(
    context: android.content.Context,
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    SystemDatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            onDateSelected(LocalDate.of(year, month + 1, dayOfMonth))
        },
        initialDate.year,
        initialDate.monthValue - 1,
        initialDate.dayOfMonth
    ).show()
}

@Preview(showBackground = true)
@Composable
private fun HomePageScreenPreview() {
    AppTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            HomePageScreen()
        }
    }
}
