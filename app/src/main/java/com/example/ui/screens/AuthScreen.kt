package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.GoogleAuthHelper
import com.example.ui.GoogleAuthResult
import com.example.ui.components.AdminLogoBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.GlassPill
import com.example.ui.components.PrimaryRedButton
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.RoseWash
import com.example.ui.theme.StatusDangerBorder
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(initialError: String? = null) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var visible by remember { mutableStateOf(false) }
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember(initialError) { mutableStateOf(initialError) }

  LaunchedEffect(Unit) {
    visible = true
    if (initialError == null) {
      isLoading = true
      when (val auto = GoogleAuthHelper.attemptAutoSignIn(context)) {
        GoogleAuthResult.Success -> Unit
        GoogleAuthResult.NoSavedCredential, GoogleAuthResult.Cancelled -> Unit
        is GoogleAuthResult.Error -> errorMessage = auto.message
      }
      isLoading = false
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .padding(horizontal = 20.dp, vertical = 16.dp),
    contentAlignment = Alignment.Center,
  ) {
    AnimatedVisibility(
      visible = visible,
      enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 10 },
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Spacer(modifier = Modifier.height(6.dp))

        Box(contentAlignment = Alignment.Center) {
          Box(
            modifier = Modifier
              .size(116.dp)
              .clip(CircleShape)
              .background(CrimsonBright.copy(alpha = 0.08f))
              .border(1.dp, CrimsonPrimary.copy(alpha = 0.16f), CircleShape)
          )
          AdminLogoBadge(size = 86.dp)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = InkPrimary,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.brand_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            textAlign = TextAlign.Center,
          )
        }

        GlassCard(
          strong = true,
          contentPadding = PaddingValues(20.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Admin Sign In",
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )

          if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(RoseWash)
                .border(1.dp, StatusDangerBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = CrimsonPrimary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = errorMessage!!,
                style = MaterialTheme.typography.bodySmall,
                color = CrimsonDeep,
                modifier = Modifier.weight(1f),
              )
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          PrimaryRedButton(
            text = stringResource(R.string.sign_in_google),
            icon = Icons.Rounded.AccountCircle,
            loading = isLoading,
            enabled = !isLoading,
            testTag = "google_sign_in_button",
            onClick = {
              scope.launch {
                errorMessage = null
                isLoading = true
                when (val result = GoogleAuthHelper.signInWithGoogle(context)) {
                  GoogleAuthResult.Success -> Unit
                  GoogleAuthResult.Cancelled -> Unit
                  GoogleAuthResult.NoSavedCredential -> Unit
                  is GoogleAuthResult.Error -> errorMessage = result.message
                }
                isLoading = false
              }
            },
            modifier = Modifier.fillMaxWidth(),
          )
        }

        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }
}

@Composable
private fun FeatureHighlightRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(Color.White.copy(alpha = 0.72f))
      .border(1.dp, CrimsonPrimary.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    GlassIconBadge(icon = icon, size = 38.dp, iconSize = 19.dp)
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = InkPrimary,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = InkMuted,
      )
    }
  }
}
