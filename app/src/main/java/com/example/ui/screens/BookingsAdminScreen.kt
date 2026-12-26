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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminService
import com.example.data.BookingRecord
import com.example.data.BookingStatus
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.GlassOutlineButton
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassTextField
import com.example.ui.components.PrimaryRedButton
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.launchDirectDialer
import com.example.ui.theme.AlabasterTop
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GlassStrokeRose
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.RoseWash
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
fun BookingsAdminScreen(
  bookings: List<BookingRecord>,
  services: List<AdminService>,
  searchQuery: String,
  selectedStatus: BookingStatus?,
  isBusy: Boolean,
  isLoading: Boolean,
  errorMessage: String?,
  bottomPadding: PaddingValues,
  onSearchChange: (String) -> Unit,
  onSelectStatus: (BookingStatus?) -> Unit,
  onCreateBooking: (
    customerName: String,
    customerPhone: String,
    address: String,
    serviceId: String?,
    serviceTitle: String,
    preferredSlot: String,
    issueNote: String?,
    onDone: () -> Unit,
  ) -> Unit,
  onUpdateStatus: (String, BookingStatus) -> Unit,
  onDeleteBooking: (String) -> Unit,
) {
  val context = LocalContext.current
  var showAddSheet by remember { mutableStateOf(false) }

  val filteredBookings = remember(bookings, searchQuery, selectedStatus) {
    val q = searchQuery.trim().lowercase()
    bookings.filter { booking ->
      val matchesStatus = selectedStatus == null || booking.statusEnum == selectedStatus
      val matchesQuery = q.isEmpty() ||
        booking.customerName.lowercase().contains(q) ||
        booking.customerPhone.lowercase().contains(q) ||
        booking.serviceTitle.lowercase().contains(q) ||
        booking.address.lowercase().contains(q)
      matchesStatus && matchesQuery
    }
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
          title = "Live Bookings",
          subtitle = "${bookings.count { it.statusEnum == BookingStatus.PENDING }} pending • ${bookings.size} total orders",
          trailing = {
            PrimaryRedButton(
              text = "Add Order",
              icon = Icons.Rounded.Add,
              testTag = "add_booking_button",
              onClick = { showAddSheet = true },
            )
          },
        )
      }

      item {
        GlassTextField(
          value = searchQuery,
          onValueChange = onSearchChange,
          label = "Search bookings",
          placeholder = "Customer, phone, address or service",
          leadingIcon = Icons.Rounded.Search,
          testTag = "booking_search_input",
          trailingContent = if (searchQuery.isNotEmpty()) {
            {
              IconButton(onClick = { onSearchChange("") }) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.cd_clear_search),
                  tint = InkMuted,
                )
              }
            }
          } else null,
        )
      }

      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            GlassFilterChip(
              label = "All",
              count = bookings.size,
              selected = selectedStatus == null,
              onClick = { onSelectStatus(null) },
              testTag = "booking_filter_all",
            )
          }
          items(BookingStatus.entries) { status ->
            val count = bookings.count { it.statusEnum == status }
            GlassFilterChip(
              label = status.label,
              count = count,
              selected = selectedStatus == status,
              onClick = { onSelectStatus(status) },
              testTag = "booking_filter_${status.wire.lowercase()}",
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

      if (isLoading && bookings.isEmpty()) {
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
      } else if (filteredBookings.isEmpty()) {
        item {
          GlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              GlassIconBadge(icon = Icons.Rounded.EventNote, size = 48.dp)
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "No matching bookings",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
              )
              Text(
                text = "Incoming customer requests sync here live from Firestore.",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
              )
            }
          }
        }
      } else {
        items(filteredBookings, key = { it.id }) { booking ->
          BookingOrderCard(
            booking = booking,
            onCall = { launchDirectDialer(context, booking.customerPhone) },
            onUpdateStatus = { newStatus -> onUpdateStatus(booking.id, newStatus) },
            onDelete = { onDeleteBooking(booking.id) },
          )
        }
      }
    }
  }

  if (showAddSheet) {
    AddBookingSheet(
      services = services,
      isBusy = isBusy,
      onDismiss = { showAddSheet = false },
      onSave = { name, phone, address, serviceId, serviceTitle, slot, note ->
        onCreateBooking(name, phone, address, serviceId, serviceTitle, slot, note) {
          showAddSheet = false
        }
      },
    )
  }
}

