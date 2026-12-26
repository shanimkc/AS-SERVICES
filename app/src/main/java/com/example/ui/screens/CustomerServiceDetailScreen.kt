package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminService
import com.example.data.ReviewRecord
import com.example.data.ReviewStatus
import com.example.ui.components.GlassPill
import com.example.ui.components.GreenGlassCard
import com.example.ui.components.GreenOutlineButton
import com.example.ui.components.PrimaryGreenButton
import com.example.ui.components.ServiceImage
import com.example.ui.components.StarRatingRow
import com.example.ui.components.launchDirectDialer
import com.example.ui.theme.GreenDeep
import com.example.ui.theme.GreenInkMuted
import com.example.ui.theme.GreenInkPrimary
import com.example.ui.theme.GreenInkSecondary
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.GreenSoft
import com.example.ui.theme.GreenStroke
import com.example.ui.theme.GreenWash
import com.example.ui.theme.StarGold
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun CustomerServiceDetailScreen(
  service: AdminService,
  reviews: List<ReviewRecord>,
  bottomPadding: PaddingValues,
  onBack: () -> Unit,
  onBookNow: () -> Unit,
) {
  val context = LocalContext.current
  BackHandler(onBack = onBack)

  val approvedReviews = remember(reviews, service.id, service.title) {
    reviews.filter {
      it.statusEnum == ReviewStatus.APPROVED &&
        (it.serviceId == service.id || it.serviceTitle.equals(service.title, ignoreCase = true))
    }
  }
  val avgRating = remember(approvedReviews) {
    if (approvedReviews.isNotEmpty()) approvedReviews.map { it.rating }.average().toFloat() else null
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
        bottom = bottomPadding.calculateBottomPadding() + 28.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        val photos = remember(service) { service.galleryPhotos }
        val pagerState = rememberPagerState(pageCount = { photos.size })

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(256.dp)
            .clip(RoundedCornerShape(28.dp))
            .border(1.5.dp, Color.White, RoundedCornerShape(28.dp))
            .testTag("service_photo_slider"),
        ) {
          HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
          ) { page ->
            val photo = photos[page]
            ServiceImage(
              photoPreset = photo.preset,
              photoUri = photo.uri,
              contentDescription = "${service.title} photo ${page + 1}",
              modifier = Modifier.fillMaxSize(),
            )
          }

          IconButton(
            onClick = onBack,
            modifier = Modifier
              .padding(12.dp)
              .size(48.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.88f))
              .align(Alignment.TopStart)
              .testTag("detail_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
              tint = GreenInkPrimary,
            )
          }

          if (photos.size > 1) {
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.58f))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
              Text(
                text = "${pagerState.currentPage + 1} / ${photos.size}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Row(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GlassPill(
              text = service.categoryEnum.label,
              textColor = GreenDeep,
              backgroundColor = Color.White.copy(alpha = 0.92f),
              borderColor = GreenStroke,
            )
            GlassPill(
              text = service.duration,
              icon = Icons.Rounded.Schedule,
              textColor = GreenInkPrimary,
              backgroundColor = Color.White.copy(alpha = 0.92f),
              borderColor = GreenStroke,
            )
          }

          if (photos.size > 1) {
            Row(
              modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
              horizontalArrangement = Arrangement.spacedBy(5.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              repeat(photos.size) { idx ->
                val active = pagerState.currentPage == idx
                val dotW by animateDpAsState(
                  targetValue = if (active) 18.dp else 6.dp,
                  animationSpec = tween(220),
                  label = "svc_dot_w",
                )
                Box(
                  modifier = Modifier
                    .height(6.dp)
                    .width(dotW)
                    .clip(CircleShape)
                    .background(if (active) Color.White else Color.White.copy(alpha = 0.5f)),
                )
              }
            }
          }
        }
      }

      item {
        GreenGlassCard(
          strong = true,
          contentPadding = PaddingValues(18.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = service.title,
            style = MaterialTheme.typography.displaySmall,
            color = GreenInkPrimary,
          )
          if (avgRating != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = StarGold,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = String.format(Locale.US, "%.1f (%d)", avgRating, approvedReviews.size),
              style = MaterialTheme.typography.labelMedium,
              color = GreenInkSecondary,
            )
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = service.details,
          style = MaterialTheme.typography.bodyLarge,
          color = GreenInkSecondary,
        )
      }
    }

      item {
        GreenGlassCard(
          strong = true,
          tint = GreenWash,
          contentPadding = PaddingValues(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          PrimaryGreenButton(
            text = "Call Now • $SUPPORT_PHONE_NUMBER",
            icon = Icons.Rounded.Call,
            testTag = "detail_call_now_button",
            onClick = { launchDirectDialer(context, SUPPORT_PHONE_NUMBER) },
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(modifier = Modifier.height(10.dp))
          GreenOutlineButton(
            text = "Book Now",
            icon = Icons.Rounded.EventAvailable,
            testTag = "detail_book_now_button",
            onClick = onBookNow,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }

      item {
        Text(
          text = "Customer Reviews (${approvedReviews.size})",
          style = MaterialTheme.typography.titleMedium,
          color = GreenInkPrimary,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
      }

      if (approvedReviews.isEmpty()) {
        item {
          GreenGlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
            Text(
              text = "No reviews yet.",
              style = MaterialTheme.typography.bodyMedium,
              color = GreenInkMuted,
            )
          }
        }
      } else {
        items(approvedReviews, key = { it.id }) { review ->
          val dateStr = remember(review.createdAt) {
            review.createdAt?.toDate()?.let {
              SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(it)
            } ?: "Verified"
          }
          GreenGlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = review.customerName,
                style = MaterialTheme.typography.titleSmall,
                color = GreenInkPrimary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = dateStr,
                style = MaterialTheme.typography.labelSmall,
                color = GreenInkMuted,
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            StarRatingRow(rating = review.rating, starSize = 16.dp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = review.comment,
              style = MaterialTheme.typography.bodyMedium,
              color = GreenInkSecondary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ServiceAssuranceRow(text: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.CheckCircle,
      contentDescription = null,
      tint = GreenPrimary,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = GreenInkPrimary,
    )
  }
}
