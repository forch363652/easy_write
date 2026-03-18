package com.joker.kit.feature.main.viewmodel

import androidx.lifecycle.viewModelScope
import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.data.repository.BillRepository
import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.state.UserState
import com.joker.kit.navigation.AppNavigator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

/** 统计视图模式：年视图 / 月视图 */
enum class StatisticsViewMode {
    Year,
    Month
}

/** 折线图单点数据（用于趋势分析） */
data class LineChartData(
    val xLabels: List<String>,
    val outValues: List<Float>,
    val inValues: List<Float>
)

/** 饼图单条（分类 + 金额） */
data class PieChartSlice(
    val category: String,
    val amount: Float
)

/** 统计页图表与筛选数据 */
data class StatisticsContent(
    val viewMode: StatisticsViewMode = StatisticsViewMode.Year,
    val selectedYear: Int = LocalDate.now().year,
    val selectedMonth: Int = LocalDate.now().month.value,
    val lineChartData: LineChartData = LineChartData(emptyList(), emptyList(), emptyList()),
    val pieChartOut: List<PieChartSlice> = emptyList(),
    val pieChartIn: List<PieChartSlice> = emptyList()
)

/** 统计页 UI 状态：内容展示 / 刷新中 */
sealed interface StatisticsUiState {
    data class Content(val data: StatisticsContent = StatisticsContent()) : StatisticsUiState
    data class Refreshing(val content: StatisticsContent) : StatisticsUiState
}

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState,
    private val billRepository: BillRepository
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {
    private val _uiState = MutableStateFlow<StatisticsUiState>(StatisticsUiState.Content())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    init {
        viewModelScope.launch {
            billRepository.getAllId()
                .flowOn(Dispatchers.IO)
                .collect { loadChartData() }
        }
    }

    private fun currentContent(): StatisticsContent = when (val s = _uiState.value) {
        is StatisticsUiState.Content -> s.data
        is StatisticsUiState.Refreshing -> s.content
    }

    /** 切换年/月视图并刷新图表 */
    fun setViewMode(mode: StatisticsViewMode) {
        val content = currentContent()
        if (content.viewMode == mode) return
        _uiState.value = StatisticsUiState.Content(data = content.copy(viewMode = mode))
        loadChartData()
    }

    /** 设置筛选年份（年视图）并刷新 */
    fun setSelectedYear(year: Int) {
        _uiState.value = StatisticsUiState.Content(data = currentContent().copy(selectedYear = year))
        loadChartData()
    }

    /** 设置筛选年月（月视图）并刷新 */
    fun setSelectedYearMonth(year: Int, month: Int) {
        _uiState.value = StatisticsUiState.Content(data = currentContent().copy(selectedYear = year, selectedMonth = month))
        loadChartData()
    }

    /** 仅加载图表数据（不拉取远程） */
    fun loadChartData() {
        viewModelScope.launch {
            val content = currentContent()
            val year = content.selectedYear
            val month = if (content.viewMode == StatisticsViewMode.Month) content.selectedMonth else null
            runCatching {
                withContext(Dispatchers.IO) {
                    Pair(
                        getLineChartData(year, month),
                        getPieChartData(year, month)
                    )
                }
            }.onSuccess { (line, pie) ->
                _uiState.value = StatisticsUiState.Content(
                    data = content.copy(
                        lineChartData = line,
                        pieChartOut = pie.first,
                        pieChartIn = pie.second
                    )
                )
            }
        }
    }

    /** 同步账单后刷新图表 */
    fun refresh() {
        if (_uiState.value is StatisticsUiState.Refreshing) return
        viewModelScope.launch {
            val content = currentContent()
            _uiState.value = StatisticsUiState.Refreshing(content = content)
            val message = if (!userState.isLoggedIn.value) {
                navigate(routeInterceptor.getLoginRoute())
                "请先登录后再刷新统计页，正在跳转登录"
            } else {
                runCatching {
                    billRepository.syncPendingBills()
                    billRepository.syncBills()
                }.fold(
                    onSuccess = { "统计页数据已刷新" },
                    onFailure = { "刷新失败: ${it.message ?: "未知错误"}" }
                )
            }
            _snackbarMessages.emit(message)
            _uiState.value = StatisticsUiState.Content(data = content)
            loadChartData()
        }
    }

    private suspend fun getLineChartData(year: Int, month: Int?): LineChartData {
        val labelList = if (month == null) getMonthRangesByYear(year) else getDayRangesByMonth(year, month)
        val dateFormat = if (month == null)
            DateTimeFormatter.ofPattern("yyyy-MM")
        else
            DateTimeFormatter.ofPattern("MM-dd")
        val xLabels = labelList.map { it.first.format(dateFormat) }
        val outValues = labelList.map { (start, end) ->
            billRepository.getTotalAmount(start, end, null, Bill.TYPE_OUT).toDouble().toFloat()
        }
        val inValues = labelList.map { (start, end) ->
            billRepository.getTotalAmount(start, end, null, Bill.TYPE_IN).toDouble().toFloat()
        }
        return LineChartData(xLabels, outValues, inValues)
    }

    private suspend fun getPieChartData(year: Int, month: Int?): Pair<List<PieChartSlice>, List<PieChartSlice>> {
        val (start, end) = if (month == null) getYearRange(year) else getMonthRange(year, month)
        val outCategories = billRepository.getAllCategoriesInRange(start, end, Bill.TYPE_OUT)
        val inCategories = billRepository.getAllCategoriesInRange(start, end, Bill.TYPE_IN)
        val outSlices = outCategories.map { category ->
            val amount = billRepository.getTotalAmount(start, end, category, Bill.TYPE_OUT)
            PieChartSlice(category, amount.toDouble().toFloat())
        }.filter { it.amount > 0f }
        val inSlices = inCategories.map { category ->
            val amount = billRepository.getTotalAmount(start, end, category, Bill.TYPE_IN)
            PieChartSlice(category, amount.toDouble().toFloat())
        }.filter { it.amount > 0f }
        return Pair(
            if (outSlices.isEmpty()) listOf(PieChartSlice("暂无支出", 0f)) else outSlices,
            if (inSlices.isEmpty()) listOf(PieChartSlice("暂无收入", 0f)) else inSlices
        )
    }

    private fun getMonthRangesByYear(year: Int): List<Pair<LocalDate, LocalDate>> {
        return (1..12).map { m ->
            val start = LocalDate.of(year, m, 1)
            val end = start.plusMonths(1)
            Pair(start, end)
        }
    }

    private fun getDayRangesByMonth(year: Int, month: Int): List<Pair<LocalDate, LocalDate>> {
        val yearMonth = YearMonth.of(year, month)
        val days = yearMonth.lengthOfMonth()
        return (1..days).map { d ->
            val start = LocalDate.of(year, month, d)
            val end = start.plusDays(1)
            Pair(start, end)
        }
    }

    private fun getYearRange(year: Int): Pair<LocalDate, LocalDate> {
        val start = LocalDate.of(year, 1, 1)
        return Pair(start, start.plusYears(1))
    }

    private fun getMonthRange(year: Int, month: Int): Pair<LocalDate, LocalDate> {
        val start = LocalDate.of(year, month, 1)
        return Pair(start, start.plusMonths(1))
    }
}
