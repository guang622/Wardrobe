package com.looklog.wardrobe.ai

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.looklog.wardrobe.data.entity.ClothingCategory
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object CategoryClassifier {

    private val labeler by lazy {
        ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)
    }

    // Map ML Kit label text → ClothingCategory
    private val labelMap: Map<String, ClothingCategory> = mapOf(
        // Tops
        "Shirt" to ClothingCategory.TOP,
        "T-shirt" to ClothingCategory.TOP,
        "Top" to ClothingCategory.TOP,
        "Blouse" to ClothingCategory.TOP,
        "Polo shirt" to ClothingCategory.TOP,
        "Tank top" to ClothingCategory.TOP,
        "Sweater" to ClothingCategory.TOP,
        "Hoodie" to ClothingCategory.TOP,
        "Sweatshirt" to ClothingCategory.TOP,
        // Bottoms
        "Trousers" to ClothingCategory.BOTTOM,
        "Pants" to ClothingCategory.BOTTOM,
        "Jeans" to ClothingCategory.BOTTOM,
        "Shorts" to ClothingCategory.BOTTOM,
        "Leggings" to ClothingCategory.BOTTOM,
        // Skirt
        "Skirt" to ClothingCategory.SKIRT,
        "Miniskirt" to ClothingCategory.SKIRT,
        // Dress
        "Dress" to ClothingCategory.DRESS,
        "Gown" to ClothingCategory.DRESS,
        "Cocktail dress" to ClothingCategory.DRESS,
        // Outerwear
        "Coat" to ClothingCategory.OUTERWEAR,
        "Jacket" to ClothingCategory.OUTERWEAR,
        "Blazer" to ClothingCategory.OUTERWEAR,
        "Cardigan" to ClothingCategory.OUTERWEAR,
        "Windbreaker" to ClothingCategory.OUTERWEAR,
        // Shoes
        "Shoe" to ClothingCategory.SHOES,
        "Footwear" to ClothingCategory.SHOES,
        "Boot" to ClothingCategory.SHOES,
        "Sneakers" to ClothingCategory.SHOES,
        "High heels" to ClothingCategory.SHOES,
        "Sandal" to ClothingCategory.SHOES,
        "Loafer" to ClothingCategory.SHOES,
        // Bag
        "Bag" to ClothingCategory.BAG,
        "Handbag" to ClothingCategory.BAG,
        "Backpack" to ClothingCategory.BAG,
        "Tote bag" to ClothingCategory.BAG,
        "Wallet" to ClothingCategory.BAG,
        "Luggage" to ClothingCategory.BAG,
        // Accessories
        "Hat" to ClothingCategory.ACCESSORY,
        "Cap" to ClothingCategory.ACCESSORY,
        "Scarf" to ClothingCategory.ACCESSORY,
        "Tie" to ClothingCategory.ACCESSORY,
        "Belt" to ClothingCategory.ACCESSORY,
        "Glasses" to ClothingCategory.ACCESSORY,
        "Sunglasses" to ClothingCategory.ACCESSORY,
        "Watch" to ClothingCategory.ACCESSORY,
        "Necklace" to ClothingCategory.ACCESSORY,
        "Ring" to ClothingCategory.ACCESSORY,
        "Bracelet" to ClothingCategory.ACCESSORY,
        // Catch-all clothing
        "Clothing" to ClothingCategory.OTHER,
        "Fashion" to ClothingCategory.OTHER
    )

    suspend fun classify(bitmap: Bitmap): ClothingCategory = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)
        labeler.process(image)
            .addOnSuccessListener { labels ->
                val category = labels
                    .sortedByDescending { it.confidence }
                    .firstNotNullOfOrNull { label ->
                        labelMap.entries.firstOrNull { (key, _) ->
                            label.text.contains(key, ignoreCase = true)
                        }?.value
                    } ?: ClothingCategory.OTHER
                if (cont.isActive) cont.resume(category)
            }
            .addOnFailureListener { e ->
                if (cont.isActive) cont.resumeWithException(e)
            }
    }
}
