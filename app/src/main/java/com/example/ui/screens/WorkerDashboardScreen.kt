package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDashboardScreen(
    workerEmail: String,
    language: AppLanguage,
    assignedBookings: List<CarWashBooking>,
    onBack: () -> Unit,
    onAdvanceStatus: (CarWashBooking, Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Worker Dashboard", fontWeight = FontWeight.Bold)
                        Text(workerEmail, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("worker_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TealPrimary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (assignedBookings.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = TealContainer.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(Icons.Filled.Build, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("No Assigned Doorstep Jobs Yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "When the Vijayawada Admin assigns a booking to $workerEmail, customer details, doorstep address, and live job controls will appear here immediately.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(assignedBookings, key = { it.id.ifBlank { it.bookingCode } }) { booking ->
                    WorkerJobCard(
                        booking = booking,
                        language = language,
                        onNavigateMaps = {
                            PmsExternalIntents.openVijayawadaMaps(context, "${booking.doorstepAddress}, ${booking.area}")
                        },
                        onCallCustomer = {
                            PmsExternalIntents.openDialer(context, booking.customerPhone)
                        },
                        onWhatsAppCustomer = {
                            PmsExternalIntents.openWhatsAppToNumber(
                                context,
                                booking.customerPhone,
                                "Hello ${booking.customerName}, I am your PMS Car Wash Vijayawada technician assigned for booking ${booking.bookingCode}."
                            )
                        },
                        onAdvanceStatus = { cashCollected ->
                            onAdvanceStatus(booking, cashCollected)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkerJobCard(
    booking: CarWashBooking,
    language: AppLanguage,
    onNavigateMaps: () -> Unit,
    onCallCustomer: () -> Unit,
    onWhatsAppCustomer: () -> Unit,
    onAdvanceStatus: (Boolean) -> Unit
) {
    val currentStatus = BookingStatus.fromCode(booking.status)
    val nextStep = currentStatus.nextWorkerStep()
    val isCashOnService = booking.paymentMethod == PaymentMethod.CASH_ON_SERVICE.code
    var cashCollected by remember(booking.id) { mutableStateOf(false) }

    val nextActionLabel = when (nextStep) {
        BookingStatus.WORKER_ASSIGNED -> "Accept Assigned Job"
        BookingStatus.WORKER_ON_THE_WAY -> "Start Travel (On The Way)"
        BookingStatus.WASHING_STARTED -> "Start Doorstep Washing"
        BookingStatus.WASHING_COMPLETED -> "Mark Washing Completed"
        else -> null
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .testTag("worker_job_${booking.bookingCode}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(booking.serviceName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${booking.bookingCode} • ${booking.bookingDate} (${booking.timeSlot})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("₹${booking.totalPriceInr}", style = MaterialTheme.typography.titleLarge, color = TealPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BookingStatusPill(booking.status, language)
                PaymentStatusPill(booking.paymentStatus, language)
            }
            Spacer(Modifier.height(12.dp))
            BookingProgressStepper(booking.status, language)

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            Text("Customer: ${booking.customerName} (+91 ${booking.customerPhone})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("${booking.vehicleType} • ${booking.vehicleNumber}", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("${booking.area}, Vijayawada — ${booking.doorstepAddress}", style = MaterialTheme.typography.bodySmall)
            }
            if (booking.instructions.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text("Note: ${booking.instructions}", style = MaterialTheme.typography.labelSmall, color = TealDeep)
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onNavigateMaps, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Maps", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(onClick = onCallCustomer, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Call", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(onClick = onWhatsAppCustomer, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Chat", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (nextStep == BookingStatus.WASHING_COMPLETED && isCashOnService && booking.paymentStatus != "PAID") {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = cashCollected, onCheckedChange = { cashCollected = it })
                    Text("Cash ₹${booking.totalPriceInr} collected from customer", style = MaterialTheme.typography.bodySmall)
                }
            }

            if (nextActionLabel != null) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onAdvanceStatus(cashCollected) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (nextStep == BookingStatus.WASHING_COMPLETED) EmeraldSuccess else TealPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("worker_advance_${booking.bookingCode}")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(nextActionLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
