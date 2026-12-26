package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdminService
import com.example.data.BannerRecord
import com.example.data.PhotoPreset
import com.example.data.copyPickedImageToAppFiles
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.GlassOutlineButton
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassTextField
import com.example.ui.components.PrimaryRedButton
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.ServiceImage
import com.example.ui.components.presetDrawableRes
import com.example.ui.theme.AlabasterTop
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GlassStrokeRose
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.RoseWash
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessBorder
import com.example.ui.theme.StatusSuccessText
import kotlinx.coroutines.launch

@Composable
fun BannersAdminScreen(
  banners: List<BannerRecord>,
  services: List<AdminService>,
  isBusy: Boolean,
  isLoading: Boolean,
  errorMessage: String?,
  bottomPadding: PaddingValues,
  onSaveBanner: (
    existingId: String?,
    title: String,
    subtitle: String?,
    imagePreset: PhotoPreset,
    imageUri: String?,
    targetLink: String?,
    sortOrder: Int,
    active: Boolean,
    onDone: () -> Unit,
  ) -> Unit,
  onToggleActive: (String, Boolean) -> Unit,
  onMoveBanner: (fromIndex: Int, toIndex: Int) -> Unit,
  onDeleteBanner: (String) -> Unit,
) {
  var editingBanner by remember { mutableStateOf<BannerRecord?>(null) }
  var showEditor by remember { mutableStateOf(false) }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 820.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = 12.dp,
        bottom = bottomPadding.calculateBottomPadding() + 24.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SectionHeaderRow(
          title = "Banners",
          subtitle = "${banners.count { it.active }} live",
          trailing = {
            PrimaryRedButton(
              text = "Add Banner",
              icon = Icons.Rounded.Add,
              testTag = "add_banner_button",
              onClick = {
                editingBanner = null
                showEditor = true
              },
            )
          },
        )
      }

      if (!errorMessage.isNullOrBlank()) {
        item {
          GlassCard(tint = RoseWash, modifier = Modifier.fillMaxWidth()) {
            Text(text = errorMessage, style = MaterialTheme.typography.bodyMedium, color = CrimsonDeep)
          }
        }
      }

      if (isLoading && banners.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 48.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(color = CrimsonPrimary)
          }
        }
      } else if (banners.isEmpty()) {
        item {
          GlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              GlassIconBadge(icon = Icons.Rounded.ViewCarousel, size = 48.dp)
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "No banners yet",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
              )
              Text(
                text = "Upload promotional banners with links to display in the User app carousel.",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
              )
            }
          }
        }
      } else {
        itemsIndexed(banners, key = { _, b -> b.id }) { index, banner ->
          AdminBannerCard(
            banner = banner,
            position = index + 1,
            canMoveUp = index > 0,
            canMoveDown = index < banners.lastIndex,
            onMoveUp = { onMoveBanner(index, index - 1) },
            onMoveDown = { onMoveBanner(index, index + 1) },
            onToggleActive = { onToggleActive(banner.id, it) },
            onEdit = {
              editingBanner = banner
              showEditor = true
            },
            onDelete = { onDeleteBanner(banner.id) },
          )
        }
      }
    }
  }

  if (showEditor) {
    BannerEditorSheet(
      existing = editingBanner,
      nextSortOrder = banners.size,
      services = services,
      isBusy = isBusy,
      onDismiss = { showEditor = false },
      onSave = { title, subtitle, preset, uri, targetLink, sortOrder, active ->
        onSaveBanner(
          editingBanner?.id,
          title,
          subtitle,
          preset,
          uri,
          targetLink,
          sortOrder,
          active,
        ) { showEditor = false }
      },
    )
  }
}

