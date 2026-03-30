package com.looklog.wardrobe.data

import com.looklog.wardrobe.data.dao.ClothingDao
import com.looklog.wardrobe.data.dao.OutfitDao
import com.looklog.wardrobe.data.entity.ClothingCategory
import com.looklog.wardrobe.data.entity.ClothingItem
import com.looklog.wardrobe.data.entity.OutfitClothingCrossRef
import com.looklog.wardrobe.data.entity.OutfitLog
import com.looklog.wardrobe.data.entity.OutfitWithItems
import kotlinx.coroutines.flow.Flow

class WardrobeRepository(
    private val clothingDao: ClothingDao,
    private val outfitDao: OutfitDao
) {
    // Clothing
    fun getAllItems(): Flow<List<ClothingItem>> = clothingDao.getAllItems()
    suspend fun existsByCreatedAt(createdAt: Long): Boolean = clothingDao.countByCreatedAt(createdAt) > 0
    suspend fun outfitExistsByDate(date: Long): Boolean = outfitDao.countByDate(date) > 0
    fun getItemsByCategory(category: ClothingCategory) = clothingDao.getItemsByCategory(category)
    fun getItemById(id: Long) = clothingDao.getItemById(id)
    suspend fun insertItem(item: ClothingItem): Long = clothingDao.insertItem(item)
    suspend fun updateItem(item: ClothingItem) = clothingDao.updateItem(item)
    suspend fun deleteItem(item: ClothingItem) = clothingDao.deleteItem(item)
    suspend fun incrementWearCount(id: Long) = clothingDao.incrementWearCount(id)
    suspend fun decrementWearCount(id: Long) = clothingDao.decrementWearCount(id)

    // Stats
    fun getTotalCount(): Flow<Int> = clothingDao.getTotalCount()
    fun getTotalValue(): Flow<Double?> = clothingDao.getTotalValue()
    fun getTotalWears(): Flow<Int?> = clothingDao.getTotalWears()
    fun getMostWorn(): Flow<List<ClothingItem>> = clothingDao.getMostWorn()
    fun getLeastWorn(): Flow<List<ClothingItem>> = clothingDao.getLeastWorn()

    // Outfits
    fun getAllOutfitsWithItems(): Flow<List<OutfitWithItems>> = outfitDao.getAllOutfitsWithItems()
    fun getOutfitByDate(date: Long): Flow<OutfitWithItems?> = outfitDao.getOutfitByDate(date)
    fun getTotalOutfitDays(): Flow<Int> = outfitDao.getTotalOutfitDays()

    // 正常记录穿搭：插入 outfit 并递增每件衣物的 wearCount
    suspend fun saveOutfit(date: Long, itemIds: List<Long>, notes: String = "", photoPath: String = "") {
        val outfitId = outfitDao.insertOutfit(OutfitLog(date = date, notes = notes, photoPath = photoPath))
        itemIds.forEach { clothingId ->
            outfitDao.insertCrossRef(OutfitClothingCrossRef(outfitId, clothingId))
            clothingDao.incrementWearCount(clothingId)
        }
    }

    suspend fun deleteOutfit(outfitId: Long, itemIds: List<Long>) {
        itemIds.forEach { clothingDao.decrementWearCount(it) }
        outfitDao.deleteOutfit(outfitId)
    }

    // 导入专用：直接插入 outfit，不递增 wearCount（wearCount 已在 clothing 数据中）
    suspend fun importOutfit(date: Long, itemIds: List<Long>, notes: String, photoPath: String) {
        val outfitId = outfitDao.insertOutfit(OutfitLog(date = date, notes = notes, photoPath = photoPath))
        itemIds.forEach { clothingId ->
            outfitDao.insertCrossRef(OutfitClothingCrossRef(outfitId, clothingId))
        }
    }

    suspend fun updateOutfit(outfitId: Long, newItemIds: List<Long>, oldItemIds: List<Long>, notes: String = "", photoPath: String = "", date: Long) {
        oldItemIds.forEach { clothingDao.decrementWearCount(it) }
        outfitDao.clearOutfitItems(outfitId)
        newItemIds.forEach { clothingId ->
            outfitDao.insertCrossRef(OutfitClothingCrossRef(outfitId, clothingId))
            clothingDao.incrementWearCount(clothingId)
        }
        outfitDao.updateOutfitLog(OutfitLog(id = outfitId, date = date, notes = notes, photoPath = photoPath))
    }
}
