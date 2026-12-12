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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BookingStatus
import com.example.data.CarWashBooking
import com.example.data.PromoOffer
import com.example.data.ServiceArea
import com.example.data.UserProfile
import com.example.data.WashService
import com.example.data.WashWorker
import com.example.ui.components.BookingStatusPill
import com.example.ui.components.PaymentStatusPill
import com.example.ui.localization.AppLanguage
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WarmGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class AdminTab(val label: String) {
    BOOKINGS("Bookings"),
    SERVICES("Services & ₹"),
    WORKERS("Workers"),
    AREAS_OFFERS("Areas & Offers"),
    CUSTOMERS("Customers")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    language: AppLanguage,
    bookings: List<CarWashBooking>,
    services: List<WashService>,
    areas: List<ServiceArea>,
    offers: List<PromoOffer>,
    workers: List<WashWorker>,
    customers: List<UserProfile>,
    onBack: () -> Unit,
    onSeedDefaults: () -> Unit,
    onAssignWorker: (CarWashBooking, WashWorker) -> Unit,
    onUpdateBookingStatus: (CarWashBooking, BookingStatus, String?) -> Unit,
    onSaveService: (String?, String, String, String, Long, Long, String, String, Boolean) -> Unit,
    onDeleteService: (String) -> Unit,
    onAddArea: (String, String, String) -> Unit,
    onToggleArea: (String, Boolean) -> Unit,
    onDeleteArea: (String) -> Unit,
    onAddOffer: (String, String, String, Long, Long, Long, String) -> Unit,
    onDeleteOffer: (String) -> Unit,
    onAddWorker: (String, String, String, List<String>) -> Unit,
    onDeleteWorker: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableStateOf(AdminTab.BOOKINGS) }
    var assignWorkerBooking by remember { mutableStateOf<CarWashBooking?>(null) }
    var statusTargetBooking by remember { mutableStateOf<CarWashBooking?>(null) }
    var editServiceTarget by remember { mutableStateOf<WashService?>(null) }
    var showCreateServiceDialog by remember { mutableStateOf(false) }
    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var showAddAreaDialog by remember { mutableStateOf(false) }
    var showAddOfferDialog by remember { mutableStateOf(false) }

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val todaysCount = remember(bookings, todayStr) { bookings.count { it.bookingDate == todayStr } }
    val completedCount = remember(bookings) { bookings.count { it.status == BookingStatus.WASHING_COMPLETED.code } }
    val pendingCount = remember(bookings) {
        bookings.count { it.status != BookingStatus.WASHING_COMPLETED.code && it.status != BookingStatus.CANCELLED.code }
    }
    val totalRevenue = remember(bookings) {
        bookings.filter { it.status != BookingStatus.CANCELLED.code }.sumOf { it.totalPriceInr }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Admin Dashboard", fontWeight = FontWeight.Bold)
                        Text("PMS Car Wash Vijayawada", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onSeedDefaults) {
                        Icon(Icons.Filled.Sync, contentDescription = "Sync Default Vijayawada Catalog", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TealDeep,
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
            // KPI Metric Cards Row
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item { KpiCard("Total Bookings", "${bookings.size}", TealPrimary) }
                    item { KpiCard("Today", "$todaysCount", TealDeep) }
                    item { KpiCard("Pending", "$pendingCount", WarmGold) }
                    item { KpiCard("Completed", "$completedCount", EmeraldSuccess) }
                    item { KpiCard("Revenue", "₹$totalRevenue", TealPrimary) }
                }
            }

            // Section Selector Tabs
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(AdminTab.entries) { tab ->
                        FilterChip(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            when (selectedTab) {
                AdminTab.BOOKINGS -> {
                    if (bookings.isEmpty()) {
                        item {
                            EmptyAdminCard("No bookings received yet. Customer bookings across Vijayawada will appear here live.")
                        }
                    } else {
                        items(bookings, key = { it.id.ifBlank { it.bookingCode } }) { b ->
                            AdminBookingCard(
                                booking = b,
                                language = language,
                                onAssignWorkerClick = { assignWorkerBooking = b },
                                onChangeStatusClick = { statusTargetBooking = b },
                                onVerifyPaymentClick = {
                                    onUpdateBookingStatus(b, BookingStatus.fromCode(b.status), "PAID")
                                },
                                onRejectClick = {
                                    onUpdateBookingStatus(b, BookingStatus.CANCELLED, null)
                                }
                            )
                        }
                    }
                }

                AdminTab.SERVICES -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Manage Services & INR Pricing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Button(
                                onClick = { showCreateServiceDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Service")
                            }
                        }
                    }
                    items(services, key = { it.id.ifBlank { it.name } }) { svc ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(svc.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("₹${svc.priceInr} • ${svc.durationMins} mins • ${svc.category}", style = MaterialTheme.typography.bodySmall, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = if (svc.available) "Available" else "Paused",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (svc.available) EmeraldSuccess else CrimsonError
                                    )
                                }
                                Row {
                                    IconButton(onClick = { editServiceTarget = svc }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit Service", tint = TealPrimary)
                                    }
                                    IconButton(onClick = { if (svc.id.isNotBlank()) onDeleteService(svc.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete Service", tint = CrimsonError)
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.WORKERS -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Wash Technicians (${workers.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Button(
                                onClick = { showAddWorkerDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add Worker")
                            }
                        }
                    }
                    if (workers.isEmpty()) {
                        item {
                            EmptyAdminCard("Add your Vijayawada car wash workers with their Google email so they can log in to the Worker Portal.")
                        }
                    } else {
                        items(workers, key = { it.id.ifBlank { it.email } }) { w ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 680.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(w.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text("${w.phone} • ${w.email}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (w.areas.isNotEmpty()) {
                                            Text("Areas: ${w.areas.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteWorker(w.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Remove Worker", tint = CrimsonError)
                                    }
                                }
                            }
                        }
                    }
                }

                AdminTab.AREAS_OFFERS -> {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Vijayawada Areas (${areas.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Button(
                                onClick = { showAddAreaDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Add Area")
                            }
                        }
                    }
                    items(areas, key = { it.id.ifBlank { it.name } }) { area ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(area.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("Vijayawada ${area.pincode}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = area.active,
                                        onCheckedChange = { if (area.id.isNotBlank()) onToggleArea(area.id, it) }
                                    )
                                    IconButton(onClick = { if (area.id.isNotBlank()) onDeleteArea(area.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete Area", tint = CrimsonError)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Offers & Coupons (${offers.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Button(
                                onClick = { showAddOfferDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text("Add Offer")
                            }
                        }
                    }
                    items(offers, key = { it.id.ifBlank { it.code } }) { offer ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${offer.code} • ${offer.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Min ₹${offer.minOrderInr} • ${offer.offerType}", style = MaterialTheme.typography.bodySmall, color = TealPrimary)
                                }
                                IconButton(onClick = { if (offer.id.isNotBlank()) onDeleteOffer(offer.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete Offer", tint = CrimsonError)
                                }
                            }
                        }
                    }
                }

                AdminTab.CUSTOMERS -> {
                    item {
                        Text(
                            text = "Registered Vijayawada Customers (${customers.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        )
                    }
                    items(customers, key = { it.id.ifBlank { it.userId } }) { c ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(c.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(c.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "Phone: ${c.phone.ifBlank { "Not added" }} • Area: ${c.preferredArea}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TealPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Assign Worker Dialog
    val pendingAssign = assignWorkerBooking
    if (pendingAssign != null) {
        AlertDialog(
            onDismissRequest = { assignWorkerBooking = null },
            title = { Text("Assign Worker to ${pendingAssign.bookingCode}", fontWeight = FontWeight.Bold) },
            text = {
                if (workers.isEmpty()) {
                    Text("No workers added yet. Add a worker in the Workers tab first.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        workers.forEach { w ->
                            OutlinedButton(
                                onClick = {
                                    onAssignWorker(pendingAssign, w)
                                    assignWorkerBooking = null
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("${w.name} (${w.phone})")
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { assignWorkerBooking = null }) { Text("Close") } }
        )
    }

    // Change Booking Status Dialog
    val pendingStatus = statusTargetBooking
    if (pendingStatus != null) {
        AlertDialog(
            onDismissRequest = { statusTargetBooking = null },
            title = { Text("Update Status (${pendingStatus.bookingCode})", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BookingStatus.entries.forEach { st ->
                        OutlinedButton(
                            onClick = {
                                onUpdateBookingStatus(pendingStatus, st, null)
                                statusTargetBooking = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(st.code.replace('_', ' '))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { statusTargetBooking = null }) { Text("Close") } }
        )
    }

    // Add / Edit Service Dialog
    if (showCreateServiceDialog || editServiceTarget != null) {
        val editing = editServiceTarget
        var name by remember(editing) { mutableStateOf(editing?.name ?: "") }
        var nameTe by remember(editing) { mutableStateOf(editing?.nameTelugu ?: "") }
        var desc by remember(editing) { mutableStateOf(editing?.description ?: "") }
        var price by remember(editing) { mutableStateOf((editing?.priceInr ?: 199L).toString()) }
        var mins by remember(editing) { mutableStateOf((editing?.durationMins ?: 40L).toString()) }
        var category by remember(editing) { mutableStateOf(editing?.category ?: "CAR") }
        var available by remember(editing) { mutableStateOf(editing?.available ?: true) }

        AlertDialog(
            onDismissRequest = { showCreateServiceDialog = false; editServiceTarget = null },
            title = { Text(if (editing == null) "Add Wash Service" else "Edit Service Price & Info", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Service Name") }, singleLine = true)
                    OutlinedTextField(value = nameTe, onValueChange = { nameTe = it }, label = { Text("Telugu Name (optional)") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it.filter { c -> c.isDigit() } },
                            label = { Text("Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = mins,
                            onValueChange = { mins = it.filter { c -> c.isDigit() } },
                            label = { Text("Mins") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CAR", "DETAILING", "BIKE").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Service Available")
                        Switch(checked = available, onCheckedChange = { available = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val imgKey = when {
                            category == "BIKE" -> "bike"
                            category == "DETAILING" -> "detailing"
                            name.contains("Interior", ignoreCase = true) -> "interior"
                            else -> editing?.imageKey ?: "exterior"
                        }
                        onSaveService(
                            editing?.id?.ifBlank { null },
                            name,
                            nameTe,
                            desc,
                            price.toLongOrNull() ?: 199L,
                            mins.toLongOrNull() ?: 40L,
                            category,
                            imgKey,
                            available
                        )
                        showCreateServiceDialog = false
                        editServiceTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateServiceDialog = false; editServiceTarget = null }) { Text("Cancel") }
            }
        )
    }

    // Add Worker Dialog
    if (showAddWorkerDialog) {
        var wName by remember { mutableStateOf("") }
        var wPhone by remember { mutableStateOf("") }
        var wEmail by remember { mutableStateOf("") }
        var wArea by remember { mutableStateOf("Patamata") }
        AlertDialog(
            onDismissRequest = { showAddWorkerDialog = false },
            title = { Text("Add Wash Technician", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = wName, onValueChange = { wName = it }, label = { Text("Worker Full Name") }, singleLine = true)
                    OutlinedTextField(
                        value = wPhone,
                        onValueChange = { wPhone = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text("10-Digit Mobile") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )
                    OutlinedTextField(value = wEmail, onValueChange = { wEmail = it }, label = { Text("Worker Google Email") }, singleLine = true)
                    OutlinedTextField(value = wArea, onValueChange = { wArea = it }, label = { Text("Primary Vijayawada Area") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddWorker(wName, wPhone, wEmail, listOf(wArea.ifBlank { "Patamata" }))
                        showAddWorkerDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) { Text("Add Worker") }
            },
            dismissButton = { TextButton(onClick = { showAddWorkerDialog = false }) { Text("Cancel") } }
        )
    }

    // Add Area Dialog
    if (showAddAreaDialog) {
        var aName by remember { mutableStateOf("") }
        var aTe by remember { mutableStateOf("") }
        var pin by remember { mutableStateOf("520010") }
        AlertDialog(
            onDismissRequest = { showAddAreaDialog = false },
            title = { Text("Add Vijayawada Locality", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = aName, onValueChange = { aName = it }, label = { Text("Locality Name") }, singleLine = true)
                    OutlinedTextField(value = aTe, onValueChange = { aTe = it }, label = { Text("Telugu Name (optional)") }, singleLine = true)
                    OutlinedTextField(value = pin, onValueChange = { pin = it.filter { c -> c.isDigit() }.take(6) }, label = { Text("PIN Code") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddArea(aName, aTe, pin)
                        showAddAreaDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) { Text("Add Area") }
            },
            dismissButton = { TextButton(onClick = { showAddAreaDialog = false }) { Text("Cancel") } }
        )
    }

    // Add Offer Dialog
    if (showAddOfferDialog) {
        var title by remember { mutableStateOf("") }
        var subtitle by remember { mutableStateOf("") }
        var code by remember { mutableStateOf("") }
        var flatOff by remember { mutableStateOf("50") }
        var minOrder by remember { mutableStateOf("199") }
        AlertDialog(
            onDismissRequest = { showAddOfferDialog = false },
            title = { Text("Create Promo Offer", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Offer Title") }, singleLine = true)
                    OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, singleLine = true)
                    OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, label = { Text("Coupon Code") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = flatOff,
                            onValueChange = { flatOff = it.filter { c -> c.isDigit() } },
                            label = { Text("Flat Off ₹") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = minOrder,
                            onValueChange = { minOrder = it.filter { c -> c.isDigit() } },
                            label = { Text("Min ₹") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddOffer(title, subtitle, code, 0L, flatOff.toLongOrNull() ?: 50L, minOrder.toLongOrNull() ?: 199L, "FESTIVAL")
                        showAddOfferDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) { Text("Publish Offer") }
            },
            dismissButton = { TextButton(onClick = { showAddOfferDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun KpiCard(label: String, value: String, accent: Color) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.width(128.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyAdminCard(message: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = TealContainer.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(18.dp))
    }
}

@Composable
private fun AdminBookingCard(
    booking: CarWashBooking,
    language: AppLanguage,
    onAssignWorkerClick: () -> Unit,
    onChangeStatusClick: () -> Unit,
    onVerifyPaymentClick: () -> Unit,
    onRejectClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${booking.bookingCode} • ${booking.serviceName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${booking.customerName} (+91 ${booking.customerPhone})", style = MaterialTheme.typography.bodySmall)
                    Text("${booking.area}, Vijayawada • ${booking.bookingDate} (${booking.timeSlot})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${booking.vehicleType} (${booking.vehicleNumber})", style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                }
                Text("₹${booking.totalPriceInr}", style = MaterialTheme.typography.titleMedium, color = TealPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BookingStatusPill(booking.status, language)
                PaymentStatusPill(booking.paymentStatus, language)
            }
            if (booking.workerName.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text("Assigned Worker: ${booking.workerName} (${booking.workerPhone})", style = MaterialTheme.typography.labelMedium, color = TealDeep)
            }
            if (booking.paymentReference.isNotBlank()) {
                Text("UPI Ref: ${booking.paymentReference}", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onAssignWorkerClick, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                    Text("Assign", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(onClick = onChangeStatusClick, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                    Text("Status", style = MaterialTheme.typography.labelMedium)
                }
                if (booking.status != BookingStatus.CANCELLED.code) {
                    OutlinedButton(onClick = onRejectClick, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                        Text("Reject", color = CrimsonError, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            if (booking.paymentStatus != "PAID" && booking.status != BookingStatus.CANCELLED.code) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onVerifyPaymentClick,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Confirm Payment Received (₹${booking.totalPriceInr})", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
