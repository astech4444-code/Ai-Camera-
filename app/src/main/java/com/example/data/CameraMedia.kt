package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "camera_media")
data class CameraMedia(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val uriString: String,
    val title: String,
    val timestamp: Long,
    val isPhoto: Boolean,
    val focalLength: String, // "0.5x", "1x", "2x", etc.
    val mode: String,        // "Photo", "Portrait", "Pro", "Video", "Night"
    val iso: Int,
    val shutterSpeed: String,
    val aperture: String,
    val whiteBalance: String,
    val exposureValue: Float,
    val isFavorite: Boolean = false,
    val aiSceneDetected: String = "Standard",
    val portraitEffect: String = "None", // "Natural DSLR", "Swirl", etc.
    val resolution: String = "12M",
    val beforeUriString: String? = null  // Holds original untreated snapshot for the split comparison!
)
