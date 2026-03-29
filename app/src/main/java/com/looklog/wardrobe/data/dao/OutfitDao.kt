package com.looklog.wardrobe.data.dao

import androidx.room.*
import com.looklog.wardrobe.data.entity.OutfitClothingCrossRef
import com.looklog.wardrobe.data.entity.OutfitLog
import com.looklog.wardrobe.data.entity.OutfitWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface OutfitDao {

    @Transaction
    @Query("SELECT * FROM outfit_logs ORDER BY date DESC")
    fun getAllOutfitsWithItems(): Flow<List<OutfitWithItems>>

    @Transaction
    @Query("SELECT * FROM outfit_logs WHERE date = :date LIMIT 1")
    fun getOutfitByDate(date: Long): Flow<OutfitWithItems?>

    @Transaction
    @Query("SELECT * FROM outfit_logs ORDER BY date DESC LIMIT 30")
    fun getRecentOutfits(): Flow<List<OutfitWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOutfit(outfit: OutfitLog): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRef(crossRef: OutfitClothingCrossRef)

    @Update
    suspend fun updateOutfitLog(outfit: OutfitLog)

    @Delete
    suspend fun deleteCrossRef(crossRef: OutfitClothingCrossRef)

    @Query("DELETE FROM outfit_clothing WHERE outfitId = :outfitId")
    suspend fun clearOutfitItems(outfitId: Long)

    @Query("DELETE FROM outfit_logs WHERE id = :outfitId")
    suspend fun deleteOutfit(outfitId: Long)

    @Query("SELECT COUNT(*) FROM outfit_logs")
    fun getTotalOutfitDays(): Flow<Int>
}
