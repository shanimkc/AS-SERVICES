package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassStrokeBright
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceSoft
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.GreenAlabasterTop
import com.example.ui.theme.GreenBright
import com.example.ui.theme.GreenDeep
import com.example.ui.theme.GreenGlow
import com.example.ui.theme.GreenInkMuted
import com.example.ui.theme.GreenInkPrimary
import com.example.ui.theme.GreenInkSecondary
import com.example.ui.theme.GreenMintMid
import com.example.ui.theme.GreenMistBottom
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.GreenStroke
import com.example.ui.theme.GreenStrokeHairline
import com.example.ui.theme.GreenWash
import com.example.ui.theme.OrbEmerald
import com.example.ui.theme.OrbMint
import com.example.ui.theme.OrbPearl
import com.example.ui.theme.OrbSage

@Composable
fun AnimatedGreenAuroraBackground(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val transition = rememberInfiniteTransition(label = "green_white_aurora")
  val driftA by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 12000, easing = EaseInOutSine),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "greenDriftA",
  )
  val driftB by transition.animateFloat(
    initialValue = 1f,
    targetValue = 0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 15000, easing = EaseInOutSine),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "greenDriftB",
  )

  Box(modifier = modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(GreenAlabasterTop, GreenMintMid, GreenMistBottom),
        )
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(OrbEmerald, Color.Transparent),
          center = Offset(size.width * (0.14f + 0.16f * driftA), size.height * (0.10f + 0.08f * driftB)),
          radius = size.maxDimension * 0.44f,
        ),
        radius = size.maxDimension * 0.44f,
        center = Offset(size.width * (0.14f + 0.16f * driftA), size.height * (0.10f + 0.08f * driftB)),
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(OrbMint, Color.Transparent),
          center = Offset(size.width * (0.88f - 0.18f * driftA), size.height * (0.34f + 0.12f * driftA)),
          radius = size.maxDimension * 0.42f,
        ),
        radius = size.maxDimension * 0.42f,
        center = Offset(size.width * (0.88f - 0.18f * driftA), size.height * (0.34f + 0.12f * driftA)),
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(OrbSage, Color.Transparent),
          center = Offset(size.width * (0.28f + 0.22f * driftB), size.height * (0.86f - 0.10f * driftA)),
          radius = size.maxDimension * 0.46f,
        ),
        radius = size.maxDimension * 0.46f,
        center = Offset(size.width * (0.28f + 0.22f * driftB), size.height * (0.86f - 0.10f * driftA)),
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(OrbPearl, Color.Transparent),
          center = Offset(size.width * 0.55f, size.height * 0.22f),
          radius = size.maxDimension * 0.34f,
        ),
        radius = size.maxDimension * 0.34f,
        center = Offset(size.width * 0.55f, size.height * 0.22f),
      )
    }
    content()
  }
}

@Composable
fun GreenGlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(24.dp),
  strong: Boolean = false,
  tint: Color? = null,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val fillColors = if (tint != null) {
    listOf(tint.copy(alpha = 0.94f), GlassSurfaceStrong.copy(alpha = 0.85f))
  } else if (strong) {
    listOf(GlassSurfaceStrong, Color(0xD8F5FFF8))
  } else {
    listOf(GlassSurface, GlassSurfaceSoft)
  }

  val borderBrush = Brush.linearGradient(
    colors = listOf(GlassStrokeBright, GreenStroke, GreenStrokeHairline)
  )

  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (onClick != null && pressed) 0.985f else 1f,
    animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
    label = "green_glass_card_scale",
  )

  Box(
    modifier = modifier
      .scale(scale)
      .shadow(
        elevation = if (strong) 14.dp else 10.dp,
        shape = shape,
        ambientColor = GreenPrimary.copy(alpha = 0.14f),
        spotColor = GreenBright.copy(alpha = 0.12f),
      )
      .clip(shape)
      .background(Brush.linearGradient(fillColors))
      .border(width = 1.dp, brush = borderBrush, shape = shape)
      .then(
        if (onClick != null) {
          Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
          )
        } else Modifier
      )
  ) {
    Column(modifier = Modifier.padding(contentPadding), content = content)
  }
}

