package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.AlabasterTop
import com.example.ui.theme.BlushBottom
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GlassStrokeBright
import com.example.ui.theme.GlassStrokeHairline
import com.example.ui.theme.GlassStrokeRose
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceSoft
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OrbBlush
import com.example.ui.theme.OrbCrimson
import com.example.ui.theme.OrbPearl
import com.example.ui.theme.OrbRose
import com.example.ui.theme.PorcelainMid
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.RoseWash
import com.example.ui.theme.StarEmpty
import com.example.ui.theme.StarGold
import java.io.File

@Composable
fun AnimatedAuroraBackground(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val transition = rememberInfiniteTransition(label = "red_white_aurora")
  val driftA by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 12000, easing = EaseInOutSine),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "driftA",
  )
  val driftB by transition.animateFloat(
    initialValue = 1f,
    targetValue = 0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 15000, easing = EaseInOutSine),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "driftB",
  )

  Box(modifier = modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(AlabasterTop, PorcelainMid, BlushBottom),
        )
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(OrbCrimson, Color.Transparent),
          center = Offset(size.width * (0.14f + 0.16f * driftA), size.height * (0.08f + 0.08f * driftB)),
          radius = size.maxDimension * 0.44f,
        ),
        radius = size.maxDimension * 0.44f,
        center = Offset(size.width * (0.14f + 0.16f * driftA), size.height * (0.08f + 0.08f * driftB)),
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(OrbRose, Color.Transparent),
          center = Offset(size.width * (0.90f - 0.18f * driftA), size.height * (0.34f + 0.12f * driftA)),
          radius = size.maxDimension * 0.42f,
        ),
        radius = size.maxDimension * 0.42f,
        center = Offset(size.width * (0.90f - 0.18f * driftA), size.height * (0.34f + 0.12f * driftA)),
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(OrbBlush, Color.Transparent),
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
fun GlassCard(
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
    listOf(GlassSurfaceStrong, Color(0xD6FFF8F8))
  } else {
    listOf(GlassSurface, GlassSurfaceSoft)
  }

  val borderBrush = Brush.linearGradient(
    colors = listOf(
      GlassStrokeBright,
      GlassStrokeRose,
      GlassStrokeHairline,
    )
  )

  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (onClick != null && pressed) 0.985f else 1f,
    animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
    label = "glass_card_scale",
  )

  Box(
    modifier = modifier
      .scale(scale)
      .shadow(
        elevation = if (strong) 14.dp else 10.dp,
        shape = shape,
        ambientColor = CrimsonPrimary.copy(alpha = 0.14f),
        spotColor = CrimsonBright.copy(alpha = 0.12f),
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
    Column(
      modifier = Modifier.padding(contentPadding),
      content = content,
    )
  }
}

@Composable
fun GlassPill(
  text: String,
  textColor: Color = CrimsonPrimary,
  backgroundColor: Color = RoseWash,
  borderColor: Color = GlassStrokeRose,
  icon: ImageVector? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(backgroundColor)
      .border(1.dp, borderColor, RoundedCornerShape(50))
      .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = textColor,
        modifier = Modifier.size(13.dp),
      )
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = textColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun GlassIconBadge(
  icon: ImageVector,
  tint: Color = CrimsonPrimary,
  background: Color = RoseWash,
  borderColor: Color = GlassStrokeRose,
  size: Dp = 40.dp,
  iconSize: Dp = 20.dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(RoundedCornerShape(14.dp))
      .background(background)
      .border(1.dp, borderColor, RoundedCornerShape(14.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(iconSize),
    )
  }
}

@Composable
fun PrimaryRedButton(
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
    label = "primary_btn_scale",
  )

  val shape = RoundedCornerShape(18.dp)
  val bgBrush = if (enabled) {
    Brush.linearGradient(listOf(CrimsonDeep, CrimsonPrimary, CrimsonGlow))
  } else {
    Brush.linearGradient(listOf(Color(0xFFD6BFC2), Color(0xFFCBB1B5)))
  }

  Box(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .scale(scale)
      .heightIn(min = 52.dp)
      .shadow(
        elevation = if (enabled) 10.dp else 0.dp,
        shape = shape,
        ambientColor = CrimsonPrimary.copy(alpha = 0.35f),
        spotColor = CrimsonBright.copy(alpha = 0.32f),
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
fun GlassOutlineButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  tint: Color = CrimsonPrimary,
  backgroundColor: Color = GlassSurfaceStrong,
  borderColor: Color = GlassStrokeRose,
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
      .border(1.dp, if (enabled) borderColor else GlassStrokeHairline, shape)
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
          tint = if (enabled) tint else InkMuted,
          modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = if (enabled) tint else InkMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun GlassFilterChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  count: Int? = null,
  testTag: String? = null,
) {
  val bg by animateColorAsState(
    targetValue = if (selected) CrimsonPrimary else GlassSurfaceStrong,
    animationSpec = tween(220),
    label = "chip_bg",
  )
  val contentColor by animateColorAsState(
    targetValue = if (selected) Color.White else InkSecondary,
    animationSpec = tween(220),
    label = "chip_fg",
  )
  val border by animateColorAsState(
    targetValue = if (selected) CrimsonDeep else GlassStrokeRose,
    animationSpec = tween(220),
    label = "chip_border",
  )

  Surface(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(50))
      .clickable(onClick = onClick),
    color = Color.Transparent,
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(vertical = 4.dp),
    ) {
      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(50))
          .background(bg)
          .border(1.dp, border, RoundedCornerShape(50))
          .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = contentColor,
          maxLines = 1,
        )
        if (count != null) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(if (selected) Color.White.copy(alpha = 0.24f) else RoseSoft)
              .padding(horizontal = 6.dp, vertical = 1.dp),
          ) {
            Text(
              text = count.toString(),
              style = MaterialTheme.typography.labelSmall,
              color = if (selected) Color.White else CrimsonDeep,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }
  }
}

