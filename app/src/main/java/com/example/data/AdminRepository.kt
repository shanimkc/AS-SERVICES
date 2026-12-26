package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class AdminRepository(
  private val db: FirebaseFirestore,
  private val ownerUid: String,
  private val isAdminView: Boolean = false,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context, ownerUid: String, isAdminView: Boolean = false) : this(
    db = FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id)),
    ownerUid = ownerUid,
    isAdminView = isAdminView,
  )

  companion object {
    val ADMIN_EMAILS: Set<String> = setOf(
      "muhammedashrafkc982@gmail.com",
      "muhammedashrafkc515@gmail.com",
      "muhammedshanim60@gmail.com",
    )

    fun isVerifiedAdmin(email: String?, emailVerified: Boolean): Boolean =
      emailVerified && email?.trim()?.lowercase() in ADMIN_EMAILS
  }

  // Unified live collections shared across all devices and both apps
  private val servicesRef get() = db.collection("services")
  private val bookingsRef get() = db.collection("bookings")
  private val reviewsRef get() = db.collection("reviews")
  private val bannersRef get() = db.collection("banners")
  private val fcmTokensRef get() = db.collection("users").document(ownerUid).collection("fcmTokens")

  private val servicesPath get() = "services"
  private val bookingsPath get() = "bookings"
  private val reviewsPath get() = "reviews"
  private val bannersPath get() = "banners"
  private val fcmTokensPath get() = "users/$ownerUid/fcmTokens"

  fun observeServices(): Flow<List<AdminService>> =
    servicesRef
      .orderBy("createdAt", Query.Direction.DESCENDING)
      .snapshots()
      .map { snap -> snap.documents.mapNotNull { it.toAdminService() } }

  fun observeBookings(): Flow<List<BookingRecord>> =
    if (isAdminView) {
      bookingsRef
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snap -> snap.documents.mapNotNull { it.toBookingRecord() } }
    } else {
      bookingsRef
        .whereEqualTo("ownerUid", ownerUid)
        .snapshots()
        .map { snap ->
          snap.documents
            .mapNotNull { it.toBookingRecord() }
            .sortedByDescending { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
        }
    }

  fun observeReviews(): Flow<List<ReviewRecord>> =
    if (isAdminView) {
      reviewsRef
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snap -> snap.documents.mapNotNull { it.toReviewRecord() } }
    } else {
      reviewsRef
        .whereEqualTo("moderationStatus", ReviewStatus.APPROVED.wire)
        .snapshots()
        .map { snap ->
          snap.documents
            .mapNotNull { it.toReviewRecord() }
            .sortedByDescending { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
        }
    }

  fun observeBanners(): Flow<List<BannerRecord>> =
    bannersRef
      .orderBy("sortOrder", Query.Direction.ASCENDING)
      .snapshots()
      .map { snap -> snap.documents.mapNotNull { it.toBannerRecord() } }

  private fun DocumentSnapshot.toAdminService(): AdminService? {
    val behavior = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    val title = getString("title") ?: return null
    val rawUris = (get("photoUris") as? List<*>)
      ?.mapNotNull { it as? String }
      ?.filter { it.isNotBlank() }
      ?.take(6)
      .orEmpty()
    val rawPresets = (get("photoPresets") as? List<*>)
      ?.mapNotNull { it as? String }
      ?.filter { it.isNotBlank() }
      ?.take(6)
      .orEmpty()
    return AdminService(
      id = id,
      ownerUid = getString("ownerUid") ?: ownerUid,
      title = title,
      category = getString("category") ?: ServiceCategory.GAS.wire,
      duration = getString("duration") ?: "45 mins",
      details = getString("details") ?: "",
      photoPreset = getString("photoPreset") ?: PhotoPreset.GAS_STOVE.wire,
      photoUri = getString("photoUri"),
      photoUris = rawUris,
      photoPresets = rawPresets,
      active = getBoolean("active") ?: true,
      createdAt = getTimestamp("createdAt", behavior),
      updatedAt = getTimestamp("updatedAt", behavior),
    )
  }

  private fun DocumentSnapshot.toBannerRecord(): BannerRecord? {
    val behavior = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    val title = getString("title") ?: return null
    return BannerRecord(
      id = id,
      ownerUid = getString("ownerUid") ?: ownerUid,
      title = title,
      subtitle = getString("subtitle"),
      imagePreset = getString("imagePreset") ?: PhotoPreset.GAS_STOVE.wire,
      imageUri = getString("imageUri"),
      targetLink = getString("targetLink"),
      sortOrder = ((get("sortOrder") as? Number)?.toInt() ?: 0).coerceAtLeast(0),
      active = getBoolean("active") ?: true,
      createdAt = getTimestamp("createdAt", behavior),
      updatedAt = getTimestamp("updatedAt", behavior),
    )
  }

  private fun DocumentSnapshot.toBookingRecord(): BookingRecord? {
    val behavior = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    val customerName = getString("customerName") ?: return null
    return BookingRecord(
      id = id,
      ownerUid = getString("ownerUid") ?: ownerUid,
      customerName = customerName,
      customerPhone = getString("customerPhone") ?: "",
      address = getString("address") ?: "",
      serviceId = getString("serviceId"),
      serviceTitle = getString("serviceTitle") ?: "Service",
      preferredSlot = getString("preferredSlot") ?: "Today",
      issueNote = getString("issueNote"),
      status = getString("status") ?: BookingStatus.PENDING.wire,
      createdAt = getTimestamp("createdAt", behavior),
      updatedAt = getTimestamp("updatedAt", behavior),
    )
  }

  private fun DocumentSnapshot.toReviewRecord(): ReviewRecord? {
    val behavior = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    val comment = getString("comment") ?: return null
    return ReviewRecord(
      id = id,
      ownerUid = getString("ownerUid") ?: ownerUid,
      serviceId = getString("serviceId"),
      serviceTitle = getString("serviceTitle") ?: "Service",
      customerName = getString("customerName") ?: "Customer",
      rating = ((get("rating") as? Number)?.toInt() ?: 5).coerceIn(1, 5),
      comment = comment,
      moderationStatus = getString("moderationStatus") ?: ReviewStatus.PENDING.wire,
      createdAt = getTimestamp("createdAt", behavior),
      updatedAt = getTimestamp("updatedAt", behavior),
    )
  }

  suspend fun saveService(
    existingId: String?,
    title: String,
    category: ServiceCategory,
    duration: String,
    details: String,
    photoPreset: PhotoPreset,
    photoUri: String?,
    photoUris: List<String> = emptyList(),
    photoPresets: List<String> = emptyList(),
    active: Boolean,
  ): Result<Unit> {
    val isCreate = existingId.isNullOrBlank()
    val docRef = if (isCreate) servicesRef.document() else servicesRef.document(existingId!!)
    val cleanUris = photoUris.map { it.trim() }.filter { it.isNotEmpty() }.map { it.take(1000) }.take(6)
    val cleanPresets = photoPresets.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
    val cleanUri = cleanUris.firstOrNull() ?: photoUri?.trim()?.takeIf { it.isNotEmpty() }?.take(1000)
    val primaryPreset = if (cleanUri != null) PhotoPreset.CUSTOM.wire else cleanPresets.firstOrNull() ?: photoPreset.wire

    return try {
      if (isCreate) {
        val payload = hashMapOf<String, Any?>(
          "ownerUid" to ownerUid,
          "title" to title.trim().take(80),
          "category" to category.wire,
          "duration" to duration.trim().take(40),
          "details" to details.trim().take(600),
          "photoPreset" to primaryPreset,
          "photoUri" to cleanUri,
          "photoUris" to cleanUris,
          "photoPresets" to cleanPresets,
          "active" to active,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
        docRef.set(payload).await()
      } else {
        val updates = hashMapOf<String, Any?>(
          "title" to title.trim().take(80),
          "category" to category.wire,
          "duration" to duration.trim().take(40),
          "details" to details.trim().take(600),
          "photoPreset" to primaryPreset,
          "photoUri" to (cleanUri ?: FieldValue.delete()),
          "photoUris" to cleanUris,
          "photoPresets" to cleanPresets,
          "active" to active,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(
        e,
        if (isCreate) OperationType.CREATE else OperationType.UPDATE,
        "$servicesPath/${docRef.id}",
        auth,
      )
      Result.failure(e)
    }
  }

  suspend fun saveBanner(
    existingId: String?,
    title: String,
    subtitle: String?,
    imagePreset: PhotoPreset,
    imageUri: String?,
    targetLink: String?,
    sortOrder: Int,
    active: Boolean,
  ): Result<Unit> {
    val isCreate = existingId.isNullOrBlank()
    val docRef = if (isCreate) bannersRef.document() else bannersRef.document(existingId!!)
    val cleanUri = imageUri?.trim()?.takeIf { it.isNotEmpty() }?.take(1000)
    val cleanSub = subtitle?.trim()?.takeIf { it.isNotEmpty() }?.take(140)
    val cleanLink = targetLink?.trim()?.takeIf { it.isNotEmpty() }?.take(500)
    val safePreset = if (cleanUri != null) PhotoPreset.CUSTOM.wire else imagePreset.wire

    return try {
      if (isCreate) {
        val payload = hashMapOf<String, Any?>(
          "ownerUid" to ownerUid,
          "title" to title.trim().take(80),
          "subtitle" to cleanSub,
          "imagePreset" to safePreset,
          "imageUri" to cleanUri,
          "targetLink" to cleanLink,
          "sortOrder" to sortOrder.coerceIn(0, 10000),
          "active" to active,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }
        docRef.set(payload).await()
      } else {
        val updates = hashMapOf<String, Any?>(
          "title" to title.trim().take(80),
          "subtitle" to (cleanSub ?: FieldValue.delete()),
          "imagePreset" to safePreset,
          "imageUri" to (cleanUri ?: FieldValue.delete()),
          "targetLink" to (cleanLink ?: FieldValue.delete()),
          "sortOrder" to sortOrder.coerceIn(0, 10000),
          "active" to active,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.update(updates).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(
        e,
        if (isCreate) OperationType.CREATE else OperationType.UPDATE,
        "$bannersPath/${docRef.id}",
        auth,
      )
      Result.failure(e)
    }
  }

  suspend fun toggleBannerActive(bannerId: String, active: Boolean): Result<Unit> {
    return try {
      bannersRef.document(bannerId).update(
        mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, "$bannersPath/$bannerId", auth)
      Result.failure(e)
    }
  }

  suspend fun reorderBanners(orderedIds: List<String>): Result<Unit> {
    return try {
      val batch = db.batch()
      orderedIds.forEachIndexed { index, id ->
        batch.update(
          bannersRef.document(id),
          mapOf("sortOrder" to index, "updatedAt" to FieldValue.serverTimestamp()),
        )
      }
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, bannersPath, auth)
      Result.failure(e)
    }
  }

  suspend fun deleteBanner(bannerId: String): Result<Unit> {
    return try {
      bannersRef.document(bannerId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, "$bannersPath/$bannerId", auth)
      Result.failure(e)
    }
  }

  suspend fun saveFcmToken(token: String): Result<Unit> {
    val clean = token.trim()
    if (clean.length < 10) return Result.failure(IllegalArgumentException("Invalid FCM token"))
    val tokenDocId = "tok_${clean.take(24).filter { it.isLetterOrDigit() || it == '_' || it == '-' }.ifEmpty { "device" }}"
    return try {
      fcmTokensRef.document(tokenDocId).set(
        mapOf(
          "ownerUid" to ownerUid,
          "token" to clean.take(4096),
          "platform" to "android",
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, "$fcmTokensPath/$tokenDocId", auth)
      Result.failure(e)
    }
  }

  suspend fun toggleServiceActive(serviceId: String, active: Boolean): Result<Unit> {
    return try {
      servicesRef.document(serviceId).update(
        mapOf(
          "active" to active,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, "$servicesPath/$serviceId", auth)
      Result.failure(e)
    }
  }

  suspend fun deleteService(serviceId: String): Result<Unit> {
    return try {
      servicesRef.document(serviceId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, "$servicesPath/$serviceId", auth)
      Result.failure(e)
    }
  }

  suspend fun createBooking(
    customerName: String,
    customerPhone: String,
    address: String,
    serviceId: String?,
    serviceTitle: String,
    preferredSlot: String,
    issueNote: String?,
  ): Result<Unit> {
    val docRef = bookingsRef.document()
    return try {
      val payload = hashMapOf<String, Any?>(
        "ownerUid" to ownerUid,
        "customerName" to customerName.trim().take(80),
        "customerPhone" to customerPhone.trim().take(20),
        "address" to address.trim().take(400),
        "serviceId" to serviceId?.trim()?.takeIf { it.isNotEmpty() }?.take(128),
        "serviceTitle" to serviceTitle.trim().take(80),
        "preferredSlot" to preferredSlot.trim().take(60),
        "issueNote" to issueNote?.trim()?.takeIf { it.isNotEmpty() }?.take(300),
        "status" to BookingStatus.PENDING.wire,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, "$bookingsPath/${docRef.id}", auth)
      Result.failure(e)
    }
  }

  suspend fun updateBookingStatus(bookingId: String, status: BookingStatus): Result<Unit> {
    return try {
      bookingsRef.document(bookingId).update(
        mapOf(
          "status" to status.wire,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, "$bookingsPath/$bookingId", auth)
      Result.failure(e)
    }
  }

  suspend fun deleteBooking(bookingId: String): Result<Unit> {
    return try {
      bookingsRef.document(bookingId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, "$bookingsPath/$bookingId", auth)
      Result.failure(e)
    }
  }

  suspend fun createReview(
    serviceId: String?,
    serviceTitle: String,
    customerName: String,
    rating: Int,
    comment: String,
  ): Result<Unit> {
    val docRef = reviewsRef.document()
    return try {
      val payload = hashMapOf<String, Any?>(
        "ownerUid" to ownerUid,
        "serviceId" to serviceId?.trim()?.takeIf { it.isNotEmpty() }?.take(128),
        "serviceTitle" to serviceTitle.trim().take(80),
        "customerName" to customerName.trim().take(80),
        "rating" to rating.coerceIn(1, 5),
        "comment" to comment.trim().take(500),
        "moderationStatus" to ReviewStatus.PENDING.wire,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ).filterValues { it != null }
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, "$reviewsPath/${docRef.id}", auth)
      Result.failure(e)
    }
  }

  suspend fun updateReviewStatus(reviewId: String, status: ReviewStatus): Result<Unit> {
    return try {
      reviewsRef.document(reviewId).update(
        mapOf(
          "moderationStatus" to status.wire,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, "$reviewsPath/$reviewId", auth)
      Result.failure(e)
    }
  }

  suspend fun deleteReview(reviewId: String): Result<Unit> {
    return try {
      reviewsRef.document(reviewId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, "$reviewsPath/$reviewId", auth)
      Result.failure(e)
    }
  }
}

suspend fun copyPickedImageToAppFiles(context: Context, uri: Uri): String? =
  withContext(Dispatchers.IO) {
    runCatching {
      val dir = File(context.filesDir, "service_photos").apply { mkdirs() }
      val target = File(dir, "svc_${UUID.randomUUID()}.jpg")
      context.contentResolver.openInputStream(uri)?.use { input ->
        target.outputStream().use { output ->
          input.copyTo(output)
        }
      } ?: return@withContext null
      target.absolutePath
    }.onFailure {
      Log.w("AdminRepository", "Failed to copy picked photo", it)
    }.getOrNull()
  }
