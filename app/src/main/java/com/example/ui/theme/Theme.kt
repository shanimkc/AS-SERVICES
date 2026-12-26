package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AsAdminColorScheme = lightColorScheme(
  primary = CrimsonPrimary,
  onPrimary = Color.White,
  primaryContainer = RoseSoft,
  onPrimaryContainer = CrimsonDeep,
  secondary = CrimsonBright,
  onSecondary = Color.White,
  secondaryContainer = RoseWash,
  onSecondaryContainer = CrimsonDeep,
  tertiary = StatusSuccessText,
  onTertiary = Color.White,
  tertiaryContainer = StatusSuccessBg,
  onTertiaryContainer = StatusSuccessText,
  background = AlabasterTop,
  onBackground = InkPrimary,
  surface = GlassSurfaceStrong,
  onSurface = InkPrimary,
  surfaceVariant = RoseWash,
  onSurfaceVariant = InkSecondary,
  outline = GlassStrokeRose,
  outlineVariant = GlassStrokeHairline,
  error = StatusDangerText,
  onError = Color.White,
  errorContainer = StatusDangerBg,
  onErrorContainer = CrimsonDeep,
)

private val AsAdminShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun AsAdminTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = AsAdminColorScheme,
    typography = AsAdminTypography,
    shapes = AsAdminShapes,
    content = content,
  )
}
