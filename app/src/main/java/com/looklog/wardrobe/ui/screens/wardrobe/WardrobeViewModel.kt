package com.looklog.wardrobe.ui.screens.wardrobe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.looklog.wardrobe.WardrobeApp
import com.looklog.wardrobe.data.WardrobeRepository
import com.looklog.wardrobe.data.entity.ClothingCategory
import com.looklog.wardrobe.data.entity.ClothingItem
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WardrobeViewModel(private val repository: WardrobeRepository) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<ClothingCategory?>(null)
    val selectedCategory: StateFlow<ClothingCategory?> = _selectedCategory.asStateFlow()

    val allItems: StateFlow<List<ClothingItem>> = repository.getAllItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredItems: StateFlow<List<ClothingItem>> = combine(allItems, _selectedCategory) { items, cat ->
        if (cat == null) items else items.filter { it.category == cat }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectCategory(category: ClothingCategory?) {
        _selectedCategory.value = category
    }

    fun deleteItem(item: ClothingItem) = viewModelScope.launch {
        repository.deleteItem(item)
        // Delete image files from disk
        runCatching { java.io.File(item.imagePath).delete() }
        runCatching { java.io.File(item.originalImagePath).delete() }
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
