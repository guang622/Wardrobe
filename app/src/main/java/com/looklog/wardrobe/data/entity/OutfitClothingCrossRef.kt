package com.looklog.wardrobe.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "outfit_clothing",
    primaryKeys = ["outfitId", "clothingId"],
    foreignKeys = [
        ForeignKey(
            entity = OutfitLog::class,
            parentColumns = ["id"],
            childColumns = ["outfitId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ClothingItem::class,
            parentColumns = ["id"],
            childColumns = ["clothingId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("clothingId")]
)
data class OutfitClothingCrossRef(
    val outfitId: Long,
    val clothingId: Long
)
