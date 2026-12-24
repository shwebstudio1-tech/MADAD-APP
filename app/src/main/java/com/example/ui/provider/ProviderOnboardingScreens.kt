package com.example.ui.provider

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.MadadStrings
import com.example.core.MediaStorageHelper
import com.example.data.model.BusinessType
import com.example.data.model.MardanArea
import com.example.data.model.ProviderProfile
import com.example.data.model.ServiceCategory
import com.example.data.model.UserProfile
import com.example.data.model.VerificationStatus
import com.example.ui.auth.GradientPillButton
import com.example.ui.auth.SoftAuthWaveBackground
import android.util.Patterns
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.core.ProviderCredentialStore
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryBright
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWaveTint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BecomeServiceProviderScreen(
    lang: AppLanguage,
    darkMode: Boolean,
    userEmail: String,
    userProfile: UserProfile?,
    existingProvider: ProviderProfile?,
    categories: List<ServiceCategory>,
    areas: List<MardanArea>,
    defaultAreaId: String,
    isBusy: Boolean,
    serverError: String?,
    onBack: () -> Unit,
    onSubmitRegistration: (profile: ProviderProfile, providerEmail: String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEditingExisting = existingProvider != null

    var fullName by rememberSaveable(existingProvider?.id) {
        mutableStateOf(
            existingProvider?.displayName
                ?.takeIf { it.isNotBlank() && !ProviderCredentialStore.isDummyName(it) }
                ?: ""
        )
    }
    var phoneInput by rememberSaveable(existingProvider?.id) {
        mutableStateOf(
            existingProvider?.phoneE164
                ?.takeIf { it.isNotBlank() && !ProviderCredentialStore.isDummyPhone(it) }
                ?: ""
        )
    }
    var emailInput by rememberSaveable(existingProvider?.id) {
        mutableStateOf(
            if (isEditingExisting) {
                userProfile?.email?.takeIf { Patterns.EMAIL_ADDRESS.matcher(it).matches() }.orEmpty()
            } else {
                ""
            }
        )
    }
    var selectedCategoryIds by rememberSaveable(existingProvider?.id) {
        mutableStateOf(existingProvider?.categoryIds ?: emptyList())
    }
    var customProfession by rememberSaveable(existingProvider?.id) { mutableStateOf("") }
    var selectedAreaIds by rememberSaveable(existingProvider?.id, defaultAreaId) {
        mutableStateOf(
            existingProvider?.coverageAreaIds?.takeIf { it.isNotEmpty() }
                ?: listOfNotNull(defaultAreaId.takeIf { it.isNotBlank() })
        )
    }
    var experienceInput by rememberSaveable(existingProvider?.id) {
        mutableStateOf(
            existingProvider?.experienceYears
                ?.takeIf { it > 0L }
                ?.toString()
                ?: ""
        )
    }
    var bioInput by rememberSaveable(existingProvider?.id) {
        mutableStateOf(existingProvider?.bio.orEmpty())
    }

    // Mandatory ID Card Verification & Provider Login fields
    var cnicDigits by rememberSaveable(existingProvider?.id) { mutableStateOf("") }
    var dobIso by rememberSaveable(existingProvider?.id) { mutableStateOf("") }
    var existingMaskedCnic by rememberSaveable(existingProvider?.id) { mutableStateOf("") }
    var hasExistingPassword by rememberSaveable(existingProvider?.id) { mutableStateOf(false) }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var confirmPasswordInput by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var showDobPicker by remember { mutableStateOf(false) }
    var savingCredential by remember { mutableStateOf(false) }

    var agreedToTerms by rememberSaveable { mutableStateOf(isEditingExisting) }
    var localError by remember { mutableStateOf<String?>(null) }

    var showProfessionSheet by remember { mutableStateOf(false) }
    var showAreasSheet by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    val ownerUid = existingProvider?.userId?.takeIf { it.isNotBlank() } ?: userProfile?.uid.orEmpty()
    LaunchedEffect(ownerUid) {
        if (ownerUid.isNotBlank()) {
            val meta = ProviderCredentialStore.getMetadataForUid(context, ownerUid)
            if (meta != null) {
                if (existingMaskedCnic.isBlank()) existingMaskedCnic = meta.maskedCnic
                if (dobIso.isBlank() && meta.dobIso.isNotBlank()) dobIso = meta.dobIso
                if (emailInput.isBlank() && meta.providerEmail.isNotBlank()) emailInput = meta.providerEmail
                hasExistingPassword = true
            }
        }
    }

    val techBitmap by produceState<ImageBitmap?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            val opts = BitmapFactory.Options().apply {
                inSampleSize = 2
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(
                context.resources,
                R.drawable.home_technician_hero_1796841852888,
                opts
            )?.asImageBitmap()
        }
    }

    fun validateAndSubmit() {
        localError = null
        val cleanName = fullName.trim()
        if (cleanName.length < 2) {
            localError = MadadStrings.enterNameError.get(lang)
            return
        }
        val normalizedPhone = MadadStrings.normalizePakistanPhoneToE164(phoneInput)
        if (normalizedPhone == null) {
            localError = MadadStrings.invalidPhoneHint.get(lang)
            return
        }
        val cleanEmail = emailInput.trim().lowercase()
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            localError = MadadStrings.invalidProviderEmailError.get(lang)
            return
        }
        if (selectedCategoryIds.isEmpty()) {
            localError = MadadStrings.selectProfessionError.get(lang)
            return
        }
        val isOtherSelected = "other" in selectedCategoryIds
        val cleanCustomProfession = customProfession.trim()
        if (isOtherSelected && cleanCustomProfession.length < 2) {
            localError = MadadStrings.enterCustomProfessionError.get(lang)
            return
        }
        if (selectedAreaIds.isEmpty()) {
            localError = MadadStrings.selectAreaError.get(lang)
            return
        }
        val wantsPasswordSave = passwordInput.isNotEmpty() || confirmPasswordInput.isNotEmpty() || !hasExistingPassword
        val needsCnicInput = cnicDigits.isNotBlank() || existingMaskedCnic.isBlank() || wantsPasswordSave
        if (needsCnicInput && !ProviderCredentialStore.isValidCnic(cnicDigits)) {
            localError = MadadStrings.invalidCnicError.get(lang)
            return
        }
        if (!ProviderCredentialStore.isValidAdultDobIso(dobIso)) {
            localError = MadadStrings.invalidDobError.get(lang)
            return
        }
        if (wantsPasswordSave) {
            if (passwordInput.length < 8 ||
                !passwordInput.any { it.isLetter() } ||
                !passwordInput.any { it.isDigit() }
            ) {
                localError = MadadStrings.weakSignupPasswordError.get(lang)
                return
            }
            if (passwordInput != confirmPasswordInput) {
                localError = MadadStrings.passwordMismatchError.get(lang)
                return
            }
        }
        if (!agreedToTerms) {
            localError = MadadStrings.acceptTermsError.get(lang)
            return
        }
        val expYears = experienceInput.filter { it.isDigit() }.toLongOrNull()?.coerceIn(0L, 60L) ?: 0L
        val baseBio = bioInput.trim()
        val cleanBio = when {
            isOtherSelected && cleanCustomProfession.isNotEmpty() && !baseBio.contains(cleanCustomProfession, ignoreCase = true) -> {
                if (baseBio.isBlank()) "$cleanCustomProfession specialist serving across Pakistan."
                else "$cleanCustomProfession — $baseBio"
            }
            baseBio.isNotBlank() -> baseBio
            else -> {
                val profNames = categories
                    .filter { it.id in selectedCategoryIds }
                    .joinToString(", ") { it.nameEn }
                    .ifBlank { cleanCustomProfession.ifBlank { "Service" } }
                "$profNames specialist serving across Pakistan."
            }
        }

        val profile = ProviderProfile(
            id = existingProvider?.id.orEmpty(),
            userId = ownerUid,
            displayName = cleanName.take(60),
            businessType = BusinessType.INDIVIDUAL.value,
            phoneE164 = normalizedPhone,
            bio = cleanBio.take(500),
            experienceYears = expYears,
            categoryIds = selectedCategoryIds,
            coverageAreaIds = selectedAreaIds,
            available = existingProvider?.available ?: true
        )

        if (cnicDigits.isNotBlank()) {
            savingCredential = true
            scope.launch {
                val activeProviderId = Firebase.auth.currentUser
                    ?.providerData
                    ?.firstOrNull { it.providerId != "firebase" }
                    ?.providerId
                    .orEmpty()
                val saved = ProviderCredentialStore.saveProviderCredential(
                    context = context,
                    firebaseUid = ownerUid.ifBlank { cleanEmail },
                    rawCnic = cnicDigits,
                    dobIso = dobIso,
                    providerEmail = cleanEmail,
                    providerName = cleanName,
                    phoneE164 = normalizedPhone,
                    rawPassword = passwordInput.takeIf { it.isNotEmpty() },
                    authProvider = activeProviderId,
                    kycSubmitted = existingProvider?.kycDocRef?.startsWith("media:") == true
                )
                savingCredential = false
                if (!saved) {
                    localError = MadadStrings.invalidCnicError.get(lang)
                } else {
                    hasExistingPassword = true
                    existingMaskedCnic = ProviderCredentialStore.maskCnic(cnicDigits)
                    onSubmitRegistration(profile, cleanEmail)
                }
            }
        } else {
            onSubmitRegistration(profile, cleanEmail)
        }
    }

    SoftAuthWaveBackground(darkMode = darkMode) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    item {
                    // Top Row: Back + Brand Name
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("become_provider_back_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = MadadStrings.backContentDesc.get(lang),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Text(
                            text = MadadStrings.appName.get(lang),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            ),
                            color = BrandPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Hero row: Headline + Smiling Technician
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.25f)) {
                            Text(
                                text = MadadStrings.becomeProviderTitle.get(lang),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 24.sp,
                                    lineHeight = 30.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = MadadStrings.becomeProviderSubtitle.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.size(width = 112.dp, height = 112.dp)
                        ) {
                            val bmp = techBitmap
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = MadadStrings.homeTechnicianDesc.get(lang),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Single Individual Account Badge (Business removed per user request)
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = BrandPrimary.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_type_individual")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = MadadStrings.individualProviderBadge.get(lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BrandPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = BrandPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    )

                    FieldSectionLabel(MadadStrings.fullNameLabel.get(lang))
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            localError = null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        placeholder = { Text(MadadStrings.fullNamePlaceholder.get(lang)) },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("provider_name_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FieldSectionLabel(MadadStrings.phoneNumberLabel.get(lang))
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = {
                            phoneInput = it
                            localError = null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                        placeholder = { Text(MadadStrings.phoneNumberLabel.get(lang)) },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("provider_phone_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FieldSectionLabel(MadadStrings.providerEmailLabel.get(lang))
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = {
                            emailInput = it
                            localError = null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                        placeholder = { Text(MadadStrings.providerEmailPlaceholder.get(lang)) },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("provider_email_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FieldSectionLabel(MadadStrings.selectProfessionLabel.get(lang))
                    val selectedProfessionText = if (selectedCategoryIds.isEmpty()) {
                        MadadStrings.selectProfessionLabel.get(lang)
                    } else {
                        val catLabels = categories
                            .filter { it.id in selectedCategoryIds && it.id != "other" }
                            .map { if (lang == AppLanguage.UR) it.nameUr else it.nameEn }
                        val otherLabel = if ("other" in selectedCategoryIds) {
                            customProfession.trim().ifBlank { MadadStrings.professionOtherOption.get(lang) }
                        } else {
                            null
                        }
                        (catLabels + listOfNotNull(otherLabel)).joinToString(", ")
                    }
                    SelectorPillField(
                        icon = Icons.Outlined.WorkOutline,
                        text = selectedProfessionText,
                        hasSelection = selectedCategoryIds.isNotEmpty(),
                        onClick = { showProfessionSheet = true },
                        modifier = Modifier.testTag("provider_profession_picker")
                    )

                    if ("other" in selectedCategoryIds) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FieldSectionLabel(MadadStrings.customProfessionLabel.get(lang))
                        OutlinedTextField(
                            value = customProfession,
                            onValueChange = {
                                customProfession = it.take(60)
                                localError = null
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(28.dp),
                            leadingIcon = { Icon(Icons.Outlined.WorkOutline, contentDescription = null) },
                            placeholder = { Text(MadadStrings.customProfessionPlaceholder.get(lang)) },
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("provider_custom_profession_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    FieldSectionLabel(MadadStrings.selectCoverageLocationLabel.get(lang))
                    val selectedAreaText = if (selectedAreaIds.isEmpty()) {
                        MadadStrings.selectCoverageLocationLabel.get(lang)
                    } else {
                        areas.filter { it.id in selectedAreaIds }
                            .joinToString(", ") {
                                val nm = if (lang == AppLanguage.UR) it.nameUr else it.nameEn
                                "$nm (${com.example.core.LocationHelper.cityDisplayName(it.city, lang)})"
                            }
                    }
                    SelectorPillField(
                        icon = Icons.Outlined.LocationOn,
                        text = selectedAreaText,
                        hasSelection = selectedAreaIds.isNotEmpty(),
                        onClick = { showAreasSheet = true },
                        modifier = Modifier.testTag("provider_area_picker")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FieldSectionLabel(MadadStrings.experienceYearsTitle.get(lang))
                    OutlinedTextField(
                        value = experienceInput,
                        onValueChange = { experienceInput = it.filter { ch -> ch.isDigit() }.take(2) },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = { Icon(Icons.Outlined.WorkspacePremium, contentDescription = null) },
                        placeholder = { Text(MadadStrings.experienceYearsLabel.get(lang)) },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("provider_experience_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FieldSectionLabel(MadadStrings.shortBioLabel.get(lang))
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it.take(300) },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(22.dp),
                        leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null) },
                        placeholder = { Text(MadadStrings.shortBioLabel.get(lang)) },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("provider_bio_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mandatory Identity Verification & Provider Login Section
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.30f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = BrandSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = MadadStrings.identityVerificationSectionTitle.get(lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = MadadStrings.identityVerificationSectionSubtitle.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            FieldSectionLabel(MadadStrings.cnicNumberLabel.get(lang))
                            OutlinedTextField(
                                value = cnicDigits,
                                onValueChange = {
                                    cnicDigits = ProviderCredentialStore.normalizeCnicDigits(it)
                                    localError = null
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                visualTransformation = CnicVisualTransformation,
                                leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
                                placeholder = {
                                    Text(
                                        existingMaskedCnic.ifBlank { MadadStrings.cnicPlaceholder.get(lang) }
                                    )
                                },
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("provider_cnic_input")
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            FieldSectionLabel(MadadStrings.dobLabel.get(lang))
                            SelectorPillField(
                                icon = Icons.Outlined.CalendarToday,
                                text = if (dobIso.isNotBlank()) {
                                    ProviderCredentialStore.formatDobDisplay(dobIso)
                                } else {
                                    MadadStrings.dobPlaceholder.get(lang)
                                },
                                hasSelection = dobIso.isNotBlank(),
                                onClick = { showDobPicker = true },
                                modifier = Modifier.testTag("provider_dob_picker")
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            FieldSectionLabel(
                                if (hasExistingPassword) {
                                    MadadStrings.providerPasswordUpdateLabel.get(lang)
                                } else {
                                    MadadStrings.providerPasswordLabel.get(lang)
                                }
                            )
                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = {
                                    passwordInput = it
                                    localError = null
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { passwordVisible = !passwordVisible },
                                        modifier = Modifier.testTag("provider_password_visibility_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (passwordVisible) {
                                                MadadStrings.hidePasswordDesc.get(lang)
                                            } else {
                                                MadadStrings.showPasswordDesc.get(lang)
                                            }
                                        )
                                    }
                                },
                                placeholder = { Text(MadadStrings.providerPasswordLabel.get(lang)) },
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("provider_password_input")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            FieldSectionLabel(MadadStrings.providerConfirmPasswordLabel.get(lang))
                            OutlinedTextField(
                                value = confirmPasswordInput,
                                onValueChange = {
                                    confirmPasswordInput = it
                                    localError = null
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { confirmPasswordVisible = !confirmPasswordVisible },
                                        modifier = Modifier.testTag("provider_confirm_password_visibility_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (confirmPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (confirmPasswordVisible) {
                                                MadadStrings.hidePasswordDesc.get(lang)
                                            } else {
                                                MadadStrings.showPasswordDesc.get(lang)
                                            }
                                        )
                                    }
                                },
                                placeholder = { Text(MadadStrings.providerConfirmPasswordLabel.get(lang)) },
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("provider_confirm_password_input")
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = MadadStrings.providerPasswordHelper.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = agreedToTerms,
                            onCheckedChange = {
                                agreedToTerms = it
                                localError = null
                            },
                            colors = CheckboxDefaults.colors(checkedColor = BrandPrimary),
                            modifier = Modifier.testTag("provider_terms_checkbox")
                        )
                        Text(
                            text = MadadStrings.providerTermsAgreePrefix.get(lang),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showTermsDialog = true }
                        )
                    }

                    val err = localError ?: serverError
                    if (err != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    GradientPillButton(
                        text = if (existingProvider == null) {
                            MadadStrings.registerAsProviderCta.get(lang)
                        } else {
                            MadadStrings.saveProviderProfileCta.get(lang)
                        },
                        isLoading = isBusy || savingCredential,
                        onClick = { validateAndSubmit() },
                        modifier = Modifier.testTag("provider_register_submit_button")
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }

    if (showDobPicker) {
        AdultDobPickerDialog(
            lang = lang,
            initialDobIso = dobIso,
            onDismiss = { showDobPicker = false },
            onSelectIso = { pickedIso ->
                dobIso = pickedIso
                localError = null
                showDobPicker = false
            }
        )
    }

    if (showProfessionSheet) {
        val baseItems = categories.map { it.id to if (lang == AppLanguage.UR) it.nameUr else it.nameEn }
        val professionItems = if (categories.any { it.id.equals("other", ignoreCase = true) }) {
            baseItems
        } else {
            baseItems + ("other" to MadadStrings.professionOtherOption.get(lang))
        }
        MultiSelectBottomSheet(
            title = MadadStrings.professionPickerTitle.get(lang),
            doneLabel = MadadStrings.doneButton.get(lang),
            items = professionItems,
            selectedIds = selectedCategoryIds.toSet(),
            onToggle = { id ->
                selectedCategoryIds = if (id in selectedCategoryIds) {
                    selectedCategoryIds - id
                } else {
                    (selectedCategoryIds + id).take(10)
                }
                localError = null
            },
            onDismiss = { showProfessionSheet = false }
        )
    }

    if (showAreasSheet) {
        MultiSelectBottomSheet(
            title = MadadStrings.areaPickerMultiTitle.get(lang),
            doneLabel = MadadStrings.doneButton.get(lang),
            items = areas.map {
                val nm = if (lang == AppLanguage.UR) it.nameUr else it.nameEn
                it.id to "$nm • ${com.example.core.LocationHelper.cityDisplayName(it.city, lang)}"
            },
            selectedIds = selectedAreaIds.toSet(),
            onToggle = { id ->
                selectedAreaIds = if (id in selectedAreaIds) {
                    selectedAreaIds - id
                } else {
                    (selectedAreaIds + id).take(20)
                }
                localError = null
            },
            onDismiss = { showAreasSheet = false }
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text(MadadStrings.appName.get(lang)) },
            text = { Text(MadadStrings.verificationSecurityNote.get(lang)) },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text(MadadStrings.doneButton.get(lang))
                }
            }
        )
    }
}

@Composable
private fun SelectorPillField(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    hasSelection: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (hasSelection) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MultiSelectBottomSheet(
    title: String,
    doneLabel: String,
    items: List<Pair<String, String>>,
    selectedIds: Set<String>,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(10.dp))
            items.forEach { (id, label) ->
                val checked = id in selectedIds
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggle(id) }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggle(id) },
                        colors = CheckboxDefaults.colors(checkedColor = BrandPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(doneLabel)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ProviderVerificationScreen(
    lang: AppLanguage,
    darkMode: Boolean,
    provider: ProviderProfile?,
    isBusy: Boolean,
    serverError: String?,
    onBack: () -> Unit,
    onSubmitKyc: (docType: String, cnicUri: Uri, selfieUri: Uri, workProofUri: Uri?) -> Unit,
    onContinueToDashboard: () -> Unit,
    allowSkip: Boolean = true
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var cnicUri by rememberSaveable { mutableStateOf<String?>(null) }
    var selfieUri by rememberSaveable { mutableStateOf<String?>(null) }
    var workProofUri by rememberSaveable { mutableStateOf<String?>(null) }
    var cnicDigits by rememberSaveable { mutableStateOf("") }
    var savedMaskedCnic by rememberSaveable { mutableStateOf("") }
    var dobIso by rememberSaveable { mutableStateOf("") }
    var showDobPicker by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val providerUid = provider?.userId.orEmpty()
    LaunchedEffect(providerUid) {
        if (providerUid.isNotBlank()) {
            val meta = ProviderCredentialStore.getMetadataForUid(context, providerUid)
            if (meta != null) {
                if (savedMaskedCnic.isBlank()) savedMaskedCnic = meta.maskedCnic
                if (dobIso.isBlank()) dobIso = meta.dobIso
            }
        }
    }

    val pickCnicLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            localError = null
            scope.launch {
                val cached = MediaStorageHelper.copyPickedImageToTempCache(context, uri)
                cnicUri = (cached ?: uri).toString()
            }
        }
    }
    val pickSelfieLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            localError = null
            scope.launch {
                val cached = MediaStorageHelper.copyPickedImageToTempCache(context, uri)
                selfieUri = (cached ?: uri).toString()
            }
        }
    }
    val pickWorkProofLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            localError = null
            scope.launch {
                val cached = MediaStorageHelper.copyPickedImageToTempCache(context, uri)
                workProofUri = (cached ?: uri).toString()
            }
        }
    }

    val status = VerificationStatus.fromRaw(provider?.verificationStatus)
    val alreadySubmitted = status == VerificationStatus.PENDING || status == VerificationStatus.VERIFIED

    SoftAuthWaveBackground(darkMode = darkMode) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                    // Top App Row: Back + Title + Help Headset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("kyc_back_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = MadadStrings.backContentDesc.get(lang),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Text(
                            text = MadadStrings.providerVerificationTitle.get(lang),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Surface(
                            onClick = { showHelpDialog = true },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("kyc_help_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.HeadsetMic,
                                    contentDescription = MadadStrings.kycHelpTitle.get(lang),
                                    tint = BrandPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Hero ID + Shield Illustration Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(width = 160.dp, height = 88.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Badge,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = BrandSecondary,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = MadadStrings.verifyYourIdentityTitle.get(lang),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 23.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = MadadStrings.verifyYourIdentitySubtitle.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Mandatory CNIC Number & Date of Birth card
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            val kycFieldColors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = BrandPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                            )
                            FieldSectionLabel(MadadStrings.cnicNumberLabel.get(lang))
                            OutlinedTextField(
                                value = cnicDigits,
                                onValueChange = {
                                    cnicDigits = ProviderCredentialStore.normalizeCnicDigits(it)
                                    localError = null
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                visualTransformation = CnicVisualTransformation,
                                leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
                                placeholder = {
                                    Text(savedMaskedCnic.ifBlank { MadadStrings.cnicPlaceholder.get(lang) })
                                },
                                colors = kycFieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("kyc_cnic_number_input")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FieldSectionLabel(MadadStrings.dobLabel.get(lang))
                            SelectorPillField(
                                icon = Icons.Outlined.CalendarToday,
                                text = if (dobIso.isNotBlank()) {
                                    ProviderCredentialStore.formatDobDisplay(dobIso)
                                } else {
                                    MadadStrings.dobPlaceholder.get(lang)
                                },
                                hasSelection = dobIso.isNotBlank(),
                                onClick = { showDobPicker = true },
                                modifier = Modifier.testTag("kyc_dob_picker")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4-Step Verification Card
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            KycDocumentStepRow(
                                stepNumber = 1,
                                title = MadadStrings.stepUploadCnicTitle.get(lang),
                                subtitle = MadadStrings.stepUploadCnicSubtitle.get(lang),
                                pickedUriString = cnicUri,
                                lang = lang,
                                onPickClick = {
                                    pickCnicLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.testTag("kyc_step_cnic")
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            )

                            KycDocumentStepRow(
                                stepNumber = 2,
                                title = MadadStrings.stepProfilePhotoTitle.get(lang),
                                subtitle = MadadStrings.stepProfilePhotoSubtitle.get(lang),
                                pickedUriString = selfieUri,
                                lang = lang,
                                onPickClick = {
                                    pickSelfieLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.testTag("kyc_step_selfie")
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            )

                            KycDocumentStepRow(
                                stepNumber = 3,
                                title = MadadStrings.stepWorkProofTitle.get(lang),
                                subtitle = MadadStrings.stepWorkProofSubtitle.get(lang),
                                pickedUriString = workProofUri,
                                lang = lang,
                                onPickClick = {
                                    pickWorkProofLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.testTag("kyc_step_work_proof")
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StepNumberBadge(4, completed = status == VerificationStatus.VERIFIED)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = MadadStrings.stepVerificationReviewTitle.get(lang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = MadadStrings.stepVerificationReviewSubtitle.get(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val statusLabel = when (status) {
                                        VerificationStatus.VERIFIED -> MadadStrings.statusVerified.get(lang)
                                        VerificationStatus.PENDING -> MadadStrings.statusPendingReview.get(lang)
                                        VerificationStatus.REJECTED,
                                        VerificationStatus.MORE_INFO_NEEDED -> MadadStrings.statusRejected.get(lang)
                                        VerificationStatus.UNVERIFIED -> MadadStrings.statusUnverified.get(lang)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (status == VerificationStatus.VERIFIED) {
                                            BrandSecondary.copy(alpha = 0.14f)
                                        } else {
                                            BrandPrimary.copy(alpha = 0.12f)
                                        }
                                    ) {
                                        Text(
                                            text = statusLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (status == VerificationStatus.VERIFIED) BrandSecondary else BrandPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (provider?.kycDocRef?.startsWith("media:") == true) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = MadadStrings.cloudEncryptedSavedChip.get(lang),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = BrandSecondary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (status == VerificationStatus.VERIFIED) {
                                                Icons.Rounded.VerifiedUser
                                            } else {
                                                Icons.Outlined.Schedule
                                            },
                                            contentDescription = null,
                                            tint = if (status == VerificationStatus.VERIFIED) BrandSecondary else BrandPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val err = localError ?: serverError
                    if (err != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    GradientPillButton(
                        text = if (alreadySubmitted) {
                            MadadStrings.continueToDashboardCta.get(lang)
                        } else {
                            MadadStrings.submitForVerificationCta.get(lang)
                        },
                        isLoading = isBusy,
                        onClick = {
                            if (alreadySubmitted) {
                                onContinueToDashboard()
                            } else {
                                val hasValidCnic = ProviderCredentialStore.isValidCnic(cnicDigits) || savedMaskedCnic.isNotBlank()
                                val hasValidDob = ProviderCredentialStore.isValidAdultDobIso(dobIso)
                                if (!hasValidCnic || !hasValidDob || cnicUri == null || selfieUri == null) {
                                    localError = MadadStrings.kycIdentityRequiredError.get(lang)
                                } else {
                                    if (cnicDigits.isNotBlank() && providerUid.isNotBlank()) {
                                        scope.launch {
                                            ProviderCredentialStore.updateKycIdentityForUid(
                                                context = context,
                                                firebaseUid = providerUid,
                                                rawCnic = cnicDigits,
                                                dobIso = dobIso
                                            )
                                        }
                                    }
                                    onSubmitKyc(
                                        "CNIC_KYC_BUNDLE",
                                        Uri.parse(cnicUri!!),
                                        Uri.parse(selfieUri!!),
                                        workProofUri?.let { Uri.parse(it) }
                                    )
                                }
                            }
                        },
                        modifier = Modifier.testTag("kyc_submit_button")
                    )

                    if (showDobPicker) {
                        AdultDobPickerDialog(
                            lang = lang,
                            initialDobIso = dobIso,
                            onDismiss = { showDobPicker = false },
                            onSelectIso = { pickedIso ->
                                dobIso = pickedIso
                                localError = null
                                showDobPicker = false
                            }
                        )
                    }

                    if (!alreadySubmitted && allowSkip) {
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = onContinueToDashboard,
                            modifier = Modifier.testTag("kyc_skip_to_dashboard_button")
                        ) {
                            Text(
                                text = MadadStrings.continueToDashboardCta.get(lang),
                                color = BrandPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BrandPrimary.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = MadadStrings.verificationSecurityNote.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(MadadStrings.kycHelpTitle.get(lang)) },
            text = { Text(MadadStrings.kycHelpBody.get(lang)) },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text(MadadStrings.doneButton.get(lang))
                }
            }
        )
    }
}

@Composable
private fun StepNumberBadge(
    number: Int,
    completed: Boolean
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(if (completed) BrandSecondary else BrandPrimary),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}

@Composable
private fun KycDocumentStepRow(
    stepNumber: Int,
    title: String,
    subtitle: String,
    pickedUriString: String?,
    lang: AppLanguage,
    onPickClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val thumbBitmap by produceState<ImageBitmap?>(initialValue = null, pickedUriString) {
        value = pickedUriString?.let { uriStr ->
            decodeThumbnailFromUri(context, Uri.parse(uriStr))
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onPickClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepNumberBadge(stepNumber, completed = pickedUriString != null)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (pickedUriString != null) {
                    MadadStrings.attachedBadge.get(lang)
                } else {
                    MadadStrings.tapToPickPhoto.get(lang)
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (pickedUriString != null) BrandSecondary else BrandPrimary
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.size(width = 64.dp, height = 46.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    1.dp,
                    if (pickedUriString != null) BrandSecondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxSize()
            ) {
                val bmp = thumbBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = title,
                            tint = BrandPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            if (pickedUriString != null) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = MadadStrings.attachedBadge.get(lang),
                    tint = BrandSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.BottomEnd)
                )
            }
        }
    }
}

private suspend fun decodeThumbnailFromUri(context: Context, uri: Uri): ImageBitmap? =
    MediaStorageHelper.decodePreviewBitmap(context, uri, maxDimension = 256)

@Composable
private fun FieldSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 6.dp, bottom = 5.dp)
    )
}

internal object CnicVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(13)
        val formatted = buildString {
            digits.forEachIndexed { idx, ch ->
                if (idx == 5 || idx == 12) append('-')
                append(ch)
            }
        }
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, digits.length)
                return when {
                    clamped <= 5 -> clamped
                    clamped <= 12 -> clamped + 1
                    else -> clamped + 2
                }.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formatted.length)
                return when {
                    clamped <= 5 -> clamped
                    clamped <= 13 -> clamped - 1
                    else -> clamped - 2
                }.coerceIn(0, digits.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdultDobPickerDialog(
    lang: AppLanguage,
    initialDobIso: String,
    onDismiss: () -> Unit,
    onSelectIso: (String) -> Unit
) {
    val maxYear = remember { Calendar.getInstance().get(Calendar.YEAR) - 18 }
    val initialMillis = remember(initialDobIso) {
        val parts = initialDobIso.split("-")
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull() ?: (maxYear - 7)
            val m = (parts[1].toIntOrNull() ?: 1) - 1
            val d = parts[2].toIntOrNull() ?: 1
            cal.set(y, m, d, 12, 0, 0)
        } else {
            cal.set(maxYear - 7, 0, 1, 12, 0, 0)
        }
        cal.timeInMillis
    }
    val maxAllowedMillis = remember {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            add(Calendar.YEAR, -18)
        }.timeInMillis
    }
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis.coerceAtMost(maxAllowedMillis),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= maxAllowedMillis
            override fun isSelectableYear(year: Int): Boolean = year in 1920..maxYear
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val ms = pickerState.selectedDateMillis
                    if (ms != null) {
                        onSelectIso(ProviderCredentialStore.dobMillisToIso(ms))
                    } else {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("dob_picker_confirm_button")
            ) {
                Text(MadadStrings.doneButton.get(lang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(MadadStrings.cancelLinkBtn.get(lang))
            }
        }
    ) {
        DatePicker(state = pickerState)
    }
}
