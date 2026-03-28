package com.looklog.wardrobe.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions
import com.google.mlkit.vision.segmentation.Segmentation
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object BackgroundRemover {

    private val segmenter by lazy {
        val options = SelfieSegmenterOptions.Builder()
            .setDetectorMode(SelfieSegmenterOptions.SINGLE_IMAGE_MODE)
            .build()
        Segmentation.getClient(options)
    }

    /**
     * Removes the background from [bitmap] and returns a new ARGB_8888 bitmap
     * where the background pixels are transparent.
     */
    suspend fun removeBackground(bitmap: Bitmap): Bitmap = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)
        segmenter.process(image)
            .addOnSuccessListener { result ->
                val mask = result.buffer
                val maskWidth = result.width
                val maskHeight = result.height

                val output = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(output)
                canvas.drawBitmap(bitmap, 0f, 0f, null)

                // Scale mask to bitmap size
                val scaleX = bitmap.width.toFloat() / maskWidth
                val scaleY = bitmap.height.toFloat() / maskHeight

                val pixels = IntArray(bitmap.width * bitmap.height)
                bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

                mask.rewind()
                for (my in 0 until maskHeight) {
                    for (mx in 0 until maskWidth) {
                        val confidence = mask.float
                        val bx = (mx * scaleX).toInt().coerceIn(0, bitmap.width - 1)
                        val by = (my * scaleY).toInt().coerceIn(0, bitmap.height - 1)
                        val idx = by * bitmap.width + bx
                        if (confidence < 0.5f) {
                            pixels[idx] = Color.TRANSPARENT
                        }
                    }
                }

                val result2 = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
                result2.setPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                if (cont.isActive) cont.resume(result2)
            }
            .addOnFailureListener { e ->
                if (cont.isActive) cont.resumeWithException(e)
            }
    }

    /**
     * Composites [bitmap] onto a white background after background removal.
     * Returns a square-cropped bitmap suitable for display.
     */
    suspend fun processForWardrobe(bitmap: Bitmap): Bitmap {
        val noBackground = removeBackground(bitmap)
        val size = minOf(noBackground.width, noBackground.height)
        val white = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(white)
        canvas.drawColor(Color.WHITE)
        val dx = (size - noBackground.width) / 2f
        val dy = (size - noBackground.height) / 2f
        canvas.drawBitmap(noBackground, dx, dy, Paint().apply { isAntiAlias = true })
        return white
    }
}
