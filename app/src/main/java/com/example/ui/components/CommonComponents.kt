package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BookingStatus
import com.example.data.CarWashBooking
import com.example.data.PaymentMethod
import com.example.data.VijayawadaCatalogDefaults
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.PmsCopy
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.TealBright
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarmGoldContainer

@DrawableRes
fun serviceDrawableRes(imageKey: String): Int = when (imageKey) {
    "interior" -> R.drawable.img_interior_clean_1797078656850
    "detailing" -> R.drawable.img_premium_detailing_1797078658590
    "bike" -> R.drawable.img_bike_wash_1797078659619
    "complete" -> R.drawable.img_hero_car_wash_1797078656504
    else -> R.drawable.img_hero_car_wash_1797078656504
}

@Composable
fun BookingStatusPill(status: String, lang: AppLanguage) {
    val (bg, fg) = when (status) {
        BookingStatus.WASHING_COMPLETED.code -> EmeraldContainer to EmeraldSuccess
        BookingStatus.CANCELLED.code -> CrimsonContainer to CrimsonError
        BookingStatus.WASHING_STARTED.code, BookingStatus.WORKER_ON_THE_WAY.code -> WarmGoldContainer to Color(0xFF92400E)
        else -> TealContainer to TealPrimary
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = Modifier
    ) {
        Text(
            text = PmsCopy.statusLabel(lang, status),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PaymentStatusPill(paymentStatus: String, lang: AppLanguage) {
    val (bg, fg) = when (paymentStatus) {
        "PAID" -> EmeraldContainer to EmeraldSuccess
        "FAILED" -> CrimsonContainer to CrimsonError
        "PENDING_VERIFICATION" -> WarmGoldContainer to Color(0xFF92400E)
        else -> TealContainer to TealPrimary
    }
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Text(
            text = PmsCopy.paymentStatusLabel(lang, paymentStatus),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun BookingProgressStepper(currentStatusCode: String, lang: AppLanguage) {
    val status = BookingStatus.fromCode(currentStatusCode)
    if (status == BookingStatus.CANCELLED) {
        Surface(
            color = CrimsonContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(12.dp)
            ) {
                Icon(Icons.Filled.Close, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = PmsCopy.t(lang, "This booking was cancelled.", "ఈ బుకింగ్ రద్దు చేయబడింది."),
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonError,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        return
    }

    val currentIdx = status.stepIndex
    val labels = listOf(
        PmsCopy.t(lang, "Confirmed", "నిర్ధారణ"),
        PmsCopy.t(lang, "Assigned", "కేటాయింపు"),
        PmsCopy.t(lang, "On Way", "దారిలో"),
        PmsCopy.t(lang, "Washing", "వాషింగ్"),
        PmsCopy.t(lang, "Done", "పూర్తి")
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            labels.indices.forEach { idx ->
                val done = idx <= currentIdx
                val isCurrent = idx == currentIdx
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (done) TealPrimary else MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            width = if (isCurrent) 2.dp else 0.dp,
                            color = if (isCurrent) TealBright else Color.Transparent,
                            shape = CircleShape
                        )
                ) {
                    if (done) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (idx < labels.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                if (idx < currentIdx) TealPrimary else MaterialTheme.colorScheme.surfaceVariant
                            )
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEachIndexed { idx, label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (idx == currentIdx) FontWeight.Bold else FontWeight.Normal,
                    color = if (idx <= currentIdx) TealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun LanguageToggleChip(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onToggle)
    ) {
        Text(
            text = if (language == AppLanguage.ENGLISH) "EN | తె" else "తె | EN",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

// --- EXTERNAL REAL ANDROID INTENTS ---

object PmsExternalIntents {
    fun openWhatsAppSupport(context: Context, prefillMessage: String): Boolean {
        val encoded = Uri.encode(prefillMessage)
        val uri = Uri.parse("https://wa.me/${VijayawadaCatalogDefaults.SUPPORT_WHATSAPP_NUMBER}?text=$encoded")
        return launchViewIntent(context, uri)
    }

    fun openWhatsAppToNumber(context: Context, phoneDigits: String, message: String): Boolean {
        val clean = phoneDigits.filter { it.isDigit() }
        val numberWithCountry = if (clean.length == 10) "91$clean" else clean
        val uri = Uri.parse("https://wa.me/$numberWithCountry?text=${Uri.encode(message)}")
        return launchViewIntent(context, uri)
    }

    fun openDialer(context: Context, phone: String): Boolean {
        val clean = phone.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }

    fun openVijayawadaMaps(context: Context, addressQuery: String): Boolean {
        val fullQuery = Uri.encode("$addressQuery, Vijayawada, Andhra Pradesh")
        val geoUri = Uri.parse("geo:16.5062,80.6480?q=$fullQuery")
        if (launchViewIntent(context, geoUri)) return true
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$fullQuery")
        return launchViewIntent(context, webUri)
    }

    fun buildUpiPaymentIntent(booking: CarWashBooking, method: PaymentMethod): Intent {
        val uri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", VijayawadaCatalogDefaults.BUSINESS_UPI_ID)
            .appendQueryParameter("pn", VijayawadaCatalogDefaults.BUSINESS_UPI_NAME)
            .appendQueryParameter("tr", booking.bookingCode)
            .appendQueryParameter("tn", "${booking.serviceName} - ${booking.bookingCode}")
            .appendQueryParameter("am", "${booking.totalPriceInr}.00")
            .appendQueryParameter("cu", "INR")
            .build()
        return Intent(Intent.ACTION_VIEW, uri).apply {
            if (!method.upiPackageHint.isNullOrBlank()) {
                setPackage(method.upiPackageHint)
            }
        }
    }

    fun buildGenericUpiIntent(booking: CarWashBooking): Intent {
        val uri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", VijayawadaCatalogDefaults.BUSINESS_UPI_ID)
            .appendQueryParameter("pn", VijayawadaCatalogDefaults.BUSINESS_UPI_NAME)
            .appendQueryParameter("tr", booking.bookingCode)
            .appendQueryParameter("tn", "${booking.serviceName} - ${booking.bookingCode}")
            .appendQueryParameter("am", "${booking.totalPriceInr}.00")
            .appendQueryParameter("cu", "INR")
            .build()
        return Intent.createChooser(Intent(Intent.ACTION_VIEW, uri), "Pay ₹${booking.totalPriceInr} via UPI")
    }

    fun shareBookingInvoice(context: Context, booking: CarWashBooking) {
        val invoiceText = buildString {
            appendLine("===============================")
            appendLine("   PMS CAR WASH VIJAYAWADA")
            appendLine("   Doorstep Car & Bike Care")
            appendLine("===============================")
            appendLine("Booking ID : ${booking.bookingCode}")
            appendLine("Status     : ${booking.status.replace('_', ' ')}")
            appendLine("Customer   : ${booking.customerName} (${booking.customerPhone})")
            appendLine("Service    : ${booking.serviceName}")
            appendLine("Vehicle    : ${booking.vehicleType} - ${booking.vehicleNumber}")
            appendLine("Locality   : ${booking.area}, Vijayawada")
            appendLine("Address    : ${booking.doorstepAddress}")
            appendLine("Schedule   : ${booking.bookingDate} | ${booking.timeSlot}")
            appendLine("-------------------------------")
            appendLine("Base Price : ₹${booking.basePriceInr}")
            if (booking.discountInr > 0L) {
                appendLine("Discount   : -₹${booking.discountInr} (${booking.couponCode})")
            }
            appendLine("TOTAL      : ₹${booking.totalPriceInr}")
            appendLine("Payment    : ${booking.paymentMethod.replace('_', ' ')} (${booking.paymentStatus.replace('_', ' ')})")
            if (booking.paymentReference.isNotBlank()) {
                appendLine("UPI Ref    : ${booking.paymentReference}")
            }
            appendLine("===============================")
            appendLine("Thank you for choosing PMS Car Wash Vijayawada!")
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Invoice ${booking.bookingCode} - PMS Car Wash Vijayawada")
            putExtra(Intent.EXTRA_TEXT, invoiceText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, "Share Invoice"))
        }
    }

    fun shareReferral(context: Context, referralCode: String) {
        val msg = "Book a spotless doorstep car or bike wash in Vijayawada with PMS Car Wash Vijayawada! Use my code $referralCode or REFER75 for ₹75 OFF."
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, msg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, "Refer a Friend"))
        }
    }

    private fun launchViewIntent(context: Context, uri: Uri): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }
}
