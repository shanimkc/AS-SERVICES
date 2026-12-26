package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.components.BrandLogoBadge
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.GreenGlassCard
import com.example.ui.components.GreenOutlineButton
import com.example.ui.components.PrimaryGreenButton
import com.example.ui.components.launchDirectDialer
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GreenInkMuted
import com.example.ui.theme.GreenInkPrimary
import com.example.ui.theme.GreenInkSecondary
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.GreenSoft
import com.example.ui.theme.GreenStroke
import com.example.ui.theme.GreenWash
import com.example.ui.theme.RoseSoft

@Composable
fun CustomerSupportScreen(
  userName: String,
  userEmail: String,
  bottomPadding: PaddingValues,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current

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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        GreenGlassCard(
          strong = true,
          tint = GreenWash,
          contentPadding = PaddingValues(20.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            BrandLogoBadge(size = 58.dp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "AS SERVICES",
                style = MaterialTheme.typography.titleLarge,
                color = GreenInkPrimary,
              )
              Text(
                text = "Areekode",
                style = MaterialTheme.typography.bodySmall,
                color = GreenInkMuted,
              )
            }
          }
          Spacer(modifier = Modifier.height(16.dp))
          PrimaryGreenButton(
            text = "Call Now • $SUPPORT_PHONE_NUMBER",
            icon = Icons.Rounded.Call,
            testTag = "support_call_now_button",
            onClick = { launchDirectDialer(context, SUPPORT_PHONE_NUMBER) },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      item {
        GreenGlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SupportInfoRow(
              icon = Icons.Rounded.LocationOn,
              title = "Areas",
              detail = "Areekode & nearby areas",
            )
            SupportInfoRow(
              icon = Icons.Rounded.Schedule,
              title = "Hours",
              detail = "Daily • 8 AM – 8 PM",
            )
            SupportInfoRow(
              icon = Icons.Rounded.VerifiedUser,
              title = "Account",
              detail = listOf(userName, userEmail).filter { it.isNotBlank() }.joinToString(" • "),
            )
          }
        }
      }

      item {
        GreenGlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
          Text(
            text = "Account",
            style = MaterialTheme.typography.titleMedium,
            color = GreenInkPrimary,
          )
          Spacer(modifier = Modifier.height(6.dp))
          GreenOutlineButton(
            text = "Sign Out",
            icon = Icons.AutoMirrored.Rounded.Logout,
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
private fun SupportInfoRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  detail: String,
) {
  Row(verticalAlignment = Alignment.Top) {
    GlassIconBadge(
      icon = icon,
      tint = GreenPrimary,
      background = GreenSoft,
      borderColor = GreenStroke,
      size = 40.dp,
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.titleSmall, color = GreenInkPrimary)
      Text(text = detail, style = MaterialTheme.typography.bodySmall, color = GreenInkSecondary)
    }
  }
}
