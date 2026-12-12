package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class PmsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun <T> Flow<T>.logFirestoreErrors(
        operationType: OperationType,
        path: String,
        expectedUid: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- ROLE & PROFILE ---

    suspend fun checkIsAdmin(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (emailVerified && email.equals(VijayawadaCatalogDefaults.ADMIN_BOOTSTRAP_EMAIL, ignoreCase = true)) {
            return true
        }
        return try {
            db.collection("admins").document(uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    suspend fun ensureUserProfile(
        uid: String,
        displayName: String,
        email: String
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid) { "Signed-in user mismatch" }
            val ref = db.collection("users").document(uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val cleanName = displayName.trim().ifBlank { "Vijayawada Customer" }.take(80)
                val referral = "PMS" + uid.take(5).uppercase().filter { it.isLetterOrDigit() }.padEnd(5, '9')
                val payload = mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "email" to email.take(160),
                    "phone" to "",
                    "preferredArea" to "Patamata",
                    "language" to "en",
                    "referralCode" to referral,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logFirestoreErrors(OperationType.GET, path, uid)
        )
    }

    suspend fun updateUserProfile(
        uid: String,
        name: String,
        phone: String,
        preferredArea: String,
        language: String
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid) { "Cross-user profile update denied" }
            val safeName = name.trim().take(80)
            require(safeName.isNotEmpty()) { "Name cannot be empty" }
            val safePhone = phone.filter { it.isDigit() }.take(15)
            val safeLang = if (language == "te") "te" else "en"
            db.collection("users").document(uid).update(
                mapOf(
                    "name" to safeName,
                    "phone" to safePhone,
                    "preferredArea" to preferredArea.trim().take(80),
                    "language" to safeLang,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- CUSTOMER SUBCOLLECTIONS ---

    fun observeVehicles(uid: String): Flow<List<CustomerVehicle>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/vehicles"
        emitAll(
            db.collection("users").document(uid).collection("vehicles")
                .snapshots()
                .map { it.toObjects(CustomerVehicle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun addVehicle(uid: String, label: String, type: VehicleType, regNumber: String): Result<Unit> {
        val path = "users/$uid/vehicles"
        return try {
            check(requireUserId() == uid)
            val cleanLabel = label.trim().take(60)
            val cleanReg = regNumber.trim().uppercase().take(20)
            require(cleanLabel.isNotEmpty()) { "Vehicle name required" }
            require(cleanReg.length >= 4) { "Enter valid vehicle number (e.g. AP16AB1234)" }
            db.collection("users").document(uid).collection("vehicles").document().set(
                mapOf(
                    "label" to cleanLabel,
                    "vehicleType" to type.code,
                    "registrationNumber" to cleanReg,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVehicle(uid: String, vehicleId: String): Result<Unit> {
        val path = "users/$uid/vehicles/$vehicleId"
        return try {
            check(requireUserId() == uid)
            require(vehicleId.isNotBlank())
            db.collection("users").document(uid).collection("vehicles").document(vehicleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeAddresses(uid: String): Flow<List<SavedAddress>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/addresses"
        emitAll(
            db.collection("users").document(uid).collection("addresses")
                .snapshots()
                .map { it.toObjects(SavedAddress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun addAddress(uid: String, label: String, area: String, fullAddress: String, landmark: String): Result<Unit> {
        val path = "users/$uid/addresses"
        return try {
            check(requireUserId() == uid)
            val cleanLabel = label.trim().take(40)
            val cleanArea = area.trim().take(80)
            val cleanAddr = fullAddress.trim().take(300)
            require(cleanLabel.isNotEmpty()) { "Address label required" }
            require(cleanArea.length >= 2) { "Select a Vijayawada locality" }
            require(cleanAddr.length >= 5) { "Enter complete doorstep address" }
            db.collection("users").document(uid).collection("addresses").document().set(
                mapOf(
                    "label" to cleanLabel,
                    "area" to cleanArea,
                    "fullAddress" to cleanAddr,
                    "landmark" to landmark.trim().take(120),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(uid: String, addressId: String): Result<Unit> {
        val path = "users/$uid/addresses/$addressId"
        return try {
            check(requireUserId() == uid)
            require(addressId.isNotBlank())
            db.collection("users").document(uid).collection("addresses").document(addressId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeNotifications(uid: String): Flow<List<AppNotification>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, path, uid)
        )
    }

    suspend fun createNotification(uid: String, title: String, message: String, bookingCode: String): Result<Unit> {
        val path = "users/$uid/notifications"
        return try {
            requireUserId()
            db.collection("users").document(uid).collection("notifications").document().set(
                mapOf(
                    "title" to title.trim().take(100),
                    "message" to message.trim().take(300),
                    "bookingCode" to bookingCode.trim().take(40),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(uid: String, notificationId: String): Result<Unit> {
        val path = "users/$uid/notifications/$notificationId"
        return try {
            check(requireUserId() == uid)
            db.collection("users").document(uid).collection("notifications").document(notificationId)
                .update(mapOf("read" to true))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- CATALOG STREAMS (SCOPED TO VIJAYAWADA TO MATCH RULES 1:1) ---

    fun observeServices(uid: String): Flow<List<WashService>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("services")
                .whereEqualTo("city", VijayawadaCatalogDefaults.CITY)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WashService::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logFirestoreErrors(OperationType.LIST, "services", uid)
        )
    }

    fun observeServiceAreas(uid: String): Flow<List<ServiceArea>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("service_areas")
                .whereEqualTo("city", VijayawadaCatalogDefaults.CITY)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ServiceArea::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name }
                }
                .logFirestoreErrors(OperationType.LIST, "service_areas", uid)
        )
    }

    fun observeOffers(uid: String): Flow<List<PromoOffer>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("offers")
                .whereEqualTo("city", VijayawadaCatalogDefaults.CITY)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PromoOffer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, "offers", uid)
        )
    }

    // --- BOOKINGS ---

    fun observeMyBookings(uid: String): Flow<List<CarWashBooking>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("bookings")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CarWashBooking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "bookings", uid)
        )
    }

    fun observeWorkerBookings(uid: String, workerEmail: String): Flow<List<CarWashBooking>> = flow {
        require(uid.isNotBlank() && workerEmail.isNotBlank())
        emitAll(
            db.collection("bookings")
                .whereEqualTo("workerEmail", workerEmail)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CarWashBooking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "bookings", uid)
        )
    }

    fun observeAllBookingsForAdmin(uid: String): Flow<List<CarWashBooking>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("bookings")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CarWashBooking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "bookings", uid)
        )
    }

    fun observeAllCustomersForAdmin(uid: String): Flow<List<UserProfile>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, "users", uid)
        )
    }

    fun observeWorkersForAdmin(uid: String): Flow<List<WashWorker>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("workers")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WashWorker::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name }
                }
                .logFirestoreErrors(OperationType.LIST, "workers", uid)
        )
    }

    fun observeMyWorkerProfile(uid: String, email: String): Flow<List<WashWorker>> = flow {
        require(uid.isNotBlank() && email.isNotBlank())
        emitAll(
            db.collection("workers")
                .whereEqualTo("email", email)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WashWorker::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logFirestoreErrors(OperationType.LIST, "workers", uid)
        )
    }

    suspend fun createBooking(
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
        basePriceInr: Long,
        discountInr: Long,
        couponCode: String,
        totalPriceInr: Long,
        paymentMethod: PaymentMethod
    ): Result<CarWashBooking> {
        var docPath = "bookings"
        return try {
            val uid = requireUserId()
            val bookingCode = "PMS-VJA-${Random.nextInt(100000, 999999)}"
            val docRef = db.collection("bookings").document()
            docPath = docRef.path

            val initialPaymentStatus = if (paymentMethod.isUpi) "PENDING_VERIFICATION" else "PAY_ON_SERVICE"
            val cleanName = customerName.trim().take(80)
            val cleanPhone = customerPhone.filter { it.isDigit() }.take(15)
            val cleanReg = vehicleNumber.trim().uppercase().take(20)
            val cleanAddr = doorstepAddress.trim().take(300)
            val cleanInstr = instructions.trim().take(300)

            require(cleanName.length >= 2) { "Please enter your full name" }
            require(cleanPhone.length >= 10) { "Please enter a valid 10-digit mobile number" }
            require(cleanReg.length >= 4) { "Please enter your vehicle registration number" }
            require(area.trim().length >= 2) { "Please select a Vijayawada service area" }
            require(cleanAddr.length >= 5) { "Please enter your complete doorstep address" }

            val payload = mapOf(
                "bookingCode" to bookingCode,
                "userId" to uid,
                "customerName" to cleanName,
                "customerPhone" to cleanPhone,
                "serviceId" to service.id.ifBlank { "svc_custom" },
                "serviceName" to service.name.take(80),
                "vehicleType" to vehicleType.code,
                "vehicleNumber" to cleanReg,
                "area" to area.trim().take(80),
                "doorstepAddress" to cleanAddr,
                "bookingDate" to bookingDate.trim().take(20),
                "timeSlot" to timeSlot.trim().take(40),
                "instructions" to cleanInstr,
                "basePriceInr" to basePriceInr.coerceAtLeast(1L),
                "discountInr" to discountInr.coerceAtLeast(0L),
                "couponCode" to couponCode.trim().uppercase().take(24),
                "totalPriceInr" to totalPriceInr.coerceAtLeast(0L),
                "paymentMethod" to paymentMethod.code,
                "paymentStatus" to initialPaymentStatus,
                "paymentReference" to "",
                "status" to BookingStatus.BOOKING_CONFIRMED.code,
                "workerId" to "",
                "workerName" to "",
                "workerPhone" to "",
                "workerEmail" to "",
                "rating" to 0L,
                "reviewText" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            // Add confirmation notification for the customer
            createNotification(
                uid = uid,
                title = "Booking Confirmed ($bookingCode)",
                message = "${service.name} scheduled in $area on $bookingDate ($timeSlot). Total: ₹$totalPriceInr",
                bookingCode = bookingCode
            )

            val created = CarWashBooking(
                id = docRef.id,
                bookingCode = bookingCode,
                userId = uid,
                customerName = cleanName,
                customerPhone = cleanPhone,
                serviceId = service.id,
                serviceName = service.name,
                vehicleType = vehicleType.code,
                vehicleNumber = cleanReg,
                area = area.trim(),
                doorstepAddress = cleanAddr,
                bookingDate = bookingDate,
                timeSlot = timeSlot,
                instructions = cleanInstr,
                basePriceInr = basePriceInr,
                discountInr = discountInr,
                couponCode = couponCode.trim().uppercase(),
                totalPriceInr = totalPriceInr,
                paymentMethod = paymentMethod.code,
                paymentStatus = initialPaymentStatus,
                status = BookingStatus.BOOKING_CONFIRMED.code
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelBooking(bookingId: String): Result<Unit> {
        val path = "bookings/$bookingId"
        return try {
            requireUserId()
            require(bookingId.isNotBlank())
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "status" to BookingStatus.CANCELLED.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordUpiPaymentReference(bookingId: String, reference: String): Result<Unit> {
        val path = "bookings/$bookingId"
        return try {
            requireUserId()
            require(bookingId.isNotBlank())
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "paymentReference" to reference.trim().take(80),
                    "paymentStatus" to "PENDING_VERIFICATION",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitBookingReview(bookingId: String, rating: Int, reviewText: String): Result<Unit> {
        val path = "bookings/$bookingId"
        return try {
            requireUserId()
            require(bookingId.isNotBlank())
            require(rating in 1..5) { "Select a rating from 1 to 5 stars" }
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "rating" to rating.toLong(),
                    "reviewText" to reviewText.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- WORKER OPERATIONS ---

    suspend fun workerAdvanceBookingStatus(
        booking: CarWashBooking,
        newStatus: BookingStatus,
        markCashCollected: Boolean
    ): Result<Unit> {
        val path = "bookings/${booking.id}"
        return try {
            requireUserId()
            require(booking.id.isNotBlank())
            val nextPaymentStatus = if (markCashCollected && booking.paymentMethod == PaymentMethod.CASH_ON_SERVICE.code) {
                "PAID"
            } else {
                booking.paymentStatus
            }
            db.collection("bookings").document(booking.id).update(
                mapOf(
                    "status" to newStatus.code,
                    "paymentStatus" to nextPaymentStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN OPERATIONS ---

    suspend fun seedDefaultCatalogIfEmpty(): Result<Unit> {
        return try {
            requireUserId()
            val svcSnap = db.collection("services").whereEqualTo("city", VijayawadaCatalogDefaults.CITY).get().await()
            if (svcSnap.isEmpty) {
                VijayawadaCatalogDefaults.defaultServices.forEach { s ->
                    db.collection("services").document(s.id).set(
                        mapOf(
                            "name" to s.name,
                            "nameTelugu" to s.nameTelugu,
                            "description" to s.description,
                            "descriptionTelugu" to s.descriptionTelugu,
                            "priceInr" to s.priceInr,
                            "durationMins" to s.durationMins,
                            "category" to s.category,
                            "imageKey" to s.imageKey,
                            "available" to s.available,
                            "popular" to s.popular,
                            "city" to VijayawadaCatalogDefaults.CITY,
                            "sortOrder" to s.sortOrder,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            val areaSnap = db.collection("service_areas").whereEqualTo("city", VijayawadaCatalogDefaults.CITY).get().await()
            if (areaSnap.isEmpty) {
                VijayawadaCatalogDefaults.defaultAreas.forEach { a ->
                    db.collection("service_areas").document(a.id).set(
                        mapOf(
                            "name" to a.name,
                            "nameTelugu" to a.nameTelugu,
                            "pincode" to a.pincode,
                            "active" to a.active,
                            "city" to VijayawadaCatalogDefaults.CITY,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            val offerSnap = db.collection("offers").whereEqualTo("city", VijayawadaCatalogDefaults.CITY).get().await()
            if (offerSnap.isEmpty) {
                VijayawadaCatalogDefaults.defaultOffers.forEach { o ->
                    db.collection("offers").document(o.id).set(
                        mapOf(
                            "title" to o.title,
                            "titleTelugu" to o.titleTelugu,
                            "subtitle" to o.subtitle,
                            "code" to o.code,
                            "discountPercent" to o.discountPercent,
                            "flatDiscountInr" to o.flatDiscountInr,
                            "minOrderInr" to o.minOrderInr,
                            "offerType" to o.offerType,
                            "active" to o.active,
                            "city" to VijayawadaCatalogDefaults.CITY,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "catalog_seed")
            Result.failure(e)
        }
    }

    suspend fun adminAssignWorker(booking: CarWashBooking, worker: WashWorker): Result<Unit> {
        val path = "bookings/${booking.id}"
        return try {
            requireUserId()
            val nextStatus = if (booking.status == BookingStatus.BOOKING_CONFIRMED.code) {
                BookingStatus.WORKER_ASSIGNED.code
            } else booking.status
            db.collection("bookings").document(booking.id).update(
                mapOf(
                    "workerId" to worker.id,
                    "workerName" to worker.name.take(80),
                    "workerPhone" to worker.phone.take(15),
                    "workerEmail" to worker.email.take(160),
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            createNotification(
                uid = booking.userId,
                title = "Worker Assigned (${booking.bookingCode})",
                message = "${worker.name} (${worker.phone}) has been assigned to your doorstep wash in ${booking.area}.",
                bookingCode = booking.bookingCode
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateBookingStatus(
        booking: CarWashBooking,
        newStatus: BookingStatus,
        newPaymentStatus: String? = null
    ): Result<Unit> {
        val path = "bookings/${booking.id}"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus.code,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (newPaymentStatus != null) {
                updates["paymentStatus"] = newPaymentStatus
            }
            db.collection("bookings").document(booking.id).update(updates).await()
            createNotification(
                uid = booking.userId,
                title = "Wash Update (${booking.bookingCode})",
                message = "Your ${booking.serviceName} booking status is now: ${newStatus.code.replace('_', ' ')}",
                bookingCode = booking.bookingCode
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveService(
        existingId: String?,
        name: String,
        nameTelugu: String,
        description: String,
        priceInr: Long,
        durationMins: Long,
        category: String,
        imageKey: String,
        available: Boolean
    ): Result<Unit> {
        val path = if (existingId.isNullOrBlank()) "services" else "services/$existingId"
        return try {
            requireUserId()
            val cleanName = name.trim().take(80)
            val cleanDesc = description.trim().take(300).ifBlank { "Professional doorstep wash in Vijayawada" }
            require(cleanName.length >= 2) { "Service name must be at least 2 characters" }
            require(priceInr in 1..50000) { "Price must be between ₹1 and ₹50,000" }
            val safeDuration = durationMins.coerceIn(10L, 480L)
            val safeCat = if (category in listOf("CAR", "BIKE", "DETAILING")) category else "CAR"
            val safeImg = if (imageKey in listOf("exterior", "interior", "complete", "detailing", "bike")) imageKey else "exterior"

            if (existingId.isNullOrBlank()) {
                val docRef = db.collection("services").document()
                docRef.set(
                    mapOf(
                        "name" to cleanName,
                        "nameTelugu" to nameTelugu.trim().ifBlank { cleanName }.take(100),
                        "description" to cleanDesc,
                        "descriptionTelugu" to cleanDesc.take(300),
                        "priceInr" to priceInr,
                        "durationMins" to safeDuration,
                        "category" to safeCat,
                        "imageKey" to safeImg,
                        "available" to available,
                        "popular" to true,
                        "city" to VijayawadaCatalogDefaults.CITY,
                        "sortOrder" to 10L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                db.collection("services").document(existingId).update(
                    mapOf(
                        "name" to cleanName,
                        "nameTelugu" to nameTelugu.trim().ifBlank { cleanName }.take(100),
                        "description" to cleanDesc,
                        "priceInr" to priceInr,
                        "durationMins" to safeDuration,
                        "category" to safeCat,
                        "imageKey" to safeImg,
                        "available" to available,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteService(serviceId: String): Result<Unit> {
        val path = "services/$serviceId"
        return try {
            requireUserId()
            db.collection("services").document(serviceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddServiceArea(name: String, nameTelugu: String, pincode: String): Result<Unit> {
        val path = "service_areas"
        return try {
            requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.length >= 2) { "Locality name required" }
            db.collection("service_areas").document().set(
                mapOf(
                    "name" to cleanName,
                    "nameTelugu" to nameTelugu.trim().ifBlank { cleanName }.take(100),
                    "pincode" to pincode.filter { it.isDigit() }.take(10),
                    "active" to true,
                    "city" to VijayawadaCatalogDefaults.CITY,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleOrDeleteArea(areaId: String, delete: Boolean, active: Boolean = true): Result<Unit> {
        val path = "service_areas/$areaId"
        return try {
            requireUserId()
            val ref = db.collection("service_areas").document(areaId)
            if (delete) {
                ref.delete().await()
            } else {
                ref.update(mapOf("active" to active, "updatedAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddOffer(
        title: String,
        subtitle: String,
        code: String,
        discountPercent: Long,
        flatDiscountInr: Long,
        minOrderInr: Long,
        offerType: String
    ): Result<Unit> {
        val path = "offers"
        return try {
            requireUserId()
            val cleanCode = code.trim().uppercase().filter { it.isLetterOrDigit() }.take(24)
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.length >= 2) { "Offer title required" }
            require(cleanCode.length >= 3) { "Coupon code must be at least 3 characters" }
            val safeType = if (offerType in listOf("FIRST_BOOKING", "REFERRAL", "FESTIVAL", "GENERAL")) offerType else "GENERAL"
            db.collection("offers").document().set(
                mapOf(
                    "title" to cleanTitle,
                    "titleTelugu" to cleanTitle.take(100),
                    "subtitle" to subtitle.trim().take(180),
                    "code" to cleanCode,
                    "discountPercent" to discountPercent.coerceIn(0L, 90L),
                    "flatDiscountInr" to flatDiscountInr.coerceIn(0L, 5000L),
                    "minOrderInr" to minOrderInr.coerceIn(0L, 50000L),
                    "offerType" to safeType,
                    "active" to true,
                    "city" to VijayawadaCatalogDefaults.CITY,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteOffer(offerId: String): Result<Unit> {
        val path = "offers/$offerId"
        return try {
            requireUserId()
            db.collection("offers").document(offerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddWorker(name: String, phone: String, email: String, areas: List<String>): Result<Unit> {
        val path = "workers"
        return try {
            requireUserId()
            val cleanName = name.trim().take(80)
            val cleanPhone = phone.filter { it.isDigit() }.take(15)
            val cleanEmail = email.trim().lowercase().take(160)
            require(cleanName.length >= 2) { "Worker name required" }
            require(cleanPhone.length >= 10) { "Valid 10-digit phone required" }
            require(cleanEmail.contains("@")) { "Valid Google email required for worker login" }
            db.collection("workers").document().set(
                mapOf(
                    "name" to cleanName,
                    "phone" to cleanPhone,
                    "email" to cleanEmail,
                    "areas" to areas.take(20),
                    "active" to true,
                    "completedJobs" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteWorker(workerId: String): Result<Unit> {
        val path = "workers/$workerId"
        return try {
            requireUserId()
            db.collection("workers").document(workerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
