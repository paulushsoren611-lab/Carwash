package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class VehicleType(
    val code: String,
    val labelEn: String,
    val labelTe: String,
    val surchargeInr: Int
) {
    HATCHBACK("HATCHBACK", "Hatchback", "హ్యాచ్‌బ్యాక్", 0),
    SEDAN("SEDAN", "Sedan", "సెడాన్", 50),
    SUV("SUV", "SUV / MUV", "SUV / MUV", 100),
    LUXURY("LUXURY", "Luxury Car", "లగ్జరీ కారు", 200),
    BIKE("BIKE", "Bike / Scooter", "బైక్ / స్కూటర్", 0);

    companion object {
        fun fromCode(raw: String): VehicleType =
            entries.firstOrNull { it.code == raw } ?: HATCHBACK
    }
}

enum class PaymentMethod(
    val code: String,
    val labelEn: String,
    val labelTe: String,
    val isUpi: Boolean,
    val upiPackageHint: String?
) {
    UPI_GPAY("UPI_GPAY", "Google Pay (UPI)", "గూగుల్ పే (UPI)", true, "com.google.android.apps.nbu.paisa.user"),
    UPI_PHONEPE("UPI_PHONEPE", "PhonePe (UPI)", "ఫోన్‌పే (UPI)", true, "com.phonepe.app"),
    UPI_PAYTM("UPI_PAYTM", "Paytm (UPI)", "పేటీఎం (UPI)", true, "net.one97.paytm"),
    UPI_OTHER("UPI_OTHER", "Other UPI App", "ఇతర UPI యాప్", true, null),
    CASH_ON_SERVICE("CASH_ON_SERVICE", "Cash on Service", "సర్వీస్ వద్ద నగదు", false, null);

    companion object {
        fun fromCode(raw: String): PaymentMethod =
            entries.firstOrNull { it.code == raw } ?: CASH_ON_SERVICE
    }
}

enum class BookingStatus(val code: String, val stepIndex: Int) {
    BOOKING_CONFIRMED("BOOKING_CONFIRMED", 0),
    WORKER_ASSIGNED("WORKER_ASSIGNED", 1),
    WORKER_ON_THE_WAY("WORKER_ON_THE_WAY", 2),
    WASHING_STARTED("WASHING_STARTED", 3),
    WASHING_COMPLETED("WASHING_COMPLETED", 4),
    CANCELLED("CANCELLED", -1);

    fun nextWorkerStep(): BookingStatus? = when (this) {
        BOOKING_CONFIRMED -> WORKER_ASSIGNED
        WORKER_ASSIGNED -> WORKER_ON_THE_WAY
        WORKER_ON_THE_WAY -> WASHING_STARTED
        WASHING_STARTED -> WASHING_COMPLETED
        WASHING_COMPLETED, CANCELLED -> null
    }

