package com.example.ui

import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.core.AppLanguage
import com.example.core.AppPreferences
import com.example.core.AppPreferencesStore
import com.example.core.MediaStorageHelper
import com.example.core.ThemeMode
import com.example.data.firebase.UiState
import com.example.data.model.AccountStatus
import com.example.data.model.AppNotification
import com.example.data.model.AuditLog
import com.example.data.model.Booking
import com.example.data.model.BookingEvent
import com.example.data.model.BookingMessage
import com.example.data.model.BookingMessageType
import com.example.data.model.BookingStatus
import com.example.data.model.Complaint
import com.example.data.model.ComplaintStatus
import com.example.data.model.DeviceType
import com.example.data.model.LinkedDevice
import com.example.data.model.MardanArea
import com.example.data.model.MediaPurpose
import com.example.data.model.PaymentMethod
import com.example.data.model.PriceType
import com.example.data.model.ProviderProfile
import com.example.data.model.ProviderService
import com.example.data.model.Review
import com.example.data.model.SecurityAuditLog
import com.example.data.model.SecurityEventType
import com.example.data.model.ServiceCategory
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VerificationStatus
import com.example.data.model.WithdrawalMethod
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalStatus
import com.example.data.repository.MarketplaceRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.Date
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DiscoveryFilters(
    val searchQuery: String = "",
    val selectedCategoryId: String = "",
    val verifiedOnly: Boolean = false,
    val availableOnly: Boolean = false
)

