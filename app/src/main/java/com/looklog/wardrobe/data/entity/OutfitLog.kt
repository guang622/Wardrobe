package com.looklog.wardrobe.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "outfit_logs")
data class OutfitLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,          // epoch millis, stored as start-of-day
    val notes: String = "",
    val photoPath: String = "",  // 今日穿搭照片路径
    val createdAt: Long = System.currentTimeMillis()
)
