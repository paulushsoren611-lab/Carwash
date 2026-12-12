package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CarWashBooking
import com.example.data.CustomerVehicle
import com.example.data.PaymentMethod
import com.example.data.PromoOffer
import com.example.data.SavedAddress
import com.example.data.ServiceArea
import com.example.data.UserProfile
import com.example.data.VehicleType
import com.example.data.VijayawadaCatalogDefaults
import com.example.data.WashService
import com.example.ui.components.PaymentStatusPill
import com.example.ui.components.PmsExternalIntents
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.PmsCopy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealDeep
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WarmGoldContainer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    language: AppLanguage,
    services: List<WashService>,
    serviceAreas: List<ServiceArea>,
    offers: List<PromoOffer>,
    profile: UserProfile?,
    defaultCustomerName: String,
    selectedLocality: String,
    preSelectedService: WashService?,
    preAppliedCoupon: String,
    savedVehicles: List<CustomerVehicle>,
    savedAddresses: List<SavedAddress>,
    latestConfirmedBooking: CarWashBooking?,
    isBusy: Boolean,
    calculatePricing: (WashService, VehicleType, String) -> Triple<Long, Long, Long>,
    onConfirmBooking: (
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
        paymentMethod: PaymentMethod
    ) -> Unit,
    onRecordUpiReference: (String, String) -> Unit,
    onDismissConfirmation: () -> Unit,
    onGoToTracking: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    // If a booking was just confirmed, display the Confirmation & Invoice view
    if (latestConfirmedBooking != null) {
        BookingConfirmationView(
            booking = latestConfirmedBooking,
            language = language,
            onRecordUpiReference = onRecordUpiReference,
            onTrackBooking = {
                onDismissConfirmation()
                onGoToTracking()
            },
            onBookAnother = onDismissConfirmation,
            onShowMessage = onShowMessage
        )
        return
    }

    val availableServices = remember(services) { services.filter { it.available } }
    val activeAreas = remember(serviceAreas) { serviceAreas.filter { it.active } }
    val activeOffers = remember(offers) { offers.filter { it.active } }

    var selectedService by remember(preSelectedService, availableServices) {
        mutableStateOf(preSelectedService ?: availableServices.firstOrNull())
    }
    var selectedVehicleType by remember(selectedService) {
        mutableStateOf(
            if (selectedService?.category == "BIKE") VehicleType.BIKE else VehicleType.HATCHBACK
        )
    }
    var vehicleNumber by remember { mutableStateOf("") }
    var customerName by remember(profile, defaultCustomerName) {
        mutableStateOf(profile?.name?.ifBlank { defaultCustomerName } ?: defaultCustomerName)
    }
    var customerPhone by remember(profile) {
        mutableStateOf(profile?.phone ?: "")
    }
    var selectedArea by remember(selectedLocality, activeAreas) {
        mutableStateOf(
            activeAreas.firstOrNull { it.name.equals(selectedLocality, ignoreCase = true) }?.name
                ?: activeAreas.firstOrNull()?.name
                ?: "Patamata"
        )
    }
    var areaDropdownExpanded by remember { mutableStateOf(false) }
    var doorstepAddress by remember { mutableStateOf("") }

    val dateOptions = remember {
        val fmtValue = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val fmtDisplay = SimpleDateFormat("EEE, dd MMM", Locale.US)
        (0..10).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            val label = when (offset) {
                0 -> "Today"
                1 -> "Tomorrow"
                else -> fmtDisplay.format(cal.time)
            }
            fmtValue.format(cal.time) to label
        }
    }
    var selectedDate by remember { mutableStateOf(dateOptions.first().first) }
    var selectedTimeSlot by remember { mutableStateOf(VijayawadaCatalogDefaults.timeSlots.first()) }
    var instructions by remember { mutableStateOf("") }
    var couponInput by remember(preAppliedCoupon) { mutableStateOf(preAppliedCoupon) }
    var selectedPaymentMethod by remember { mutableStateOf(PaymentMethod.UPI_GPAY) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(preSelectedService) {
        if (preSelectedService != null) {
            selectedService = preSelectedService
            if (preSelectedService.category == "BIKE") {
                selectedVehicleType = VehicleType.BIKE
            } else if (selectedVehicleType == VehicleType.BIKE) {
                selectedVehicleType = VehicleType.HATCHBACK
            }
        }
    }

    val currentSvc = selectedService ?: availableServices.firstOrNull()
    val (basePrice, discount, totalPrice) = remember(currentSvc, selectedVehicleType, couponInput, offers) {
        if (currentSvc != null) calculatePricing(currentSvc, selectedVehicleType, couponInput)
        else Triple(0L, 0L, 0L)
    }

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
                    text = PmsCopy.t(language, "Book Doorstep Wash", "డోర్‌స్టెప్ వాష్ బుక్ చేయండి"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Surface(color = TealContainer, shape = RoundedCornerShape(50)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = PmsCopy.vijayawadaOnly(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = TealDeep,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 1. Service Picker
        item {
            SectionCard(
                title = PmsCopy.t(language, "1. Select Wash Service", "1. వాష్ సర్వీస్ ఎంచుకోండి")
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(availableServices, key = { it.id.ifBlank { it.name } }) { svc ->
                        val isSel = currentSvc?.id == svc.id
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSel) TealPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    selectedService = svc
                                    if (svc.category == "BIKE") selectedVehicleType = VehicleType.BIKE
                                    else if (selectedVehicleType == VehicleType.BIKE) selectedVehicleType = VehicleType.HATCHBACK
                                }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = if (language == AppLanguage.TELUGU && svc.nameTelugu.isNotBlank()) svc.nameTelugu else svc.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "₹${svc.priceInr} • ${svc.durationMins} mins",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSel) Color.White.copy(alpha = 0.9f) else TealPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Vehicle Details
        item {
            SectionCard(
                title = PmsCopy.t(language, "2. Vehicle Details", "2. వాహన వివరాలు")
            ) {
                if (savedVehicles.isNotEmpty()) {
                    Text(
                        text = PmsCopy.t(language, "Quick pick from My Vehicles:", "నా వాహనాల నుండి ఎంచుకోండి:"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(savedVehicles, key = { it.id.ifBlank { it.registrationNumber } }) { veh ->
                            FilterChip(
                                selected = vehicleNumber.equals(veh.registrationNumber, ignoreCase = true),
                                onClick = {
                                    vehicleNumber = veh.registrationNumber
                                    selectedVehicleType = VehicleType.fromCode(veh.vehicleType)
                                },
                                label = { Text("${veh.label} (${veh.registrationNumber})") }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VehicleType.entries) { vt ->
                        val surchargeText = if (currentSvc?.category == "BIKE" || vt.surchargeInr == 0) "" else " +₹${vt.surchargeInr}"
                        FilterChip(
                            selected = selectedVehicleType == vt,
                            onClick = { selectedVehicleType = vt },
                            label = {
                                Text(
                                    (if (language == AppLanguage.TELUGU) vt.labelTe else vt.labelEn) + surchargeText
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = vehicleNumber,
                    onValueChange = { vehicleNumber = it.uppercase().take(20) },
                    label = { Text(PmsCopy.t(language, "Vehicle Registration Number (e.g. AP 16 AB 1234)", "వాహన నంబర్ (ఉదా: AP 16 AB 1234)")) },
                    leadingIcon = { Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = TealPrimary) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_vehicle_number_input")
                )
            }
        }

        // 3. Customer & Vijayawada Doorstep Address
        item {
            SectionCard(
                title = PmsCopy.t(language, "3. Customer & Vijayawada Address", "3. కస్టమర్ & విజయవాడ చిరునామా")
            ) {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it.take(80) },
                    label = { Text(PmsCopy.t(language, "Customer Full Name", "కస్టమర్ పూర్తి పేరు")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_customer_name_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it.filter { ch -> ch.isDigit() }.take(10) },
                    label = { Text(PmsCopy.t(language, "10-Digit Mobile Number", "10 అంకెల మొబైల్ నంబర్")) },
                    prefix = { Text("+91 ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_mobile_input")
                )
                Spacer(Modifier.height(10.dp))

                if (savedAddresses.isNotEmpty()) {
                    Text(
                        text = PmsCopy.t(language, "Saved Vijayawada Addresses:", "సేవ్ చేసిన చిరునామాలు:"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(savedAddresses, key = { it.id.ifBlank { it.label } }) { addr ->
                            FilterChip(
                                selected = doorstepAddress == addr.fullAddress && selectedArea == addr.area,
                                onClick = {
                                    selectedArea = addr.area
                                    doorstepAddress = buildString {
                                        append(addr.fullAddress)
                                        if (addr.landmark.isNotBlank()) append(" (Near ${addr.landmark})")
                                    }
                                },
                                label = { Text("${addr.label} • ${addr.area}") }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Vijayawada-only locality dropdown
                ExposedDropdownMenuBox(
                    expanded = areaDropdownExpanded,
                    onExpandedChange = { areaDropdownExpanded = !areaDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = "$selectedArea, Vijayawada",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(PmsCopy.selectLocality(language)) },
                        leadingIcon = { Icon(Icons.Filled.LocationOn, contentDescription = null, tint = TealPrimary) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = areaDropdownExpanded) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("booking_area_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = areaDropdownExpanded,
                        onDismissRequest = { areaDropdownExpanded = false }
                    ) {
                        activeAreas.forEach { area ->
                            DropdownMenuItem(
                                text = {
                                    Text("${area.name}${if (area.pincode.isNotBlank()) " (${area.pincode})" else ""}")
                                },
                                onClick = {
                                    selectedArea = area.name
                                    areaDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = doorstepAddress,
                    onValueChange = { doorstepAddress = it.take(300) },
                    label = { Text(PmsCopy.t(language, "Complete Doorstep Address (House/Flat No, Street, Landmark)", "పూర్తి ఇంటి చిరునామా")) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_address_input")
                )

                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        val query = if (doorstepAddress.isNotBlank()) "$doorstepAddress, $selectedArea" else selectedArea
                        if (!PmsExternalIntents.openVijayawadaMaps(context, query)) {
                            onShowMessage("Google Maps app not available on this device")
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(PmsCopy.t(language, "Verify Location on Google Maps", "గూగుల్ మ్యాప్స్‌లో లొకేషన్ చూడండి"))
                }
            }
        }

        // 4. Date, Time Slot & Instructions
        item {
            SectionCard(
                title = PmsCopy.t(language, "4. Schedule & Instructions", "4. తేదీ & సమయం ఎంచుకోండి")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(PmsCopy.t(language, "Select Date", "తేదీ ఎంచుకోండి"), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dateOptions) { (dateVal, label) ->
                        FilterChip(
                            selected = selectedDate == dateVal,
                            onClick = { selectedDate = dateVal },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(PmsCopy.t(language, "Available Time Slots", "అందుబాటులో ఉన్న సమయాలు"), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VijayawadaCatalogDefaults.timeSlots) { slot ->
                        FilterChip(
                            selected = selectedTimeSlot == slot,
                            onClick = { selectedTimeSlot = slot },
                            label = { Text(slot) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it.take(300) },
                    label = { Text(PmsCopy.t(language, "Special Instructions (optional)", "ప్రత్యేక సూచనలు (ఐచ్ఛికం)")) },
                    placeholder = { Text(PmsCopy.t(language, "e.g. Water tap available near parking gate", "ఉదా: పార్కింగ్ వద్ద వాటర్ ట్యాప్ ఉంది")) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 5. Coupon & Payment Method
        item {
            SectionCard(
                title = PmsCopy.t(language, "5. Offers & Payment Method", "5. కూపన్ & చెల్లింపు విధానం")
            ) {
                OutlinedTextField(
                    value = couponInput,
                    onValueChange = { couponInput = it.uppercase().take(24) },
                    label = { Text(PmsCopy.t(language, "Promo / Coupon Code", "కూపన్ కోడ్")) },
                    leadingIcon = { Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = TealPrimary) },
                    trailingIcon = {
                        if (discount > 0L) {
                            Text(
                                "-₹$discount",
                                color = EmeraldSuccess,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (activeOffers.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(activeOffers, key = { it.id.ifBlank { it.code } }) { offer ->
                            FilterChip(
                                selected = couponInput.equals(offer.code, ignoreCase = true),
                                onClick = { couponInput = offer.code },
                                label = { Text(offer.code) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = PmsCopy.t(language, "Select Payment Method", "చెల్లింపు విధానం ఎంచుకోండి"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))

                PaymentMethod.entries.forEach { method ->
                    val selected = selectedPaymentMethod == method
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) TealContainer.copy(alpha = 0.65f) else Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .border(
                                width = 1.dp,
                                color = if (selected) TealPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedPaymentMethod = method }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            RadioButton(selected = selected, onClick = { selectedPaymentMethod = method })
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = if (method.isUpi) Icons.Filled.AccountBalanceWallet else Icons.Filled.Payments,
                                contentDescription = null,
                                tint = TealPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == AppLanguage.TELUGU) method.labelTe else method.labelEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (method.isUpi) {
                                        PmsCopy.t(language, "Opens real UPI app • Verified after provider confirmation", "నిజమైన UPI యాప్ ఓపెన్ అవుతుంది")
                                    } else {
                                        PmsCopy.t(language, "Pay ₹$totalPrice after spotless doorstep wash", "వాష్ పూర్తయిన తర్వాత ₹$totalPrice చెల్లించండి")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Total Price Summary & Confirm CTA
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = PmsCopy.t(language, "Price Summary (INR)", "ధర వివరాలు (₹)"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    PriceLine(
                        label = currentSvc?.name ?: "Service",
                        value = "₹$basePrice"
                    )
                    if (discount > 0L) {
                        PriceLine(
                            label = "Coupon (${couponInput.uppercase()})",
                            value = "-₹$discount",
                            valueColor = EmeraldSuccess
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = PmsCopy.t(language, "Total Payable", "మొత్తం చెల్లించవలసినది"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₹$totalPrice",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TealPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (validationError != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = validationError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            val svc = currentSvc
                            when {
                                svc == null -> validationError = "Please select a wash service"
                                customerName.trim().length < 2 -> validationError = "Please enter customer full name"
                                customerPhone.length != 10 -> validationError = "Please enter a valid 10-digit Indian mobile number"
                                vehicleNumber.trim().length < 4 -> validationError = "Please enter vehicle registration number"
                                doorstepAddress.trim().length < 5 -> validationError = "Please enter complete Vijayawada doorstep address"
                                else -> {
                                    validationError = null
                                    onConfirmBooking(
                                        customerName.trim(),
                                        customerPhone,
                                        svc,
                                        selectedVehicleType,
                                        vehicleNumber.trim().uppercase(),
                                        selectedArea,
                                        doorstepAddress.trim(),
                                        selectedDate,
                                        selectedTimeSlot,
                                        instructions.trim(),
                                        couponInput.trim(),
                                        selectedPaymentMethod
                                    )
                                }
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_booking_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Confirming...")
                        } else {
                            Text(
                                text = "${PmsCopy.confirmBooking(language)} • ₹$totalPrice",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun PriceLine(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

@Composable
private fun BookingConfirmationView(
    booking: CarWashBooking,
    language: AppLanguage,
    onRecordUpiReference: (String, String) -> Unit,
    onTrackBooking: () -> Unit,
    onBookAnother: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val method = PaymentMethod.fromCode(booking.paymentMethod)
    var utrInput by remember { mutableStateOf(booking.paymentReference) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(22.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(EmeraldContainer)
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = "Booking Confirmed",
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = PmsCopy.t(language, "Booking Confirmed!", "బుకింగ్ నిర్ధారించబడింది!"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(color = TealContainer, shape = RoundedCornerShape(50)) {
                        Text(
                            text = "Booking ID: ${booking.bookingCode}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TealDeep,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    PaymentStatusPill(booking.paymentStatus, language)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                    PriceLine("Service", booking.serviceName)
                    PriceLine("Vehicle", "${booking.vehicleType} • ${booking.vehicleNumber}")
                    PriceLine("Vijayawada Area", booking.area)
                    PriceLine("Address", booking.doorstepAddress)
                    PriceLine("Date & Slot", "${booking.bookingDate} • ${booking.timeSlot}")
                    PriceLine("Total Amount", "₹${booking.totalPriceInr}", TealPrimary)
                    PriceLine("Payment Method", if (language == AppLanguage.TELUGU) method.labelTe else method.labelEn)
                }
            }
        }

        // Honest Real-UPI Flow (never marks payment PAID until real provider confirms)
        if (method.isUpi) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmGoldContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = PmsCopy.t(language, "Complete Real UPI Payment", "నిజమైన UPI చెల్లింపు పూర్తి చేయండి"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = PmsCopy.t(
                                language,
                                "Tap below to open ${method.labelEn}. Payment stays 'Awaiting UPI Confirmation' until verified by your payment provider / PMS Vijayawada desk.",
                                "${method.labelTe} ఓపెన్ చేయడానికి క్రింద నొక్కండి. నిజమైన చెల్లింపు నిర్ధారణ తర్వాత మాత్రమే చెల్లింపు పూర్తయినట్లు చూపబడుతుంది."
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val specificIntent = PmsExternalIntents.buildUpiPaymentIntent(booking, method)
                                val launched = runCatching {
                                    context.startActivity(specificIntent)
                                    true
                                }.getOrElse {
                                    runCatching {
                                        context.startActivity(PmsExternalIntents.buildGenericUpiIntent(booking))
                                        true
                                    }.getOrDefault(false)
                                }
                                if (!launched) {
                                    onShowMessage("No UPI app installed on this device. You can pay via UPI or Cash when our technician arrives.")
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("launch_upi_app_button")
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Pay ₹${booking.totalPriceInr} via ${method.labelEn}", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = utrInput,
                            onValueChange = { utrInput = it.take(40) },
                            label = { Text("Enter UPI Transaction / UTR Ref (optional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        TextButton(
                            onClick = {
                                if (utrInput.trim().length >= 4 && booking.id.isNotBlank()) {
                                    onRecordUpiReference(booking.id, utrInput.trim())
                                } else {
                                    onShowMessage("Enter a valid UPI reference number from your payment receipt")
                                }
                            }
                        ) {
                            Text("Submit UPI Reference for Verification", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Action Buttons: Track, Invoice, WhatsApp, Book Another
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onTrackBooking,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("track_booking_button")
                ) {
                    Icon(Icons.Filled.ReceiptLong, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(PmsCopy.t(language, "Track Live Booking Status", "లైవ్ బుకింగ్ స్టేటస్ ట్రాక్ చేయండి"), fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { PmsExternalIntents.shareBookingInvoice(context, booking) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Invoice")
                    }
                    OutlinedButton(
                        onClick = {
                            PmsExternalIntents.openWhatsAppSupport(
                                context,
                                "Hi PMS Car Wash Vijayawada! My Booking ID is ${booking.bookingCode} (${booking.serviceName}) in ${booking.area}."
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                }
                TextButton(onClick = onBookAnother, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(PmsCopy.t(language, "Book Another Wash", "మరో వాష్ బుక్ చేయండి"))
                }
            }
        }
    }
}
