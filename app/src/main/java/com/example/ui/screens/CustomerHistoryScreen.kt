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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BookingRecord
import com.example.data.BookingStatus
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.GlassPill
import com.example.ui.components.GreenGlassCard
import com.example.ui.components.GreenGlassTextField
import com.example.ui.components.GreenOutlineButton
import com.example.ui.components.PrimaryGreenButton
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.launchDirectDialer
import com.example.ui.theme.GreenAlabasterTop
import com.example.ui.theme.GreenDeep
import com.example.ui.theme.GreenInkMuted
import com.example.ui.theme.GreenInkPrimary
import com.example.ui.theme.GreenInkSecondary
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.GreenSoft
import com.example.ui.theme.GreenStroke
import com.example.ui.theme.GreenWash
import com.example.ui.theme.StarEmpty
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusDangerBorder
import com.example.ui.theme.StatusDangerText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingBorder
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.StatusProgressBg
import com.example.ui.theme.StatusProgressBorder
import com.example.ui.theme.StatusProgressText
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessBorder
import com.example.ui.theme.StatusSuccessText
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun CustomerHistoryScreen(
  bookings: List<BookingRecord>,
  isLoading: Boolean,
  isBusy: Boolean,
  bottomPadding: PaddingValues,
  onSubmitReview: (
    serviceId: String?,
    serviceTitle: String,
    customerName: String,
    rating: Int,
    comment: String,
    onDone: () -> Unit,
  ) -> Unit,
) {
  val context = LocalContext.current
  var reviewTarget by remember { mutableStateOf<BookingRecord?>(null) }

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
          title = "Bookings",
        )
      }

      if (isLoading && bookings.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 48.dp),
            contentAlignment = Alignment.Center,
          ) {
            CircularProgressIndicator(color = GreenPrimary)
          }
        }
      } else if (bookings.isEmpty()) {
        item {
          GreenGlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              GlassIconBadge(
                icon = Icons.Rounded.EventNote,
                tint = GreenPrimary,
                background = GreenSoft,
                borderColor = GreenStroke,
                size = 48.dp,
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "No bookings yet",
                style = MaterialTheme.typography.titleMedium,
                color = GreenInkPrimary,
              )
              Text(
                text = "Book a service to track it here.",
                style = MaterialTheme.typography.bodySmall,
                color = GreenInkMuted,
              )
            }
          }
        }
      } else {
        items(bookings, key = { it.id }) { booking ->
          val dateStr = remember(booking.createdAt) {
            booking.createdAt?.toDate()?.let {
              SimpleDateFormat("dd MMM • hh:mm a", Locale.getDefault()).format(it)
            } ?: "Just now"
          }
          val (statusFg, statusBg, statusBorder) = when (booking.statusEnum) {
            BookingStatus.PENDING -> Triple(StatusPendingText, StatusPendingBg, StatusPendingBorder)
            BookingStatus.IN_PROGRESS -> Triple(StatusProgressText, StatusProgressBg, StatusProgressBorder)
            BookingStatus.COMPLETED -> Triple(StatusSuccessText, StatusSuccessBg, StatusSuccessBorder)
            BookingStatus.CANCELLED -> Triple(StatusDangerText, StatusDangerBg, StatusDangerBorder)
          }

          GreenGlassCard(
            strong = true,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = booking.serviceTitle,
                  style = MaterialTheme.typography.titleMedium,
                  color = GreenInkPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = dateStr,
                  style = MaterialTheme.typography.bodySmall,
                  color = GreenInkMuted,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              GlassPill(
                text = booking.statusEnum.label,
                textColor = statusFg,
                backgroundColor = statusBg,
                borderColor = statusBorder,
              )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GreenWash)
                .border(1.dp, GreenStroke, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.Schedule,
                  contentDescription = null,
                  tint = GreenPrimary,
                  modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = booking.preferredSlot,
                  style = MaterialTheme.typography.labelMedium,
                  color = GreenDeep,
                )
              }
              Text(
                text = booking.customerName,
                style = MaterialTheme.typography.labelSmall,
                color = GreenInkSecondary,
              )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = GreenInkMuted,
                modifier = Modifier
                  .size(16.dp)
                  .padding(top = 2.dp),
              )
              Text(
                text = booking.address,
                style = MaterialTheme.typography.bodySmall,
                color = GreenInkSecondary,
                modifier = Modifier.weight(1f),
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              GreenOutlineButton(
                text = "Call Now",
                icon = Icons.Rounded.Call,
                onClick = { launchDirectDialer(context, SUPPORT_PHONE_NUMBER) },
                modifier = Modifier.weight(1f),
              )
              if (booking.statusEnum == BookingStatus.COMPLETED) {
                PrimaryGreenButton(
                  text = "Rate & Review",
                  icon = Icons.Rounded.RateReview,
                  testTag = "rate_booking_${booking.id}",
                  onClick = { reviewTarget = booking },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }
  }

  reviewTarget?.let { target ->
    RateServiceSheet(
      booking = target,
      isBusy = isBusy,
      onDismiss = { reviewTarget = null },
      onSubmit = { rating, comment ->
        onSubmitReview(
          target.serviceId,
          target.serviceTitle,
          target.customerName,
          rating,
          comment,
        ) {
          reviewTarget = null
        }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RateServiceSheet(
  booking: BookingRecord,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (rating: Int, comment: String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var rating by remember { mutableIntStateOf(5) }
  var comment by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = GreenAlabasterTop,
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
        text = "Rate Your Service",
        style = MaterialTheme.typography.headlineMedium,
        color = GreenInkPrimary,
      )
      Text(
        text = "${booking.serviceTitle} • Submitted for admin approval",
        style = MaterialTheme.typography.bodySmall,
        color = GreenInkMuted,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..5).forEach { value ->
          Icon(
            imageVector = if (value <= rating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
            contentDescription = "$value stars",
            tint = if (value <= rating) StarGold else StarEmpty,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .size(40.dp)
              .clickable { rating = value },
          )
        }
      }

      GreenGlassTextField(
        value = comment,
        onValueChange = { comment = it },
        label = "Write your feedback",
        placeholder = "Share how the technician fixed your appliance",
        singleLine = false,
        minLines = 3,
        maxLines = 4,
        testTag = "review_comment_input",
      )

      if (!error.isNullOrBlank()) {
        Text(text = error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
      }

      PrimaryGreenButton(
        text = "Submit Review",
        icon = Icons.Rounded.RateReview,
        loading = isBusy,
        enabled = !isBusy,
        testTag = "submit_review_button",
        onClick = {
          if (comment.trim().length < 4) {
            error = "Please write at least a short sentence."
          } else {
            error = null
            onSubmit(rating, comment.trim())
          }
        },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}
