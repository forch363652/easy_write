@file:OptIn(ExperimentalMaterial3Api::class)

package com.joker.kit.feature.bill

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.joker.kit.core.model.entity.Bill

data class Categories(
    val outList: List<String> = emptyList(),
    val inList: List<String> = emptyList()
)

@Composable
fun CategoryPickerDialog(
    currentType: String? = null,
    currentCategory: String? = null,
    categories: Categories,
    nullCategoriesButtonText: String = "全部类别",
    onDismissRequest: () -> Unit,
    onSelected: (type: String?, category: String?) -> Unit,
    properties: DialogProperties = DialogProperties()
) {
    var selectedCategory by remember { mutableStateOf(currentCategory) }
    var type by remember { mutableStateOf(currentType) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
        confirmButton = {
            TextButton(
                onClick = { onSelected(type, selectedCategory) },
                enabled = selectedCategory != null && type != null
            ) { Text(text = "确定") }
        },
        dismissButton = {
            TextButton(onClick = { onSelected(null, null) }) {
                Text(text = nullCategoriesButtonText)
            }
        },
        title = { Text(text = "选择类别") },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .wrapContentSize()
                    .height(300.dp)
            ) {
                item(span = { GridItemSpan(2) }) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (categories.outList.isEmpty()) "支出（暂无数据）" else "支出",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
                items(categories.outList) { item ->
                    CategoryItem(
                        category = item,
                        selected = type == Bill.TYPE_OUT && selectedCategory == item,
                        onSelected = {
                            type = Bill.TYPE_OUT
                            selectedCategory = it
                        }
                    )
                }
                item(span = { GridItemSpan(2) }) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (categories.inList.isEmpty()) "收入（暂无数据）" else "收入",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
                items(categories.inList) { item ->
                    CategoryItem(
                        category = item,
                        selected = type == Bill.TYPE_IN && selectedCategory == item,
                        onSelected = {
                            type = Bill.TYPE_IN
                            selectedCategory = it
                        }
                    )
                }
            }
        }
    )
}

@Composable
private fun CategoryItem(
    selected: Boolean,
    category: String,
    onSelected: (String) -> Unit
) {
    TextButton(
        onClick = {
            if (!selected) onSelected(category)
        },
        colors = if (selected) {
            ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.primary
            )
        } else {
            ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
        }
    ) {
        Text(
            text = category,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Preview
@Composable
private fun CategoryPickerDialogPreview() {
    CategoryPickerDialog(
        categories = Categories(
            outList = listOf("餐饮", "交通"),
            inList = listOf("工资", "奖金")
        ),
        onDismissRequest = {},
        onSelected = { _, _ -> }
    )
}