@Composable
private fun BookingOrderCard(
  booking: BookingRecord,
  onCall: () -> Unit,
  onUpdateStatus: (BookingStatus) -> Unit,
  onDelete: () -> Unit,
) {
  val dateLabel = remember(booking.createdAt) {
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
          text = booking.customerName,
          style = MaterialTheme.typography.titleMedium,
          color = InkPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${booking.customerPhone} • $dateLabel",
          style = MaterialTheme.typography.bodySmall,
          color = InkMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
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
        .background(RoseWash)
        .border(1.dp, GlassStrokeRose, RoundedCornerShape(14.dp))
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = booking.serviceTitle,
        style = MaterialTheme.typography.titleSmall,
        color = CrimsonDeep,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.Schedule,
          contentDescription = null,
          tint = CrimsonPrimary,
          modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = booking.preferredSlot,
          style = MaterialTheme.typography.labelSmall,
          color = InkSecondary,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.LocationOn,
        contentDescription = null,
        tint = InkMuted,
        modifier = Modifier
          .size(16.dp)
          .padding(top = 2.dp),
      )
      Text(
        text = booking.address,
        style = MaterialTheme.typography.bodyMedium,
        color = InkSecondary,
        modifier = Modifier.weight(1f),
      )
    }

    if (!booking.issueNote.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Note: ${booking.issueNote}",
        style = MaterialTheme.typography.bodySmall,
        color = InkMuted,
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      GlassOutlineButton(
        text = "Call",
        icon = Icons.Rounded.Call,
        onClick = onCall,
        testTag = "call_customer_${booking.id}",
      )

      when (booking.statusEnum) {
        BookingStatus.PENDING -> {
          GlassOutlineButton(
            text = "Accept",
            icon = Icons.Rounded.PlayArrow,
            tint = StatusProgressText,
            backgroundColor = StatusProgressBg,
            borderColor = StatusProgressBorder,
            onClick = { onUpdateStatus(BookingStatus.IN_PROGRESS) },
            modifier = Modifier.weight(1f),
            testTag = "accept_booking_${booking.id}",
          )
          GlassOutlineButton(
            text = "Cancel",
            tint = StatusDangerText,
            backgroundColor = StatusDangerBg,
            borderColor = StatusDangerBorder,
            onClick = { onUpdateStatus(BookingStatus.CANCELLED) },
            testTag = "cancel_booking_${booking.id}",
          )
        }
        BookingStatus.IN_PROGRESS -> {
          GlassOutlineButton(
            text = "Complete",
            icon = Icons.Rounded.CheckCircle,
            tint = StatusSuccessText,
            backgroundColor = StatusSuccessBg,
            borderColor = StatusSuccessBorder,
            onClick = { onUpdateStatus(BookingStatus.COMPLETED) },
            modifier = Modifier.weight(1f),
            testTag = "complete_booking_${booking.id}",
          )
          GlassOutlineButton(
            text = "Cancel",
            tint = StatusDangerText,
            backgroundColor = StatusDangerBg,
            borderColor = StatusDangerBorder,
            onClick = { onUpdateStatus(BookingStatus.CANCELLED) },
          )
        }
        BookingStatus.COMPLETED, BookingStatus.CANCELLED -> {
          Spacer(modifier = Modifier.weight(1f))
          IconButton(
            onClick = onDelete,
            modifier = Modifier
              .size(48.dp)
              .testTag("delete_booking_${booking.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Delete booking",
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
private fun AddBookingSheet(
  services: List<AdminService>,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSave: (
    name: String,
    phone: String,
    address: String,
    serviceId: String?,
    serviceTitle: String,
    slot: String,
    note: String?,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var name by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var address by remember { mutableStateOf("") }
  var selectedService by remember { mutableStateOf(services.firstOrNull()) }
  var customTitle by remember { mutableStateOf(services.firstOrNull()?.title ?: "Gas Stove Burner Service") }
  var slot by remember { mutableStateOf("Today, 11:00 AM") }
  var note by remember { mutableStateOf("") }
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
        text = "Add Phone-In Booking",
        style = MaterialTheme.typography.headlineMedium,
        color = InkPrimary,
      )
      Text(
        text = "Record a customer request directly into your live Firestore queue.",
        style = MaterialTheme.typography.bodySmall,
        color = InkMuted,
      )

      if (services.isNotEmpty()) {
        Text(text = "Select service", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(services, key = { it.id }) { svc ->
            val selected = selectedService?.id == svc.id
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (selected) CrimsonPrimary else RoseWash)
                .border(1.dp, if (selected) CrimsonDeep else GlassStrokeRose, RoundedCornerShape(50))
                .clickable {
                  selectedService = svc
                  customTitle = svc.title
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
              Text(
                text = svc.title,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else InkPrimary,
                maxLines = 1,
              )
            }
          }
        }
      }

      GlassTextField(
        value = customTitle,
        onValueChange = { customTitle = it },
        label = "Service title",
        placeholder = "e.g., Gas Stove Burner Service",
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
      )

      GlassTextField(
        value = name,
        onValueChange = { name = it },
        label = "Customer name",
        placeholder = "Full name",
        leadingIcon = Icons.Rounded.Person,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
      )

      GlassTextField(
        value = phone,
        onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }.take(15) },
        label = "Phone number",
        placeholder = "9847XXXXXX",
        leadingIcon = Icons.Rounded.Call,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
      )

      GlassTextField(
        value = address,
        onValueChange = { address = it },
        label = "Full service address",
        placeholder = "House name, street, landmark, Areekode",
        leadingIcon = Icons.Rounded.LocationOn,
        singleLine = false,
        minLines = 2,
        maxLines = 3,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
      )

      GlassTextField(
        value = slot,
        onValueChange = { slot = it },
        label = "Preferred slot",
        placeholder = "Today, 3:00 PM",
        leadingIcon = Icons.Rounded.Schedule,
      )

      GlassTextField(
        value = note,
        onValueChange = { note = it },
        label = "Issue note (optional)",
        placeholder = "Low flame, ignition fault, gasket leak…",
        singleLine = false,
        minLines = 2,
        maxLines = 3,
      )

      if (!validationError.isNullOrBlank()) {
        Text(text = validationError!!, style = MaterialTheme.typography.bodySmall, color = CrimsonPrimary)
      }

      Spacer(modifier = Modifier.height(4.dp))
      PrimaryRedButton(
        text = "Create Booking",
        icon = Icons.Rounded.Add,
        loading = isBusy,
        enabled = !isBusy,
        testTag = "save_booking_button",
        onClick = {
          validationError = when {
            customTitle.trim().length < 2 -> "Enter a valid service title."
            name.trim().length < 2 -> "Enter the customer name."
            phone.filter(Char::isDigit).length < 6 -> "Enter a valid phone number."
            address.trim().length < 5 -> "Enter the complete service address."
            slot.trim().length < 2 -> "Enter a preferred slot."
            else -> null
          }
          if (validationError == null) {
            onSave(
              name.trim(),
              phone.trim(),
              address.trim(),
              selectedService?.id,
              customTitle.trim(),
              slot.trim(),
              note.trim().ifEmpty { null },
            )
          }
        },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}
