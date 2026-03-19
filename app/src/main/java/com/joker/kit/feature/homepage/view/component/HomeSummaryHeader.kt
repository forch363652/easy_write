package com.joker.kit.feature.homepage.view.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.joker.kit.R
import com.joker.kit.core.designsystem.theme.AppThemePreview
import java.math.BigDecimal

@Composable
internal fun HomeSummaryHeader(
    topPadding: Dp,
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
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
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

@Preview(showBackground = true)
@Composable
private fun HomeSummaryHeaderPreview() {
    AppThemePreview {
        HomeSummaryHeader(
            topPadding = 0.dp,
            totalOut = BigDecimal("1234.56"),
            totalIn = BigDecimal("5678.90")
        )
    }
}
