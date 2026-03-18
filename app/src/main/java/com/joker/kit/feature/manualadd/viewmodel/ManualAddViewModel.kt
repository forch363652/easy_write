package com.joker.kit.feature.manualadd.viewmodel

import androidx.lifecycle.viewModelScope
import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.data.repository.BillRepository
import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.state.UserState
import com.joker.kit.feature.manualadd.util.ExpressionEvaluator
import com.joker.kit.navigation.AppNavigator
import com.joker.kit.navigation.routes.AuthRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 手动记账表单数据 */
data class ManualAddForm(
    val selectedType: String = Bill.TYPE_OUT,
    val outCategories: List<String> = emptyList(),
    val inCategories: List<String> = emptyList(),
    val selectedCategory: String = "",
    val amount: String = "0.00",
    val amountDraft: String = "0.00",
    val showAmountDialog: Boolean = false,
    val name: String = "",
    val comment: String = "",
    val transactionPartner: String = "",
    val date: LocalDate = LocalDate.now()
)

/** 手动记账页 UI 状态：编辑中 / 保存中 */
sealed interface ManualAddUiState {
    data class Editing(val form: ManualAddForm = ManualAddForm()) : ManualAddUiState
    data class Saving(val form: ManualAddForm) : ManualAddUiState
}

@HiltViewModel
class ManualAddViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState,
    private val billRepository: BillRepository
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {
    private val _uiState = MutableStateFlow<ManualAddUiState>(ManualAddUiState.Editing())
    val uiState: StateFlow<ManualAddUiState> = _uiState.asStateFlow()

    private fun currentForm(): ManualAddForm = when (val s = _uiState.value) {
        is ManualAddUiState.Editing -> s.form
        is ManualAddUiState.Saving -> s.form
    }

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        if (!userState.isLoggedIn.value) {
            _messages.tryEmit("请先登录后再手动添加")
            navigate(AuthRoutes.Login)
        } else {
            refreshCategories()
        }
    }

    fun onTypeChanged(type: String) {
        val form = currentForm()
        val categories = if (type == Bill.TYPE_OUT) form.outCategories else form.inCategories
        _uiState.value = ManualAddUiState.Editing(
            form = form.copy(
                selectedType = type,
                selectedCategory = categories.firstOrNull().orEmpty()
            )
        )
    }

    fun onCategorySelected(category: String) {
        _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(selectedCategory = category))
    }

    fun onNameChanged(value: String) {
        _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(name = value))
    }

    fun onCommentChanged(value: String) {
        _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(comment = value))
    }

    fun onTransactionPartnerChanged(value: String) {
        _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(transactionPartner = value))
    }

    fun onDateChanged(value: LocalDate) {
        _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(date = value))
    }

    fun showAmountDialog(show: Boolean) {
        val form = currentForm()
        _uiState.value = ManualAddUiState.Editing(
            form = form.copy(
                showAmountDialog = show,
                amountDraft = if (show) form.amount else form.amountDraft
            )
        )
    }

    fun onAmountDraftChanged(value: String) {
        _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(amountDraft = value))
    }

    fun onCalculatorInput(token: String) {
        val current = currentForm().amountDraft
        if (token.isBlank()) return
        val tokenChar = token.singleOrNull()

        if (tokenChar != null && tokenChar in operators) {
            if (current.isBlank() || current == "0") {
                _messages.tryEmit("请先输入数字")
                return
            }
            if (current.last() in operators || current.last() == '.') {
                _messages.tryEmit("运算符输入无效")
                return
            }
            _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(amountDraft = current + token))
            return
        }

        if (token == ".") {
            if (current.lastOrNull() in operators || current.isBlank()) {
                _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(amountDraft = "$current${if (current.endsWithAnyOperator()) "" else ""}0."))
                return
            }
            if (current.currentNumberHasDot()) {
                _messages.tryEmit("当前数字已包含小数点")
                return
            }
            _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(amountDraft = current + "."))
            return
        }

        if (token.first().isDigit()) {
            if (current.currentDecimalDigitsCount() >= 2) {
                _messages.tryEmit("小数位最多保留 2 位")
                return
            }
            val next = if (current == "0.00" || current == "0") token else current + token
            if (next.length > 24) {
                _messages.tryEmit("输入过长")
                return
            }
            _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(amountDraft = next))
        }
    }

    fun onCalculatorDelete() {
        val current = currentForm().amountDraft
        val next = current.dropLast(1).ifBlank { "0" }
        _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(amountDraft = next))
    }

    fun onCalculatorClear() {
        _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(amountDraft = "0"))
    }

    fun completeTrailingDotIfNeeded() {
        val current = currentForm().amountDraft
        if (!current.endsWith('.')) return
        _uiState.value = ManualAddUiState.Editing(form = currentForm().copy(amountDraft = "${current}00"))
    }

    fun confirmAmount() {
        val form = currentForm()
        val expression = form.amountDraft.trim()
        if (expression.isBlank() || expression.last() in operators || expression.last() == '.') {
            _messages.tryEmit("表达式不完整")
            return
        }

        val parsed = ExpressionEvaluator.evaluateOrNull(form.amountDraft)
            ?: form.amountDraft.toBigDecimalOrNull()
        if (parsed == null || parsed < BigDecimal.ZERO) {
            _messages.tryEmit("请输入有效金额")
            return
        }
        _uiState.value = ManualAddUiState.Editing(
            form = form.copy(
                amount = parsed.setScale(2, RoundingMode.HALF_UP).toPlainString(),
                showAmountDialog = false
            )
        )
    }

    fun clearForm() {
        val form = currentForm()
        val categories = if (form.selectedType == Bill.TYPE_OUT) form.outCategories else form.inCategories
        _uiState.value = ManualAddUiState.Editing(
            form = form.copy(
                selectedCategory = categories.firstOrNull().orEmpty(),
                amount = "0.00",
                amountDraft = "0.00",
                showAmountDialog = false,
                name = "",
                comment = "",
                transactionPartner = "",
                date = LocalDate.now()
            )
        )
    }

    fun save() {
        val form = currentForm()
        val amountDecimal = form.amount.toBigDecimalOrNull()
        if (amountDecimal == null || amountDecimal < BigDecimal.ZERO) {
            _messages.tryEmit("金额格式不正确")
            return
        }
        if (form.selectedCategory.isBlank()) {
            _messages.tryEmit("请选择分类")
            return
        }

        val bill = Bill(
            amount = amountDecimal,
            comment = form.comment.trim(),
            datetime = form.date.atTime(LocalDateTime.now().toLocalTime()),
            date = form.date,
            category = form.selectedCategory,
            transactionPartner = form.transactionPartner.trim(),
            name = form.name.trim().ifBlank { form.selectedCategory },
            type = form.selectedType
        )

        viewModelScope.launch {
            _uiState.value = ManualAddUiState.Saving(form = form)
            runCatching {
                billRepository.saveBillAndUpload(bill)
            }.onSuccess {
                _uiState.value = ManualAddUiState.Editing(form = form)
                when {
                    it.remoteUploaded -> _messages.emit("保存成功，已同步到云端")
                    it.pendingSync -> _messages.emit("已保存到本地，待网络可用时自动上传")
                    else -> _messages.emit("保存成功")
                }
                navigateBack()
            }.onFailure {
                _uiState.value = ManualAddUiState.Editing(form = form)
                _messages.emit("保存失败: ${it.message}")
            }
        }
    }

    fun back() {
        navigateBack()
    }

    private fun refreshCategories() {
        val form = currentForm()
        val outList = defaultOutCategories
        val inList = defaultInCategories
        val selected = if (form.selectedType == Bill.TYPE_OUT) outList.firstOrNull().orEmpty()
        else inList.firstOrNull().orEmpty()
        _uiState.value = ManualAddUiState.Editing(
            form = form.copy(
                outCategories = outList,
                inCategories = inList,
                selectedCategory = selected
            )
        )
    }

    private companion object {
        val operators = setOf('+', '-', '*', '/')
        val defaultOutCategories = listOf("保险", "餐饮", "服饰", "服务", "公益", "购物", "交通", "教育", "旅行", "医疗", "娱乐", "运动", "转账")
        val defaultInCategories = listOf("工资", "兼职", "理财", "礼金", "转账")
    }
}

private fun String.currentNumberHasDot(): Boolean {
    val lastOperatorIndex = this.indexOfLast { it in setOf('+', '-', '*', '/') }
    val currentSegment = if (lastOperatorIndex >= 0) this.substring(lastOperatorIndex + 1) else this
    return currentSegment.contains('.')
}

private fun String.currentDecimalDigitsCount(): Int {
    val lastOperatorIndex = this.indexOfLast { it in setOf('+', '-', '*', '/') }
    val currentSegment = if (lastOperatorIndex >= 0) this.substring(lastOperatorIndex + 1) else this
    val dotIndex = currentSegment.indexOf('.')
    if (dotIndex < 0) return 0
    return (currentSegment.length - dotIndex - 1).coerceAtLeast(0)
}

private fun String.endsWithAnyOperator(): Boolean {
    val last = this.lastOrNull() ?: return false
    return last in setOf('+', '-', '*', '/')
}
