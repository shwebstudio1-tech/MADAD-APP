package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppLanguage
import com.example.core.AppPreferences
import com.example.core.AppPreferencesStore
import com.example.core.MadadNotificationManager
import com.example.core.MadadStrings
import com.example.core.ProviderCredentialMetadata
import com.example.core.ThemeMode
import com.example.core.configureAppCheck
import com.example.data.firebase.EmailAuthManager
import com.example.data.firebase.GoogleAuthManager
import com.example.data.firebase.PhoneAuthManager
import com.example.data.firebase.UiState
import com.example.data.firebase.authStateFlow
import com.example.data.model.Booking
import com.example.data.model.DirectChatThread
import com.example.data.model.UserRole
import com.example.data.model.VerificationStatus
import com.example.data.repository.MarketplaceRepository
import com.example.ui.FoundationViewModel
import com.example.ui.ai.AiMode
import com.example.ui.ai.TrustAiAssistantSheet
import com.example.ui.ai.TrustAiViewModel
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.PhoneAuthScreen
import com.example.ui.auth.ProviderCnicLoginScreen
import com.example.ui.auth.RoleSelectionScreen
import com.example.ui.auth.SoftAuthWaveBackground
import com.example.ui.auth.VerifyEmailScreen
import com.example.ui.auth.WelcomeScreen
import com.example.ui.home.AboutAppScreen
import com.example.ui.home.AccountSecurityScreen
import com.example.ui.home.AppSettingsScreen
import com.example.ui.home.BookingChatScreen
import com.example.ui.home.BookingConfirmationScreen
import com.example.ui.home.BookingDetailsScreen
import com.example.ui.home.BookingSuccessScreen
import com.example.ui.home.BookingTrackingScreen
import com.example.ui.home.BookingsTabScreen
import com.example.ui.home.CategoriesTabScreen
import com.example.ui.home.CustomerBookingDraft
import com.example.ui.home.EditProfileScreen
import com.example.ui.home.FilterProvidersBottomSheet
import com.example.ui.home.HelpSupportScreen
import com.example.ui.home.HomeScreen
import com.example.ui.home.JazzCashCheckoutScreen
import com.example.ui.home.LocationSelectionScreen
import com.example.ui.home.LogoutConfirmationScreen
import com.example.ui.home.NotificationsCenterScreen
import com.example.ui.home.PaymentMethodScreen
import com.example.ui.home.PrivacyPolicyScreen
import com.example.ui.home.PrivacyTermsScreen
import com.example.ui.home.ProfileTabScreen
import com.example.ui.home.ReviewsRatingsScreen
import com.example.ui.home.SelectLanguageScreen
import com.example.ui.home.TermsConditionsScreen
import com.example.ui.provider.AvailabilityScheduleScreen
import com.example.ui.provider.BecomeServiceProviderScreen
import com.example.ui.provider.ProviderBookingsTabScreen
import com.example.ui.provider.ProviderDashboardScreen
import com.example.ui.provider.ProviderServicesTabScreen
import com.example.ui.provider.ProviderVerificationScreen
import com.example.ui.provider.ProviderWalletScreen
import com.example.ui.provider.SaveServiceDialog
import com.example.ui.provider.WithdrawalRequestScreen
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.MadadTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AuthStep {
    WELCOME,
    ROLE_SELECT,
    LOGIN,
    PHONE,
    PROVIDER_CNIC_LOGIN
}

private enum class MainTab {
    HOME,
    CATEGORIES,
    BOOKINGS,
    PROFILE
}

private enum class ProviderTab {
    DASHBOARD,
    BOOKINGS,
    WALLET,
    PROFILE
}

private enum class ProviderOverlay {
    NONE,
    ONBOARDING,
    KYC,
    WITHDRAWAL,
    SERVICES
}

private enum class CustomerBookingStep {
    NONE,
    DETAILS,
    CONFIRM,
    PAYMENT,
    SUCCESS
}

