package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.SupportAgent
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AdminService
import com.example.data.CustomerTab
import com.example.data.UiState
import com.example.ui.AdminViewModel
import com.example.ui.components.BrandLogoBadge
import com.example.ui.theme.GlassStrokeBright
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.GreenInkMuted
import com.example.ui.theme.GreenInkPrimary
import com.example.ui.theme.GreenPrimary
import com.example.ui.theme.GreenStroke

@Composable
fun CustomerShell(
  viewModel: AdminViewModel,
  userName: String,
  userEmail: String,
  onSignOut: () -> Unit,
) {
  val currentTab by viewModel.customerTab.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.customerCategory.collectAsStateWithLifecycle()
  val servicesState by viewModel.servicesState.collectAsStateWithLifecycle()
  val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
  val reviewsState by viewModel.reviewsState.collectAsStateWithLifecycle()
  val bannersState by viewModel.bannersState.collectAsStateWithLifecycle()
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

  var detailService by remember { mutableStateOf<AdminService?>(null) }
  var bookingService by remember { mutableStateOf<AdminService?>(null) }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(viewModel) {
    viewModel.messages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  BackHandler(enabled = detailService == null && currentTab != CustomerTab.SERVICES) {
    viewModel.selectCustomerTab(CustomerTab.SERVICES)
  }

  val services = (servicesState as? UiState.Success)?.data.orEmpty()
  val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
  val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()
  val banners = (bannersState as? UiState.Success)?.data.orEmpty()

  val syncedDetail = detailService?.let { selected ->
    services.firstOrNull { it.id == selected.id } ?: selected
  }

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
              .shadow(12.dp, RoundedCornerShape(18.dp), ambientColor = GreenPrimary.copy(alpha = 0.25f))
              .clip(RoundedCornerShape(18.dp))
              .background(GreenInkPrimary)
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
          CustomerNavigationRail(
            currentTab = currentTab,
            onSelectTab = {
              detailService = null
              viewModel.selectCustomerTab(it)
            },
          )
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          val bottomPadding = PaddingValues(bottom = if (useRail) 16.dp else 92.dp)

          if (syncedDetail != null) {
            CustomerServiceDetailScreen(
              service = syncedDetail,
              reviews = reviews,
              bottomPadding = bottomPadding,
              onBack = { detailService = null },
              onBookNow = { bookingService = syncedDetail },
            )
          } else {
            Crossfade(
              targetState = currentTab,
              animationSpec = tween(220),
              label = "customer_tab_crossfade",
            ) { tab ->
              when (tab) {
                CustomerTab.SERVICES -> CustomerServicesScreen(
                  services = services,
                  banners = banners,
                  reviews = reviews,
                  selectedCategory = selectedCategory,
                  isLoading = servicesState is UiState.Loading,
                  errorMessage = (servicesState as? UiState.Error)?.message,
                  bottomPadding = bottomPadding,
                  onSelectCategory = viewModel::setCustomerCategory,
                  onServiceClick = { detailService = it },
                )

                CustomerTab.HISTORY -> CustomerHistoryScreen(
                  bookings = bookings,
                  isLoading = bookingsState is UiState.Loading,
                  isBusy = isBusy,
                  bottomPadding = bottomPadding,
                  onSubmitReview = viewModel::createReview,
                )

                CustomerTab.SUPPORT -> CustomerSupportScreen(
                  userName = userName,
                  userEmail = userEmail,
                  bottomPadding = bottomPadding,
                  onSignOut = onSignOut,
                )
              }
            }
          }

          if (!useRail && syncedDetail == null) {
            CustomerFloatingBottomBar(
              currentTab = currentTab,
              onSelectTab = viewModel::selectCustomerTab,
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            )
          }
        }
      }
    }
  }

  bookingService?.let { target ->
    CustomerBookingSheet(
      service = target,
      defaultName = userName,
      isBusy = isBusy,
      onDismiss = { bookingService = null },
      onSubmitBooking = { name, phone, address, slot, note ->
        viewModel.createBooking(
          customerName = name,
          customerPhone = phone,
          address = address,
          serviceId = target.id,
          serviceTitle = target.title,
          preferredSlot = slot,
          issueNote = note,
          onDone = {
            bookingService = null
            detailService = null
            viewModel.selectCustomerTab(CustomerTab.HISTORY)
          },
        )
      },
    )
  }
}

