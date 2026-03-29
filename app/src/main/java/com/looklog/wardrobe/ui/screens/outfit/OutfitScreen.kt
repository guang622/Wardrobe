package com.looklog.wardrobe.ui.screens.outfit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.looklog.wardrobe.data.entity.ClothingItem
import com.looklog.wardrobe.data.entity.OutfitWithItems
import com.looklog.wardrobe.ui.theme.*
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutfitScreen(viewModel: OutfitViewModel) {
    val recentOutfits by viewModel.recentOutfits.collectAsStateWithLifecycle()
    val allItems by viewModel.allItems.collectAsStateWithLifecycle()
    val selectedIds by viewModel.selectedItemIds.collectAsStateWithLifecycle()
    val outfitPhotoPath by viewModel.outfitPhotoPath.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val todayOutfit by viewModel.todayOutfit.collectAsStateWithLifecycle()
    val editingOutfit by viewModel.editingOutfit.collectAsStateWithLifecycle()
    val hasTodayRecord = todayOutfit != null

    var showAddSheet by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var previewImagePath by remember { mutableStateOf<String?>(null) }
    var pendingDeleteOutfit by remember { mutableStateOf<OutfitWithItems?>(null) }
    val listState = rememberLazyListState()

    // 日历选择日期后滚动到对应记录
    LaunchedEffect(selectedDate, recentOutfits) {
        val targetIndex = recentOutfits.indexOfFirst { it.outfit.date == selectedDate }
        if (targetIndex >= 0) {
            listState.animateScrollToItem(targetIndex + 1)
        }
    }

    // 日期选择器
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { viewModel.selectDate(it) }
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

    // 图片全屏预览
    previewImagePath?.let { path ->
        Dialog(
            onDismissRequest = { previewImagePath = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { previewImagePath = null },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = if (path.startsWith("/")) File(path) else path,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { previewImagePath = null },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "关闭", tint = Color.White)
                }
            }
        }
    }

    pendingDeleteOutfit?.let { outfit ->
        AlertDialog(
            onDismissRequest = { pendingDeleteOutfit = null },
            title = { Text("删除穿搭记录") },
            text = { Text("删除后无法恢复，确定要删除吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteOutfit(outfit)
                        pendingDeleteOutfit = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteOutfit = null }) { Text("取消") }
            }
        )
    }

    if (showAddSheet) {
        AddOutfitSheet(
            allItems = allItems,
            selectedIds = selectedIds,
            outfitPhotoPath = outfitPhotoPath,
            isEditing = editingOutfit != null,
            selectedDate = selectedDate,
            onToggle = { viewModel.toggleItem(it) },
            onPhotoSelected = { viewModel.setOutfitPhoto(it) },
            onSave = {
                viewModel.saveOutfit()
                showAddSheet = false
            },
            onDismiss = {
                viewModel.cancelEdit()
                showAddSheet = false
            }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("我的穿搭日记", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showDatePicker = true }) {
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
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 88.dp),
                reverseLayout = true
            ) {
                item {
                    if (!hasTodayRecord) {
                        TimelineEmptyDay(onAdd = { showAddSheet = true })
                    }
                }
                items(recentOutfits, key = { it.outfit.id }) { outfitWithItems ->
                    TimelineOutfitItem(
                        outfitWithItems = outfitWithItems,
                        onDelete = { pendingDeleteOutfit = outfitWithItems },
                        onEdit = {
                            viewModel.startEdit(outfitWithItems)
                            showAddSheet = true
                        },
                        onImageClick = { path -> previewImagePath = path }
                    )
                }
            }

            FloatingActionButton(
                onClick = { showAddSheet = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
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
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        TimelineDateColumn(date = Date())
        Spacer(Modifier.width(16.dp))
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
                Icon(Icons.Outlined.Add, contentDescription = null, tint = Color(0xFF34C759), modifier = Modifier.size(24.dp))
                Text("记录今日穿搭", style = MaterialTheme.typography.bodyMedium, color = Gray500)
            }
        }
    }
    TimelineConnector()
}

