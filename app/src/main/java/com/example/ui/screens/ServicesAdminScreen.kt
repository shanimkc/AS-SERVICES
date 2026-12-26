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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminService
import com.example.data.PhotoPreset
import com.example.data.ServiceCategory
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
fun ServicesAdminScreen(
  services: List<AdminService>,
  isBusy: Boolean,
  isLoading: Boolean,
  errorMessage: String?,
  bottomPadding: PaddingValues,
  onSaveService: (
    existingId: String?,
    title: String,
    category: ServiceCategory,
    duration: String,
    details: String,
    photoPreset: PhotoPreset,
    photoUri: String?,
    photoUris: List<String>,
    photoPresets: List<String>,
    active: Boolean,
    onDone: () -> Unit,
  ) -> Unit,
  onToggleActive: (String, Boolean) -> Unit,
  onDeleteService: (String) -> Unit,
) {
  var editingService by remember { mutableStateOf<AdminService?>(null) }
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
          title = "Services",
          subtitle = "${services.count { it.active }} active",
          trailing = {
            PrimaryRedButton(
              text = "Add Service",
              icon = Icons.Rounded.Add,
              testTag = "add_service_button",
              onClick = {
                editingService = null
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

      if (isLoading && services.isEmpty()) {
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
      } else if (services.isEmpty()) {
        item {
          GlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              GlassIconBadge(icon = Icons.Rounded.Build, size = 48.dp)
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "No services added yet",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
              )
              Text(
                text = "Tap Add Service to publish repair offerings with photos and durations.",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
              )
            }
          }
        }
      } else {
        items(services, key = { it.id }) { service ->
          AdminServiceCard(
            service = service,
            onToggleActive = { onToggleActive(service.id, it) },
            onEdit = {
              editingService = service
              showEditor = true
            },
            onDelete = { onDeleteService(service.id) },
          )
        }
      }
    }
  }

  if (showEditor) {
    ServiceEditorSheet(
      existing = editingService,
      isBusy = isBusy,
      onDismiss = { showEditor = false },
      onSave = { title, category, duration, details, preset, uri, uris, presets, active ->
        onSaveService(editingService?.id, title, category, duration, details, preset, uri, uris, presets, active) {
          showEditor = false
        }
      },
    )
  }
}

