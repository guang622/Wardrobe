package com.looklog.wardrobe.ui.screens.add

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.looklog.wardrobe.WardrobeApp
import com.looklog.wardrobe.ai.BackgroundRemover
import com.looklog.wardrobe.ai.CategoryClassifier
import com.looklog.wardrobe.data.WardrobeRepository
import com.looklog.wardrobe.data.entity.ClothingCategory
import com.looklog.wardrobe.data.entity.ClothingItem
import com.looklog.wardrobe.data.entity.Season
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

sealed class AddItemUiState {
    object Idle : AddItemUiState()
    object Processing : AddItemUiState()   // AI running
    data class Ready(
        val processedBitmap: Bitmap,
        val suggestedCategory: ClothingCategory
    ) : AddItemUiState()
    data class Error(val message: String) : AddItemUiState()
}

class AddItemViewModel(private val repository: WardrobeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AddItemUiState>(AddItemUiState.Idle)
    val uiState: StateFlow<AddItemUiState> = _uiState.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    fun processImage(context: Context, rawImagePath: String) {
        viewModelScope.launch {
            _uiState.value = AddItemUiState.Processing
            try {
                val (bitmap, category) = withContext(Dispatchers.IO) {
                    val bmp = BitmapFactory.decodeFile(rawImagePath)
                    val cat = CategoryClassifier.classify(bmp)
                    Pair(bmp, cat)
                }
                _uiState.value = AddItemUiState.Ready(bitmap, category)
            } catch (e: Exception) {
                _uiState.value = AddItemUiState.Error(e.message ?: "处理失败")
            }
        }
    }


    fun saveItem(
        context: Context,
        rawImagePath: String,
        processedBitmap: Bitmap,
        name: String,
        category: ClothingCategory,
        color: String,
        price: Double,
        notes: String,
        wearCount: Int = 0,
        purchaseDate: Long = System.currentTimeMillis(),
        season: Season = Season.ALL,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val processedPath = withContext(Dispatchers.IO) {
                    val dir = File(context.filesDir, "wardrobe")
                    dir.mkdirs()
                    val filename = "item_${System.currentTimeMillis()}.jpg"
                    val file = File(dir, filename)
                    FileOutputStream(file).use { out ->
                        processedBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                    }
                    file.absolutePath
                }
                repository.insertItem(
                    ClothingItem(
                        name = name.ifBlank { category.label },
                        category = category,
                        color = color,
                        price = price,
                        purchaseDate = purchaseDate,
                        imagePath = processedPath,
                        originalImagePath = rawImagePath,
                        wearCount = wearCount,
                        notes = notes,
                        season = season
                    )
                )
                runCatching { File(rawImagePath).delete() }
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = AddItemUiState.Error(e.message ?: "保存失败")
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun quickSaveItem(
        context: Context,
        rawImagePath: String,
        processedBitmap: Bitmap,
        suggestedCategory: ClothingCategory,
        onSuccess: () -> Unit
    ) {
        saveItem(
            context = context,
            rawImagePath = rawImagePath,
            processedBitmap = processedBitmap,
            name = "",
            category = suggestedCategory,
            color = "",
            price = 0.0,
            notes = "",
            wearCount = 0,
            purchaseDate = System.currentTimeMillis(),
            onSuccess = onSuccess
        )
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WardrobeApp)
                AddItemViewModel(app.repository)
            }
        }
    }
}
