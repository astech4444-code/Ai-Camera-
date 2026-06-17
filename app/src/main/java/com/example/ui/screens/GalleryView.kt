package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.camera.CameraMode
import com.example.camera.CameraViewModel
import com.example.data.CameraMedia
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@Composable
fun GalleryView(
    viewModel: CameraViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mediaList by viewModel.allMedia.collectAsState()
    var selectedMedia by remember { mutableStateOf<CameraMedia?>(null) }
    var showOnlyFavorites by remember { mutableStateOf(false) }

    val filteredList = remember(mediaList, showOnlyFavorites) {
        if (showOnlyFavorites) {
            mediaList.filter { it.isFavorite }
        } else {
            mediaList
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .safeDrawingPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                            .testTag("gallery_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "AI RAW GALLERY",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }

                // Filter favorites toggle
                IconButton(
                    onClick = { showOnlyFavorites = !showOnlyFavorites },
                    modifier = Modifier
                        .background(
                            if (showOnlyFavorites) Color(0xFFD0BCFF).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (showOnlyFavorites) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Filter Favorites",
                        tint = if (showOnlyFavorites) Color(0xFFD0BCFF) else Color.White
                    )
                }
            }

            if (filteredList.isEmpty()) {
                // Empty State representation in compliance with guidelines
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (showOnlyFavorites) "No favorite captures yet" else "No photos or video files found",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (showOnlyFavorites) "Tweak parameters and tap the heart icon in photo details to tag favorites." else "Use the pro dials to snap landscape, portrait, macro, and cyberpunk scenery frames.",
                            color = Color(0xFF64748B),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                    }
                }
            } else {
                // Grid of media cells
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredList, key = { it.id }) { item ->
                        MediaThumbnailCell(
                            media = item,
                            onClick = { selectedMedia = item }
                        )
                    }
                }
            }
        }

        // Full Screen Inspector Drawer Overlay with Split before/after sliding preview
        AnimatedVisibility(
            visible = selectedMedia != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
        ) {
            selectedMedia?.let { media ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Inspector top bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { selectedMedia = null },
                                modifier = Modifier.background(Color.White.copy(alpha = 0.15f), CircleShape)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close", tint = Color.White)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Share
                                val context = LocalContext.current
                                IconButton(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = if (media.isPhoto) "image/jpeg" else "video/mp4"
                                            putExtra(Intent.EXTRA_STREAM, Uri.parse(media.uriString))
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share Secure Capture"))
                                    },
                                    modifier = Modifier.background(Color.White.copy(alpha = 0.1f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                                }

                                // Favorite toggle
                                IconButton(
                                    onClick = {
                                        viewModel.toggleFavorite(media)
                                        // local quick state update representing interactive sync
                                        selectedMedia = media.copy(isFavorite = !media.isFavorite)
                                    },
                                    modifier = Modifier.background(Color.White.copy(alpha = 0.1f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = if (media.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (media.isFavorite) Color(0xFFEF4444) else Color.White
                                    )
                                }

                                // Delete
                                IconButton(
                                    onClick = {
                                        viewModel.deleteMedia(media)
                                        selectedMedia = null
                                    },
                                    modifier = Modifier.background(Color(0xFFE50914).copy(alpha = 0.2f), CircleShape)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444))
                                }
                            }
                        }

                        // Detailed Split Viewfinder or single photo
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(Color.Black)
                        ) {
                            if (media.isPhoto) {
                                if (media.beforeUriString != null) {
                                    // Custom Before/After drag slider
                                    InteractiveSplitSlider(
                                        beforeUri = media.beforeUriString,
                                        afterUri = media.uriString
                                    )
                                } else {
                                    AsyncImage(
                                        model = media.uriString,
                                        contentDescription = media.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            } else {
                                // Simulated video player display loop
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = media.uriString,
                                        contentDescription = media.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Fit
                                    )
                                    IconButton(
                                        onClick = {},
                                        modifier = Modifier
                                            .size(64.dp)
                                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Play Video",
                                            tint = Color.White,
                                            modifier = Modifier.size(38.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // EXIF Metadata Inspector Card
                        ExifInspectorCard(media = media)
                    }
                }
            }
        }
    }
}

