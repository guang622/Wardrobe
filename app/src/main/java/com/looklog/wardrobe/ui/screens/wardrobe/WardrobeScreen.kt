package com.looklog.wardrobe.ui.screens.wardrobe

import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.looklog.wardrobe.data.entity.ClothingCategory
import com.looklog.wardrobe.data.entity.ClothingItem
import com.looklog.wardrobe.ui.theme.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WardrobeScreen(
    viewModel: WardrobeViewModel,
    onCameraClick: () -> Unit,
    onGalleryImages: (List<String>) -> Unit,
    onItemClick: (Long) -> Unit
) {
    val items by viewModel.filteredItems.collectAsStateWithLifecycle()
    val selectedCat by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedSeason by viewModel.selectedSeason.collectAsStateWithLifecycle()
    val allItems by viewModel.allItems.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val batchProgress by viewModel.batchProgress.collectAsStateWithLifecycle()
    val selectedIds by viewModel.selectedIds.collectAsStateWithLifecycle()
    val isSelecting = selectedIds.isNotEmpty()
    var showSearch by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var lastBatchTotal by remember { mutableStateOf(0) }

    LaunchedEffect(batchProgress) {
        if (batchProgress != null) {
            lastBatchTotal = batchProgress!!.total
        } else if (lastBatchTotal > 0) {
            snackbarHostState.showSnackbar("已成功导入 $lastBatchTotal 件衣物")
            lastBatchTotal = 0
        }
    }
    var showAddSheet by remember { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val context = androidx.compose.ui.platform.LocalContext.current

    // 逐张添加（拍照/单张）
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val paths = uris.mapNotNull { uri ->
                val dir = File(context.filesDir, "wardrobe_import")
                dir.mkdirs()
                val dest = File(dir, "import_${System.currentTimeMillis()}_${uri.hashCode()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                dest.absolutePath
            }
            onGalleryImages(paths)
        }
    }

    // 批量一键导入（自动AI处理，不逐张填写）
    val batchGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val paths = uris.mapNotNull { uri ->
                val dir = File(context.filesDir, "wardrobe_import")
                dir.mkdirs()
                val dest = File(dir, "batch_${System.currentTimeMillis()}_${uri.hashCode()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                dest.absolutePath
            }
            viewModel.batchImport(context, paths)
        }
    }

    // 批量删除确认弹窗
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("删除确认") },
            text = { Text("确定要删除选中的 ${selectedIds.size} 件衣物吗？删除后无法恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSelected()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE53935))
                ) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消") }
            }
        )
    }

    // 批量导入进度对话框
    batchProgress?.let { progress ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text("批量导入中") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("正在处理第 ${progress.done + 1} / ${progress.total} 张…")
                    LinearProgressIndicator(
                        progress = { if (progress.total > 0) progress.done.toFloat() / progress.total else 0f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {}
        )
    }

    if (showAddSheet) {
        AddWardrobeSheet(
            onCamera = {
                showAddSheet = false
                onCameraClick()
            },
            onGallery = {
                showAddSheet = false
                galleryLauncher.launch("image/*")
            },
            onBatchImport = {
                showAddSheet = false
                batchGalleryLauncher.launch("image/*")
            },
            onDismiss = { showAddSheet = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
    ) {
        if (items.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Spacer(Modifier.statusBarsPadding().height(56.dp))
                StatsBar(allItems = allItems)
                CategoryTabs(
                    selectedCategory = selectedCat,
                    onCategorySelected = { viewModel.selectCategory(it) }
                )
                SeasonTabs(
                    selectedSeason = selectedSeason,
                    onSeasonSelected = { viewModel.selectSeason(it) }
                )
                EmptyWardrobe(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 88.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = { GridItemSpan(2) }) {
                    Spacer(Modifier.statusBarsPadding().height(56.dp))
                }
                item(span = { GridItemSpan(2) }) {
                    StatsBar(allItems = allItems)
                }
                item(span = { GridItemSpan(2) }) {
                    CategoryTabs(
                        selectedCategory = selectedCat,
                        onCategorySelected = { viewModel.selectCategory(it) }
                    )
                }
                item(span = { GridItemSpan(2) }) {
                    SeasonTabs(
                        selectedSeason = selectedSeason,
                        onSeasonSelected = { viewModel.selectSeason(it) }
                    )
                }
                items(items, key = { it.id }) { item ->
                    WardrobeItemCard(
                        item = item,
                        onClick = {
                            if (isSelecting) viewModel.toggleSelection(item.id)
                            else onItemClick(item.id)
                        },
                        onLongClick = { viewModel.toggleSelection(item.id) },
                        isSelected = item.id in selectedIds,
                        onIncrementWear = { if (!isSelecting) viewModel.incrementWear(item.id) }
                    )
                }
            }
        }

        // 浮动 TopAppBar
        if (showSearch) {
            TopAppBar(
                title = {
                    TextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("搜索名称、颜色…") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        showSearch = false
                        viewModel.setSearchQuery("")
                    }) {
                        Icon(Icons.Outlined.Close, contentDescription = "关闭搜索")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                ),
                scrollBehavior = scrollBehavior,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        } else if (isSelecting) {
            TopAppBar(
                title = { Text("已选 ${selectedIds.size} 件", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.clearSelection() }) {
                        Icon(Icons.Outlined.Close, contentDescription = "取消")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "删除", tint = Color(0xFFE53935))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                ),
                scrollBehavior = scrollBehavior,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        } else {
            TopAppBar(
                title = {
                    Text(
                        "我的衣橱",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { showSearch = true }) {
                        Icon(Icons.Outlined.Search, contentDescription = "搜索")
                    }
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.Outlined.Sort, contentDescription = "排序")
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortOrder.entries.forEach { order ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            order.label,
                                            fontWeight = if (sortOrder == order) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (sortOrder == order) Color(0xFF34C759) else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        viewModel.setSortOrder(order)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                ),
                scrollBehavior = scrollBehavior,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        // 悬浮添加按钮（选择模式时隐藏）
        if (!isSelecting) {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .navigationBarsPadding(),
                containerColor = Color(0xFF34C759),
                contentColor = Color.White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(4.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "添加衣物", modifier = Modifier.size(28.dp))
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWardrobeSheet(onCamera: () -> Unit, onGallery: () -> Unit, onBatchImport: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("添加衣物", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onCamera,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34C759))
            ) {
                Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("拍照添加", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onGallery,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("从相册选择（逐张填写）", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onBatchImport,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF34C759))
            ) {
                Icon(Icons.Outlined.FlashOn, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("批量一键导入（AI自动识别）", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun StatsBar(allItems: List<ClothingItem>) {
    val totalCount = allItems.size
    val totalValue = allItems.sumOf { it.price }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 件数
        Row(
            modifier = Modifier
                .background(Color(0xFFE8F0FE), RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "↑ $totalCount 件",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A73E8)
            )
        }
        // 总价值
        Row(
            modifier = Modifier
                .background(Color(0xFFFFF8E1), RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "¥${"%.2f".format(totalValue)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFF57F17)
            )
        }
    }
}

@Composable
fun CategoryTabs(
    selectedCategory: ClothingCategory?,
    onCategorySelected: (ClothingCategory?) -> Unit
) {
    val categories = listOf(null) + ClothingCategory.entries
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 8.dp)
    ) {
        items(categories) { cat ->
            val isSelected = selectedCategory == cat
            val label = cat?.label ?: "全部"
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (isSelected) Color(0xFF34C759) else Gray100
                    )
                    .clickable { onCategorySelected(cat) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) Color.White else Gray700
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WardrobeItemCard(item: ClothingItem, onClick: () -> Unit, onLongClick: () -> Unit = {}, isSelected: Boolean = false, onIncrementWear: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .then(if (isSelected) Modifier.border(2.dp, Color(0xFF34C759), RoundedCornerShape(12.dp)) else Modifier),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFE8F5E9) else Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // 衣物图片
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(if (isSelected) Color(0xFFE8F5E9) else Gray100)
            ) {
                AsyncImage(
                    model = File(item.imagePath),
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    error = painterResource(android.R.drawable.ic_menu_gallery),
                    placeholder = painterResource(android.R.drawable.ic_menu_gallery)
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                            .size(22.dp).clip(CircleShape).background(Color(0xFF34C759)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
            // 信息区
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                // 第一行：单次成本（主要信息）
                if (item.wearCount > 0 && item.price > 0) {
                    Text(
                        text = "¥${"%.2f".format(item.costPerWear)}/次",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A73E8)
                    )
                } else if (item.price > 0) {
                    Text(
                        text = "¥${"%.2f".format(item.price)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A73E8)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.price > 0) {
                            Text(
                                text = "¥${"%.2f".format(item.price)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Gray500
                            )
                            Text("·", style = MaterialTheme.typography.labelSmall, color = Gray400)
                        }
                        Text(
                            text = "已穿 ${item.wearCount} 次",
                            style = MaterialTheme.typography.labelSmall,
                            color = Gray500
                        )
                    }
                    // 加号按钮
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF34C759))
                            .clickable(onClick = onIncrementWear),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Add,
                            contentDescription = "记录穿着",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SeasonTabs(
    selectedSeason: com.looklog.wardrobe.data.entity.Season?,
    onSeasonSelected: (com.looklog.wardrobe.data.entity.Season?) -> Unit
) {
    val seasons = listOf(null) + com.looklog.wardrobe.data.entity.Season.entries
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 8.dp)
    ) {
        items(seasons) { season ->
            val isSelected = selectedSeason == season
            val label = season?.label ?: "全季"
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) Color(0xFF1A73E8) else Gray100)
                    .clickable { onSeasonSelected(season) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) Color.White else Gray700
                )
            }
        }
    }
}

@Composable
fun EmptyWardrobe(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("衣橱还是空的", style = MaterialTheme.typography.titleMedium, color = Gray500)
        Spacer(Modifier.height(8.dp))
        Text("点击 + 开始添加衣物", style = MaterialTheme.typography.bodyMedium, color = Gray400)
    }
}
