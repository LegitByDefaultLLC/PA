package com.legitbydefault.mymedia.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.legitbydefault.mymedia.data.MediaItem
import com.legitbydefault.mymedia.data.MediaType
import kotlinx.coroutines.tasks.await

class ContentIndexer(private val context: Context) {
    private val labeler = ImageLabeling.getClient(
        ImageLabelerOptions.Builder()
            .setConfidenceThreshold(0.6f)
            .build()
    )

    suspend fun extractLabels(item: MediaItem): String {
        val uri = Uri.parse(item.uri)
        val bitmap: Bitmap? = when (item.type) {
            MediaType.PHOTO, MediaType.GIF -> loadBitmapFromUri(uri)
            MediaType.VIDEO -> extractVideoFrame(uri)
        }

        if (bitmap == null) return ""

        val image = InputImage.fromBitmap(bitmap, 0)
        return try {
            val labels = labeler.process(image).await()
            labels.joinToString(",") { it.text.lowercase() }
        } catch (e: Exception) {
            ""
        } finally {
            bitmap.recycle()
        }
    }

    private fun loadBitmapFromUri(uri: Uri): Bitmap? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = false
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (e: Exception) {
        null
    }

    private fun extractVideoFrame(uri: Uri): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            retriever.getFrameAtTime(1_000_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        } catch (e: Exception) {
            null
        } finally {
            retriever.release()
        }
    }
}
