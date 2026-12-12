package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.BookingStatus
import com.example.data.PmsRepository
import com.example.data.UserPreferencesStore
import com.example.data.authStateFlow
import com.example.data.performSafeSignOut
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.PmsCopy
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.BookingsTrackingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OffersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WorkerDashboardScreen
import com.example.ui.theme.PmsCarWashTheme
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TealPrimary
import com.example.viewmodel.PmsViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PmsCarWashTheme {
                PmsCarWashRoot()
            }
        }
    }
}

private enum class MainTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME(Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BOOK(Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_book"),
    BOOKINGS(Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_bookings"),
    OFFERS(Icons.Filled.LocalOffer, Icons.Outlined.LocalOffer, "nav_offers"),
    PROFILE(Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

private enum class ActivePortal {
    CUSTOMER,
    ADMIN,
    WORKER
}

@Composable
private fun PmsCarWashRoot() {
    var showSplash by remember { mutableStateOf(true) }
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateFlow updates currentUser reactively */ })
    } else {
        key(user.uid) {
            AuthenticatedPmsShell(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
                userDisplayName = user.displayName.orEmpty(),
                emailVerified = user.isEmailVerified
            )
        }
    }
}

@Composable
private fun AuthenticatedPmsShell(
    currentUserId: String,
    userEmail: String,
    userDisplayName: String,
    emailVerified: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: PmsViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PmsViewModel(
                    repository = PmsRepository(db),
                    prefs = UserPreferencesStore(app.applicationContext),
                    currentUserId = currentUserId,
                    userEmail = userEmail,
                    userDisplayName = userDisplayName,
                    emailVerified = emailVerified
                )
            }
        }
    )

    val language by viewModel.language.collectAsStateWithLifecycle()
    val selectedLocality by viewModel.selectedLocality.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val vehiclesState by viewModel.vehicles.collectAsStateWithLifecycle()
    val addressesState by viewModel.addresses.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()
    val services by viewModel.services.collectAsStateWithLifecycle()
    val serviceAreas by viewModel.serviceAreas.collectAsStateWithLifecycle()
    val offers by viewModel.offers.collectAsStateWithLifecycle()
    val myBookingsState by viewModel.myBookings.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val myWorkerRecords by viewModel.myWorkerRecords.collectAsStateWithLifecycle()
    val workerBookingsState by viewModel.workerBookings.collectAsStateWithLifecycle()
    val adminBookingsState by viewModel.adminAllBookings.collectAsStateWithLifecycle()
    val adminCustomersState by viewModel.adminAllCustomers.collectAsStateWithLifecycle()
    val adminWorkersState by viewModel.adminAllWorkers.collectAsStateWithLifecycle()
    val preSelectedService by viewModel.selectedServiceForBooking.collectAsStateWithLifecycle()
    val preAppliedCoupon by viewModel.preAppliedCoupon.collectAsStateWithLifecycle()
    val latestConfirmedBooking by viewModel.latestConfirmedBooking.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val isWorker = isAdmin || myWorkerRecords.isNotEmpty()
    val profile = (profileState as? UiState.Success)?.data
    val vehicles = (vehiclesState as? UiState.Success)?.data.orEmpty()
    val addresses = (addressesState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val myBookings = (myBookingsState as? UiState.Success)?.data.orEmpty()
    val upcomingBookings = remember(myBookings) {
        myBookings.filter {
            it.status != BookingStatus.WASHING_COMPLETED.code && it.status != BookingStatus.CANCELLED.code
        }
    }

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var activePortal by remember { mutableStateOf(ActivePortal.CUSTOMER) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Secondary Portals (Admin & Worker)
    if (activePortal == ActivePortal.ADMIN && isAdmin) {
        AdminDashboardScreen(
            language = language,
            bookings = (adminBookingsState as? UiState.Success)?.data.orEmpty(),
            services = services,
            areas = serviceAreas,
            offers = offers,
            workers = (adminWorkersState as? UiState.Success)?.data.orEmpty(),
            customers = (adminCustomersState as? UiState.Success)?.data.orEmpty(),
            onBack = { activePortal = ActivePortal.CUSTOMER },
            onSeedDefaults = viewModel::adminSeedDefaults,
            onAssignWorker = viewModel::adminAssignWorker,
            onUpdateBookingStatus = viewModel::adminUpdateStatus,
            onSaveService = viewModel::adminSaveService,
            onDeleteService = viewModel::adminDeleteService,
            onAddArea = viewModel::adminAddArea,
            onToggleArea = viewModel::adminToggleArea,
            onDeleteArea = viewModel::adminDeleteArea,
            onAddOffer = viewModel::adminAddOffer,
            onDeleteOffer = viewModel::adminDeleteOffer,
            onAddWorker = viewModel::adminAddWorker,
            onDeleteWorker = viewModel::adminDeleteWorker
        )
        return
    }

    if (activePortal == ActivePortal.WORKER && isWorker) {
        WorkerDashboardScreen(
            workerEmail = userEmail,
            language = language,
            assignedBookings = (workerBookingsState as? UiState.Success)?.data.orEmpty(),
            onBack = { activePortal = ActivePortal.CUSTOMER },
            onAdvanceStatus = viewModel::workerAdvanceStatus
        )
        return
    }

    fun tabTitle(tab: MainTab, lang: AppLanguage): String = when (tab) {
        MainTab.HOME -> PmsCopy.navHome(lang)
        MainTab.BOOK -> PmsCopy.navBook(lang)
        MainTab.BOOKINGS -> PmsCopy.navBookings(lang)
        MainTab.OFFERS -> PmsCopy.navOffers(lang)
        MainTab.PROFILE -> PmsCopy.navProfile(lang)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 720.dp
        Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (!isExpandedWidth) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tabTitle(tab, language)
                                )
                            },
                            label = { Text(tabTitle(tab, language)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = TealPrimary,
                                selectedTextColor = TealPrimary,
                                indicatorColor = TealContainer
                            ),
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isExpandedWidth) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tabTitle(tab, language)
                                )
                            },
                            label = { Text(tabTitle(tab, language)) },
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (currentTab) {
                    MainTab.HOME -> HomeScreen(
                        customerName = profile?.name?.ifBlank { userDisplayName } ?: userDisplayName,
                        selectedLocality = selectedLocality,
                        language = language,
                        services = services,
                        serviceAreas = serviceAreas,
                        offers = offers,
                        upcomingBookings = upcomingBookings,
                        notifications = notifications,
                        isAdmin = isAdmin,
                        isWorker = isWorker,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onSelectLocality = viewModel::setSelectedLocality,
                        onBookService = { svc ->
                            viewModel.selectServiceForBooking(svc)
                            viewModel.dismissConfirmedBooking()
                            currentTab = MainTab.BOOK
                        },
                        onApplyOffer = { offer ->
                            viewModel.applyOfferCoupon(offer.code)
                            viewModel.dismissConfirmedBooking()
                            currentTab = MainTab.BOOK
                        },
                        onOpenBookingsTab = { currentTab = MainTab.BOOKINGS },
                        onMarkNotificationRead = viewModel::markNotificationRead,
                        onOpenAdminDashboard = { activePortal = ActivePortal.ADMIN },
                        onOpenWorkerDashboard = { activePortal = ActivePortal.WORKER }
                    )

                    MainTab.BOOK -> BookingScreen(
                        language = language,
                        services = services,
                        serviceAreas = serviceAreas,
                        offers = offers,
                        profile = profile,
                        defaultCustomerName = userDisplayName,
                        selectedLocality = selectedLocality,
                        preSelectedService = preSelectedService,
                        preAppliedCoupon = preAppliedCoupon,
                        savedVehicles = vehicles,
                        savedAddresses = addresses,
                        latestConfirmedBooking = latestConfirmedBooking,
                        isBusy = isBusy,
                        calculatePricing = viewModel::calculatePricing,
                        onConfirmBooking = { name, phone, svc, vehType, vehNo, area, addr, date, slot, instr, coupon, method ->
                            viewModel.submitBooking(
                                customerName = name,
                                customerPhone = phone,
                                service = svc,
                                vehicleType = vehType,
                                vehicleNumber = vehNo,
                                area = area,
                                doorstepAddress = addr,
                                bookingDate = date,
                                timeSlot = slot,
                                instructions = instr,
                                couponCode = coupon,
                                paymentMethod = method
                            )
                        },
                        onRecordUpiReference = viewModel::recordUpiReference,
                        onDismissConfirmation = viewModel::dismissConfirmedBooking,
                        onGoToTracking = { currentTab = MainTab.BOOKINGS },
                        onShowMessage = viewModel::showMessage
                    )

                    MainTab.BOOKINGS -> BookingsTrackingScreen(
                        bookingsState = myBookingsState,
                        language = language,
                        onBookNow = { currentTab = MainTab.BOOK },
                        onCancelBooking = viewModel::cancelBooking,
                        onSubmitReview = viewModel::submitReview,
                        onShowMessage = viewModel::showMessage
                    )

                    MainTab.OFFERS -> OffersScreen(
                        offers = offers,
                        referralCode = profile?.referralCode.orEmpty(),
                        language = language,
                        onApplyOffer = { offer ->
                            viewModel.applyOfferCoupon(offer.code)
                            viewModel.dismissConfirmedBooking()
                            currentTab = MainTab.BOOK
                        }
                    )

                    MainTab.PROFILE -> ProfileScreen(
                        profile = profile,
                        userEmail = userEmail,
                        userDisplayName = userDisplayName,
                        language = language,
                        vehicles = vehicles,
                        addresses = addresses,
                        serviceAreas = serviceAreas,
                        bookings = myBookings,
                        isAdmin = isAdmin,
                        isWorker = isWorker,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onUpdateProfile = viewModel::updateProfile,
                        onAddVehicle = viewModel::addVehicle,
                        onDeleteVehicle = viewModel::deleteVehicle,
                        onAddAddress = viewModel::addAddress,
                        onDeleteAddress = viewModel::deleteAddress,
                        onOpenBookings = { currentTab = MainTab.BOOKINGS },
                        onOpenAdminDashboard = { activePortal = ActivePortal.ADMIN },
                        onOpenWorkerDashboard = { activePortal = ActivePortal.WORKER },
                        onLogout = {
                            performSafeSignOut(credentialManager = credentialManager, scope = scope)
                        }
                    )
                }
            }
        }
    }
    }
}
