package com.looklog.wardrobe.ui.screens.stats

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

data class StatsUiState(
    val totalItems: Int = 0,
    val totalValue: Double = 0.0,
    val totalWears: Int = 0,
    val totalOutfitDays: Int = 0,
    val avgCostPerWear: Double = 0.0,
    val mostWorn: List<ClothingItem> = emptyList(),
    val leastWorn: List<ClothingItem> = emptyList(),
    val categoryBreakdown: Map<ClothingCategory, Int> = emptyMap()
)

private data class CounterState(
    val totalItems: Int,
    val totalValue: Double,
    val totalWears: Int,
    val totalOutfitDays: Int
)

private data class ListState(
    val mostWorn: List<ClothingItem>,
    val leastWorn: List<ClothingItem>,
    val allItems: List<ClothingItem>
)

class StatsViewModel(private val repository: WardrobeRepository) : ViewModel() {

    private val counters: Flow<CounterState> = combine(
        repository.getTotalCount(),
        repository.getTotalValue(),
        repository.getTotalWears(),
        repository.getTotalOutfitDays()
    ) { count, value, wears, days ->
        CounterState(count, value ?: 0.0, wears ?: 0, days)
    }

    private val lists: Flow<ListState> = combine(
        repository.getMostWorn(),
        repository.getLeastWorn(),
        repository.getAllItems()
    ) { most, least, all ->
        ListState(most, least, all)
    }

    val uiState: StateFlow<StatsUiState> = combine(counters, lists) { c, l ->
        val breakdown = l.allItems.groupBy { it.category }.mapValues { it.value.size }
        val avgCostPerWear = if (c.totalWears > 0) c.totalValue / c.totalWears else 0.0
        StatsUiState(
            totalItems = c.totalItems,
            totalValue = c.totalValue,
            totalWears = c.totalWears,
            totalOutfitDays = c.totalOutfitDays,
            avgCostPerWear = avgCostPerWear,
            mostWorn = l.mostWorn,
            leastWorn = l.leastWorn,
            categoryBreakdown = breakdown
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WardrobeApp)
                StatsViewModel(app.repository)
            }
        }
    }
}
