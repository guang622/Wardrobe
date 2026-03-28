package com.looklog.wardrobe.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.looklog.wardrobe.data.dao.ClothingDao
import com.looklog.wardrobe.data.dao.OutfitDao
import com.looklog.wardrobe.data.entity.ClothingCategory
import com.looklog.wardrobe.data.entity.ClothingItem
import com.looklog.wardrobe.data.entity.OutfitClothingCrossRef
import com.looklog.wardrobe.data.entity.OutfitLog

class Converters {
    @TypeConverter
    fun fromCategory(value: ClothingCategory): String = value.name

    @TypeConverter
    fun toCategory(value: String): ClothingCategory = ClothingCategory.valueOf(value)
}

@Database(
    entities = [
        ClothingItem::class,
        OutfitLog::class,
        OutfitClothingCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class WardrobeDatabase : RoomDatabase() {
    abstract fun clothingDao(): ClothingDao
    abstract fun outfitDao(): OutfitDao

    companion object {
        @Volatile private var INSTANCE: WardrobeDatabase? = null

        fun getInstance(context: Context): WardrobeDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    WardrobeDatabase::class.java,
                    "looklog.db"
                ).build().also { INSTANCE = it }
            }
    }
}
