package com.example.ui.localization

enum class AppLanguage(val code: String, val displayLabel: String) {
    ENGLISH("en", "EN"),
    TELUGU("te", "తెలుగు");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

object PmsCopy {
    fun t(lang: AppLanguage, en: String, te: String): String =
        if (lang == AppLanguage.TELUGU) te else en

    fun brandName(lang: AppLanguage): String =
        t(lang, "PMS Car Wash Vijayawada", "PMS కార్ వాష్ విజయవాడ")

    fun tagline(lang: AppLanguage): String =
        t(lang, "Premium Doorstep Car & Bike Wash", "విజయవాడలో డోర్‌స్టెప్ కార్ & బైక్ వాష్")

    fun welcome(lang: AppLanguage, name: String): String {
        val firstName = name.trim().substringBefore(" ").ifBlank { t(lang, "Guest", "అతిథి") }
        return t(lang, "Namaskaram, $firstName!", "నమస్కారం, $firstName!")
    }

    fun vijayawadaOnly(lang: AppLanguage): String =
        t(lang, "Serving Vijayawada Only", "విజయవాడలో మాత్రమే సేవలు")

    fun navHome(lang: AppLanguage) = t(lang, "Home", "హోమ్")
    fun navBook(lang: AppLanguage) = t(lang, "Book", "బుక్")
    fun navBookings(lang: AppLanguage) = t(lang, "Bookings", "బుకింగ్స్")
    fun navOffers(lang: AppLanguage) = t(lang, "Offers", "ఆఫర్లు")
    fun navProfile(lang: AppLanguage) = t(lang, "Profile", "ప్రొఫైల్")

    fun searchServicesHint(lang: AppLanguage) =
        t(lang, "Search car wash, detailing, bike wash...", "కార్ వాష్, డీటైలింగ్, బైక్ వాష్ వెతకండి...")

    fun popularServices(lang: AppLanguage) = t(lang, "Popular Services", "ప్రజాదరణ పొందిన సేవలు")
    fun allServices(lang: AppLanguage) = t(lang, "Our Wash Packages", "మా వాష్ ప్యాకేజీలు")
    fun upcomingBookings(lang: AppLanguage) = t(lang, "Upcoming Wash", "రాబోయే వాష్")
    fun bookNow(lang: AppLanguage) = t(lang, "Book Now", "బుక్ చేయండి")
    fun startingAt(lang: AppLanguage) = t(lang, "Starting at", "ప్రారంభ ధర")
    fun confirmBooking(lang: AppLanguage) = t(lang, "Confirm Booking", "బుకింగ్ నిర్ధారించండి")
    fun selectLocality(lang: AppLanguage) = t(lang, "Select Vijayawada Area", "విజయవాడ ప్రాంతాన్ని ఎంచుకోండి")

    fun statusLabel(lang: AppLanguage, status: String): String = when (status) {
        "BOOKING_CONFIRMED" -> t(lang, "Booking Confirmed", "బుకింగ్ నిర్ధారించబడింది")
        "WORKER_ASSIGNED" -> t(lang, "Worker Assigned", "వర్కర్ కేటాయించబడ్డారు")
        "WORKER_ON_THE_WAY" -> t(lang, "Worker On The Way", "వర్కర్ దారిలో ఉన్నారు")
        "WASHING_STARTED" -> t(lang, "Washing Started", "వాషింగ్ ప్రారంభమైంది")
        "WASHING_COMPLETED" -> t(lang, "Washing Completed", "వాషింగ్ పూర్తయింది")
        "CANCELLED" -> t(lang, "Cancelled", "రద్దు చేయబడింది")
        else -> status
    }

    fun paymentStatusLabel(lang: AppLanguage, status: String): String = when (status) {
        "PENDING_VERIFICATION" -> t(lang, "Awaiting UPI Confirmation", "UPI నిర్ధారణ పెండింగ్")
        "PAY_ON_SERVICE" -> t(lang, "Pay Cash on Service", "సర్వీస్ వద్ద నగదు")
        "PAID" -> t(lang, "Payment Verified", "చెల్లింపు పూర్తయింది")
        "FAILED" -> t(lang, "Payment Failed", "చెల్లింపు విఫలమైంది")
        else -> status
    }
}
