package com.looklog.wardrobe.ui.screens.outfit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.looklog.wardrobe.WardrobeApp
import com.looklog.wardrobe.data.WardrobeRepository
import com.looklog.wardrobe.data.entity.ClothingItem
import com.looklog.wardrobe.data.entity.OutfitWithItems
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

class OutfitViewModel(private val repository: WardrobeRepository) : ViewModel() {

    private val _selectedDate = MutableStateFlow(todayMillis())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    val allItems: StateFlow<List<ClothingItem>> = repository.getAllItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOutfits: StateFlow<List<OutfitWithItems>> = repository.getAllOutfitsWithItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 真实今天的记录，控制「今日空记录」入口的显示
    val todayOutfit: StateFlow<OutfitWithItems?> = repository.getOutfitByDate(todayMillis())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 选中日期的记录，用于保存时判断新建/更新
    val selectedDateOutfit: StateFlow<OutfitWithItems?> = _selectedDate
        .flatMapLatest { repository.getOutfitByDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _selectedItemIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedItemIds: StateFlow<Set<Long>> = _selectedItemIds.asStateFlow()

    private val _outfitPhotoPath = MutableStateFlow("")
    val outfitPhotoPath: StateFlow<String> = _outfitPhotoPath.asStateFlow()

    private val _editingOutfit = MutableStateFlow<OutfitWithItems?>(null)
    val editingOutfit: StateFlow<OutfitWithItems?> = _editingOutfit.asStateFlow()

    fun startEdit(outfit: OutfitWithItems) {
        _editingOutfit.value = outfit
        _selectedItemIds.value = outfit.items.map { it.id }.toSet()
        _outfitPhotoPath.value = outfit.outfit.photoPath
    }

    fun cancelEdit() {
        _editingOutfit.value = null
        _selectedItemIds.value = emptySet()
        _outfitPhotoPath.value = ""
    }

    fun selectDate(millis: Long) {
        _selectedDate.value = dayStart(millis)
        _selectedItemIds.value = emptySet()
        _outfitPhotoPath.value = ""
    }

    fun toggleItem(id: Long) {
        _selectedItemIds.value = _selectedItemIds.value.toMutableSet().also {
            if (it.contains(id)) it.remove(id) else it.add(id)
        }
    }

    fun setOutfitPhoto(path: String) {
        _outfitPhotoPath.value = path
    }

    fun saveOutfit(notes: String = "") = viewModelScope.launch {
        val ids = _selectedItemIds.value.toList()
        val photo = _outfitPhotoPath.value
        val editing = _editingOutfit.value
        if (editing != null) {
            val oldPhoto = editing.outfit.photoPath
            repository.updateOutfit(editing.outfit.id, ids, editing.items.map { it.id }, notes, photo, editing.outfit.date)
            if (oldPhoto.isNotBlank() && oldPhoto != photo) {
                runCatching { File(oldPhoto).delete() }
            }
            _editingOutfit.value = null
        } else {
            val date = _selectedDate.value
            val existing = selectedDateOutfit.value
            if (existing != null) {
                repository.updateOutfit(existing.outfit.id, ids, existing.items.map { it.id }, notes, photo, date)
            } else {
                repository.saveOutfit(date, ids, notes, photo)
            }
        }
        _selectedItemIds.value = emptySet()
        _outfitPhotoPath.value = ""
    }

    fun deleteOutfit(outfit: OutfitWithItems) = viewModelScope.launch {
        repository.deleteOutfit(outfit.outfit.id, outfit.items.map { it.id })
        if (outfit.outfit.photoPath.isNotBlank()) {
            runCatching { File(outfit.outfit.photoPath).delete() }
        }
    }

    private fun todayMillis() = dayStart(System.currentTimeMillis())

    private fun dayStart(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WardrobeApp)
                OutfitViewModel(app.repository)
            }
        }
    }
}
