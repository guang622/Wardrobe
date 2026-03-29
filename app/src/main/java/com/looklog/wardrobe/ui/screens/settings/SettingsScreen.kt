package com.looklog.wardrobe.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.looklog.wardrobe.ui.theme.Gray500
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()
    val importState by viewModel.importState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // 导出完成/失败提示
    LaunchedEffect(exportState) {
        when (exportState) {
            is ExportState.Done -> {
                snackbarHostState.showSnackbar("导出成功")
                viewModel.resetExportState()
            }
            is ExportState.Error -> {
                snackbarHostState.showSnackbar("导出失败：${(exportState as ExportState.Error).message}")
                viewModel.resetExportState()
            }
            else -> {}
        }
    }

    // 导入完成/失败提示
    LaunchedEffect(importState) {
        when (val s = importState) {
            is ImportState.Done -> {
                snackbarHostState.showSnackbar("导入完成，共 ${s.count} 件衣物")
                viewModel.resetImportState()
            }
            is ImportState.Error -> {
                snackbarHostState.showSnackbar("导入失败：${s.message}")
                viewModel.resetImportState()
            }
            else -> {}
        }
    }

    // 让用户选择保存位置
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        uri?.let { viewModel.exportToUri(context, it) }
    }

    // 让用户选择要导入的 ZIP
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.importData(context, it) }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("设置", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "完全本地存储，保护你的隐私",
                style = MaterialTheme.typography.bodyMedium,
                color = Gray500
            )

            Spacer(Modifier.height(4.dp))

            // 导出卡片
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("导出衣橱数据", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("选择位置保存 ZIP 备份文件", style = MaterialTheme.typography.bodySmall, color = Gray500)
                    }
                    if (exportState is ExportState.Exporting) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        IconButton(onClick = {
                            val timestamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                            exportLauncher.launch("looklog_backup_$timestamp.zip")
                        }) {
                            Icon(Icons.Outlined.FileDownload, contentDescription = "导出", tint = Color(0xFF34C759))
                        }
                    }
                }
            }

            // 导入卡片
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("导入衣橱数据", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("从 ZIP 备份文件恢复（追加模式）", style = MaterialTheme.typography.bodySmall, color = Gray500)
                    }
                    if (importState is ImportState.Importing) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        IconButton(onClick = { importLauncher.launch("application/zip") }) {
                            Icon(Icons.Outlined.FileUpload, contentDescription = "导入", tint = Color(0xFF34C759))
                        }
                    }
                }
            }
        }
    }
}
