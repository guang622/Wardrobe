package com.looklog.wardrobe.ui.screens.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.looklog.wardrobe.data.entity.ClothingCategory
import com.looklog.wardrobe.data.entity.ClothingItem
import com.looklog.wardrobe.ui.theme.*
import java.io.File
import kotlin.math.min

private val PIE_COLORS = listOf(
    Color(0xFF34C759), Color(0xFF007AFF), Color(0xFFFF9500),
    Color(0xFFFF3B30), Color(0xFF5856D6), Color(0xFFFF2D55),
    Color(0xFF4CD964), Color(0xFF5AC8FA), Color(0xFFFFCC00),
    Color(0xFFAF52DE), Color(0xFF8E8E93)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: StatsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("统计", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 概览卡片
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(modifier = Modifier.weight(1f), label = "衣物总数",
                        value = "${state.totalItems}", unit = "件")
                    SummaryCard(modifier = Modifier.weight(1f), label = "衣橱总价值",
                        value = if (state.totalValue > 0) "¥${"%,.0f".format(state.totalValue)}" else "—", unit = "")
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(modifier = Modifier.weight(1f), label = "穿搭记录",
                        value = "${state.totalOutfitDays}", unit = "天")
                    SummaryCard(modifier = Modifier.weight(1f), label = "平均实际成本",
                        value = if (state.avgCostPerWear > 0) "¥${"%.1f".format(state.avgCostPerWear)}" else "—",
                        unit = if (state.avgCostPerWear > 0) "/次" else "")
                }
            }

            // 品类饼图
            if (state.categoryBreakdown.isNotEmpty()) {
                item { SectionTitle("品类分布") }
                item { CategoryPieChart(breakdown = state.categoryBreakdown, total = state.totalItems) }
            }

            // 月度穿搭柱状图
            if (state.monthlyOutfits.isNotEmpty()) {
                item { SectionTitle("近期穿搭频率") }
                item { MonthlyBarChart(data = state.monthlyOutfits) }
            }

            // 最常穿
            if (state.mostWorn.isNotEmpty()) {
                item { SectionTitle("最常穿") }
                items(state.mostWorn) { item -> WornRankRow(item = item) }
            }

            // 较少穿
            if (state.leastWorn.isNotEmpty()) {
                item { SectionTitle("较少穿") }
                items(state.leastWorn) { item -> WornRankRow(item = item) }
            }

            // 躺尸清单
            if (state.dormantItems.isNotEmpty()) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SectionTitle("躺尸清单")
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFF9500).copy(alpha = 0.15f)
                        ) {
                            Text(
                                "90天未穿",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFF9500)
                            )
                        }
                    }
                }
                items(state.dormantItems) { item -> WornRankRow(item = item) }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun CategoryPieChart(breakdown: Map<ClothingCategory, Int>, total: Int) {
    val sorted = breakdown.entries.sortedByDescending { it.value }.take(PIE_COLORS.size)
    val fractions = sorted.map { it.value.toFloat() / total }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 饼图
            Canvas(modifier = Modifier.size(180.dp)) {
                val diameter = min(size.width, size.height) * 0.9f
                val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
                val arcSize = Size(diameter, diameter)
                var startAngle = -90f
                fractions.forEachIndexed { i, fraction ->
                    val sweep = fraction * 360f
                    drawArc(
                        color = PIE_COLORS[i % PIE_COLORS.size],
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = true,
                        topLeft = topLeft,
                        size = arcSize
                    )
                    startAngle += sweep
                }
                // 中心挖空（donut）
                drawCircle(
                    color = Color.White,
                    radius = diameter * 0.28f,
                    center = Offset(size.width / 2, size.height / 2)
                )
            }

            Spacer(Modifier.height(12.dp))

            // 图例
            val chunked = sorted.chunked(2)
            chunked.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEachIndexed { idx, entry ->
                        val globalIdx = sorted.indexOf(entry)
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(10.dp)
                                    .background(PIE_COLORS[globalIdx % PIE_COLORS.size], CircleShape)
                            )
                            Text(
                                "${entry.key.label} ${entry.value}件",
                                style = MaterialTheme.typography.labelSmall,
                                color = Gray500
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
fun MonthlyBarChart(data: List<Pair<String, Int>>) {
    val maxVal = data.maxOf { it.second }.coerceAtLeast(1)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                data.forEach { (month, count) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        if (count > 0) {
                            Text(
                                "$count",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF34C759),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        val barFraction = count.toFloat() / maxVal
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(barFraction.coerceAtLeast(0.04f))
                                .background(
                                    if (count == maxVal) Color(0xFF34C759) else Color(0xFFB2DFDB),
                                    RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                )
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                data.forEach { (month, _) ->
                    Text(
                        month,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = Gray500,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryCard(modifier: Modifier = Modifier, label: String, value: String, unit: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Gray100),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = Gray500)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (unit.isNotEmpty()) {
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.bodySmall,
                        color = Gray500,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun WornRankRow(item: ClothingItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(Gray100, RoundedCornerShape(8.dp))
        ) {
            AsyncImage(
                model = File(item.imagePath),
                contentDescription = item.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(4.dp),
                error = androidx.compose.ui.res.painterResource(android.R.drawable.ic_menu_gallery),
                placeholder = androidx.compose.ui.res.painterResource(android.R.drawable.ic_menu_gallery)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(item.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(item.category.label, style = MaterialTheme.typography.bodySmall, color = Gray500)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${item.wearCount} 次",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (item.price > 0 && item.wearCount > 0) {
                Text(
                    "¥${"%.2f".format(item.costPerWear)}/次",
                    style = MaterialTheme.typography.labelSmall,
                    color = Gray500
                )
            }
        }
    }
}
