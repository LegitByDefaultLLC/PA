package com.legitbydefault.mymedia.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaStoreRepository(private val context: Context) {

    suspend fun scanAllMedia(): List<MediaItem> = withContext(Dispatchers.IO) {
        val items = mutableListOf<MediaItem>()
        items.addAll(queryImagesAndGifs())
        items.addAll(queryVideos())
        items.sortedByDescending { it.dateAdded }
    }

    private fun queryImagesAndGifs(): List<MediaItem> {
        val results = mutableListOf<MediaItem>()
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.MIME_TYPE
        )

        context.contentResolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val name = cursor.getString(nameCol) ?: "Unknown"
                val dateAdded = cursor.getLong(dateCol)
                val mimeType = cursor.getString(mimeCol) ?: ""
                val contentUri = ContentUris.withAppendedId(collection, id)

                val mediaType = if (
                    mimeType.equals("image/gif", ignoreCase = true) ||
                    name.endsWith(".gif", ignoreCase = true)
                ) {
                    MediaType.GIF
                } else {
                    MediaType.PHOTO
                }

                results.add(
                    MediaItem(
                        uri = contentUri.toString(),
                        displayName = name,
                        type = mediaType,
                        dateAdded = dateAdded
                    )
                )
            }
        }
        return results
    }

    private fun queryVideos(): List<MediaItem> {
        val results = mutableListOf<MediaItem>()
        val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.DURATION
        )

        context.contentResolver.query(
            collection,
            projection,
            null,
            null,
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val name = cursor.getString(nameCol) ?: "Unknown"
                val dateAdded = cursor.getLong(dateCol)
                val duration = cursor.getLong(durationCol)
                val contentUri = ContentUris.withAppendedId(collection, id)

                results.add(
                    MediaItem(
                        uri = contentUri.toString(),
                        displayName = name,
                        type = MediaType.VIDEO,
                        dateAdded = dateAdded,
                        durationMs = duration
                    )
                )
            }
        }
        return results
    }
}