@Composable
fun MediaThumbnailCell(
    media: CameraMedia,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .testTag("gallery_cell_${media.id}")
    ) {
        AsyncImage(
            model = media.uriString,
            contentDescription = media.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Overlay video play icon
        if (!media.isPhoto) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircleFilled,
                    contentDescription = "Video",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Overlay favorite heart
        if (media.isFavorite) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Favorite",
                tint = Color(0xFFEF4444),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(16.dp)
            )
        }
    }
}

@Composable
fun InteractiveSplitSlider(
    beforeUri: String,
    afterUri: String
) {
    var partitionFraction by remember { mutableStateOf(0.50f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, _, _ ->
                    partitionFraction = (partitionFraction + pan.x / size.width).coerceIn(0.01f, 0.99f)
                }
            }
    ) {
        val sliderX = maxWidth * partitionFraction

        // 1. Finished computational "After" image base
        AsyncImage(
            model = afterUri,
            contentDescription = "AI Enhanced",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )

        // 2. Original raw "Before" image masking clip
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(sliderX)
                .clip(RoundedCornerShape(0.dp))
        ) {
            AsyncImage(
                model = beforeUri,
                contentDescription = "Raw Frame",
                modifier = Modifier.fillMaxHeight().width(this@BoxWithConstraints.maxWidth),
                contentScale = ContentScale.Crop // maintain aspect alignment
            )
        }

        // 3. Center Slider handle line divider
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(2.5.dp)
                .offset(x = sliderX, y = 0.dp)
                .background(Color.White)
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(x = (-16).dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, Color(0xFFD0BCFF), CircleShape),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.CompareArrows,
                    contentDescription = "Drag comparison slider",
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Left RAW tag label
        Text(
            text = "RAW BEFORE",
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 20.dp, start = 16.dp)
                .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp)
        )

        // Right AI tag label
        Text(
            text = "AI OPTIMIZED AFTER",
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            color = Color(0xFFD0BCFF),
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 20.dp, end = 16.dp)
                .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun ExifInspectorCard(media: CameraMedia) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF0A0A0A),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Heading details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = media.title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = SimpleDateFormat("MMM dd, yyyy  -  HH:mm:ss", Locale.getDefault()).format(Date(media.timestamp)),
                        color = Color(0xFF64748B),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (media.isPhoto) Color(0xFFD0BCFF).copy(alpha = 0.15f) else Color(0xFF3B82F6).copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (media.isPhoto) "RAW+JPG" else "STABILIZED MP4",
                        color = if (media.isPhoto) Color(0xFFD0BCFF) else Color(0xFF3B82F6),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Divider(color = Color(0xFF1E293B), modifier = Modifier.padding(vertical = 16.dp))

            // EXIF Parameter Charts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ExifItem(label = "LENS", value = media.focalLength, icon = Icons.Default.Lens)
                ExifItem(label = "APERTURE", value = media.aperture, icon = Icons.Default.Camera)
                ExifItem(label = "SHUTTER", value = media.shutterSpeed, icon = Icons.Default.AvTimer)
                ExifItem(label = "ISO", value = "${media.iso}", icon = Icons.Default.FilterFrames)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ExifItem(label = "WHITE BALANCE", value = media.whiteBalance, icon = Icons.Default.WbSunny)
                ExifItem(label = "SCENE DETECTED", value = media.aiSceneDetected, icon = Icons.Default.AutoAwesome)
                ExifItem(label = "PORTRAIT EFFECT", value = media.portraitEffect, icon = Icons.Default.BlurOn)
                ExifItem(label = "RESOLUTION", value = media.resolution, icon = Icons.Default.Grid4x4)
            }
        }
    }
}

@Composable
fun ExifItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(
        modifier = Modifier.width(76.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF64748B),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = Color(0xFF64748B),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 10.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            lineHeight = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
