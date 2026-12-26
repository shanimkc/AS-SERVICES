package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdminService
import com.example.data.ReviewRecord
import com.example.data.ReviewStatus
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.GlassOutlineButton
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassTextField
import com.example.ui.components.PrimaryRedButton
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.AlabasterTop
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GlassStrokeRose
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoseWash
import com.example.ui.theme.StarEmpty
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusDangerBorder
import com.example.ui.theme.StatusDangerText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingBorder
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessBorder
import com.example.ui.theme.StatusSuccessText
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ReviewsModerationScreen(
  reviews: List<ReviewRecord>,
  services: List<AdminService>,
  selectedStatus: ReviewStatus?,
  isBusy: Boolean,
  isLoading: Boolean,
  errorMessage: String?,
  bottomPadding: PaddingValues,
  onSelectStatus: (ReviewStatus?) -> Unit,
  onCreateReview: (
    serviceId: String?,
    serviceTitle: String,
    customerName: String,
    rating: Int,
    comment: String,
    onDone: () -> Unit,
  ) -> Unit,
  onUpdateStatus: (String, ReviewStatus) -> Unit,
  onDeleteReview: (String) -> Unit,
) {
  var showAddSheet by remember { mutableStateOf(false) }

  val filtered = remember(reviews, selectedStatus) {
    if (selectedStatus == null) reviews else reviews.filter { it.statusEnum == selectedStatus }
  }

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
          title = "Reviews",
          subtitle = "${reviews.count { it.statusEnum == ReviewStatus.PENDING }} pending",
          trailing = {
            PrimaryRedButton(
              text = "Log Review",
              icon = Icons.Rounded.Add,
              testTag = "add_review_button",
              onClick = { showAddSheet = true },
            )
          },
        )
      }

      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(ReviewStatus.entries) { status ->
            val count = reviews.count { it.statusEnum == status }
            GlassFilterChip(
              label = status.label,
              count = count,
              selected = selectedStatus == status,
              onClick = { onSelectStatus(status) },
              testTag = "review_filter_${status.wire.lowercase()}",
            )
          }
          item {
            GlassFilterChip(
              label = "All",
              count = reviews.size,
              selected = selectedStatus == null,
              onClick = { onSelectStatus(null) },
              testTag = "review_filter_all",
            )
          }
        }
      }

      if (!errorMessage.isNullOrBlank()) {
        item {
          GlassCard(tint = RoseWash, modifier = Modifier.fillMaxWidth()) {
            Text(text = errorMessage, style = MaterialTheme.typography.bodyMedium, color = CrimsonDeep)
          }
        }
      }

      if (isLoading && reviews.isEmpty()) {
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
      } else if (filtered.isEmpty()) {
        item {
          GlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              GlassIconBadge(icon = Icons.Rounded.RateReview, size = 48.dp)
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "All caught up",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
              )
              Text(
                text = "No customer reviews in this moderation queue right now.",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
              )
            }
          }
        }
      } else {
        items(filtered, key = { it.id }) { review ->
          ReviewModerationCard(
            review = review,
            onApprove = { onUpdateStatus(review.id, ReviewStatus.APPROVED) },
            onReject = { onUpdateStatus(review.id, ReviewStatus.REJECTED) },
            onReset = { onUpdateStatus(review.id, ReviewStatus.PENDING) },
            onDelete = { onDeleteReview(review.id) },
          )
        }
      }
    }
  }

  if (showAddSheet) {
    AddReviewSheet(
      services = services,
      isBusy = isBusy,
      onDismiss = { showAddSheet = false },
      onSave = { serviceId, serviceTitle, customerName, rating, comment ->
        onCreateReview(serviceId, serviceTitle, customerName, rating, comment) {
          showAddSheet = false
        }
      },
    )
  }
}

