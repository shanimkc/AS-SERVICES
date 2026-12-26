package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PinDrop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AdminService
import com.example.ui.components.GreenFilterChip
import com.example.ui.components.GreenGlassTextField
import com.example.ui.components.PrimaryGreenButton
import com.example.ui.theme.GreenAlabasterTop
import com.example.ui.theme.GreenInkMuted
import com.example.ui.theme.GreenInkPrimary
import com.example.ui.theme.GreenInkSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerBookingSheet(
  service: AdminService,
  defaultName: String,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSubmitBooking: (
    customerName: String,
    customerPhone: String,
    fullAddress: String,
    preferredSlot: String,
    issueNote: String?,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var name by remember { mutableStateOf(defaultName) }
  var phone by remember { mutableStateOf("") }
  var house by remember { mutableStateOf("") }
  var street by remember { mutableStateOf("") }
  var landmark by remember { mutableStateOf("") }
  var town by remember { mutableStateOf("Areekode") }
  var pinCode by remember { mutableStateOf("673639") }
  var directions by remember { mutableStateOf("") }
  var slot by remember { mutableStateOf("Today, 10:00 AM") }
  var note by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  val slots = remember {
    listOf("Today, 10:00 AM", "Today, 2:00 PM", "Today, 5:00 PM", "Tomorrow, 9:30 AM")
  }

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
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Book Now",
        style = MaterialTheme.typography.headlineMedium,
        color = GreenInkPrimary,
      )
      Text(
        text = "${service.title} • ${service.duration}",
        style = MaterialTheme.typography.bodyMedium,
        color = GreenInkMuted,
      )

      GreenGlassTextField(
        value = name,
        onValueChange = { name = it },
        label = "Full name",
        placeholder = "Your name",
        leadingIcon = Icons.Rounded.Person,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        testTag = "book_name_input",
      )

      GreenGlassTextField(
        value = phone,
        onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(15) },
        label = "Phone number",
        placeholder = "e.g., 9847XXXXXX",
        leadingIcon = Icons.Rounded.Call,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        testTag = "book_phone_input",
      )

      Text(
        text = "Full service address",
        style = MaterialTheme.typography.labelMedium,
        color = GreenInkSecondary,
        modifier = Modifier.padding(top = 4.dp),
      )

      GreenGlassTextField(
        value = house,
        onValueChange = { house = it },
        label = "House / Flat / Building name",
        placeholder = "e.g., Green Villa, Flat 2B",
        leadingIcon = Icons.Rounded.Home,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
      )

      GreenGlassTextField(
        value = street,
        onValueChange = { street = it },
        label = "Street / Road / Area",
        placeholder = "e.g., Ugrapuram Road",
        leadingIcon = Icons.Rounded.LocationOn,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
      )

      GreenGlassTextField(
        value = landmark,
        onValueChange = { landmark = it },
        label = "Landmark",
        placeholder = "e.g., Near Bus Stand",
        leadingIcon = Icons.Rounded.PinDrop,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
      )

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GreenGlassTextField(
          value = town,
          onValueChange = { town = it },
          label = "Town / City",
          placeholder = "Areekode",
          leadingIcon = Icons.Rounded.LocationCity,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
          modifier = Modifier.weight(1.3f),
        )
        GreenGlassTextField(
          value = pinCode,
          onValueChange = { pinCode = it.filter(Char::isDigit).take(6) },
          label = "PIN code",
          placeholder = "673639",
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
      }

      GreenGlassTextField(
        value = directions,
        onValueChange = { directions = it },
        label = "Extra directions (optional)",
        placeholder = "Gate color, floor number, etc.",
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
      )

      Text(
        text = "Preferred time slot",
        style = MaterialTheme.typography.labelMedium,
        color = GreenInkSecondary,
        modifier = Modifier.padding(top = 4.dp),
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(slots) { option ->
          GreenFilterChip(
            label = option,
            selected = slot == option,
            onClick = { slot = option },
          )
        }
      }

      GreenGlassTextField(
        value = note,
        onValueChange = { note = it },
        label = "Issue details (optional)",
        placeholder = "Describe the repair issue",
        singleLine = false,
        minLines = 2,
        maxLines = 3,
      )

      if (!error.isNullOrBlank()) {
        Text(
          text = error!!,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))
      PrimaryGreenButton(
        text = "Confirm Book Now",
        icon = Icons.Rounded.EventAvailable,
        loading = isBusy,
        enabled = !isBusy,
        testTag = "confirm_book_now_button",
        onClick = {
          val combinedAddress = listOf(
            house.trim(),
            street.trim(),
            landmark.trim().takeIf { it.isNotEmpty() }?.let { "Near $it" }.orEmpty(),
            listOf(town.trim(), pinCode.trim()).filter { it.isNotEmpty() }.joinToString(" - "),
            directions.trim(),
          ).filter { it.isNotEmpty() }.joinToString(", ").take(390)

          error = when {
            name.trim().length < 2 -> "Please enter your full name."
            phone.filter(Char::isDigit).length < 6 -> "Please enter a valid phone number."
            house.trim().isEmpty() && street.trim().isEmpty() -> "Please enter your house or street address."
            town.trim().length < 2 -> "Please enter your town or city."
            combinedAddress.length < 5 -> "Please enter a complete address."
            else -> null
          }
          if (error == null) {
            onSubmitBooking(
              name.trim(),
              phone.trim(),
              combinedAddress,
              slot,
              note.trim().ifEmpty { null },
            )
          }
        },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}
