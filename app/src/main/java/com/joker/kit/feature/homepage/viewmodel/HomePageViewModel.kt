package com.joker.kit.feature.homepage.viewmodel

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.data.repository.BillRepository
import com.joker.kit.core.data.repository.BillSaveResult
import com.joker.kit.core.data.repository.BillUserRepository
import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.model.entity.BillUser
import com.joker.kit.core.state.UserState
import com.joker.kit.core.util.toast.ToastUtils
import com.joker.kit.feature.bill.Categories
import com.joker.kit.navigation.AppNavigator
import com.joker.kit.navigation.routes.AuthRoutes
import com.joker.kit.navigation.routes.ImageRecognizeRoutes
import com.joker.kit.navigation.routes.ManualAddRoutes
import com.joker.kit.navigation.routes.SmartAddRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class HomePageViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState,
    private val billRepository: BillRepository,
    private val billUserRepository: BillUserRepository
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {
    private val _uiState = MutableStateFlow<HomePageUiState>(HomePageUiState.Content())
    val uiState: StateFlow<HomePageUiState> = _uiState.asStateFlow()

    private fun currentContent(): HomePageUiState.Content = when (val s = _uiState.value) {
        is HomePageUiState.Content -> s
    }

    private val filters = uiState
        .map { (it as? HomePageUiState.Content)?.filters ?: HomeFilters() }
        .distinctUntilChanged()

    val pagingBills: Flow<PagingData<Bill>> = filters
        .flatMapLatest { filter ->
            billRepository.getPagingData(
                startDate = filter.startDate,
                endDate = filter.endDate,
                category = filter.category,
                type = filter.type,
                onlyUnsynced = filter.onlyUnsynced
            )
        }
        .cachedIn(viewModelScope)

    val totalOutAmount: StateFlow<BigDecimal> = filters
        .flatMapLatest { filter ->
            billRepository.getTotalAmountFlow(
                startDate = filter.startDate,
                endDate = filter.endDate,
                category = if (filter.type == Bill.TYPE_OUT || filter.type == null) filter.category else "__none__",
                type = Bill.TYPE_OUT
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BigDecimal.ZERO)

    val totalInAmount: StateFlow<BigDecimal> = filters
        .flatMapLatest { filter ->
            billRepository.getTotalAmountFlow(
                startDate = filter.startDate,
                endDate = filter.endDate,
                category = if (filter.type == Bill.TYPE_IN || filter.type == null) filter.category else "__none__",
                type = Bill.TYPE_IN
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BigDecimal.ZERO)

    init {
        refreshActiveUser()
        syncMaxDate()
        refreshCategories()
    }

    fun onTypeChanged(type: String?) {
        val c = currentContent()
        _uiState.value = HomePageUiState.Content(
            filters = c.filters.copy(type = type, category = null),
            categories = c.categories,
            activeUser = c.activeUser
        )
        refreshCategories()
    }

    fun onCategoryChanged(category: String?) {
        val c = currentContent()
        _uiState.value = HomePageUiState.Content(
            filters = c.filters.copy(category = category),
            categories = c.categories,
            activeUser = c.activeUser
        )
    }

    fun toggleOnlyUnsynced() {
        val c = currentContent()
        _uiState.value = HomePageUiState.Content(
            filters = c.filters.copy(onlyUnsynced = !c.filters.onlyUnsynced),
            categories = c.categories,
            activeUser = c.activeUser
        )
    }

    fun onStartDateChanged(date: LocalDate?) {
        val c = currentContent()
        _uiState.value = HomePageUiState.Content(
            filters = c.filters.copy(startDate = date),
            categories = c.categories,
            activeUser = c.activeUser
        )
    }

    fun onEndDateChanged(date: LocalDate) {
        val c = currentContent()
        _uiState.value = HomePageUiState.Content(
            filters = c.filters.copy(endDate = date),
            categories = c.categories,
            activeUser = c.activeUser
        )
    }

    fun setRecentSevenDays() {
        val c = currentContent()
        val end = LocalDate.now()
        _uiState.value = HomePageUiState.Content(
            filters = c.filters.copy(
                startDate = end.minusDays(6),
                endDate = end
            ),
            categories = c.categories,
            activeUser = c.activeUser
        )
    }

    fun clearDateRange() {
        val c = currentContent()
        _uiState.value = HomePageUiState.Content(
            filters = c.filters.copy(
                startDate = null,
                endDate = LocalDate.now()
            ),
            categories = c.categories,
            activeUser = c.activeUser
        )
    }

    fun deleteBill(bill: Bill) {
        viewModelScope.launch {
            runCatching {
                billRepository.deleteBill(bill)
            }.onSuccess {
                ToastUtils.showSuccess("删除成功")
            }.onFailure {
                ToastUtils.showError("删除失败: ${it.message}")
            }
        }
    }

    suspend fun updateBill(bill: Bill): BillSaveResult {
        return billRepository.updateBill(bill)
    }

    fun updateBillWithFeedback(bill: Bill) {
        viewModelScope.launch {
            runCatching {
                billRepository.updateBill(bill)
            }.onSuccess { result ->
                when {
                    result.remoteUploaded -> ToastUtils.showSuccess("更新成功，已同步云端")
                    result.pendingSync -> ToastUtils.showWarning("更新成功，已保存本地，待自动同步")
                    else -> ToastUtils.showSuccess("更新成功")
                }
            }.onFailure {
                ToastUtils.showError("更新失败: ${it.message}")
            }
        }
    }

    suspend fun getAllCategoryGroups(): Categories {
        val outList = billRepository.getAllCategories(Bill.TYPE_OUT)
        val inList = billRepository.getAllCategories(Bill.TYPE_IN)
        return Categories(outList = outList, inList = inList)
    }

    fun addSampleBill() {
        viewModelScope.launch {
            val activeUser = billUserRepository.getOrCreateActiveUser()
            val now = LocalDate.now()
            val bill = Bill(
                username = activeUser.username,
                amount = BigDecimal("23.50"),
                comment = "示例账单",
                datetime = now.atStartOfDay(),
                date = now,
                category = "餐饮",
                transactionPartner = "演示商户",
                name = "午餐",
                type = Bill.TYPE_OUT,
                isSynced = null
            )
            runCatching {
                billRepository.insertBill(bill)
            }.onSuccess {
                ToastUtils.showSuccess("已新增示例账单")
            }.onFailure {
                ToastUtils.showError("新增失败: ${it.message}")
            }
            refreshActiveUser()
        }
    }

    fun syncBills() {
        viewModelScope.launch {
            if (!userState.isLoggedIn.value) {
                ToastUtils.showWarning("请先登录后再同步账单")
                return@launch
            }
            runCatching {
                billRepository.syncPendingBills()
                billRepository.syncBills()
            }.onSuccess {
                syncMaxDate()
                refreshCategories()
                refreshActiveUser()
                ToastUtils.showSuccess("账单已同步")
            }.onFailure {
                ToastUtils.showError("同步失败: ${it.message}")
            }
        }
    }

    fun openSmartAdd() {
        if (!userState.isLoggedIn.value) {
            ToastUtils.showWarning("请先登录后再使用智能添加")
            navigate(AuthRoutes.Login)
            return
        }
        navigate(SmartAddRoutes.SmartAdd)
    }

    fun openManualAdd() {
        if (!userState.isLoggedIn.value) {
            ToastUtils.showWarning("请先登录后再手动添加")
            navigate(AuthRoutes.Login)
            return
        }
        navigate(ManualAddRoutes.ManualAdd)
    }

    fun openImageRecognize() {
        if (!userState.isLoggedIn.value) {
            ToastUtils.showWarning("请先登录后再使用图片识别")
            navigate(AuthRoutes.Login)
            return
        }
        navigate(ImageRecognizeRoutes.Picker)
    }

    private fun syncMaxDate() {
        viewModelScope.launch {
            val c = currentContent()
            val maxDate = billRepository.getMaxDate() ?: return@launch
            if (maxDate.isAfter(c.filters.endDate)) {
                _uiState.value = HomePageUiState.Content(
                    filters = c.filters.copy(endDate = maxDate),
                    categories = c.categories,
                    activeUser = c.activeUser
                )
            }
        }
    }

    private fun refreshCategories() {
        viewModelScope.launch {
            val c = currentContent()
            val categories = billRepository.getAllCategories(c.filters.type)
            _uiState.value = HomePageUiState.Content(
                filters = c.filters,
                categories = categories,
                activeUser = c.activeUser
            )
        }
    }

    private fun refreshActiveUser() {
        viewModelScope.launch {
            val c = currentContent()
            _uiState.value = HomePageUiState.Content(
                filters = c.filters,
                categories = c.categories,
                activeUser = billUserRepository.getActiveUser()
            )
        }
    }
}

data class HomeFilters(
    val startDate: LocalDate? = null,
    val endDate: LocalDate = LocalDate.now(),
    val category: String? = null,
    val type: String? = null,
    val onlyUnsynced: Boolean = false
)

/** 首页 UI 状态：筛选、分类与当前用户 */
sealed interface HomePageUiState {
    data class Content(
        val filters: HomeFilters = HomeFilters(),
        val categories: List<String> = emptyList(),
        val activeUser: BillUser? = null
    ) : HomePageUiState
}
