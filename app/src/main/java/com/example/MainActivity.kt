package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.camera.CameraViewModel
import com.example.ui.screens.CameraDashboard
import com.example.ui.screens.GalleryView
import com.example.ui.theme.MyApplicationTheme
import com.google.accompanist.permissions.*

@OptIn(ExperimentalPermissionsApi::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Central state manager
                val viewModel: CameraViewModel = viewModel()
                var currentScreen by remember { mutableStateOf("dashboard") }

                // Manage permissions gracefully
                val permissionState = rememberMultiplePermissionsState(
                    permissions = listOf(
                        android.Manifest.permission.CAMERA,
                        android.Manifest.permission.RECORD_AUDIO
                    )
                )

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF07090E)
                ) {
                    if (permissionState.allPermissionsGranted) {
                        // Permissions granted: bind live hardware
                        LaunchedEffect(Unit) {
                            viewModel.cameraEngine.bindCameraProvider(this@MainActivity, null)
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
                            when (screen) {
                                "dashboard" -> {
                                    CameraDashboard(
                                        viewModel = viewModel,
                                        onNavigateToGallery = { currentScreen = "gallery" },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                "gallery" -> {
                                    GalleryView(
                                        viewModel = viewModel,
                                        onNavigateBack = { currentScreen = "dashboard" },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        // Bottom Floating Permission Banner if not yet granted
                        if (!permissionState.allPermissionsGranted) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .padding(16.dp)
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFF0A0A0A),
                                    tonalElevation = 6.dp,
                                    border = BorderStroke(1.dp, Color(0xFFD0BCFF).copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Hardware Camera Access",
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Grant permissions to link live sensors. Or explore in fully interactive simulated AI mode.",
                                                color = Color(0xFF94A3B8),
                                                fontSize = 10.sp,
                                                lineHeight = 14.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Button(
                                            onClick = { permissionState.launchMultiplePermissionRequest() },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFE50914),
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("GRANT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