@Composable
private fun AdminServiceCard(
  service: AdminService,
  onToggleActive: (Boolean) -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  GlassCard(
    strong = true,
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      ServiceImage(
        photoPreset = service.photoPreset,
        photoUri = service.photoUri,
        contentDescription = service.title,
        modifier = Modifier
          .size(86.dp)
          .clip(RoundedCornerShape(18.dp))
          .border(1.dp, Color.White, RoundedCornerShape(18.dp)),
      )
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          GlassPill(
            text = service.categoryEnum.label,
            textColor = CrimsonDeep,
            backgroundColor = RoseSoft,
          )
          GlassPill(
            text = service.duration,
            icon = Icons.Rounded.Schedule,
            textColor = InkSecondary,
            backgroundColor = Color.White,
            borderColor = GlassStrokeRose,
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = service.title,
          style = MaterialTheme.typography.titleMedium,
          color = InkPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = service.details,
          style = MaterialTheme.typography.bodySmall,
          color = InkMuted,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(RoseWash.copy(alpha = 0.72f))
        .padding(start = 12.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GlassPill(
        text = if (service.active) "Active" else "Paused",
        textColor = if (service.active) StatusSuccessText else InkMuted,
        backgroundColor = if (service.active) StatusSuccessBg else Color.White,
        borderColor = if (service.active) StatusSuccessBorder else GlassStrokeRose,
      )
      Spacer(modifier = Modifier.width(6.dp))
      Switch(
        checked = service.active,
        onCheckedChange = onToggleActive,
        colors = SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = CrimsonPrimary,
          uncheckedThumbColor = Color.White,
          uncheckedTrackColor = Color(0xFFD5BEC1),
        ),
        modifier = Modifier.testTag("toggle_service_${service.id}"),
      )
      Spacer(modifier = Modifier.weight(1f))
      GlassOutlineButton(
        text = "Edit",
        icon = Icons.Rounded.Edit,
        onClick = onEdit,
        testTag = "edit_service_${service.id}",
      )
      IconButton(
        onClick = onDelete,
        modifier = Modifier
          .size(48.dp)
          .testTag("delete_service_${service.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = "Delete service",
          tint = InkMuted,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceEditorSheet(
  existing: AdminService?,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSave: (
    title: String,
    category: ServiceCategory,
    duration: String,
    details: String,
    preset: PhotoPreset,
    photoUri: String?,
    photoUris: List<String>,
    photoPresets: List<String>,
    active: Boolean,
  ) -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var title by remember(existing?.id) { mutableStateOf(existing?.title ?: "") }
  var category by remember(existing?.id) { mutableStateOf(existing?.categoryEnum ?: ServiceCategory.GAS) }
  var duration by remember(existing?.id) { mutableStateOf(existing?.duration ?: "45 mins") }
  var details by remember(existing?.id) { mutableStateOf(existing?.details ?: "") }
  var preset by remember(existing?.id) { mutableStateOf(existing?.presetEnum ?: PhotoPreset.GAS_STOVE) }
  var uploadedUris by remember(existing?.id) {
    mutableStateOf(
      existing?.photoUris?.ifEmpty {
        listOfNotNull(existing.photoUri)
      }.orEmpty()
    )
  }
  var selectedPresets by remember(existing?.id) {
    mutableStateOf(
      existing?.photoPresets?.ifEmpty {
        listOf(existing.photoPreset).filter { it != PhotoPreset.CUSTOM.wire }
      } ?: listOf(PhotoPreset.GAS_STOVE.wire)
    )
  }
  var active by remember(existing?.id) { mutableStateOf(existing?.active ?: true) }
  var validationError by remember { mutableStateOf<String?>(null) }

  val multiPhotoLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6),
  ) { uris ->
    if (uris.isNotEmpty()) {
      scope.launch {
        val copied = uris.mapNotNull { copyPickedImageToAppFiles(context, it) }
        if (copied.isNotEmpty()) {
          uploadedUris = (uploadedUris + copied).distinct().take(6)
          preset = PhotoPreset.CUSTOM
        } else {
          validationError = "Could not load selected photos. Please try again."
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
        text = if (existing == null) stringResource(R.string.cd_add_service) else "Edit Service",
        style = MaterialTheme.typography.headlineMedium,
        color = InkPrimary,
      )
      Text(
        text = "Upload up to 6 photos for the service image slider, or toggle preset gallery images.",
        style = MaterialTheme.typography.bodySmall,
        color = InkMuted,
      )

      GlassOutlineButton(
        text = "Add Photos (${uploadedUris.size}/6)",
        icon = Icons.Rounded.AddPhotoAlternate,
        onClick = {
          multiPhotoLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
          )
        },
        modifier = Modifier.fillMaxWidth(),
        testTag = "pick_service_photo_button",
      )

      if (uploadedUris.isNotEmpty()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(uploadedUris, key = { it }) { path ->
            Box(modifier = Modifier.size(74.dp)) {
              ServiceImage(
                photoPreset = PhotoPreset.CUSTOM.wire,
                photoUri = path,
                contentDescription = "Uploaded service photo",
                modifier = Modifier
                  .fillMaxSize()
                  .clip(RoundedCornerShape(14.dp))
                  .border(1.5.dp, CrimsonPrimary, RoundedCornerShape(14.dp)),
              )
              Box(
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(3.dp)
                  .size(22.dp)
                  .clip(RoundedCornerShape(50))
                  .background(CrimsonPrimary)
                  .clickable { uploadedUris = uploadedUris - path },
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "Remove photo",
                  tint = Color.White,
                  modifier = Modifier.size(14.dp),
                )
              }
            }
          }
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(PhotoPreset.selectable) { option ->
          val selected = option.wire in selectedPresets
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                selectedPresets = if (selected) {
                  (selectedPresets - option.wire)
                } else {
                  (selectedPresets + option.wire).take(6)
                }
                preset = PhotoPreset.fromWire(selectedPresets.firstOrNull() ?: option.wire)
              }
              .padding(2.dp),
          ) {
            Image(
              painter = painterResource(id = presetDrawableRes(option.wire)),
              contentDescription = option.label,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(58.dp)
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
        label = "Service title",
        placeholder = "e.g., Chimney Deep Cleaning",
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        testTag = "service_title_input",
      )

      Text(text = "Category", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(ServiceCategory.entries) { cat ->
          GlassFilterChip(
            label = cat.label,
            selected = category == cat,
            onClick = { category = cat },
          )
        }
      }

      GlassTextField(
        value = duration,
        onValueChange = { duration = it },
        label = "Estimated duration",
        placeholder = "e.g., 45 mins",
        leadingIcon = Icons.Rounded.Schedule,
        testTag = "service_duration_input",
      )

      GlassTextField(
        value = details,
        onValueChange = { details = it },
        label = "Service details",
        placeholder = "Describe inspection steps, repairs covered, and safety checks",
        singleLine = false,
        minLines = 3,
        maxLines = 5,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        testTag = "service_details_input",
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(RoseWash)
          .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(text = "Active in catalog", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
          Text(
            text = "Visible to customers for booking",
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
          )
        }
        Switch(
          checked = active,
          onCheckedChange = { active = it },
          colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = CrimsonPrimary,
          ),
        )
      }

      if (!validationError.isNullOrBlank()) {
        Text(text = validationError!!, style = MaterialTheme.typography.bodySmall, color = CrimsonPrimary)
      }

      PrimaryRedButton(
        text = if (existing == null) "Publish Service" else "Save Changes",
        icon = Icons.Rounded.Save,
        loading = isBusy,
        enabled = !isBusy,
        testTag = "save_service_button",
        onClick = {
          validationError = when {
            title.trim().length < 2 -> "Service title must be at least 2 characters."
            duration.trim().length < 2 -> "Enter an estimated duration (e.g., 45 mins)."
            details.trim().length < 5 -> "Add a short description (at least 5 characters)."
            else -> null
          }
          if (validationError == null) {
            val primaryUri = uploadedUris.firstOrNull()
            val finalPresets = if (selectedPresets.isEmpty() && uploadedUris.isEmpty()) {
              listOf(preset.wire)
            } else selectedPresets
            onSave(title.trim(), category, duration.trim(), details.trim(), preset, primaryUri, uploadedUris, finalPresets, active)
          }
        },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}
