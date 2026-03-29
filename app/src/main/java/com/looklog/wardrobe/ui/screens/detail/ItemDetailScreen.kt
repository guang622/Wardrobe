package com.looklog.wardrobe.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.looklog.wardrobe.data.entity.ClothingCategory
import com.looklog.wardrobe.data.entity.ClothingItem
import com.looklog.wardrobe.data.entity.Season
import com.looklog.wardrobe.ui.theme.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    viewModel: ItemDetailViewModel,
    itemId: Long,
    onBack: () -> Unit,
    onWearToday: () -> Unit
) {
    LaunchedEffect(itemId) { viewModel.loadItem(itemId) }
    val item by viewModel.item.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showPreview by remember { mutableStateOf(false) }

    // 全屏图片预览
    if (showPreview && item != null) {
        Dialog(
            onDismissRequest = { showPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { showPreview = false },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = File(item!!.imagePath),
                    contentDescription = item!!.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { showPreview = false },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "关闭", tint = Color.White)
                }
            }
        }
    }

    if (showEditDialog && item != null) {
        EditItemDialog(
            item = item!!,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                viewModel.updateItem(updated)
                showEditDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("删除衣物") },
            text = { Text("删除后无法恢复，确定要删除吗？") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.deleteItem { onBack() } },
                    colors = ButtonDefaults.textButtonColors(contentColor = AccentRed)
                ) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("取消") }
            }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("衣物详情", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBackIosNew, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "编辑")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (item == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        val clothing = item!!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // 主图区
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(Gray100)
                    .clickable { showPreview = true }
            ) {
                AsyncImage(
                    model = File(clothing.imagePath),
                    contentDescription = clothing.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    error = androidx.compose.ui.res.painterResource(android.R.drawable.ic_menu_gallery),
                    placeholder = androidx.compose.ui.res.painterResource(android.R.drawable.ic_menu_gallery)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .padding(6.dp)
                ) {
                    Icon(Icons.Outlined.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(Modifier.height(16.dp))

            // 基本信息卡片（薄荷绿）
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MintGreen)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("基本信息", style = MaterialTheme.typography.labelMedium, color = Gray500)

                InfoRow(label = "类别", value = clothing.category.label)
                InfoRow(label = "季节", value = clothing.season.label)
                if (clothing.price > 0) {
                    InfoRow(label = "价格", value = "¥${"%.2f".format(clothing.price)}")
                }

                // 穿着次数增减器
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("穿着次数", style = MaterialTheme.typography.bodyMedium, color = Gray500)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = {
                                if (clothing.wearCount > 0) {
                                    viewModel.updateItem(clothing.copy(wearCount = clothing.wearCount - 1))
                                }
                            },
                            modifier = Modifier.size(32.dp),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = Gray200
                            )
                        ) {
                            Text("−", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Light)
                        }
                        Text(
                            "${clothing.wearCount}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        FilledTonalIconButton(
                            onClick = { viewModel.incrementWear() },
                            modifier = Modifier.size(32.dp),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = Gray200
                            )
                        ) {
                            Text("+", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Light)
                        }
                    }
                }

                if (clothing.price > 0 && clothing.wearCount > 0) {
                    InfoRow(
                        label = "单次成本",
                        value = "¥${"%.2f".format(clothing.costPerWear)}/次"
                    )
                }

                val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(Date(clothing.purchaseDate))
                InfoRow(label = "购买日期", value = dateStr)

                if (clothing.color.isNotBlank()) {
                    InfoRow(label = "颜色", value = clothing.color)
                }
                if (clothing.notes.isNotBlank()) {
                    InfoRow(label = "备注", value = clothing.notes)
                }
            }

            Spacer(Modifier.height(24.dp))

            // 底部操作按钮
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 删除按钮（红色）
                Button(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentRed,
                        contentColor = Color.White
                    )
                ) {
                    Text("删除", fontWeight = FontWeight.SemiBold)
                }
                // 今日穿搭按钮（绿色）
                Button(
                    onClick = onWearToday,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF34C759),
                        contentColor = Color.White
                    )
                ) {
                    Text("今日穿搭", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Gray500)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditItemDialog(
    item: ClothingItem,
    onDismiss: () -> Unit,
    onSave: (ClothingItem) -> Unit
) {
    var name by remember { mutableStateOf(item.name) }
    var color by remember { mutableStateOf(item.color) }
    var price by remember { mutableStateOf(if (item.price > 0) "%.2f".format(item.price) else "") }
    var notes by remember { mutableStateOf(item.notes) }
    var selectedCategory by remember { mutableStateOf(item.category) }
    var expandedCategory by remember { mutableStateOf(false) }
    var selectedSeason by remember { mutableStateOf(item.season) }
    var purchaseDate by remember { mutableStateOf(item.purchaseDate) }
    var showDatePicker by remember { mutableStateOf(false) }

    val accentGreen = Color(0xFF34C759)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accentGreen,
        focusedLabelColor = accentGreen,
        cursorColor = accentGreen
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = purchaseDate)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { purchaseDate = it }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑衣物", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )
                Box {
                    OutlinedTextField(
                        value = selectedCategory.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("分类") },
                        trailingIcon = {
                            IconButton(onClick = { expandedCategory = true }) {
                                Icon(Icons.Outlined.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors
                    )
                    DropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false }
                    ) {
                        ClothingCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.label) },
                                onClick = {
                                    selectedCategory = cat
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }
                // 季节选择
                Text("季节", style = MaterialTheme.typography.labelMedium, color = Gray500)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    com.looklog.wardrobe.data.entity.Season.entries.forEach { season ->
                        val isSel = season == selectedSeason
                        Box(
                            modifier = Modifier
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
                                .background(if (isSel) accentGreen else com.looklog.wardrobe.ui.theme.Gray100)
                                .clickable { selectedSeason = season }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(season.label, style = MaterialTheme.typography.labelMedium,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                val dateStr = remember(purchaseDate) {
                    java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                        .format(java.util.Date(purchaseDate))
                }
                OutlinedTextField(
                    value = dateStr,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("购买日期") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Outlined.CalendarMonth, contentDescription = "选择日期",
                                tint = accentGreen)
                        }
                    }
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("价格（元）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = color,
                    onValueChange = { color = it },
                    label = { Text("颜色") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("备注") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            item.copy(
                                name = name.trim(),
                                category = selectedCategory,
                                color = color.trim(),
                                price = price.toDoubleOrNull() ?: item.price,
                                purchaseDate = purchaseDate,
                                notes = notes.trim(),
                                season = selectedSeason
                            )
                        )
                    }
                },
                colors = ButtonDefaults.textButtonColors(contentColor = accentGreen)
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