    companion object {
        val activeFlowSteps = listOf(
            BOOKING_CONFIRMED,
            WORKER_ASSIGNED,
            WORKER_ON_THE_WAY,
            WASHING_STARTED,
            WASHING_COMPLETED
        )

        fun fromCode(raw: String): BookingStatus =
            entries.firstOrNull { it.code == raw } ?: BOOKING_CONFIRMED
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val preferredArea: String = "Patamata",
    val language: String = "en",
    val referralCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomerVehicle(
    @DocumentId val id: String = "",
    val label: String = "",
    val vehicleType: String = VehicleType.HATCHBACK.code,
    val registrationNumber: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedAddress(
    @DocumentId val id: String = "",
    val label: String = "",
    val area: String = "Patamata",
    val fullAddress: String = "",
    val landmark: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val bookingCode: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WashService(
    @DocumentId val id: String = "",
    val name: String = "",
    val nameTelugu: String = "",
    val description: String = "",
    val descriptionTelugu: String = "",
    val priceInr: Long = 199L,
    val durationMins: Long = 35L,
    val category: String = "CAR",
    val imageKey: String = "exterior",
    val available: Boolean = true,
    val popular: Boolean = true,
    val city: String = "Vijayawada",
    val sortOrder: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ServiceArea(
    @DocumentId val id: String = "",
    val name: String = "",
    val nameTelugu: String = "",
    val pincode: String = "",
    val active: Boolean = true,
    val city: String = "Vijayawada",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PromoOffer(
    @DocumentId val id: String = "",
    val title: String = "",
    val titleTelugu: String = "",
    val subtitle: String = "",
    val code: String = "",
    val discountPercent: Long = 0L,
    val flatDiscountInr: Long = 0L,
    val minOrderInr: Long = 0L,
    val offerType: String = "GENERAL",
    val active: Boolean = true,
    val city: String = "Vijayawada",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WashWorker(
    @DocumentId val id: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val workerUid: String = "",
    val areas: List<String> = emptyList(),
    val active: Boolean = true,
    val completedJobs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CarWashBooking(
    @DocumentId val id: String = "",
    val bookingCode: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val serviceId: String = "",
    val serviceName: String = "",
    val vehicleType: String = VehicleType.HATCHBACK.code,
    val vehicleNumber: String = "",
    val area: String = "Patamata",
    val doorstepAddress: String = "",
    val bookingDate: String = "",
    val timeSlot: String = "",
    val instructions: String = "",
    val basePriceInr: Long = 0L,
    val discountInr: Long = 0L,
    val couponCode: String = "",
    val totalPriceInr: Long = 0L,
    val paymentMethod: String = PaymentMethod.CASH_ON_SERVICE.code,
    val paymentStatus: String = "PAY_ON_SERVICE",
    val paymentReference: String = "",
    val status: String = BookingStatus.BOOKING_CONFIRMED.code,
    val workerId: String = "",
    val workerName: String = "",
    val workerPhone: String = "",
    val workerEmail: String = "",
    val rating: Long = 0L,
    val reviewText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object VijayawadaCatalogDefaults {
    const val CITY = "Vijayawada"
    const val ADMIN_BOOTSTRAP_EMAIL = "paulushsoren611@gmail.com"
    const val SUPPORT_WHATSAPP_NUMBER = "919848012345"
    const val SUPPORT_DISPLAY_PHONE = "+91 98480 12345"
    const val BUSINESS_UPI_ID = "pmscarwashvja@upi"
    const val BUSINESS_UPI_NAME = "PMS Car Wash Vijayawada"

    val timeSlots = listOf(
        "7:00 AM - 8:30 AM",
        "9:00 AM - 10:30 AM",
        "11:00 AM - 12:30 PM",
        "2:00 PM - 3:30 PM",
        "4:00 PM - 5:30 PM",
        "6:00 PM - 7:30 PM"
    )

    val defaultServices = listOf(
        WashService(
            id = "svc_exterior_wash",
            name = "Exterior Car Wash",
            nameTelugu = "ఎక్స్‌టీరియర్ కార్ వాష్",
            description = "High-pressure snow foam wash, wheel arch rinse, tyre dressing & streak-free microfiber dry.",
            descriptionTelugu = "హై-ప్రెషర్ స్నో ఫోమ్ వాష్, టైర్ పాలిష్ & మైక్రోఫైబర్ డ్రై.",
            priceInr = 199L,
            durationMins = 35L,
            category = "CAR",
            imageKey = "exterior",
            available = true,
            popular = true,
            city = CITY,
            sortOrder = 1L
        ),
        WashService(
            id = "svc_interior_clean",
            name = "Interior Car Cleaning",
            nameTelugu = "ఇంటీరియర్ కార్ క్లీనింగ్",
            description = "Deep vacuuming, dashboard polish, AC vent sanitization, mat wash & fresh fragrance.",
            descriptionTelugu = "డీప్ వాక్యూమింగ్, డాష్‌బోర్డ్ పాలిష్, మ్యాట్ వాష్ & ఫ్రెష్ సువాసన.",
            priceInr = 299L,
            durationMins = 45L,
            category = "CAR",
            imageKey = "interior",
            available = true,
            popular = true,
            city = CITY,
            sortOrder = 2L
        ),
        WashService(
            id = "svc_complete_wash",
            name = "Complete Car Wash",
            nameTelugu = "కంప్లీట్ కార్ వాష్",
            description = "Full snow foam exterior wash plus complete interior vacuuming, dashboard & glass shine.",
            descriptionTelugu = "పూర్తి ఫోమ్ ఎక్స్‌టీరియర్ వాష్ + ఇంటీరియర్ వాక్యూమ్ & గ్లాస్ షైన్.",
            priceInr = 399L,
            durationMins = 60L,
            category = "CAR",
            imageKey = "complete",
            available = true,
            popular = true,
            city = CITY,
            sortOrder = 3L
        ),
        WashService(
            id = "svc_premium_detailing",
            name = "Premium Car Detailing",
            nameTelugu = "ప్రీమియం కార్ డీటైలింగ్",
            description = "Showroom rub-polishing, ceramic wax gloss shield, seat shampooing & alloy restoration.",
            descriptionTelugu = "షోరూమ్ పాలిషింగ్, సిరామిక్ వాక్స్ కోటింగ్, సీట్ షాంపూయింగ్ & అలాయ్ షైన్.",
            priceInr = 999L,
            durationMins = 120L,
            category = "DETAILING",
            imageKey = "detailing",
            available = true,
            popular = true,
            city = CITY,
            sortOrder = 4L
        ),
        WashService(
            id = "svc_bike_wash",
            name = "Bike Washing",
            nameTelugu = "బైక్ వాషింగ్",
            description = "Foam pressure wash for bikes & scooters, chain-area degrease, chrome polish & seat wipe.",
            descriptionTelugu = "బైక్ & స్కూటర్లకు ఫోమ్ వాష్, క్రోమ్ పాలిష్ & సీట్ క్లీనింగ్.",
            priceInr = 99L,
            durationMins = 25L,
            category = "BIKE",
            imageKey = "bike",
            available = true,
            popular = true,
            city = CITY,
            sortOrder = 5L
        )
    )

    val defaultAreas = listOf(
        ServiceArea(id = "area_patamata", name = "Patamata", nameTelugu = "పటమట", pincode = "520010", active = true, city = CITY),
        ServiceArea(id = "area_benz_circle", name = "Benz Circle", nameTelugu = "బెంజ్ సర్కిల్", pincode = "520010", active = true, city = CITY),
        ServiceArea(id = "area_auto_nagar", name = "Auto Nagar", nameTelugu = "ఆటో నగర్", pincode = "520007", active = true, city = CITY),
        ServiceArea(id = "area_moghalrajpuram", name = "Moghalrajpuram", nameTelugu = "మొఘల్‌రాజపురం", pincode = "520010", active = true, city = CITY),
        ServiceArea(id = "area_governorpet", name = "Governorpet", nameTelugu = "గవర్నర్‌పేట", pincode = "520002", active = true, city = CITY),
        ServiceArea(id = "area_labbipet", name = "Labbipet", nameTelugu = "లబ్బీపేట", pincode = "520010", active = true, city = CITY),
        ServiceArea(id = "area_bhavanipuram", name = "Bhavanipuram", nameTelugu = "భవానీపురం", pincode = "520012", active = true, city = CITY),
        ServiceArea(id = "area_kanuru", name = "Kanuru", nameTelugu = "కానూరు", pincode = "520007", active = true, city = CITY),
        ServiceArea(id = "area_poranki", name = "Poranki", nameTelugu = "పోరంకి", pincode = "521137", active = true, city = CITY),
        ServiceArea(id = "area_ramavarappadu", name = "Ramavarappadu", nameTelugu = "రామవరప్పాడు", pincode = "521108", active = true, city = CITY),
        ServiceArea(id = "area_gunadala", name = "Gunadala", nameTelugu = "గుణదల", pincode = "520004", active = true, city = CITY),
        ServiceArea(id = "area_enikepadu", name = "Enikepadu", nameTelugu = "ఎనికేపాడు", pincode = "521108", active = true, city = CITY)
    )

    val defaultOffers = listOf(
        PromoOffer(
            id = "offer_first50",
            title = "Flat ₹50 Off First Doorstep Wash",
            titleTelugu = "మొదటి డోర్‌స్టెప్ వాష్‌పై ₹50 తగ్గింపు",
            subtitle = "Valid on car wash orders ₹199+ across Vijayawada",
            code = "FIRST50",
            discountPercent = 0L,
            flatDiscountInr = 50L,
            minOrderInr = 199L,
            offerType = "FIRST_BOOKING",
            active = true,
            city = CITY
        ),
        PromoOffer(
            id = "offer_vja20",
            title = "20% Off Complete & Detailing",
            titleTelugu = "కంప్లీట్ & డీటైలింగ్‌పై 20% తగ్గింపు",
            subtitle = "Save big on full interior + exterior showroom shine",
            code = "VJA20",
            discountPercent = 20L,
            flatDiscountInr = 0L,
            minOrderInr = 399L,
            offerType = "FESTIVAL",
            active = true,
            city = CITY
        ),
        PromoOffer(
            id = "offer_refer75",
            title = "Refer a Vijayawada Friend — ₹75 Off",
            titleTelugu = "స్నేహితుడిని రెఫర్ చేయండి — ₹75 తగ్గింపు",
            subtitle = "Both you and your friend get ₹75 off doorstep wash",
            code = "REFER75",
            discountPercent = 0L,
            flatDiscountInr = 75L,
            minOrderInr = 299L,
            offerType = "REFERRAL",
            active = true,
            city = CITY
        )
    )
}
