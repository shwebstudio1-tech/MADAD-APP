package com.example.ui.home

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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.model.Review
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
    val priceRangeLabel: String = "",
    val selectedDateLabel: String,
    val selectedTimeLabel: String,
    val areaId: String,
    val areaLabel: String,
    val addressInstructions: String,
    val issueDescription: String,
    val idempotencyKey: String = "bk_${System.currentTimeMillis()}_${provider.userId.ifBlank { provider.id }.take(8)}"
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
    onOpenDirectChat: () -> Unit = {},
    reviews: List<Review> = emptyList(),
    onRetryServices: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val services = (servicesState as? UiState.Success)?.data.orEmpty()

    val primaryCategory = categories.firstOrNull { it.id == provider.categoryIds.firstOrNull() }
    val professionLabel = primaryCategory?.localizedName(lang)
        ?: provider.categoryIds.firstOrNull()?.replace('_', ' ')?.replaceFirstChar { it.uppercase() }
        ?: MadadStrings.roleProviderLabel.get(lang)
    val categoryVisual = categoryVisualFor(primaryCategory?.iconKey ?: "build")

    val resolvedArea = areas.firstOrNull { it.id == selectedAreaId }
        ?: areas.firstOrNull { provider.coverageAreaIds.contains(it.id) }
    val areaId = resolvedArea?.id ?: selectedAreaId.ifBlank { provider.coverageAreaIds.firstOrNull().orEmpty() }
    val areaLabel = resolvedArea?.let {
        "${it.localizedName(lang)}, ${com.example.core.LocationHelper.cityDisplayName(it.city, lang)}"
    } ?: MadadStrings.defaultCityMardan.get(lang)

    var selectedServiceId by rememberSaveable(provider.id) {
        mutableStateOf(initialDraft?.serviceId.orEmpty())
    }
    var issueText by rememberSaveable(provider.id) {
        mutableStateOf(initialDraft?.issueDescription.orEmpty())
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(services) {
        if (services.isNotEmpty() && services.none { it.id == selectedServiceId }) {
            selectedServiceId = services.first().id
        }
    }

    val chosenService = services.firstOrNull { it.id == selectedServiceId } ?: services.firstOrNull()
    val serviceTitle = chosenService?.let {
        if (lang.isRtl && !it.titleUr.isNullOrBlank()) it.titleUr else it.title
    } ?: MadadStrings.standardVisitTitle.get(lang)
    val serviceDesc = chosenService?.description?.takeIf { it.isNotBlank() }
        ?: provider.bio.ifBlank { MadadStrings.noServicesYetSubtitle.get(lang) }
    val estimatedPricePkr = chosenService?.priceMinPkr ?: (provider.minRatePkr ?: 0L).coerceAtLeast(0L)
    val maxEstimatePkr = chosenService?.priceMaxPkr ?: (provider.maxRatePkr ?: estimatedPricePkr).coerceAtLeast(estimatedPricePkr)
    val rateDisplayLabel = when {
        chosenService != null && chosenService.priceType == "QUOTE_REQUIRED" ->
            MadadStrings.quoteAfterInspectionLabel.get(lang)
        estimatedPricePkr > 0L && maxEstimatePkr > estimatedPricePkr ->
            "${MadadStrings.formatPkr(estimatedPricePkr, lang)} – ${MadadStrings.formatPkr(maxEstimatePkr, lang)}"
        estimatedPricePkr > 0L ->
            "${MadadStrings.startingFromPrefix.get(lang)} ${MadadStrings.formatPkr(estimatedPricePkr, lang)}"
        else ->
            MadadStrings.quoteAfterInspectionLabel.get(lang)
    }
    val publicPhone = provider.publicContactPhone()
    val canProceedToBook = chosenService != null && servicesState is UiState.Success && areaId.isNotBlank()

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
                    Spacer(modifier = Modifier.size(48.dp))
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
                                if (!canProceedToBook) {
                                    validationError = MadadStrings.noServicesYetSubtitle.get(lang)
                                    return@Button
                                }
                                val trimmed = issueText.trim()
                                if (trimmed.length < 3) {
                                    validationError = MadadStrings.issueRequiredError.get(lang)
                                    return@Button
                                }
                                onContinueToConfirm(
                                    CustomerBookingDraft(
                                        provider = provider,
                                        serviceId = chosenService!!.id,
                                        serviceTitle = serviceTitle,
                                        serviceDescription = serviceDesc,
                                        basePricePkr = estimatedPricePkr,
                                        priceRangeLabel = rateDisplayLabel,
                                        selectedDateLabel = initialDraft?.selectedDateLabel.orEmpty(),
                                        selectedTimeLabel = initialDraft?.selectedTimeLabel.orEmpty(),
                                        areaId = areaId,
                                        areaLabel = areaLabel,
                                        addressInstructions = initialDraft?.addressInstructions.orEmpty(),
                                        issueDescription = trimmed,
                                        idempotencyKey = initialDraft?.idempotencyKey
                                            ?: "bk_${System.currentTimeMillis()}_${provider.userId.ifBlank { provider.id }.take(8)}"
                                    )
                                )
                            },
                            enabled = canProceedToBook,
                            shape = RoundedCornerShape(28.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                            ),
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
                                            tint = BrandSecondary,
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

                // Trust Cards Row — Verified & Top Rated only shown when actually earned / admin-approved
                val isProviderVerified = provider.verificationStatus == VerificationStatus.VERIFIED.value
                val isProviderPending = provider.verificationStatus == VerificationStatus.PENDING.value
                val isTopRated = provider.reviewCount > 0L && provider.ratingAvg >= 4.0
                if (isProviderVerified || isTopRated || isProviderPending) {
                    item(key = "trust_row") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (isProviderVerified) {
                                TrustFeatureTile(
                                    icon = Icons.Outlined.VerifiedUser,
                                    label = MadadStrings.trustVerifiedLabel.get(lang),
                                    modifier = Modifier.weight(1f)
                                )
                            } else if (isProviderPending) {
                                TrustFeatureTile(
                                    icon = Icons.Outlined.AccessTime,
                                    label = MadadStrings.statusPendingReview.get(lang),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            TrustFeatureTile(
                                icon = Icons.Outlined.Bolt,
                                label = MadadStrings.trustFastServiceLabel.get(lang),
                                modifier = Modifier.weight(1f)
                            )
                            if (isTopRated) {
                                TrustFeatureTile(
                                    icon = Icons.Outlined.ThumbUp,
                                    label = MadadStrings.trustTopRatedLabel.get(lang),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Direct Call & In-App Direct Msg contact buttons
                item(key = "direct_contact_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!publicPhone.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = {
                                    MadadStrings.launchSafeDialer(
                                        context = context,
                                        rawPhone = publicPhone,
                                        unavailableMessage = MadadStrings.phoneUnavailableToast.get(lang)
                                    )
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("booking_details_call_btn")
                            ) {
                                Text(
                                    text = MadadStrings.callProviderCta.get(lang),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Button(
                            onClick = onOpenDirectChat,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("booking_details_direct_msg_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = MadadStrings.directMsgCta.get(lang),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
                } else if (servicesState is UiState.Error) {
                    item(key = "services_error") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = servicesState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = onRetryServices,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(MadadStrings.retryBtn.get(lang))
                                }
                            }
                        }
                    }
                } else if (services.isEmpty()) {
                    item(key = "services_empty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = MadadStrings.noServicesYetSubtitle.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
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
                                text = "${MadadStrings.estimatedRateLabel.get(lang)}: $rateDisplayLabel",
                                highlight = true
                            )
                            Text(
                                text = MadadStrings.payDirectlyOnVisitNote.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                        val cur = issueText.trim()
                                        issueText = if (cur.isEmpty()) suggestion
                                        else if (cur.contains(suggestion, ignoreCase = true)) cur
                                        else "$cur, $suggestion".take(300)
                                        validationError = null
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = BrandPrimary.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f)),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrandPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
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

                // Ratings & Reviews Card
                item(key = "provider_reviews") {
                    val effectiveAvg = if (reviews.isNotEmpty()) {
                        reviews.map { it.rating.toDouble() }.average()
                    } else {
                        provider.ratingAvg
                    }
                    val effectiveCount = if (reviews.isNotEmpty()) {
                        maxOf(reviews.size.toLong(), provider.reviewCount)
                    } else {
                        provider.reviewCount
                    }
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_details_reviews_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = MadadStrings.reviewsRatingsTitle.get(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BrandWarning.copy(alpha = 0.14f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = BrandWarning,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = String.format(Locale.US, "%.1f (%d)", effectiveAvg, effectiveCount),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                val filledStars = effectiveAvg.toInt().coerceIn(0, 5)
                                repeat(5) { idx ->
                                    Icon(
                                        imageVector = if (idx < filledStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = null,
                                        tint = BrandWarning,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (effectiveCount > 0) {
                                        String.format(Locale.US, "%d reviews", effectiveCount)
                                    } else {
                                        MadadStrings.noReviewsYet.get(lang)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (reviews.isNotEmpty()) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                reviews.take(3).forEachIndexed { index, rev ->
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = rev.customerName.ifBlank { "Customer" },
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                                val r = rev.rating.toInt().coerceIn(1, 5)
                                                repeat(5) { s ->
                                                    Icon(
                                                        imageVector = if (s < r) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                                        contentDescription = null,
                                                        tint = BrandWarning,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                        if (rev.comment.isNotBlank()) {
                                            Text(
                                                text = rev.comment,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (index < reviews.take(3).lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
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
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "confirm_provider_card") {
                    // Provider Summary Card (clearly labeled, soft blue tint, single green verified badge)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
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
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrandPrimary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = MadadStrings.roleProviderLabel.get(lang).uppercase(Locale.US),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = BrandPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(BrandPrimary.copy(alpha = 0.16f)),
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
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = draft.provider.displayName,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 17.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (draft.provider.verificationStatus == VerificationStatus.VERIFIED.value) {
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = MadadStrings.verifiedBadgeLabel.get(lang),
                                                tint = BrandSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = professionLabel,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = BrandPrimary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = BrandWarning,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = String.format(Locale.US, "%.1f (%d reviews)", draft.provider.ratingAvg, draft.provider.reviewCount),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "confirm_service_card") {
                    // Selected Service Card (clean white card, distinct green/teal accent label)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BrandSecondary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = MadadStrings.selectServiceLabel.get(lang).uppercase(Locale.US),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = BrandSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(BrandSecondary.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = categoryVisual.icon,
                                        contentDescription = null,
                                        tint = BrandSecondary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = draft.serviceTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp
                                        ),
                                        color = BrandPrimary
                                    )
                                    Text(
                                        text = draft.issueDescription,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BrandPrimary.copy(alpha = 0.10f)
                                ) {
                                    Text(
                                        text = MadadStrings.formatPkr(draft.basePricePkr, lang),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = BrandPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "confirm_location_card") {
                    // Location + Landmark Card (uses in-app Location Picker & Map)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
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
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = draft.areaLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = onOpenAreaPicker) {
                                    Text(
                                        text = MadadStrings.editLabel.get(lang),
                                        color = BrandPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onOpenAreaPicker,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("confirm_pick_location_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Map,
                                    contentDescription = null,
                                    tint = BrandSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = MadadStrings.pickOnMapBtn.get(lang),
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
                }

                item(key = "confirm_fee_card") {
                    // Fee Breakdown Card
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(MadadStrings.serviceFeeLabel.get(lang), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(MadadStrings.formatPkr(draft.basePricePkr, lang), fontWeight = FontWeight.SemiBold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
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
