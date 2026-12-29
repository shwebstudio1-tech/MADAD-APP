package com.example.ui.provider

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.core.LocationHelper
import com.example.core.ProviderCredentialStore
import com.example.ui.home.InAppMapPickerDialog
import com.example.ui.home.categoryVisualFor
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
    onSubmitRegistration: (profile: ProviderProfile, providerEmail: String) -> Unit,
    onCreateCustomCategory: suspend (nameEn: String, nameUr: String, iconKey: String) -> Result<ServiceCategory> = { en, ur, icon ->
        Result.success(ServiceCategory(id = "cat_${en.lowercase().replace(" ", "_")}", slug = "custom", nameEn = en, nameUr = ur.ifBlank { en }, iconKey = icon))
    },
    onCreateCustomArea: (suspend (city: String, nameEn: String, nameUr: String) -> Result<MardanArea>)? = null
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
        val initial = existingProvider?.coverageAreaIds?.firstOrNull()
            ?: defaultAreaId.takeIf { it.isNotBlank() }
        mutableStateOf(listOfNotNull(initial))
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
    var openAddCategoryOnOpen by remember { mutableStateOf(false) }
    var showAreasSheet by remember { mutableStateOf(false) }
    var showProviderMapPicker by remember { mutableStateOf(false) }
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
                        onClick = {
                            openAddCategoryOnOpen = false
                            showProfessionSheet = true
                        },
                        modifier = Modifier.testTag("provider_profession_picker")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                openAddCategoryOnOpen = true
                                showProfessionSheet = true
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("provider_quick_add_category_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = MadadStrings.addNewCategoryBtn.get(lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BrandPrimary
                            )
                        }
                    }

                    if ("other" in selectedCategoryIds) {
                        Spacer(modifier = Modifier.height(6.dp))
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

                    Spacer(modifier = Modifier.height(10.dp))

                    FieldSectionLabel(MadadStrings.selectCoverageLocationLabel.get(lang))
                    val selectedAreaText = if (selectedAreaIds.isEmpty()) {
                        MadadStrings.selectCoverageLocationLabel.get(lang)
                    } else {
                        areas.firstOrNull { it.id == selectedAreaIds.first() }?.let {
                            val nm = it.localizedName(lang)
                            "$nm (${LocationHelper.cityDisplayName(it.city, lang)})"
                        } ?: MadadStrings.selectCoverageLocationLabel.get(lang)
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
        ProviderCategoryMultiSelectSheet(
            lang = lang,
            categories = categories,
            selectedIds = selectedCategoryIds.toSet(),
            startInAddMode = openAddCategoryOnOpen,
            onToggle = { id ->
                selectedCategoryIds = if (id in selectedCategoryIds) {
                    selectedCategoryIds - id
                } else {
                    (selectedCategoryIds + id).take(10)
                }
                localError = null
            },
            onCreateCategory = { nameEn, nameUr, iconKey ->
                val res = onCreateCustomCategory(nameEn, nameUr, iconKey)
                res.onSuccess { created ->
                    if (created.id !in selectedCategoryIds) {
                        selectedCategoryIds = (selectedCategoryIds + created.id).take(10)
                    }
                    localError = null
                    Toast.makeText(context, MadadStrings.categoryCreatedToast.get(lang), Toast.LENGTH_SHORT).show()
                }
                res
            },
            onDismiss = {
                showProfessionSheet = false
                openAddCategoryOnOpen = false
            }
        )
    }

    if (showAreasSheet) {
        ProviderCoverageAreaMultiSelectSheet(
            lang = lang,
            areas = areas,
            selectedIds = selectedAreaIds.toSet(),
            onToggle = { id ->
                selectedAreaIds = listOf(id)
                localError = null
                showAreasSheet = false
            },
            onAddAreaFromLocation = { areaId ->
                if (areaId.isNotBlank()) {
                    selectedAreaIds = listOf(areaId)
                    localError = null
                    showAreasSheet = false
                }
            },
            onOpenMapPicker = {
                showAreasSheet = false
                showProviderMapPicker = true
            },
            onCreateCustomArea = onCreateCustomArea,
            onDismiss = { showAreasSheet = false }
        )
    }

    if (showProviderMapPicker) {
        val anchorCoords = LocationHelper.coordsForArea(
            selectedAreaIds.firstOrNull() ?: defaultAreaId.ifBlank { null }
        )
        InAppMapPickerDialog(
            lang = lang,
            initialLat = anchorCoords.lat,
            initialLng = anchorCoords.lng,
            initialZoom = 12,
            onDismiss = {
                showProviderMapPicker = false
                showAreasSheet = true
            },
            onConfirmLocation = { pickedAreaId, _, _, _, _ ->
                if (pickedAreaId.isNotBlank()) {
                    selectedAreaIds = listOf(pickedAreaId)
                }
                localError = null
                showProviderMapPicker = false
            }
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
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = { if (enabled) onClick() },
        enabled = enabled,
        shape = RoundedCornerShape(28.dp),
        color = if (enabled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            1.dp,
            if (enabled) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        ),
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
                imageVector = if (enabled) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(if (enabled) 24.dp else 18.dp)
            )
        }
    }
}

