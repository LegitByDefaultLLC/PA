package com.legitbydefault.mymedia.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

enum class MediaType { PHOTO, VIDEO, GIF }

@Entity(tableName = "media_items")
data class MediaItem(
    @PrimaryKey val uri: String,
    val displayName: String,
    val type: MediaType,
    val dateAdded: Long,
    val durationMs: Long = 0L,
    val contentLabels: String = "" // Comma-separated AI tags e.g. "dog,beach,sunset"
)

@Dao
interface MediaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MediaItem>)

    @Query("""
        SELECT * FROM media_items
        WHERE (:type IS NULL OR type = :type)
        AND (:query = '' OR displayName LIKE '%' || :query || '%' OR contentLabels LIKE '%' || :query || '%')
        ORDER BY dateAdded DESC
    """)
    fun searchMedia(query: String, type: MediaType?): Flow<List<MediaItem>>

    @Query("SELECT * FROM media_items WHERE contentLabels = '' LIMIT 50")
    suspend fun getUnlabeledItems(): List<MediaItem>

    @Query("UPDATE media_items SET contentLabels = :labels WHERE uri = :uri")
    suspend fun updateLabels(uri: String, labels: String)
}
