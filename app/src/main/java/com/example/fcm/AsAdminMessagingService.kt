package com.example.fcm

import android.util.Log
import com.example.data.AdminRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AsAdminMessagingService : FirebaseMessagingService() {
  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onNewToken(token: String) {
    super.onNewToken(token)
    Log.i(TAG, "Refreshed FCM token received")
    val user = Firebase.auth.currentUser ?: return
    serviceScope.launch {
      AdminRepository(applicationContext, user.uid).saveFcmToken(token)
    }
  }

  override fun onMessageReceived(remoteMessage: RemoteMessage) {
    super.onMessageReceived(remoteMessage)
    val data = remoteMessage.data
    val customer = data["customerName"].orEmpty().ifBlank { "New customer" }
    val service = data["serviceTitle"].orEmpty().ifBlank { "Repair booking" }
    val slot = data["preferredSlot"].orEmpty()

    val title = remoteMessage.notification?.title
      ?: data["title"]
      ?: "New Booking • $service"
    val body = remoteMessage.notification?.body
      ?: data["body"]
      ?: if (slot.isNotBlank()) "$customer requested $service ($slot)." else "$customer placed a new booking."

    val id = (data["bookingId"] ?: remoteMessage.messageId ?: System.currentTimeMillis().toString()).hashCode()
    BookingNotificationHelper.showNewBookingNotification(
      context = applicationContext,
      notificationId = id,
      title = title,
      body = body,
    )
  }

  companion object {
    private const val TAG = "AsAdminFCM"
  }
}
