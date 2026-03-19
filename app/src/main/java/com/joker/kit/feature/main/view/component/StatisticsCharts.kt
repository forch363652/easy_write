package com.joker.kit.feature.main.view.component

import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.joker.kit.core.designsystem.theme.AppThemePreview
import com.github.aachartmodel.aainfographics.aachartcreator.AAChartModel
import com.github.aachartmodel.aainfographics.aachartcreator.AAChartType
import com.github.aachartmodel.aainfographics.aachartcreator.AAChartView
import com.github.aachartmodel.aainfographics.aaoptionsmodel.AAStyle
import com.joker.kit.core.util.graphics.toArgbHex
import com.joker.kit.core.util.graphics.toRgbHex
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme

/**
 * 趋势分析折线图（消费/收入）
 */
@Composable
internal fun StatisticsLineChart(
    lineChartData: com.joker.kit.feature.main.viewmodel.LineChartData,
    modifier: Modifier = Modifier
) {
    val onBackground = MaterialTheme.colorScheme.onBackground
    val model = AAChartModel()
        .chartType(AAChartType.Line)
        .title("趋势分析")
        .backgroundColor(Color.Transparent.toArgbHex())
        .dataLabelsEnabled(true)
        .legendEnabled(true)
        .categories(lineChartData.xLabels.toTypedArray())
        .series(
            arrayOf(
                com.github.aachartmodel.aainfographics.aachartcreator.AASeriesElement()
                    .name("消费")
                    .data(lineChartData.outValues.toTypedArray()),
                com.github.aachartmodel.aainfographics.aachartcreator.AASeriesElement()
                    .name("收入")
                    .data(lineChartData.inValues.toTypedArray())
            )
        )
        .titleStyle(AAStyle().color(onBackground.toRgbHex()))

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            AAChartView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                aa_drawChartWithChartModel(model)
            }
        },
        update = { view -> view.aa_refreshChartWithChartModel(model) }
    )
}

/**
 * 消费分析饼图
 */
@Composable
internal fun StatisticsPieChartOut(
    slices: List<com.joker.kit.feature.main.viewmodel.PieChartSlice>,
    modifier: Modifier = Modifier
) {
    val onBackground = MaterialTheme.colorScheme.onBackground
    val raw = if (slices.isEmpty()) arrayOf(arrayOf<Any>("暂无支出", 0.0))
    else slices.map { arrayOf<Any>(it.category, it.amount.toDouble()) }.toTypedArray()
    val data: Array<Any> = Array(raw.size) { raw[it] }
    val seriesElement = com.github.aachartmodel.aainfographics.aachartcreator.AASeriesElement()
        .name("金额")
        .data(data)

    val model = AAChartModel()
        .chartType(AAChartType.Pie)
        .title("消费分析")
        .backgroundColor(Color.Transparent.toArgbHex())
        .dataLabelsEnabled(true)
        .legendEnabled(false)
        .series(arrayOf(seriesElement))
        .titleStyle(AAStyle().color(onBackground.toRgbHex()))

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            AAChartView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                aa_drawChartWithChartModel(model)
            }
        },
        update = { view -> view.aa_refreshChartWithChartModel(model) }
    )
}

/**
 * 收入分析饼图
 */
@Composable
internal fun StatisticsPieChartIn(
    slices: List<com.joker.kit.feature.main.viewmodel.PieChartSlice>,
    modifier: Modifier = Modifier
) {
    val onBackground = MaterialTheme.colorScheme.onBackground
    val raw = if (slices.isEmpty()) arrayOf(arrayOf<Any>("暂无收入", 0.0))
    else slices.map { arrayOf<Any>(it.category, it.amount.toDouble()) }.toTypedArray()
    val data: Array<Any> = Array(raw.size) { raw[it] }
    val seriesElement = com.github.aachartmodel.aainfographics.aachartcreator.AASeriesElement()
        .name("金额")
        .data(data)

    val model = AAChartModel()
        .chartType(AAChartType.Pie)
        .title("收入分析")
        .backgroundColor(Color.Transparent.toArgbHex())
        .dataLabelsEnabled(true)
        .legendEnabled(false)
        .series(arrayOf(seriesElement))
        .titleStyle(AAStyle().color(onBackground.toRgbHex()))

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            AAChartView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                aa_drawChartWithChartModel(model)
            }
        },
        update = { view -> view.aa_refreshChartWithChartModel(model) }
    )
}

@Preview(showBackground = true)
@Composable
private fun StatisticsLineChartPreview() {
    val mockData = com.joker.kit.feature.main.viewmodel.LineChartData(
        xLabels = listOf("1月", "2月", "3月"),
        outValues = listOf(1200f, 800f, 1500f),
        inValues = listOf(5000f, 5200f, 4800f)
    )
    AppThemePreview {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            StatisticsLineChart(lineChartData = mockData)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticsPieChartOutPreview() {
    val mockSlices = listOf(
        com.joker.kit.feature.main.viewmodel.PieChartSlice("餐饮", 800f),
        com.joker.kit.feature.main.viewmodel.PieChartSlice("交通", 300f),
        com.joker.kit.feature.main.viewmodel.PieChartSlice("购物", 400f)
    )
    AppThemePreview {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            StatisticsPieChartOut(slices = mockSlices)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatisticsPieChartInPreview() {
    val mockSlices = listOf(
        com.joker.kit.feature.main.viewmodel.PieChartSlice("工资", 8000f),
        com.joker.kit.feature.main.viewmodel.PieChartSlice("兼职", 500f)
    )
    AppThemePreview {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            StatisticsPieChartIn(slices = mockSlices)
        }
    }
}
