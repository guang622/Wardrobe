package com.looklog.wardrobe.data.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class OutfitWithItems(
    @Embedded val outfit: OutfitLog,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = OutfitClothingCrossRef::class,
            parentColumn = "outfitId",
            entityColumn = "clothingId"
        )
    )
    val items: List<ClothingItem>
)
