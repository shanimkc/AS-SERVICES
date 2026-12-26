package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// --- Customer App: Porcelain White & Emerald Green Glassmorphism ---
val GreenAlabasterTop = Color(0xFFFBFFFC)
val GreenMintMid = Color(0xFFF0FDF4)
val GreenMistBottom = Color(0xFFDCFCE7)

val OrbEmerald = Color(0x2616A34A)
val OrbMint = Color(0x2E22C55E)
val OrbSage = Color(0x344ADE80)

val GreenDeep = Color(0xFF14532D)
val GreenPrimary = Color(0xFF15803D)
val GreenBright = Color(0xFF16A34A)
val GreenGlow = Color(0xFF22C55E)
val GreenSoft = Color(0xFFDCFCE7)
val GreenWash = Color(0xFFF0FDF4)
val GreenStroke = Color(0x3016A34A)
val GreenStrokeHairline = Color(0x1F14532D)

val GreenInkPrimary = Color(0xFF0B2516)
val GreenInkSecondary = Color(0xFF2B523B)
val GreenInkMuted = Color(0xFF567A64)

private val AsCustomerColorScheme = lightColorScheme(
  primary = GreenPrimary,
  onPrimary = Color.White,
  primaryContainer = GreenSoft,
  onPrimaryContainer = GreenDeep,
  secondary = GreenBright,
  onSecondary = Color.White,
  secondaryContainer = GreenWash,
  onSecondaryContainer = GreenDeep,
  tertiary = CrimsonPrimary,
  onTertiary = Color.White,
  background = GreenAlabasterTop,
  onBackground = GreenInkPrimary,
  surface = GlassSurfaceStrong,
  onSurface = GreenInkPrimary,
  surfaceVariant = GreenWash,
  onSurfaceVariant = GreenInkSecondary,
  outline = GreenStroke,
  outlineVariant = GreenStrokeHairline,
  error = StatusDangerText,
  onError = Color.White,
  errorContainer = StatusDangerBg,
  onErrorContainer = CrimsonDeep,
)

private val AsCustomerShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun AsCustomerTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = AsCustomerColorScheme,
    typography = AsAdminTypography,
    shapes = AsCustomerShapes,
    content = content,
  )
}
