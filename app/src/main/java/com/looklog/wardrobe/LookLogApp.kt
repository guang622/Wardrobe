package com.looklog.wardrobe

import android.app.Application
import com.looklog.wardrobe.data.WardrobeDatabase
import com.looklog.wardrobe.data.WardrobeRepository
import java.io.File

class WardrobeApp : Application() {
    val database by lazy { WardrobeDatabase.getInstance(this) }
    val repository by lazy {
        WardrobeRepository(database.clothingDao(), database.outfitDao())
    }

    override fun onCreate() {
        super.onCreate()
        // 清理上次异常退出遗留的临时导入文件
        File(filesDir, "wardrobe_import").deleteRecursively()
    }
}
