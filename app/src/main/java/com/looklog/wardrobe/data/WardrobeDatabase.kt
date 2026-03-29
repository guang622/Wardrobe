package com.looklog.wardrobe.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.looklog.wardrobe.data.dao.ClothingDao
import com.looklog.wardrobe.data.dao.OutfitDao
import com.looklog.wardrobe.data.entity.ClothingCategory
import com.looklog.wardrobe.data.entity.ClothingItem
import com.looklog.wardrobe.data.entity.OutfitClothingCrossRef
import com.looklog.wardrobe.data.entity.OutfitLog
import com.looklog.wardrobe.data.entity.Season

class Converters {
    @TypeConverter
    fun fromCategory(value: ClothingCategory): String = value.name

    @TypeConverter
    fun toCategory(value: String): ClothingCategory = ClothingCategory.valueOf(value)

    @TypeConverter
    fun fromSeason(value: Season): String = value.name

    @TypeConverter
    fun toSeason(value: String): Season = runCatching { Season.valueOf(value) }.getOrDefault(Season.ALL)
}

@Database(
    entities = [
        ClothingItem::class,
        OutfitLog::class,
        OutfitClothingCrossRef::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class WardrobeDatabase : RoomDatabase() {
    abstract fun clothingDao(): ClothingDao
    abstract fun outfitDao(): OutfitDao

    companion object {
        @Volatile private var INSTANCE: WardrobeDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE outfit_logs ADD COLUMN photoPath TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE clothing_items ADD COLUMN season TEXT NOT NULL DEFAULT 'ALL'")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE clothing_items_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        color TEXT NOT NULL DEFAULT '',
                        price REAL NOT NULL DEFAULT 0.0,
                        purchaseDate INTEGER NOT NULL,
                        imagePath TEXT NOT NULL,
                        originalImagePath TEXT NOT NULL,
                        wearCount INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL,
                        notes TEXT NOT NULL DEFAULT '',
                        season TEXT NOT NULL DEFAULT 'ALL'
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO clothing_items_new
                    SELECT id, name, category, color, price, purchaseDate, imagePath, originalImagePath, wearCount, createdAt, notes, season
                    FROM clothing_items
                """.trimIndent())
                db.execSQL("DROP TABLE clothing_items")
                db.execSQL("ALTER TABLE clothing_items_new RENAME TO clothing_items")
            }
        }

        fun getInstance(context: Context): WardrobeDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    WardrobeDatabase::class.java,
                    "looklog.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { INSTANCE = it }
            }
    }
}
