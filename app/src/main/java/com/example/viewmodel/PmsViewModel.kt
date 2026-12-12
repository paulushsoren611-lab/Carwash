package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotification
import com.example.data.BookingStatus
import com.example.data.CarWashBooking
import com.example.data.CustomerVehicle
import com.example.data.PaymentMethod
import com.example.data.PmsRepository
import com.example.data.PromoOffer
import com.example.data.SavedAddress
import com.example.data.ServiceArea
import com.example.data.UserPreferencesStore
import com.example.data.UserProfile
import com.example.data.VehicleType
import com.example.data.VijayawadaCatalogDefaults
import com.example.data.WashService
import com.example.data.WashWorker
import com.example.ui.localization.AppLanguage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class PmsViewModel(
    private val repository: PmsRepository,
    private val prefs: UserPreferencesStore,
    val currentUserId: String,
    val userEmail: String,
    val userDisplayName: String,
    val emailVerified: Boolean
) : ViewModel() {

    private fun <T> Flow<T>.toSafeUiState(tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Stream error [$tag]", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to sync $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _isAdmin = MutableStateFlow(
        emailVerified && userEmail.equals(VijayawadaCatalogDefaults.ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)
    )
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    val language: StateFlow<AppLanguage> = prefs.languageFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = AppLanguage.ENGLISH
    )

    val selectedLocality: StateFlow<String> = prefs.localityFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = "Patamata"
    )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toSafeUiState("profile")

    val vehicles: StateFlow<UiState<List<CustomerVehicle>>> =
        repository.observeVehicles(currentUserId).toSafeUiState("vehicles")

    val addresses: StateFlow<UiState<List<SavedAddress>>> =
        repository.observeAddresses(currentUserId).toSafeUiState("addresses")

    val notifications: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(currentUserId).toSafeUiState("notifications")

    val services: StateFlow<List<WashService>> =
        repository.observeServices(currentUserId)
            .map { list -> list.ifEmpty { VijayawadaCatalogDefaults.defaultServices } }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                emit(VijayawadaCatalogDefaults.defaultServices)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), VijayawadaCatalogDefaults.defaultServices)

    val serviceAreas: StateFlow<List<ServiceArea>> =
        repository.observeServiceAreas(currentUserId)
            .map { list -> list.ifEmpty { VijayawadaCatalogDefaults.defaultAreas } }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                emit(VijayawadaCatalogDefaults.defaultAreas)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), VijayawadaCatalogDefaults.defaultAreas)

    val offers: StateFlow<List<PromoOffer>> =
        repository.observeOffers(currentUserId)
            .map { list -> list.ifEmpty { VijayawadaCatalogDefaults.defaultOffers } }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                emit(VijayawadaCatalogDefaults.defaultOffers)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), VijayawadaCatalogDefaults.defaultOffers)

    val myBookings: StateFlow<UiState<List<CarWashBooking>>> =
        repository.observeMyBookings(currentUserId).toSafeUiState("my_bookings")

    // Worker profile detection (matched by verified email)
    val myWorkerRecords: StateFlow<List<WashWorker>> =
        if (emailVerified && userEmail.isNotBlank()) {
            repository.observeMyWorkerProfile(currentUserId, userEmail)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())
        } else {
            MutableStateFlow(emptyList())
        }

    // Worker assigned jobs
    val workerBookings: StateFlow<UiState<List<CarWashBooking>>> =
        if (emailVerified && userEmail.isNotBlank()) {
            repository.observeWorkerBookings(currentUserId, userEmail).toSafeUiState("worker_bookings")
        } else {
            MutableStateFlow(UiState.Success(emptyList()))
        }

    // Admin-only streams (gated behind isAdmin StateFlow so non-admins NEVER attach admin listeners!)
    val adminAllBookings: StateFlow<UiState<List<CarWashBooking>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllBookingsForAdmin(currentUserId) else flowOf(emptyList())
        }.toSafeUiState("admin_bookings")

    val adminAllCustomers: StateFlow<UiState<List<UserProfile>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeAllCustomersForAdmin(currentUserId) else flowOf(emptyList())
        }.toSafeUiState("admin_customers")

    val adminAllWorkers: StateFlow<UiState<List<WashWorker>>> =
        _isAdmin.flatMapLatest { admin ->
            if (admin) repository.observeWorkersForAdmin(currentUserId) else flowOf(emptyList())
        }.toSafeUiState("admin_workers")

    private val _selectedServiceForBooking = MutableStateFlow<WashService?>(null)
    val selectedServiceForBooking: StateFlow<WashService?> = _selectedServiceForBooking.asStateFlow()

    private val _preAppliedCoupon = MutableStateFlow("")
    val preAppliedCoupon: StateFlow<String> = _preAppliedCoupon.asStateFlow()

    private val _latestConfirmedBooking = MutableStateFlow<CarWashBooking?>(null)
    val latestConfirmedBooking: StateFlow<CarWashBooking?> = _latestConfirmedBooking.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, userDisplayName, userEmail)
            val adminFlag = repository.checkIsAdmin(currentUserId, userEmail, emailVerified)
            _isAdmin.value = adminFlag
            if (adminFlag) {
                repository.seedDefaultCatalogIfEmpty()
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun selectServiceForBooking(service: WashService) {
        _selectedServiceForBooking.value = service
    }

    fun applyOfferCoupon(code: String) {
        _preAppliedCoupon.value = code.trim().uppercase()
    }

    fun dismissConfirmedBooking() {
        _latestConfirmedBooking.value = null
    }

    fun toggleLanguage() {
        val next = if (language.value == AppLanguage.ENGLISH) AppLanguage.TELUGU else AppLanguage.ENGLISH
        viewModelScope.launch {
            prefs.setLanguage(next)
            val profile = (userProfile.value as? UiState.Success)?.data
            if (profile != null) {
                repository.updateUserProfile(
                    uid = currentUserId,
                    name = profile.name.ifBlank { userDisplayName.ifBlank { "Customer" } },
                    phone = profile.phone,
                    preferredArea = profile.preferredArea.ifBlank { selectedLocality.value },
                    language = next.code
                )
            }
        }
    }

    fun setSelectedLocality(areaName: String) {
        viewModelScope.launch {
            prefs.setLocality(areaName)
        }
    }

    fun calculatePricing(
        service: WashService,
        vehicleType: VehicleType,
        couponCode: String
    ): Triple<Long, Long, Long> {
        val surcharge = if (service.category == "BIKE") 0L else vehicleType.surchargeInr.toLong()
        val baseTotal = (service.priceInr + surcharge).coerceAtLeast(1L)
        val trimmedCode = couponCode.trim().uppercase()
        val matchedOffer = offers.value.firstOrNull {
            it.active && it.code.equals(trimmedCode, ignoreCase = true) && baseTotal >= it.minOrderInr
        }
        val discount = if (matchedOffer != null) {
            if (matchedOffer.flatDiscountInr > 0L) {
                matchedOffer.flatDiscountInr.coerceAtMost(baseTotal)
            } else {
                ((baseTotal * matchedOffer.discountPercent) / 100L).coerceAtMost(baseTotal)
            }
        } else 0L
        val finalTotal = (baseTotal - discount).coerceAtLeast(0L)
        return Triple(baseTotal, discount, finalTotal)
    }

    fun submitBooking(
        customerName: String,
        customerPhone: String,
        service: WashService,
        vehicleType: VehicleType,
        vehicleNumber: String,
        area: String,
        doorstepAddress: String,
        bookingDate: String,
        timeSlot: String,
        instructions: String,
        couponCode: String,
        paymentMethod: PaymentMethod,
        onCreated: (CarWashBooking) -> Unit = {}
    ) {
        val activeAreas = serviceAreas.value.filter { it.active }.map { it.name }
        if (activeAreas.none { it.equals(area.trim(), ignoreCase = true) }) {
            _statusMessage.value = "Bookings are only available inside configured Vijayawada service areas."
            return
        }
        val (basePrice, discount, totalPrice) = calculatePricing(service, vehicleType, couponCode)
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createBooking(
                customerName = customerName,
                customerPhone = customerPhone,
                service = service,
                vehicleType = vehicleType,
                vehicleNumber = vehicleNumber,
                area = area,
                doorstepAddress = doorstepAddress,
                bookingDate = bookingDate,
                timeSlot = timeSlot,
                instructions = instructions,
                basePriceInr = basePrice,
                discountInr = discount,
                couponCode = if (discount > 0L) couponCode.trim().uppercase() else "",
                totalPriceInr = totalPrice,
                paymentMethod = paymentMethod
            )
            _isBusy.value = false
            result.onSuccess { booking ->
                _latestConfirmedBooking.value = booking
                _preAppliedCoupon.value = ""
                onCreated(booking)
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Could not confirm booking"
            }
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            repository.cancelBooking(bookingId)
                .onSuccess { _statusMessage.value = "Booking cancelled" }
                .onFailure { _statusMessage.value = it.message ?: "Unable to cancel booking" }
        }
    }

    fun recordUpiReference(bookingId: String, reference: String) {
        viewModelScope.launch {
            repository.recordUpiPaymentReference(bookingId, reference)
                .onSuccess { _statusMessage.value = "UPI reference saved. Awaiting provider verification." }
                .onFailure { _statusMessage.value = it.message ?: "Failed to record UPI reference" }
        }
    }

    fun submitReview(bookingId: String, rating: Int, reviewText: String) {
        viewModelScope.launch {
            repository.submitBookingReview(bookingId, rating, reviewText)
                .onSuccess { _statusMessage.value = "Thank you for rating PMS Car Wash Vijayawada!" }
                .onFailure { _statusMessage.value = it.message ?: "Could not save review" }
        }
    }

    fun updateProfile(name: String, phone: String, preferredArea: String) {
        viewModelScope.launch {
            repository.updateUserProfile(currentUserId, name, phone, preferredArea, language.value.code)
                .onSuccess {
                    prefs.setLocality(preferredArea)
                    _statusMessage.value = "Profile updated"
                }
                .onFailure { _statusMessage.value = it.message ?: "Failed to update profile" }
        }
    }

    fun addVehicle(label: String, type: VehicleType, regNumber: String) {
        viewModelScope.launch {
            repository.addVehicle(currentUserId, label, type, regNumber)
                .onSuccess { _statusMessage.value = "Vehicle saved" }
                .onFailure { _statusMessage.value = it.message ?: "Failed to save vehicle" }
        }
    }

    fun deleteVehicle(vehicleId: String) {
        viewModelScope.launch {
            repository.deleteVehicle(currentUserId, vehicleId)
        }
    }

    fun addAddress(label: String, area: String, fullAddress: String, landmark: String) {
        viewModelScope.launch {
            repository.addAddress(currentUserId, label, area, fullAddress, landmark)
                .onSuccess { _statusMessage.value = "Vijayawada address saved" }
                .onFailure { _statusMessage.value = it.message ?: "Failed to save address" }
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            repository.deleteAddress(currentUserId, addressId)
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(currentUserId, id)
        }
    }

    // --- WORKER ACTIONS ---

    fun workerAdvanceStatus(booking: CarWashBooking, markCashCollected: Boolean = false) {
        val currentStatus = BookingStatus.fromCode(booking.status)
        val next = currentStatus.nextWorkerStep() ?: return
        viewModelScope.launch {
            repository.workerAdvanceBookingStatus(booking, next, markCashCollected)
                .onSuccess { _statusMessage.value = "Status updated to ${next.code.replace('_', ' ')}" }
                .onFailure { _statusMessage.value = it.message ?: "Unable to update status" }
        }
    }

    // --- ADMIN ACTIONS ---

    fun adminSeedDefaults() {
        viewModelScope.launch {
            repository.seedDefaultCatalogIfEmpty()
                .onSuccess { _statusMessage.value = "Vijayawada catalog synced" }
                .onFailure { _statusMessage.value = it.message ?: "Sync failed" }
        }
    }

    fun adminAssignWorker(booking: CarWashBooking, worker: WashWorker) {
        viewModelScope.launch {
            repository.adminAssignWorker(booking, worker)
                .onSuccess { _statusMessage.value = "Assigned ${worker.name} to ${booking.bookingCode}" }
                .onFailure { _statusMessage.value = it.message ?: "Failed to assign worker" }
        }
    }

    fun adminUpdateStatus(booking: CarWashBooking, status: BookingStatus, paymentStatus: String? = null) {
        viewModelScope.launch {
            repository.adminUpdateBookingStatus(booking, status, paymentStatus)
                .onSuccess { _statusMessage.value = "Updated ${booking.bookingCode}" }
                .onFailure { _statusMessage.value = it.message ?: "Update failed" }
        }
    }

    fun adminSaveService(
        existingId: String?,
        name: String,
        nameTelugu: String,
        description: String,
        priceInr: Long,
        durationMins: Long,
        category: String,
        imageKey: String,
        available: Boolean
    ) {
        viewModelScope.launch {
            repository.adminSaveService(
                existingId, name, nameTelugu, description, priceInr, durationMins, category, imageKey, available
            )
                .onSuccess { _statusMessage.value = "Service saved" }
                .onFailure { _statusMessage.value = it.message ?: "Could not save service" }
        }
    }

    fun adminDeleteService(serviceId: String) {
        viewModelScope.launch {
            repository.adminDeleteService(serviceId)
                .onSuccess { _statusMessage.value = "Service removed" }
                .onFailure { _statusMessage.value = it.message ?: "Could not remove service" }
        }
    }

    fun adminAddArea(name: String, nameTelugu: String, pincode: String) {
        viewModelScope.launch {
            repository.adminAddServiceArea(name, nameTelugu, pincode)
                .onSuccess { _statusMessage.value = "Service area added" }
                .onFailure { _statusMessage.value = it.message ?: "Could not add area" }
        }
    }

    fun adminToggleArea(areaId: String, active: Boolean) {
        viewModelScope.launch {
            repository.adminToggleOrDeleteArea(areaId, delete = false, active = active)
        }
    }

    fun adminDeleteArea(areaId: String) {
        viewModelScope.launch {
            repository.adminToggleOrDeleteArea(areaId, delete = true)
                .onSuccess { _statusMessage.value = "Area removed" }
        }
    }

    fun adminAddOffer(
        title: String,
        subtitle: String,
        code: String,
        discountPercent: Long,
        flatDiscountInr: Long,
        minOrderInr: Long,
        offerType: String
    ) {
        viewModelScope.launch {
            repository.adminAddOffer(title, subtitle, code, discountPercent, flatDiscountInr, minOrderInr, offerType)
                .onSuccess { _statusMessage.value = "Offer published" }
                .onFailure { _statusMessage.value = it.message ?: "Could not create offer" }
        }
    }

    fun adminDeleteOffer(offerId: String) {
        viewModelScope.launch {
            repository.adminDeleteOffer(offerId)
                .onSuccess { _statusMessage.value = "Offer removed" }
        }
    }

    fun adminAddWorker(name: String, phone: String, email: String, areas: List<String>) {
        viewModelScope.launch {
            repository.adminAddWorker(name, phone, email, areas)
                .onSuccess { _statusMessage.value = "Worker added" }
                .onFailure { _statusMessage.value = it.message ?: "Could not add worker" }
        }
    }

    fun adminDeleteWorker(workerId: String) {
        viewModelScope.launch {
            repository.adminDeleteWorker(workerId)
                .onSuccess { _statusMessage.value = "Worker removed" }
        }
    }

    private companion object {
        const val TAG = "PmsViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