@Composable
fun GlassTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  trailingContent: @Composable (() -> Unit)? = null,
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
      placeholder = { Text(placeholder, color = InkMuted.copy(alpha = 0.72f)) },
      leadingIcon = leadingIcon?.let {
        {
          Icon(
            imageVector = it,
            contentDescription = null,
            tint = if (isError) CrimsonBright else InkSecondary,
            modifier = Modifier.size(20.dp),
          )
        }
      },
      trailingIcon = trailingContent,
      singleLine = singleLine,
      minLines = minLines,
      maxLines = maxLines,
      isError = isError,
      shape = RoundedCornerShape(16.dp),
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions,
      colors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = InkPrimary,
        unfocusedTextColor = InkPrimary,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color(0xCCFFFFFF),
        errorContainerColor = RoseWash,
        focusedBorderColor = CrimsonPrimary,
        unfocusedBorderColor = GlassStrokeRose,
        errorBorderColor = CrimsonBright,
        focusedLabelColor = CrimsonPrimary,
        unfocusedLabelColor = InkMuted,
        cursorColor = CrimsonPrimary,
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
        color = if (isError) CrimsonBright else InkMuted,
        modifier = Modifier.padding(start = 6.dp),
      )
    }
  }
}

@Composable
fun BrandLogoBadge(
  size: Dp = 44.dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .size(size)
      .shadow(
        elevation = 8.dp,
        shape = RoundedCornerShape(size * 0.28f),
        ambientColor = CrimsonPrimary.copy(alpha = 0.22f),
      )
      .clip(RoundedCornerShape(size * 0.28f))
      .background(Color(0xFF416AE0))
      .border(1.5.dp, Color.White, RoundedCornerShape(size * 0.28f)),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = R.drawable.ic_as_services_logo),
      contentDescription = "AS Services logo",
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize(),
    )
  }
}

@Composable
fun AdminLogoBadge(
  size: Dp = 44.dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .size(size)
      .shadow(
        elevation = 8.dp,
        shape = RoundedCornerShape(size * 0.28f),
        ambientColor = CrimsonPrimary.copy(alpha = 0.28f),
      )
      .clip(RoundedCornerShape(size * 0.28f))
      .background(Color(0xFFA21412))
      .border(1.5.dp, Color.White, RoundedCornerShape(size * 0.28f)),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painterResource(id = R.drawable.ic_as_admin_logo),
      contentDescription = "AS Services Admin logo",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
  }
}

@Composable
fun StarRatingRow(
  rating: Int,
  modifier: Modifier = Modifier,
  starSize: Dp = 15.dp,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    repeat(5) { idx ->
      Icon(
        imageVector = if (idx < rating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
        contentDescription = null,
        tint = if (idx < rating) StarGold else StarEmpty,
        modifier = Modifier.size(starSize),
      )
    }
  }
}

fun presetDrawableRes(preset: String): Int = when (preset) {
  "gas_stove" -> R.drawable.img_gas_stove_repair
  "pressure_cooker" -> R.drawable.img_pressure_cooker_repair
  "chimney_hob" -> R.drawable.img_kitchen_hob_chimney
  "appliance" -> R.drawable.img_appliance_service
  else -> R.drawable.img_gas_stove_repair
}

@Composable
fun ServiceImage(
  photoPreset: String,
  photoUri: String?,
  contentDescription: String,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val isPreview = LocalInspectionMode.current
  val fallbackRes = presetDrawableRes(photoPreset)

  val hasCustomPhoto = !photoUri.isNullOrBlank() && !isPreview
  if (hasCustomPhoto) {
    val model: Any = remember(photoUri) {
      if (photoUri!!.startsWith("/")) {
        File(photoUri)
      } else {
        Uri.parse(photoUri)
      }
    }
    AsyncImage(
      model = ImageRequest.Builder(context)
        .data(model)
        .crossfade(true)
        .error(fallbackRes)
        .placeholder(fallbackRes)
        .build(),
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  } else {
    Image(
      painter = painterResource(id = fallbackRes),
      contentDescription = contentDescription,
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
  }
}

@Composable
fun SectionHeaderRow(
  title: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier,
  trailing: (@Composable RowScope.() -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = InkPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = InkMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    if (trailing != null) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = trailing,
      )
    }
  }
}

fun launchDirectDialer(context: Context, phoneNumber: String) {
  val digits = phoneNumber.filter { it.isDigit() || it == '+' }.ifBlank { "9746800519" }
  val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits"))
  runCatching {
    context.startActivity(intent)
  }.onFailure {
    Toast.makeText(context, "Unable to open dialer", Toast.LENGTH_SHORT).show()
  }
}
