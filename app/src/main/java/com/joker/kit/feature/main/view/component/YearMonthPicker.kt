package com.joker.kit.feature.main.view.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.joker.kit.core.designsystem.theme.AppThemePreview
import java.time.LocalDate

private const val YEAR_RANGE = 10

/**
 * 年份选择弹窗（用于统计页年视图）
 */
@Composable
internal fun YearPickerDialog(
    currentYear: Int,
    onSelected: (Int) -> Unit,
    onDismissRequest: () -> Unit,
    title: String = "选择年份"
) {
    val scrollState = rememberScrollState()
    val current = LocalDate.now().year
    val years = (current - YEAR_RANGE..current + 2).reversed()

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                years.forEach { year ->
                    val selected = year == currentYear
                    Text(
                        text = "${year}年",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelected(year)
                                onDismissRequest()
                            }
                            .padding(vertical = 12.dp, horizontal = 16.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) { Text("取消") }
        }
    )
}

/**
 * 年月选择弹窗（用于统计页月视图）
 */
@Composable
internal fun YearMonthPickerDialog(
    currentYear: Int,
    currentMonth: Int,
    onSelected: (year: Int, month: Int) -> Unit,
    onDismissRequest: () -> Unit,
    title: String = "选择年月"
) {
    val scrollState = rememberScrollState()
    val current = LocalDate.now()
    val years = (current.year - YEAR_RANGE..current.year + 1).reversed()
    val months = (1..12).map { Pair(it, "${it}月") }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                years.forEach { year ->
                    months.forEach { (month, label) ->
                        val selected = year == currentYear && month == currentMonth
                        Text(
                            text = "${year}年${label}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelected(year, month)
                                    onDismissRequest()
                                }
                                .padding(vertical = 8.dp, horizontal = 16.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) { Text("取消") }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun YearPickerDialogPreview() {
    AppThemePreview {
        YearPickerDialog(
            currentYear = LocalDate.now().year,
            onSelected = {},
            onDismissRequest = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun YearMonthPickerDialogPreview() {
    val now = LocalDate.now()
    AppThemePreview {
        YearMonthPickerDialog(
            currentYear = now.year,
            currentMonth = now.month.value,
            onSelected = { _, _ -> },
            onDismissRequest = {}
        )
    }
}
