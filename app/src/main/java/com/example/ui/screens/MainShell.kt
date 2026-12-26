package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AdminTab
import com.example.data.BookingStatus
import com.example.data.UiState
import com.example.fcm.BookingNotificationHelper
import com.example.ui.AdminViewModel
import com.example.ui.components.AdminLogoBadge
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GlassStrokeBright
import com.example.ui.theme.GlassStrokeRose
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.RoseSoft
import com.google.firebase.messaging.FirebaseMessaging

@Composable
fun MainShell(
  viewModel: AdminViewModel,
  adminName: String,
  adminEmail: String,
  openBookingsOnLaunch: Boolean = false,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val servicesState by viewModel.servicesState.collectAsStateWithLifecycle()
  val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
  val reviewsState by viewModel.reviewsState.collectAsStateWithLifecycle()
  val bannersState by viewModel.bannersState.collectAsStateWithLifecycle()
  val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
  val bookingSearch by viewModel.bookingSearch.collectAsStateWithLifecycle()
  val bookingFilter by viewModel.bookingFilter.collectAsStateWithLifecycle()
  val reviewFilter by viewModel.reviewFilter.collectAsStateWithLifecycle()
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
  val fcmTokenReady by viewModel.fcmTokenReady.collectAsStateWithLifecycle()

  var notificationsEnabled by remember {
    mutableStateOf(BookingNotificationHelper.hasNotificationPermission(context))
  }
  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    notificationsEnabled = granted || BookingNotificationHelper.hasNotificationPermission(context)
  }

  // Ensure channel exists, register FCM token & subscribe to new_bookings topic
  LaunchedEffect(viewModel) {
    BookingNotificationHelper.ensureChannel(context)
    runCatching {
      val fcm = FirebaseMessaging.getInstance()
      fcm.token.addOnSuccessListener { token ->
        if (!token.isNullOrBlank()) viewModel.registerFcmToken(token)
      }.addOnFailureListener { err ->
        Log.w("AsAdminFCM", "Unable to fetch FCM token", err)
      }
      fcm.subscribeToTopic(BookingNotificationHelper.TOPIC_NEW_BOOKINGS)
        .addOnFailureListener { err ->
          Log.w("AsAdminFCM", "Topic subscription skipped", err)
        }
    }
    if (openBookingsOnLaunch) {
      viewModel.selectTab(AdminTab.BOOKINGS)
    }
  }

  val services = (servicesState as? UiState.Success)?.data.orEmpty()
  val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
  val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()
  val banners = (bannersState as? UiState.Success)?.data.orEmpty()

  // Instant notification when a new PENDING booking arrives in the live Firestore stream
  var seenBookingIds by remember { mutableStateOf<Set<String>?>(null) }
  LaunchedEffect(bookingsState) {
    val loaded = (bookingsState as? UiState.Success)?.data ?: return@LaunchedEffect
    val currentIds = loaded.map { it.id }.toSet()
    val previous = seenBookingIds
    if (previous == null) {
      seenBookingIds = currentIds
    } else {
      val newlyAdded = loaded.filter { it.id !in previous && it.statusEnum == BookingStatus.PENDING }
      newlyAdded.forEach { booking ->
        BookingNotificationHelper.showNewBookingNotification(
          context = context,
          notificationId = booking.id.hashCode(),
          title = "New Booking • ${booking.serviceTitle}",
          body = "${booking.customerName} (${booking.customerPhone}) • ${booking.preferredSlot}",
        )
      }
      seenBookingIds = previous + currentIds
    }
  }

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(viewModel) {
    viewModel.messages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  BackHandler(enabled = currentTab != AdminTab.DASHBOARD) {
    viewModel.selectTab(AdminTab.DASHBOARD)
  }

  val combinedError = listOfNotNull(
    (servicesState as? UiState.Error)?.message,
    (bookingsState as? UiState.Error)?.message,
    (reviewsState as? UiState.Error)?.message,
    (bannersState as? UiState.Error)?.message,
  ).firstOrNull()

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 840.dp

    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      snackbarHost = {
        SnackbarHost(
          hostState = snackbarHostState,
          modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = if (useRail) 12.dp else 86.dp, start = 16.dp, end = 16.dp),
        ) { data ->
          Box(
            modifier = Modifier
              .shadow(12.dp, RoundedCornerShape(18.dp), ambientColor = CrimsonPrimary.copy(alpha = 0.25f))
              .clip(RoundedCornerShape(18.dp))
              .background(InkPrimary)
              .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
              .padding(horizontal = 16.dp, vertical = 12.dp),
          ) {
            Text(
              text = data.visuals.message,
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White,
            )
          }
        }
      },
    ) { _ ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.statusBars),
      ) {
        if (useRail) {
          GlassNavigationRail(
            currentTab = currentTab,
            pendingBookings = metrics.pendingBookings,
            pendingReviews = metrics.pendingReviews,
            onSelectTab = viewModel::selectTab,
          )
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          val bottomPadding = PaddingValues(bottom = if (useRail) 16.dp else 92.dp)

          Crossfade(
            targetState = currentTab,
            animationSpec = tween(220),
            label = "admin_tab_crossfade",
          ) { tab ->
            when (tab) {
              AdminTab.DASHBOARD -> DashboardScreen(
                adminName = adminName,
                adminEmail = adminEmail,
                metrics = metrics,
                isLoading = bookingsState is UiState.Loading || servicesState is UiState.Loading,
                errorMessage = combinedError,
                notificationsEnabled = notificationsEnabled,
                fcmTokenReady = fcmTokenReady,
                bottomPadding = bottomPadding,
                onNavigateTab = viewModel::selectTab,
                onEnableNotifications = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                },
                onSignOut = onSignOut,
              )

              AdminTab.BOOKINGS -> BookingsAdminScreen(
                bookings = bookings,
                services = services,
                searchQuery = bookingSearch,
                selectedStatus = bookingFilter,
                isBusy = isBusy,
                isLoading = bookingsState is UiState.Loading,
                errorMessage = (bookingsState as? UiState.Error)?.message,
                bottomPadding = bottomPadding,
                onSearchChange = viewModel::updateBookingSearch,
                onSelectStatus = viewModel::setBookingFilter,
                onCreateBooking = viewModel::createBooking,
                onUpdateStatus = viewModel::updateBookingStatus,
                onDeleteBooking = viewModel::deleteBooking,
              )

              AdminTab.SERVICES -> ServicesAdminScreen(
                services = services,
                isBusy = isBusy,
                isLoading = servicesState is UiState.Loading,
                errorMessage = (servicesState as? UiState.Error)?.message,
                bottomPadding = bottomPadding,
                onSaveService = viewModel::saveService,
                onToggleActive = viewModel::toggleServiceActive,
                onDeleteService = viewModel::deleteService,
              )

              AdminTab.BANNERS -> BannersAdminScreen(
                banners = banners,
                services = services,
                isBusy = isBusy,
                isLoading = bannersState is UiState.Loading,
                errorMessage = (bannersState as? UiState.Error)?.message,
                bottomPadding = bottomPadding,
                onSaveBanner = viewModel::saveBanner,
                onToggleActive = viewModel::toggleBannerActive,
                onMoveBanner = { from, to -> viewModel.moveBanner(banners, from, to) },
                onDeleteBanner = viewModel::deleteBanner,
              )

              AdminTab.REVIEWS -> ReviewsModerationScreen(
                reviews = reviews,
                services = services,
                selectedStatus = reviewFilter,
                isBusy = isBusy,
                isLoading = reviewsState is UiState.Loading,
                errorMessage = (reviewsState as? UiState.Error)?.message,
                bottomPadding = bottomPadding,
                onSelectStatus = viewModel::setReviewFilter,
                onCreateReview = viewModel::createReview,
                onUpdateStatus = viewModel::updateReviewStatus,
                onDeleteReview = viewModel::deleteReview,
              )
            }
          }

          if (!useRail) {
            FloatingGlassBottomBar(
              currentTab = currentTab,
              pendingBookings = metrics.pendingBookings,
              pendingReviews = metrics.pendingReviews,
              onSelectTab = viewModel::selectTab,
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 10.dp, vertical = 10.dp),
            )
          }
        }
      }
    }
  }
}

