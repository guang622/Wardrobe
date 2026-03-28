package com.looklog.wardrobe.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.looklog.wardrobe.WardrobeApp
import com.looklog.wardrobe.data.WardrobeRepository
import com.looklog.wardrobe.data.entity.ClothingItem
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ItemDetailViewModel(private val repository: WardrobeRepository) : ViewModel() {

    private val _itemId = MutableStateFlow<Long?>(null)

    val item: StateFlow<ClothingItem?> = _itemId
        .filterNotNull()
        .flatMapLatest { repository.getItemById(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun loadItem(id: Long) {
        _itemId.value = id
    }

    fun incrementWear() = viewModelScope.launch {
        _itemId.value?.let { repository.incrementWearCount(it) }
    }

    fun deleteItem(onDeleted: () -> Unit) = viewModelScope.launch {
        item.value?.let { clothing ->
            repository.deleteItem(clothing)
            runCatching { java.io.File(clothing.imagePath).delete() }
            runCatching { java.io.File(clothing.originalImagePath).delete() }
            onDeleted()
        }
    }

    fun updateItem(updated: ClothingItem) = viewModelScope.launch {
        repository.updateItem(updated)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WardrobeApp)
                ItemDetailViewModel(app.repository)
            }
        }
    }
}
