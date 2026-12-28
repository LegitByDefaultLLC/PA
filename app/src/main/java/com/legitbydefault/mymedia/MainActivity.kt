package com.legitbydefault.mymedia

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.legitbydefault.mymedia.ai.ContentIndexer
import com.legitbydefault.mymedia.data.AppDatabase
import com.legitbydefault.mymedia.data.MediaStoreRepository
import com.legitbydefault.mymedia.data.MediaType
import com.legitbydefault.mymedia.ui.MyMediaGalleryScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(this)
        val mediaDao = db.mediaDao()
        val repository = MediaStoreRepository(this)
        val contentIndexer = ContentIndexer(this)

        setContent {
            MaterialTheme {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()

                val requiredPermissions = remember {
                    when {
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> arrayOf(
                            Manifest.permission.READ_MEDIA_IMAGES,
                            Manifest.permission.READ_MEDIA_VIDEO,
                            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
                        )
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                            Manifest.permission.READ_MEDIA_IMAGES,
                            Manifest.permission.READ_MEDIA_VIDEO
                        )
                        else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                    }
                }

                var hasPermission by remember {
                    mutableStateOf(
                        requiredPermissions.any { perm ->
                            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
                        }
                    )
                }

                var searchQuery by remember { mutableStateOf("") }
                var selectedType by remember { mutableStateOf<MediaType?>(null) }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { results ->
                    hasPermission = results.values.any { it }
                }

                // Trigger MediaStore scan + background AI tagging whenever permission is granted
                LaunchedEffect(hasPermission) {
                    if (hasPermission) {
                        scope.launch(Dispatchers.IO) {
                            val scanned = repository.scanAllMedia()
                            mediaDao.insertAll(scanned)

                            // Label unlabeled items on-device via ML Kit
                            val unlabeled = mediaDao.getUnlabeledItems()
                            for (item in unlabeled) {
                                val labels = contentIndexer.extractLabels(item)
                                if (labels.isNotEmpty()) {
                                    mediaDao.updateLabels(item.uri, labels)
                                }
                            }
                        }
                    } else {
                        permissionLauncher.launch(requiredPermissions)
                    }
                }

                if (hasPermission) {
                    val items by remember(searchQuery, selectedType) {
                        mediaDao.searchMedia(searchQuery, selectedType)
                    }.collectAsState(initial = emptyList())

                    MyMediaGalleryScreen(
                        items = items,
                        searchQuery = searchQuery,
                        selectedType = selectedType,
                        onSearchChange = { searchQuery = it },
                        onTypeSelected = { selectedType = it },
                        onItemClick = { item ->
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                val mime = when (item.type) {
                                    MediaType.VIDEO -> "video/*"
                                    MediaType.GIF -> "image/gif"
                                    MediaType.PHOTO -> "image/*"
                                }
                                setDataAndType(Uri.parse(item.uri), mime)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(intent)
                        }
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("My Media needs permission to view and search your photos, GIFs, and videos.")
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { permissionLauncher.launch(requiredPermissions) }) {
                                Text("Grant Access")
                            }
                        }
                    }
                }
            }
        }
    }
}
