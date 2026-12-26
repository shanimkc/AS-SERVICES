package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ServiceCategory(val wire: String, val label: String) {
  GAS("GAS", "Gas"),
  COOKERS("COOKERS", "Cookers"),
  APPLIANCES("APPLIANCES", "Appliances"),
  SAFETY("SAFETY", "Safety");

  companion object {
    fun fromWire(value: String?): ServiceCategory =
      entries.firstOrNull { it.wire.equals(value, ignoreCase = true) } ?: GAS
  }
}

enum class BookingStatus(val wire: String, val label: String) {
  PENDING("PENDING", "Pending"),
  IN_PROGRESS("IN_PROGRESS", "In Progress"),
  COMPLETED("COMPLETED", "Completed"),
  CANCELLED("CANCELLED", "Cancelled");

  companion object {
    fun fromWire(value: String?): BookingStatus =
      entries.firstOrNull { it.wire.equals(value, ignoreCase = true) } ?: PENDING
  }
}

enum class ReviewStatus(val wire: String, val label: String) {
  PENDING("PENDING", "Pending"),
  APPROVED("APPROVED", "Approved"),
  REJECTED("REJECTED", "Rejected");

  companion object {
    fun fromWire(value: String?): ReviewStatus =
      entries.firstOrNull { it.wire.equals(value, ignoreCase = true) } ?: PENDING
  }
}

enum class PhotoPreset(val wire: String, val label: String) {
  GAS_STOVE("gas_stove", "Gas Stove"),
  PRESSURE_COOKER("pressure_cooker", "Cooker"),
  CHIMNEY_HOB("chimney_hob", "Hob & Chimney"),
  APPLIANCE("appliance", "Appliance"),
  CUSTOM("custom", "Uploaded");

  companion object {
    val selectable: List<PhotoPreset> = listOf(GAS_STOVE, PRESSURE_COOKER, CHIMNEY_HOB, APPLIANCE)

    fun fromWire(value: String?): PhotoPreset =
      entries.firstOrNull { it.wire.equals(value, ignoreCase = true) } ?: GAS_STOVE
  }
}

enum class AdminTab(val label: String) {
  DASHBOARD("Dashboard"),
  BOOKINGS("Bookings"),
  SERVICES("Services"),
  BANNERS("Banners"),
  REVIEWS("Reviews"),
}

enum class CustomerTab(val label: String) {
  SERVICES("Services"),
  HISTORY("Bookings"),
  SUPPORT("Support"),
}

data class ServicePhotoItem(
  val preset: String,
  val uri: String?,
)

@Keep
@IgnoreExtraProperties
data class AdminService(
  @DocumentId val id: String = "",
  val ownerUid: String = "",
  val title: String = "",
  val category: String = ServiceCategory.GAS.wire,
  val duration: String = "45 mins",
  val details: String = "",
  val photoPreset: String = PhotoPreset.GAS_STOVE.wire,
  val photoUri: String? = null,
  val photoUris: List<String> = emptyList(),
  val photoPresets: List<String> = emptyList(),
  val active: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val categoryEnum: ServiceCategory get() = ServiceCategory.fromWire(category)
  val presetEnum: PhotoPreset get() = PhotoPreset.fromWire(photoPreset)

  val galleryPhotos: List<ServicePhotoItem>
    get() {
      val items = mutableListOf<ServicePhotoItem>()
      photoUris.filter { it.isNotBlank() }.forEach { path ->
        items.add(ServicePhotoItem(preset = PhotoPreset.CUSTOM.wire, uri = path))
      }
      if (items.isEmpty() && !photoUri.isNullOrBlank()) {
        items.add(ServicePhotoItem(preset = PhotoPreset.CUSTOM.wire, uri = photoUri))
      }
      photoPresets.filter { it.isNotBlank() && it != PhotoPreset.CUSTOM.wire }.forEach { p ->
        items.add(ServicePhotoItem(preset = p, uri = null))
      }
      if (items.isEmpty()) {
        items.add(ServicePhotoItem(preset = photoPreset, uri = photoUri))
      }
      return items.take(6)
    }
}

@Keep
@IgnoreExtraProperties
data class BannerRecord(
  @DocumentId val id: String = "",
  val ownerUid: String = "",
  val title: String = "",
  val subtitle: String? = null,
  val imagePreset: String = PhotoPreset.GAS_STOVE.wire,
  val imageUri: String? = null,
  val targetLink: String? = null,
  val sortOrder: Int = 0,
  val active: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val presetEnum: PhotoPreset get() = PhotoPreset.fromWire(imagePreset)
}

@Keep
@IgnoreExtraProperties
data class BookingRecord(
  @DocumentId val id: String = "",
  val ownerUid: String = "",
  val customerName: String = "",
  val customerPhone: String = "",
  val address: String = "",
  val serviceId: String? = null,
  val serviceTitle: String = "",
  val preferredSlot: String = "",
  val issueNote: String? = null,
  val status: String = BookingStatus.PENDING.wire,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val statusEnum: BookingStatus get() = BookingStatus.fromWire(status)
}

@Keep
@IgnoreExtraProperties
data class ReviewRecord(
  @DocumentId val id: String = "",
  val ownerUid: String = "",
  val serviceId: String? = null,
  val serviceTitle: String = "",
  val customerName: String = "",
  val rating: Int = 5,
  val comment: String = "",
  val moderationStatus: String = ReviewStatus.PENDING.wire,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val statusEnum: ReviewStatus get() = ReviewStatus.fromWire(moderationStatus)
}

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

data class DailyTrendPoint(
  val dayLabel: String,
  val count: Int,
)

data class ServiceCountStat(
  val serviceTitle: String,
  val count: Int,
)

data class DashboardMetrics(
  val totalBookings: Int = 0,
  val pendingBookings: Int = 0,
  val inProgressBookings: Int = 0,
  val completedBookings: Int = 0,
  val cancelledBookings: Int = 0,
  val completionRate: Float = 0f,
  val uniqueCustomers: Int = 0,
  val activeServices: Int = 0,
  val totalServices: Int = 0,
  val pendingReviews: Int = 0,
  val approvedReviews: Int = 0,
  val rejectedReviews: Int = 0,
  val averageRating: Float = 0f,
  val dailyTrend: List<DailyTrendPoint> = emptyList(),
  val topServices: List<ServiceCountStat> = emptyList(),
)
