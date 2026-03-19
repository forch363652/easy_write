@file:OptIn(ExperimentalMaterial3Api::class)

package com.joker.kit.feature.bill

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.joker.kit.core.model.entity.Bill
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

enum class BillEditAction {
    ADD, EDIT
}

class BillEditableState(
    val bill: Bill? = null,
    amount: String,
    comment: String,
    datetime: String,
    category: String,
    name: String,
    transactionPartner: String,
    type: String
) {
    var amount by mutableStateOf(amount)
    var comment by mutableStateOf(comment)
    var datetime by mutableStateOf(datetime)
    var category by mutableStateOf(category)
    var name by mutableStateOf(name)
    var transactionPartner by mutableStateOf(transactionPartner)
    var type by mutableStateOf(type)

    fun toBill(): Bill {
        val parsedDateTime = runCatching {
            LocalDateTime.parse(datetime, dateTimeFormatter)
        }.getOrElse { LocalDateTime.now() }
        val parsedAmount = amount.toBigDecimalOrNull() ?: 0.toBigDecimal()
        return (bill ?: Bill()).copy(
            amount = parsedAmount,
            comment = comment,
            datetime = parsedDateTime,
            date = parsedDateTime.toLocalDate(),
            category = category,
            transactionPartner = transactionPartner,
            name = name,
            type = type
        )
    }
}

fun Bill.getEditableState(): BillEditableState {
    return BillEditableState(
        bill = this,
        amount = amount.toString(),
        comment = comment,
        datetime = datetime.format(dateTimeFormatter),
        category = category,
        name = name,
        transactionPartner = transactionPartner,
        type = type
    )
}

@Composable
fun BillEditDialog(
    billEditableState: BillEditableState,
    billEditAction: BillEditAction,
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(dismissOnClickOutside = false),
    onConfirm: () -> Unit,
    onConfirmText: String = if (billEditAction == BillEditAction.ADD) "添加" else "修改",
    moreButton: @Composable (RowScope.() -> Unit)? = null
) {
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        Surface(
            color = AlertDialogDefaults.containerColor,
            shape = AlertDialogDefaults.shape,
            modifier = Modifier.wrapContentSize()
        ) {
            Column {
                Text(
                    text = "账单",
                    modifier = Modifier.padding(24.dp)
                )
                BillEditPage(billEditableState)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    moreButton?.invoke(this)
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismissRequest) { Text("取消") }
                    TextButton(onClick = onConfirm) { Text(onConfirmText) }
                }
            }
        }
    }
}

@Composable
fun BillEditPage(
    bill: BillEditableState,
    modifier: Modifier = Modifier
        .padding(horizontal = 24.dp)
        .verticalScroll(rememberScrollState())
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = bill.name,
            onValueChange = { bill.name = it },
            label = { Text("名称") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.transactionPartner,
            onValueChange = { bill.transactionPartner = it },
            label = { Text(if (bill.type == Bill.TYPE_OUT) "商户" else "来源") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.category,
            onValueChange = { bill.category = it },
            label = { Text("类别") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.amount,
            onValueChange = { bill.amount = it },
            label = { Text("金额") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.datetime,
            onValueChange = { bill.datetime = it },
            label = { Text("日期(yyyy-MM-dd HH:mm:ss)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.comment,
            onValueChange = { bill.comment = it },
            label = { Text("备注") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.type,
            onValueChange = { bill.type = it },
            label = { Text("类型(in/out)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BillEditPagePreview() {
    val mockState = BillEditableState(
        amount = "100.00",
        comment = "午餐",
        datetime = "2025-03-18 12:00:00",
        category = "餐饮",
        name = "外卖",
        transactionPartner = "美团",
        type = Bill.TYPE_OUT
    )
    AppThemePreview {
        BillEditPage(bill = mockState)
    }
}

@Preview(showBackground = true)
@Composable
private fun BillEditDialogPreview() {
    val mockState = BillEditableState(
        amount = "100.00",
        comment = "午餐",
        datetime = "2025-03-18 12:00:00",
        category = "餐饮",
        name = "外卖",
        transactionPartner = "美团",
        type = Bill.TYPE_OUT
    )
    AppThemePreview {
        BillEditDialog(
            billEditableState = mockState,
            billEditAction = BillEditAction.ADD,
            onDismissRequest = {},
            onConfirm = {}
        )
    }
}
