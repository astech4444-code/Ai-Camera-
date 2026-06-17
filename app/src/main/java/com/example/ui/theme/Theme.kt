package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = Purple80,                // #D0BCFF
    onPrimary = Color(0xFF381E72),
    secondary = PurpleGrey80,          // #CCC2DC
    onSecondary = Color(0xFF332D41),
    tertiary = Pink80,
    background = Color(0xFF000000),    // Rich deep pure black
    surface = Color(0xFF0A0A0A),       // Very dark charcoal
    onBackground = Color(0xFFE6E1E5),  // Soft light grey/white
    onSurface = Color(0xFFE6E1E5),
    outline = Color(0x33FFFFFF)        // White with 20% opacity
  )

private val LightColorScheme = DarkColorScheme // Standardize on professional dark mode in this high-end camera app

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,           // Professional camera is dark
  dynamicColor: Boolean = false,       // Use custom design system colors
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