private fun tabIcons(tab: AdminTab): Pair<ImageVector, ImageVector> = when (tab) {
  AdminTab.DASHBOARD -> Icons.Rounded.Dashboard to Icons.Outlined.Dashboard
  AdminTab.BOOKINGS -> Icons.Rounded.EventNote to Icons.Outlined.EventNote
  AdminTab.SERVICES -> Icons.Rounded.Build to Icons.Outlined.Build
  AdminTab.BANNERS -> Icons.Rounded.ViewCarousel to Icons.Outlined.ViewCarousel
  AdminTab.REVIEWS -> Icons.Rounded.RateReview to Icons.Outlined.RateReview
}

@Composable
private fun FloatingGlassBottomBar(
  currentTab: AdminTab,
  pendingBookings: Int,
  pendingReviews: Int,
  onSelectTab: (AdminTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(28.dp)
  Row(
    modifier = modifier
      .fillMaxWidth()
      .shadow(
        elevation = 16.dp,
        shape = shape,
        ambientColor = CrimsonPrimary.copy(alpha = 0.18f),
        spotColor = CrimsonPrimary.copy(alpha = 0.16f),
      )
      .clip(shape)
      .background(Brush.verticalGradient(listOf(GlassSurfaceStrong, Color(0xECFFF4F5))))
      .border(1.dp, Brush.linearGradient(listOf(GlassStrokeBright, GlassStrokeRose)), shape)
      .padding(horizontal = 4.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    AdminTab.entries.forEach { tab ->
      val selected = currentTab == tab
      val (filled, outlined) = tabIcons(tab)
      val badge = when (tab) {
        AdminTab.BOOKINGS -> pendingBookings
        AdminTab.REVIEWS -> pendingReviews
        else -> 0
      }

      val bg by animateColorAsState(
        targetValue = if (selected) CrimsonPrimary else Color.Transparent,
        animationSpec = tween(200),
        label = "nav_item_bg",
      )
      val fg by animateColorAsState(
        targetValue = if (selected) Color.White else InkMuted,
        animationSpec = tween(200),
        label = "nav_item_fg",
      )

      Box(
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 52.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(bg)
          .clickable { onSelectTab(tab) }
          .testTag("nav_tab_${tab.name.lowercase()}")
          .padding(horizontal = 2.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(contentAlignment = Alignment.TopEnd) {
            Icon(
              imageVector = if (selected) filled else outlined,
              contentDescription = tab.label,
              tint = fg,
              modifier = Modifier.size(20.dp),
            )
            if (badge > 0 && !selected) {
              Box(
                modifier = Modifier
                  .size(15.dp)
                  .clip(CircleShape)
                  .background(CrimsonPrimary)
                  .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = if (badge > 9) "9+" else badge.toString(),
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun GlassNavigationRail(
  currentTab: AdminTab,
  pendingBookings: Int,
  pendingReviews: Int,
  onSelectTab: (AdminTab) -> Unit,
) {
  Column(
    modifier = Modifier
      .width(104.dp)
      .fillMaxHeight()
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
      .shadow(14.dp, RoundedCornerShape(28.dp), ambientColor = CrimsonPrimary.copy(alpha = 0.16f))
      .clip(RoundedCornerShape(28.dp))
      .background(Brush.verticalGradient(listOf(GlassSurfaceStrong, Color(0xECFFF4F5))))
      .border(1.dp, Brush.linearGradient(listOf(GlassStrokeBright, GlassStrokeRose)), RoundedCornerShape(28.dp))
      .padding(vertical = 18.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    AdminLogoBadge(size = 46.dp)
    Spacer(modifier = Modifier.height(8.dp))
    AdminTab.entries.forEach { tab ->
      val selected = currentTab == tab
      val (filled, outlined) = tabIcons(tab)
      val badge = when (tab) {
        AdminTab.BOOKINGS -> pendingBookings
        AdminTab.REVIEWS -> pendingReviews
        else -> 0
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 54.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(if (selected) CrimsonPrimary else if (badge > 0) RoseSoft else Color.Transparent)
          .clickable { onSelectTab(tab) }
          .testTag("rail_tab_${tab.name.lowercase()}")
          .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Icon(
          imageVector = if (selected) filled else outlined,
          contentDescription = tab.label,
          tint = if (selected) Color.White else if (badge > 0) CrimsonDeep else InkMuted,
          modifier = Modifier.size(21.dp),
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = if (badge > 0 && !selected) "${tab.label} ($badge)" else tab.label,
          style = MaterialTheme.typography.labelSmall,
          color = if (selected) Color.White else CrimsonDeep.takeIf { badge > 0 } ?: InkMuted,
          fontWeight = if (selected || badge > 0) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
