package com.legitbydefault.mymedia.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.legitbydefault.mymedia.data.MediaItem
import com.legitbydefault.mymedia.data.MediaType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyMediaGalleryScreen(
    items: List<MediaItem>,
    searchQuery: String,
    selectedType: MediaType?,
    onSearchChange: (String) -> Unit,
    onTypeSelected: (MediaType?) -> Unit,
    onItemClick: (MediaItem) -> Unit
) {
    Scaffold(
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                TopAppBar(
                    title = { Text("My Media", fontWeight = FontWeight.Bold) }
                )

                // Search Bar (searches filenames + AI content labels)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search content (e.g. dog, beach)...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )

                // File Type Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedType == null,
                        onClick = { onTypeSelected(null) },
                        label = { Text("All") }
                    )
                    FilterChip(
                        selected = selectedType == MediaType.PHOTO,
                        onClick = { onTypeSelected(MediaType.PHOTO) },
                        label = { Text("Photos") }
                    )
                    FilterChip(
                        selected = selectedType == MediaType.VIDEO,
                        onClick = { onTypeSelected(MediaType.VIDEO) },
                        label = { Text("Videos") }
                    )
                    FilterChip(
                        selected = selectedType == MediaType.GIF,
                        onClick = { onTypeSelected(MediaType.GIF) },
                        label = { Text("GIFs") }
                    )
                }
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items, key = { it.uri }) { item ->
                MediaThumbnailTile(item = item, onClick = { onItemClick(item) })
            }
        }
    }
}

@Composable
private fun MediaThumbnailTile(item: MediaItem, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick)
            .background(Color.DarkGray)
    ) {
        AsyncImage(
            model = item.uri,
            contentDescription = item.displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay badge for Video or GIF
        when (item.type) {
            MediaType.VIDEO -> {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Video",
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .size(18.dp)
                )
            }
            MediaType.GIF -> {
                Text(
                    text = "GIF",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
            MediaType.PHOTO -> Unit
        }
    }
}
