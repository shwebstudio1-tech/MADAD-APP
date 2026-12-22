package com.example.ui.home

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLanguage
import com.example.core.LocationHelper
import com.example.core.MadadStrings
import com.example.data.firebase.UiState
import com.example.data.model.MardanArea
import com.example.data.model.ProviderProfile
import com.example.data.model.ProviderService
import com.example.data.model.ServiceCategory
import com.example.data.model.VerificationStatus
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryBright
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWarning
import com.example.ui.theme.HomeBannerEnd
import com.example.ui.theme.HomeBannerStart
import java.util.Locale

data class CustomerBookingDraft(
    val provider: ProviderProfile,
    val serviceId: String,
    val serviceTitle: String,
    val serviceDescription: String,
    val basePricePkr: Long,
    val selectedDateLabel: String,
    val selectedTimeLabel: String,
    val areaId: String,
    val areaLabel: String,
    val addressInstructions: String,
    val issueDescription: String
)

@Composable
fun BookingDetailsScreen(
    lang: AppLanguage,
    provider: ProviderProfile,
    categories: List<ServiceCategory>,
    areas: List<MardanArea>,
    selectedAreaId: String,
    servicesState: UiState<List<ProviderService>>,
    initialDraft: CustomerBookingDraft?,
    onBack: () -> Unit,
    onContinueToConfirm: (CustomerBookingDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val services = (servicesState as? UiState.Success)?.data.orEmpty()

    val primaryCategory = categories.firstOrNull { it.id == provider.categoryIds.firstOrNull() }
    val professionLabel = primaryCategory?.let { if (lang == AppLanguage.UR) it.nameUr else it.nameEn }
        ?: provider.categoryIds.firstOrNull()?.replace('_', ' ')?.replaceFirstChar { it.uppercase() }
        ?: MadadStrings.roleProviderLabel.get(lang)
    val categoryVisual = categoryVisualFor(primaryCategory?.iconKey ?: "build")

    val resolvedArea = areas.firstOrNull { it.id == selectedAreaId }
        ?: areas.firstOrNull { provider.coverageAreaIds.contains(it.id) }
    val areaId = resolvedArea?.id ?: selectedAreaId.ifBlank { provider.coverageAreaIds.firstOrNull().orEmpty().ifBlank { "sheikh_maltoon" } }
    val areaLabel = resolvedArea?.let {
        "${if (lang == AppLanguage.UR) it.nameUr else it.nameEn}, ${MadadStrings.defaultCityMardan.get(lang)}"
    } ?: MadadStrings.defaultCityMardan.get(lang)

    val dateOptions = remember(lang) {
        if (lang == AppLanguage.UR) {
            listOf("آج", "کل", "جمعہ، 11 دسمبر", "ہفتہ، 12 دسمبر")
        } else {
            listOf("Today", "Tomorrow", "Fri, Dec 11", "Sat, Dec 12")
        }
    }
    val timeOptions = remember {
        listOf("10:00 AM", "01:00 PM", "04:00 PM", "07:00 PM")
    }

    var selectedServiceId by rememberSaveable(provider.id) {
        mutableStateOf(initialDraft?.serviceId.orEmpty())
    }
    var selectedDate by rememberSaveable(provider.id) {
        mutableStateOf(initialDraft?.selectedDateLabel ?: dateOptions.first())
    }
    var selectedTime by rememberSaveable(provider.id) {
        mutableStateOf(initialDraft?.selectedTimeLabel ?: timeOptions.first())
    }
    var issueText by rememberSaveable(provider.id) {
        mutableStateOf(initialDraft?.issueDescription.orEmpty())
    }
    var validationError by remember { mutableStateOf<String?>(null) }
    var showDateMenu by remember { mutableStateOf(false) }
    var showTimeMenu by remember { mutableStateOf(false) }

    LaunchedEffect(services) {
        if (services.isNotEmpty() && services.none { it.id == selectedServiceId }) {
            selectedServiceId = services.first().id
        }
    }

    val chosenService = services.firstOrNull { it.id == selectedServiceId } ?: services.firstOrNull()
    val serviceTitle = chosenService?.let {
        if (lang == AppLanguage.UR && !it.titleUr.isNullOrBlank()) it.titleUr else it.title
    } ?: MadadStrings.standardVisitTitle.get(lang)
    val serviceDesc = chosenService?.description?.takeIf { it.isNotBlank() }
        ?: provider.bio.ifBlank { MadadStrings.noServicesYetSubtitle.get(lang) }
    val estimatedPricePkr = chosenService?.priceMinPkr?.takeIf { it > 0L } ?: 1500L

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularHeaderIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = MadadStrings.backContentDesc.get(lang),
                        onClick = onBack,
                        testTag = "booking_details_back_btn"
                    )
                    Text(
                        text = MadadStrings.bookingDetailsTitle.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    CircularHeaderIconButton(
                        icon = Icons.Outlined.Share,
                        contentDescription = MadadStrings.shareProviderLabel.get(lang),
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${provider.displayName} ($professionLabel) on MADAD • $areaLabel • ${MadadStrings.formatPkr(estimatedPricePkr, lang)}"
                                )
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(shareIntent, MadadStrings.shareProviderLabel.get(lang)))
                            }
                        },
                        testTag = "booking_details_share_btn"
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                tonalElevation = 2.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (validationError != null) {
                            Text(
                                text = validationError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            onClick = {
                                val trimmed = issueText.trim()
                                if (trimmed.length < 3) {
                                    validationError = MadadStrings.issueRequiredError.get(lang)
                                    return@Button
                                }
                                onContinueToConfirm(
                                    CustomerBookingDraft(
                                        provider = provider,
                                        serviceId = chosenService?.id ?: "standard_visit",
                                        serviceTitle = serviceTitle,
                                        serviceDescription = serviceDesc,
                                        basePricePkr = estimatedPricePkr,
                                        selectedDateLabel = selectedDate,
                                        selectedTimeLabel = selectedTime,
                                        areaId = areaId,
                                        areaLabel = areaLabel,
                                        addressInstructions = initialDraft?.addressInstructions.orEmpty(),
                                        issueDescription = trimmed
                                    )
                                )
                            },
                            shape = RoundedCornerShape(28.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("booking_details_book_now")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(listOf(BrandPrimary, BrandPrimaryBright)),
                                        RoundedCornerShape(28.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = MadadStrings.bookNowCta.get(lang),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Provider Hero Card
                item(key = "hero") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                            MaterialTheme.colorScheme.surface
                                        )
                                    )
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(BrandPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryVisual.icon,
                                    contentDescription = professionLabel,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = provider.displayName,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (provider.verificationStatus == VerificationStatus.VERIFIED.value) {
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = MadadStrings.verifiedBadgeLabel.get(lang),
                                            tint = BrandPrimary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = professionLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = BrandWarning,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = String.format(Locale.US, "%.1f (%d reviews)", provider.ratingAvg, provider.reviewCount),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (provider.available) BrandSecondary.copy(alpha = 0.14f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(if (provider.available) BrandSecondary else MaterialTheme.colorScheme.onSurfaceVariant)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = if (provider.available) MadadStrings.availabilityOnline.get(lang)
                                                else MadadStrings.availabilityOffline.get(lang),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (provider.available) BrandSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (provider.phoneE164.isNotBlank()) {
                                        Surface(
                                            onClick = {
                                                MadadStrings.launchSafeDialer(
                                                    context = context,
                                                    rawPhone = provider.phoneE164,
                                                    unavailableMessage = MadadStrings.phoneUnavailableToast.get(lang)
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = BrandPrimary.copy(alpha = 0.10f),
                                            border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f)),
                                            modifier = Modifier.testTag("booking_details_call_provider")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Call,
                                                    contentDescription = MadadStrings.messageProviderCta.get(lang),
                                                    tint = BrandPrimary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = MadadStrings.messageProviderCta.get(lang),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = BrandPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3 Trust Cards Row
                item(key = "trust_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TrustFeatureTile(
                            icon = Icons.Outlined.VerifiedUser,
                            label = MadadStrings.trustVerifiedLabel.get(lang),
                            modifier = Modifier.weight(1f)
                        )
                        TrustFeatureTile(
                            icon = Icons.Outlined.Bolt,
                            label = MadadStrings.trustFastServiceLabel.get(lang),
                            modifier = Modifier.weight(1f)
                        )
                        TrustFeatureTile(
                            icon = Icons.Outlined.ThumbUp,
                            label = MadadStrings.trustTopRatedLabel.get(lang),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Service Selection (if provider offers services)
                if (servicesState is UiState.Loading) {
                    item(key = "services_loading") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BrandPrimary)
                        }
                    }
                } else if (services.isNotEmpty()) {
                    item(key = "services_picker") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = MadadStrings.selectServiceLabel.get(lang),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                services.forEach { svc ->
                                    val isSelected = svc.id == (chosenService?.id ?: "")
                                    val svcTitle = if (lang == AppLanguage.UR && !svc.titleUr.isNullOrBlank()) svc.titleUr else svc.title
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedServiceId = svc.id },
                                        label = {
                                            Text(
                                                text = "$svcTitle • ${MadadStrings.formatPkr(svc.priceMinPkr, lang)}"
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BrandPrimary,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("service_chip_${svc.id}")
                                    )
                                }
                            }
                        }
                    }
                }

                // Service Details Section
                item(key = "service_details") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = MadadStrings.serviceDetailsTitle.get(lang),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = serviceDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            DetailMetaRow(
                                icon = Icons.Outlined.AccessTime,
                                text = "${MadadStrings.availableTodayPrefix.get(lang)} • ${provider.workingHoursLabel.ifBlank { "9:00 AM - 9:00 PM" }}"
                            )
                            DetailMetaRow(
                                icon = Icons.Outlined.LocationOn,
                                text = areaLabel
                            )
                            DetailMetaRow(
                                icon = Icons.Outlined.LocalOffer,
                                text = "${MadadStrings.formatPkr(estimatedPricePkr, lang)} ${MadadStrings.perVisitSuffix.get(lang)}",
                                highlight = true
                            )
                        }
                    }
                }

                // Describe Issue + Wrapped Quick Chips
                item(key = "describe_issue") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = MadadStrings.describeIssueLabel.get(lang),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val quickSuggestions = listOf(
                            MadadStrings.quickIssueLeak.get(lang),
                            MadadStrings.quickIssueWiring.get(lang),
                            MadadStrings.quickIssueService.get(lang)
                        )
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickSuggestions.forEach { suggestion ->
                                Surface(
                                    onClick = {
                                        issueText = suggestion
                                        validationError = null
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = BrandPrimary.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f))
                                ) {
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrandPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = issueText,
                            onValueChange = {
                                issueText = it
                                validationError = null
                            },
                            placeholder = { Text(MadadStrings.describeIssueHint.get(lang)) },
                            minLines = 1,
                            maxLines = 3,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = BrandPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("booking_issue_input")
                        )
                    }
                }

                // Select Date & Time Row
                item(key = "date_time") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = MadadStrings.selectDateAndTimeLabel.get(lang),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                PickerPillCard(
                                    icon = Icons.Outlined.CalendarToday,
                                    text = selectedDate,
                                    onClick = { showDateMenu = true },
                                    testTag = "booking_date_picker"
                                )
                                DropdownMenu(
                                    expanded = showDateMenu,
                                    onDismissRequest = { showDateMenu = false }
                                ) {
                                    dateOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                selectedDate = option
                                                showDateMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                PickerPillCard(
                                    icon = Icons.Outlined.AccessTime,
                                    text = selectedTime,
                                    onClick = { showTimeMenu = true },
                                    testTag = "booking_time_picker"
                                )
                                DropdownMenu(
                                    expanded = showTimeMenu,
                                    onDismissRequest = { showTimeMenu = false }
                                ) {
                                    timeOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                selectedTime = option
                                                showTimeMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
fun BookingConfirmationScreen(
    lang: AppLanguage,
    draft: CustomerBookingDraft,
    categories: List<ServiceCategory>,
    onBack: () -> Unit,
    onEditDateTime: () -> Unit,
    onOpenAreaPicker: () -> Unit,
    onAddressNotesChange: (String) -> Unit,
    onProceedToPayment: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var showPolicyDialog by remember { mutableStateOf(false) }

    val primaryCategory = categories.firstOrNull { it.id == draft.provider.categoryIds.firstOrNull() }
    val professionLabel = primaryCategory?.let { if (lang == AppLanguage.UR) it.nameUr else it.nameEn }
        ?: MadadStrings.roleProviderLabel.get(lang)
    val categoryVisual = categoryVisualFor(primaryCategory?.iconKey ?: "build")

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularHeaderIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = MadadStrings.backContentDesc.get(lang),
                        onClick = onBack,
                        testTag = "booking_confirm_back_btn"
                    )
                    Text(
                        text = MadadStrings.bookingConfirmationTitle.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    CircularHeaderIconButton(
                        icon = Icons.Outlined.SupportAgent,
                        contentDescription = MadadStrings.bookingPolicyTitle.get(lang),
                        onClick = { showPolicyDialog = true },
                        testTag = "booking_confirm_help_btn"
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                tonalElevation = 2.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(
                            onClick = onProceedToPayment,
                            shape = RoundedCornerShape(28.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("booking_confirm_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(listOf(BrandPrimary, BrandPrimaryBright)),
                                        RoundedCornerShape(28.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = MadadStrings.confirmBookingCta.get(lang),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = MadadStrings.infoSafeFooter.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "confirm_provider_card") {
            // Provider Summary Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(BrandPrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryVisual.icon,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = draft.provider.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (draft.provider.verificationStatus == VerificationStatus.VERIFIED.value) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = professionLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = BrandWarning,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f (%d reviews)", draft.provider.ratingAvg, draft.provider.reviewCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = BrandSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Selected Service Card (soft blue gradient)
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandPrimary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryVisual.icon,
                            contentDescription = null,
                            tint = categoryVisual.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = draft.serviceTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = draft.issueDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = MadadStrings.formatPkr(draft.basePricePkr, lang),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = BrandPrimary
                    )
                }
            }

            // Date & Time Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = MadadStrings.selectDateAndTimeLabel.get(lang),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        TextButton(onClick = onEditDateTime, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                            Text(MadadStrings.editLabel.get(lang), color = BrandPrimary)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${draft.selectedDateLabel} • ${draft.selectedTimeLabel}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Location + Landmark Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BrandPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Home, contentDescription = null, tint = BrandPrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = MadadStrings.areaLocationLabel.get(lang),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = draft.areaLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onOpenAreaPicker) {
                            Text(MadadStrings.editLabel.get(lang), color = BrandPrimary)
                        }
                    }

                    val confirmContext = LocalContext.current
                    OutlinedButton(
                        onClick = {
                            LocationHelper.openAreaOrCoordsInMaps(
                                context = confirmContext,
                                areaId = draft.areaId,
                                label = draft.areaLabel
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_open_maps_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Map,
                            contentDescription = null,
                            tint = BrandSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = MadadStrings.openInMapsBtn.get(lang),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = BrandSecondary
                        )
                    }

                    OutlinedTextField(
                        value = draft.addressInstructions,
                        onValueChange = { if (it.length <= 200) onAddressNotesChange(it) },
                        label = { Text(MadadStrings.addressNotesLabel.get(lang)) },
                        placeholder = { Text(MadadStrings.addressNotesHint.get(lang)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_confirm_address_input")
                    )
                }
            }

            // Fee Breakdown Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(MadadStrings.serviceFeeLabel.get(lang), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(MadadStrings.formatPkr(draft.basePricePkr, lang), fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(MadadStrings.platformFeeLabel.get(lang), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(MadadStrings.freeLabel.get(lang), color = BrandSecondary, fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = MadadStrings.totalAmountLabel.get(lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = MadadStrings.formatPkr(draft.basePricePkr, lang),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = BrandPrimary
                        )
                    }
                }
                }
                }

                item(key = "confirm_bottom_spacer") {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }

    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPolicyDialog = false },
            title = { Text(MadadStrings.bookingPolicyTitle.get(lang), fontWeight = FontWeight.Bold) },
            text = { Text(MadadStrings.bookingPolicyBody.get(lang)) },
            confirmButton = {
                TextButton(onClick = { showPolicyDialog = false }) {
                    Text(MadadStrings.closeBtn.get(lang))
                }
            }
        )
    }
}

@Composable
fun CircularHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TrustFeatureTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BrandPrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DetailMetaRow(
    icon: ImageVector,
    text: String,
    highlight: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlight) BrandPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (highlight) BrandPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun PickerPillCard(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
