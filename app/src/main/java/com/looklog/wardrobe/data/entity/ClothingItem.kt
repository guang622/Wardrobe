package com.looklog.wardrobe.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Season(val label: String) {
    SPRING("春"),
    SUMMER("夏"),
    AUTUMN("秋"),
    WINTER("冬"),
    ALL("四季")
}

enum class ClothingCategory(val label: String) {
    TOP("上衣"),
    BOTTOM("裤子"),
    SKIRT("裙子"),
    DRESS("套装"),
    OUTERWEAR("外套"),
    SHOES("鞋子"),
    BAG("包袋"),
    ACCESSORY("配饰"),
    SLEEPWEAR("睡衣"),
    RARELY_WORN("不咋穿"),
    OTHER("吊带")
}

@Entity(tableName = "clothing_items")
data class ClothingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: ClothingCategory,
    val color: String = "",
    val price: Double = 0.0,
    val purchaseDate: Long = System.currentTimeMillis(),
    val imagePath: String,           // path to background-removed PNG in internal storage
    val originalImagePath: String,   // path to original photo
    val wearCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val notes: String = "",
    val season: Season = Season.ALL
) {
    val costPerWear: Double
        get() = if (wearCount == 0) price else price / wearCount
}
