package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BookingStatus
import com.example.data.CarWashBooking
import com.example.data.PaymentMethod
import com.example.ui.components.BookingProgressStepper
import com.example.ui.components.BookingStatusPill
import com.example.ui.components.PaymentStatusPill
import com.example.ui.components.PmsExternalIntents
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.PmsCopy
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WarmGold
import com.example.viewmodel.UiState

@Composable
fun BookingsTrackingScreen(
    bookingsState: UiState<List<CarWashBooking>>,
    language: AppLanguage,
    onBookNow: () -> Unit,
    onCancelBooking: (String) -> Unit,
    onSubmitReview: (String, Int, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var showUpcoming by remember { mutableStateOf(true) }
    var cancelTarget by remember { mutableStateOf<CarWashBooking?>(null) }
    var reviewTarget by remember { mutableStateOf<CarWashBooking?>(null) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(top = 16.dp, bottom = 8.dp)
        ) {
            Text(
                text = PmsCopy.t(language, "My Bookings & Tracking", "నా బుకింగ్స్ & ట్రాకింగ్"),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = showUpcoming,
                    onClick = { showUpcoming = true },
                    label = { Text(PmsCopy.t(language, "Upcoming & Live", "రాబోయే & లైవ్")) },
                    modifier = Modifier.testTag("tab_upcoming_bookings")
                )
                FilterChip(
                    selected = !showUpcoming,
                    onClick = { showUpcoming = false },
                    label = { Text(PmsCopy.t(language, "History", "చరిత్ర")) },
                    modifier = Modifier.testTag("tab_history_bookings")
                )
            }
        }

        when (bookingsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = TealPrimary)
                }
            }
            is UiState.Error -> {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .padding(vertical = 16.dp)
                ) {
                    Text(
                        text = bookingsState.message,
                        color = CrimsonError,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            is UiState.Success -> {
                val filtered = remember(bookingsState.data, showUpcoming) {
                    bookingsState.data.filter { b ->
                        val terminal = b.status == BookingStatus.WASHING_COMPLETED.code ||
                            b.status == BookingStatus.CANCELLED.code
                        if (showUpcoming) !terminal else terminal
                    }
                }

                if (filtered.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(TealContainer)
                            ) {
                                Icon(
                                    Icons.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = TealPrimary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = if (showUpcoming) {
                                    PmsCopy.t(language, "No upcoming washes scheduled", "రాబోయే వాష్ బుకింగ్స్ లేవు")
                                } else {
                                    PmsCopy.t(language, "No past bookings yet", "పాత బుకింగ్స్ ఇంకా లేవు")
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = PmsCopy.t(
                                    language,
                                    "Book a doorstep snow-foam wash anywhere in Vijayawada starting at ₹99.",
                                    "విజయవాడలో ₹99 నుండి డోర్‌స్టెప్ వాష్ బుక్ చేయండి."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = onBookNow,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                            ) {
                                Text(PmsCopy.bookNow(language), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.id.ifBlank { it.bookingCode } }) { booking ->
                            BookingTrackingCard(
                                booking = booking,
                                language = language,
                                onCancelClick = { cancelTarget = booking },
                                onReviewClick = { reviewTarget = booking },
                                onShareInvoice = { PmsExternalIntents.shareBookingInvoice(context, booking) },
                                onPayUpiClick = {
                                    val method = PaymentMethod.fromCode(booking.paymentMethod)
                                    val launched = runCatching {
                                        context.startActivity(PmsExternalIntents.buildUpiPaymentIntent(booking, method))
                                        true
                                    }.getOrElse {
                                        runCatching {
                                            context.startActivity(PmsExternalIntents.buildGenericUpiIntent(booking))
                                            true
                                        }.getOrDefault(false)
                                    }
                                    if (!launched) {
                                        onShowMessage("No UPI app found on this device. You can pay via UPI or Cash on arrival.")
                                    }
                                },
                                onCallWorker = {
                                    if (booking.workerPhone.isNotBlank()) {
                                        PmsExternalIntents.openDialer(context, booking.workerPhone)
                                    }
                                },
                                onWhatsAppSupport = {
                                    PmsExternalIntents.openWhatsAppSupport(
                                        context,
                                        "Hi PMS Car Wash Vijayawada! Need help with Booking ${booking.bookingCode} (${booking.serviceName})."
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Cancel Confirmation Dialog
    val pendingCancel = cancelTarget
    if (pendingCancel != null) {
        AlertDialog(
            onDismissRequest = { cancelTarget = null },
            title = { Text(PmsCopy.t(language, "Cancel Booking?", "బుకింగ్ రద్దు చేయాలా?")) },
            text = {
                Text("Cancel ${pendingCancel.serviceName} (${pendingCancel.bookingCode}) scheduled on ${pendingCancel.bookingDate}?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelBooking(pendingCancel.id)
                        cancelTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) {
                    Text(PmsCopy.t(language, "Yes, Cancel", "అవును, రద్దు చేయి"))
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelTarget = null }) {
                    Text(PmsCopy.t(language, "Keep Booking", "ఉంచు"))
                }
            }
        )
    }

    // Customer Review Dialog
    val pendingReview = reviewTarget
    if (pendingReview != null) {
        var stars by remember { mutableIntStateOf(5) }
        var feedback by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            title = { Text(PmsCopy.t(language, "Rate Your Wash", "మీ వాష్‌కు రేటింగ్ ఇవ్వండి"), fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("${pendingReview.serviceName} • ${pendingReview.bookingCode}", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { value ->
                            IconButton(onClick = { stars = value }) {
                                Icon(
                                    imageVector = if (value <= stars) Icons.Filled.Star else Icons.Filled.StarOutline,
                                    contentDescription = "$value stars",
                                    tint = WarmGold,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = feedback,
                        onValueChange = { feedback = it.take(400) },
                        label = { Text(PmsCopy.t(language, "Share your experience", "మీ అభిప్రాయం రాయండి")) },
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitReview(pendingReview.id, stars, feedback)
                        reviewTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) {
                    Text(PmsCopy.t(language, "Submit Review", "సమర్పించండి"))
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewTarget = null }) {
                    Text(PmsCopy.t(language, "Later", "తర్వాత"))
                }
            }
        )
    }
}

@Composable
private fun BookingTrackingCard(
    booking: CarWashBooking,
    language: AppLanguage,
    onCancelClick: () -> Unit,
    onReviewClick: () -> Unit,
    onShareInvoice: () -> Unit,
    onPayUpiClick: () -> Unit,
    onCallWorker: () -> Unit,
    onWhatsAppSupport: () -> Unit
) {
    val canCancel = booking.status == BookingStatus.BOOKING_CONFIRMED.code ||
        booking.status == BookingStatus.WORKER_ASSIGNED.code
    val canRate = booking.status == BookingStatus.WASHING_COMPLETED.code && booking.rating == 0L
    val isPendingUpi = PaymentMethod.fromCode(booking.paymentMethod).isUpi &&
        booking.paymentStatus == "PENDING_VERIFICATION" &&
        booking.status != BookingStatus.CANCELLED.code

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .testTag("booking_card_${booking.bookingCode}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.serviceName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${booking.bookingCode} • ${booking.bookingDate} (${booking.timeSlot})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "₹${booking.totalPriceInr}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TealPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BookingStatusPill(booking.status, language)
                PaymentStatusPill(booking.paymentStatus, language)
            }

            Spacer(Modifier.height(14.dp))
            BookingProgressStepper(booking.status, language)

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("${booking.vehicleType} • ${booking.vehicleNumber}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("${booking.area}, Vijayawada — ${booking.doorstepAddress}", style = MaterialTheme.typography.bodySmall)
            }

            if (booking.workerName.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = TealContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Technician: ${booking.workerName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (booking.workerPhone.isNotBlank()) {
                                    Text(booking.workerPhone, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        if (booking.workerPhone.isNotBlank()) {
                            IconButton(onClick = onCallWorker) {
                                Icon(Icons.Filled.Call, contentDescription = "Call Technician", tint = TealPrimary)
                            }
                        }
                    }
                }
            }

            if (booking.rating > 0L) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(booking.rating.toInt()) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = WarmGold, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = booking.reviewText.ifBlank { "Rated ${booking.rating}/5" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onShareInvoice,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Invoice", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onWhatsAppSupport,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Help", style = MaterialTheme.typography.labelMedium)
                }
                if (canCancel) {
                    OutlinedButton(
                        onClick = onCancelClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Cancel, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cancel", color = CrimsonError, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (isPendingUpi) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onPayUpiClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open UPI App to Pay ₹${booking.totalPriceInr}", fontWeight = FontWeight.Bold)
                }
            }

            if (canRate) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onReviewClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WarmGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(PmsCopy.t(language, "Rate & Review Wash", "రేటింగ్ & రివ్యూ ఇవ్వండి"), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