class FoundationViewModel(
    private val repository: MarketplaceRepository,
    private val prefsStore: AppPreferencesStore,
    private val currentUserId: String,
    val isDemoMode: Boolean = false
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _filters = MutableStateFlow(DiscoveryFilters())
    val filters: StateFlow<DiscoveryFilters> = _filters.asStateFlow()

    private val _providerActionBusy = MutableStateFlow(false)
    val providerActionBusy: StateFlow<Boolean> = _providerActionBusy.asStateFlow()

    private val _providerActionError = MutableStateFlow<String?>(null)
    val providerActionError: StateFlow<String?> = _providerActionError.asStateFlow()

    private val _demoProfile = MutableStateFlow(
        UserProfile(
            uid = currentUserId,
            displayName = "Mardan Demo Tester",
            email = "demo@madad.pk",
            phoneE164 = "+923001234567",
            preferredLang = "en",
            selectedAreaId = "sheikh_maltoon",
            activeRole = UserRole.CUSTOMER.value,
            providerEnabled = false
        )
    )
    private val _demoMyProvider = MutableStateFlow<ProviderProfile?>(null)
    private val _demoMyServices = MutableStateFlow(DEMO_MY_SERVICES)
    private val _demoCustomerBookings = MutableStateFlow(DEMO_MARDAN_BOOKINGS)
    private val _demoProviderBookings = MutableStateFlow(DEMO_PROVIDER_BOOKINGS)
    private val _demoWithdrawals = MutableStateFlow(DEMO_WITHDRAWALS)
    private val _demoNotifications = MutableStateFlow(DEMO_MARDAN_NOTIFICATIONS)
    private val _demoChatMessages = MutableStateFlow(DEMO_BOOKING_MESSAGES)
    private val _demoLinkedDevices = MutableStateFlow(
        listOf(
            LinkedDevice(
                id = "mob_demo_primary",
                userId = currentUserId,
                deviceName = "${Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }} ${Build.MODEL.orEmpty()}".trim().ifBlank { "Android Mobile" },
                deviceType = DeviceType.MOBILE.value,
                userAgent = "MADAD Android ${Build.VERSION.RELEASE ?: "14"}",
                location = "Mardan, KPK, PK",
                ipAddress = "Primary Device",
                tokenFamilyId = "fam_demo_mobile",
                revoked = false,
                lastActiveAt = Timestamp.now(),
                createdAt = Timestamp.now()
            )
        )
    )
    private val _demoSecurityAuditLogs = MutableStateFlow(
        listOf(
            SecurityAuditLog(
                id = "sec_log_demo_1",
                userId = currentUserId,
                eventType = SecurityEventType.LOGIN_SUCCESS.value,
                deviceId = "mob_demo_primary",
                ipAddress = "Primary Device",
                metadata = "Primary mobile session verified",
                createdAt = Timestamp.now()
            )
        )
    )
    private val _securityActionError = MutableStateFlow<String?>(null)
    val securityActionError: StateFlow<String?> = _securityActionError.asStateFlow()
    private val _deleteAccountBusy = MutableStateFlow(false)
    val deleteAccountBusy: StateFlow<Boolean> = _deleteAccountBusy.asStateFlow()
    private val _bookingSubmitBusy = MutableStateFlow(false)
    val bookingSubmitBusy: StateFlow<Boolean> = _bookingSubmitBusy.asStateFlow()
    private val _bookingSubmitError = MutableStateFlow<String?>(null)
    val bookingSubmitError: StateFlow<String?> = _bookingSubmitError.asStateFlow()
    private val _selectedProviderServices = MutableStateFlow<UiState<List<ProviderService>>>(UiState.Success(emptyList()))
    val selectedProviderServices: StateFlow<UiState<List<ProviderService>>> = _selectedProviderServices.asStateFlow()
    private var providerServicesJob: kotlinx.coroutines.Job? = null
    private val _trackingEventsState = MutableStateFlow<UiState<List<BookingEvent>>>(UiState.Success(emptyList()))
    val trackingEventsState: StateFlow<UiState<List<BookingEvent>>> = _trackingEventsState.asStateFlow()
    private var trackingEventsJob: kotlinx.coroutines.Job? = null
    private val _chatMessagesState = MutableStateFlow<UiState<List<BookingMessage>>>(UiState.Success(emptyList()))
    val chatMessagesState: StateFlow<UiState<List<BookingMessage>>> = _chatMessagesState.asStateFlow()
    private var chatMessagesJob: kotlinx.coroutines.Job? = null
    private val _chatSendBusy = MutableStateFlow(false)
    val chatSendBusy: StateFlow<Boolean> = _chatSendBusy.asStateFlow()
    private val _profileSaveBusy = MutableStateFlow(false)
    val profileSaveBusy: StateFlow<Boolean> = _profileSaveBusy.asStateFlow()
    private val _profileSaveError = MutableStateFlow<String?>(null)
    val profileSaveError: StateFlow<String?> = _profileSaveError.asStateFlow()
    private val _mediaBase64Cache = MutableStateFlow<Map<String, String>>(emptyMap())
    val mediaBase64Cache: StateFlow<Map<String, String>> = _mediaBase64Cache.asStateFlow()
    private val _supportSubmitBusy = MutableStateFlow(false)
    val supportSubmitBusy: StateFlow<Boolean> = _supportSubmitBusy.asStateFlow()
    private val _supportSubmitError = MutableStateFlow<String?>(null)
    val supportSubmitError: StateFlow<String?> = _supportSubmitError.asStateFlow()
    private val _adminActionBusy = MutableStateFlow(false)
    val adminActionBusy: StateFlow<Boolean> = _adminActionBusy.asStateFlow()
    private val _adminActionError = MutableStateFlow<String?>(null)
    val adminActionError: StateFlow<String?> = _adminActionError.asStateFlow()
    private val _demoUserComplaints = MutableStateFlow<List<Complaint>>(emptyList())
    private val _demoReviews = MutableStateFlow(DEMO_MARDAN_REVIEWS)

    val preferences: StateFlow<AppPreferences> = prefsStore.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AppPreferences()
        )

    val userProfileState: StateFlow<UiState<UserProfile?>> = if (isDemoMode) {
        _demoProfile
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(_demoProfile.value)
            )
    } else {
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load user profile")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val categoriesState: StateFlow<UiState<List<ServiceCategory>>> = if (isDemoMode) {
        flowOf<UiState<List<ServiceCategory>>>(UiState.Success(DEFAULT_MARDAN_CATEGORIES))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(DEFAULT_MARDAN_CATEGORIES)
            )
    } else {
        repository.observeCategories()
            .map<List<ServiceCategory>, UiState<List<ServiceCategory>>> { list ->
                val resolved = list.filter { it.active }.ifEmpty { DEFAULT_MARDAN_CATEGORIES }
                UiState.Success(resolved)
            }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load categories")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(DEFAULT_MARDAN_CATEGORIES)
            )
    }

    val areasState: StateFlow<UiState<List<MardanArea>>> = if (isDemoMode) {
        flowOf<UiState<List<MardanArea>>>(UiState.Success(DEFAULT_MARDAN_AREAS))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(DEFAULT_MARDAN_AREAS)
            )
    } else {
        repository.observeAreas()
            .map<List<MardanArea>, UiState<List<MardanArea>>> { list ->
                val resolved = list.filter { it.active }.ifEmpty { DEFAULT_MARDAN_AREAS }
                UiState.Success(resolved)
            }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load Mardan areas")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(DEFAULT_MARDAN_AREAS)
            )
    }

    val providersState: StateFlow<UiState<List<ProviderProfile>>> = if (isDemoMode) {
        flowOf<UiState<List<ProviderProfile>>>(UiState.Success(DEMO_MARDAN_PROVIDERS))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(DEMO_MARDAN_PROVIDERS)
            )
    } else {
        repository.observeActiveProviders()
            .map<List<ProviderProfile>, UiState<List<ProviderProfile>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load providers")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val customerBookingsState: StateFlow<UiState<List<Booking>>> = if (isDemoMode) {
        _demoCustomerBookings
            .map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(DEMO_MARDAN_BOOKINGS)
            )
    } else {
        repository.observeCustomerBookings(currentUserId)
            .map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load bookings")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val notificationsState: StateFlow<UiState<List<AppNotification>>> = if (isDemoMode) {
        _demoNotifications
            .map<List<AppNotification>, UiState<List<AppNotification>>> { UiState.Success(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(DEMO_MARDAN_NOTIFICATIONS)
            )
    } else {
        repository.observeUserNotifications(currentUserId)
            .map<List<AppNotification>, UiState<List<AppNotification>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load notifications")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val myProviderState: StateFlow<UiState<ProviderProfile?>> = if (isDemoMode) {
        _demoMyProvider
            .map<ProviderProfile?, UiState<ProviderProfile?>> { UiState.Success(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(null)
            )
    } else {
        repository.observeProviderProfile(currentUserId)
            .map<ProviderProfile?, UiState<ProviderProfile?>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load provider profile")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val myServicesState: StateFlow<UiState<List<ProviderService>>> = if (isDemoMode) {
        _demoMyServices
            .map<List<ProviderService>, UiState<List<ProviderService>>> { UiState.Success(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(DEMO_MY_SERVICES)
            )
    } else {
        repository.observeProviderServices(currentUserId, includeInactive = true)
            .map<List<ProviderService>, UiState<List<ProviderService>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load provider services")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val providerBookingsState: StateFlow<UiState<List<Booking>>> = if (isDemoMode) {
        _demoProviderBookings
            .map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(DEMO_PROVIDER_BOOKINGS)
            )
    } else {
        repository.observeProviderBookings(currentUserId)
            .map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load provider bookings")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val withdrawalsState: StateFlow<UiState<List<WithdrawalRequest>>> = if (isDemoMode) {
        _demoWithdrawals
            .map<List<WithdrawalRequest>, UiState<List<WithdrawalRequest>>> { UiState.Success(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(DEMO_WITHDRAWALS)
            )
    } else {
        repository.observeProviderWithdrawals(currentUserId)
            .map<List<WithdrawalRequest>, UiState<List<WithdrawalRequest>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load withdrawals")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val linkedDevicesState: StateFlow<UiState<List<LinkedDevice>>> = if (isDemoMode) {
        _demoLinkedDevices
            .map<List<LinkedDevice>, UiState<List<LinkedDevice>>> { UiState.Success(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(_demoLinkedDevices.value)
            )
    } else {
        repository.observeLinkedDevices(currentUserId)
            .map<List<LinkedDevice>, UiState<List<LinkedDevice>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load linked devices")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val securityAuditLogsState: StateFlow<UiState<List<SecurityAuditLog>>> = if (isDemoMode) {
        _demoSecurityAuditLogs
            .map<List<SecurityAuditLog>, UiState<List<SecurityAuditLog>>> { UiState.Success(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(_demoSecurityAuditLogs.value)
            )
    } else {
        repository.observeSecurityAuditLogs(currentUserId)
            .map<List<SecurityAuditLog>, UiState<List<SecurityAuditLog>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load security activity")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val userComplaintsState: StateFlow<UiState<List<Complaint>>> = if (isDemoMode) {
        _demoUserComplaints
            .map<List<Complaint>, UiState<List<Complaint>>> { UiState.Success(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Success(emptyList())
            )
    } else {
        repository.observeUserComplaints(currentUserId)
            .map<List<Complaint>, UiState<List<Complaint>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load support tickets")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminProvidersState: StateFlow<UiState<List<ProviderProfile>>> = if (isDemoMode) {
        flowOf<UiState<List<ProviderProfile>>>(UiState.Success(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))
    } else {
        isAdmin.flatMapLatest { admin ->
            if (!admin) {
                flowOf<UiState<List<ProviderProfile>>>(UiState.Success(emptyList()))
            } else {
                repository.observeAllProvidersForAdmin()
                    .map<List<ProviderProfile>, UiState<List<ProviderProfile>>> { UiState.Success(it) }
                    .catch { error -> emit(unwrapFirestoreError(error, "Failed to load provider queue")) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminComplaintsState: StateFlow<UiState<List<Complaint>>> = if (isDemoMode) {
        flowOf<UiState<List<Complaint>>>(UiState.Success(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))
    } else {
        isAdmin.flatMapLatest { admin ->
            if (!admin) {
                flowOf<UiState<List<Complaint>>>(UiState.Success(emptyList()))
            } else {
                repository.observeAllComplaintsForAdmin()
                    .map<List<Complaint>, UiState<List<Complaint>>> { UiState.Success(it) }
                    .catch { error -> emit(unwrapFirestoreError(error, "Failed to load complaints queue")) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminWithdrawalsState: StateFlow<UiState<List<WithdrawalRequest>>> = if (isDemoMode) {
        flowOf<UiState<List<WithdrawalRequest>>>(UiState.Success(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))
    } else {
        isAdmin.flatMapLatest { admin ->
            if (!admin) {
                flowOf<UiState<List<WithdrawalRequest>>>(UiState.Success(emptyList()))
            } else {
                repository.observeAllWithdrawalsForAdmin()
                    .map<List<WithdrawalRequest>, UiState<List<WithdrawalRequest>>> { UiState.Success(it) }
                    .catch { error -> emit(unwrapFirestoreError(error, "Failed to load payout queue")) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminAuditLogsState: StateFlow<UiState<List<AuditLog>>> = if (isDemoMode) {
        flowOf<UiState<List<AuditLog>>>(UiState.Success(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))
    } else {
        isAdmin.flatMapLatest { admin ->
            if (!admin) {
                flowOf<UiState<List<AuditLog>>>(UiState.Success(emptyList()))
            } else {
                repository.observeAuditLogsForAdmin()
                    .map<List<AuditLog>, UiState<List<AuditLog>>> { UiState.Success(it) }
                    .catch { error -> emit(unwrapFirestoreError(error, "Failed to load audit logs")) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))
    }

    val reviewsState: StateFlow<UiState<List<Review>>> = if (isDemoMode) {
        _demoReviews
            .map<List<Review>, UiState<List<Review>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(_demoReviews.value))
    } else {
        repository.observeVisibleReviews()
            .map<List<Review>, UiState<List<Review>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Failed to load reviews")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)
    }

    init {
        if (!isDemoMode) {
            viewModelScope.launch {
                _isAdmin.value = repository.checkIsAdmin()
                val prefs = prefsStore.preferences.first()
                repository.ensureUserProfile(
                    preferredLang = prefs.language.code,
                    selectedAreaId = prefs.selectedAreaId.takeIf { it.isNotBlank() }
                )
                if (prefs.pendingPhoneE164.isNotBlank()) {
                    repository.updateUserPreferences(phoneE164 = prefs.pendingPhoneE164)
                    prefsStore.setPendingPhoneE164("")
                }
                repository.seedMardanPilotDefaultsIfAdmin()
                val deviceModel = "${Build.MANUFACTURER.orEmpty()} ${Build.MODEL.orEmpty()}".trim()
                    .ifBlank { "Android Mobile" }
                repository.ensurePrimaryMobileDevice(
                    deviceName = deviceModel,
                    userAgent = "MADAD Android ${Build.VERSION.RELEASE ?: ""}".trim(),
                    location = "Mardan, KPK, PK"
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _filters.value = _filters.value.copy(searchQuery = query)
    }

    fun selectCategory(categoryId: String) {
        _filters.value = _filters.value.copy(selectedCategoryId = categoryId)
    }

    fun updateProviderToggles(verifiedOnly: Boolean, availableOnly: Boolean) {
        _filters.value = _filters.value.copy(
            verifiedOnly = verifiedOnly,
            availableOnly = availableOnly
        )
    }

    fun resetFilters() {
        _filters.value = DiscoveryFilters()
    }

    fun selectArea(areaId: String) {
        viewModelScope.launch {
            prefsStore.setSelectedAreaId(areaId)
            if (isDemoMode) {
                _demoProfile.value = _demoProfile.value.copy(selectedAreaId = areaId)
            } else {
                repository.updateUserPreferences(selectedAreaId = areaId)
            }
        }
    }

    fun toggleLanguage() {
        val next = if (preferences.value.language == AppLanguage.EN) AppLanguage.UR else AppLanguage.EN
        setLanguage(next)
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsStore.setLanguage(language)
            val firestoreLang = if (language == AppLanguage.EN) "en" else "ur"
            if (isDemoMode) {
                _demoProfile.value = _demoProfile.value.copy(preferredLang = firestoreLang)
            } else {
                repository.updateUserPreferences(preferredLang = firestoreLang)
            }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setDarkMode(enabled)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsStore.setThemeMode(mode)
        }
    }

    fun setPushAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setPushAlertsEnabled(enabled)
        }
    }

    fun setEmailNotifsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setEmailNotifsEnabled(enabled)
        }
    }

    fun acceptTerms() {
        viewModelScope.launch {
            prefsStore.setTermsAccepted(true)
        }
    }

    fun acknowledgePrivacy() {
        viewModelScope.launch {
            prefsStore.setPrivacyAcknowledged(true)
        }
    }

    fun resetAppSettings() {
        viewModelScope.launch {
            prefsStore.resetAppSettings()
            if (isDemoMode) {
                _demoProfile.value = _demoProfile.value.copy(preferredLang = "en")
            } else {
                repository.updateUserPreferences(preferredLang = "en")
            }
        }
    }

    fun saveProviderSchedule(
        available: Boolean,
        workingDays: List<String>,
        workingHoursLabel: String,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _providerActionError.value = null
            _providerActionBusy.value = true
            val cleanDays = workingDays.distinct().take(7)
            val cleanHours = workingHoursLabel.trim().ifBlank { "9:00 AM - 9:00 PM" }.take(60)
            if (isDemoMode) {
                _demoMyProvider.value = _demoMyProvider.value?.copy(
                    available = available,
                    workingDays = cleanDays,
                    workingHoursLabel = cleanHours
                )
                _providerActionBusy.value = false
                onSaved()
            } else {
                val res = repository.updateProviderSchedule(available, cleanDays, cleanHours)
                _providerActionBusy.value = false
                res.onSuccess { onSaved() }.onFailure { err ->
                    _providerActionError.value = err.message ?: "Failed to save schedule"
                }
            }
        }
    }

    fun switchRole(role: UserRole) {
        viewModelScope.launch {
            if (isDemoMode) {
                _demoProfile.value = _demoProfile.value.copy(activeRole = role.value)
            } else {
                repository.updateUserPreferences(activeRole = role)
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            if (isDemoMode) {
                _demoNotifications.value = _demoNotifications.value.map {
                    if (it.id == notificationId) it.copy(readFlag = true) else it
                }
            } else {
                repository.markNotificationRead(notificationId)
            }
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            if (isDemoMode) {
                _demoNotifications.value = emptyList()
            } else {
                val ids = (notificationsState.value as? UiState.Success)?.data?.map { it.id }.orEmpty()
                repository.clearAllUserNotifications(ids)
            }
        }
    }

    fun clearProfileSaveError() {
        _profileSaveError.value = null
    }

    fun saveGpsLocation(areaId: String, lat: Double, lng: Double, address: String) {
        viewModelScope.launch {
            if (areaId.isNotBlank()) {
                prefsStore.setSelectedAreaId(areaId)
            }
            prefsStore.setLastGpsLocation(lat, lng, address)
            if (!isDemoMode && areaId.isNotBlank()) {
                repository.updateUserPreferences(selectedAreaId = areaId)
            }
        }
    }

    fun syncCurrentFcmToken() {
        if (isDemoMode) return
        viewModelScope.launch {
            repository.syncCurrentFcmToken()
        }
    }

    fun markNotificationsOsAlerted(ids: Collection<String>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            prefsStore.addAlertedNotifIds(ids)
        }
    }

    fun ensureMediaLoaded(context: Context, mediaId: String?) {
        if (mediaId.isNullOrBlank()) return
        if (_mediaBase64Cache.value.containsKey(mediaId)) return
        viewModelScope.launch {
            val cached = MediaStorageHelper.loadCachedBase64(context, mediaId)
            if (cached != null) {
                _mediaBase64Cache.update { it + (mediaId to cached) }
                return@launch
            }
            if (isDemoMode) return@launch
            repository.getMediaAsset(mediaId).onSuccess { asset ->
                if (asset != null && asset.base64Data.isNotBlank()) {
                    MediaStorageHelper.cacheMediaLocally(context, mediaId, asset.base64Data)
                    _mediaBase64Cache.update { it + (mediaId to asset.base64Data) }
                }
            }
        }
    }

    private suspend fun compressAndUploadMedia(
        context: Context,
        uri: Uri,
        purpose: MediaPurpose,
        recipientId: String? = null,
        relatedId: String? = null
    ): Result<String> {
        val compressed = MediaStorageHelper.compressImageToBase64(context, uri)
            .getOrElse { return Result.failure(it) }
        val mediaIdResult = if (isDemoMode) {
            Result.success("demo_media_${purpose.value.lowercase()}_${System.currentTimeMillis()}")
        } else {
            repository.uploadMediaAsset(
                purpose = purpose,
                base64Data = compressed.base64Data,
                byteSize = compressed.byteSize,
                recipientId = recipientId,
                relatedId = relatedId
            )
        }
        return mediaIdResult.onSuccess { mediaId ->
            MediaStorageHelper.cacheMediaLocally(context, mediaId, compressed.base64Data)
            _mediaBase64Cache.update { it + (mediaId to compressed.base64Data) }
        }
    }

    fun saveEditedProfile(
        displayName: String,
        phoneE164: String?,
        selectedAreaId: String,
        providerBio: String?,
        context: Context? = null,
        avatarUri: Uri? = null,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            _profileSaveError.value = null
            val cleanName = displayName.trim()
            if (cleanName.isBlank()) {
                _profileSaveError.value = "Please enter your full name."
                return@launch
            }
            _profileSaveBusy.value = true
            var uploadedAvatarMediaId: String? = null
            if (avatarUri != null && context != null) {
                val uploadRes = compressAndUploadMedia(context, avatarUri, MediaPurpose.AVATAR)
                if (uploadRes.isFailure) {
                    _profileSaveBusy.value = false
                    _profileSaveError.value = uploadRes.exceptionOrNull()?.message ?: "Failed to upload profile photo"
                    return@launch
                }
                uploadedAvatarMediaId = uploadRes.getOrNull()
            }
            if (selectedAreaId.isNotBlank()) {
                prefsStore.setSelectedAreaId(selectedAreaId)
            }
            if (isDemoMode) {
                _demoProfile.value = _demoProfile.value.copy(
                    displayName = cleanName.take(60),
                    phoneE164 = phoneE164?.takeIf { it.isNotBlank() } ?: _demoProfile.value.phoneE164,
                    selectedAreaId = selectedAreaId.ifBlank { _demoProfile.value.selectedAreaId },
                    avatarMediaId = uploadedAvatarMediaId ?: _demoProfile.value.avatarMediaId
                )
                val existingProv = _demoMyProvider.value
                if (existingProv != null) {
                    _demoMyProvider.value = existingProv.copy(
                        displayName = cleanName.take(60),
                        phoneE164 = phoneE164?.takeIf { it.isNotBlank() } ?: existingProv.phoneE164,
                        bio = providerBio?.trim()?.take(500) ?: existingProv.bio
                    )
                }
                _profileSaveBusy.value = false
                onSaved()
            } else {
                val res = repository.updateEditedProfile(
                    displayName = cleanName,
                    phoneE164 = phoneE164,
                    selectedAreaId = selectedAreaId,
                    providerBio = providerBio,
                    avatarMediaId = uploadedAvatarMediaId
                )
                _profileSaveBusy.value = false
                res.onSuccess {
                    onSaved()
                }.onFailure { err ->
                    _profileSaveError.value = err.message ?: "Unable to update profile"
                }
            }
        }
    }

    fun loadTrackingForBooking(booking: Booking) {
        trackingEventsJob?.cancel()
        if (isDemoMode) {
            _trackingEventsState.value = UiState.Success(
                listOf(
                    BookingEvent(
                        id = "evt_1_${booking.id}",
                        bookingId = booking.id,
                        customerId = booking.customerId,
                        providerId = booking.providerId,
                        oldStatus = "NONE",
                        newStatus = BookingStatus.REQUESTED.value,
                        actorId = booking.customerId,
                        note = "Booking placed in ${booking.areaLabel}",
                        createdAt = booking.createdAt
                    )
                )
            )
            return
        }
        _trackingEventsState.value = UiState.Loading
        trackingEventsJob = viewModelScope.launch {
            repository.observeBookingEvents(booking.id, booking.customerId)
                .catch { error ->
                    _trackingEventsState.value = unwrapFirestoreError(error, "Failed to load tracking timeline")
                }
                .collect { events ->
                    _trackingEventsState.value = UiState.Success(events)
                }
        }
    }

    fun loadChatForBooking(booking: Booking) {
        chatMessagesJob?.cancel()
        if (isDemoMode) {
            chatMessagesJob = viewModelScope.launch {
                _demoChatMessages
                    .map { list -> list.filter { it.bookingId == booking.id } }
                    .collect { filtered ->
                        _chatMessagesState.value = UiState.Success(filtered)
                    }
            }
            return
        }
        _chatMessagesState.value = UiState.Loading
        chatMessagesJob = viewModelScope.launch {
            repository.observeBookingMessages(booking)
                .catch { error ->
                    _chatMessagesState.value = unwrapFirestoreError(error, "Failed to load messages")
                }
                .collect { messages ->
                    _chatMessagesState.value = UiState.Success(messages)
                }
        }
    }

    fun sendChatMessage(
        booking: Booking,
        text: String,
        messageType: BookingMessageType = BookingMessageType.TEXT,
        locationLabel: String? = null,
        onError: (String) -> Unit = {}
    ) {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return
        viewModelScope.launch {
            _chatSendBusy.value = true
            val senderName = (userProfileState.value as? UiState.Success)?.data?.displayName
                ?.takeIf { it.isNotBlank() } ?: "MADAD User"
            if (isDemoMode) {
                val created = BookingMessage(
                    id = "demo_msg_${System.currentTimeMillis()}",
                    bookingId = booking.id,
                    customerId = booking.customerId,
                    providerId = booking.providerId,
                    senderId = currentUserId,
                    senderName = senderName,
                    text = cleanText,
                    messageType = messageType.value,
                    locationLabel = locationLabel,
                    createdAt = Timestamp.now()
                )
                _demoChatMessages.value = _demoChatMessages.value + created
                _chatSendBusy.value = false
            } else {
                val res = repository.sendBookingMessage(
                    booking = booking,
                    senderName = senderName,
                    text = cleanText,
                    messageType = messageType,
                    locationLabel = locationLabel
                )
                _chatSendBusy.value = false
                res.onFailure { err ->
                    onError(err.message ?: "Unable to send message")
                }
            }
        }
    }

    fun customerTransitionBooking(
        booking: Booking,
        newStatus: BookingStatus,
        note: String,
        confirmedPreferredAtText: String? = null,
        onResult: (Result<Unit>) -> Unit = {}
    ) {
        viewModelScope.launch {
            if (isDemoMode) {
                _demoCustomerBookings.value = _demoCustomerBookings.value.map { item ->
                    if (item.id == booking.id) {
                        item.copy(
                            status = newStatus.value,
                            preferredAtText = confirmedPreferredAtText ?: item.preferredAtText,
                            updatedAt = Timestamp.now()
                        )
                    } else item
                }
                onResult(Result.success(Unit))
            } else {
                val res = repository.transitionBookingStatus(
                    booking = booking,
                    newStatus = newStatus,
                    note = note,
                    confirmedPreferredAtText = confirmedPreferredAtText
                )
                onResult(res)
            }
        }
    }

    fun submitBookingReview(
        booking: Booking,
        rating: Long,
        comment: String,
        onDone: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            if (isDemoMode) {
                _demoCustomerBookings.value = _demoCustomerBookings.value.map { item ->
                    if (item.id == booking.id) item.copy(reviewed = true, updatedAt = Timestamp.now()) else item
                }
                val reviewerName = _demoProfile.value.displayName.ifBlank { "Mardan Customer" }
                val newReview = Review(
                    id = "demo_rev_${System.currentTimeMillis()}",
                    bookingId = booking.id,
                    customerId = currentUserId,
                    customerName = reviewerName,
                    providerId = booking.providerId,
                    rating = rating.coerceIn(1L, 5L),
                    comment = comment.trim().take(500),
                    moderationStatus = "VISIBLE",
                    createdAt = Timestamp.now()
                )
                _demoReviews.value = listOf(newReview) + _demoReviews.value
                onDone(Result.success(Unit))
            } else {
                val res = repository.submitReviewOnce(booking, rating, comment)
                onDone(res)
            }
        }
    }

    fun clearProviderActionError() {
        _providerActionError.value = null
    }

    fun saveProviderRegistration(
        profile: ProviderProfile,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            _providerActionError.value = null
            _providerActionBusy.value = true
            if (isDemoMode) {
                val existing = _demoMyProvider.value
                _demoMyProvider.value = if (existing == null) {
                    profile.copy(
                        id = currentUserId,
                        userId = currentUserId,
                        verificationStatus = VerificationStatus.UNVERIFIED.value,
                        ratingAvg = 4.8,
                        reviewCount = 25,
                        completedCount = 24
                    )
                } else {
                    existing.copy(
                        displayName = profile.displayName,
                        businessType = profile.businessType,
                        phoneE164 = profile.phoneE164,
                        bio = profile.bio,
                        experienceYears = profile.experienceYears,
                        categoryIds = profile.categoryIds,
                        coverageAreaIds = profile.coverageAreaIds,
                        workingHoursLabel = profile.workingHoursLabel
                    )
                }
                _demoProfile.value = _demoProfile.value.copy(
                    providerEnabled = true,
                    activeRole = UserRole.PROVIDER.value,
                    phoneE164 = profile.phoneE164
                )
                _providerActionBusy.value = false
                onSaved()
            } else {
                val res = repository.registerOrUpdateProvider(profile)
                _providerActionBusy.value = false
                res.onSuccess {
                    onSaved()
                }.onFailure { err ->
                    _providerActionError.value = err.message ?: "Unable to save provider profile"
                }
            }
        }
    }

    fun submitProviderKyc(
        context: Context,
        docType: String,
        cnicUri: Uri,
        selfieUri: Uri,
        workProofUri: Uri?,
        onSubmitted: () -> Unit
    ) {
        viewModelScope.launch {
            _providerActionError.value = null
            _providerActionBusy.value = true

            val cnicRes = compressAndUploadMedia(context, cnicUri, MediaPurpose.KYC, relatedId = "kyc_cnic")
            val cnicId = cnicRes.getOrElse { err ->
                _providerActionBusy.value = false
                _providerActionError.value = err.message ?: "Failed to upload CNIC photo"
                return@launch
            }

            val selfieRes = compressAndUploadMedia(context, selfieUri, MediaPurpose.KYC, relatedId = "kyc_selfie")
            val selfieId = selfieRes.getOrElse { err ->
                _providerActionBusy.value = false
                _providerActionError.value = err.message ?: "Failed to upload profile photo"
                return@launch
            }

            val proofId = if (workProofUri != null) {
                val proofRes = compressAndUploadMedia(context, workProofUri, MediaPurpose.KYC, relatedId = "kyc_proof")
                proofRes.getOrElse { err ->
                    _providerActionBusy.value = false
                    _providerActionError.value = err.message ?: "Failed to upload work proof"
                    return@launch
                }
            } else {
                null
            }

            val docRefSummary = buildString {
                append("media:cnic=").append(cnicId)
                append("|selfie=").append(selfieId)
                if (!proofId.isNullOrBlank()) {
                    append("|proof=").append(proofId)
                }
            }.take(500)

            if (isDemoMode) {
                val existing = _demoMyProvider.value
                if (existing != null) {
                    _demoMyProvider.value = existing.copy(
                        verificationStatus = VerificationStatus.PENDING.value,
                        kycDocType = docType,
                        kycDocRef = docRefSummary
                    )
                }
                _providerActionBusy.value = false
                onSubmitted()
            } else {
                val res = repository.submitProviderKyc(docType, docRefSummary)
                _providerActionBusy.value = false
                res.onSuccess {
                    onSubmitted()
                }.onFailure { err ->
                    _providerActionError.value = err.message ?: "Unable to submit verification documents"
                }
            }
        }
    }

    fun setProviderAvailability(available: Boolean) {
        viewModelScope.launch {
            _providerActionError.value = null
            if (isDemoMode) {
                _demoMyProvider.value = _demoMyProvider.value?.copy(available = available)
            } else {
                val res = repository.setProviderAvailability(available)
                res.onFailure { err ->
                    _providerActionError.value = err.message ?: "Failed to update availability"
                }
            }
        }
    }

    fun saveProviderService(
        service: ProviderService,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            _providerActionError.value = null
            _providerActionBusy.value = true
            if (isDemoMode) {
                val list = _demoMyServices.value.toMutableList()
                if (service.id.isBlank()) {
                    val newId = "demo_svc_${System.currentTimeMillis()}"
                    list.add(0, service.copy(id = newId, providerId = currentUserId))
                } else {
                    val idx = list.indexOfFirst { it.id == service.id }
                    if (idx >= 0) {
                        list[idx] = service
                    } else {
                        list.add(0, service)
                    }
                }
                _demoMyServices.value = list
                _providerActionBusy.value = false
                onSaved()
            } else {
                val res = repository.saveProviderService(service)
                _providerActionBusy.value = false
                res.onSuccess {
                    onSaved()
                }.onFailure { err ->
                    _providerActionError.value = err.message ?: "Failed to save service"
                }
            }
        }
    }

    fun deleteProviderService(serviceId: String) {
        viewModelScope.launch {
            _providerActionError.value = null
            if (isDemoMode) {
                _demoMyServices.value = _demoMyServices.value.filterNot { it.id == serviceId }
            } else {
                val res = repository.deleteProviderService(serviceId)
                res.onFailure { err ->
                    _providerActionError.value = err.message ?: "Failed to delete service"
                }
            }
        }
    }

    fun transitionBookingStatus(
        booking: Booking,
        newStatus: BookingStatus,
        note: String,
        proposedAtText: String? = null
    ) {
        viewModelScope.launch {
            _providerActionError.value = null
            if (isDemoMode) {
                _demoProviderBookings.value = _demoProviderBookings.value.map { item ->
                    if (item.id == booking.id) {
                        item.copy(
                            status = newStatus.value,
                            proposedAtText = proposedAtText ?: item.proposedAtText
                        )
                    } else {
                        item
                    }
                }
            } else {
                val res = repository.transitionBookingStatus(
                    booking = booking,
                    newStatus = newStatus,
                    note = note,
                    proposedAtText = proposedAtText
                )
                res.onFailure { err ->
                    _providerActionError.value = err.message ?: "Failed to update booking"
                }
            }
        }
    }

    fun submitWithdrawalRequest(
        amountPkr: Long,
        feePkr: Long,
        method: WithdrawalMethod,
        accountLabel: String,
        payoutAccountRaw: String = "",
        payoutBankName: String = "",
        payoutHolderTitle: String = "",
        onSubmitted: () -> Unit
    ) {
        viewModelScope.launch {
            _providerActionError.value = null
            _providerActionBusy.value = true
            val request = WithdrawalRequest(
                providerId = currentUserId,
                amountPkr = amountPkr,
                feePkr = feePkr,
                netAmountPkr = (amountPkr - feePkr).coerceAtLeast(1L),
                method = method.value,
                accountLabel = accountLabel.trim(),
                status = WithdrawalStatus.PENDING.value
            )
            if (isDemoMode) {
                val created = request.copy(
                    id = "demo_wd_${System.currentTimeMillis()}",
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
                _demoWithdrawals.value = listOf(created) + _demoWithdrawals.value
                if (payoutAccountRaw.isNotBlank()) {
                    prefsStore.setSavedPayoutDefaults(method.value, payoutAccountRaw, payoutBankName, payoutHolderTitle)
                }
                _providerActionBusy.value = false
                onSubmitted()
            } else {
                val res = repository.requestWithdrawal(request)
                _providerActionBusy.value = false
                res.onSuccess {
                    if (payoutAccountRaw.isNotBlank()) {
                        prefsStore.setSavedPayoutDefaults(method.value, payoutAccountRaw, payoutBankName, payoutHolderTitle)
                    }
                    onSubmitted()
                }.onFailure { err ->
                    _providerActionError.value = err.message ?: "Failed to submit withdrawal request"
                }
            }
        }
    }

    fun clearBookingSubmitError() {
        _bookingSubmitError.value = null
    }

    fun loadServicesForProvider(provider: ProviderProfile) {
        providerServicesJob?.cancel()
        if (isDemoMode) {
            _selectedProviderServices.value = UiState.Success(demoServicesForProvider(provider))
            return
        }
        _selectedProviderServices.value = UiState.Loading
        providerServicesJob = viewModelScope.launch {
            repository.observeProviderServices(provider.userId.ifBlank { provider.id }, includeInactive = false)
                .catch { error ->
                    _selectedProviderServices.value = unwrapFirestoreError(error, "Failed to load services")
                }
                .collect { services ->
                    _selectedProviderServices.value = UiState.Success(services)
                }
        }
    }

    fun createCustomerBooking(
        provider: ProviderProfile,
        serviceId: String,
        serviceTitle: String,
        areaId: String,
        areaLabel: String,
        addressInstructions: String,
        issueDescription: String,
        paymentMethod: PaymentMethod,
        paymentOptionLabel: String,
        estimatedPricePkr: Long,
        preferredAtText: String,
        context: Context? = null,
        paymentChannel: String? = null,
        paymentReference: String? = null,
        receiptUri: Uri? = null,
        onCreated: (bookingId: String) -> Unit
    ) {
        viewModelScope.launch {
            _bookingSubmitError.value = null
            val trimmedIssue = issueDescription.trim()
            if (trimmedIssue.length < 3) {
                _bookingSubmitError.value = "Please enter at least 3 characters describing your work."
                return@launch
            }
            val providerUid = provider.userId.ifBlank { provider.id }
            if (providerUid == currentUserId && !isDemoMode) {
                _bookingSubmitError.value = "You cannot book your own provider profile."
                return@launch
            }
            _bookingSubmitBusy.value = true
            var uploadedReceiptMediaId: String? = null
            if (receiptUri != null && context != null) {
                val receiptRes = compressAndUploadMedia(
                    context = context,
                    uri = receiptUri,
                    purpose = MediaPurpose.RECEIPT,
                    recipientId = providerUid
                )
                if (receiptRes.isFailure) {
                    _bookingSubmitBusy.value = false
                    _bookingSubmitError.value = receiptRes.exceptionOrNull()?.message ?: "Failed to upload payment receipt"
                    return@launch
                }
                uploadedReceiptMediaId = receiptRes.getOrNull()
            }
            val profile = (userProfileState.value as? UiState.Success)?.data
            val customerName = profile?.displayName?.takeIf { it.isNotBlank() } ?: "MADAD Customer"
            val customerPhone = profile?.phoneE164.orEmpty()
            val noteSuffix = buildString {
                if (paymentOptionLabel.isNotBlank()) append(" [$paymentOptionLabel]")
                if (!paymentReference.isNullOrBlank()) append(" [TID: ${paymentReference.trim()}]")
            }
            val fullIssue = (trimmedIssue + noteSuffix).take(500)
            val booking = Booking(
                customerId = currentUserId,
                customerName = customerName,
                customerPhone = customerPhone,
                providerId = providerUid,
                providerName = provider.displayName,
                serviceId = serviceId.ifBlank { "standard_visit" },
                serviceTitle = serviceTitle.ifBlank { "Service Visit" },
                areaId = areaId.ifBlank { "sheikh_maltoon" },
                areaLabel = areaLabel.ifBlank { "Mardan" },
                addressInstructions = addressInstructions.trim().take(200),
                issueDescription = fullIssue,
                paymentMethod = paymentMethod.value,
                paymentChannel = paymentChannel?.take(32),
                paymentReference = paymentReference?.trim()?.take(80),
                paymentReceiptMediaId = uploadedReceiptMediaId,
                estimatedPricePkr = estimatedPricePkr.coerceAtLeast(0L),
                preferredAtText = preferredAtText.trim().ifBlank { "Today • 10:00 AM" },
                status = BookingStatus.REQUESTED.value,
                idempotencyKey = "bk_${System.currentTimeMillis()}_${providerUid.take(8)}"
            )
            if (isDemoMode) {
                val generatedId = "MD${java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())}-${(1000..9999).random()}"
                val created = booking.copy(
                    id = generatedId,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
                _demoCustomerBookings.value = listOf(created) + _demoCustomerBookings.value
                _demoNotifications.value = listOf(
                    AppNotification(
                        id = "demo_notif_${System.currentTimeMillis()}",
                        userId = currentUserId,
                        actorId = currentUserId,
                        type = "BOOKING_CONFIRMED",
                        title = "Booking Confirmed",
                        body = "Your booking #$generatedId with ${provider.displayName} has been placed.",
                        relatedId = generatedId,
                        readFlag = false,
                        createdAt = Timestamp.now()
                    )
                ) + _demoNotifications.value
                _bookingSubmitBusy.value = false
                onCreated(generatedId)
            } else {
                val res = repository.createBookingWithEvent(booking)
                _bookingSubmitBusy.value = false
                res.onSuccess { id ->
                    onCreated(id)
                }.onFailure { err ->
                    _bookingSubmitError.value = err.message ?: "Unable to complete booking"
                }
            }
        }
    }

    // --- MOBILE SESSIONS & ACCOUNT DELETION ---

    val currentMobileDeviceId: String
        get() = if (isDemoMode) "mob_demo_primary" else "mob_${currentUserId.take(40)}"

    fun clearSecurityActionError() {
        _securityActionError.value = null
    }

    fun revokeLinkedDevice(device: LinkedDevice, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _securityActionError.value = null
            if (isDemoMode) {
                _demoLinkedDevices.value = _demoLinkedDevices.value.map {
                    if (it.id == device.id) it.copy(revoked = true, updatedAt = Timestamp.now()) else it
                }
                _demoSecurityAuditLogs.value = listOf(
                    SecurityAuditLog(
                        id = "sec_${System.currentTimeMillis()}",
                        userId = currentUserId,
                        eventType = SecurityEventType.DEVICE_REVOKED.value,
                        deviceId = device.id,
                        ipAddress = device.ipAddress,
                        metadata = "Revoked ${device.deviceName} (${device.location})",
                        createdAt = Timestamp.now()
                    )
                ) + _demoSecurityAuditLogs.value
                onDone()
            } else {
                val res = repository.revokeLinkedDevice(device)
                res.onSuccess { onDone() }.onFailure { err ->
                    _securityActionError.value = err.message ?: "Failed to revoke session"
                }
            }
        }
    }

    fun revokeAllOtherSessions(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _securityActionError.value = null
            val currentDevices = (linkedDevicesState.value as? UiState.Success)?.data.orEmpty()
            val otherActive = currentDevices.filter { it.id != currentMobileDeviceId && !it.revoked }
            if (otherActive.isEmpty()) return@launch
            if (isDemoMode) {
                _demoLinkedDevices.value = _demoLinkedDevices.value.map {
                    if (it.id != currentMobileDeviceId) it.copy(revoked = true, updatedAt = Timestamp.now()) else it
                }
                _demoSecurityAuditLogs.value = listOf(
                    SecurityAuditLog(
                        id = "sec_${System.currentTimeMillis()}",
                        userId = currentUserId,
                        eventType = SecurityEventType.ALL_DEVICES_REVOKED.value,
                        deviceId = currentMobileDeviceId,
                        ipAddress = "Primary Device",
                        metadata = "Revoked ${otherActive.size} other mobile session(s)",
                        createdAt = Timestamp.now()
                    )
                ) + _demoSecurityAuditLogs.value
                onDone()
            } else {
                val res = repository.revokeAllOtherSessions(currentDevices, currentMobileDeviceId)
                res.onSuccess { onDone() }.onFailure { err ->
                    _securityActionError.value = err.message ?: "Failed to revoke other sessions"
                }
            }
        }
    }

    fun deleteAccount(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (isDemoMode) {
                onFailure("DEMO_MODE_ACCOUNT_DELETE")
                return@launch
            }
            _deleteAccountBusy.value = true
            val res = repository.deleteAccountCascade()
            _deleteAccountBusy.value = false
            res.onSuccess {
                onSuccess()
            }.onFailure { err ->
                onFailure(err.message ?: "Unable to delete account")
            }
        }
    }

    // --- SUPPORT TICKETS & ADMIN PANEL ACTIONS ---

    fun clearSupportSubmitError() {
        _supportSubmitError.value = null
    }

    fun submitSupportComplaint(
        reason: String,
        description: String,
        bookingId: String? = null,
        onSubmitted: () -> Unit
    ) {
        viewModelScope.launch {
            _supportSubmitError.value = null
            val cleanReason = reason.trim()
            val cleanDesc = description.trim()
            if (cleanReason.length < 2) {
                _supportSubmitError.value = "Please choose or enter a support topic."
                return@launch
            }
            if (cleanDesc.length < 5) {
                _supportSubmitError.value = "Please describe your issue in at least 5 characters."
                return@launch
            }
            _supportSubmitBusy.value = true
            val reporterName = (userProfileState.value as? UiState.Success)?.data?.displayName
                ?.takeIf { it.isNotBlank() } ?: "MADAD User"
            val complaint = Complaint(
                reporterId = currentUserId,
                reporterName = reporterName,
                bookingId = bookingId?.trim()?.takeIf { it.isNotBlank() },
                reason = cleanReason.take(100),
                description = cleanDesc.take(600),
                status = ComplaintStatus.OPEN.value
            )
            if (isDemoMode) {
                val created = complaint.copy(
                    id = "demo_cmp_${System.currentTimeMillis()}",
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )
                _demoUserComplaints.value = listOf(created) + _demoUserComplaints.value
                _supportSubmitBusy.value = false
                onSubmitted()
            } else {
                val res = repository.createComplaint(complaint)
                _supportSubmitBusy.value = false
                res.onSuccess {
                    onSubmitted()
                }.onFailure { err ->
                    _supportSubmitError.value = err.message ?: "Unable to submit support ticket"
                }
            }
        }
    }

    fun clearAdminActionError() {
        _adminActionError.value = null
    }

    fun submitAdminKycDecision(
        providerId: String,
        newStatus: VerificationStatus,
        identityChecked: Boolean,
        qualificationChecked: Boolean,
        note: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _adminActionError.value = null
            _adminActionBusy.value = true
            val res = repository.submitAdminVerificationDecision(
                providerId = providerId,
                newStatus = newStatus,
                identityChecked = identityChecked,
                qualificationChecked = qualificationChecked,
                note = note.trim()
            )
            _adminActionBusy.value = false
            res.onSuccess { onDone() }.onFailure { err ->
                _adminActionError.value = err.message ?: "Failed to update verification status"
            }
        }
    }

    fun submitAdminProviderStatus(
        providerId: String,
        newStatus: AccountStatus,
        reason: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _adminActionError.value = null
            _adminActionBusy.value = true
            val res = repository.submitAdminProviderStatus(
                providerId = providerId,
                newStatus = newStatus,
                reason = reason
            )
            _adminActionBusy.value = false
            res.onSuccess { onDone() }.onFailure { err ->
                _adminActionError.value = err.message ?: "Failed to update provider status"
            }
        }
    }

    fun submitAdminComplaintDecision(
        complaint: Complaint,
        newStatus: ComplaintStatus,
        resolution: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _adminActionError.value = null
            _adminActionBusy.value = true
            val res = repository.submitAdminComplaintDecision(
                complaint = complaint,
                newStatus = newStatus,
                resolution = resolution
            )
            _adminActionBusy.value = false
            res.onSuccess { onDone() }.onFailure { err ->
                _adminActionError.value = err.message ?: "Failed to update complaint"
            }
        }
    }

    fun submitAdminWithdrawalDecision(
        withdrawal: WithdrawalRequest,
        newStatus: WithdrawalStatus,
        note: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _adminActionError.value = null
            _adminActionBusy.value = true
            val res = repository.submitAdminWithdrawalDecision(
                withdrawal = withdrawal,
                newStatus = newStatus,
                note = note
            )
            _adminActionBusy.value = false
            res.onSuccess { onDone() }.onFailure { err ->
                _adminActionError.value = err.message ?: "Failed to update withdrawal"
            }
        }
    }

    private fun demoServicesForProvider(provider: ProviderProfile): List<ProviderService> {
        val cat = provider.categoryIds.firstOrNull() ?: "plumber"
        return when (cat) {
            "plumber" -> listOf(
                ProviderService(
                    id = "${provider.id}_svc_1",
                    providerId = provider.id,
                    categoryId = "plumber",
                    title = "Home Plumbing Service",
                    description = "Expert plumbing services for home and office. Leak repair, taps, mixers & pipe fitting.",
                    priceType = PriceType.FIXED.value,
                    priceMinPkr = 1500L,
                    priceMaxPkr = 1500L
                ),
                ProviderService(
                    id = "${provider.id}_svc_2",
                    providerId = provider.id,
                    categoryId = "plumber",
                    title = "Water Motor & Geyser Checkup",
                    description = "Motor installation, non-return valve & hot water geyser servicing.",
                    priceType = PriceType.STARTING_FROM.value,
                    priceMinPkr = 2000L,
                    priceMaxPkr = 3200L
                )
            )
            "electrician" -> listOf(
                ProviderService(
                    id = "${provider.id}_svc_1",
                    providerId = provider.id,
                    categoryId = "electrician",
                    title = "Electrical Wiring & Fault Repair",
                    description = "Breaker panel, UPS / solar inverter wiring, socket & short-circuit repair.",
                    priceType = PriceType.FIXED.value,
                    priceMinPkr = 1200L,
                    priceMaxPkr = 1200L
                ),
                ProviderService(
                    id = "${provider.id}_svc_2",
                    providerId = provider.id,
                    categoryId = "electrician",
                    title = "Ceiling Fan & Switchboard Setup",
                    description = "New dimmer, ceiling fan, LED fitting and distribution board maintenance.",
                    priceType = PriceType.STARTING_FROM.value,
                    priceMinPkr = 1800L,
                    priceMaxPkr = 2800L
                )
            )
            "ac_technician" -> listOf(
                ProviderService(
                    id = "${provider.id}_svc_1",
                    providerId = provider.id,
                    categoryId = "ac_technician",
                    title = "Split AC Master Service",
                    description = "Complete indoor/outdoor pressure wash, drain flush and cooling check.",
                    priceType = PriceType.FIXED.value,
                    priceMinPkr = 2500L,
                    priceMaxPkr = 2500L
                ),
                ProviderService(
                    id = "${provider.id}_svc_2",
                    providerId = provider.id,
                    categoryId = "ac_technician",
                    title = "AC Gas Refill & Leak Test",
                    description = "Nitrogen pressure test, flare nut tightening and R32/R410 refrigerant refill.",
                    priceType = PriceType.STARTING_FROM.value,
                    priceMinPkr = 4500L,
                    priceMaxPkr = 6500L
                )
            )
            else -> listOf(
                ProviderService(
                    id = "${provider.id}_svc_1",
                    providerId = provider.id,
                    categoryId = cat,
                    title = "${provider.displayName} Visit",
                    description = provider.bio.ifBlank { "Complete inspection and reliable local service in Mardan." },
                    priceType = PriceType.STARTING_FROM.value,
                    priceMinPkr = 1500L,
                    priceMaxPkr = 2500L
                )
            )
        }
    }

    private fun <T> unwrapFirestoreError(error: Throwable, fallback: String): UiState<T> {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        if (BuildConfig.DEBUG) {
            Log.w(TAG, "$fallback (${rootError::class.java.simpleName})")
        }
        return UiState.Error(fallback)
    }

    private companion object {
        const val TAG = "FoundationVM"
        const val STOP_TIMEOUT_MILLIS = 5000L

        val DEFAULT_MARDAN_CATEGORIES = listOf(
            ServiceCategory(id = "plumber", slug = "plumber", nameEn = "Plumber", nameUr = "پلمبر", iconKey = "plumbing", sortOrder = 1),
            ServiceCategory(id = "electrician", slug = "electrician", nameEn = "Electrician", nameUr = "الیکٹریشن", iconKey = "bolt", sortOrder = 2),
            ServiceCategory(id = "carpenter", slug = "carpenter", nameEn = "Carpenter", nameUr = "بڑھئی", iconKey = "carpenter", sortOrder = 3),
            ServiceCategory(id = "painter", slug = "painter", nameEn = "Painter", nameUr = "پینٹر", iconKey = "format_paint", sortOrder = 4),
            ServiceCategory(id = "ac_technician", slug = "ac-technician", nameEn = "AC Tech", nameUr = "اے سی ٹیکنیشن", iconKey = "ac_unit", sortOrder = 5),
            ServiceCategory(id = "cleaner", slug = "cleaner", nameEn = "Cleaner", nameUr = "صفائی والا", iconKey = "cleaning_services", sortOrder = 6),
            ServiceCategory(id = "mechanic", slug = "mechanic", nameEn = "Mechanic", nameUr = "مکینک", iconKey = "build", sortOrder = 7),
            ServiceCategory(id = "home_tutor", slug = "home-tutor", nameEn = "Home Tutor", nameUr = "ہوم ٹیوٹر", iconKey = "school", sortOrder = 8)
        )

        val DEFAULT_MARDAN_AREAS = listOf(
            MardanArea(id = "sheikh_maltoon", city = "Mardan", nameEn = "Sheikh Maltoon Town", nameUr = "شیخ ملتون ٹاؤن", sortOrder = 1),
            MardanArea(id = "par_hoti", city = "Mardan", nameEn = "Par Hoti", nameUr = "پار ہوتی", sortOrder = 2),
            MardanArea(id = "city_bazaar", city = "Mardan", nameEn = "City Bazaar", nameUr = "سٹی بازار", sortOrder = 3),
            MardanArea(id = "baghdada", city = "Mardan", nameEn = "Baghdada", nameUr = "بغدادہ", sortOrder = 4),
            MardanArea(id = "gujar_garhi", city = "Mardan", nameEn = "Gujar Garhi", nameUr = "گجر گڑھی", sortOrder = 5),
            MardanArea(id = "college_chowk", city = "Mardan", nameEn = "College Chowk / Bank Road", nameUr = "کالج چوک / بینک روڈ", sortOrder = 6),
            MardanArea(id = "takht_bhai_road", city = "Mardan", nameEn = "Takht Bhai Road", nameUr = "تخت بھائی روڈ", sortOrder = 7)
        )

        val DEMO_MARDAN_PROVIDERS = listOf(
            ProviderProfile(
                id = "demo_prov_1",
                userId = "demo_prov_1",
                displayName = "Bilal Plumbing Works",
                bio = "Complete kitchen, bathroom pipe fitting, geyser & water motor repair across Mardan.",
                experienceYears = 7,
                categoryIds = listOf("plumber"),
                coverageAreaIds = listOf("sheikh_maltoon", "par_hoti", "college_chowk"),
                available = true,
                verificationStatus = VerificationStatus.VERIFIED.value,
                ratingAvg = 4.9,
                reviewCount = 42
            ),
            ProviderProfile(
                id = "demo_prov_2",
                userId = "demo_prov_2",
                displayName = "Hoti Electric & Solar",
                bio = "UPS, solar inverter wiring, circuit breaker & home fault diagnostics.",
                experienceYears = 9,
                categoryIds = listOf("electrician"),
                coverageAreaIds = listOf("par_hoti", "city_bazaar", "baghdada"),
                available = true,
                verificationStatus = VerificationStatus.VERIFIED.value,
                ratingAvg = 4.8,
                reviewCount = 31
            ),
            ProviderProfile(
                id = "demo_prov_3",
                userId = "demo_prov_3",
                displayName = "KPK Woodcraft & Doors",
                bio = "Custom wooden doors, kitchen cabinets, wardrobe & furniture polish.",
                experienceYears = 11,
                categoryIds = listOf("carpenter"),
                coverageAreaIds = listOf("sheikh_maltoon", "gujar_garhi", "takht_bhai_road"),
                available = true,
                verificationStatus = VerificationStatus.VERIFIED.value,
                ratingAvg = 4.7,
                reviewCount = 19
            ),
            ProviderProfile(
                id = "demo_prov_4",
                userId = "demo_prov_4",
                displayName = "ChillZone AC & Fridge Care",
                bio = "Inverter split AC gas refill, master service, PCB & deep freezer repair.",
                experienceYears = 6,
                categoryIds = listOf("ac_technician"),
                coverageAreaIds = listOf("sheikh_maltoon", "college_chowk", "city_bazaar"),
                available = true,
                verificationStatus = VerificationStatus.VERIFIED.value,
                ratingAvg = 4.9,
                reviewCount = 28
            ),
            ProviderProfile(
                id = "demo_prov_5",
                userId = "demo_prov_5",
                displayName = "Mardan Clean & Paint Crew",
                bio = "Home deep cleaning, water tank wash, interior distemper & weather-shield painting.",
                experienceYears = 5,
                categoryIds = listOf("painter", "cleaner"),
                coverageAreaIds = listOf("baghdada", "par_hoti", "sheikh_maltoon"),
                available = false,
                verificationStatus = VerificationStatus.PENDING.value,
                ratingAvg = 4.6,
                reviewCount = 14
            )
        )

        val DEMO_MARDAN_BOOKINGS = listOf(
            Booking(
                id = "MD20261208-0012",
                customerId = "demo_preview_user",
                customerName = "Mardan Demo Tester",
                customerPhone = "+923001234567",
                providerId = "demo_prov_1",
                providerName = "Bilal Plumbing Works",
                serviceId = "svc_1",
                serviceTitle = "Kitchen Sink & Pipe Leakage Repair",
                areaId = "sheikh_maltoon",
                areaLabel = "Sheikh Maltoon Town, Mardan",
                estimatedPricePkr = 1500L,
                preferredAtText = "Today • 4:00 PM",
                status = BookingStatus.ACCEPTED.value,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 45L * 60L * 1000L))
            ),
            Booking(
                id = "MD20261207-0009",
                customerId = "demo_preview_user",
                customerName = "Mardan Demo Tester",
                customerPhone = "+923001234567",
                providerId = "demo_prov_2",
                providerName = "Hoti Electric & Solar",
                serviceId = "svc_2",
                serviceTitle = "UPS & Breaker Fault Check",
                areaId = "par_hoti",
                areaLabel = "Par Hoti, Mardan",
                estimatedPricePkr = 1800L,
                preferredAtText = "Yesterday • 2:00 PM",
                status = BookingStatus.COMPLETED.value,
                reviewed = false,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 26L * 3600L * 1000L))
            )
        )

        val DEMO_BOOKING_MESSAGES = listOf(
            BookingMessage(
                id = "demo_msg_1",
                bookingId = "MD20261208-0012",
                customerId = "demo_preview_user",
                providerId = "demo_prov_1",
                senderId = "demo_preview_user",
                senderName = "Mardan Demo Tester",
                text = "Assalam-o-Alaikum Bilal bhai, when will you arrive?",
                messageType = BookingMessageType.TEXT.value,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 20L * 60L * 1000L))
            ),
            BookingMessage(
                id = "demo_msg_2",
                bookingId = "MD20261208-0012",
                customerId = "demo_preview_user",
                providerId = "demo_prov_1",
                senderId = "demo_prov_1",
                senderName = "Bilal Plumbing Works",
                text = "Walaikum Assalam! I am on the way, arriving in ~15 minutes.",
                messageType = BookingMessageType.TEXT.value,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 16L * 60L * 1000L))
            ),
            BookingMessage(
                id = "demo_msg_3",
                bookingId = "MD20261208-0012",
                customerId = "demo_preview_user",
                providerId = "demo_prov_1",
                senderId = "demo_prov_1",
                senderName = "Bilal Plumbing Works",
                text = "Near Sector D, Sheikh Maltoon Town (2.5 km away)",
                messageType = BookingMessageType.LOCATION.value,
                locationLabel = "Sheikh Maltoon Town, Mardan",
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 12L * 60L * 1000L))
            )
        )

        val DEMO_MARDAN_NOTIFICATIONS = listOf(
            AppNotification(
                id = "demo_notif_1",
                userId = "demo_preview_user",
                actorId = "demo_prov_1",
                type = "BOOKING_ACCEPTED",
                title = "Booking Confirmed",
                body = "Your booking #MD20261208-0012 with Bilal Plumbing Works has been confirmed.",
                relatedId = "MD20261208-0012",
                readFlag = false,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 2L * 60L * 1000L))
            ),
            AppNotification(
                id = "demo_notif_2",
                userId = "demo_preview_user",
                actorId = "demo_prov_1",
                type = "NEW_MESSAGE",
                title = "New Message from Bilal Plumbing Works",
                body = "I am on the way, arriving in ~15 minutes.",
                relatedId = "MD20261208-0012",
                readFlag = false,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 12L * 60L * 1000L))
            ),
            AppNotification(
                id = "demo_notif_3",
                userId = "demo_preview_user",
                actorId = "system",
                type = "SPECIAL_OFFER",
                title = "Special Offer in Mardan",
                body = "Use code MADAD20 for 20% off your first plumbing or AC service!",
                readFlag = true,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 3600L * 1000L))
            ),
            AppNotification(
                id = "demo_notif_4",
                userId = "demo_preview_user",
                actorId = "demo_prov_2",
                type = "BOOKING_COMPLETED",
                title = "Booking Completed",
                body = "Your booking #MD20261207-0009 with Hoti Electric & Solar is completed.",
                relatedId = "MD20261207-0009",
                readFlag = true,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 24L * 3600L * 1000L))
            )
        )

        val DEMO_MY_SERVICES = listOf(
            ProviderService(
                id = "demo_svc_1",
                providerId = "demo_preview_user",
                categoryId = "plumber",
                title = "Kitchen Sink & Tap Repair",
                titleUr = "کچن سنک اور نل مرمت",
                description = "Full inspection, washer replacement, mixer fitting & drainage clearing.",
                priceType = PriceType.STARTING_FROM.value,
                priceMinPkr = 1200L,
                priceMaxPkr = 2500L,
                active = true
            ),
            ProviderService(
                id = "demo_svc_2",
                providerId = "demo_preview_user",
                categoryId = "plumber",
                title = "Water Motor & Tank Pipe Fitting",
                titleUr = "واٹر موٹر اور ٹینکی پائپ فٹنگ",
                description = "Motor installation, check valve and roof tank outlet repair.",
                priceType = PriceType.FIXED.value,
                priceMinPkr = 2000L,
                priceMaxPkr = 2000L,
                active = true
            )
        )

        val DEMO_PROVIDER_BOOKINGS = listOf(
            Booking(
                id = "MD20261208-0045",
                customerId = "cust_1",
                customerName = "Hamza Khan",
                customerPhone = "+923129876543",
                providerId = "demo_preview_user",
                providerName = "Mardan Demo Tester",
                serviceId = "demo_svc_1",
                serviceTitle = "Home Plumbing Service",
                areaId = "sheikh_maltoon",
                areaLabel = "Sheikh Maltoon Town",
                issueDescription = "Kitchen sink pipe is leaking under cabinet.",
                estimatedPricePkr = 1500L,
                preferredAtText = "Dec 8, 2026 • 10:30 AM",
                status = BookingStatus.REQUESTED.value,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 2L * 3600L * 1000L))
            ),
            Booking(
                id = "MD20261208-0044",
                customerId = "cust_2",
                customerName = "Sanaullah Afridi",
                customerPhone = "+923339112233",
                providerId = "demo_preview_user",
                providerName = "Mardan Demo Tester",
                serviceId = "demo_svc_2",
                serviceTitle = "Water Motor & Tap Fitting",
                areaId = "par_hoti",
                areaLabel = "Par Hoti",
                issueDescription = "Motor pressure low and non-return valve leaking.",
                estimatedPricePkr = 2200L,
                preferredAtText = "Dec 8, 2026 • 1:00 PM",
                status = BookingStatus.IN_PROGRESS.value,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 18L * 3600L * 1000L))
            ),
            Booking(
                id = "MD20261207-0043",
                customerId = "cust_3",
                customerName = "Tariq Mahmood",
                customerPhone = "+923018765432",
                providerId = "demo_preview_user",
                providerName = "Mardan Demo Tester",
                serviceId = "demo_svc_1",
                serviceTitle = "Bathroom Geyser Pipe Repair",
                areaId = "college_chowk",
                areaLabel = "College Chowk / Bank Road",
                issueDescription = "Replaced rusted hot-water elbow and tested valve.",
                estimatedPricePkr = 3500L,
                preferredAtText = "Dec 7, 2026 • 4:00 PM",
                status = BookingStatus.COMPLETED.value,
                reviewed = true,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 2L * 86400L * 1000L))
            ),
            Booking(
                id = "MD20261205-0039",
                customerId = "cust_4",
                customerName = "Kamran Yousafzai",
                customerPhone = "+923459001122",
                providerId = "demo_preview_user",
                providerName = "Mardan Demo Tester",
                serviceId = "demo_svc_2",
                serviceTitle = "Roof Water Tank Valve Upgrade",
                areaId = "baghdada",
                areaLabel = "Baghdada",
                issueDescription = "Installed heavy-duty brass float valve and flushed tank outlet.",
                estimatedPricePkr = 2500L,
                preferredAtText = "Dec 5, 2026 • 11:15 AM",
                status = BookingStatus.COMPLETED.value,
                reviewed = true,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 7L * 86400L * 1000L))
            ),
            Booking(
                id = "MD20261202-0031",
                customerId = "cust_5",
                customerName = "Fawad Ali",
                customerPhone = "+923005551188",
                providerId = "demo_preview_user",
                providerName = "Mardan Demo Tester",
                serviceId = "demo_svc_1",
                serviceTitle = "Washroom Drainage Clearing",
                areaId = "city_bazaar",
                areaLabel = "City Bazaar",
                issueDescription = "Cleared blocked main floor trap and sealed joints.",
                estimatedPricePkr = 2000L,
                preferredAtText = "Dec 2, 2026 • 3:00 PM",
                status = BookingStatus.COMPLETED.value,
                reviewed = false,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 15L * 86400L * 1000L))
            )
        )

        val DEMO_WITHDRAWALS = listOf(
            WithdrawalRequest(
                id = "WD20261207-0098",
                providerId = "demo_preview_user",
                amountPkr = 1500L,
                feePkr = 50L,
                netAmountPkr = 1450L,
                method = WithdrawalMethod.EASYPAISA.value,
                accountLabel = "0300 1234567",
                status = WithdrawalStatus.PAID.value,
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 1L * 86400L * 1000L))
            )
        )

        val DEMO_MARDAN_REVIEWS = listOf(
            Review(
                id = "demo_rev_1",
                bookingId = "MD20261207-0043",
                customerId = "cust_3",
                customerName = "Tariq Mahmood",
                providerId = "demo_prov_1",
                rating = 5L,
                comment = "Excellent plumbing work! Very professional, clean fitting, and arrived on time in College Chowk.",
                moderationStatus = "VISIBLE",
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 2L * 86400L * 1000L))
            ),
            Review(
                id = "demo_rev_2",
                bookingId = "MD20261205-0039",
                customerId = "cust_4",
                customerName = "Kamran Yousafzai",
                providerId = "demo_prov_2",
                rating = 5L,
                comment = "Really helpful app. Found a verified electrician in Par Hoti within minutes. Highly recommended!",
                moderationStatus = "VISIBLE",
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 3L * 86400L * 1000L))
            ),
            Review(
                id = "demo_rev_3",
                bookingId = "MD20261202-0031",
                customerId = "cust_5",
                customerName = "Sanaullah Afridi",
                providerId = "demo_prov_4",
                rating = 4L,
                comment = "Good experience with AC master service. Clear PKR rate before starting the work.",
                moderationStatus = "VISIBLE",
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 5L * 86400L * 1000L))
            ),
            Review(
                id = "demo_rev_4",
                bookingId = "MD20261129-0018",
                customerId = "cust_6",
                customerName = "Ayesha Khan",
                providerId = "demo_prov_3",
                rating = 5L,
                comment = "Fast carpenter repair in Sheikh Maltoon Town. Will definitely book again through MADAD.",
                moderationStatus = "VISIBLE",
                createdAt = Timestamp(java.util.Date(System.currentTimeMillis() - 8L * 86400L * 1000L))
            )
        )
    }
}
