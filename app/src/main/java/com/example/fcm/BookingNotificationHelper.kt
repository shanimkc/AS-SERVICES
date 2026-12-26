package com.example.fcm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.AdminActivity
import com.example.R

object BookingNotificationHelper {
  const val CHANNEL_ID = "new_bookings"
  const val TOPIC_NEW_BOOKINGS = "new_bookings"
  const val EXTRA_OPEN_BOOKINGS = "extra_open_bookings"
  private const val CHANNEL_NAME = "New Repair Bookings"
  private const val CHANNEL_DESC = "Instant alerts when customers place new repair bookings."
  private const val TAG = "BookingAlerts"

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(NotificationManager::class.java) ?: return
      val existing = manager.getNotificationChannel(CHANNEL_ID)
      if (existing == null) {
        val channel = NotificationChannel(
          CHANNEL_ID,
          CHANNEL_NAME,
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = CHANNEL_DESC
          enableVibration(true)
        }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
  }

  fun showNewBookingNotification(
    context: Context,
    notificationId: Int,
    title: String,
    body: String,
  ) {
    ensureChannel(context)
    if (!hasNotificationPermission(context)) {
      Log.i(TAG, "Notification permission not granted; skipping system alert")
      return
    }

    val intent = Intent(context, AdminActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra(EXTRA_OPEN_BOOKINGS, true)
    }

    val pendingIntent = PendingIntent.getActivity(
      context,
      notificationId,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val largeIcon = runCatching {
      BitmapFactory.decodeResource(context.resources, R.drawable.ic_as_admin_logo)
    }.getOrNull()

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_as_admin_logo)
      .setLargeIcon(largeIcon)
      .setContentTitle(title)
      .setContentText(body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(body))
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setCategory(NotificationCompat.CATEGORY_MESSAGE)
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .build()

    runCatching {
      NotificationManagerCompat.from(context).notify(notificationId, notification)
    }.onFailure { err ->
      Log.w(TAG, "Failed to post booking notification", err)
    }
  }
}
