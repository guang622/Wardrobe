package com.looklog.wardrobe.data.dao

import androidx.room.*
import com.looklog.wardrobe.data.entity.ClothingCategory
import com.looklog.wardrobe.data.entity.ClothingItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ClothingDao {

    @Query("SELECT * FROM clothing_items ORDER BY createdAt DESC")
    fun getAllItems(): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE category = :category ORDER BY createdAt DESC")
    fun getItemsByCategory(category: ClothingCategory): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE id = :id")
    fun getItemById(id: Long): Flow<ClothingItem?>

    @Query("SELECT COUNT(*) FROM clothing_items WHERE createdAt = :createdAt")
    suspend fun countByCreatedAt(createdAt: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ClothingItem): Long

    @Update
    suspend fun updateItem(item: ClothingItem)

    @Delete
    suspend fun deleteItem(item: ClothingItem)

    @Query("UPDATE clothing_items SET wearCount = wearCount + 1 WHERE id = :id")
    suspend fun incrementWearCount(id: Long)

    @Query("UPDATE clothing_items SET wearCount = MAX(0, wearCount - 1) WHERE id = :id")
    suspend fun decrementWearCount(id: Long)

    @Query("SELECT COUNT(*) FROM clothing_items")
    fun getTotalCount(): Flow<Int>

    @Query("SELECT SUM(price) FROM clothing_items")
    fun getTotalValue(): Flow<Double?>

    @Query("SELECT SUM(wearCount) FROM clothing_items")
    fun getTotalWears(): Flow<Int?>

    @Query("SELECT * FROM clothing_items ORDER BY wearCount DESC LIMIT 5")
    fun getMostWorn(): Flow<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items ORDER BY wearCount ASC LIMIT 5")
    fun getLeastWorn(): Flow<List<ClothingItem>>
}