@Composable
fun PrimaryGreenButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  loading: Boolean = false,
  icon: ImageVector? = null,
  testTag: String? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (pressed && enabled && !loading) 0.97f else 1f,
    animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
    label = "green_btn_scale",
  )

  val shape = RoundedCornerShape(18.dp)
  val bgBrush = if (enabled) {
    Brush.linearGradient(listOf(GreenDeep, GreenPrimary, GreenGlow))
  } else {
    Brush.linearGradient(listOf(Color(0xFFBACDC0), Color(0xFFAEC2B5)))
  }

  Box(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .scale(scale)
      .heightIn(min = 52.dp)
      .shadow(
        elevation = if (enabled) 10.dp else 0.dp,
        shape = shape,
        ambientColor = GreenPrimary.copy(alpha = 0.34f),
        spotColor = GreenBright.copy(alpha = 0.30f),
      )
      .clip(shape)
      .background(bgBrush)
      .border(1.dp, Color.White.copy(alpha = 0.28f), shape)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled && !loading,
        onClick = onClick,
      )
      .padding(horizontal = 20.dp, vertical = 14.dp),
    contentAlignment = Alignment.Center,
  ) {
    if (loading) {
      CircularProgressIndicator(
        modifier = Modifier.size(20.dp),
        color = Color.White,
        strokeWidth = 2.2.dp,
      )
    } else {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
          text = text,
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun GreenOutlineButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  tint: Color = GreenPrimary,
  backgroundColor: Color = GlassSurfaceStrong,
  borderColor: Color = GreenStroke,
  icon: ImageVector? = null,
  testTag: String? = null,
) {
  val shape = RoundedCornerShape(16.dp)
  Box(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .heightIn(min = 48.dp)
      .clip(shape)
      .background(if (enabled) backgroundColor else Color(0x88FFFFFF))
      .border(1.dp, if (enabled) borderColor else GreenStrokeHairline, shape)
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (enabled) tint else GreenInkMuted,
          modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = if (enabled) tint else GreenInkMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun GreenFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
) {
  val bg by animateColorAsState(
    targetValue = if (selected) GreenPrimary else GlassSurfaceStrong,
    animationSpec = tween(220),
    label = "green_chip_bg",
  )
  val fg by animateColorAsState(
    targetValue = if (selected) Color.White else GreenInkSecondary,
    animationSpec = tween(220),
    label = "green_chip_fg",
  )
  val border by animateColorAsState(
    targetValue = if (selected) GreenDeep else GreenStroke,
    animationSpec = tween(220),
    label = "green_chip_border",
  )

  Surface(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(50))
      .clickable(onClick = onClick),
    color = Color.Transparent,
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 4.dp)) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(bg)
          .border(1.dp, border, RoundedCornerShape(50))
          .padding(horizontal = 16.dp, vertical = 9.dp),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = fg,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun GreenGlassTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  singleLine: Boolean = true,
  minLines: Int = 1,
  maxLines: Int = if (singleLine) 1 else 4,
  isError: Boolean = false,
  supportingText: String? = null,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  testTag: String? = null,
) {
  Column(modifier = modifier) {
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
      placeholder = { Text(placeholder, color = GreenInkMuted.copy(alpha = 0.72f)) },
      leadingIcon = leadingIcon?.let {
        {
          Icon(
            imageVector = it,
            contentDescription = null,
            tint = if (isError) Color(0xFFDC2626) else GreenPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
      },
      singleLine = singleLine,
      minLines = minLines,
      maxLines = maxLines,
      isError = isError,
      shape = RoundedCornerShape(16.dp),
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions,
      colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = GreenInkPrimary,
        unfocusedTextColor = GreenInkPrimary,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color(0xCCFFFFFF),
        errorContainerColor = GreenWash,
        focusedBorderColor = GreenPrimary,
        unfocusedBorderColor = GreenStroke,
        errorBorderColor = Color(0xFFDC2626),
        focusedLabelColor = GreenPrimary,
        unfocusedLabelColor = GreenInkMuted,
        cursorColor = GreenPrimary,
      ),
      modifier = Modifier
        .fillMaxWidth()
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    )
    if (!supportingText.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = supportingText,
        style = MaterialTheme.typography.bodySmall,
        color = if (isError) Color(0xFFDC2626) else GreenInkMuted,
        modifier = Modifier.padding(start = 6.dp),
      )
    }
  }
}
