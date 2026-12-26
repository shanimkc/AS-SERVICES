package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdminService
import com.example.data.BannerRecord
import com.example.data.ReviewRecord
import com.example.data.ReviewStatus
import com.example.data.ServiceCategory
import com.example.ui.components.BrandLogoBadge
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.GlassPill
import com.example.ui.components.GreenFilterChip
import com.example.ui.components.GreenGlassCard
import com.example.ui.components.GreenOutlineButton
import com.example.ui.components.PrimaryGreenButton
import com.example.ui.components.ServiceImage
import com.example.ui.components.launchDirectDialer
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.GreenDeep
import com.example.ui.theme.GreenInkMuted
import com.example.ui.theme.GreenInkPrimary
import com.example.ui.theme.GreenInkSecondary
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.GreenSoft
import com.example.ui.theme.GreenStroke
import com.example.ui.theme.GreenWash
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay
import java.util.Locale

const val SUPPORT_PHONE_NUMBER = "9746800519"

@Composable
fun CustomerServicesScreen(
  services: List<AdminService>,
  banners: List<BannerRecord>,
  reviews: List<ReviewRecord>,
  selectedCategory: ServiceCategory?,
  isLoading: Boolean,
  errorMessage: String?,
  bottomPadding: PaddingValues,
  onSelectCategory: (ServiceCategory?) -> Unit,
  onServiceClick: (AdminService) -> Unit,
) {
  val context = LocalContext.current
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { visible = true }

  val activeBanners = remember(banners) { banners.filter { it.active } }
  val activeServices = remember(services) { services.filter { it.active } }
  val filtered = remember(activeServices, selectedCategory) {
    if (selectedCategory == null) activeServices
    else activeServices.filter { it.categoryEnum == selectedCategory }
  }

  val approvedReviewsByService = remember(reviews) {
    reviews
      .filter { it.statusEnum == ReviewStatus.APPROVED }
      .groupBy { it.serviceId ?: it.serviceTitle.lowercase() }
  }

  fun handleBannerClick(banner: BannerRecord) {
    val link = banner.targetLink?.trim().orEmpty()
    if (link.isEmpty()) return
    when {
      link.startsWith("service:") -> {
        val id = link.removePrefix("service:").trim()
        services.firstOrNull { it.id == id }?.let(onServiceClick)
      }
      link.startsWith("tel:") -> {
        launchDirectDialer(context, link.removePrefix("tel:"))
      }
      link.startsWith("https://") || link.startsWith("http://") -> {
        runCatching {
          context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
        }.onFailure {
          Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
        }
      }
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
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        GreenGlassCard(
          strong = true,
          contentPadding = PaddingValues(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            BrandLogoBadge(size = 48.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "AS SERVICES",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = GreenInkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Areekode",
                style = MaterialTheme.typography.bodySmall,
                color = GreenInkMuted,
                maxLines = 1,
              )
            }
            GlassPill(
              text = "Live",
              icon = Icons.Rounded.Verified,
              textColor = GreenDeep,
              backgroundColor = GreenSoft,
              borderColor = GreenStroke,
            )
          }
        }
      }

      if (activeBanners.isNotEmpty()) {
        item {
          AutoSlidingBannerCarousel(
            banners = activeBanners,
            onBannerClick = ::handleBannerClick,
          )
        }
      } else {
        item {
          GreenGlassCard(
            strong = true,
            tint = GreenWash,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Fast Repair Service",
              style = MaterialTheme.typography.headlineSmall,
              color = GreenInkPrimary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryGreenButton(
              text = "Call $SUPPORT_PHONE_NUMBER",
              icon = Icons.Rounded.Call,
              testTag = "home_call_now_button",
              onClick = { launchDirectDialer(context, SUPPORT_PHONE_NUMBER) },
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            GreenFilterChip(
              label = "All",
              selected = selectedCategory == null,
              onClick = { onSelectCategory(null) },
              testTag = "customer_cat_all",
            )
          }
          items(ServiceCategory.entries) { cat ->
            GreenFilterChip(
              label = cat.label,
              selected = selectedCategory == cat,
              onClick = { onSelectCategory(cat) },
              testTag = "customer_cat_${cat.wire.lowercase()}",
            )
          }
        }
      }

      if (!errorMessage.isNullOrBlank()) {
        item {
          GreenGlassCard(tint = RoseSoft, modifier = Modifier.fillMaxWidth()) {
            Text(text = errorMessage, style = MaterialTheme.typography.bodyMedium, color = CrimsonDeep)
          }
        }
      }

      if (isLoading && activeServices.isEmpty()) {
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
      } else if (filtered.isEmpty()) {
        item {
          GreenGlassCard(strong = true, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              GlassIconBadge(
                icon = Icons.Rounded.Build,
                tint = GreenPrimary,
                background = GreenSoft,
                borderColor = GreenStroke,
                size = 48.dp,
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = if (activeServices.isEmpty()) "No services yet" else "No matches",
                style = MaterialTheme.typography.titleMedium,
                color = GreenInkPrimary,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Call $SUPPORT_PHONE_NUMBER anytime.",
                style = MaterialTheme.typography.bodySmall,
                color = GreenInkMuted,
              )
            }
          }
        }
      } else {
        items(filtered, key = { it.id }) { service ->
          val svcReviews = approvedReviewsByService[service.id]
            ?: approvedReviewsByService[service.title.lowercase()].orEmpty()
          val avgRating = if (svcReviews.isNotEmpty()) {
            svcReviews.map { it.rating }.average().toFloat()
          } else null

          AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(380)) + slideInVertically(tween(380)) { it / 6 },
          ) {
            CustomerServiceCard(
              service = service,
              averageRating = avgRating,
              reviewCount = svcReviews.size,
              onClick = { onServiceClick(service) },
              onCallNow = { launchDirectDialer(context, SUPPORT_PHONE_NUMBER) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AutoSlidingBannerCarousel(
  banners: List<BannerRecord>,
  onBannerClick: (BannerRecord) -> Unit,
) {
  val pagerState = rememberPagerState(pageCount = { banners.size })
  val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

  LaunchedEffect(banners.size, isDragged) {
    if (banners.size > 1 && !isDragged) {
      while (true) {
        delay(4000L)
        val next = (pagerState.currentPage + 1) % banners.size
        pagerState.animateScrollToPage(next, animationSpec = tween(550))
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("banner_carousel"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    HorizontalPager(
      state = pagerState,
      contentPadding = PaddingValues(horizontal = 0.dp),
      pageSpacing = 12.dp,
      modifier = Modifier
        .fillMaxWidth()
        .height(176.dp),
    ) { page ->
      val banner = banners[page]
      val hasLink = !banner.targetLink.isNullOrBlank()

      Box(
        modifier = Modifier
          .fillMaxSize()
          .clip(RoundedCornerShape(24.dp))
          .border(1.5.dp, Color.White, RoundedCornerShape(24.dp))
          .clickable(enabled = hasLink) { onBannerClick(banner) }
          .testTag("banner_slide_${banner.id}"),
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
                colors = listOf(Color.Black.copy(alpha = 0.08f), GreenDeep.copy(alpha = 0.82f))
              )
            )
        )
        if (hasLink) {
          Row(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(12.dp)
              .clip(RoundedCornerShape(50))
              .background(Color.White.copy(alpha = 0.90f))
              .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = if (banner.targetLink!!.startsWith("tel:")) Icons.Rounded.Call else Icons.AutoMirrored.Rounded.OpenInNew,
              contentDescription = null,
              tint = GreenPrimary,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = if (banner.targetLink.startsWith("tel:")) "Call" else "Open",
              style = MaterialTheme.typography.labelSmall,
              color = GreenDeep,
              fontWeight = FontWeight.Bold,
            )
          }
        }
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(16.dp),
        ) {
          Text(
            text = banner.title,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (!banner.subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = banner.subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.92f),
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    if (banners.size > 1) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        repeat(banners.size) { idx ->
          val active = pagerState.currentPage == idx
          val width by animateDpAsState(
            targetValue = if (active) 22.dp else 7.dp,
            animationSpec = tween(250),
            label = "banner_dot_width",
          )
          Box(
            modifier = Modifier
              .height(7.dp)
              .width(width)
              .clip(CircleShape)
              .background(if (active) GreenPrimary else GreenStroke),
          )
        }
      }
    }
  }
}

@Composable
private fun CustomerServiceCard(
  service: AdminService,
  averageRating: Float?,
  reviewCount: Int,
  onClick: () -> Unit,
  onCallNow: () -> Unit,
) {
  val leadPhoto = remember(service) { service.galleryPhotos.first() }
  val photoCount = service.galleryPhotos.size

  GreenGlassCard(
    strong = true,
    contentPadding = PaddingValues(14.dp),
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("customer_service_card_${service.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(modifier = Modifier.size(92.dp)) {
        ServiceImage(
          photoPreset = leadPhoto.preset,
          photoUri = leadPhoto.uri,
          contentDescription = service.title,
          modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(18.dp))
            .border(1.5.dp, Color.White, RoundedCornerShape(18.dp)),
        )
        if (photoCount > 1) {
          Box(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(4.dp)
              .clip(RoundedCornerShape(50))
              .background(Color.Black.copy(alpha = 0.65f))
              .padding(horizontal = 6.dp, vertical = 2.dp),
          ) {
            Text(
              text = "+${photoCount - 1}",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GlassPill(
            text = service.categoryEnum.label,
            textColor = GreenDeep,
            backgroundColor = GreenSoft,
            borderColor = GreenStroke,
          )
          GlassPill(
            text = service.duration,
            icon = Icons.Rounded.Schedule,
            textColor = GreenInkSecondary,
            backgroundColor = Color.White,
            borderColor = GreenStroke,
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = service.title,
          style = MaterialTheme.typography.titleMedium,
          color = GreenInkPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = service.details,
          style = MaterialTheme.typography.bodySmall,
          color = GreenInkMuted,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        if (averageRating != null) {
          Spacer(modifier = Modifier.height(6.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = StarGold,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = String.format(Locale.US, "%.1f (%d)", averageRating, reviewCount),
              style = MaterialTheme.typography.labelSmall,
              color = GreenInkSecondary,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      GreenOutlineButton(
        text = "Call Now",
        icon = Icons.Rounded.Call,
        onClick = onCallNow,
        modifier = Modifier.weight(1f),
      )
      PrimaryGreenButton(
        text = "Book Now",
        onClick = onClick,
        modifier = Modifier.weight(1f),
      )
    }
  }
}