class MainActivity : ComponentActivity() {
    private val deepLinkBookingId = mutableStateOf<String?>(null)
    private val deepLinkOpenNotifications = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        MadadNotificationManager.createNotificationChannels(this)
        consumeDeepLinkIntent(intent)
        enableEdgeToEdge()
        setContent {
            MadadAppRoot(
                deepLinkBookingId = deepLinkBookingId.value,
                deepLinkOpenNotifications = deepLinkOpenNotifications.value,
                onConsumeDeepLink = {
                    deepLinkBookingId.value = null
                    deepLinkOpenNotifications.value = false
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeDeepLinkIntent(intent)
    }

    private fun consumeDeepLinkIntent(intent: Intent?) {
        if (intent == null) return
        val bookingId = intent.getStringExtra(MadadNotificationManager.EXTRA_BOOKING_ID)
            ?.takeIf { it.isNotBlank() }
            ?: intent.getStringExtra("relatedId")?.takeIf { it.isNotBlank() }
        val openNotifs = intent.getBooleanExtra(MadadNotificationManager.EXTRA_OPEN_NOTIFICATIONS, false) ||
            intent.getStringExtra(MadadNotificationManager.EXTRA_OPEN_NOTIFICATIONS)
                .equals("true", ignoreCase = true) ||
            !intent.getStringExtra("notifId").isNullOrBlank()
        if (!bookingId.isNullOrBlank()) {
            deepLinkBookingId.value = bookingId
        }
        if (openNotifs) {
            deepLinkOpenNotifications.value = true
        }
    }
}

@Composable
fun MadadAppRoot(
    deepLinkBookingId: String? = null,
    deepLinkOpenNotifications: Boolean = false,
    onConsumeDeepLink: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefsStore = remember(context) { AppPreferencesStore(context) }
    val prefs by prefsStore.preferences.collectAsStateWithLifecycle(initialValue = AppPreferences())
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val layoutDirection = if (prefs.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    fun toggleLanguage() {
        scope.launch {
            val next = if (prefs.language == AppLanguage.EN) AppLanguage.UR else AppLanguage.EN
            prefsStore.setLanguage(next)
        }
    }

    val effectiveDarkTheme = when (prefs.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> isSystemInDarkTheme()
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MadadTheme(
            darkTheme = effectiveDarkTheme,
            isUrdu = prefs.language.isRtl
        ) {
            val currentUser by Firebase.auth.authStateFlow()
                .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

            var verificationTick by remember { mutableIntStateOf(0) }
            val activeUser = remember(currentUser, verificationTick) {
                Firebase.auth.currentUser ?: currentUser
            }
            val isPhoneAuthUser = activeUser?.providerData?.any { it.providerId == "phone" } == true
            val isVerifiedUser = activeUser != null &&
                (activeUser.isEmailVerified || (isPhoneAuthUser && activeUser.email.isNullOrBlank()))
            val signedInWithGoogle = activeUser?.providerData?.any { it.providerId == "google.com" } == true
            val needsGooglePhoneOtp = signedInWithGoogle &&
                activeUser?.phoneNumber.isNullOrBlank() == true &&
                prefs.googleOtpSkippedForUid != activeUser?.uid

            var pendingAuthReturnStep by rememberSaveable { mutableStateOf<AuthStep?>(null) }
            var pendingInitialSignUpMode by rememberSaveable { mutableStateOf(false) }
            var pendingDraftEmail by rememberSaveable { mutableStateOf("") }

            if (activeUser == null) {
                AuthFlowHost(
                    prefs = prefs,
                    darkMode = effectiveDarkTheme,
                    initialAuthStep = pendingAuthReturnStep,
                    initialSignUpMode = pendingInitialSignUpMode,
                    overrideInitialEmail = pendingDraftEmail,
                    onConsumeReturnOverrides = {
                        pendingAuthReturnStep = null
                        pendingInitialSignUpMode = false
                        pendingDraftEmail = ""
                    },
                    onToggleLanguage = { toggleLanguage() },
                    onSelectIntendedRole = { role ->
                        scope.launch {
                            prefsStore.setPendingIntendedRole(role)
                        }
                    },
                    onSavePendingPhone = { normalizedPhone ->
                        scope.launch {
                            prefsStore.setPendingPhoneE164(normalizedPhone)
                        }
                    },
                    onSaveRememberedLogin = { rememberMe, email ->
                        scope.launch {
                            prefsStore.setRememberedLogin(rememberMe, email)
                        }
                    }
                )
            } else if (!isVerifiedUser) {
                var verifyLoading by remember(activeUser.uid) { mutableStateOf(false) }
                var actionMessage by remember(activeUser.uid) { mutableStateOf<String?>(null) }
                var actionIsError by remember(activeUser.uid) { mutableStateOf(false) }
                val verificationState by EmailAuthManager.verificationState.collectAsStateWithLifecycle()

                val effectiveStatusMessage: String?
                val effectiveIsError: Boolean
                when {
                    verificationState.isSending -> {
                        effectiveStatusMessage = MadadStrings.sendingVerificationLink.get(prefs.language)
                        effectiveIsError = false
                    }
                    !actionMessage.isNullOrBlank() -> {
                        effectiveStatusMessage = actionMessage
                        effectiveIsError = actionIsError
                    }
                    !verificationState.errorMessage.isNullOrBlank() -> {
                        effectiveStatusMessage = verificationState.errorMessage
                        effectiveIsError = true
                    }
                    verificationState.sentSuccess -> {
                        effectiveStatusMessage =
                            MadadStrings.verificationSentToPrefix.get(prefs.language) + activeUser.email.orEmpty()
                        effectiveIsError = false
                    }
                    else -> {
                        effectiveStatusMessage = null
                        effectiveIsError = false
                    }
                }

                VerifyEmailScreen(
                    lang = prefs.language,
                    darkMode = effectiveDarkTheme,
                    userEmail = activeUser.email.orEmpty(),
                    isLoading = verifyLoading || verificationState.isSending,
                    statusMessage = effectiveStatusMessage,
                    isError = effectiveIsError,
                    onToggleLanguage = { toggleLanguage() },
                    onCheckVerified = {
                        verifyLoading = true
                        actionMessage = null
                        scope.launch {
                            val result = EmailAuthManager.refreshVerificationStatus()
                            verifyLoading = false
                            result.onSuccess { verified ->
                                if (verified) {
                                    verificationTick++
                                } else {
                                    actionIsError = true
                                    actionMessage = MadadStrings.emailNotVerifiedYet.get(prefs.language)
                                }
                            }.onFailure { err ->
                                actionIsError = true
                                actionMessage = err.message
                            }
                        }
                    },
                    onResendVerification = {
                        verifyLoading = true
                        actionMessage = null
                        scope.launch {
                            val result = EmailAuthManager.resendVerificationEmail()
                            verifyLoading = false
                            result.onSuccess {
                                actionIsError = false
                                actionMessage = MadadStrings.verificationResentNote.get(prefs.language)
                            }.onFailure { err ->
                                actionIsError = true
                                actionMessage = err.message
                            }
                        }
                    },
                    onContinueWithGoogle = {
                        verifyLoading = true
                        actionMessage = null
                        GoogleAuthManager.onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                verifyLoading = false
                                verificationTick++
                            },
                            onAuthError = { msg ->
                                verifyLoading = false
                                actionIsError = true
                                actionMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = { verifyLoading = false }
                        )
                    },
                    onSignOut = {
                        val unverifiedEmail = activeUser.email.orEmpty()
                        verifyLoading = true
                        scope.launch {
                            if (prefs.rememberedEmail.equals(unverifiedEmail, ignoreCase = true)) {
                                prefsStore.setRememberedLogin(prefs.rememberMe, "")
                            }
                            EmailAuthManager.clearVerificationState()
                            pendingAuthReturnStep = AuthStep.LOGIN
                            pendingInitialSignUpMode = false
                            pendingDraftEmail = ""
                            GoogleAuthManager.signOut(credentialManager, scope) {
                                verifyLoading = false
                            }
                        }
                    },
                    isSendingVerification = verificationState.isSending,
                    lastSentAtMs = verificationState.lastSentAtMs,
                    onEnsureVerificationSent = {
                        scope.launch {
                            val res = EmailAuthManager.ensureVerificationEmailSent()
                            if (res.getOrNull() == true) {
                                verificationTick++
                            }
                        }
                    },
                    onCheckVerifiedSilently = {
                        scope.launch {
                            val result = EmailAuthManager.refreshVerificationStatus()
                            if (result.getOrNull() == true) {
                                verificationTick++
                            }
                        }
                    },
                    onEditMistypedEmail = {
                        val mistyped = activeUser.email.orEmpty()
                        verifyLoading = true
                        scope.launch {
                            if (prefs.rememberedEmail.equals(mistyped, ignoreCase = true)) {
                                prefsStore.setRememberedLogin(prefs.rememberMe, "")
                            }
                            pendingAuthReturnStep = AuthStep.LOGIN
                            pendingInitialSignUpMode = true
                            pendingDraftEmail = mistyped
                            EmailAuthManager.discardUnverifiedAndSignOut()
                            verifyLoading = false
                        }
                    },
                    onVerifyWithPhone = {
                        val mistyped = activeUser.email.orEmpty()
                        verifyLoading = true
                        scope.launch {
                            if (prefs.rememberedEmail.equals(mistyped, ignoreCase = true)) {
                                prefsStore.setRememberedLogin(prefs.rememberMe, "")
                            }
                            pendingAuthReturnStep = AuthStep.PHONE
                            pendingInitialSignUpMode = false
                            pendingDraftEmail = ""
                            EmailAuthManager.discardUnverifiedAndSignOut()
                            verifyLoading = false
                        }
                    }
                )
            } else if (needsGooglePhoneOtp) {
                var linkLoading by remember(activeUser.uid) { mutableStateOf(false) }
                var linkError by remember(activeUser.uid) { mutableStateOf<String?>(null) }
                var linkOtpSentPhone by rememberSaveable(activeUser.uid) { mutableStateOf<String?>(null) }
                var linkVerificationId by rememberSaveable(activeUser.uid) { mutableStateOf<String?>(null) }
                var linkResendToken by remember(activeUser.uid) {
                    mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null)
                }
                var smsFailed by remember(activeUser.uid) { mutableStateOf(false) }

                PhoneAuthScreen(
                    lang = prefs.language,
                    darkMode = effectiveDarkTheme,
                    initialPhone = prefs.pendingPhoneE164,
                    isLoading = linkLoading,
                    otpSentPhoneE164 = linkOtpSentPhone,
                    authError = linkError,
                    infoMessage = null,
                    linkModeTitle = MadadStrings.googleOtpStepTitle.get(prefs.language),
                    linkModeSubtitle = MadadStrings.googleOtpStepSubtitle.get(prefs.language),
                    showGoogleAlternative = false,
                    showContinueLaterFallback = smsFailed,
                    onContinueLater = {
                        scope.launch {
                            prefsStore.setGoogleOtpSkippedForUid(activeUser.uid)
                        }
                    },
                    onBack = {
                        GoogleAuthManager.signOut(credentialManager, scope)
                    },
                    onToggleLanguage = { toggleLanguage() },
                    onSendOtp = { normalizedE164, isResend ->
                        linkError = null
                        linkLoading = true
                        scope.launch {
                            prefsStore.setPendingPhoneE164(normalizedE164)
                        }
                        PhoneAuthManager.startPhoneVerification(
                            context = context,
                            phoneE164 = normalizedE164,
                            resendToken = if (isResend) linkResendToken else null,
                            linkToCurrentUser = true,
                            onCodeSent = { verId, token ->
                                linkLoading = false
                                linkVerificationId = verId
                                linkResendToken = token
                                linkOtpSentPhone = normalizedE164
                            },
                            onAutoVerified = {
                                linkLoading = false
                                scope.launch {
                                    prefsStore.setPendingPhoneE164(normalizedE164)
                                }
                                verificationTick++
                            },
                            onError = { msg ->
                                linkLoading = false
                                smsFailed = true
                                linkError = msg
                            }
                        )
                    },
                    onVerifyOtp = { otpCode ->
                        val targetPhone = linkOtpSentPhone
                        val verId = linkVerificationId
                        if (targetPhone.isNullOrBlank() || verId.isNullOrBlank()) {
                            linkError = MadadStrings.invalidOtpError.get(prefs.language)
                            return@PhoneAuthScreen
                        }
                        linkError = null
                        linkLoading = true
                        scope.launch {
                            val res = PhoneAuthManager.verifyOtpCode(
                                phoneE164 = targetPhone,
                                verificationId = verId,
                                smsCode = otpCode,
                                linkToCurrentUser = true
                            )
                            linkLoading = false
                            res.onSuccess {
                                prefsStore.setPendingPhoneE164(targetPhone)
                                verificationTick++
                            }.onFailure { err ->
                                smsFailed = true
                                linkError = err.message
                            }
                        }
                    },
                    onContinueWithGoogle = {},
                    onChangePhone = {
                        linkOtpSentPhone = null
                        linkVerificationId = null
                        linkResendToken = null
                        linkError = null
                    }
                )
            } else {
                val uid = activeUser.uid
                val userEmail = activeUser.email?.takeIf { it.isNotBlank() }
                    ?: activeUser.phoneNumber?.takeIf { it.isNotBlank() }
                    ?: uid
                key(uid) {
                    val viewModel: FoundationViewModel = viewModel(
                        key = uid,
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY])
                                val databaseId = app.getString(R.string.firestore_database_id)
                                val db = FirebaseFirestore.getInstance(databaseId)
                                FoundationViewModel(
                                    repository = MarketplaceRepository(db),
                                    prefsStore = AppPreferencesStore(app),
                                    currentUserId = uid
                                )
                            }
                        }
                    )
                    if (prefs.pendingIntendedRole == UserRole.PROVIDER.value) {
                        ProviderAuthVerificationGate(
                            viewModel = viewModel,
                            lang = prefs.language,
                            darkMode = effectiveDarkTheme,
                            userEmail = userEmail,
                            defaultAreaId = prefs.selectedAreaId,
                            onCompleted = {
                                viewModel.switchRole(UserRole.PROVIDER)
                                scope.launch {
                                    prefsStore.setPendingIntendedRole("")
                                }
                            },
                            onSignOut = {
                                scope.launch {
                                    prefsStore.setPendingIntendedRole("")
                                }
                                GoogleAuthManager.signOut(credentialManager, scope)
                            }
                        )
                    } else {
                        MadadMainShell(
                            viewModel = viewModel,
                            currentUserId = uid,
                            userEmail = userEmail,
                            deepLinkBookingId = deepLinkBookingId,
                            deepLinkOpenNotifications = deepLinkOpenNotifications,
                            onConsumeDeepLink = onConsumeDeepLink,
                            onClearPendingIntendedRole = {
                                scope.launch {
                                    prefsStore.setPendingIntendedRole("")
                                }
                            },
                            onSignOut = {
                                GoogleAuthManager.signOut(credentialManager, scope)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderAuthVerificationGate(
    viewModel: FoundationViewModel,
    lang: AppLanguage,
    darkMode: Boolean,
    userEmail: String,
    defaultAreaId: String,
    onCompleted: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val myProviderState by viewModel.myProviderState.collectAsStateWithLifecycle()
    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val areasState by viewModel.areasState.collectAsStateWithLifecycle()
    val providerActionBusy by viewModel.providerActionBusy.collectAsStateWithLifecycle()
    val providerActionError by viewModel.providerActionError.collectAsStateWithLifecycle()

    val userProfile = (profileState as? UiState.Success)?.data
    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val areas = (areasState as? UiState.Success)?.data.orEmpty()
    var step by rememberSaveable { mutableStateOf(ProviderOverlay.NONE) }

    when (val state = myProviderState) {
        is UiState.Loading -> {
            SoftAuthWaveBackground(darkMode = darkMode) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = BrandSecondary)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = MadadStrings.providerPreparingVerification.get(lang),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        is UiState.Error -> {
            SoftAuthWaveBackground(darkMode = darkMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(onClick = onSignOut) {
                            Text(
                                text = MadadStrings.useAnotherAccount.get(lang),
                                color = BrandPrimary
                            )
                        }
                    }
                }
            }
        }

        is UiState.Success -> {
            val myProvider = state.data
            val vStatus = VerificationStatus.fromRaw(myProvider?.verificationStatus)

            LaunchedEffect(myProvider?.id, vStatus) {
                if (myProvider != null &&
                    (vStatus == VerificationStatus.PENDING || vStatus == VerificationStatus.VERIFIED) &&
                    step == ProviderOverlay.NONE
                ) {
                    onCompleted()
                }
            }

            val resolvedStep = when {
                step != ProviderOverlay.NONE -> step
                myProvider == null -> ProviderOverlay.ONBOARDING
                vStatus != VerificationStatus.PENDING && vStatus != VerificationStatus.VERIFIED -> ProviderOverlay.KYC
                else -> ProviderOverlay.NONE
            }

            when (resolvedStep) {
                ProviderOverlay.ONBOARDING -> {
                    BecomeServiceProviderScreen(
                        lang = lang,
                        darkMode = darkMode,
                        userEmail = userEmail,
                        userProfile = userProfile,
                        existingProvider = myProvider,
                        categories = categories,
                        areas = areas,
                        defaultAreaId = defaultAreaId,
                        isBusy = providerActionBusy,
                        serverError = providerActionError,
                        onBack = {
                            viewModel.clearProviderActionError()
                            onSignOut()
                        },
                        onSubmitRegistration = { registration, providerEmail ->
                            viewModel.saveProviderRegistration(registration, providerEmail) {
                                step = ProviderOverlay.KYC
                            }
                        },
                        onCreateCustomCategory = { en, ur, icon ->
                            viewModel.createCustomCategory(en, ur, icon)
                        },
                        onCreateCustomArea = { city, en, ur ->
                            viewModel.createCustomArea(city, en, ur)
                        }
                    )
                }

                ProviderOverlay.KYC -> {
                    ProviderVerificationScreen(
                        lang = lang,
                        darkMode = darkMode,
                        provider = myProvider,
                        isBusy = providerActionBusy,
                        serverError = providerActionError,
                        onBack = {
                            viewModel.clearProviderActionError()
                            step = ProviderOverlay.ONBOARDING
                        },
                        onSubmitKyc = { docType, cnicUri, selfieUri, workProofUri ->
                            viewModel.submitProviderKyc(
                                context = context,
                                docType = docType,
                                cnicUri = cnicUri,
                                selfieUri = selfieUri,
                                workProofUri = workProofUri
                            ) {
                                onCompleted()
                            }
                        },
                        onContinueToDashboard = {
                            onCompleted()
                        },
                        allowSkip = false
                    )
                }

                else -> {
                    SoftAuthWaveBackground(darkMode = darkMode) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = BrandSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthFlowHost(
    prefs: AppPreferences,
    darkMode: Boolean,
    initialAuthStep: AuthStep? = null,
    initialSignUpMode: Boolean = false,
    overrideInitialEmail: String = "",
    onConsumeReturnOverrides: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onSelectIntendedRole: (String) -> Unit,
    onSavePendingPhone: (String) -> Unit,
    onSaveRememberedLogin: (Boolean, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var authStep by rememberSaveable { mutableStateOf(initialAuthStep ?: AuthStep.WELCOME) }
    var loginSignUpDefault by rememberSaveable { mutableStateOf(initialSignUpMode) }
    var draftEmailOverride by rememberSaveable { mutableStateOf(overrideInitialEmail) }
    var selectedRole by rememberSaveable {
        mutableStateOf(prefs.pendingIntendedRole.ifBlank { UserRole.CUSTOMER.value })
    }
    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var otpSentPhoneE164 by rememberSaveable { mutableStateOf<String?>(null) }
    var verificationId by rememberSaveable { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var verifiedAwaitingCloudMeta by remember { mutableStateOf<ProviderCredentialMetadata?>(null) }
    var showWelcomePrivacy by remember { mutableStateOf(false) }

    LaunchedEffect(initialAuthStep, initialSignUpMode, overrideInitialEmail) {
        if (initialAuthStep != null) {
            authStep = initialAuthStep
            loginSignUpDefault = initialSignUpMode
            draftEmailOverride = overrideInitialEmail
            onConsumeReturnOverrides()
        }
    }

    LaunchedEffect(Unit) {
        delay(450)
        GoogleAuthManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { isLoading = false },
            onUnauthenticated = { isLoading = false },
            scope = scope
        )
    }

    fun startGoogleSignIn() {
        authError = null
        infoMessage = null
        isLoading = true
        GoogleAuthManager.onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { isLoading = false },
            onAuthError = { msg ->
                isLoading = false
                authError = msg
            },
            scope = scope,
            onAuthCancelled = { isLoading = false }
        )
    }

    fun clearPhoneOtpState() {
        otpSentPhoneE164 = null
        verificationId = null
        resendToken = null
        authError = null
        infoMessage = null
    }

    if (showWelcomePrivacy) {
        PrivacyPolicyScreen(
            lang = prefs.language,
            onAcknowledge = { showWelcomePrivacy = false },
            onBack = { showWelcomePrivacy = false }
        )
        return
    }

    when (authStep) {
        AuthStep.WELCOME -> {
            WelcomeScreen(
                lang = prefs.language,
                darkMode = darkMode,
                onGetStarted = {
                    authError = null
                    infoMessage = null
                    authStep = AuthStep.ROLE_SELECT
                },
                onToggleLanguage = onToggleLanguage,
                onOpenPrivacyPolicy = { showWelcomePrivacy = true }
            )
        }

        AuthStep.ROLE_SELECT -> {
            RoleSelectionScreen(
                lang = prefs.language,
                darkMode = darkMode,
                onBack = {
                    authError = null
                    infoMessage = null
                    authStep = AuthStep.WELCOME
                },
                onToggleLanguage = onToggleLanguage,
                onSelectBuyer = {
                    selectedRole = UserRole.CUSTOMER.value
                    onSelectIntendedRole(UserRole.CUSTOMER.value)
                    authError = null
                    infoMessage = null
                    authStep = AuthStep.LOGIN
                },
                onSelectProvider = {
                    selectedRole = UserRole.PROVIDER.value
                    onSelectIntendedRole(UserRole.PROVIDER.value)
                    authError = null
                    infoMessage = null
                    authStep = AuthStep.LOGIN
                }
            )
        }

        AuthStep.LOGIN -> {
            LoginScreen(
                lang = prefs.language,
                darkMode = darkMode,
                isLoading = isLoading,
                authError = authError,
                infoMessage = infoMessage,
                initialEmail = draftEmailOverride.ifBlank {
                    if (prefs.rememberMe) prefs.rememberedEmail else ""
                },
                initialRememberMe = prefs.rememberMe,
                initialPhone = prefs.pendingPhoneE164,
                isProviderFlow = selectedRole == UserRole.PROVIDER.value,
                initialSignUpMode = loginSignUpDefault,
                onBack = {
                    authError = null
                    infoMessage = null
                    loginSignUpDefault = false
                    draftEmailOverride = ""
                    authStep = AuthStep.ROLE_SELECT
                },
                onToggleLanguage = onToggleLanguage,
                onEmailSignIn = { email, password, rememberMe ->
                    authError = null
                    infoMessage = null
                    isLoading = true
                    scope.launch {
                        val res = EmailAuthManager.signInWithEmail(email, password)
                        isLoading = false
                        res.onSuccess {
                            if (Firebase.auth.currentUser?.isEmailVerified == true) {
                                onSaveRememberedLogin(rememberMe, email)
                            }
                        }.onFailure { authError = it.message }
                    }
                },
                onEmailSignUp = { fullName, normalizedPhone, email, password, _ ->
                    authError = null
                    infoMessage = null
                    isLoading = true
                    if (normalizedPhone.isNotBlank()) {
                        onSavePendingPhone(normalizedPhone)
                    }
                    scope.launch {
                        val res = EmailAuthManager.signUpWithEmail(fullName, email, password)
                        isLoading = false
                        res.onFailure { authError = it.message }
                    }
                },
                onForgotPassword = { email ->
                    authError = null
                    infoMessage = null
                    isLoading = true
                    scope.launch {
                        val res = EmailAuthManager.sendPasswordReset(email)
                        isLoading = false
                        res.onSuccess {
                            infoMessage = MadadStrings.passwordResetSentPrefix.get(prefs.language) + email
                        }.onFailure {
                            authError = it.message
                        }
                    }
                },
                onSignInWithGoogle = { startGoogleSignIn() },
                onContinueWithPhone = {
                    clearPhoneOtpState()
                    authStep = AuthStep.PHONE
                },
                onProviderCnicLogin = {
                    authError = null
                    infoMessage = null
                    verifiedAwaitingCloudMeta = null
                    authStep = AuthStep.PROVIDER_CNIC_LOGIN
                },
                onClearMessages = {
                    authError = null
                    infoMessage = null
                }
            )
        }

        AuthStep.PHONE -> {
            PhoneAuthScreen(
                lang = prefs.language,
                darkMode = darkMode,
                initialPhone = prefs.pendingPhoneE164,
                isLoading = isLoading,
                otpSentPhoneE164 = otpSentPhoneE164,
                authError = authError,
                infoMessage = infoMessage,
                onBack = {
                    clearPhoneOtpState()
                    authStep = AuthStep.LOGIN
                },
                onToggleLanguage = onToggleLanguage,
                onSendOtp = { normalizedE164, isResend ->
                    authError = null
                    infoMessage = null
                    isLoading = true
                    onSavePendingPhone(normalizedE164)
                    PhoneAuthManager.startPhoneVerification(
                        context = context,
                        phoneE164 = normalizedE164,
                        resendToken = if (isResend) resendToken else null,
                        onCodeSent = { verId, token ->
                            isLoading = false
                            verificationId = verId
                            resendToken = token
                            otpSentPhoneE164 = normalizedE164
                        },
                        onAutoVerified = {
                            isLoading = false
                            onSavePendingPhone(normalizedE164)
                        },
                        onError = { msg ->
                            isLoading = false
                            authError = msg
                        }
                    )
                },
                onVerifyOtp = { otpCode ->
                    val targetPhone = otpSentPhoneE164
                    val verId = verificationId
                    if (targetPhone.isNullOrBlank() || verId.isNullOrBlank()) {
                        authError = MadadStrings.invalidOtpError.get(prefs.language)
                        return@PhoneAuthScreen
                    }
                    authError = null
                    infoMessage = null
                    isLoading = true
                    scope.launch {
                        val res = PhoneAuthManager.verifyOtpCode(
                            phoneE164 = targetPhone,
                            verificationId = verId,
                            smsCode = otpCode
                        )
                        isLoading = false
                        res.onSuccess {
                            onSavePendingPhone(targetPhone)
                        }.onFailure { err ->
                            authError = err.message
                        }
                    }
                },
                onContinueWithGoogle = { startGoogleSignIn() },
                onChangePhone = {
                    clearPhoneOtpState()
                }
            )
        }

        AuthStep.PROVIDER_CNIC_LOGIN -> {
            ProviderCnicLoginScreen(
                lang = prefs.language,
                darkMode = darkMode,
                isLoading = isLoading,
                authError = authError,
                verifiedAwaitingCloudMeta = verifiedAwaitingCloudMeta,
                onBack = {
                    authError = null
                    infoMessage = null
                    verifiedAwaitingCloudMeta = null
                    authStep = AuthStep.LOGIN
                },
                onToggleLanguage = onToggleLanguage,
                onCredentialsVerified = { meta, password ->
                    authError = null
                    infoMessage = null
                    if (meta.authProvider == "password" && meta.providerEmail.isNotBlank()) {
                        isLoading = true
                        scope.launch {
                            val res = EmailAuthManager.signInWithEmail(meta.providerEmail, password)
                            isLoading = false
                            res.onFailure {
                                verifiedAwaitingCloudMeta = meta
                            }
                        }
                    } else {
                        verifiedAwaitingCloudMeta = meta
                    }
                },
                onContinueWithGoogle = { startGoogleSignIn() },
                onContinueWithPhone = { linkedPhone ->
                    clearPhoneOtpState()
                    if (linkedPhone.isNotBlank()) {
                        onSavePendingPhone(linkedPhone)
                    }
                    verifiedAwaitingCloudMeta = null
                    authStep = AuthStep.PHONE
                }
            )
        }
    }
}

private data class DirectChatTarget(
    val chatId: String,
    val customerId: String,
    val providerId: String,
    val customerName: String,
    val providerName: String,
    val providerPhone: String?,
    val serviceTitle: String
)

@Composable
private fun MadadMainShell(
    viewModel: FoundationViewModel,
    currentUserId: String,
    userEmail: String,
    deepLinkBookingId: String? = null,
    deepLinkOpenNotifications: Boolean = false,
    onConsumeDeepLink: () -> Unit = {},
    onClearPendingIntendedRole: () -> Unit = {},
    onSignOut: () -> Unit,
    onRequireSignIn: (step: AuthStep, signUpMode: Boolean) -> Unit = { _, _ -> }
) {
    val isGuest = currentUserId.isBlank()
    val context = LocalContext.current
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val areasState by viewModel.areasState.collectAsStateWithLifecycle()
    val providersState by viewModel.providersState.collectAsStateWithLifecycle()
    val customerBookingsState by viewModel.customerBookingsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val directChatsState by viewModel.directChatsState.collectAsStateWithLifecycle()
    val myProviderState by viewModel.myProviderState.collectAsStateWithLifecycle()
    val myServicesState by viewModel.myServicesState.collectAsStateWithLifecycle()
    val providerBookingsState by viewModel.providerBookingsState.collectAsStateWithLifecycle()
    val withdrawalsState by viewModel.withdrawalsState.collectAsStateWithLifecycle()
    val providerWalletState by viewModel.providerWalletState.collectAsStateWithLifecycle()
    val providerPaymentRecordsState by viewModel.providerPaymentRecordsState.collectAsStateWithLifecycle()
    val selectedProviderServicesState by viewModel.selectedProviderServices.collectAsStateWithLifecycle()
    val trackingEventsState by viewModel.trackingEventsState.collectAsStateWithLifecycle()
    val chatMessagesState by viewModel.chatMessagesState.collectAsStateWithLifecycle()
    val chatSendBusy by viewModel.chatSendBusy.collectAsStateWithLifecycle()
    val profileSaveBusy by viewModel.profileSaveBusy.collectAsStateWithLifecycle()
    val profileSaveError by viewModel.profileSaveError.collectAsStateWithLifecycle()
    val bookingSubmitBusy by viewModel.bookingSubmitBusy.collectAsStateWithLifecycle()
    val bookingSubmitError by viewModel.bookingSubmitError.collectAsStateWithLifecycle()
    val providerActionBusy by viewModel.providerActionBusy.collectAsStateWithLifecycle()
    val providerActionError by viewModel.providerActionError.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val linkedDevicesState by viewModel.linkedDevicesState.collectAsStateWithLifecycle()
    val securityAuditLogsState by viewModel.securityAuditLogsState.collectAsStateWithLifecycle()
    val securityActionError by viewModel.securityActionError.collectAsStateWithLifecycle()
    val deleteAccountBusy by viewModel.deleteAccountBusy.collectAsStateWithLifecycle()
    val mediaBase64Cache by viewModel.mediaBase64Cache.collectAsStateWithLifecycle()
    val userComplaintsState by viewModel.userComplaintsState.collectAsStateWithLifecycle()
    val supportSubmitBusy by viewModel.supportSubmitBusy.collectAsStateWithLifecycle()
    val supportSubmitError by viewModel.supportSubmitError.collectAsStateWithLifecycle()
    val reviewsState by viewModel.reviewsState.collectAsStateWithLifecycle()
    val effectiveDarkTheme = when (prefs.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> isSystemInDarkTheme()
    }

    val lang = prefs.language
    val userProfile = (profileState as? UiState.Success)?.data
    val myProvider = (myProviderState as? UiState.Success)?.data
    val categories = (categoriesState as? UiState.Success)?.data.orEmpty()
    val areas = (areasState as? UiState.Success)?.data.orEmpty()
    val providers = (providersState as? UiState.Success)?.data.orEmpty()
    val customerBookings = (customerBookingsState as? UiState.Success)?.data.orEmpty()
    val providerBookings = (providerBookingsState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val directChats = (directChatsState as? UiState.Success)?.data.orEmpty()
    val activeLinkedDeviceCount = (linkedDevicesState as? UiState.Success)?.data
        ?.count { !it.revoked } ?: 1
    val unreadCount = notifications.count { !it.readFlag }
    val currentRole = UserRole.fromRaw(userProfile?.activeRole)
    val isProviderActive = currentRole == UserRole.PROVIDER && myProvider != null

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var activeTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var activeProviderTab by rememberSaveable { mutableStateOf(ProviderTab.DASHBOARD) }
    var providerOverlay by rememberSaveable { mutableStateOf(ProviderOverlay.NONE) }
    var customerBookingStep by rememberSaveable { mutableStateOf(CustomerBookingStep.NONE) }
    var selectedBookingProvider by remember { mutableStateOf<com.example.data.model.ProviderProfile?>(null) }
    var bookingDraft by remember { mutableStateOf<CustomerBookingDraft?>(null) }
    var createdBookingId by rememberSaveable { mutableStateOf("") }
    var withdrawalAvailableBalancePkr by rememberSaveable { mutableLongStateOf(0L) }
    var showLocationScreen by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showNotificationsScreen by remember { mutableStateOf(false) }
    var showEditProfileScreen by remember { mutableStateOf(false) }
    var showSecurityCenterScreen by remember { mutableStateOf(false) }
    var showHelpSupportScreen by remember { mutableStateOf(false) }
    var showPrivacyTermsScreen by remember { mutableStateOf(false) }
    var showTermsScreen by remember { mutableStateOf(false) }
    var showPrivacyPolicyScreen by remember { mutableStateOf(false) }
    var showAvailabilityScreen by remember { mutableStateOf(false) }
    var showReviewsScreen by remember { mutableStateOf(false) }
    var showAppSettingsScreen by remember { mutableStateOf(false) }
    var showSelectLanguageScreen by remember { mutableStateOf(false) }
    var showAboutAppScreen by remember { mutableStateOf(false) }
    var showLogoutConfirmScreen by remember { mutableStateOf(false) }
    var trackingBooking by remember { mutableStateOf<Booking?>(null) }
    var chatBooking by remember { mutableStateOf<Booking?>(null) }
    var activeDirectChat by remember { mutableStateOf<DirectChatTarget?>(null) }
    var localProfilePhotoUri by remember { mutableStateOf<Uri?>(null) }
    var showQuickAddServiceDialog by remember { mutableStateOf(false) }
    var activeJazzCashCheckoutUrl by remember { mutableStateOf<String?>(null) }
    var showAiAssistantSheet by remember { mutableStateOf(false) }
    val aiViewModel: TrustAiViewModel = viewModel()

    fun openBookingForProvider(provider: com.example.data.model.ProviderProfile) {
        viewModel.clearBookingSubmitError()
        viewModel.loadServicesForProvider(provider)
        selectedBookingProvider = provider
        bookingDraft = null
        customerBookingStep = CustomerBookingStep.DETAILS
    }

    fun openTrackingFor(booking: Booking) {
        if (isGuest) {
            onRequireSignIn(AuthStep.LOGIN, false)
            return
        }
        viewModel.loadTrackingForBooking(booking)
        trackingBooking = booking
    }

    fun openChatFor(booking: Booking) {
        if (isGuest) {
            onRequireSignIn(AuthStep.LOGIN, false)
            return
        }
        activeDirectChat = null
        viewModel.loadChatForBooking(booking)
        chatBooking = booking
    }

    fun openDirectChat(target: DirectChatTarget) {
        if (isGuest) {
            onRequireSignIn(AuthStep.LOGIN, false)
            return
        }
        chatBooking = null
        trackingBooking = null
        viewModel.loadDirectChat(target.chatId, target.customerId, target.providerId)
        activeDirectChat = target
    }

    fun openDirectChatById(chatId: String): Boolean {
        val thread = directChats.firstOrNull { it.id == chatId }
        if (thread != null) {
            openDirectChat(
                DirectChatTarget(
                    chatId = thread.id,
                    customerId = thread.customerId,
                    providerId = thread.providerId,
                    customerName = thread.customerName.ifBlank { "Customer" },
                    providerName = thread.providerName.ifBlank { "Provider" },
                    providerPhone = thread.providerPhone.ifBlank { null },
                    serviceTitle = thread.serviceTitle.ifBlank { MadadStrings.directChatSubtitle.get(lang) }
                )
            )
            return true
        }
        val parts = chatId.split("__")
        if (parts.size == 2 && (parts[0] == currentUserId || parts[1] == currentUserId)) {
            val prov = providers.firstOrNull { it.userId == parts[1] || it.id == parts[1] }
            openDirectChat(
                DirectChatTarget(
                    chatId = chatId,
                    customerId = parts[0],
                    providerId = parts[1],
                    customerName = if (currentUserId == parts[0]) userProfile?.displayName?.ifBlank { "Customer" } ?: "Customer" else "Customer",
                    providerName = prov?.displayName?.ifBlank { "Provider" } ?: "Provider",
                    providerPhone = prov?.publicContactPhone(),
                    serviceTitle = MadadStrings.directChatSubtitle.get(lang)
                )
            )
            return true
        }
        return false
    }

    var notifPermissionAskedThisSession by rememberSaveable { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            MadadNotificationManager.createNotificationChannels(context)
            if (!isGuest) {
                viewModel.syncCurrentFcmToken()
            }
        }
    }

    LaunchedEffect(currentUserId, isGuest) {
        if (!isGuest) {
            MadadNotificationManager.createNotificationChannels(context)
            viewModel.syncCurrentFcmToken()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !notifPermissionAskedThisSession &&
                !MadadNotificationManager.hasNotificationPermission(context)
            ) {
                notifPermissionAskedThisSession = true
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(userProfile?.avatarMediaId) {
        viewModel.ensureMediaLoaded(context, userProfile?.avatarMediaId)
    }

    LaunchedEffect(notifications, prefs.alertedNotifIds, prefs.pushAlertsEnabled) {
        val unalerted = notifications.filter { !it.readFlag && it.id.isNotBlank() && it.id !in prefs.alertedNotifIds }
        if (unalerted.isNotEmpty()) {
            if (prefs.pushAlertsEnabled && MadadNotificationManager.hasNotificationPermission(context)) {
                unalerted.take(3).forEach { notif ->
                    MadadNotificationManager.showNotification(
                        context = context,
                        notificationId = notif.id,
                        title = notif.title,
                        body = notif.body,
                        type = notif.type,
                        relatedBookingId = notif.relatedId
                    )
                }
            }
            viewModel.markNotificationsOsAlerted(unalerted.map { it.id })
        }
    }

    LaunchedEffect(deepLinkBookingId, deepLinkOpenNotifications, customerBookings, providerBookings, directChats) {
        if (deepLinkBookingId == null && !deepLinkOpenNotifications) return@LaunchedEffect
        val targetId = deepLinkBookingId
        if (!targetId.isNullOrBlank()) {
            if (targetId.contains("__") && openDirectChatById(targetId)) {
                onConsumeDeepLink()
                return@LaunchedEffect
            }
            val custMatch = customerBookings.firstOrNull { it.id == targetId }
            val provMatch = providerBookings.firstOrNull { it.id == targetId }
            if (custMatch != null) {
                openTrackingFor(custMatch)
                onConsumeDeepLink()
                return@LaunchedEffect
            } else if (provMatch != null) {
                openChatFor(provMatch)
                onConsumeDeepLink()
                return@LaunchedEffect
            }
        }
        if (deepLinkOpenNotifications) {
            showNotificationsScreen = true
            onConsumeDeepLink()
        }
    }

    fun handleRoleSwitch(targetRole: UserRole) {
        if (isGuest) {
            onRequireSignIn(
                if (targetRole == UserRole.PROVIDER) AuthStep.ROLE_SELECT else AuthStep.LOGIN,
                targetRole == UserRole.PROVIDER
            )
            return
        }
        if (targetRole == UserRole.PROVIDER && myProvider == null) {
            viewModel.clearProviderActionError()
            providerOverlay = ProviderOverlay.ONBOARDING
        } else {
            viewModel.switchRole(targetRole)
            if (targetRole == UserRole.PROVIDER) {
                activeProviderTab = ProviderTab.DASHBOARD
            } else {
                activeTab = MainTab.HOME
            }
        }
    }

    val currentDirectChat = activeDirectChat
    if (currentDirectChat != null) {
        val liveThread = directChats.firstOrNull { it.id == currentDirectChat.chatId }
        val resolvedCustomerName = liveThread?.customerName?.ifBlank { null } ?: currentDirectChat.customerName
        val resolvedProviderName = liveThread?.providerName?.ifBlank { null } ?: currentDirectChat.providerName
        val resolvedServiceTitle = liveThread?.serviceTitle?.ifBlank { null } ?: currentDirectChat.serviceTitle
        val matchingProvider = providers.firstOrNull {
            it.userId == currentDirectChat.providerId || it.id == currentDirectChat.providerId
        }
        val isCurrentUserProvider = currentUserId == currentDirectChat.providerId
        val otherName = if (isCurrentUserProvider) resolvedCustomerName else resolvedProviderName
        val otherPhone = if (isCurrentUserProvider) {
            null
        } else {
            currentDirectChat.providerPhone?.ifBlank { null }
                ?: matchingProvider?.publicContactPhone()
        }
        val syntheticBooking = remember(currentDirectChat, resolvedServiceTitle) {
            Booking(
                id = currentDirectChat.chatId,
                customerId = currentDirectChat.customerId,
                customerName = resolvedCustomerName,
                providerId = currentDirectChat.providerId,
                providerName = resolvedProviderName,
                serviceTitle = resolvedServiceTitle,
                areaLabel = ""
            )
        }
        BookingChatScreen(
            lang = lang,
            booking = syntheticBooking,
            currentUserId = currentUserId,
            otherPartyName = otherName,
            otherPartyPhone = otherPhone,
            messagesState = chatMessagesState,
            sendBusy = chatSendBusy,
            isDirectChat = true,
            onBack = { activeDirectChat = null },
            onSendMessage = { text, type, locLabel ->
                viewModel.sendDirectChatMessage(
                    chatId = currentDirectChat.chatId,
                    customerId = currentDirectChat.customerId,
                    providerId = currentDirectChat.providerId,
                    customerName = resolvedCustomerName,
                    providerName = resolvedProviderName,
                    providerPhone = otherPhone ?: currentDirectChat.providerPhone,
                    serviceTitle = resolvedServiceTitle,
                    text = text,
                    messageType = type,
                    locationLabel = locLabel
                ) { errMsg ->
                    android.widget.Toast.makeText(context, errMsg, android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        )
        return
    }

    val activeChatTarget = chatBooking
    if (activeChatTarget != null) {
        val liveChatBooking = (customerBookings + providerBookings)
            .firstOrNull { it.id == activeChatTarget.id } ?: activeChatTarget
        val matchingProvider = providers.firstOrNull {
            it.userId == liveChatBooking.providerId || it.id == liveChatBooking.providerId
        }
        val isCurrentUserProvider = currentUserId == liveChatBooking.providerId
        val otherName = if (isCurrentUserProvider) {
            liveChatBooking.customerName
        } else {
            liveChatBooking.providerName
        }
        val otherPhone = if (isCurrentUserProvider) {
            liveChatBooking.customerPhone.ifBlank { null }
        } else {
            matchingProvider?.phoneE164?.ifBlank { null }
        }
        BookingChatScreen(
            lang = lang,
            booking = liveChatBooking,
            currentUserId = currentUserId,
            otherPartyName = otherName,
            otherPartyPhone = otherPhone,
            messagesState = chatMessagesState,
            sendBusy = chatSendBusy,
            onBack = { chatBooking = null },
            onSendMessage = { text, type, locLabel ->
                viewModel.sendChatMessage(
                    booking = liveChatBooking,
                    text = text,
                    messageType = type,
                    locationLabel = locLabel
                ) { errMsg ->
                    scope.launch { snackbarHostState.showSnackbar(errMsg) }
                }
            }
        )
        return
    }

    val activeTrackingTarget = trackingBooking
    if (activeTrackingTarget != null) {
        val liveTrackingBooking = customerBookings.firstOrNull { it.id == activeTrackingTarget.id }
            ?: activeTrackingTarget
        val matchingProvider = providers.firstOrNull {
            it.userId == liveTrackingBooking.providerId || it.id == liveTrackingBooking.providerId
        }
        BookingTrackingScreen(
            lang = lang,
            booking = liveTrackingBooking,
            provider = matchingProvider,
            categories = categories,
            eventsState = trackingEventsState,
            onBack = { trackingBooking = null },
            onOpenChat = { openChatFor(liveTrackingBooking) },
            onCustomerTransition = { newStatus, note, confirmedTime ->
                viewModel.customerTransitionBooking(
                    booking = liveTrackingBooking,
                    newStatus = newStatus,
                    note = note,
                    confirmedPreferredAtText = confirmedTime
                )
            },
            onSubmitReview = { rating, comment, onDone ->
                viewModel.submitBookingReview(liveTrackingBooking, rating, comment) { res ->
                    res.onSuccess {
                        onDone()
                        scope.launch {
                            snackbarHostState.showSnackbar(MadadStrings.reviewSubmittedToast.get(lang))
                        }
                    }.onFailure { err ->
                        scope.launch {
                            snackbarHostState.showSnackbar(err.message ?: "Unable to submit review")
                        }
                    }
                }
            },
            onChooseAnotherProvider = {
                val targetCategory = matchingProvider?.categoryIds?.firstOrNull().orEmpty()
                trackingBooking = null
                viewModel.selectCategory(targetCategory)
                activeTab = MainTab.CATEGORIES
            },
            onReleaseEscrow = { onDone ->
                viewModel.releaseEscrowByBuyer(liveTrackingBooking, onDone)
            }
        )
        return
    }

    if (showLocationScreen) {
        LocationSelectionScreen(
            lang = lang,
            areas = areas,
            selectedAreaId = if (customerBookingStep == CustomerBookingStep.CONFIRM && bookingDraft != null) {
                bookingDraft!!.areaId
            } else {
                prefs.selectedAreaId
            },
            lastGpsLat = prefs.lastGpsLat,
            lastGpsLng = prefs.lastGpsLng,
            lastGpsAddress = prefs.lastGpsAddress,
            onSaveGpsLocation = { areaId, lat, lng, address ->
                viewModel.saveGpsLocation(areaId, lat, lng, address)
            },
            onCreateCustomArea = if (!isGuest) {
                { city, en, ur -> viewModel.createCustomArea(city, en, ur) }
            } else null,
            onBack = { showLocationScreen = false },
            onConfirmLocation = { pickedId ->
                viewModel.selectArea(pickedId)
                val draft = bookingDraft
                if (customerBookingStep == CustomerBookingStep.CONFIRM && draft != null) {
                    val pickedArea = areas.firstOrNull { it.id == pickedId }
                    val newLabel = pickedArea?.let {
                        "${it.localizedName(lang)}, ${com.example.core.LocationHelper.cityDisplayName(it.city, lang)}"
                    } ?: MadadStrings.allMardanAreas.get(lang)
                    bookingDraft = draft.copy(
                        areaId = pickedId,
                        areaLabel = newLabel
                    )
                }
                showLocationScreen = false
                scope.launch {
                    snackbarHostState.showSnackbar(MadadStrings.locationUpdatedToast.get(lang))
                }
            }
        )
        return
    }

    if (showNotificationsScreen) {
        NotificationsCenterScreen(
            lang = lang,
            notifications = notifications,
            onBack = { showNotificationsScreen = false },
            onMarkRead = { viewModel.markNotificationRead(it) },
            onClearAll = { viewModel.clearAllNotifications() },
            onOpenRelatedBooking = { relatedId ->
                if (relatedId.contains("__") && openDirectChatById(relatedId)) {
                    showNotificationsScreen = false
                } else {
                    val custMatch = customerBookings.firstOrNull { it.id == relatedId }
                    val provMatch = providerBookings.firstOrNull { it.id == relatedId }
                    if (custMatch != null) {
                        showNotificationsScreen = false
                        openTrackingFor(custMatch)
                    } else if (provMatch != null) {
                        showNotificationsScreen = false
                        openChatFor(provMatch)
                    }
                }
            },
            onPushPermissionGranted = { viewModel.syncCurrentFcmToken() }
        )
        return
    }

    if (showEditProfileScreen) {
        EditProfileScreen(
            lang = lang,
            userEmail = userEmail,
            userProfile = userProfile,
            myProvider = myProvider,
            categories = categories,
            areas = areas,
            selectedAreaId = prefs.selectedAreaId,
            localPhotoUri = localProfilePhotoUri,
            avatarBase64 = mediaBase64Cache[userProfile?.avatarMediaId],
            isBusy = profileSaveBusy,
            serverError = profileSaveError,
            onSelectLocalPhoto = { localProfilePhotoUri = it },
            onBack = {
                viewModel.clearProfileSaveError()
                showEditProfileScreen = false
            },
            onSave = { displayName, phoneE164, areaId, bio, pickedAvatarUri ->
                viewModel.saveEditedProfile(
                    displayName = displayName,
                    phoneE164 = phoneE164,
                    selectedAreaId = areaId,
                    providerBio = bio,
                    context = context,
                    avatarUri = pickedAvatarUri
                ) {
                    localProfilePhotoUri = null
                    showEditProfileScreen = false
                    scope.launch {
                        snackbarHostState.showSnackbar(MadadStrings.profileSavedToast.get(lang))
                    }
                }
            }
        )
        return
    }

    if (showSecurityCenterScreen) {
        AccountSecurityScreen(
            lang = lang,
            currentDeviceId = viewModel.currentMobileDeviceId,
            devicesState = linkedDevicesState,
            auditLogsState = securityAuditLogsState,
            actionError = securityActionError,
            onBack = {
                viewModel.clearSecurityActionError()
                showSecurityCenterScreen = false
            },
            onRevokeDevice = { dev ->
                viewModel.revokeLinkedDevice(dev) {
                    scope.launch { snackbarHostState.showSnackbar(MadadStrings.deviceRevokedToast.get(lang)) }
                }
            },
            onRevokeAllOtherSessions = {
                viewModel.revokeAllOtherSessions {
                    scope.launch { snackbarHostState.showSnackbar(MadadStrings.allSessionsRevokedToast.get(lang)) }
                }
            }
        )
        return
    }

    if (showHelpSupportScreen) {
        HelpSupportScreen(
            lang = lang,
            userComplaintsState = userComplaintsState,
            submitBusy = supportSubmitBusy,
            submitError = supportSubmitError,
            onSubmitTicket = { reason, desc, bookingId, onDone ->
                if (isGuest) {
                    showHelpSupportScreen = false
                    onRequireSignIn(AuthStep.LOGIN, false)
                } else {
                    viewModel.submitSupportComplaint(reason, desc, bookingId, onDone)
                }
            },
            onBack = {
                viewModel.clearSupportSubmitError()
                showHelpSupportScreen = false
            }
        )
        return
    }

    if (showTermsScreen) {
        TermsConditionsScreen(
            lang = lang,
            initiallyAccepted = prefs.termsAccepted,
            onAccept = { viewModel.acceptTerms() },
            onBack = { showTermsScreen = false }
        )
        return
    }

    if (showPrivacyPolicyScreen || showPrivacyTermsScreen) {
        PrivacyPolicyScreen(
            lang = lang,
            onAcknowledge = { viewModel.acknowledgePrivacy() },
            onBack = {
                showPrivacyPolicyScreen = false
                showPrivacyTermsScreen = false
            }
        )
        return
    }

    if (showSelectLanguageScreen) {
        SelectLanguageScreen(
            currentLanguage = lang,
            onSelectLanguage = { chosen -> viewModel.setLanguage(chosen) },
            onBack = { showSelectLanguageScreen = false }
        )
        return
    }

    if (showAboutAppScreen) {
        AboutAppScreen(
            lang = lang,
            onOpenTerms = { showTermsScreen = true },
            onOpenPrivacy = { showPrivacyPolicyScreen = true },
            onBack = { showAboutAppScreen = false }
        )
        return
    }

    if (showAppSettingsScreen) {
        AppSettingsScreen(
            lang = lang,
            preferences = prefs,
            onThemeModeChange = { viewModel.setThemeMode(it) },
            onOpenLanguagePicker = { showSelectLanguageScreen = true },
            onPushAlertsToggle = { viewModel.setPushAlertsEnabled(it) },
            onEmailNotifsToggle = { viewModel.setEmailNotifsEnabled(it) },
            onOpenAbout = { showAboutAppScreen = true },
            onResetSettings = { viewModel.resetAppSettings() },
            onBack = { showAppSettingsScreen = false }
        )
        return
    }

    if (showReviewsScreen) {
        ReviewsRatingsScreen(
            lang = lang,
            reviewsState = reviewsState,
            customerBookingsState = customerBookingsState,
            onSubmitReview = { booking, stars, comment, onDone ->
                if (isGuest) {
                    showReviewsScreen = false
                    onRequireSignIn(AuthStep.LOGIN, false)
                } else {
                    viewModel.submitBookingReview(booking, stars, comment, onDone)
                }
            },
            onBack = { showReviewsScreen = false }
        )
        return
    }

    if (showAvailabilityScreen) {
        AvailabilityScheduleScreen(
            lang = lang,
            provider = myProvider,
            bookingsState = providerBookingsState,
            busy = providerActionBusy,
            errorText = providerActionError,
            onSaveSchedule = { available, days, hours, onSaved ->
                viewModel.saveProviderSchedule(available, days, hours, onSaved)
            },
            onOpenBookings = {
                showAvailabilityScreen = false
                if (myProvider != null) {
                    viewModel.switchRole(UserRole.PROVIDER)
                    activeProviderTab = ProviderTab.BOOKINGS
                }
            },
            onBack = {
                viewModel.clearProviderActionError()
                showAvailabilityScreen = false
            }
        )
        return
    }

    if (showLogoutConfirmScreen) {
        LogoutConfirmationScreen(
            lang = lang,
            onConfirmLogout = {
                showLogoutConfirmScreen = false
                onSignOut()
            },
            onCancel = { showLogoutConfirmScreen = false }
        )
        return
    }

    when (providerOverlay) {
        ProviderOverlay.ONBOARDING -> {
            BecomeServiceProviderScreen(
                lang = lang,
                darkMode = effectiveDarkTheme,
                userEmail = userEmail,
                userProfile = userProfile,
                existingProvider = myProvider,
                categories = categories,
                areas = areas,
                defaultAreaId = prefs.selectedAreaId,
                isBusy = providerActionBusy,
                serverError = providerActionError,
                onBack = {
                    viewModel.clearProviderActionError()
                    providerOverlay = ProviderOverlay.NONE
                },
                onSubmitRegistration = { registration, providerEmail ->
                    viewModel.saveProviderRegistration(registration, providerEmail) {
                        providerOverlay = ProviderOverlay.KYC
                    }
                },
                onCreateCustomCategory = { en, ur, icon ->
                    viewModel.createCustomCategory(en, ur, icon)
                },
                onCreateCustomArea = { city, en, ur ->
                    viewModel.createCustomArea(city, en, ur)
                }
            )
            return
        }

        ProviderOverlay.KYC -> {
            ProviderVerificationScreen(
                lang = lang,
                darkMode = effectiveDarkTheme,
                provider = myProvider,
                isBusy = providerActionBusy,
                serverError = providerActionError,
                onBack = {
                    viewModel.clearProviderActionError()
                    providerOverlay = ProviderOverlay.NONE
                },
                onSubmitKyc = { docType, cnicUri, selfieUri, workProofUri ->
                    viewModel.submitProviderKyc(
                        context = context,
                        docType = docType,
                        cnicUri = cnicUri,
                        selfieUri = selfieUri,
                        workProofUri = workProofUri
                    ) {
                        viewModel.switchRole(UserRole.PROVIDER)
                        providerOverlay = ProviderOverlay.NONE
                        activeProviderTab = ProviderTab.DASHBOARD
                    }
                },
                onContinueToDashboard = {
                    viewModel.switchRole(UserRole.PROVIDER)
                    providerOverlay = ProviderOverlay.NONE
                    activeProviderTab = ProviderTab.DASHBOARD
                }
            )
            return
        }

        ProviderOverlay.WITHDRAWAL -> {
            val serverAvailablePkr = (providerWalletState as? UiState.Success)?.data?.availableBalancePkr
                ?: withdrawalAvailableBalancePkr
            WithdrawalRequestScreen(
                lang = lang,
                availableBalancePkr = serverAvailablePkr.coerceAtLeast(0L),
                defaultAccountPhone = myProvider?.phoneE164.orEmpty(),
                isBusy = providerActionBusy,
                serverError = providerActionError,
                onBack = { providerOverlay = ProviderOverlay.NONE },
                onSubmitWithdrawal = { amountPkr, feePkr, method, accountLabel, rawAccount, bankName, holderTitle ->
                    viewModel.submitWithdrawalRequest(
                        amountPkr = amountPkr,
                        feePkr = feePkr,
                        method = method,
                        accountLabel = accountLabel,
                        payoutAccountRaw = rawAccount,
                        payoutBankName = bankName,
                        payoutHolderTitle = holderTitle
                    ) {
                        android.widget.Toast.makeText(
                            context,
                            MadadStrings.withdrawalSubmittedToast.get(lang),
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                        providerOverlay = ProviderOverlay.NONE
                    }
                }
            )
            return
        }

        ProviderOverlay.SERVICES -> {
            val activeProv = myProvider
            if (activeProv != null) {
                ProviderServicesTabScreen(
                    lang = lang,
                    provider = activeProv,
                    categories = categories,
                    servicesState = myServicesState,
                    isBusy = providerActionBusy,
                    onBack = { providerOverlay = ProviderOverlay.NONE },
                    onSaveService = { svc, onDone -> viewModel.saveProviderService(svc, onDone) },
                    onDeleteService = { viewModel.deleteProviderService(it) },
                    onCreateCustomCategory = { en, ur, icon ->
                        viewModel.createCustomCategory(en, ur, icon)
                    }
                )
                return
            } else {
                providerOverlay = ProviderOverlay.NONE
            }
        }

        ProviderOverlay.NONE -> Unit
    }

    when (customerBookingStep) {
        CustomerBookingStep.DETAILS -> {
            val prov = selectedBookingProvider
            if (prov != null) {
                val providerReviews = (reviewsState as? UiState.Success)?.data.orEmpty()
                    .filter { it.providerId == prov.userId || it.providerId == prov.id }
                BookingDetailsScreen(
                    lang = lang,
                    provider = prov,
                    categories = categories,
                    areas = areas,
                    selectedAreaId = prefs.selectedAreaId,
                    servicesState = selectedProviderServicesState,
                    initialDraft = bookingDraft,
                    onBack = {
                        customerBookingStep = CustomerBookingStep.NONE
                        selectedBookingProvider = null
                        bookingDraft = null
                    },
                    onContinueToConfirm = { draft ->
                        bookingDraft = draft
                        customerBookingStep = CustomerBookingStep.CONFIRM
                    },
                    onOpenDirectChat = {
                        if (isGuest) {
                            onRequireSignIn(AuthStep.LOGIN, false)
                            return@BookingDetailsScreen
                        }
                        val providerUid = prov.userId.ifBlank { prov.id }
                        if (providerUid.isBlank() || providerUid == currentUserId) {
                            android.widget.Toast.makeText(
                                context,
                                MadadStrings.directChatSelfError.get(lang),
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                            return@BookingDetailsScreen
                        }
                        val primaryCat = categories.firstOrNull { it.id == prov.categoryIds.firstOrNull() }
                        val serviceLabel = primaryCat?.localizedName(lang)
                            ?: prov.displayName
                        openDirectChat(
                            DirectChatTarget(
                                chatId = "${currentUserId}__${providerUid}",
                                customerId = currentUserId,
                                providerId = providerUid,
                                customerName = userProfile?.displayName?.ifBlank { "Customer" } ?: "Customer",
                                providerName = prov.displayName.ifBlank { "Provider" },
                                providerPhone = prov.publicContactPhone(),
                                serviceTitle = serviceLabel
                            )
                        )
                    },
                    onRetryServices = { viewModel.loadServicesForProvider(prov) },
                    reviews = providerReviews
                )
                return
            } else {
                customerBookingStep = CustomerBookingStep.NONE
            }
        }

        CustomerBookingStep.CONFIRM -> {
            val draft = bookingDraft
            if (draft != null) {
                BookingConfirmationScreen(
                    lang = lang,
                    draft = draft,
                    categories = categories,
                    onBack = { customerBookingStep = CustomerBookingStep.DETAILS },
                    onEditDateTime = { customerBookingStep = CustomerBookingStep.DETAILS },
                    onOpenAreaPicker = { showLocationScreen = true },
                    onAddressNotesChange = { notes ->
                        bookingDraft = draft.copy(addressInstructions = notes)
                    },
                    onProceedToPayment = {
                        viewModel.clearBookingSubmitError()
                        customerBookingStep = CustomerBookingStep.PAYMENT
                    }
                )
                return
            } else {
                customerBookingStep = CustomerBookingStep.NONE
            }
        }

        CustomerBookingStep.PAYMENT -> {
            val draft = bookingDraft
            if (draft != null) {
                PaymentMethodScreen(
                    lang = lang,
                    draft = draft,
                    isBusy = bookingSubmitBusy,
                    submitError = bookingSubmitError,
                    onBack = { customerBookingStep = CustomerBookingStep.CONFIRM },
                    onSubmitBooking = { method, optionLabel, finalPricePkr, paymentChannel, paymentReference, receiptUri ->
                        if (isGuest) {
                            onRequireSignIn(AuthStep.LOGIN, false)
                            return@PaymentMethodScreen
                        }
                        viewModel.createCustomerBooking(
                            provider = draft.provider,
                            serviceId = draft.serviceId,
                            serviceTitle = draft.serviceTitle,
                            areaId = draft.areaId,
                            areaLabel = draft.areaLabel,
                            addressInstructions = draft.addressInstructions,
                            issueDescription = draft.issueDescription,
                            paymentMethod = method,
                            paymentOptionLabel = optionLabel,
                            estimatedPricePkr = finalPricePkr,
                            preferredAtText = listOf(draft.selectedDateLabel, draft.selectedTimeLabel)
                                .filter { it.isNotBlank() }
                                .joinToString(" • "),
                            context = context,
                            paymentChannel = paymentChannel,
                            paymentReference = paymentReference,
                            receiptUri = receiptUri,
                            idempotencyKey = draft.idempotencyKey
                        ) { newBookingId ->
                            createdBookingId = newBookingId
                            if (method == com.example.data.model.PaymentMethod.JAZZCASH_ESCROW) {
                                viewModel.startJazzCashCheckout(
                                    bookingId = newBookingId,
                                    onCheckoutUrl = { checkoutUrl ->
                                        activeJazzCashCheckoutUrl = checkoutUrl
                                    },
                                    onError = { errMsg ->
                                        scope.launch { snackbarHostState.showSnackbar(errMsg) }
                                    }
                                )
                            } else {
                                customerBookingStep = CustomerBookingStep.SUCCESS
                            }
                        }
                    }
                )
                val checkoutUrl = activeJazzCashCheckoutUrl
                if (checkoutUrl != null) {
                    JazzCashCheckoutScreen(
                        lang = lang,
                        checkoutUrl = checkoutUrl,
                        onResult = { status, _, _ ->
                            activeJazzCashCheckoutUrl = null
                            if (status.equals("HELD", ignoreCase = true) || status.equals("RELEASED", ignoreCase = true)) {
                                customerBookingStep = CustomerBookingStep.SUCCESS
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar(MadadStrings.escrowFailedLabel.get(lang))
                                }
                            }
                        },
                        onCancel = {
                            activeJazzCashCheckoutUrl = null
                        }
                    )
                }
                return
            } else {
                customerBookingStep = CustomerBookingStep.NONE
            }
        }

        CustomerBookingStep.SUCCESS -> {
            val draft = bookingDraft
            if (draft != null && createdBookingId.isNotBlank()) {
                BookingSuccessScreen(
                    lang = lang,
                    bookingId = createdBookingId,
                    provider = draft.provider,
                    scheduledText = listOf(draft.selectedDateLabel, draft.selectedTimeLabel)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                        .ifBlank { if (lang == AppLanguage.UR) "جلد از جلد" else "As soon as possible" },
                    categories = categories,
                    onGoToMyBookings = {
                        customerBookingStep = CustomerBookingStep.NONE
                        selectedBookingProvider = null
                        bookingDraft = null
                        activeTab = MainTab.BOOKINGS
                    },
                    onBackToHome = {
                        customerBookingStep = CustomerBookingStep.NONE
                        selectedBookingProvider = null
                        bookingDraft = null
                        activeTab = MainTab.HOME
                    }
                )
                return
            } else {
                customerBookingStep = CustomerBookingStep.NONE
            }
        }

        CustomerBookingStep.NONE -> Unit
    }

    BackHandler(
        enabled = if (isProviderActive) {
            activeProviderTab != ProviderTab.DASHBOARD
        } else {
            activeTab != MainTab.HOME
        }
    ) {
        if (isProviderActive) {
            activeProviderTab = ProviderTab.DASHBOARD
        } else {
            activeTab = MainTab.HOME
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            val isOverlayOpen = activeJazzCashCheckoutUrl != null ||
                chatBooking != null ||
                activeDirectChat != null ||
                trackingBooking != null ||
                providerOverlay != ProviderOverlay.NONE ||
                customerBookingStep != CustomerBookingStep.NONE ||
                showLocationScreen ||
                showNotificationsScreen ||
                showEditProfileScreen ||
                showSecurityCenterScreen ||
                showHelpSupportScreen ||
                showPrivacyTermsScreen ||
                showTermsScreen ||
                showPrivacyPolicyScreen ||
                showAvailabilityScreen ||
                showReviewsScreen ||
                showAppSettingsScreen ||
                showSelectLanguageScreen ||
                showAboutAppScreen ||
                showLogoutConfirmScreen
            if (!isOverlayOpen) {
                val aiButtonLabel = if (isProviderActive) {
                    if (lang == AppLanguage.UR) "پرووائیڈر AI" else "Provider AI"
                } else {
                    if (lang == AppLanguage.UR) "AI مددگار" else "Ask AI"
                }
                ExtendedFloatingActionButton(
                    onClick = { showAiAssistantSheet = true },
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = aiButtonLabel
                        )
                    },
                    text = {
                        Text(
                            text = aiButtonLabel,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
                    containerColor = if (isProviderActive) BrandSecondary else BrandPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("trust_ai_fab")
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                if (isProviderActive) {
                    ProviderTab.entries.forEach { tab ->
                        val selected = activeProviderTab == tab
                        val label = when (tab) {
                            ProviderTab.DASHBOARD -> MadadStrings.navDashboard.get(lang)
                            ProviderTab.BOOKINGS -> MadadStrings.navBookings.get(lang)
                            ProviderTab.WALLET -> MadadStrings.navWallet.get(lang)
                            ProviderTab.PROFILE -> MadadStrings.navProfile.get(lang)
                        }
                        val icon = when (tab) {
                            ProviderTab.DASHBOARD -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
                            ProviderTab.BOOKINGS -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarToday
                            ProviderTab.WALLET -> if (selected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
                            ProviderTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeProviderTab = tab },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    modifier = Modifier.size(27.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BrandPrimary,
                                selectedTextColor = BrandPrimary,
                                indicatorColor = BrandPrimary.copy(alpha = 0.10f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("provider_nav_tab_${tab.name.lowercase()}")
                        )
                    }
                } else {
                    MainTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val label = when (tab) {
                            MainTab.HOME -> MadadStrings.navHome.get(lang)
                            MainTab.CATEGORIES -> MadadStrings.navCategories.get(lang)
                            MainTab.BOOKINGS -> MadadStrings.navBookings.get(lang)
                            MainTab.PROFILE -> MadadStrings.navProfile.get(lang)
                        }
                        val icon = when (tab) {
                            MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                            MainTab.CATEGORIES -> if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
                            MainTab.BOOKINGS -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarToday
                            MainTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeTab = tab },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    modifier = Modifier.size(27.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BrandPrimary,
                                selectedTextColor = BrandPrimary,
                                indicatorColor = BrandPrimary.copy(alpha = 0.10f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (isProviderActive) {
                    val activeProvider = myProvider
                    when (activeProviderTab) {
                        ProviderTab.DASHBOARD -> {
                            ProviderDashboardScreen(
                                lang = lang,
                                provider = activeProvider,
                                categories = categories,
                                areas = areas,
                                bookingsState = providerBookingsState,
                                unreadNotificationCount = unreadCount,
                                onSwitchToCustomer = { handleRoleSwitch(UserRole.CUSTOMER) },
                                onOpenNotifications = { showNotificationsScreen = true },
                                onToggleAvailability = { viewModel.setProviderAvailability(it) },
                                onOpenBookingsTab = { activeProviderTab = ProviderTab.BOOKINGS },
                                onOpenWalletTab = { activeProviderTab = ProviderTab.WALLET },
                                onOpenServicesOverlay = { providerOverlay = ProviderOverlay.SERVICES },
                                onOpenAddService = { showQuickAddServiceDialog = true },
                                onOpenKycVerification = {
                                    viewModel.clearProviderActionError()
                                    providerOverlay = ProviderOverlay.KYC
                                },
                                onOpenEditProfile = {
                                    viewModel.clearProfileSaveError()
                                    showEditProfileScreen = true
                                },
                                onOpenAvailability = {
                                    viewModel.clearProviderActionError()
                                    showAvailabilityScreen = true
                                },
                                onBookingTransition = { booking, newStatus, note, proposed ->
                                    viewModel.transitionBookingStatus(booking, newStatus, note, proposed)
                                },
                                onOpenChat = { openChatFor(it) }
                            )
                        }

                        ProviderTab.BOOKINGS -> {
                            ProviderBookingsTabScreen(
                                lang = lang,
                                areas = areas,
                                bookingsState = providerBookingsState,
                                reviews = (reviewsState as? UiState.Success)?.data.orEmpty(),
                                onBackToDashboard = { activeProviderTab = ProviderTab.DASHBOARD },
                                onBookingTransition = { booking, newStatus, note, proposed ->
                                    viewModel.transitionBookingStatus(booking, newStatus, note, proposed)
                                },
                                onOpenChat = { openChatFor(it) }
                            )
                        }

                        ProviderTab.WALLET -> {
                            ProviderWalletScreen(
                                lang = lang,
                                provider = activeProvider,
                                categories = categories,
                                bookingsState = providerBookingsState,
                                withdrawalsState = withdrawalsState,
                                walletState = providerWalletState,
                                paymentRecordsState = providerPaymentRecordsState,
                                unreadNotificationCount = unreadCount,
                                onBackToDashboard = { activeProviderTab = ProviderTab.DASHBOARD },
                                onOpenNotifications = { showNotificationsScreen = true },
                                onOpenEditProfile = {
                                    viewModel.clearProfileSaveError()
                                    showEditProfileScreen = true
                                },
                                onOpenWithdraw = { availablePkr ->
                                    viewModel.clearProviderActionError()
                                    withdrawalAvailableBalancePkr = availablePkr
                                    providerOverlay = ProviderOverlay.WITHDRAWAL
                                }
                            )
                        }

                        ProviderTab.PROFILE -> {
                            ProfileTabScreen(
                                lang = lang,
                                darkMode = effectiveDarkTheme,
                                userEmail = userEmail,
                                myProvider = myProvider,
                                profileState = profileState,
                                customerBookings = customerBookings,
                                providerBookings = providerBookings,
                                areas = areas,
                                selectedAreaId = prefs.selectedAreaId,
                                unreadNotificationCount = unreadCount,
                                linkedDeviceCount = activeLinkedDeviceCount,
                                deleteAccountBusy = deleteAccountBusy,
                                localPhotoUri = localProfilePhotoUri,
                                avatarBase64 = mediaBase64Cache[userProfile?.avatarMediaId],
                                onOpenNotifications = { showNotificationsScreen = true },
                                onOpenEditProfile = {
                                    viewModel.clearProfileSaveError()
                                    showEditProfileScreen = true
                                },
                                onOpenAreaPicker = { showLocationScreen = true },
                                onOpenSecurityCenter = {
                                    viewModel.clearSecurityActionError()
                                    showSecurityCenterScreen = true
                                },
                                onOpenHelpSupport = {
                                    viewModel.clearSupportSubmitError()
                                    showHelpSupportScreen = true
                                },
                                onOpenPrivacyTerms = { showPrivacyPolicyScreen = true },
                                onOpenTerms = { showTermsScreen = true },
                                onOpenPrivacyPolicy = { showPrivacyPolicyScreen = true },
                                onOpenReviews = { showReviewsScreen = true },
                                onOpenAvailability = {
                                    viewModel.clearProviderActionError()
                                    showAvailabilityScreen = true
                                },
                                onOpenAppSettings = { showAppSettingsScreen = true },
                                onOpenSelectLanguage = { showSelectLanguageScreen = true },
                                onOpenAboutApp = { showAboutAppScreen = true },
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                                onSwitchRole = { handleRoleSwitch(it) },
                                onOpenBecomeProvider = {
                                    viewModel.clearProviderActionError()
                                    providerOverlay = ProviderOverlay.ONBOARDING
                                },
                                onOpenKycVerification = {
                                    viewModel.clearProviderActionError()
                                    providerOverlay = ProviderOverlay.KYC
                                },
                                onOpenManageServices = { providerOverlay = ProviderOverlay.SERVICES },
                                onOpenWallet = { activeProviderTab = ProviderTab.WALLET },
                                onSignOut = { showLogoutConfirmScreen = true },
                                onDeleteAccount = {
                                    viewModel.deleteAccount(
                                        onSuccess = {
                                            scope.launch {
                                                snackbarHostState.showSnackbar(MadadStrings.accountDeletedToast.get(lang))
                                            }
                                            onSignOut()
                                        },
                                        onFailure = { code ->
                                            val msg = when (code) {
                                                "RECENT_LOGIN_REQUIRED" -> MadadStrings.recentLoginRequiredError.get(lang)
                                                else -> code
                                            }
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )
                                }
                            )
                        }
                    }
                } else {
                    when (activeTab) {
                        MainTab.HOME -> {
                            HomeScreen(
                                lang = lang,
                                darkMode = effectiveDarkTheme,
                                categories = categories,
                                areas = areas,
                                providers = providers,
                                selectedAreaId = prefs.selectedAreaId,
                                filters = filters,
                                unreadNotificationCount = unreadCount,
                                onOpenAreaPicker = { showLocationScreen = true },
                                onOpenNotifications = {
                                    if (isGuest) onRequireSignIn(AuthStep.LOGIN, false)
                                    else showNotificationsScreen = true
                                },
                                onOpenFilterSheet = { showFilterSheet = true },
                                onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                onExploreCategories = {
                                    viewModel.selectCategory("")
                                    activeTab = MainTab.CATEGORIES
                                },
                                onSelectCategory = { cat ->
                                    viewModel.selectCategory(cat.id)
                                    activeTab = MainTab.CATEGORIES
                                },
                                onSelectProvider = { openBookingForProvider(it) },
                                onOpenHelpSupport = {
                                    viewModel.clearSupportSubmitError()
                                    showHelpSupportScreen = true
                                },
                                hasProviderProfile = myProvider != null,
                                onOpenProviderMode = { handleRoleSwitch(UserRole.PROVIDER) },
                                isGuest = isGuest,
                                onRequireSignIn = { onRequireSignIn(AuthStep.LOGIN, false) }
                            )
                        }

                        MainTab.CATEGORIES -> {
                            CategoriesTabScreen(
                                lang = lang,
                                categories = categories,
                                areas = areas,
                                selectedAreaId = prefs.selectedAreaId,
                                filters = filters,
                                providersState = providersState,
                                onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                onSelectCategory = { viewModel.selectCategory(it) },
                                onSelectProvider = { openBookingForProvider(it) },
                                onOpenFilterSheet = { showFilterSheet = true },
                                onResetFilters = { viewModel.resetFilters() }
                            )
                        }

                        MainTab.BOOKINGS -> {
                            BookingsTabScreen(
                                lang = lang,
                                bookingsState = customerBookingsState,
                                providers = providers,
                                categories = categories,
                                unreadNotificationCount = unreadCount,
                                onOpenNotifications = { showNotificationsScreen = true },
                                onBrowseServices = { activeTab = MainTab.CATEGORIES },
                                onTrackBooking = { openTrackingFor(it) },
                                onOpenChat = { openChatFor(it) }
                            )
                        }

                        MainTab.PROFILE -> {
                            ProfileTabScreen(
                                lang = lang,
                                darkMode = effectiveDarkTheme,
                                userEmail = userEmail,
                                myProvider = myProvider,
                                profileState = profileState,
                                customerBookings = customerBookings,
                                providerBookings = providerBookings,
                                areas = areas,
                                selectedAreaId = prefs.selectedAreaId,
                                unreadNotificationCount = unreadCount,
                                linkedDeviceCount = activeLinkedDeviceCount,
                                deleteAccountBusy = deleteAccountBusy,
                                localPhotoUri = localProfilePhotoUri,
                                avatarBase64 = mediaBase64Cache[userProfile?.avatarMediaId],
                                onOpenNotifications = {
                                    if (isGuest) onRequireSignIn(AuthStep.LOGIN, false)
                                    else showNotificationsScreen = true
                                },
                                onOpenEditProfile = {
                                    if (isGuest) onRequireSignIn(AuthStep.LOGIN, false)
                                    else {
                                        viewModel.clearProfileSaveError()
                                        showEditProfileScreen = true
                                    }
                                },
                                onOpenAreaPicker = { showLocationScreen = true },
                                onOpenSecurityCenter = {
                                    if (isGuest) onRequireSignIn(AuthStep.LOGIN, false)
                                    else {
                                        viewModel.clearSecurityActionError()
                                        showSecurityCenterScreen = true
                                    }
                                },
                                onOpenHelpSupport = {
                                    viewModel.clearSupportSubmitError()
                                    showHelpSupportScreen = true
                                },
                                onOpenPrivacyTerms = { showPrivacyPolicyScreen = true },
                                onOpenTerms = { showTermsScreen = true },
                                onOpenPrivacyPolicy = { showPrivacyPolicyScreen = true },
                                onOpenReviews = { showReviewsScreen = true },
                                onOpenAvailability = {
                                    if (isGuest) onRequireSignIn(AuthStep.LOGIN, false)
                                    else {
                                        viewModel.clearProviderActionError()
                                        showAvailabilityScreen = true
                                    }
                                },
                                onOpenAppSettings = { showAppSettingsScreen = true },
                                onOpenSelectLanguage = { showSelectLanguageScreen = true },
                                onOpenAboutApp = { showAboutAppScreen = true },
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                                onSwitchRole = { handleRoleSwitch(it) },
                                onOpenBecomeProvider = {
                                    if (isGuest) onRequireSignIn(AuthStep.ROLE_SELECT, true)
                                    else {
                                        viewModel.clearProviderActionError()
                                        providerOverlay = ProviderOverlay.ONBOARDING
                                    }
                                },
                                onOpenKycVerification = {
                                    if (isGuest) onRequireSignIn(AuthStep.LOGIN, false)
                                    else {
                                        viewModel.clearProviderActionError()
                                        providerOverlay = ProviderOverlay.KYC
                                    }
                                },
                                onOpenManageServices = {
                                    if (isGuest) onRequireSignIn(AuthStep.LOGIN, false)
                                    else providerOverlay = ProviderOverlay.SERVICES
                                },
                                isGuest = isGuest,
                                onRequireSignIn = { onRequireSignIn(AuthStep.LOGIN, false) },
                                onSignOut = {
                                    if (isGuest) onRequireSignIn(AuthStep.LOGIN, false)
                                    else showLogoutConfirmScreen = true
                                },
                                onDeleteAccount = {
                                    viewModel.deleteAccount(
                                        onSuccess = {
                                            scope.launch {
                                                snackbarHostState.showSnackbar(MadadStrings.accountDeletedToast.get(lang))
                                            }
                                            onSignOut()
                                        },
                                        onFailure = { code ->
                                            val msg = when (code) {
                                                "RECENT_LOGIN_REQUIRED" -> MadadStrings.recentLoginRequiredError.get(lang)
                                                else -> code
                                            }
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showQuickAddServiceDialog && myProvider != null) {
        val defaultCat = myProvider.categoryIds.firstOrNull() ?: categories.firstOrNull()?.id ?: "plumber"
        SaveServiceDialog(
            lang = lang,
            initialService = null,
            defaultCategoryId = defaultCat,
            categories = categories,
            isBusy = providerActionBusy,
            onCreateCustomCategory = { en, ur, icon ->
                viewModel.createCustomCategory(en, ur, icon)
            },
            onDismiss = { showQuickAddServiceDialog = false },
            onSave = { svc ->
                viewModel.saveProviderService(svc) {
                    showQuickAddServiceDialog = false
                    providerOverlay = ProviderOverlay.SERVICES
                }
            }
        )
    }

    if (showFilterSheet) {
        FilterProvidersBottomSheet(
            lang = lang,
            initialFilters = filters,
            onApply = { verifiedOnly, availableOnly ->
                viewModel.updateProviderToggles(verifiedOnly, availableOnly)
                if (activeTab == MainTab.HOME) {
                    activeTab = MainTab.CATEGORIES
                }
            },
            onDismiss = { showFilterSheet = false }
        )
    }

    if (showAiAssistantSheet) {
        val aiMode = if (isProviderActive) AiMode.PROVIDER else AiMode.BUYER
        val walletData = (providerWalletState as? UiState.Success)?.data
        val contextSummary = remember(
            aiMode,
            categories,
            areas,
            providers,
            customerBookings,
            providerBookings,
            myProvider,
            walletData
        ) {
            if (aiMode == AiMode.PROVIDER && myProvider != null) {
                val catNames = myProvider.categoryIds.mapNotNull { id ->
                    categories.firstOrNull { it.id == id }?.nameEn
                }.take(5).joinToString(", ")
                val areaNames = myProvider.coverageAreaIds.mapNotNull { id ->
                    areas.firstOrNull { it.id == id }?.nameEn
                }.take(5).joinToString(", ")
                buildString {
                    append("Role=Service Provider; Name=${myProvider.displayName}; ")
                    append("Verification=${myProvider.verificationStatus}; ")
                    append("Experience=${myProvider.experienceYears}y; ")
                    append("Rating=${myProvider.ratingAvg} (${myProvider.reviewCount} reviews); ")
                    append("CompletedJobs=${myProvider.completedCount}; ")
                    append("ActiveBookings=${providerBookings.size}; ")
                    if (catNames.isNotBlank()) append("Categories=[$catNames]; ")
                    if (areaNames.isNotBlank()) append("Areas=[$areaNames]; ")
                    if (myProvider.minRatePkr != null || myProvider.maxRatePkr != null) {
                        append("RateRangePKR=${myProvider.minRatePkr ?: 0}-${myProvider.maxRatePkr ?: 0}; ")
                    }
                    if (walletData != null) {
                        append("WalletAvailablePKR=${walletData.availableBalancePkr}, ")
                        append("EscrowHeldPKR=${walletData.heldBalancePkr}, ")
                        append("TotalEarnedPKR=${walletData.totalEarnedPkr}")
                    }
                }
            } else {
                val verifiedCount = providers.count {
                    it.verificationStatus.equals(VerificationStatus.VERIFIED.value, ignoreCase = true)
                }
                val catList = categories.take(12).joinToString(", ") { it.nameEn }
                val areaList = areas.take(10).joinToString(", ") { it.nameEn }
                buildString {
                    append("Role=Buyer/Customer; ")
                    append("AvailableProviders=${providers.size} (Verified=$verifiedCount); ")
                    append("MyBookings=${customerBookings.size}; ")
                    if (catList.isNotBlank()) append("ServiceCategories=[$catList]; ")
                    if (areaList.isNotBlank()) append("ServiceAreas=[$areaList]")
                }
            }
        }
        TrustAiAssistantSheet(
            mode = aiMode,
            lang = lang,
            contextSummary = contextSummary,
            viewModel = aiViewModel,
            onDismiss = { showAiAssistantSheet = false }
        )
    }
}