@Composable
fun TimelineOutfitItem(
    outfitWithItems: OutfitWithItems,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onImageClick: (String) -> Unit
) {
    val date = Date(outfitWithItems.outfit.date)
    val hasPhoto = outfitWithItems.outfit.photoPath.isNotBlank()
    val dateLabel = remember(outfitWithItems.outfit.date) {
        SimpleDateFormat("yyyy年M月d日 EEEE", Locale.CHINESE).format(date)
    }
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
                // 没有照片时在顶部显示日期
                if (!hasPhoto) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Gray500
                    )
                    Spacer(Modifier.height(8.dp))
                }
                // 今日穿搭大图（如果有）
                if (hasPhoto) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Gray100)
                            .clickable { onImageClick(outfitWithItems.outfit.photoPath) }
                    ) {
                        AsyncImage(
                            model = File(outfitWithItems.outfit.photoPath),
                            contentDescription = "今日穿搭",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // 日期标签
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.45f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(dateLabel, style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                        // 点击提示
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(8.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f))
                                .padding(6.dp)
                        ) {
                            Icon(Icons.Outlined.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                // 单品缩略图
                if (outfitWithItems.items.isNotEmpty()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        outfitWithItems.items.take(4).forEach { item ->
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Gray100)
                                    .clickable { onImageClick(item.imagePath) }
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
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)).background(Gray100),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+${outfitWithItems.items.size - 4}", style = MaterialTheme.typography.labelMedium, color = Gray500)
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
                    Text("${outfitWithItems.items.size} 件单品", style = MaterialTheme.typography.labelMedium, color = Gray500)
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Edit, contentDescription = "编辑", tint = Gray400, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = Gray400, modifier = Modifier.size(18.dp))
                        }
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
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(36.dp)) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(MintGreen),
            contentAlignment = Alignment.Center
        ) {
            Text(dayFormat.format(date), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32))
        }
    }
}

@Composable
fun TimelineConnector() {
    Row(modifier = Modifier.height(16.dp)) {
        Box(modifier = Modifier.width(36.dp), contentAlignment = Alignment.Center) {
            Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(Gray200))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOutfitSheet(
    allItems: List<ClothingItem>,
    selectedIds: Set<Long>,
    outfitPhotoPath: String,
    isEditing: Boolean = false,
    selectedDate: Long = System.currentTimeMillis(),
    onToggle: (Long) -> Unit,
    onPhotoSelected: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val todayStart = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis
    val dateLabel = when {
        isEditing -> "编辑穿搭"
        selectedDate == todayStart -> "记录今日穿搭"
        else -> SimpleDateFormat("M月d日", Locale.CHINESE).format(java.util.Date(selectedDate)) + " 的穿搭"
    }
    val context = LocalContext.current

    // 相册选择
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // 复制到内部存储
            val dir = File(context.filesDir, "outfit_photos")
            dir.mkdirs()
            val dest = File(dir, "outfit_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(it)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            onPhotoSelected(dest.absolutePath)
        }
    }

    // 拍照
    var cameraImageFile by remember { mutableStateOf<File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraImageFile?.absolutePath?.let { onPhotoSelected(it) }
        }
    }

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
                Text(dateLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                TextButton(
                    onClick = onSave,
                    enabled = selectedIds.isNotEmpty() || outfitPhotoPath.isNotBlank()
                ) {
                    Text("保存", color = Color(0xFF34C759), fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(12.dp))

            // 照片区域
            if (outfitPhotoPath.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Gray100)
                ) {
                    AsyncImage(
                        model = File(outfitPhotoPath),
                        contentDescription = "穿搭照片",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            // 拍照 / 相册按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val dir = File(context.filesDir, "outfit_photos")
                        dir.mkdirs()
                        val f = File(dir, "outfit_${System.currentTimeMillis()}.jpg")
                        cameraImageFile = f
                        val uri = androidx.core.content.FileProvider.getUriForFile(
                            context, "${context.packageName}.fileprovider", f
                        )
                        cameraLauncher.launch(uri)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("拍照")
                }
                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("相册")
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("选择今日单品", style = MaterialTheme.typography.labelMedium, color = Gray500)
            Spacer(Modifier.height(8.dp))

            if (allItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                    Text("衣橱还没有衣物", color = Gray500)
                }
            } else {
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
                                if (selected) {
                                    Box(
                                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                                            .size(20.dp).clip(CircleShape).background(Color(0xFF34C759)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                        repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}