@Composable
private fun AdminBannerCard(
  banner: BannerRecord,
  position: Int,
  canMoveUp: Boolean,
  canMoveDown: Boolean,
  onMoveUp: () -> Unit,
  onMoveDown: () -> Unit,
  onToggleActive: (Boolean) -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  GlassCard(
    strong = true,
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(140.dp)
        .clip(RoundedCornerShape(18.dp))
        .border(1.dp, Color.White, RoundedCornerShape(18.dp)),
    ) {
      ServiceImage(
        photoPreset = banner.imagePreset,
        photoUri = banner.imageUri,
        contentDescription = banner.title,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(Color.Black.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.72f))
            )
          )
      )
      GlassPill(
        text = "#$position",
        textColor = Color.White,
        backgroundColor = CrimsonPrimary.copy(alpha = 0.90f),
        borderColor = Color.White.copy(alpha = 0.35f),
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(10.dp),
      )
      GlassPill(
        text = if (banner.active) "Live" else "Hidden",
        textColor = if (banner.active) StatusSuccessText else InkMuted,
        backgroundColor = if (banner.active) StatusSuccessBg else Color.White,
        borderColor = if (banner.active) StatusSuccessBorder else GlassStrokeRose,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(10.dp),
      )
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(12.dp),
      ) {
        Text(
          text = banner.title,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!banner.subtitle.isNullOrBlank()) {
          Text(
            text = banner.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.88f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    if (!banner.targetLink.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(RoseWash)
          .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Link,
          contentDescription = null,
          tint = CrimsonPrimary,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = banner.targetLink,
          style = MaterialTheme.typography.bodySmall,
          color = InkSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Switch(
        checked = banner.active,
        onCheckedChange = onToggleActive,
        colors = SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = CrimsonPrimary,
          uncheckedThumbColor = Color.White,
          uncheckedTrackColor = Color(0xFFD5BEC1),
        ),
        modifier = Modifier.testTag("toggle_banner_${banner.id}"),
      )
      Spacer(modifier = Modifier.weight(1f))
      IconButton(
        onClick = onMoveUp,
        enabled = canMoveUp,
        modifier = Modifier
          .size(48.dp)
          .testTag("move_banner_up_${banner.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.ArrowUpward,
          contentDescription = "Move banner up",
          tint = if (canMoveUp) CrimsonPrimary else InkMuted.copy(alpha = 0.4f),
        )
      }
      IconButton(
        onClick = onMoveDown,
        enabled = canMoveDown,
        modifier = Modifier
          .size(48.dp)
          .testTag("move_banner_down_${banner.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.ArrowDownward,
          contentDescription = "Move banner down",
          tint = if (canMoveDown) CrimsonPrimary else InkMuted.copy(alpha = 0.4f),
        )
      }
      GlassOutlineButton(
        text = "Edit",
        icon = Icons.Rounded.Edit,
        onClick = onEdit,
        testTag = "edit_banner_${banner.id}",
      )
      IconButton(
        onClick = onDelete,
        modifier = Modifier
          .size(48.dp)
          .testTag("delete_banner_${banner.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = "Delete banner",
          tint = InkMuted,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BannerEditorSheet(
  existing: BannerRecord?,
  nextSortOrder: Int,
  services: List<AdminService>,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSave: (
    title: String,
    subtitle: String?,
    imagePreset: PhotoPreset,
    imageUri: String?,
    targetLink: String?,
    sortOrder: Int,
    active: Boolean,
  ) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var title by remember(existing?.id) { mutableStateOf(existing?.title ?: "") }
  var subtitle by remember(existing?.id) { mutableStateOf(existing?.subtitle ?: "") }
  var preset by remember(existing?.id) { mutableStateOf(existing?.presetEnum ?: PhotoPreset.GAS_STOVE) }
  var imageUri by remember(existing?.id) { mutableStateOf(existing?.imageUri) }
  var targetLink by remember(existing?.id) { mutableStateOf(existing?.targetLink ?: "tel:9746800519") }
  var active by remember(existing?.id) { mutableStateOf(existing?.active ?: true) }
  var error by remember { mutableStateOf<String?>(null) }

  val picker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      scope.launch {
        val saved = copyPickedImageToAppFiles(context, uri)
        if (saved != null) {
          imageUri = saved
          preset = PhotoPreset.CUSTOM
        } else {
          error = "Could not load selected banner image."
        }
      }
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = AlabasterTop,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = if (existing == null) "Upload Banner" else "Edit Banner",
        style = MaterialTheme.typography.headlineMedium,
        color = InkPrimary,
      )

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(132.dp)
          .clip(RoundedCornerShape(18.dp))
          .border(1.5.dp, GlassStrokeRose, RoundedCornerShape(18.dp)),
      ) {
        ServiceImage(
          photoPreset = preset.wire,
          photoUri = imageUri,
          contentDescription = "Banner preview",
          modifier = Modifier.fillMaxSize(),
        )
      }

      GlassOutlineButton(
        text = if (imageUri != null) "Change Banner Photo" else "Upload Banner Photo",
        icon = Icons.Rounded.AddPhotoAlternate,
        onClick = {
          picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        modifier = Modifier.fillMaxWidth(),
        testTag = "pick_banner_photo_button",
      )

      LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(PhotoPreset.selectable) { option ->
          val selected = imageUri == null && preset == option
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                imageUri = null
                preset = option
              }
              .padding(2.dp),
          ) {
            Image(
              painter = painterResource(id = presetDrawableRes(option.wire)),
              contentDescription = option.label,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(
                  width = if (selected) 2.5.dp else 1.dp,
                  color = if (selected) CrimsonPrimary else GlassStrokeRose,
                  shape = RoundedCornerShape(12.dp),
                ),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = option.label,
              style = MaterialTheme.typography.labelSmall,
              color = if (selected) CrimsonPrimary else InkMuted,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            )
          }
        }
      }

      GlassTextField(
        value = title,
        onValueChange = { title = it },
        label = "Banner title",
        placeholder = "e.g., Same-Day Gas Stove Repair",
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        testTag = "banner_title_input",
      )

      GlassTextField(
        value = subtitle,
        onValueChange = { subtitle = it },
        label = "Subtitle (optional)",
        placeholder = "e.g., Doorstep service across Areekode",
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
      )

      GlassTextField(
        value = targetLink,
        onValueChange = { targetLink = it },
        label = "Target link (https://, tel:, or service:<id>)",
        placeholder = "tel:9746800519",
        leadingIcon = Icons.Rounded.Link,
        testTag = "banner_link_input",
      )

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          GlassFilterChip(
            label = "Call 9746800519",
            selected = targetLink == "tel:9746800519",
            onClick = { targetLink = "tel:9746800519" },
          )
        }
        items(services.take(3), key = { it.id }) { svc ->
          val link = "service:${svc.id}"
          GlassFilterChip(
            label = svc.title.take(18),
            selected = targetLink == link,
            onClick = { targetLink = link },
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(RoseWash)
          .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(text = "Show in User app carousel", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
        Switch(
          checked = active,
          onCheckedChange = { active = it },
          colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CrimsonPrimary),
        )
      }

      if (!error.isNullOrBlank()) {
        Text(text = error!!, style = MaterialTheme.typography.bodySmall, color = CrimsonPrimary)
      }

      PrimaryRedButton(
        text = if (existing == null) "Publish Banner" else "Save Banner",
        icon = Icons.Rounded.Save,
        loading = isBusy,
        enabled = !isBusy,
        testTag = "save_banner_button",
        onClick = {
          val trimmedLink = targetLink.trim()
          val linkValid = trimmedLink.isEmpty() ||
            trimmedLink.startsWith("https://") ||
            trimmedLink.startsWith("http://") ||
            trimmedLink.startsWith("tel:") ||
            trimmedLink.startsWith("service:")
          error = when {
            title.trim().length < 2 -> "Banner title must be at least 2 characters."
            !linkValid -> "Use https://, http://, tel:, or service:<id> for target link."
            else -> null
          }
          if (error == null) {
            onSave(
              title.trim(),
              subtitle.trim().ifEmpty { null },
              preset,
              imageUri,
              trimmedLink.ifEmpty { null },
              existing?.sortOrder ?: nextSortOrder,
              active,
            )
          }
        },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}
