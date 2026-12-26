package com.example.ui.screens

import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminTab
import com.example.data.DailyTrendPoint
import com.example.data.DashboardMetrics
import com.example.data.ServiceCountStat
import com.example.ui.components.AdminLogoBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.GlassPill
import com.example.ui.components.PrimaryRedButton
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.ChartAmber
import com.example.ui.theme.ChartBlue
import com.example.ui.theme.ChartEmerald
import com.example.ui.theme.ChartGridLine
import com.example.ui.theme.ChartRed
import com.example.ui.theme.ChartRose
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GlassStrokeRose
import com.example.ui.theme.GlassSurfaceStrong
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.RoseWash
import com.example.ui.theme.StarGold
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.StatusProgressBg
import com.example.ui.theme.StatusProgressText
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessText
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
  adminName: String,
  adminEmail: String,
  metrics: DashboardMetrics,
  isLoading: Boolean,
  errorMessage: String?,
  notificationsEnabled: Boolean,
  fcmTokenReady: Boolean,
  bottomPadding: PaddingValues,
  onNavigateTab: (AdminTab) -> Unit,
  onEnableNotifications: () -> Unit,
  onSignOut: () -> Unit,
) {
  var animateCharts by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) { animateCharts = true }

  val chartProgress by animateFloatAsState(
    targetValue = if (animateCharts) 1f else 0f,
    animationSpec = tween(durationMillis = 850, easing = EaseOutCubic),
    label = "dashboard_chart_progress",
  )

  val isEmpty = !isLoading && metrics.totalBookings == 0 && metrics.totalServices == 0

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
        GlassCard(
          strong = true,
          contentPadding = PaddingValues(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AdminLogoBadge(size = 48.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "AS Admin",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = adminEmail.ifBlank { adminName.ifBlank { "Admin" } },
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            GlassPill(
              text = "Live",
              icon = Icons.Rounded.CloudDone,
              textColor = StatusSuccessText,
              backgroundColor = StatusSuccessBg,
              borderColor = StatusSuccessText.copy(alpha = 0.25f),
            )
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(
              onClick = onSignOut,
              modifier = Modifier
                .size(48.dp)
                .testTag("sign_out_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = stringResource(R.string.cd_sign_out),
                tint = CrimsonPrimary,
              )
            }
          }
        }
      }

      item {
        GlassCard(
          strong = true,
          tint = if (notificationsEnabled) StatusSuccessBg.copy(alpha = 0.55f) else RoseWash,
          contentPadding = PaddingValues(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            GlassIconBadge(
              icon = Icons.Rounded.PendingActions,
              tint = if (notificationsEnabled) StatusSuccessText else CrimsonPrimary,
              background = if (notificationsEnabled) StatusSuccessBg else RoseSoft,
              borderColor = if (notificationsEnabled) StatusSuccessText.copy(alpha = 0.25f) else GlassStrokeRose,
              size = 40.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (notificationsEnabled) "Booking Alerts On" else "Booking Alerts Off",
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = if (notificationsEnabled && fcmTokenReady) "Connected" else if (notificationsEnabled) "Listening live" else "Tap to enable",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
              )
            }
            if (!notificationsEnabled) {
              PrimaryRedButton(
                text = "Enable",
                onClick = onEnableNotifications,
                testTag = "enable_notifications_button",
              )
            } else {
              GlassPill(
                text = "FCM On",
                textColor = StatusSuccessText,
                backgroundColor = StatusSuccessBg,
                borderColor = StatusSuccessText.copy(alpha = 0.25f),
              )
            }
          }
        }
      }

      if (!errorMessage.isNullOrBlank()) {
        item {
          GlassCard(
            tint = RoseWash,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = errorMessage,
              style = MaterialTheme.typography.bodyMedium,
              color = CrimsonDeep,
            )
          }
        }
      }

      if (isLoading && isEmpty.not() && metrics.totalBookings == 0 && metrics.totalServices == 0) {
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
      }

      if (isEmpty) {
        item {
          GlassCard(
            strong = true,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "No data yet. Add a service to go live.",
              style = MaterialTheme.typography.bodyMedium,
              color = InkMuted,
            )
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryRedButton(
              text = "Add Service",
              onClick = { onNavigateTab(AdminTab.SERVICES) },
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      item {
        SectionHeaderRow(
          title = "Overview",
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            KpiStatCard(
              title = "Total Bookings",
              value = metrics.totalBookings.toString(),
              subtitle = "${metrics.uniqueCustomers} customers",
              icon = Icons.Rounded.EventNote,
              iconTint = CrimsonPrimary,
              iconBg = RoseSoft,
              modifier = Modifier.weight(1f),
              onClick = { onNavigateTab(AdminTab.BOOKINGS) },
            )
            KpiStatCard(
              title = "Pending Orders",
              value = metrics.pendingBookings.toString(),
              subtitle = "${metrics.inProgressBookings} in progress",
              icon = Icons.Rounded.PendingActions,
              iconTint = StatusPendingText,
              iconBg = StatusPendingBg,
              modifier = Modifier.weight(1f),
              onClick = { onNavigateTab(AdminTab.BOOKINGS) },
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            val pct = (metrics.completionRate * 100f).roundToInt()
            KpiStatCard(
              title = "Completion Rate",
              value = "$pct%",
              subtitle = "${metrics.completedBookings} completed",
              icon = Icons.Rounded.CheckCircle,
              iconTint = StatusSuccessText,
              iconBg = StatusSuccessBg,
              modifier = Modifier.weight(1f),
              onClick = { onNavigateTab(AdminTab.BOOKINGS) },
            )
            val ratingLabel = if (metrics.averageRating > 0f) {
              String.format(Locale.US, "%.1f", metrics.averageRating)
            } else "—"
            KpiStatCard(
              title = "Pending Reviews",
              value = metrics.pendingReviews.toString(),
              subtitle = "$ratingLabel avg rating",
              icon = Icons.Rounded.RateReview,
              iconTint = StatusProgressText,
              iconBg = StatusProgressBg,
              modifier = Modifier.weight(1f),
              onClick = { onNavigateTab(AdminTab.REVIEWS) },
            )
          }
        }
      }

      item {
        GlassCard(
          strong = true,
          contentPadding = PaddingValues(18.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = "Trends (7d)",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
              )
            }
            GlassPill(
              text = "${metrics.dailyTrend.sumOf { it.count }} total",
              icon = Icons.Rounded.AutoGraph,
              textColor = CrimsonDeep,
              backgroundColor = RoseWash,
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
          BookingTrendChart(
            points = metrics.dailyTrend,
            progress = chartProgress,
            modifier = Modifier
              .fillMaxWidth()
              .height(176.dp),
          )
        }
      }

      item {
        GlassCard(
          strong = true,
          contentPadding = PaddingValues(18.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Order Status",
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
          ) {
            StatusDonutChart(
              pending = metrics.pendingBookings,
              inProgress = metrics.inProgressBookings,
              completed = metrics.completedBookings,
              cancelled = metrics.cancelledBookings,
              progress = chartProgress,
              modifier = Modifier.size(136.dp),
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              LegendRow("Pending", metrics.pendingBookings, ChartAmber)
              LegendRow("In Progress", metrics.inProgressBookings, ChartBlue)
              LegendRow("Completed", metrics.completedBookings, ChartEmerald)
              LegendRow("Cancelled", metrics.cancelledBookings, ChartRed)
            }
          }
        }
      }

      item {
        GlassCard(
          strong = true,
          contentPadding = PaddingValues(18.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Customer & Service Stats",
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
              )
              Text(
                text = "Most requested repairs and active catalog",
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
              )
            }
            GlassPill(
              text = "${metrics.activeServices}/${metrics.totalServices} active",
              icon = Icons.Rounded.Build,
              textColor = CrimsonPrimary,
              backgroundColor = RoseSoft,
            )
          }
          Spacer(modifier = Modifier.height(14.dp))
          if (metrics.topServices.isEmpty()) {
            Text(
              text = "No bookings recorded yet. Top service bars will appear automatically once orders arrive.",
              style = MaterialTheme.typography.bodyMedium,
              color = InkMuted,
            )
          } else {
            TopServicesBarChart(
              items = metrics.topServices,
              progress = chartProgress,
            )
          }

          Spacer(modifier = Modifier.height(14.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(RoseWash)
              .border(1.dp, GlassStrokeRose, RoundedCornerShape(16.dp))
              .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            MiniHighlight(
              icon = Icons.Rounded.People,
              label = "Customers",
              value = metrics.uniqueCustomers.toString(),
              tint = CrimsonPrimary,
            )
            MiniHighlight(
              icon = Icons.Rounded.Star,
              label = "Avg Rating",
              value = if (metrics.averageRating > 0f) String.format(Locale.US, "%.1f★", metrics.averageRating) else "—",
              tint = StarGold,
            )
            MiniHighlight(
              icon = Icons.Rounded.CheckCircle,
              label = "Approved",
              value = metrics.approvedReviews.toString(),
              tint = StatusSuccessText,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun KpiStatCard(
  title: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  iconTint: Color,
  iconBg: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  GlassCard(
    strong = true,
    contentPadding = PaddingValues(14.dp),
    onClick = onClick,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GlassIconBadge(
        icon = icon,
        tint = iconTint,
        background = iconBg,
        borderColor = iconTint.copy(alpha = 0.22f),
        size = 38.dp,
        iconSize = 19.dp,
      )
    }
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.displaySmall,
      color = InkPrimary,
      maxLines = 1,
    )
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = InkSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = InkMuted,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun BookingTrendChart(
  points: List<DailyTrendPoint>,
  progress: Float,
  modifier: Modifier = Modifier,
) {
  val safePoints = if (points.isEmpty()) {
    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").map { DailyTrendPoint(it, 0) }
  } else points
  val maxCount = max(2, safePoints.maxOf { it.count })

  Column(modifier = modifier) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f)
        .padding(top = 8.dp, start = 4.dp, end = 4.dp),
    ) {
      val w = size.width
      val h = size.height
      val gridSteps = 3
      for (i in 0..gridSteps) {
        val y = h - (h * i / gridSteps)
        drawLine(
          color = ChartGridLine,
          start = Offset(0f, y),
          end = Offset(w, y),
          strokeWidth = 1.dp.toPx(),
        )
      }

      val count = safePoints.size
      val stepX = if (count > 1) w / (count - 1) else w
      val coords = safePoints.mapIndexed { idx, pt ->
        val x = idx * stepX
        val normalized = (pt.count.toFloat() / maxCount.toFloat()) * progress
        val y = h - (normalized * (h - 16.dp.toPx())) - 4.dp.toPx()
        Offset(x, y)
      }

      val linePath = Path().apply {
        moveTo(coords.first().x, coords.first().y)
        for (i in 0 until coords.lastIndex) {
          val p0 = coords[i]
          val p1 = coords[i + 1]
          val cx = (p0.x + p1.x) / 2f
          cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
        }
      }

      val fillPath = Path().apply {
        addPath(linePath)
        lineTo(coords.last().x, h)
        lineTo(coords.first().x, h)
        close()
      }

      drawPath(
        path = fillPath,
        brush = Brush.verticalGradient(
          colors = listOf(ChartRed.copy(alpha = 0.28f), ChartRose.copy(alpha = 0.02f)),
        ),
      )

      drawPath(
        path = linePath,
        brush = Brush.horizontalGradient(listOf(CrimsonDeep, ChartRed, ChartRose)),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
      )

      coords.forEach { pt ->
        drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = pt)
        drawCircle(color = CrimsonPrimary, radius = 3.5.dp.toPx(), center = pt)
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      safePoints.forEach { pt ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = pt.count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = CrimsonDeep,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = pt.dayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted,
          )
        }
      }
    }
  }
}

@Composable
private fun StatusDonutChart(
  pending: Int,
  inProgress: Int,
  completed: Int,
  cancelled: Int,
  progress: Float,
  modifier: Modifier = Modifier,
) {
  val total = pending + inProgress + completed + cancelled
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokeWidth = 18.dp.toPx()
      val pad = strokeWidth / 2f + 2.dp.toPx()
      val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
      val topLeft = Offset(pad, pad)

      drawArc(
        color = Color(0xFFF3E2E4),
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )

      if (total > 0) {
        val segments = listOf(
          pending to ChartAmber,
          inProgress to ChartBlue,
          completed to ChartEmerald,
          cancelled to ChartRed,
        ).filter { it.first > 0 }

        var start = -90f
        segments.forEach { (value, color) ->
          val sweep = (value.toFloat() / total.toFloat()) * 360f * progress
          drawArc(
            color = color,
            startAngle = start,
            sweepAngle = max(2f, sweep - 3f),
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )
          start += sweep
        }
      }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = total.toString(),
        style = MaterialTheme.typography.headlineMedium,
        color = InkPrimary,
      )
      Text(
        text = "Orders",
        style = MaterialTheme.typography.labelSmall,
        color = InkMuted,
      )
    }
  }
}

