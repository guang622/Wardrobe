package com.looklog.wardrobe.ui.screens.wardrobe

import android.content.Context
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.looklog.wardrobe.WardrobeApp
import com.looklog.wardrobe.ai.CategoryClassifier
import com.looklog.wardrobe.data.WardrobeRepository
import com.looklog.wardrobe.data.entity.ClothingCategory
import com.looklog.wardrobe.data.entity.ClothingItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class SortOrder(val label: String) {
    NEWEST("最新添加"),
    NAME("名称"),
    PRICE_DESC("价格从高到低"),
    PRICE_ASC("价格从低到高"),
    WEAR_DESC("穿着最多"),
    COST_ASC("性价比最高")
}

class WardrobeViewModel(private val repository: WardrobeRepository) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<ClothingCategory?>(null)
    val selectedCategory: StateFlow<ClothingCategory?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.NEWEST)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    val allItems: StateFlow<List<ClothingItem>> = repository.getAllItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredItems: StateFlow<List<ClothingItem>> = combine(allItems, _selectedCategory, _searchQuery, _sortOrder) { items, cat, query, sort ->
        items.filter { item ->
            (cat == null || item.category == cat) &&
            (query.isBlank() || item.name.contains(query, ignoreCase = true) ||
                item.color.contains(query, ignoreCase = true))
        }.let { filtered ->
            when (sort) {
                SortOrder.NEWEST    -> filtered.sortedByDescending { it.createdAt }
                SortOrder.NAME      -> filtered.sortedBy { it.name }
                SortOrder.PRICE_DESC -> filtered.sortedByDescending { it.price }
                SortOrder.PRICE_ASC  -> filtered.sortedBy { it.price }
                SortOrder.WEAR_DESC  -> filtered.sortedByDescending { it.wearCount }
                SortOrder.COST_ASC   -> filtered.filter { it.wearCount > 0 && it.price > 0 }
                    .sortedBy { it.costPerWear } +
                    filtered.filter { it.wearCount == 0 || it.price == 0.0 }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectCategory(category: ClothingCategory?) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun incrementWear(id: Long) = viewModelScope.launch {
        repository.incrementWearCount(id)
    }

    fun deleteItem(item: ClothingItem) = viewModelScope.launch {
        repository.deleteItem(item)
        runCatching { java.io.File(item.imagePath).delete() }
        runCatching { java.io.File(item.originalImagePath).delete() }
    }

    data class BatchImportProgress(val done: Int, val total: Int)
    private val _batchProgress = MutableStateFlow<BatchImportProgress?>(null)
    val batchProgress: StateFlow<BatchImportProgress?> = _batchProgress.asStateFlow()

    fun batchImport(context: Context, paths: List<String>) {
        viewModelScope.launch {
            _batchProgress.value = BatchImportProgress(0, paths.size)
            paths.forEachIndexed { index, rawPath ->
                try {
                    val bitmap = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(rawPath) } ?: return@forEachIndexed
                    val category = withContext(Dispatchers.Default) { CategoryClassifier.classify(bitmap) }
                    val savedPath = withContext(Dispatchers.IO) {
                        val dir = File(context.filesDir, "wardrobe")
                        dir.mkdirs()
                        val file = File(dir, "item_${System.currentTimeMillis()}_$index.jpg")
                        FileOutputStream(file).use { bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 92, it) }
                        file.absolutePath
                    }
                    repository.insertItem(
                        ClothingItem(
                            name = category.label,
                            category = category,
                            brand = "",
                            color = "",
                            price = 0.0,
                            purchaseDate = System.currentTimeMillis(),
                            imagePath = savedPath,
                            originalImagePath = rawPath,
                            wearCount = 0,
                            notes = ""
                        )
                    )
                } catch (_: Exception) {}
                _batchProgress.value = BatchImportProgress(index + 1, paths.size)
            }
            _batchProgress.value = null
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WardrobeApp)
                WardrobeViewModel(app.repository)
            }
        }
    }
}
