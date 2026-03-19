package com.joker.kit.feature.main.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.joker.kit.feature.main.view.component.StatisticsLineChart
import com.joker.kit.feature.main.view.component.StatisticsPieChartIn
import com.joker.kit.feature.main.view.component.StatisticsPieChartOut
import com.joker.kit.feature.main.view.component.YearMonthPickerDialog
import com.joker.kit.feature.main.view.component.YearPickerDialog
import com.joker.kit.feature.main.viewmodel.LineChartData
import com.joker.kit.feature.main.viewmodel.PieChartSlice
import com.joker.kit.feature.main.viewmodel.StatisticsContent
import com.joker.kit.feature.main.viewmodel.StatisticsUiState
import com.joker.kit.feature.main.viewmodel.StatisticsViewMode
import com.joker.kit.feature.main.viewmodel.StatisticsViewModel
import com.joker.kit.core.designsystem.theme.AppThemePreview
import kotlinx.coroutines.flow.collectLatest

@Composable
internal fun StatisticsRoute(
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    var showYearPicker by rememberSaveable { mutableStateOf(false) }
    var showYearMonthPicker by rememberSaveable { mutableStateOf(false) }
    val state = uiState
    val content = when (state) {
        is StatisticsUiState.Content -> state.data
        is StatisticsUiState.Refreshing -> state.content
    }

    if (showYearPicker) {
        YearPickerDialog(
            currentYear = content.selectedYear,
            onSelected = { viewModel.setSelectedYear(it) },
            onDismissRequest = { showYearPicker = false }
        )
    }
    if (showYearMonthPicker) {
        YearMonthPickerDialog(
            currentYear = content.selectedYear,
            currentMonth = content.selectedMonth,
            onSelected = { y, m -> viewModel.setSelectedYearMonth(y, m) },
            onDismissRequest = { showYearMonthPicker = false }
        )
    }

    StatisticsScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onRefresh = viewModel::refresh,
        onViewModeSelected = viewModel::setViewMode,
        onShowYearPicker = { showYearPicker = true },
        onShowYearMonthPicker = { showYearMonthPicker = true }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatisticsScreen(
    uiState: StatisticsUiState,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onViewModeSelected: (StatisticsViewMode) -> Unit,
    onShowYearPicker: () -> Unit,
    onShowYearMonthPicker: () -> Unit
) {
    var showReportHint by remember { mutableStateOf(false) }
    val content = when (uiState) {
        is StatisticsUiState.Content -> uiState.data
        is StatisticsUiState.Refreshing -> uiState.content
    }
    val isRefreshing = uiState is StatisticsUiState.Refreshing

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("统计") },
                actions = {
                    TextButton(
                        onClick = {
                            showReportHint = true
                        }
                    ) {
                        Text(
                            "生成报告",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (content.viewMode == StatisticsViewMode.Year) {
                        TextButton(onClick = onShowYearPicker) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${content.selectedYear}年",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Icon(
                                    imageVector = Icons.Default.ExpandMore,
                                    contentDescription = null
                                )
                            }
                        }
                    } else {
                        TextButton(onClick = onShowYearMonthPicker) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "${content.selectedYear}年${content.selectedMonth}月",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Icon(
                                    imageVector = Icons.Default.ExpandMore,
                                    contentDescription = null
                                )
                            }
                        }
                    }
                    IconButton(onClick = onRefresh) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "刷新统计页"
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = content.viewMode.ordinal,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[content.viewMode.ordinal])
                    )
                }
            ) {
                Tab(
                    selected = content.viewMode == StatisticsViewMode.Year,
                    onClick = { onViewModeSelected(StatisticsViewMode.Year) },
                    text = { Text("年视图") }
                )
                Tab(
                    selected = content.viewMode == StatisticsViewMode.Month,
                    onClick = { onViewModeSelected(StatisticsViewMode.Month) },
                    text = { Text("月视图") }
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                ) {
                    StatisticsLineChart(lineChartData = content.lineChartData)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    StatisticsPieChartOut(slices = content.pieChartOut)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    StatisticsPieChartIn(slices = content.pieChartIn)
                }
            }
        }
    }

    if (showReportHint) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showReportHint = false },
            title = { Text("生成报告") },
            text = { Text("报告生成能力建设中，敬请期待。") },
            confirmButton = {
                TextButton(onClick = { showReportHint = false }) { Text("确定") }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticsScreenPreview() {
    val mockContent = StatisticsContent(
        viewMode = StatisticsViewMode.Year,
        selectedYear = 2025,
        selectedMonth = 3,
        lineChartData = LineChartData(
            xLabels = listOf("1月", "2月", "3月"),
            outValues = listOf(1200f, 800f, 1500f),
            inValues = listOf(5000f, 5200f, 4800f)
        ),
        pieChartOut = listOf(
            PieChartSlice("餐饮", 800f),
            PieChartSlice("交通", 300f),
            PieChartSlice("购物", 400f)
        ),
        pieChartIn = listOf(
            PieChartSlice("工资", 8000f),
            PieChartSlice("兼职", 500f)
        )
    )
    AppThemePreview {
        StatisticsScreen(
            uiState = StatisticsUiState.Content(data = mockContent),
            snackbarHostState = remember { SnackbarHostState() },
            onRefresh = {},
            onViewModeSelected = {},
            onShowYearPicker = {},
            onShowYearMonthPicker = {}
        )
    }
}