@Composable
private fun LegendRow(label: String, count: Int, color: Color) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(10.dp)
          .clip(CircleShape)
          .background(color)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = InkSecondary,
      )
    }
    Text(
      text = count.toString(),
      style = MaterialTheme.typography.titleSmall,
      color = InkPrimary,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun TopServicesBarChart(
  items: List<ServiceCountStat>,
  progress: Float,
) {
  val maxVal = max(1, items.maxOf { it.count })
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    items.forEach { item ->
      val ratio = (item.count.toFloat() / maxVal.toFloat()) * progress
      Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = item.serviceTitle,
            style = MaterialTheme.typography.bodyMedium,
            color = InkPrimary,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "${item.count} orders",
            style = MaterialTheme.typography.labelSmall,
            color = CrimsonPrimary,
            fontWeight = FontWeight.Bold,
          )
        }
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(RoseSoft.copy(alpha = 0.7f)),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth(ratio.coerceIn(0.04f, 1f))
              .height(10.dp)
              .clip(RoundedCornerShape(50))
              .background(
                Brush.horizontalGradient(listOf(CrimsonDeep, CrimsonBright, ChartRose))
              ),
          )
        }
      }
    }
  }
}

@Composable
private fun MiniHighlight(
  icon: ImageVector,
  label: String,
  value: String,
  tint: Color,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        color = InkPrimary,
        fontWeight = FontWeight.Bold,
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = InkMuted,
    )
  }
}
