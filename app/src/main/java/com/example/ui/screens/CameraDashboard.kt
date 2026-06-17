package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.camera.*
import com.example.data.CameraMedia
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CameraDashboard(
    viewModel: CameraViewModel,
    onNavigateToGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val allMedia by viewModel.allMedia.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val lastCapturedThumbnail = remember(allMedia) {
        allMedia.firstOrNull()
    }

    var activeMenuTab by remember { mutableStateOf<ProTab?>(null) }
    var showSceneSettings by remember { mutableStateOf(false) }

    // Unified camera display
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black) // Professional solid dark black canvas
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. TOP BAR Controls
            TopControlsHeader(
                state = state,
                viewModel = viewModel,
                onToggleScenePicker = { showSceneSettings = !showSceneSettings }
            )

            // 2. MAIN VIEWPORT & OVERLAYS
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0A0A0A)) // Crisp neutral slate/black
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            ) {
                // Main dynamic viewfinder drawing canvas
                ViewfinderCanvas(
                    state = state,
                    viewModel = viewModel,
                    activeScene = viewModel.cameraEngine.currentScene
                )

                // Self Timer / Enhancement processing modal
                if (state.isProcessingCapture) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF0F172A).copy(alpha = 0.95f),
                            border = BorderStroke(1.dp, Color(0xFFD0BCFF)), // accent violet
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(
                                    color = Color(0xFFD0BCFF),
                                    strokeWidth = 4.dp,
                                    modifier = Modifier.size(54.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = state.captureProcessingStage,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                // Professional Focus Indicator Target Reticle with corner L-Brackets
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .align(Alignment.Center)
                        .border(1.dp, Color(0x99D0BCFF), RoundedCornerShape(2.dp))
                ) {
                    // Top-Left corner bracket
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.TopStart)
                            .drawBehind {
                                drawRect(Color(0xFFD0BCFF), size = Size(12.dp.toPx(), 2.dp.toPx()))
                                drawRect(Color(0xFFD0BCFF), size = Size(2.dp.toPx(), 12.dp.toPx()))
                            }
                    )
                    // Top-Right corner bracket
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.TopEnd)
                            .drawBehind {
                                drawRect(Color(0xFFD0BCFF), topLeft = Offset(0f, 0f), size = Size(12.dp.toPx(), 2.dp.toPx()))
                                drawRect(Color(0xFFD0BCFF), topLeft = Offset(10.dp.toPx(), 0f), size = Size(2.dp.toPx(), 12.dp.toPx()))
                            }
                    )
                    // Bottom-Left corner bracket
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.BottomStart)
                            .drawBehind {
                                drawRect(Color(0xFFD0BCFF), topLeft = Offset(0f, 10.dp.toPx()), size = Size(12.dp.toPx(), 2.dp.toPx()))
                                drawRect(Color(0xFFD0BCFF), topLeft = Offset(0f, 0f), size = Size(2.dp.toPx(), 12.dp.toPx()))
                            }
                    )
                    // Bottom-Right corner bracket
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.BottomEnd)
                            .drawBehind {
                                drawRect(Color(0xFFD0BCFF), topLeft = Offset(0f, 10.dp.toPx()), size = Size(12.dp.toPx(), 2.dp.toPx()))
                                drawRect(Color(0xFFD0BCFF), topLeft = Offset(10.dp.toPx(), 0f), size = Size(2.dp.toPx(), 12.dp.toPx()))
                            }
                    )
                }

                // AI Double HUD Overlay Pills in bottom left
                val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                val pulseAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.3f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulseAlpha"
                )

                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.BottomStart),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pill 1: AI Tracking Badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4ADE80).copy(alpha = pulseAlpha))
                        )
                        Text(
                            text = "AI TRACKING: ACTIVE",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Pill 2: Selected Scene Badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SCENE: ${state.activeDetectedScene.uppercase()}",
                            color = Color(0xFFD0BCFF), // Violet highlight
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // 3. DIAL & ADJUSTER ROW (Pro adjustments / portrait bokeh presets)
            ParameterAdjustmentDial(
                state = state,
                viewModel = viewModel,
                activeTab = activeMenuTab,
                onSelectTab = { activeMenuTab = if (activeMenuTab == it) null else it }
            )

            // 4. LENS PRESETS ROW (0.5x, 1x, 2x, 5x, 10x, 30x)
            LensPresetCarousel(
                state = state,
                onLensSelect = { viewModel.setLensPreset(it) }
            )

            // 5. FUNCTION & MODES LANE (Slide to choose: Photo, Portrait, Pro, Night, Video)
            CameraModeLane(
                activeMode = state.activeMode,
                onModeSelect = {
                    viewModel.setMode(it)
                    activeMenuTab = null // reset dials
                }
            )

            // 6. SHUTTER & GALLERY DOCK
            ControllerShutterDock(
                state = state,
                viewModel = viewModel,
                lastThumbnail = lastCapturedThumbnail,
                onNavigateToGallery = onNavigateToGallery
            )
        }

        // Scene Selector Sheet Overlay
        if (showSceneSettings) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .clickable { showSceneSettings = false }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .clickable(enabled = false) {},
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = Color(0xFF0F172A),
                    border = BorderStroke(1.dp, Color(0xFF1E293B))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Text(
                            text = "AI ENVIRONMENT SANDBOX",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Text(
                            text = "Switch target environments to evaluate flagship focus tracking, real-time depth mapping, metering, and computational processing stages.",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        Divider(color = Color(0xFF1E293B), modifier = Modifier.padding(bottom = 16.dp))

                        viewModel.cameraEngine.scenes.forEachIndexed { idx, scene ->
                            val isSelected = viewModel.cameraEngine.activeSceneIdx == idx
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFFD0BCFF).copy(alpha = 0.15f) else Color.Transparent)
                                    .border(
                                        1.dp,
                                        if (isSelected) Color(0xFFD0BCFF) else Color.Transparent,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        viewModel.changeSceneIndex(idx)
                                        showSceneSettings = false
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when (scene.classification) {
                                        "PORTRAIT" -> Icons.Default.Portrait
                                        "NIGHT" -> Icons.Default.NightlightRound
                                        "MACRO" -> Icons.Default.FilterVintage
                                        "FOOD / DETAIL" -> Icons.Default.Restaurant
                                        else -> Icons.Default.DirectionsRun
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) Color(0xFFD0BCFF) else Color(0xFF64748B),
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = scene.name,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = scene.description,
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = Color(0xFF4ADE80),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopControlsHeader(
    state: CameraState,
    viewModel: CameraViewModel,
    onToggleScenePicker: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // AI Sandbox Presets Button shaped like the professional AI badge
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f))
                .clickable { onToggleScenePicker() }
                .testTag("scene_selector_button"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp, 24.dp)
                    .border(2.dp, Color.White, RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AI",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Timer Control
            HeaderPillSelection(
                icon = Icons.Outlined.Timer,
                activeText = if (state.timerSeconds > 0) "${state.timerSeconds}s" else "Off",
                isSelected = state.timerSeconds > 0,
                onClick = {
                    val nextTimer = when (state.timerSeconds) {
                        0 -> 3
                        3 -> 10
                        else -> 0
                    }
                    viewModel.setTimer(nextTimer)
                }
            )

            // RAW Capture Mode
            HeaderPillSelection(
                icon = Icons.Outlined.RawOn,
                activeText = state.fileFormat.name,
                isSelected = state.fileFormat != FileFormat.JPEG,
                onClick = {
                    val nextFormat = when (state.fileFormat) {
                        FileFormat.JPEG -> FileFormat.RAW
                        FileFormat.RAW -> FileFormat.HEIF
                        FileFormat.HEIF -> FileFormat.JPEG
                    }
                    viewModel.setFileFormat(nextFormat)
                }
            )

            // Grid Layout Toggle
            IconButton(
                onClick = { viewModel.toggleGrid() },
                modifier = Modifier
                    .background(
                        if (state.isGridEnabled) Color(0xFFD0BCFF).copy(alpha = 0.15f) else Color.Transparent,
                        CircleShape
                    )
                    .size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.GridOn,
                    contentDescription = "Grid",
                    tint = if (state.isGridEnabled) Color(0xFFD0BCFF) else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Gyro Level Toggle
            IconButton(
                onClick = { viewModel.toggleLevel() },
                modifier = Modifier
                    .background(
                        if (state.isLevelEnabled) Color(0xFFD0BCFF).copy(alpha = 0.15f) else Color.Transparent,
                        CircleShape
                    )
                    .size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ScreenRotation,
                    contentDescription = "Level",
                    tint = if (state.isLevelEnabled) Color(0xFFD0BCFF) else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun HeaderPillSelection(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    activeText: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) Color(0xFFD0BCFF).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, if (isSelected) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.height(34.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color(0xFFD0BCFF) else Color.White,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = activeText,
                color = if (isSelected) Color(0xFFD0BCFF) else Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun ViewfinderCanvas(
    state: CameraState,
    viewModel: CameraViewModel,
    activeScene: SimulatedScene
) {
    var tickCount by remember { mutableStateOf(0) }
    
    // Constant animation loop simulating standard handheld micro-shake & subject move offsets
    LaunchedEffect(key1 = activeScene) {
        while (true) {
            delay(100)
            tickCount++
        }
    }

    val simulatedScale = state.selectedLensPreset.magnification * state.zoomFactor
    val centerShakeX = (sin(tickCount * 0.15f) * 6f).dp
    val centerShakeY = (cos(tickCount * 0.22f) * 4f).dp

    Box(modifier = Modifier.fillMaxSize()) {
        // Draw the computational scene onto a high-performance Jetpack Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = centerShakeX, y = centerShakeY)
        ) {
            val width = size.width
            val height = size.height

            // 1. Scene Baseline base paint
            val paintCenter = Offset(width / 2f, height / 2f)
            val baseColor = android.graphics.Color.parseColor(activeScene.backgroundBaseColor)
            drawRect(color = Color(baseColor))

            // 2. Optical Bokeh Bubbles rendering (mimicking optical viewfinder defocus zones)
            val bubblePaint = androidx.compose.ui.graphics.Paint()
            val rGenerator = java.util.Random(42)

            for (i in 0..12) {
                val bubbleColorStr = activeScene.targetColors[i % activeScene.targetColors.size]
                val spotColor = Color(android.graphics.Color.parseColor(bubbleColorStr))

                val rawX = rGenerator.nextFloat() * width
                val rawY = rGenerator.nextFloat() * height

                // Compute zoom perspective shifts
                val fX = (rawX - width / 2f) * simulatedScale + width / 2f
                val fY = (rawY - height / 2f) * simulatedScale + height / 2f
                val fR = (80f + rGenerator.nextFloat() * 150f) * simulatedScale

                // Focus blur fade factor
                val focusBlur = if (state.isProManualFocus) {
                    val delta = kotlin.math.abs(state.focusDistance - (i / 12f))
                    (1.1f - delta * 3.5f).coerceIn(0.1f, 1f)
                } else {
                    0.65f
                }

                drawCircle(
                    color = spotColor,
                    radius = fR,
                    center = Offset(fX, fY),
                    alpha = (0.05f + rGenerator.nextFloat() * 0.25f) * focusBlur
                )
            }

            // 3. Subject bodies and focus tracking rectangles
            activeScene.subjectCoordinates.forEachIndexed { sIdx, sub ->
                // Simulate periodic motion offset vectors
                val loopFactor = sin(tickCount * 0.05f) * 0.5f + 0.5f
                val subX = (sub.relativeX + sub.motionDx * loopFactor) * width
                val subY = (sub.relativeY + sub.motionDy * loopFactor) * height

                val subW = sub.width * width * simulatedScale
                val subH = sub.height * height * simulatedScale

                val subBounds = Rect(
                    left = subX - subW / 2,
                    top = subY - subH / 2,
                    right = subX + subW / 2,
                    bottom = subY + subH / 2
                )

                // Render bounding tracking box
                drawRect(
                    color = Color.White.copy(alpha = 0.12f),
                    topLeft = subBounds.topLeft,
                    size = subBounds.size
                )

                // Green Eye-AF tracking active indicator when autofocus matches
                if (sub.eyeX != null && sub.eyeY != null) {
                    val eX = (sub.eyeX + sub.motionDx * loopFactor) * width
                    val eY = (sub.eyeY + sub.motionDy * loopFactor) * height

                    // Green face crosshair focus box
                    val crosshairSize = 42f
                    drawRect(
                        color = Color(0xFF22C55E),
                        topLeft = Offset(eX - crosshairSize / 2, eY - crosshairSize / 2),
                        size = Size(crosshairSize, crosshairSize),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
                    )

                    // Tiny eye center dot
                    drawCircle(
                        color = Color(0xFF10B981),
                        radius = 4f,
                        center = Offset(eX, eY)
                    )

                    // Draw focus locked text label
                    val nativeCanvas = drawContext.canvas.nativeCanvas
                    val paintText = android.graphics.Paint().apply {
                        color = android.graphics.Color.parseColor("#22C55E")
                        textSize = 28f
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
                    }
                    nativeCanvas.drawText("[EYE LOCK: AF-C]", eX - 80f, eY - crosshairSize, paintText)
                }

                // Focus Peaking highlights: Highlights high contrast boundaries with glowing neon dots when focus plane matches
                if (state.isProManualFocus) {
                    // Match a sweet spot focused layer
                    val matchCoeff = kotlin.math.abs(state.focusDistance - 0.55f)
                    if (matchCoeff < 0.25f) {
                        val dotPaint = android.graphics.Paint().apply {
                            color = android.graphics.Color.parseColor("#10B981")
                            style = android.graphics.Paint.Style.STROKE
                            strokeWidth = 3f
                            pathEffect = android.graphics.DashPathEffect(floatArrayOf(5f, 10f), 0f)
                        }
                        drawContext.canvas.nativeCanvas.drawRoundRect(
                            android.graphics.RectF(subBounds.left - 6, subBounds.top - 6, subBounds.right + 6, subBounds.bottom + 6),
                            12f, 12f, dotPaint
                        )
                    }
                }
            }

            // 4. Grid lines
            if (state.isGridEnabled) {
                val thirdsX = width / 3f
                val thirdsY = height / 3f
                val gridPaintColor = Color.White.copy(alpha = 0.25f)

                // Vertical grid lines
                drawLine(gridPaintColor, Offset(thirdsX, 0f), Offset(thirdsX, height), 1.5f)
                drawLine(gridPaintColor, Offset(thirdsX * 2, 0f), Offset(thirdsX * 2, height), 1.5f)

                // Horizontal grid lines
                drawLine(gridPaintColor, Offset(0f, thirdsY), Offset(width, thirdsY), 1.5f)
                drawLine(gridPaintColor, Offset(0f, thirdsY * 2), Offset(width, thirdsY * 2), 1.5f)
            }

            // 5. Gimbal / Gyro Level
            if (state.isLevelEnabled) {
                val activeAngle = sin(tickCount * 0.04f) * 12f
                val isAligned = kotlin.math.abs(activeAngle) < 1.0f
                val levelColor = if (isAligned) Color(0xFF22C55E) else Color(0xFFF59E0B)

                // Center crosshairs
                val horizontalLevelWidth = width * 0.25f
                val centerOffset = Offset(width / 2f, height / 2f)
                val limitLeft = -horizontalLevelWidth / 2f
                val limitRight = horizontalLevelWidth / 2f

                rotate(degrees = activeAngle, pivot = centerOffset) {
                    drawLine(
                        color = levelColor.copy(alpha = 0.7f),
                        start = centerOffset + Offset(limitLeft, 0f),
                        end = centerOffset + Offset(limitRight, 0f),
                        strokeWidth = 3f
                    )
                    
                    // Left and right level limits indicator tick marks
                    drawLine(
                        color = levelColor,
                        start = centerOffset + Offset(limitLeft, -10f),
                        end = centerOffset + Offset(limitLeft, 10f),
                        strokeWidth = 3f
                    )
                    drawLine(
                        color = levelColor,
                        start = centerOffset + Offset(limitRight, -10f),
                        end = centerOffset + Offset(limitRight, 10f),
                        strokeWidth = 3f
                    )
                }
            }
        }

        // Live hardware Histogram overlay at top right of viewport
        Card(
            modifier = Modifier
                .padding(12.dp)
                .size(width = 110.dp, height = 54.dp)
                .align(Alignment.TopEnd),
            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.45f)),
            border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.15f))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pathR = Path()
                val pathG = Path()
                val pathB = Path()

                // Generate dynamic wave channels based on state's active parameters (ev, ISO)
                val scaleFactor = (state.iso / 1600f).coerceIn(0.2f, 1.0f)
                val evOffset = state.exposureCompensation * 10f

                pathR.moveTo(0f, size.height)
                pathG.moveTo(0f, size.height)
                pathB.moveTo(0f, size.height)

                val pointsCount = 20
                for (xIdx in 0..pointsCount) {
                    val fraction = xIdx.toFloat() / pointsCount
                    val currX = fraction * size.width

                    // R, G, B standard Bell curve waves matching ISO
                    val waveR = (size.height * 0.8f) * sin(fraction * Math.PI).toFloat() * (1f + evOffset * 0.1f) * scaleFactor
                    val waveG = (size.height * 0.65f) * sin(fraction * Math.PI + 0.3).toFloat() * scaleFactor
                    val waveB = (size.height * 0.5f) * sin(fraction * Math.PI - 0.2).toFloat() * scaleFactor

                    pathR.lineTo(currX, (size.height - waveR).coerceIn(4f, size.height))
                    pathG.lineTo(currX, (size.height - waveG).coerceIn(4f, size.height))
                    pathB.lineTo(currX, (size.height - waveB).coerceIn(4f, size.height))
                }

                pathR.lineTo(size.width, size.height)
                pathG.lineTo(size.width, size.height)
                pathB.lineTo(size.width, size.height)

                drawPath(pathR, Color(0xFFEF4444).copy(alpha = 0.45f))
                drawPath(pathG, Color(0xFF10B981).copy(alpha = 0.45f))
                drawPath(pathB, Color(0xFF3B82F6).copy(alpha = 0.45f))
            }
        }
    }
}