private fun customerTabIcons(tab: CustomerTab): Pair<ImageVector, ImageVector> = when (tab) {
  CustomerTab.SERVICES -> Icons.Rounded.Build to Icons.Outlined.Build
  CustomerTab.HISTORY -> Icons.Rounded.EventNote to Icons.Outlined.EventNote
  CustomerTab.SUPPORT -> Icons.Rounded.SupportAgent to Icons.Outlined.SupportAgent
}

@Composable
private fun CustomerFloatingBottomBar(
  currentTab: CustomerTab,
  onSelectTab: (CustomerTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(28.dp)
  Row(
    modifier = modifier
      .fillMaxWidth()
      .shadow(
        elevation = 16.dp,
        shape = shape,
        ambientColor = GreenPrimary.copy(alpha = 0.18f),
        spotColor = GreenPrimary.copy(alpha = 0.16f),
      )
      .clip(shape)
      .background(Brush.verticalGradient(listOf(GlassSurfaceStrong, Color(0xECF2FFF6))))
      .border(1.dp, Brush.linearGradient(listOf(GlassStrokeBright, GreenStroke)), shape)
      .padding(horizontal = 6.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CustomerTab.entries.forEach { tab ->
      val selected = currentTab == tab
      val (filled, outlined) = customerTabIcons(tab)
      val bg by animateColorAsState(
        targetValue = if (selected) GreenPrimary else Color.Transparent,
        animationSpec = tween(200),
        label = "cust_nav_bg",
      )
      val fg by animateColorAsState(
        targetValue = if (selected) Color.White else GreenInkMuted,
        animationSpec = tween(200),
        label = "cust_nav_fg",
      )

      Box(
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 52.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(bg)
          .clickable { onSelectTab(tab) }
          .testTag("customer_nav_${tab.name.lowercase()}")
          .padding(horizontal = 8.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            imageVector = if (selected) filled else outlined,
            contentDescription = tab.label,
            tint = fg,
            modifier = Modifier.size(21.dp),
          )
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
private fun CustomerNavigationRail(
  currentTab: CustomerTab,
  onSelectTab: (CustomerTab) -> Unit,
) {
  Column(
    modifier = Modifier
      .width(104.dp)
      .fillMaxHeight()
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
      .shadow(14.dp, RoundedCornerShape(28.dp), ambientColor = GreenPrimary.copy(alpha = 0.16f))
      .clip(RoundedCornerShape(28.dp))
      .background(Brush.verticalGradient(listOf(GlassSurfaceStrong, Color(0xECF2FFF6))))
      .border(1.dp, Brush.linearGradient(listOf(GlassStrokeBright, GreenStroke)), RoundedCornerShape(28.dp))
      .padding(vertical = 18.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    BrandLogoBadge(size = 46.dp)
    Spacer(modifier = Modifier.height(10.dp))
    CustomerTab.entries.forEach { tab ->
      val selected = currentTab == tab
      val (filled, outlined) = customerTabIcons(tab)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 56.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(if (selected) GreenPrimary else Color.Transparent)
          .clickable { onSelectTab(tab) }
          .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Icon(
          imageVector = if (selected) filled else outlined,
          contentDescription = tab.label,
          tint = if (selected) Color.White else GreenInkMuted,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = tab.label,
          style = MaterialTheme.typography.labelSmall,
          color = if (selected) Color.White else GreenInkMuted,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
