package com.looklog.wardrobe.ui.screens.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.looklog.wardrobe.WardrobeApp
import com.looklog.wardrobe.data.WardrobeRepository
import com.looklog.wardrobe.data.entity.ClothingCategory
import com.looklog.wardrobe.data.entity.ClothingItem
import com.looklog.wardrobe.data.entity.Season
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

sealed class ExportState {
    object Idle : ExportState()
    object Exporting : ExportState()
    data class Done(val zipPath: String) : ExportState()
    data class Error(val message: String) : ExportState()
}

sealed class ImportState {
    object Idle : ImportState()
    object Importing : ImportState()
    data class Done(val count: Int) : ImportState()
    data class Error(val message: String) : ImportState()
}

class SettingsViewModel(
    private val repository: WardrobeRepository,
    private val appContext: Context
) : ViewModel() {


    private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
    val exportState: StateFlow<ExportState> = _exportState.asStateFlow()

    private val _importState = MutableStateFlow<ImportState>(ImportState.Idle)
    val importState: StateFlow<ImportState> = _importState.asStateFlow()

    fun exportToUri(context: Context, destUri: Uri) = viewModelScope.launch(Dispatchers.IO) {
        _exportState.value = ExportState.Exporting
        try {
            val items = repository.getAllItems().first()
            val outfits = repository.getAllOutfitsWithItems().first()

            val itemsArray = JSONArray()
            items.forEach { item ->
                val obj = JSONObject()
                obj.put("id", item.id)
                obj.put("name", item.name)
                obj.put("category", item.category.name)
                obj.put("season", item.season.name)
                obj.put("color", item.color)
                obj.put("price", item.price)
                obj.put("wearCount", item.wearCount)
                obj.put("purchaseDate", item.purchaseDate)
                obj.put("notes", item.notes)
                obj.put("imagePath", File(item.imagePath).name)
                obj.put("createdAt", item.createdAt)
                itemsArray.put(obj)
            }

            val outfitsArray = JSONArray()
            outfits.forEach { outfitWithItems ->
                val obj = JSONObject()
                obj.put("id", outfitWithItems.outfit.id)
                obj.put("date", outfitWithItems.outfit.date)
                obj.put("notes", outfitWithItems.outfit.notes)
                val photoName = if (outfitWithItems.outfit.photoPath.isNotBlank())
                    File(outfitWithItems.outfit.photoPath).name else ""
                obj.put("photoPath", photoName)
                obj.put("itemIds", JSONArray(outfitWithItems.items.map { it.id }))
                outfitsArray.put(obj)
            }

            val root = JSONObject()
            root.put("version", 1)
            root.put("exportedAt", System.currentTimeMillis())
            root.put("clothing", itemsArray)
            root.put("outfits", outfitsArray)
            val jsonBytes = root.toString(2).toByteArray()

            context.contentResolver.openOutputStream(destUri)?.use { out ->
                ZipOutputStream(out).use { zos ->
                    zos.putNextEntry(ZipEntry("data.json"))
                    zos.write(jsonBytes)
                    zos.closeEntry()
                    items.forEach { item ->
                        val f = File(item.imagePath)
                        if (f.exists()) {
                            zos.putNextEntry(ZipEntry("images/clothing/${f.name}"))
                            f.inputStream().use { it.copyTo(zos) }
                            zos.closeEntry()
                        }
                    }
                    outfits.forEach { outfitWithItems ->
                        if (outfitWithItems.outfit.photoPath.isNotBlank()) {
                            val f = File(outfitWithItems.outfit.photoPath)
                            if (f.exists()) {
                                zos.putNextEntry(ZipEntry("images/outfits/${f.name}"))
                                f.inputStream().use { it.copyTo(zos) }
                                zos.closeEntry()
                            }
                        }
                    }
                }
            } ?: throw Exception("无法写入目标文件")

            _exportState.value = ExportState.Done("")
        } catch (e: Exception) {
            _exportState.value = ExportState.Error(e.message ?: "导出失败")
        }
    }

    fun importData(context: Context, zipUri: Uri) = viewModelScope.launch(Dispatchers.IO) {
        _importState.value = ImportState.Importing
        val tmpDir = File(context.cacheDir, "import_tmp_${System.currentTimeMillis()}")
        try {
            tmpDir.mkdirs()

            // 解压 ZIP
            context.contentResolver.openInputStream(zipUri)?.use { input ->
                ZipInputStream(input).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        val outFile = File(tmpDir, entry.name)
                        outFile.parentFile?.mkdirs()
                        if (!entry.isDirectory) {
                            FileOutputStream(outFile).use { zis.copyTo(it) }
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            }

            val jsonFile = File(tmpDir, "data.json")
            val root = JSONObject(jsonFile.readText())

            // 导入衣物
            val clothingArray = root.getJSONArray("clothing")
            val idMap = mutableMapOf<Long, Long>()
            val clothingDir = File(context.filesDir, "wardrobe").also { it.mkdirs() }

            for (i in 0 until clothingArray.length()) {
                val obj = clothingArray.getJSONObject(i)
                val oldId = obj.getLong("id")
                val imgName = obj.optString("imagePath", "")

                val destImg = File(clothingDir, imgName)
                if (imgName.isNotBlank()) {
                    val srcImg = File(tmpDir, "images/clothing/$imgName")
                    if (srcImg.exists() && !destImg.exists()) srcImg.copyTo(destImg)
                }

                val createdAt = obj.optLong("createdAt", 0L)
                if (createdAt > 0 && repository.existsByCreatedAt(createdAt)) {
                    idMap[oldId] = -1L // 已存在，跳过但记录占位
                    continue
                }

                val item = ClothingItem(
                    name = obj.optString("name", "未命名"),
                    category = runCatching { ClothingCategory.valueOf(obj.getString("category")) }.getOrDefault(ClothingCategory.OTHER),
                    season = runCatching { Season.valueOf(obj.getString("season")) }.getOrDefault(Season.ALL),
                    color = obj.optString("color", ""),
                    price = obj.optDouble("price", 0.0),
                    wearCount = obj.optInt("wearCount", 0),
                    purchaseDate = obj.optLong("purchaseDate", System.currentTimeMillis()),
                    notes = obj.optString("notes", ""),
                    imagePath = destImg.absolutePath,
                    originalImagePath = destImg.absolutePath
                )
                idMap[oldId] = repository.insertItem(item)
            }

            // 导入穿搭记录
            val outfitsArray = root.optJSONArray("outfits") ?: JSONArray()
            val outfitDir = File(context.filesDir, "outfit_photos").also { it.mkdirs() }

            for (i in 0 until outfitsArray.length()) {
                val obj = outfitsArray.getJSONObject(i)
                val photoName = obj.optString("photoPath", "")

                var photoPath = ""
                if (photoName.isNotBlank()) {
                    val destPhoto = File(outfitDir, photoName)
                    if (!destPhoto.exists()) {
                        val srcPhoto = File(tmpDir, "images/outfits/$photoName")
                        if (srcPhoto.exists()) srcPhoto.copyTo(destPhoto)
                    }
                    if (destPhoto.exists()) photoPath = destPhoto.absolutePath
                }

                val date = obj.getLong("date")
                if (repository.outfitExistsByDate(date)) continue

                val itemIdsArr = obj.optJSONArray("itemIds") ?: JSONArray()
                val newItemIds = (0 until itemIdsArr.length())
                    .mapNotNull { idMap[itemIdsArr.getLong(it)]?.takeIf { id -> id > 0 } }

                repository.importOutfit(
                    date = date,
                    itemIds = newItemIds,
                    notes = obj.optString("notes", ""),
                    photoPath = photoPath
                )
            }

            _importState.value = ImportState.Done(clothingArray.length())
        } catch (e: Exception) {
            _importState.value = ImportState.Error(e.message ?: "导入失败")
        } finally {
            tmpDir.deleteRecursively()
        }
    }

    fun resetExportState() { _exportState.value = ExportState.Idle }
    fun resetImportState() { _importState.value = ImportState.Idle }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WardrobeApp
                SettingsViewModel(app.repository, app.applicationContext)
            }
        }
    }
}
