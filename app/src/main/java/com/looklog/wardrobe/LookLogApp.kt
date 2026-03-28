package com.looklog.wardrobe

import android.app.Application
import com.looklog.wardrobe.data.WardrobeDatabase
import com.looklog.wardrobe.data.WardrobeRepository

class WardrobeApp : Application() {
    val database by lazy { WardrobeDatabase.getInstance(this) }
    val repository by lazy {
        WardrobeRepository(database.clothingDao(), database.outfitDao())
    }
}
