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
import com.example.data.model.DirectChatThread
import com.example.data.model.EscrowConfig
import com.example.data.model.EscrowStatus
import com.example.data.model.LinkedDevice
import com.example.data.model.MardanArea
import com.example.data.model.MediaPurpose
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentRecord
import com.example.data.model.ProviderProfile
import com.example.data.model.ProviderService
import com.example.data.model.ProviderWallet
import com.example.data.model.Review
import com.example.data.model.SecurityAuditLog
import com.example.data.model.ServiceCategory
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VerificationStatus
import com.example.data.model.WithdrawalMethod
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalStatus
import com.example.data.repository.MarketplaceRepository
import com.google.firebase.firestore.FirebaseFirestoreException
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
    private val currentUserId: String = ""
) : ViewModel() {

    val isGuest: Boolean get() = currentUserId.isBlank()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _filters = MutableStateFlow(DiscoveryFilters())
    val filters: StateFlow<DiscoveryFilters> = _filters.asStateFlow()

    private val _providerActionBusy = MutableStateFlow(false)
    val providerActionBusy: StateFlow<Boolean> = _providerActionBusy.asStateFlow()

    private val _providerActionError = MutableStateFlow<String?>(null)
    val providerActionError: StateFlow<String?> = _providerActionError.asStateFlow()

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

    val preferences: StateFlow<AppPreferences> = prefsStore.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AppPreferences()
        )

    val userProfileState: StateFlow<UiState<UserProfile?>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<UserProfile?>>(UiState.Success(null))
        } else {
            repository.observeUserProfile(currentUserId)
                .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load user profile")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(null) else UiState.Loading
    )

    val categoriesState: StateFlow<UiState<List<ServiceCategory>>> = repository.observeCategories()
        .map<List<ServiceCategory>, UiState<List<ServiceCategory>>> { list ->
            val activeRemote = list.filter { it.active }
            val remoteIds = activeRemote.map { it.id }.toSet()
            val merged = activeRemote + DEFAULT_MARDAN_CATEGORIES.filter { it.id !in remoteIds }
            UiState.Success(merged.sortedBy { it.sortOrder })
        }
        .catch { error -> emit(unwrapFirestoreError(error, "Failed to load categories")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(DEFAULT_MARDAN_CATEGORIES)
        )

    val areasState: StateFlow<UiState<List<MardanArea>>> = repository.observeAreas()
        .map<List<MardanArea>, UiState<List<MardanArea>>> { list ->
            val activeRemote = list.filter { it.active }
            val remoteIds = activeRemote.map { it.id }.toSet()
            val merged = activeRemote + DEFAULT_MARDAN_AREAS.filter { it.id !in remoteIds }
            UiState.Success(merged.sortedBy { it.sortOrder })
        }
        .catch { error -> emit(unwrapFirestoreError(error, "Failed to load Pakistan city areas")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(DEFAULT_MARDAN_AREAS)
        )

    val providersState: StateFlow<UiState<List<ProviderProfile>>> = repository.observeActiveProviders()
        .map<List<ProviderProfile>, UiState<List<ProviderProfile>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreError(error, "Failed to load providers")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val customerBookingsState: StateFlow<UiState<List<Booking>>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<List<Booking>>>(UiState.Success(emptyList()))
        } else {
            repository.observeCustomerBookings(currentUserId)
                .map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load bookings")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val notificationsState: StateFlow<UiState<List<AppNotification>>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<List<AppNotification>>>(UiState.Success(emptyList()))
        } else {
            repository.observeUserNotifications(currentUserId)
                .map<List<AppNotification>, UiState<List<AppNotification>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load notifications")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val directChatsState: StateFlow<UiState<List<DirectChatThread>>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<List<DirectChatThread>>>(UiState.Success(emptyList()))
        } else {
            repository.observeDirectChats(currentUserId)
                .map<List<DirectChatThread>, UiState<List<DirectChatThread>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load direct messages")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val myProviderState: StateFlow<UiState<ProviderProfile?>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<ProviderProfile?>>(UiState.Success(null))
        } else {
            repository.observeProviderProfile(currentUserId)
                .map<ProviderProfile?, UiState<ProviderProfile?>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load provider profile")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(null) else UiState.Loading
    )

    val myServicesState: StateFlow<UiState<List<ProviderService>>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<List<ProviderService>>>(UiState.Success(emptyList()))
        } else {
            repository.observeProviderServices(currentUserId, includeInactive = true)
                .map<List<ProviderService>, UiState<List<ProviderService>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load provider services")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val providerBookingsState: StateFlow<UiState<List<Booking>>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<List<Booking>>>(UiState.Success(emptyList()))
        } else {
            repository.observeProviderBookings(currentUserId)
                .map<List<Booking>, UiState<List<Booking>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load provider bookings")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val providerWalletState: StateFlow<UiState<ProviderWallet?>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<ProviderWallet?>>(UiState.Success(null))
        } else {
            repository.observeProviderWallet(currentUserId)
                .map<ProviderWallet?, UiState<ProviderWallet?>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load wallet balance")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(null) else UiState.Loading
    )

    val providerPaymentRecordsState: StateFlow<UiState<List<PaymentRecord>>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<List<PaymentRecord>>>(UiState.Success(emptyList()))
        } else {
            repository.observePaymentRecordsForProvider(currentUserId)
                .map<List<PaymentRecord>, UiState<List<PaymentRecord>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load payment records")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val withdrawalsState: StateFlow<UiState<List<WithdrawalRequest>>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<List<WithdrawalRequest>>>(UiState.Success(emptyList()))
        } else {
            repository.observeProviderWithdrawals(currentUserId)
                .map<List<WithdrawalRequest>, UiState<List<WithdrawalRequest>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load withdrawals")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val linkedDevicesState: StateFlow<UiState<List<LinkedDevice>>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<List<LinkedDevice>>>(UiState.Success(emptyList()))
        } else {
            repository.observeLinkedDevices(currentUserId)
                .map<List<LinkedDevice>, UiState<List<LinkedDevice>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load linked devices")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val securityAuditLogsState: StateFlow<UiState<List<SecurityAuditLog>>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<List<SecurityAuditLog>>>(UiState.Success(emptyList()))
        } else {
            repository.observeSecurityAuditLogs(currentUserId)
                .map<List<SecurityAuditLog>, UiState<List<SecurityAuditLog>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load security activity")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    val userComplaintsState: StateFlow<UiState<List<Complaint>>> = (
        if (currentUserId.isBlank()) {
            flowOf<UiState<List<Complaint>>>(UiState.Success(emptyList()))
        } else {
            repository.observeUserComplaints(currentUserId)
                .map<List<Complaint>, UiState<List<Complaint>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load support tickets")) }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (currentUserId.isBlank()) UiState.Success(emptyList()) else UiState.Loading
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminProvidersState: StateFlow<UiState<List<ProviderProfile>>> = isAdmin.flatMapLatest { admin ->
        if (!admin) {
            flowOf<UiState<List<ProviderProfile>>>(UiState.Success(emptyList()))
        } else {
            repository.observeAllProvidersForAdmin()
                .map<List<ProviderProfile>, UiState<List<ProviderProfile>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load provider queue")) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminComplaintsState: StateFlow<UiState<List<Complaint>>> = isAdmin.flatMapLatest { admin ->
        if (!admin) {
            flowOf<UiState<List<Complaint>>>(UiState.Success(emptyList()))
        } else {
            repository.observeAllComplaintsForAdmin()
                .map<List<Complaint>, UiState<List<Complaint>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load complaints queue")) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminWithdrawalsState: StateFlow<UiState<List<WithdrawalRequest>>> = isAdmin.flatMapLatest { admin ->
        if (!admin) {
            flowOf<UiState<List<WithdrawalRequest>>>(UiState.Success(emptyList()))
        } else {
            repository.observeAllWithdrawalsForAdmin()
                .map<List<WithdrawalRequest>, UiState<List<WithdrawalRequest>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load payout queue")) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    @OptIn(ExperimentalCoroutinesApi::class)
    val adminAuditLogsState: StateFlow<UiState<List<AuditLog>>> = isAdmin.flatMapLatest { admin ->
        if (!admin) {
            flowOf<UiState<List<AuditLog>>>(UiState.Success(emptyList()))
        } else {
            repository.observeAuditLogsForAdmin()
                .map<List<AuditLog>, UiState<List<AuditLog>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapFirestoreError(error, "Failed to load audit logs")) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    val reviewsState: StateFlow<UiState<List<Review>>> = repository.observeVisibleReviews()
        .map<List<Review>, UiState<List<Review>>> { UiState.Success(it) }
        .catch { error -> emit(unwrapFirestoreError(error, "Failed to load reviews")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    init {
        if (currentUserId.isNotBlank()) {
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
                    userAgent = "Trust Service Android ${Build.VERSION.RELEASE ?: ""}".trim(),
                    location = "Pakistan"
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
            if (currentUserId.isNotBlank()) {
                repository.updateUserPreferences(selectedAreaId = areaId)
            }
        }
    }

    fun toggleLanguage() {
        val next = when (preferences.value.language) {
            AppLanguage.EN -> AppLanguage.UR
            AppLanguage.UR -> AppLanguage.EN
            AppLanguage.PS -> AppLanguage.EN
        }
        setLanguage(next)
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsStore.setLanguage(language)
            if (currentUserId.isNotBlank()) {
                val firestoreLang = when (language) {
                    AppLanguage.EN -> "en"
                    AppLanguage.UR -> "ur"
                    AppLanguage.PS -> "ps"
                }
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
            if (currentUserId.isNotBlank()) {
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
            val res = repository.updateProviderSchedule(available, cleanDays, cleanHours)
            _providerActionBusy.value = false
            res.onSuccess { onSaved() }.onFailure { err ->
                _providerActionError.value = err.message ?: "Failed to save schedule"
            }
        }
    }

    fun switchRole(role: UserRole) {
        viewModelScope.launch {
            repository.updateUserPreferences(activeRole = role)
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            val ids = (notificationsState.value as? UiState.Success)?.data?.map { it.id }.orEmpty()
            repository.clearAllUserNotifications(ids)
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
            if (areaId.isNotBlank() && currentUserId.isNotBlank()) {
                repository.updateUserPreferences(selectedAreaId = areaId)
            }
        }
    }

    fun syncCurrentFcmToken() {
        if (currentUserId.isBlank()) return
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
        val mediaIdResult = repository.uploadMediaAsset(
            purpose = purpose,
            base64Data = compressed.base64Data,
            byteSize = compressed.byteSize,
            recipientId = recipientId,
            relatedId = relatedId
        )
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

    fun loadTrackingForBooking(booking: Booking) {
        trackingEventsJob?.cancel()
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
                ?.takeIf { it.isNotBlank() } ?: "Trust Service User"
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

    fun loadDirectChat(chatId: String, customerId: String, providerId: String) {
        chatMessagesJob?.cancel()
        _chatMessagesState.value = UiState.Loading
        chatMessagesJob = viewModelScope.launch {
            repository.observeDirectChatMessages(chatId, customerId, providerId)
                .catch { error ->
                    _chatMessagesState.value = unwrapFirestoreError(error, "Failed to load direct messages")
                }
                .collect { messages ->
                    _chatMessagesState.value = UiState.Success(messages)
                }
        }
    }

    fun sendDirectChatMessage(
        chatId: String,
        customerId: String,
        providerId: String,
        customerName: String,
        providerName: String,
        providerPhone: String?,
        serviceTitle: String,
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
                ?.takeIf { it.isNotBlank() } ?: "Trust Service User"
            val res = repository.sendDirectChatMessage(
                chatId = chatId,
                customerId = customerId,
                providerId = providerId,
                customerName = customerName,
                providerName = providerName,
                providerPhone = providerPhone,
                serviceTitle = serviceTitle,
                senderName = senderName,
                text = cleanText,
                messageType = messageType,
                locationLabel = locationLabel
            )
            _chatSendBusy.value = false
            res.onFailure { err ->
                onError(err.message ?: "Unable to send direct message")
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
            val res = repository.transitionBookingStatus(
                booking = booking,
                newStatus = newStatus,
                note = note,
                confirmedPreferredAtText = confirmedPreferredAtText
            )
            onResult(res)
        }
    }

    fun releaseEscrowByBuyer(
        booking: Booking,
        onResult: (Result<Unit>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.releaseEscrowByBuyer(booking)
            onResult(res)
        }
    }

    fun startJazzCashCheckout(
        bookingId: String,
        onCheckoutUrl: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _bookingSubmitBusy.value = true
            _bookingSubmitError.value = null
            val res = repository.initiateJazzCashCheckout(bookingId)
            _bookingSubmitBusy.value = false
            res.onSuccess { url ->
                onCheckoutUrl(url)
            }.onFailure { err ->
                val msg = err.message ?: "Unable to open JazzCash checkout."
                _bookingSubmitError.value = msg
                onError(msg)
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
            val res = repository.submitReviewOnce(booking, rating, comment)
            onDone(res)
        }
    }

    fun clearProviderActionError() {
        _providerActionError.value = null
    }

    suspend fun createCustomCategory(
        nameEn: String,
        nameUr: String = "",
        iconKey: String = "work"
    ): Result<ServiceCategory> {
        _providerActionError.value = null
        return repository.createCustomCategory(nameEn, nameUr, iconKey)
    }

    suspend fun createCustomArea(
        city: String,
        nameEn: String,
        nameUr: String = ""
    ): Result<MardanArea> {
        _providerActionError.value = null
        return repository.createCustomArea(city, nameEn, nameUr)
    }

    fun saveProviderRegistration(
        profile: ProviderProfile,
        providerEmail: String = "",
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            _providerActionError.value = null
            _providerActionBusy.value = true
            val res = repository.registerOrUpdateProvider(profile, providerEmail)
            _providerActionBusy.value = false
            res.onSuccess {
                onSaved()
            }.onFailure { err ->
                _providerActionError.value = err.message ?: "Unable to save provider profile"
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
            val currentStatus = VerificationStatus.fromRaw(
                (myProviderState.value as? UiState.Success)?.data?.verificationStatus
            )
            if (currentStatus == VerificationStatus.PENDING || currentStatus == VerificationStatus.VERIFIED) {
                _providerActionError.value = "Your CNIC and verification documents are already submitted and waiting for approval."
                return@launch
            }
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

            val res = repository.submitProviderKyc(docType, docRefSummary)
            _providerActionBusy.value = false
            res.onSuccess {
                onSubmitted()
            }.onFailure { err ->
                _providerActionError.value = err.message ?: "Unable to submit verification documents"
            }
        }
    }

    fun setProviderAvailability(available: Boolean) {
        viewModelScope.launch {
            _providerActionError.value = null
            val res = repository.setProviderAvailability(available)
            res.onFailure { err ->
                _providerActionError.value = err.message ?: "Failed to update availability"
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
            val res = repository.saveProviderService(service)
            _providerActionBusy.value = false
            res.onSuccess {
                onSaved()
            }.onFailure { err ->
                _providerActionError.value = err.message ?: "Failed to save service"
            }
        }
    }

    fun deleteProviderService(serviceId: String) {
        viewModelScope.launch {
            _providerActionError.value = null
            val res = repository.deleteProviderService(serviceId)
            res.onFailure { err ->
                _providerActionError.value = err.message ?: "Failed to delete service"
            }
        }
    }

    fun transitionBookingStatus(
        booking: Booking,
        newStatus: BookingStatus,
        note: String,
        proposedAtText: String? = null,
        finalAmountPkr: Long? = null,
        onDone: (Result<Unit>) -> Unit = {}
    ) {
        if (_providerActionBusy.value) return
        viewModelScope.launch {
            _providerActionError.value = null
            _providerActionBusy.value = true
            val res = repository.transitionBookingStatus(
                booking = booking,
                newStatus = newStatus,
                note = note,
                proposedAtText = proposedAtText,
                finalAmountPkr = finalAmountPkr
            )
            _providerActionBusy.value = false
            res.onFailure { err ->
                _providerActionError.value = err.message ?: "Failed to update booking"
            }
            onDone(res)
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
        if (_providerActionBusy.value) return
        viewModelScope.launch {
            if (currentUserId.isBlank()) {
                _providerActionError.value = "Please sign in first."
                return@launch
            }
            if (amountPkr < EscrowConfig.MIN_WITHDRAWAL_PKR) {
                _providerActionError.value = "Minimum withdrawal amount is PKR ${EscrowConfig.MIN_WITHDRAWAL_PKR}."
                return@launch
            }
            val serverAvail = (providerWalletState.value as? UiState.Success)?.data?.availableBalancePkr ?: 0L
            if (amountPkr > serverAvail) {
                _providerActionError.value = "Insufficient available balance (PKR $serverAvail)."
                return@launch
            }
            val providerName = (myProviderState.value as? UiState.Success)?.data?.displayName
                ?: (userProfileState.value as? UiState.Success)?.data?.displayName
                ?: "Provider"
            _providerActionError.value = null
            _providerActionBusy.value = true
            val request = WithdrawalRequest(
                providerId = currentUserId,
                providerName = providerName,
                amountPkr = amountPkr,
                feePkr = 0L,
                netAmountPkr = amountPkr,
                method = if (method == WithdrawalMethod.EASYPAISA) WithdrawalMethod.EASYPAISA.value else WithdrawalMethod.JAZZCASH.value,
                accountLabel = accountLabel.trim().take(80),
                status = WithdrawalStatus.PENDING.value
            )
            val res = repository.requestWithdrawal(request)
            _providerActionBusy.value = false
            res.onSuccess {
                onSubmitted()
            }.onFailure { err ->
                _providerActionError.value = err.message ?: "Unable to submit withdrawal request."
            }
        }
    }

    fun clearBookingSubmitError() {
        _bookingSubmitError.value = null
    }

    fun loadServicesForProvider(provider: ProviderProfile) {
        providerServicesJob?.cancel()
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
        idempotencyKey: String? = null,
        onCreated: (bookingId: String) -> Unit
    ) {
        if (_bookingSubmitBusy.value) return
        viewModelScope.launch {
            if (currentUserId.isBlank()) {
                _bookingSubmitError.value = "Please sign in first to confirm your booking."
                return@launch
            }
            _bookingSubmitError.value = null
            val trimmedIssue = issueDescription.trim()
            if (trimmedIssue.length < 3) {
                _bookingSubmitError.value = "Please enter at least 3 characters describing your work."
                return@launch
            }
            if (serviceId.isBlank() || areaId.isBlank()) {
                _bookingSubmitError.value = "Please select a valid service and area before confirming."
                return@launch
            }
            val providerUid = provider.userId.ifBlank { provider.id }
            if (providerUid == currentUserId) {
                _bookingSubmitError.value = "You cannot book your own provider profile."
                return@launch
            }
            val isEscrow = paymentMethod == PaymentMethod.JAZZCASH_ESCROW
            if (isEscrow) {
                if (estimatedPricePkr <= 0L) {
                    _bookingSubmitError.value = "Please enter a valid PKR escrow amount."
                    return@launch
                }
                if (!EscrowConfig.isBackendConfigured()) {
                    _bookingSubmitError.value =
                        "JazzCash merchant checkout is awaiting backend credentials setup in Firebase Secret Manager. Please choose Cash on Visit for now."
                    return@launch
                }
            }
            _bookingSubmitBusy.value = true
            val profile = (userProfileState.value as? UiState.Success)?.data
            val customerName = profile?.displayName?.takeIf { it.isNotBlank() } ?: "Trust Service Customer"
            val customerPhone = profile?.phoneE164.orEmpty()
            val noteSuffix = buildString {
                if (paymentOptionLabel.isNotBlank()) append(" [$paymentOptionLabel]")
            }
            val fullIssue = (trimmedIssue + noteSuffix).take(500)
            val stableKey = idempotencyKey?.takeIf { it.isNotBlank() }
                ?: "bk_${System.currentTimeMillis()}_${providerUid.take(8)}"
            val booking = Booking(
                id = stableKey,
                customerId = currentUserId,
                customerName = customerName,
                customerPhone = customerPhone,
                providerId = providerUid,
                providerName = provider.displayName,
                providerPhone = provider.publicContactPhone(),
                serviceId = serviceId,
                serviceTitle = serviceTitle.ifBlank { "Service Visit" },
                areaId = areaId,
                areaLabel = areaLabel.ifBlank { areaId },
                addressInstructions = addressInstructions.trim().take(200),
                issueDescription = fullIssue,
                paymentMethod = paymentMethod.value,
                paymentChannel = if (isEscrow) "JAZZCASH_MERCHANT" else paymentChannel?.take(32),
                paymentReference = null,
                paymentReceiptMediaId = null,
                escrowStatus = if (isEscrow) EscrowStatus.INITIATED.value else EscrowStatus.NONE.value,
                buyerConfirmedCompletion = false,
                estimatedPricePkr = estimatedPricePkr.coerceAtLeast(0L),
                preferredAtText = preferredAtText.trim().ifBlank { "To be confirmed" },
                status = BookingStatus.REQUESTED.value,
                idempotencyKey = stableKey
            )
            val res = repository.createBookingWithEvent(booking)
            _bookingSubmitBusy.value = false
            res.onSuccess { id ->
                onCreated(id)
            }.onFailure { err ->
                _bookingSubmitError.value = err.message ?: "Unable to complete booking"
            }
        }
    }

    // --- MOBILE SESSIONS & ACCOUNT DELETION ---

    val currentMobileDeviceId: String
        get() = "mob_${currentUserId.take(40)}"

    fun clearSecurityActionError() {
        _securityActionError.value = null
    }

    fun revokeLinkedDevice(device: LinkedDevice, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _securityActionError.value = null
            val res = repository.revokeLinkedDevice(device)
            res.onSuccess { onDone() }.onFailure { err ->
                _securityActionError.value = err.message ?: "Failed to revoke session"
            }
        }
    }

    fun revokeAllOtherSessions(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _securityActionError.value = null
            val currentDevices = (linkedDevicesState.value as? UiState.Success)?.data.orEmpty()
            val otherActive = currentDevices.filter { it.id != currentMobileDeviceId && !it.revoked }
            if (otherActive.isEmpty()) return@launch
            val res = repository.revokeAllOtherSessions(currentDevices, currentMobileDeviceId)
            res.onSuccess { onDone() }.onFailure { err ->
                _securityActionError.value = err.message ?: "Failed to revoke other sessions"
            }
        }
    }

    fun deleteAccount(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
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
                ?.takeIf { it.isNotBlank() } ?: "Trust Service User"
            val complaint = Complaint(
                reporterId = currentUserId,
                reporterName = reporterName,
                bookingId = bookingId?.trim()?.takeIf { it.isNotBlank() },
                reason = cleanReason.take(100),
                description = cleanDesc.take(600),
                status = ComplaintStatus.OPEN.value
            )
            val res = repository.createComplaint(complaint)
            _supportSubmitBusy.value = false
            res.onSuccess {
                onSubmitted()
            }.onFailure { err ->
                _supportSubmitError.value = err.message ?: "Unable to submit support ticket"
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
            ServiceCategory(id = "home_tutor", slug = "home-tutor", nameEn = "Home Tutor", nameUr = "ہوم ٹیوٹر", iconKey = "school", sortOrder = 8),
            ServiceCategory(id = "other", slug = "other", nameEn = "Other", nameUr = "دیگر", iconKey = "more_horiz", sortOrder = 9)
        )

        val DEFAULT_MARDAN_AREAS: List<MardanArea> =
            com.example.core.LocationHelper.PAKISTAN_AREA_COORDS.mapIndexed { idx, c ->
                MardanArea(
                    id = c.areaId,
                    city = c.city,
                    nameEn = c.nameEn,
                    nameUr = c.nameUr,
                    sortOrder = (idx + 1).toLong()
                )
            }
    }
}