private val CUSTOM_CATEGORY_ICON_OPTIONS = listOf(
    "work",
    "engineering",
    "solar_power",
    "handyman",
    "build",
    "bolt",
    "plumbing",
    "camera",
    "computer",
    "local_shipping",
    "design_services"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProviderCategoryMultiSelectSheet(
    lang: AppLanguage,
    categories: List<ServiceCategory>,
    selectedIds: Set<String>,
    startInAddMode: Boolean,
    onToggle: (String) -> Unit,
    onCreateCategory: suspend (nameEn: String, nameUr: String, iconKey: String) -> Result<ServiceCategory>,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var showCreateForm by remember { mutableStateOf(startInAddMode) }
    var newNameEn by remember { mutableStateOf("") }
    var newNameUr by remember { mutableStateOf("") }
    var newIconKey by remember { mutableStateOf("work") }
    var createBusy by remember { mutableStateOf(false) }
    var createError by remember { mutableStateOf<String?>(null) }

    val baseItems = remember(categories, lang) {
        val mapped = categories.map {
            Triple(
                it.id,
                if (lang == AppLanguage.UR) it.nameUr else it.nameEn,
                "${it.nameEn} ${it.nameUr} ${it.id}".lowercase()
            )
        }
        if (categories.any { it.id.equals("other", ignoreCase = true) }) {
            mapped
        } else {
            mapped + Triple(
                "other",
                MadadStrings.professionOtherOption.get(lang),
                "other ${MadadStrings.professionOtherOption.get(lang)}".lowercase()
            )
        }
    }

    val filteredItems = remember(baseItems, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) baseItems
        else baseItems.filter { (_, _, tokens) -> tokens.contains(q) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = MadadStrings.professionPickerTitle.get(lang),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        showCreateForm = !showCreateForm
                        createError = null
                    },
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("provider_add_category_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (showCreateForm) Icons.Outlined.Close else Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (showCreateForm) MadadStrings.cancelLinkBtn.get(lang) else MadadStrings.addNewCategoryBtn.get(lang),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            if (showCreateForm) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandPrimary.copy(alpha = 0.06f)),
                    border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = MadadStrings.newCategoryTitle.get(lang),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = BrandPrimary
                        )
                        OutlinedTextField(
                            value = newNameEn,
                            onValueChange = {
                                newNameEn = it.take(50)
                                createError = null
                            },
                            singleLine = true,
                            label = { Text(MadadStrings.newCategoryNameLabel.get(lang)) },
                            placeholder = { Text(MadadStrings.newCategoryNameHint.get(lang)) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("provider_new_category_name_input")
                        )
                        OutlinedTextField(
                            value = newNameUr,
                            onValueChange = { newNameUr = it.take(50) },
                            singleLine = true,
                            label = { Text(MadadStrings.newCategoryUrduLabel.get(lang)) },
                            placeholder = { Text(MadadStrings.newCategoryUrduHint.get(lang)) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("provider_new_category_ur_input")
                        )
                        Text(
                            text = MadadStrings.newCategoryIconLabel.get(lang),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CUSTOM_CATEGORY_ICON_OPTIONS, key = { it }) { iconKey ->
                                val visual = categoryVisualFor(iconKey)
                                val selected = newIconKey == iconKey
                                Surface(
                                    onClick = { newIconKey = iconKey },
                                    shape = CircleShape,
                                    color = if (selected) BrandPrimary else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("provider_new_category_icon_$iconKey")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = visual.icon,
                                            contentDescription = iconKey,
                                            tint = if (selected) Color.White else visual.accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (!createError.isNullOrBlank()) {
                            Text(
                                text = createError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            enabled = !createBusy,
                            onClick = {
                                val cleanName = newNameEn.trim()
                                if (cleanName.length < 2) {
                                    createError = MadadStrings.invalidCategoryNameError.get(lang)
                                    return@Button
                                }
                                createBusy = true
                                createError = null
                                scope.launch {
                                    val res = onCreateCategory(cleanName, newNameUr.trim(), newIconKey)
                                    createBusy = false
                                    res.onSuccess {
                                        newNameEn = ""
                                        newNameUr = ""
                                        showCreateForm = false
                                    }.onFailure { err ->
                                        createError = err.message ?: MadadStrings.invalidCategoryNameError.get(lang)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("provider_new_category_save_btn")
                        ) {
                            if (createBusy) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Text(MadadStrings.addAndSelectCategoryBtn.get(lang))
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = MadadStrings.clearSearchDesc.get(lang))
                        }
                    }
                },
                placeholder = {
                    Text(
                        text = MadadStrings.searchCategoriesPlaceholder.get(lang),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("provider_category_search_input")
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (filteredItems.isEmpty()) {
                    item(key = "empty_cats") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = MadadStrings.noMatchingCategoriesLabel.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            OutlinedButton(
                                onClick = {
                                    newNameEn = searchQuery.trim().take(50)
                                    showCreateForm = true
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(MadadStrings.addNewCategoryBtn.get(lang))
                            }
                        }
                    }
                } else {
                    items(filteredItems, key = { it.first }) { (id, label, _) ->
                        val checked = id in selectedIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggle(id) }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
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
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("provider_category_done_btn")
            ) {
                Text(MadadStrings.doneButton.get(lang))
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProviderCoverageAreaMultiSelectSheet(
    lang: AppLanguage,
    areas: List<MardanArea>,
    selectedIds: Set<String>,
    onToggle: (String) -> Unit,
    onAddAreaFromLocation: (String) -> Unit,
    onOpenMapPicker: () -> Unit,
    onCreateCustomArea: (suspend (city: String, nameEn: String, nameUr: String) -> Result<MardanArea>)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }
    var gpsBusy by remember { mutableStateOf(false) }
    var gpsMessage by remember { mutableStateOf<String?>(null) }
    var showAddAreaDialog by remember { mutableStateOf(false) }

    fun detectGpsArea() {
        gpsBusy = true
        gpsMessage = MadadStrings.gpsDetectingLabel.get(lang)
        scope.launch {
            val res = LocationHelper.fetchCurrentMardanLocation(context)
            gpsBusy = false
            res.onSuccess { match ->
                onAddAreaFromLocation(match.areaId)
                gpsMessage = match.resolvedAddress
            }.onFailure { err ->
                gpsMessage = err.message ?: MadadStrings.gpsPermissionDeniedNote.get(lang)
            }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            detectGpsArea()
        } else {
            gpsMessage = MadadStrings.gpsPermissionDeniedNote.get(lang)
        }
    }

    val filteredAreas = remember(areas, searchQuery) {
        if (searchQuery.isBlank()) areas
        else areas.filter { LocationHelper.areaMatchesQuery(it, searchQuery) }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = MadadStrings.areaPickerMultiTitle.get(lang),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = MadadStrings.clearSearchDesc.get(lang))
                        }
                    }
                },
                placeholder = {
                    Text(
                        text = MadadStrings.searchAreaPlaceholder.get(lang),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("provider_area_search_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    enabled = !gpsBusy,
                    onClick = {
                        if (LocationHelper.hasLocationPermission(context)) {
                            detectGpsArea()
                        } else {
                            permLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("provider_area_gps_btn")
                ) {
                    if (gpsBusy) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    } else {
                        Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = MadadStrings.useGpsNearestAreaBtn.get(lang),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenMapPicker,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("provider_area_map_btn")
                ) {
                    Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = MadadStrings.pickOnMapBtn.get(lang),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!gpsMessage.isNullOrBlank()) {
                Text(
                    text = gpsMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandSecondary
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (filteredAreas.isEmpty()) {
                    item(key = "empty_provider_areas") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = MadadStrings.noMatchingLocationsLabel.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            OutlinedButton(
                                onClick = onOpenMapPicker,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(MadadStrings.searchOnMapActionLabel.get(lang))
                            }
                            if (onCreateCustomArea != null) {
                                Button(
                                    onClick = { showAddAreaDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("provider_empty_add_area_btn")
                                ) {
                                    Text(if (lang == AppLanguage.UR) "اپنا علاقہ شامل کریں" else "+ Add Custom Area")
                                }
                            }
                        }
                    }
                } else {
                    items(filteredAreas, key = { it.id }) { area ->
                        val checked = area.id in selectedIds
                        val areaName = area.localizedName(lang)
                        val cityLabel = LocationHelper.cityDisplayName(area.city, lang)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onToggle(area.id) }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = checked,
                                onClick = { onToggle(area.id) },
                                colors = RadioButtonDefaults.colors(selectedColor = BrandPrimary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = areaName,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal
                                    )
                                )
                                Text(
                                    text = cityLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (onCreateCustomArea != null) {
                OutlinedButton(
                    onClick = { showAddAreaDialog = true },
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("provider_add_custom_area_btn")
                ) {
                    Text(
                        text = if (lang == AppLanguage.UR) "+ نیا علاقہ شامل کریں" else "+ Add Custom Area",
                        color = BrandSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("provider_area_done_btn")
            ) {
                Text(MadadStrings.doneButton.get(lang))
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showAddAreaDialog && onCreateCustomArea != null) {
        com.example.ui.home.AddCustomAreaDialog(
            lang = lang,
            initialAreaName = searchQuery.trim(),
            onCreateCustomArea = onCreateCustomArea,
            onCreated = { created ->
                showAddAreaDialog = false
                onAddAreaFromLocation(created.id)
            },
            onDismiss = { showAddAreaDialog = false }
        )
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
    val isIdentityLocked = alreadySubmitted || savedMaskedCnic.isNotBlank()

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

                    Spacer(modifier = Modifier.height(16.dp))

                    if (alreadySubmitted) {
                        val isVerified = status == VerificationStatus.VERIFIED
                        val accent = if (isVerified) BrandSecondary else BrandPrimary
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = accent.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(if (isVerified) "kyc_verified_banner" else "kyc_waiting_approval_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = accent.copy(alpha = 0.16f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isVerified) Icons.Rounded.VerifiedUser else Icons.Outlined.Schedule,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (isVerified) {
                                            MadadStrings.kycVerifiedLockedTitle.get(lang)
                                        } else {
                                            MadadStrings.kycWaitingApprovalTitle.get(lang)
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                    Text(
                                        text = if (isVerified) {
                                            MadadStrings.kycVerifiedLockedBody.get(lang)
                                        } else {
                                            MadadStrings.kycWaitingApprovalBody.get(lang)
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    } else if ((status == VerificationStatus.REJECTED || status == VerificationStatus.MORE_INFO_NEEDED) &&
                        !provider?.verificationNote.isNullOrBlank()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = provider?.verificationNote.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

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
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                focusedBorderColor = BrandPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                            )
                            FieldSectionLabel(MadadStrings.cnicNumberLabel.get(lang))
                            if (isIdentityLocked) {
                                OutlinedTextField(
                                    value = savedMaskedCnic.ifBlank { MadadStrings.kycSubmittedLockedChip.get(lang) },
                                    onValueChange = {},
                                    enabled = false,
                                    readOnly = true,
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = MadadStrings.kycSubmittedLockedChip.get(lang),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    colors = kycFieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("kyc_cnic_locked_field")
                                )
                            } else {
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
                                        Text(MadadStrings.cnicPlaceholder.get(lang))
                                    },
                                    colors = kycFieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("kyc_cnic_number_input")
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            FieldSectionLabel(MadadStrings.dobLabel.get(lang))
                            SelectorPillField(
                                icon = Icons.Outlined.CalendarToday,
                                text = if (dobIso.isNotBlank()) {
                                    ProviderCredentialStore.formatDobDisplay(dobIso)
                                } else if (isIdentityLocked) {
                                    MadadStrings.kycSubmittedLockedChip.get(lang)
                                } else {
                                    MadadStrings.dobPlaceholder.get(lang)
                                },
                                hasSelection = dobIso.isNotBlank() || isIdentityLocked,
                                enabled = !isIdentityLocked,
                                onClick = { if (!isIdentityLocked) showDobPicker = true },
                                modifier = Modifier.testTag("kyc_dob_picker")
                            )
                            if (isIdentityLocked) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = MadadStrings.kycIdentityLockedNote.get(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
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
                                isLocked = alreadySubmitted,
                                onPickClick = {
                                    if (!alreadySubmitted) {
                                        pickCnicLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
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
                                isLocked = alreadySubmitted,
                                onPickClick = {
                                    if (!alreadySubmitted) {
                                        pickSelfieLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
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
                                isLocked = alreadySubmitted,
                                onPickClick = {
                                    if (!alreadySubmitted) {
                                        pickWorkProofLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("kyc_step_work_proof")
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                StepNumberBadge(4, completed = status == VerificationStatus.VERIFIED)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = MadadStrings.stepVerificationReviewTitle.get(lang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = MadadStrings.stepVerificationReviewSubtitle.get(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val statusLabel = when (status) {
                                        VerificationStatus.VERIFIED -> MadadStrings.statusVerified.get(lang)
                                        VerificationStatus.PENDING -> MadadStrings.kycWaitingApprovalTitle.get(lang)
                                        VerificationStatus.REJECTED,
                                        VerificationStatus.MORE_INFO_NEEDED -> MadadStrings.statusRejected.get(lang)
                                        VerificationStatus.UNVERIFIED -> MadadStrings.statusUnverified.get(lang)
                                    }
                                    val badgeAccent = if (status == VerificationStatus.VERIFIED) BrandSecondary else BrandPrimary
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = badgeAccent.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, badgeAccent.copy(alpha = 0.25f))
                                    ) {
                                        Text(
                                            text = statusLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = badgeAccent,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                    if (provider?.kycDocRef?.startsWith("media:") == true) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = BrandSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = MadadStrings.cloudEncryptedSavedChip.get(lang),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = BrandSecondary
                                            )
                                        }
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

                    if (status == VerificationStatus.PENDING) {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = BrandPrimary.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.30f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("kyc_waiting_approval_status")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = MadadStrings.kycWaitingApprovalTitle.get(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BrandPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onContinueToDashboard,
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("kyc_go_dashboard_button")
                        ) {
                            Text(
                                text = MadadStrings.continueToDashboardCta.get(lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BrandPrimary
                            )
                        }
                    } else if (status == VerificationStatus.VERIFIED) {
                        GradientPillButton(
                            text = MadadStrings.continueToDashboardCta.get(lang),
                            isLoading = false,
                            onClick = onContinueToDashboard,
                            modifier = Modifier.testTag("kyc_go_dashboard_button")
                        )
                    } else {
                        GradientPillButton(
                            text = MadadStrings.submitForVerificationCta.get(lang),
                            isLoading = isBusy,
                            onClick = {
                                val hasValidCnic = ProviderCredentialStore.isValidCnic(cnicDigits) || savedMaskedCnic.isNotBlank()
                                val hasValidDob = ProviderCredentialStore.isValidAdultDobIso(dobIso) || isIdentityLocked
                                if (!hasValidCnic || !hasValidDob || cnicUri == null || selfieUri == null) {
                                    localError = MadadStrings.kycIdentityRequiredError.get(lang)
                                } else {
                                    if (!isIdentityLocked && cnicDigits.isNotBlank() && providerUid.isNotBlank()) {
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
                            },
                            modifier = Modifier.testTag("kyc_submit_button")
                        )
                    }

                    if (showDobPicker && !isIdentityLocked) {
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
    isLocked: Boolean = false,
    onPickClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val thumbBitmap by produceState<ImageBitmap?>(initialValue = null, pickedUriString) {
        value = pickedUriString?.let { uriStr ->
            decodeThumbnailFromUri(context, Uri.parse(uriStr))
        }
    }
    val completed = isLocked || pickedUriString != null

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (isLocked) Modifier else Modifier.clickable(role = Role.Button, onClick = onPickClick)
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepNumberBadge(stepNumber, completed = completed)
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
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = when {
                    isLocked -> MadadStrings.kycSubmittedLockedChip.get(lang)
                    pickedUriString != null -> MadadStrings.attachedBadge.get(lang)
                    else -> MadadStrings.tapToPickPhoto.get(lang)
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (completed) BrandSecondary else BrandPrimary
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.size(width = 64.dp, height = 46.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isLocked) BrandSecondary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    1.dp,
                    if (completed) BrandSecondary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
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
                            imageVector = if (isLocked) Icons.Rounded.Lock else Icons.Rounded.AddPhotoAlternate,
                            contentDescription = if (isLocked) MadadStrings.kycSubmittedLockedChip.get(lang) else title,
                            tint = if (isLocked) BrandSecondary else BrandPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            if (pickedUriString != null || isLocked) {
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
