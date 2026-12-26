package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminRepository
import com.example.data.AdminService
import com.example.data.AdminTab
import com.example.data.BannerRecord
import com.example.data.BookingRecord
import com.example.data.BookingStatus
import com.example.data.DailyTrendPoint
import com.example.data.DashboardMetrics
import com.example.data.PhotoPreset
import com.example.data.ReviewRecord
import com.example.data.ReviewStatus
import com.example.data.ServiceCategory
import com.example.data.ServiceCountStat
import com.example.data.UiState
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AdminViewModel(
  private val repository: AdminRepository,
) : ViewModel() {

  private val _currentTab = MutableStateFlow(AdminTab.DASHBOARD)
  val currentTab: StateFlow<AdminTab> = _currentTab.asStateFlow()

  private val _customerTab = MutableStateFlow(com.example.data.CustomerTab.SERVICES)
  val customerTab: StateFlow<com.example.data.CustomerTab> = _customerTab.asStateFlow()

  private val _customerCategory = MutableStateFlow<ServiceCategory?>(null)
  val customerCategory: StateFlow<ServiceCategory?> = _customerCategory.asStateFlow()

  private val _bookingSearch = MutableStateFlow("")
  val bookingSearch: StateFlow<String> = _bookingSearch.asStateFlow()

  private val _bookingFilter = MutableStateFlow<BookingStatus?>(null)
  val bookingFilter: StateFlow<BookingStatus?> = _bookingFilter.asStateFlow()

  private val _reviewFilter = MutableStateFlow<ReviewStatus?>(ReviewStatus.PENDING)
  val reviewFilter: StateFlow<ReviewStatus?> = _reviewFilter.asStateFlow()

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _fcmTokenReady = MutableStateFlow(false)
  val fcmTokenReady: StateFlow<Boolean> = _fcmTokenReady.asStateFlow()

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages: SharedFlow<String> = _messages.asSharedFlow()

  val servicesState: StateFlow<UiState<List<AdminService>>> = repository.observeServices()
    .map<List<AdminService>, UiState<List<AdminService>>> { UiState.Success(it) }
    .catch { error ->
      val fsError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (error is CancellationException && fsError == null) throw error
      emit(UiState.Error(friendlyFirestoreMessage(fsError ?: error)))
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

  val bookingsState: StateFlow<UiState<List<BookingRecord>>> = repository.observeBookings()
    .map<List<BookingRecord>, UiState<List<BookingRecord>>> { UiState.Success(it) }
    .catch { error ->
      val fsError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (error is CancellationException && fsError == null) throw error
      emit(UiState.Error(friendlyFirestoreMessage(fsError ?: error)))
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

  val reviewsState: StateFlow<UiState<List<ReviewRecord>>> = repository.observeReviews()
    .map<List<ReviewRecord>, UiState<List<ReviewRecord>>> { UiState.Success(it) }
    .catch { error ->
      val fsError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (error is CancellationException && fsError == null) throw error
      emit(UiState.Error(friendlyFirestoreMessage(fsError ?: error)))
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

  val bannersState: StateFlow<UiState<List<BannerRecord>>> = repository.observeBanners()
    .map<List<BannerRecord>, UiState<List<BannerRecord>>> { UiState.Success(it) }
    .catch { error ->
      val fsError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (error is CancellationException && fsError == null) throw error
      emit(UiState.Error(friendlyFirestoreMessage(fsError ?: error)))
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

  val dashboardMetrics: StateFlow<DashboardMetrics> = combine(
    servicesState,
    bookingsState,
    reviewsState,
  ) { svcState, bkState, rvState ->
    val services = (svcState as? UiState.Success)?.data.orEmpty()
    val bookings = (bkState as? UiState.Success)?.data.orEmpty()
    val reviews = (rvState as? UiState.Success)?.data.orEmpty()

    val pendingBk = bookings.count { it.statusEnum == BookingStatus.PENDING }
    val progressBk = bookings.count { it.statusEnum == BookingStatus.IN_PROGRESS }
    val completedBk = bookings.count { it.statusEnum == BookingStatus.COMPLETED }
    val cancelledBk = bookings.count { it.statusEnum == BookingStatus.CANCELLED }
    val resolvedBk = completedBk + cancelledBk
    val rate = if (resolvedBk > 0) completedBk.toFloat() / resolvedBk.toFloat() else 0f

    val uniqueCust = bookings
      .map { it.customerPhone.filter(Char::isDigit).ifBlank { it.customerName.lowercase() } }
      .toSet()
      .size

    val pendingRv = reviews.count { it.statusEnum == ReviewStatus.PENDING }
    val approvedRv = reviews.count { it.statusEnum == ReviewStatus.APPROVED }
    val rejectedRv = reviews.count { it.statusEnum == ReviewStatus.REJECTED }
    val ratedPool = reviews.filter { it.statusEnum != ReviewStatus.REJECTED }
    val avgRating = if (ratedPool.isNotEmpty()) {
      ratedPool.map { it.rating }.average().toFloat()
    } else 0f

    val trend = buildSevenDayTrend(bookings)
    val topServices = bookings
      .groupingBy { it.serviceTitle.ifBlank { "Other" } }
      .eachCount()
      .entries
      .sortedByDescending { it.value }
      .take(4)
      .map { ServiceCountStat(it.key, it.value) }

    DashboardMetrics(
      totalBookings = bookings.size,
      pendingBookings = pendingBk,
      inProgressBookings = progressBk,
      completedBookings = completedBk,
      cancelledBookings = cancelledBk,
      completionRate = rate,
      uniqueCustomers = uniqueCust,
      activeServices = services.count { it.active },
      totalServices = services.size,
      pendingReviews = pendingRv,
      approvedReviews = approvedRv,
      rejectedReviews = rejectedRv,
      averageRating = avgRating,
      dailyTrend = trend,
      topServices = topServices,
    )
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardMetrics())

  fun selectTab(tab: AdminTab) {
    _currentTab.value = tab
  }

  fun selectCustomerTab(tab: com.example.data.CustomerTab) {
    _customerTab.value = tab
  }

  fun setCustomerCategory(category: ServiceCategory?) {
    _customerCategory.value = category
  }

  fun updateBookingSearch(query: String) {
    _bookingSearch.value = query
  }

  fun setBookingFilter(status: BookingStatus?) {
    _bookingFilter.value = status
  }

  fun setReviewFilter(status: ReviewStatus?) {
    _reviewFilter.value = status
  }

  fun saveService(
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
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.saveService(
        existingId = existingId,
        title = title,
        category = category,
        duration = duration,
        details = details,
        photoPreset = photoPreset,
        photoUri = photoUri,
        photoUris = photoUris,
        photoPresets = photoPresets,
        active = active,
      )
      _isBusy.value = false
      res.onSuccess {
        _messages.tryEmit(if (existingId == null) "Service added to catalog." else "Service updated.")
        onDone()
      }.onFailure { e ->
        _messages.tryEmit(friendlyFirestoreMessage(e))
      }
    }
  }

  fun saveBanner(
    existingId: String?,
    title: String,
    subtitle: String?,
    imagePreset: PhotoPreset,
    imageUri: String?,
    targetLink: String?,
    sortOrder: Int,
    active: Boolean,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.saveBanner(
        existingId = existingId,
        title = title,
        subtitle = subtitle,
        imagePreset = imagePreset,
        imageUri = imageUri,
        targetLink = targetLink,
        sortOrder = sortOrder,
        active = active,
      )
      _isBusy.value = false
      res.onSuccess {
        _messages.tryEmit(if (existingId == null) "Banner added to carousel." else "Banner updated.")
        onDone()
      }.onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  fun toggleBannerActive(bannerId: String, active: Boolean) {
    viewModelScope.launch {
      repository.toggleBannerActive(bannerId, active)
        .onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  fun moveBanner(currentList: List<BannerRecord>, fromIndex: Int, toIndex: Int) {
    if (fromIndex !in currentList.indices || toIndex !in currentList.indices || fromIndex == toIndex) return
    val mutable = currentList.toMutableList()
    val item = mutable.removeAt(fromIndex)
    mutable.add(toIndex, item)
    viewModelScope.launch {
      repository.reorderBanners(mutable.map { it.id })
        .onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  fun deleteBanner(bannerId: String) {
    viewModelScope.launch {
      repository.deleteBanner(bannerId)
        .onSuccess { _messages.tryEmit("Banner removed.") }
        .onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  fun registerFcmToken(token: String) {
    viewModelScope.launch {
      repository.saveFcmToken(token)
        .onSuccess { _fcmTokenReady.value = true }
    }
  }

  fun toggleServiceActive(serviceId: String, active: Boolean) {
    viewModelScope.launch {
      repository.toggleServiceActive(serviceId, active)
        .onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  fun deleteService(serviceId: String) {
    viewModelScope.launch {
      repository.deleteService(serviceId)
        .onSuccess { _messages.tryEmit("Service removed.") }
        .onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  fun createBooking(
    customerName: String,
    customerPhone: String,
    address: String,
    serviceId: String?,
    serviceTitle: String,
    preferredSlot: String,
    issueNote: String?,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.createBooking(
        customerName = customerName,
        customerPhone = customerPhone,
        address = address,
        serviceId = serviceId,
        serviceTitle = serviceTitle,
        preferredSlot = preferredSlot,
        issueNote = issueNote,
      )
      _isBusy.value = false
      res.onSuccess {
        _messages.tryEmit("Booking added.")
        onDone()
      }.onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  fun updateBookingStatus(bookingId: String, status: BookingStatus) {
    viewModelScope.launch {
      repository.updateBookingStatus(bookingId, status)
        .onSuccess { _messages.tryEmit("Booking marked ${status.label}.") }
        .onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  fun deleteBooking(bookingId: String) {
    viewModelScope.launch {
      repository.deleteBooking(bookingId)
        .onSuccess { _messages.tryEmit("Booking deleted.") }
        .onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  fun createReview(
    serviceId: String?,
    serviceTitle: String,
    customerName: String,
    rating: Int,
    comment: String,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.createReview(
        serviceId = serviceId,
        serviceTitle = serviceTitle,
        customerName = customerName,
        rating = rating,
        comment = comment,
      )
      _isBusy.value = false
      res.onSuccess {
        _messages.tryEmit("Review submitted.")
        onDone()
      }.onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  fun updateReviewStatus(reviewId: String, status: ReviewStatus) {
    viewModelScope.launch {
      repository.updateReviewStatus(reviewId, status)
        .onSuccess { _messages.tryEmit("Review ${status.label}.") }
        .onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  fun deleteReview(reviewId: String) {
    viewModelScope.launch {
      repository.deleteReview(reviewId)
        .onSuccess { _messages.tryEmit("Review deleted.") }
        .onFailure { _messages.tryEmit(friendlyFirestoreMessage(it)) }
    }
  }

  private fun buildSevenDayTrend(bookings: List<BookingRecord>): List<DailyTrendPoint> {
    val labelFmt = SimpleDateFormat("EEE", Locale.getDefault())
    val dayKeyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    val countsByKey = mutableMapOf<String, Int>()
    bookings.forEach { record ->
      val date = record.createdAt?.toDate() ?: return@forEach
      val key = dayKeyFmt.format(date)
      countsByKey[key] = (countsByKey[key] ?: 0) + 1
    }

    val cal = Calendar.getInstance()
    val result = mutableListOf<DailyTrendPoint>()
    for (offset in 6 downTo 0) {
      val dayCal = cal.clone() as Calendar
      dayCal.add(Calendar.DAY_OF_YEAR, -offset)
      val key = dayKeyFmt.format(dayCal.time)
      val label = labelFmt.format(dayCal.time).take(3)
      result.add(DailyTrendPoint(dayLabel = label, count = countsByKey[key] ?: 0))
    }
    return result
  }
}
