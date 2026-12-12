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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CarWashBooking
import com.example.data.CustomerVehicle
import com.example.data.PromoOffer
import com.example.data.SavedAddress
import com.example.data.ServiceArea
import com.example.data.UserProfile
import com.example.data.VehicleType
import com.example.data.VijayawadaCatalogDefaults
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.PaymentStatusPill
import com.example.ui.components.PmsExternalIntents
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.PmsCopy
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.TealBright
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WarmGold

@Composable
fun OffersScreen(
    offers: List<PromoOffer>,
    referralCode: String,
    language: AppLanguage,
    onApplyOffer: (PromoOffer) -> Unit
) {
    val context = LocalContext.current
    val activeOffers = remember(offers) { offers.filter { it.active } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Text(
                    text = PmsCopy.t(language, "Vijayawada Offers & Deals", "విజయవాడ ఆఫర్లు & డిస్కౌంట్లు"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = PmsCopy.t(language, "Tap any promo code to apply automatically on your next wash.", "ఏదైనా కూపన్ నొక్కి తక్షణ తగ్గింపు పొందండి."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Refer a Friend Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(TealDeep, TealPrimary, TealBright)))
                        .padding(18.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = PmsCopy.t(language, "Refer a Vijayawada Friend", "స్నేహితుడిని రెఫర్ చేయండి"),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = PmsCopy.t(
                                language,
                                "Share your referral code and both of you enjoy ₹75 OFF doorstep washes!",
                                "మీ కోడ్ షేర్ చేయండి — ఇద్దరికీ ₹75 తగ్గింపు లభిస్తుంది!"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)) {
                                Text(
                                    text = referralCode.ifBlank { "REFER75" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                            Button(
                                onClick = {
                                    PmsExternalIntents.shareReferral(context, referralCode.ifBlank { "REFER75" })
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = TealDeep),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        items(activeOffers, key = { it.id.ifBlank { it.code } }) { offer ->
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = TealContainer, shape = RoundedCornerShape(50)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(offer.code, style = MaterialTheme.typography.labelMedium, color = TealDeep, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = offer.offerType.replace('_', ' '),
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (language == AppLanguage.TELUGU && offer.titleTelugu.isNotBlank()) offer.titleTelugu else offer.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${offer.subtitle} • Min order ₹${offer.minOrderInr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onApplyOffer(offer) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                    ) {
                        Text(PmsCopy.t(language, "Apply & Book Now", "వర్తింపజేసి బుక్ చేయండి"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    userEmail: String,
    userDisplayName: String,
    language: AppLanguage,
    vehicles: List<CustomerVehicle>,
    addresses: List<SavedAddress>,
    serviceAreas: List<ServiceArea>,
    bookings: List<CarWashBooking>,
    isAdmin: Boolean,
    isWorker: Boolean,
    onToggleLanguage: () -> Unit,
    onUpdateProfile: (name: String, phone: String, preferredArea: String) -> Unit,
    onAddVehicle: (label: String, type: VehicleType, regNumber: String) -> Unit,
    onDeleteVehicle: (String) -> Unit,
    onAddAddress: (label: String, area: String, fullAddress: String, landmark: String) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onOpenBookings: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onOpenWorkerDashboard: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddVehicleDialog by remember { mutableStateOf(false) }
    var showAddAddressDialog by remember { mutableStateOf(false) }

    val displayName = profile?.name?.ifBlank { userDisplayName } ?: userDisplayName.ifBlank { "Customer" }
    val displayPhone = profile?.phone?.ifBlank { "Add mobile number" } ?: "Add mobile number"
    val activeAreas = remember(serviceAreas) { serviceAreas.filter { it.active } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Customer Header Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(TealPrimary)
                            ) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "+91 $displayPhone • ${profile?.preferredArea ?: "Vijayawada"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TealPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        IconButton(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = TealPrimary)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(onClick = onOpenBookings, shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("${PmsCopy.t(language, "My Bookings", "నా బుకింగ్స్")} (${bookings.size})")
                        }
                        LanguageToggleChip(language = language, onToggle = onToggleLanguage)
                    }
                }
            }
        }

        // Role Portals Card (Admin & Worker)
        if (isAdmin || isWorker) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = TealContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = PmsCopy.t(language, "Staff & Operations Portals", "స్టాఫ్ & ఆపరేషన్స్ పోర్టల్స్"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TealDeep
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            if (isAdmin) {
                                Button(
                                    onClick = onOpenAdminDashboard,
                                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Admin", fontWeight = FontWeight.Bold)
                                }
                            }
                            Button(
                                onClick = onOpenWorkerDashboard,
                                colors = ButtonDefaults.buttonColors(containerColor = TealDeep),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Worker", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // My Vehicles Section
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = TealPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(PmsCopy.t(language, "My Vehicles", "నా వాహనాలు"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { showAddVehicleDialog = true }, modifier = Modifier.testTag("add_vehicle_button")) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(PmsCopy.t(language, "Add", "జోడించు"))
                        }
                    }
                    if (vehicles.isEmpty()) {
                        Text(
                            text = PmsCopy.t(language, "Save your car or bike for 1-tap booking.", "త్వరిత బుకింగ్ కోసం మీ వాహనాన్ని సేవ్ చేయండి."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        vehicles.forEach { veh ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(veh.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("${veh.vehicleType} • ${veh.registrationNumber}", style = MaterialTheme.typography.bodySmall, color = TealPrimary)
                                }
                                IconButton(onClick = { onDeleteVehicle(veh.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete Vehicle", tint = CrimsonError)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Saved Vijayawada Addresses Section
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Home, contentDescription = null, tint = TealPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(PmsCopy.t(language, "Saved Addresses", "సేవ్ చేసిన చిరునామాలు"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { showAddAddressDialog = true }, modifier = Modifier.testTag("add_address_button")) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(PmsCopy.t(language, "Add", "జోడించు"))
                        }
                    }
                    if (addresses.isEmpty()) {
                        Text(
                            text = PmsCopy.t(language, "No saved Vijayawada addresses yet.", "ఇంకా సేవ్ చేసిన చిరునామాలు లేవు."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        addresses.forEach { addr ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${addr.label} (${addr.area})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(addr.fullAddress, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteAddress(addr.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete Address", tint = CrimsonError)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Payment History Section
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = PmsCopy.t(language, "Payment History", "చెల్లింపు చరిత్ర"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    if (bookings.isEmpty()) {
                        Text(
                            text = PmsCopy.t(language, "Your wash payment records will appear here.", "మీ చెల్లింపు వివరాలు ఇక్కడ కనిపిస్తాయి."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        bookings.take(6).forEachIndexed { idx, b ->
                            if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${b.serviceName} (${b.bookingCode})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("${b.bookingDate} • ${b.paymentMethod.replace('_', ' ')}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("₹${b.totalPriceInr}", style = MaterialTheme.typography.titleSmall, color = TealPrimary, fontWeight = FontWeight.Bold)
                                    PaymentStatusPill(b.paymentStatus, language)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Help & Support + Logout
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(PmsCopy.t(language, "Help & Support", "సహాయం & సపోర్ట్"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                PmsExternalIntents.openWhatsAppSupport(context, "Hello PMS Car Wash Vijayawada Support!")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("WhatsApp")
                        }
                        OutlinedButton(
                            onClick = { PmsExternalIntents.openDialer(context, VijayawadaCatalogDefaults.SUPPORT_DISPLAY_PHONE) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Call Desk")
                        }
                    }
                    HorizontalDivider()
                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonError)
                        Spacer(Modifier.width(8.dp))
                        Text(PmsCopy.t(language, "Logout", "లాగ్ అవుట్"), color = CrimsonError, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Edit Profile Dialog
    if (showEditProfileDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        var phoneInput by remember { mutableStateOf(profile?.phone ?: "") }
        var areaInput by remember { mutableStateOf(profile?.preferredArea ?: activeAreas.firstOrNull()?.name ?: "Patamata") }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Update Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it.take(80) },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text("10-Digit Mobile Number") },
                        prefix = { Text("+91 ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Preferred Vijayawada Locality", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(activeAreas) { area ->
                            FilterChip(
                                selected = areaInput == area.name,
                                onClick = { areaInput = area.name },
                                label = { Text(area.name) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, phoneInput, areaInput)
                        showEditProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Add Vehicle Dialog
    if (showAddVehicleDialog) {
        var label by remember { mutableStateOf("") }
        var reg by remember { mutableStateOf("") }
        var type by remember { mutableStateOf(VehicleType.HATCHBACK) }
        AlertDialog(
            onDismissRequest = { showAddVehicleDialog = false },
            title = { Text("Add Vehicle", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it.take(60) },
                        label = { Text("Vehicle Name (e.g. White Swift)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reg,
                        onValueChange = { reg = it.uppercase().take(20) },
                        label = { Text("Reg No (e.g. AP 16 AB 1234)") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(VehicleType.entries) { vt ->
                            FilterChip(
                                selected = type == vt,
                                onClick = { type = vt },
                                label = { Text(vt.labelEn) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddVehicle(label, type, reg)
                        showAddVehicleDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) { Text("Save Vehicle") }
            },
            dismissButton = {
                TextButton(onClick = { showAddVehicleDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Add Vijayawada Address Dialog
    if (showAddAddressDialog) {
        var label by remember { mutableStateOf("Home") }
        var area by remember { mutableStateOf(activeAreas.firstOrNull()?.name ?: "Patamata") }
        var fullAddress by remember { mutableStateOf("") }
        var landmark by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddAddressDialog = false },
            title = { Text("Add Vijayawada Address", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it.take(40) },
                        label = { Text("Label (Home / Office)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Vijayawada Locality", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(activeAreas) { a ->
                            FilterChip(
                                selected = area == a.name,
                                onClick = { area = a.name },
                                label = { Text(a.name) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = fullAddress,
                        onValueChange = { fullAddress = it.take(300) },
                        label = { Text("Doorstep Address") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = landmark,
                        onValueChange = { landmark = it.take(120) },
                        label = { Text("Nearby Landmark (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddAddress(label, area, fullAddress, landmark)
                        showAddAddressDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) { Text("Save Address") }
            },
            dismissButton = {
                TextButton(onClick = { showAddAddressDialog = false }) { Text("Cancel") }
            }
        )
    }
}