enum class ProTab(val label: String) {
    ISO("ISO"),
    SHUTTER("S"),
    EV("EV"),
    WB("WB"),
    FOCUS("FOCUS"),
    APERTURE("APERTURE")
}

@Composable
fun ParameterAdjustmentDial(
    state: CameraState,
    viewModel: CameraViewModel,
    activeTab: ProTab?,
    onSelectTab: (ProTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Only show tabs if activeMode is compatible
        val isPro = state.activeMode == CameraMode.PRO
        val isPortrait = state.activeMode == CameraMode.PORTRAIT

        if (isPro || isPortrait) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                if (isPro) {
                    items(listOf(ProTab.ISO, ProTab.SHUTTER, ProTab.EV, ProTab.WB, ProTab.FOCUS)) { tab ->
                        val isSelected = activeTab == tab
                        val displayValue = when (tab) {
                            ProTab.ISO -> if (state.isProManualIso) "${state.iso}" else "AUTO"
                            ProTab.SHUTTER -> if (state.isProManualShutter) state.shutterSpeed else "AUTO"
                            ProTab.EV -> "${if (state.exposureCompensation >= 0) "+" else ""}${state.exposureCompensation}"
                            ProTab.WB -> if (state.isProManualWb) "${state.whiteBalance}K" else "AUTO"
                            ProTab.FOCUS -> if (state.isProManualFocus) "MF" else "AF-C"
                            else -> ""
                        }

                        DialMenuPill(
                            tabLabel = tab.label,
                            tabValue = displayValue,
                            isSelected = isSelected,
                            onClick = { onSelectTab(tab) }
                        )
                    }
                } else if (isPortrait) {
                    item {
                        DialMenuPill(
                            tabLabel = "APERTURE",
                            tabValue = "f/${state.portraitAperture}",
                            isSelected = activeTab == ProTab.APERTURE,
                            onClick = { onSelectTab(ProTab.APERTURE) }
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        DialMenuPill(
                            tabLabel = "BOKEH EFFECT",
                            tabValue = state.activeBokehStyle.label,
                            isSelected = activeTab == ProTab.FOCUS, // reuse for Bokeh selection
                            onClick = { onSelectTab(ProTab.FOCUS) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sub control dials/sliders matching active selection
            AnimatedVisibility(
                visible = activeTab != null,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    when (activeTab) {
                        ProTab.ISO -> {
                            val isos = listOf(100, 200, 400, 800, 1600, 3200, 6400, 12800)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                item {
                                    Text(
                                        text = "AUTO",
                                        color = if (!state.isProManualIso) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.5f),
                                        modifier = Modifier.clickable { viewModel.disableManualIso() },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                items(isos) { value ->
                                    val isSelected = state.isProManualIso && state.iso == value
                                    Text(
                                        text = "$value",
                                        color = if (isSelected) Color(0xFFD0BCFF) else Color.White,
                                        modifier = Modifier.clickable { viewModel.setIso(value) },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                        ProTab.SHUTTER -> {
                            val shutterSpeeds = listOf("1/8000", "1/4000", "1/2000", "1/1000", "1/500", "1/250", "1/125", "1/60", "1/30", "1/15", "1/8", "1/4", "1/2", "1s", "2s", "4s", "8s", "15s", "30s")
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                item {
                                    Text(
                                        text = "AUTO",
                                        color = if (!state.isProManualShutter) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.5f),
                                        modifier = Modifier.clickable { viewModel.disableManualShutter() },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                items(shutterSpeeds) { value ->
                                    val isSelected = state.isProManualShutter && state.shutterSpeed == value
                                    Text(
                                        text = value,
                                        color = if (isSelected) Color(0xFFD0BCFF) else Color.White,
                                        modifier = Modifier.clickable { viewModel.setShutterSpeed(value) },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                        ProTab.EV -> {
                            // Slider EV with custom premium theme
                            Slider(
                                value = state.exposureCompensation,
                                onValueChange = { viewModel.setExposureValue(it) },
                                valueRange = -3.0f..3.0f,
                                modifier = Modifier
                                    .width(280.dp)
                                    .testTag("exposure_slider"),
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFFD0BCFF),
                                    activeTrackColor = Color(0xFFD0BCFF)
                                )
                            )
                        }
                        ProTab.WB -> {
                            val tempValues = listOf(2500, 3200, 4000, 5000, 5500, 6000, 6500, 7500, 9000)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                item {
                                    Text(
                                        text = "AUTO",
                                        color = if (!state.isProManualWb) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.5f),
                                        modifier = Modifier.clickable { viewModel.disableManualWb() },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                items(tempValues) { value ->
                                    val isSelected = state.isProManualWb && state.whiteBalance == value
                                    Text(
                                        text = "${value}K",
                                        color = if (isSelected) Color(0xFFD0BCFF) else Color.White,
                                        modifier = Modifier.clickable { viewModel.setWhiteBalance(value) },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                        ProTab.FOCUS -> {
                            if (isPro) {
                                // MF slider with visual feedback helper formatted in violet
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Text(
                                        text = "AF-C",
                                        color = if (!state.isProManualFocus) Color(0xFFD0BCFF) else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { viewModel.disableManualFocus() }
                                    )
                                    Slider(
                                        value = state.focusDistance,
                                        onValueChange = { viewModel.setFocusDistance(it) },
                                        modifier = Modifier.width(200.dp),
                                        colors = SliderDefaults.colors(
                                            thumbColor = Color(0xFFD0BCFF),
                                            activeTrackColor = Color(0xFFD0BCFF)
                                        )
                                    )
                                    Text(
                                        text = "MACRO",
                                        color = if (state.isProManualFocus && state.focusDistance < 0.2f) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.5f),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            } else {
                                // Portrait Bokeh Mode Style Select
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    items(BokehStyle.values()) { style ->
                                        val isSelected = state.activeBokehStyle == style
                                        Text(
                                            text = style.label.uppercase(),
                                            color = if (isSelected) Color(0xFFD0BCFF) else Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isSelected) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                                                .clickable { viewModel.setBokehStyle(style) }
                                                .padding(6.dp)
                                        )
                                    }
                                }
                            }
                        }
                        ProTab.APERTURE -> {
                            val apertures = listOf(1.2f, 1.4f, 1.8f, 2.0f, 2.8f, 4.0f, 5.6f, 8.0f, 11f, 16f)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                items(apertures) { value ->
                                    val isSelected = state.portraitAperture == value
                                    Text(
                                        text = "f/$value",
                                        color = if (isSelected) Color(0xFFD0BCFF) else Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.clickable { viewModel.setPortraitAperture(value) }
                                    )
                                }
                            }
                        }
                        else -> {
                            // Exhaustive nullable / other branch coverage
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DialMenuPill(
    tabLabel: String,
    tabValue: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) Color.White.copy(alpha = 0.15f) else Color.Transparent,
        border = BorderStroke(1.dp, if (isSelected) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 4.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(tabLabel, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(tabValue, color = if (isSelected) Color(0xFFD0BCFF) else Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
fun LensPresetCarousel(
    state: CameraState,
    onLensSelect: (LensPreset) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LensPreset.values().forEach { preset ->
            val isSelected = state.selectedLensPreset == preset
            Box(
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .size(if (isSelected) 48.dp else 40.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.1f))
                    .border(
                        1.dp,
                        if (isSelected) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.15f),
                        CircleShape
                    )
                    .clickable { onLensSelect(preset) }
                    .testTag("lens_button_${preset.label}"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = preset.label,
                        color = if (isSelected) Color.Black else Color.White,
                        fontSize = if (isSelected) 12.sp else 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    if (isSelected) {
                        Text(
                            text = preset.focalLengthMm,
                            color = Color.Black.copy(alpha = 0.8f),
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CameraModeLane(
    activeMode: CameraMode,
    onModeSelect: (CameraMode) -> Unit
) {
    val modes = CameraMode.values()
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        modes.forEach { mode ->
            val isSelected = activeMode == mode
            val underlineModifier = if (isSelected) {
                Modifier.drawBehind {
                    val strokeWidthSafe = 2.dp.toPx()
                    val y = size.height + 4.dp.toPx()
                    drawLine(
                        color = Color(0xFFD0BCFF),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = strokeWidthSafe
                    )
                }
            } else Modifier

            Text(
                text = mode.label,
                fontSize = if (isSelected) 14.sp else 12.sp,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.5f),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .then(underlineModifier)
                    .clickable { onModeSelect(mode) }
                    .testTag("mode_${mode.name.lowercase()}")
            )
        }
    }
}

@Composable
fun ControllerShutterDock(
    state: CameraState,
    viewModel: CameraViewModel,
    lastThumbnail: CameraMedia?,
    onNavigateToGallery: () -> Unit
) {
    val scope = rememberCoroutineScope()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Thumbnail Gallery Launcher Preview
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                .clickable { onNavigateToGallery() }
                .testTag("gallery_preview_thumbnail"),
            contentAlignment = Alignment.Center
        ) {
            if (lastThumbnail != null) {
                AsyncImage(
                    model = lastThumbnail.uriString,
                    contentDescription = "Gallery",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = "Gallery",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Shutter triggering layout
        val isVideo = state.activeMode == CameraMode.VIDEO
        val animShutterScale by animateFloatAsState(
            targetValue = if (state.isRecording || state.isProcessingCapture) 0.88f else 1.0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
        )

        Box(
            modifier = Modifier
                .size(80.dp)
                .scale(animShutterScale)
                .border(4.dp, Color.White, CircleShape)
                .padding(6.dp)
                .clip(CircleShape)
                .background(
                    if (isVideo && state.isRecording) {
                        Color(0xFFEF4444)
                    } else if (state.isProcessingCapture) {
                        Color.LightGray
                    } else {
                        Color.White
                    }
                )
                .clickable {
                    if (isVideo) {
                        viewModel.toggleRecordAction()
                    } else {
                        viewModel.handleCaptureAction {
                            // Instant vibration feedback can be registered
                        }
                    }
                }
                .testTag("shutter_button"),
            contentAlignment = Alignment.Center
        ) {
            if (isVideo && state.isRecording) {
                // Record red square / dot icon
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White)
                )
            }
        }

        // Quick flip lens selector (Wide / Back / front) or format switcher styled in white/10
        IconButton(
            onClick = {
                // Rapidly switch between Main back lens and front lens
                val nextLens = if (state.selectedLensPreset == LensPreset.MAIN_1X) {
                    LensPreset.ULTRA_WIDE_0_5X
                } else {
                    LensPreset.MAIN_1X
                }
                viewModel.setLensPreset(nextLens)
            },
            modifier = Modifier
                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                .size(54.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FlipCameraAndroid,
                contentDescription = "Flip Lens",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
