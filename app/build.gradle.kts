dependencies {
    // Compose & Material 3
    implementation("androidx.compose.material3:material3:1.3.1")
    implementation("androidx.compose.material:material-icons-extended:1.7.6")

    // Coil for Images & GIFs
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("io.coil-kt:coil-gif:2.7.0")

    // Room Database (for fast content/type search)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1") // Use ksp if configured

    // Google ML Kit On-Device Image Labeling (Free & Offline)
    implementation("com.google.mlkit:image-labeling:17.0.9")

    // Background Indexing
    implementation("androidx.work:work-runtime-ktx:2.10.0")
}
