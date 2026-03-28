package com.looklog.wardrobe.ui.screens.outfit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.looklog.wardrobe.data.entity.ClothingItem
import com.looklog.wardrobe.data.entity.OutfitWithItems
import com.looklog.wardrobe.ui.theme.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutfitScreen(viewModel: OutfitViewModel) {
    val recentOutfits by viewModel.recentOutfits.collectAsStateWithLifecycle()
    var showAddSheet by remember { mutableStateOf(false) }
    val allItems by viewModel.allItems.collectAsStateWithLifecycle()
    val selectedIds by viewModel.selectedItemIds.collectAsStateWithLifecycle()

    if (showAddSheet) {
        AddOutfitSheet(
            allItems = allItems,
            selectedIds = selectedIds,
            onToggle = { viewModel.toggleItem(it) },
            onSave = {
                viewModel.saveOutfit()
                showAddSheet = false
            },
            onDismiss = { showAddSheet = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("我的穿搭日记", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = "日历")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (recentOutfits.isEmpty()) {
                // 空状态 + 今日占位
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    item {
                        TimelineEmptyDay(onAdd = { showAddSheet = true })
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    // 今日空占位（始终显示在顶部）
                    item {
                        TimelineEmptyDay(onAdd = { showAddSheet = true })
                    }
                    // 历史穿搭记录
                    items(recentOutfits, key = { it.outfit.id }) { outfitWithItems ->
                        TimelineOutfitItem(
                            outfitWithItems = outfitWithItems,
                            onDelete = { viewModel.deleteOutfit(outfitWithItems) }
                        )
                    }
                }
            }

            // 绿色添加按钮
            FloatingActionButton(
                onClick = { showAddSheet = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp),
                containerColor = Color(0xFF34C759),
                contentColor = Color.White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(4.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "记录穿搭", modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
fun TimelineEmptyDay(onAdd: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 0.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 左侧日期 + 竖线
        TimelineDateColumn(date = Date())
        Spacer(Modifier.width(16.dp))
        // 空卡片
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MintGreen)
                .clickable(onClick = onAdd),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Outlined.Add,
                    contentDescription = null,
                    tint = Color(0xFF34C759),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    "记录今日穿搭",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gray500
                )
            }
        }
    }
    // 连接线
    TimelineConnector()
}

@Composable
fun TimelineOutfitItem(
    outfitWithItems: OutfitWithItems,
    onDelete: () -> Unit
) {
    val date = Date(outfitWithItems.outfit.date)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        TimelineDateColumn(date = date)
        Spacer(Modifier.width(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // 衣物图片横向列表
                if (outfitWithItems.items.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        outfitWithItems.items.take(4).forEach { item ->
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Gray100)
                            ) {
                                AsyncImage(
                                    model = File(item.imagePath),
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(4.dp)
                                )
                            }
                        }
                        if (outfitWithItems.items.size > 4) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Gray100),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "+${outfitWithItems.items.size - 4}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Gray500
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${outfitWithItems.items.size} 件单品",
                        style = MaterialTheme.typography.labelMedium,
                        color = Gray500
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = "删除",
                            tint = Gray400,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
    TimelineConnector()
}

@Composable
fun TimelineDateColumn(date: Date) {
    val dayFormat = SimpleDateFormat("dd", Locale.getDefault())
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(36.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MintGreen),
            contentAlignment = Alignment.Center
        ) {
            Text(
                dayFormat.format(date),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32)
            )
        }
    }
}

@Composable
fun TimelineConnector() {
    Row(modifier = Modifier.height(16.dp)) {
        Box(modifier = Modifier.width(36.dp), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(Gray200)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOutfitSheet(
    allItems: List<ClothingItem>,
    selectedIds: Set<Long>,
    onToggle: (Long) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("选择今日单品", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                TextButton(
                    onClick = onSave,
                    enabled = selectedIds.isNotEmpty()
                ) {
                    Text("保存", color = Color(0xFF34C759), fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(16.dp))
            if (allItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("衣橱还没有衣物", color = Gray500)
                }
            } else {
                // 2列网格选择
                val chunked = allItems.chunked(3)
                chunked.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            val selected = item.id in selectedIds
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) Color(0xFFE8F5E9) else Gray100)
                                    .border(
                                        width = if (selected) 2.dp else 0.dp,
                                        color = if (selected) Color(0xFF34C759) else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { onToggle(item.id) }
                            ) {
                                AsyncImage(
                                    model = File(item.imagePath),
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(6.dp)
                                )
                            }
                        }
                        // 补齐空格
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