@Composable
private fun ReviewModerationCard(
  review: ReviewRecord,
  onApprove: () -> Unit,
  onReject: () -> Unit,
  onReset: () -> Unit,
  onDelete: () -> Unit,
) {
  val dateLabel = remember(review.createdAt) {
    review.createdAt?.toDate()?.let {
      SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(it)
    } ?: "Just now"
  }

  val (statusFg, statusBg, statusBorder) = when (review.statusEnum) {
    ReviewStatus.PENDING -> Triple(StatusPendingText, StatusPendingBg, StatusPendingBorder)
    ReviewStatus.APPROVED -> Triple(StatusSuccessText, StatusSuccessBg, StatusSuccessBorder)
    ReviewStatus.REJECTED -> Triple(StatusDangerText, StatusDangerBg, StatusDangerBorder)
  }

  GlassCard(
    strong = true,
    contentPadding = PaddingValues(16.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = review.customerName,
          style = MaterialTheme.typography.titleMedium,
          color = InkPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${review.serviceTitle} • $dateLabel",
          style = MaterialTheme.typography.bodySmall,
          color = InkMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      GlassPill(
        text = review.statusEnum.label,
        textColor = statusFg,
        backgroundColor = statusBg,
        borderColor = statusBorder,
      )
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      StarRatingRow(rating = review.rating, starSize = 18.dp)
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "${review.rating}.0 / 5",
        style = MaterialTheme.typography.labelMedium,
        color = InkSecondary,
        fontWeight = FontWeight.Bold,
      )
    }

    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = "“${review.comment}”",
      style = MaterialTheme.typography.bodyLarge,
      color = InkPrimary,
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(RoseWash.copy(alpha = 0.72f))
        .border(1.dp, GlassStrokeRose, RoundedCornerShape(14.dp))
        .padding(12.dp),
    )

    Spacer(modifier = Modifier.height(12.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      when (review.statusEnum) {
        ReviewStatus.PENDING -> {
          GlassOutlineButton(
            text = "Approve",
            icon = Icons.Rounded.CheckCircle,
            tint = StatusSuccessText,
            backgroundColor = StatusSuccessBg,
            borderColor = StatusSuccessBorder,
            onClick = onApprove,
            modifier = Modifier.weight(1f),
            testTag = "approve_review_${review.id}",
          )
          GlassOutlineButton(
            text = "Reject",
            icon = Icons.Rounded.Close,
            tint = StatusDangerText,
            backgroundColor = StatusDangerBg,
            borderColor = StatusDangerBorder,
            onClick = onReject,
            modifier = Modifier.weight(1f),
            testTag = "reject_review_${review.id}",
          )
        }
        ReviewStatus.APPROVED -> {
          GlassOutlineButton(
            text = "Move to Pending",
            icon = Icons.Rounded.Replay,
            onClick = onReset,
            modifier = Modifier.weight(1f),
          )
          IconButton(
            onClick = onDelete,
            modifier = Modifier.size(48.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Delete review",
              tint = InkMuted,
            )
          }
        }
        ReviewStatus.REJECTED -> {
          GlassOutlineButton(
            text = "Approve Now",
            icon = Icons.Rounded.CheckCircle,
            tint = StatusSuccessText,
            backgroundColor = StatusSuccessBg,
            borderColor = StatusSuccessBorder,
            onClick = onApprove,
            modifier = Modifier.weight(1f),
          )
          IconButton(
            onClick = onDelete,
            modifier = Modifier.size(48.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Delete review",
              tint = InkMuted,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddReviewSheet(
  services: List<AdminService>,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSave: (serviceId: String?, serviceTitle: String, customerName: String, rating: Int, comment: String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedService by remember { mutableStateOf(services.firstOrNull()) }
  var serviceTitle by remember { mutableStateOf(services.firstOrNull()?.title ?: "Gas Stove Burner Service") }
  var customerName by remember { mutableStateOf("") }
  var rating by remember { mutableIntStateOf(5) }
  var comment by remember { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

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
        text = "Log Customer Review",
        style = MaterialTheme.typography.headlineMedium,
        color = InkPrimary,
      )
      Text(
        text = "Add incoming WhatsApp or phone feedback to your pending moderation queue.",
        style = MaterialTheme.typography.bodySmall,
        color = InkMuted,
      )

      GlassTextField(
        value = serviceTitle,
        onValueChange = { serviceTitle = it },
        label = "Service title",
        placeholder = "e.g., Gas Stove Burner Service",
      )

      GlassTextField(
        value = customerName,
        onValueChange = { customerName = it },
        label = "Customer name",
        placeholder = "e.g., Fathima N.",
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
      )

      Text(text = "Star rating", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (1..5).forEach { value ->
          Icon(
            imageVector = if (value <= rating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
            contentDescription = "$value stars",
            tint = if (value <= rating) StarGold else StarEmpty,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .size(36.dp)
              .clickable { rating = value },
          )
        }
      }

      GlassTextField(
        value = comment,
        onValueChange = { comment = it },
        label = "Customer feedback",
        placeholder = "Enter the review text",
        singleLine = false,
        minLines = 3,
        maxLines = 4,
      )

      if (!validationError.isNullOrBlank()) {
        Text(text = validationError!!, style = MaterialTheme.typography.bodySmall, color = CrimsonPrimary)
      }

      PrimaryRedButton(
        text = "Submit to Pending",
        icon = Icons.Rounded.RateReview,
        loading = isBusy,
        enabled = !isBusy,
        onClick = {
          validationError = when {
            serviceTitle.trim().length < 2 -> "Enter the service title."
            customerName.trim().length < 2 -> "Enter the customer name."
            comment.trim().length < 4 -> "Enter feedback (at least 4 characters)."
            else -> null
          }
          if (validationError == null) {
            onSave(selectedService?.id, serviceTitle.trim(), customerName.trim(), rating, comment.trim())
          }
        },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}
