package com.example.ui.provider

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HomeRepairService
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Plumbing
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.core.LocationHelper
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.MadadStrings
import com.example.data.firebase.UiState
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.MardanArea
import com.example.data.model.PriceType
import com.example.data.model.ProviderProfile
import com.example.data.model.ProviderService
import com.example.data.model.Review
import com.example.data.model.ServiceCategory
import com.example.data.model.VerificationStatus
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryBright
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWarning
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun ProviderDashboardScreen(
    lang: AppLanguage,
    provider: ProviderProfile,
    categories: List<ServiceCategory>,
    areas: List<MardanArea>,
    bookingsState: UiState<List<Booking>>,
    unreadNotificationCount: Int,
    onSwitchToCustomer: () -> Unit,
    onOpenNotifications: () -> Unit,
    onToggleAvailability: (Boolean) -> Unit,
    onOpenBookingsTab: () -> Unit,
    onOpenWalletTab: () -> Unit = {},
    onOpenServicesOverlay: () -> Unit = {},
    onOpenAddService: () -> Unit,
    onOpenKycVerification: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenAvailability: () -> Unit = {},
    onBookingTransition: (booking: Booking, newStatus: BookingStatus, note: String, proposedAtText: String?) -> Unit,
    onOpenChat: (Booking) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val avatarBitmap by produceState<ImageBitmap?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            val opts = BitmapFactory.Options().apply {
                inSampleSize = 3
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(
                context.resources,
                R.drawable.home_technician_hero_1796841852888,
                opts
            )?.asImageBitmap()
        }
    }

    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val completedEarnings = bookings
        .filter { it.status == BookingStatus.COMPLETED.value }
        .sumOf { it.estimatedPricePkr }

    val primaryCategory = categories.firstOrNull { it.id in provider.categoryIds }?.let {
        if (lang == AppLanguage.UR) it.nameUr else it.nameEn
    } ?: MadadStrings.navServices.get(lang)
    val primaryArea = areas.firstOrNull { it.id in provider.coverageAreaIds }?.let {
        val areaName = if (lang == AppLanguage.UR) it.nameUr else it.nameEn
        "$areaName, ${com.example.core.LocationHelper.cityDisplayName(it.city, lang)}"
    } ?: MadadStrings.defaultCityMardan.get(lang)

    val verificationStatus = VerificationStatus.fromRaw(provider.verificationStatus)
    val isProfileInfoComplete = provider.displayName.trim().length >= 2 &&
        provider.categoryIds.isNotEmpty() &&
        provider.coverageAreaIds.isNotEmpty() &&
        provider.bio.trim().isNotBlank()
    val isPubliclyVisible = provider.status == com.example.data.model.AccountStatus.ACTIVE.value &&
        verificationStatus == VerificationStatus.VERIFIED &&
        isProfileInfoComplete
    var proposeDialogBooking by remember { mutableStateOf<Booking?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
            // Top Bar: Switch to Customer + Notifications
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onSwitchToCustomer,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("provider_switch_to_customer_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SwapHoriz,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = MadadStrings.switchToCustomerLabel.get(lang),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Surface(
                    onClick = onOpenNotifications,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("provider_notifications_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = MadadStrings.notificationsTitle.get(lang),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(26.dp)
                        )
                        if (unreadNotificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 7.dp, end = 7.dp)
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(BrandError),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = unreadNotificationCount.coerceAtMost(9).toString(),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Provider Identity Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(72.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = BrandPrimary.copy(alpha = 0.14f),
                        border = BorderStroke(2.dp, BrandPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val bmp = avatarBitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = provider.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    if (verificationStatus == VerificationStatus.VERIFIED) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = MadadStrings.statusVerified.get(lang),
                            tint = BrandSecondary,
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.BottomEnd)
                                .background(MaterialTheme.colorScheme.background, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = provider.displayName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        VerificationStatusChip(status = verificationStatus, lang = lang)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$primaryCategory • $primaryArea",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = BrandWarning,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f (%d)", provider.ratingAvg, provider.reviewCount),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            if (!isPubliclyVisible) {
                val isPending = verificationStatus == VerificationStatus.PENDING
                val isRejected = verificationStatus == VerificationStatus.REJECTED ||
                    verificationStatus == VerificationStatus.MORE_INFO_NEEDED
                val accent = when {
                    isRejected -> MaterialTheme.colorScheme.error
                    isPending -> BrandPrimary
                    else -> BrandWarning
                }
                val warnTitle = when {
                    !isProfileInfoComplete -> MadadStrings.providerIncompleteInfoTitle.get(lang)
                    isPending -> MadadStrings.providerHiddenPendingTitle.get(lang)
                    else -> MadadStrings.providerHiddenUnverifiedTitle.get(lang)
                }
                val warnBody = when {
                    !isProfileInfoComplete -> MadadStrings.providerIncompleteInfoBody.get(lang)
                    isPending -> MadadStrings.providerHiddenPendingBody.get(lang)
                    isRejected && !provider.verificationNote.isNullOrBlank() -> provider.verificationNote!!
                    else -> MadadStrings.providerHiddenUnverifiedBody.get(lang)
                }
                val ctaLabel = when {
                    !isProfileInfoComplete -> MadadStrings.completeProfileCta.get(lang)
                    isPending -> MadadStrings.viewStatusCta.get(lang)
                    else -> MadadStrings.requestVerificationCta.get(lang)
                }
                val ctaAction: () -> Unit = when {
                    !isProfileInfoComplete -> onOpenEditProfile
                    else -> onOpenKycVerification
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.10f)),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("provider_hidden_warning_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isPending) Icons.Outlined.Schedule else Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = warnTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accent
                                )
                                Text(
                                    text = warnBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = ctaAction,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("provider_hidden_warning_cta")
                        ) {
                            Text(
                                text = ctaLabel,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 3-Metric Stat Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    DashboardStatColumn(
                        icon = Icons.Outlined.CalendarToday,
                        iconTint = BrandPrimary,
                        valueText = bookings.size.toString(),
                        labelText = MadadStrings.totalBookingsLabel.get(lang),
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatColumn(
                        icon = Icons.Rounded.Star,
                        iconTint = BrandWarning,
                        valueText = String.format(Locale.US, "%.1f", provider.ratingAvg),
                        labelText = MadadStrings.ratingStatLabel.get(lang),
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatColumn(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconTint = BrandPrimary,
                        valueText = MadadStrings.formatPkr(completedEarnings, lang),
                        labelText = MadadStrings.earningsStatLabel.get(lang),
                        modifier = Modifier.weight(1.1f)
                    )
                }
            }

            // Blue Availability Promo Banner (tap to open full Availability & Schedule screen)
            Surface(
                onClick = onOpenAvailability,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("provider_availability_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(BrandPrimaryBright, BrandPrimary))
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Campaign,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = MadadStrings.getMoreBookingsTitle.get(lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = if (!isPubliclyVisible) {
                                MadadStrings.providerHiddenStatusLine.get(lang)
                            } else if (provider.available) {
                                "${MadadStrings.availabilityOnline.get(lang)} • ${MadadStrings.keepProfileActiveSubtitle.get(lang)}"
                            } else {
                                MadadStrings.availabilityOffline.get(lang)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Switch(
                        checked = provider.available,
                        onCheckedChange = onToggleAvailability,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BrandSecondary,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color.White.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.testTag("provider_availability_switch")
                    )
                }
            }

            // Quick Actions Section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = MadadStrings.quickActionsTitle.get(lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Outlined.CalendarToday,
                        label = MadadStrings.actionMyBookings.get(lang),
                        onClick = onOpenBookingsTab,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qa_my_bookings")
                    )
                    QuickActionTile(
                        icon = Icons.Outlined.HomeRepairService,
                        label = MadadStrings.navServices.get(lang),
                        onClick = onOpenServicesOverlay,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qa_my_services")
                    )
                    QuickActionTile(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        label = MadadStrings.actionWallet.get(lang),
                        onClick = onOpenWalletTab,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qa_wallet")
                    )
                    QuickActionTile(
                        icon = Icons.Outlined.VerifiedUser,
                        label = MadadStrings.actionVerifyKyc.get(lang),
                        onClick = onOpenKycVerification,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("qa_verify_kyc")
                    )
                }
            }

            // Recent Bookings Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = MadadStrings.recentBookingsTitle.get(lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = onOpenBookingsTab,
                    modifier = Modifier.testTag("provider_view_all_bookings")
                ) {
                    Text(
                        text = MadadStrings.viewAll.get(lang),
                        color = BrandPrimary,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            when (bookingsState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BrandPrimary)
                    }
                }

                is UiState.Error -> {
                    Text(
                        text = bookingsState.message,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                is UiState.Success -> {
                    if (bookings.isEmpty()) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = MadadStrings.noProviderBookingsTitle.get(lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = MadadStrings.noProviderBookingsSubtitle.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        bookings.take(3).forEach { booking ->
                            ProviderBookingCard(
                                booking = booking,
                                lang = lang,
                                onViewDetails = { onOpenChat(booking) },
                                onAccept = {
                                    onBookingTransition(booking, BookingStatus.ACCEPTED, "Booking accepted", null)
                                },
                                onDecline = {
                                    onBookingTransition(booking, BookingStatus.DECLINED, "Provider unavailable", null)
                                },
                                onProposeTime = { proposeDialogBooking = booking },
                                onStartJob = {
                                    onBookingTransition(booking, BookingStatus.IN_PROGRESS, "Work started", null)
                                },
                                onCompleteJob = {
                                    onBookingTransition(booking, BookingStatus.COMPLETED, "Job completed", null)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    val dialogTarget = proposeDialogBooking
    if (dialogTarget != null) {
        ProposeTimeDialog(
            lang = lang,
            initialTime = dialogTarget.proposedAtText ?: dialogTarget.preferredAtText,
            onDismiss = { proposeDialogBooking = null },
            onConfirm = { newTime ->
                onBookingTransition(
                    dialogTarget,
                    BookingStatus.TIME_PROPOSED,
                    "Proposed time: $newTime",
                    newTime
                )
                proposeDialogBooking = null
            }
        )
    }
}

@Composable
private fun VerificationStatusChip(
    status: VerificationStatus,
    lang: AppLanguage
) {
    val (label, bg, fg) = when (status) {
        VerificationStatus.VERIFIED -> Triple(
            MadadStrings.statusVerified.get(lang),
            BrandPrimary.copy(alpha = 0.14f),
            BrandPrimary
        )
        VerificationStatus.PENDING -> Triple(
            MadadStrings.statusPendingReview.get(lang),
            BrandWarning.copy(alpha = 0.16f),
            BrandWarning
        )
        VerificationStatus.REJECTED,
        VerificationStatus.MORE_INFO_NEEDED -> Triple(
            MadadStrings.statusRejected.get(lang),
            BrandError.copy(alpha = 0.14f),
            BrandError
        )
        VerificationStatus.UNVERIFIED -> Triple(
            MadadStrings.statusUnverified.get(lang),
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (status == VerificationStatus.VERIFIED) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = fg
            )
        }
    }
}

@Composable
private fun DashboardStatColumn(
    icon: ImageVector,
    iconTint: Color,
    valueText: String,
    labelText: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = labelText,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
            .heightIn(min = 90.dp)
            .minimumInteractiveComponentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BrandPrimary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = BrandPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    lineHeight = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderBookingsTabScreen(
    lang: AppLanguage,
    areas: List<MardanArea> = emptyList(),
    bookingsState: UiState<List<Booking>>,
    reviews: List<Review> = emptyList(),
    onBackToDashboard: () -> Unit = {},
    onBookingTransition: (booking: Booking, newStatus: BookingStatus, note: String, proposedAtText: String?) -> Unit,
    onOpenChat: (Booking) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var statusFilter by rememberSaveable { mutableStateOf("ALL") }
    var selectedAreaFilterId by rememberSaveable { mutableStateOf("") }
    var showAreaFilterSheet by remember { mutableStateOf(false) }
    var detailsBooking by remember { mutableStateOf<Booking?>(null) }
    var updateStatusBooking by remember { mutableStateOf<Booking?>(null) }
    var reviewDialogBooking by remember { mutableStateOf<Booking?>(null) }
    var proposeDialogBooking by remember { mutableStateOf<Booking?>(null) }

    val allBookings = (bookingsState as? UiState.Success)?.data.orEmpty()
    val pendingCount = remember(allBookings) {
        allBookings.count {
            it.status == BookingStatus.REQUESTED.value || it.status == BookingStatus.TIME_PROPOSED.value
        }
    }
    val inProgressCount = remember(allBookings) {
        allBookings.count {
            it.status == BookingStatus.ACCEPTED.value || it.status == BookingStatus.IN_PROGRESS.value
        }
    }
    val completedCount = remember(allBookings) {
        allBookings.count { it.status == BookingStatus.COMPLETED.value }
    }

    val filtered = remember(allBookings, statusFilter, selectedAreaFilterId) {
        allBookings.filter { booking ->
            val matchesStatus = when (statusFilter) {
                "PENDING" -> booking.status == BookingStatus.REQUESTED.value ||
                    booking.status == BookingStatus.TIME_PROPOSED.value
                "IN_PROGRESS" -> booking.status == BookingStatus.ACCEPTED.value ||
                    booking.status == BookingStatus.IN_PROGRESS.value
                "COMPLETED" -> booking.status == BookingStatus.COMPLETED.value
                else -> true
            }
            val matchesArea = selectedAreaFilterId.isBlank() || booking.areaId == selectedAreaFilterId
            matchesStatus && matchesArea
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBackToDashboard,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bookings_back_button")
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
                        text = MadadStrings.bookingManagementTitle.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Surface(
                        onClick = { showAreaFilterSheet = true },
                        shape = CircleShape,
                        color = if (selectedAreaFilterId.isNotBlank()) BrandPrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bookings_filter_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = MadadStrings.filterBookingsTitle.get(lang),
                                tint = if (selectedAreaFilterId.isNotBlank()) BrandPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chips = listOf(
                        "ALL" to "${MadadStrings.allCategoriesOption.get(lang)} (${allBookings.size})",
                        "PENDING" to "${MadadStrings.statusFilterPending.get(lang)} ($pendingCount)",
                        "IN_PROGRESS" to "${MadadStrings.statusFilterInProgress.get(lang)} ($inProgressCount)",
                        "COMPLETED" to "${MadadStrings.statusFilterCompleted.get(lang)} ($completedCount)"
                    )
                    items(chips, key = { it.first }) { (key, label) ->
                        val selected = statusFilter == key
                        Surface(
                            onClick = { statusFilter = key },
                            shape = RoundedCornerShape(22.dp),
                            color = if (selected) BrandPrimary else MaterialTheme.colorScheme.surface,
                            shadowElevation = if (selected) 3.dp else 1.dp,
                            border = BorderStroke(
                                1.dp,
                                if (selected) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("bookings_chip_${key.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            when (bookingsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = BrandPrimary)
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        Text(text = bookingsState.message, color = MaterialTheme.colorScheme.error)
                    }
                }

                is UiState.Success -> {
                    if (filtered.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = MadadStrings.noProviderBookingsTitle.get(lang),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = MadadStrings.noProviderBookingsSubtitle.get(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { booking ->
                            ProviderBookingCard(
                                booking = booking,
                                lang = lang,
                                onViewDetails = { detailsBooking = booking },
                                onAccept = {
                                    onBookingTransition(booking, BookingStatus.ACCEPTED, "Booking accepted", null)
                                },
                                onOpenUpdateStatus = { updateStatusBooking = booking },
                                onViewReview = { reviewDialogBooking = booking },
                                onDecline = {
                                    onBookingTransition(booking, BookingStatus.DECLINED, "Provider unavailable", null)
                                },
                                onProposeTime = { proposeDialogBooking = booking },
                                onStartJob = {
                                    onBookingTransition(booking, BookingStatus.IN_PROGRESS, "Work started", null)
                                },
                                onCompleteJob = {
                                    onBookingTransition(booking, BookingStatus.COMPLETED, "Job completed", null)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAreaFilterSheet) {
        var areaSearchQuery by remember { mutableStateOf("") }
        val filteredSheetAreas = remember(areas, areaSearchQuery) {
            if (areaSearchQuery.isBlank()) areas
            else areas.filter { LocationHelper.areaMatchesQuery(it, areaSearchQuery) }
        }
        ModalBottomSheet(onDismissRequest = { showAreaFilterSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = MadadStrings.filterBookingsTitle.get(lang),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                OutlinedTextField(
                    value = areaSearchQuery,
                    onValueChange = { areaSearchQuery = it },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (areaSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { areaSearchQuery = "" }) {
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
                        .testTag("provider_bookings_area_search_input")
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (areaSearchQuery.isBlank()) {
                        item(key = "all_areas_filter") {
                            Surface(
                                onClick = {
                                    selectedAreaFilterId = ""
                                    showAreaFilterSheet = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selectedAreaFilterId.isBlank()) BrandPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = MadadStrings.allAreasFilterLabel.get(lang),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (selectedAreaFilterId.isBlank()) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (selectedAreaFilterId.isBlank()) BrandPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                    if (filteredSheetAreas.isEmpty()) {
                        item(key = "empty_filter_areas") {
                            Text(
                                text = MadadStrings.noMatchingLocationsLabel.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    } else {
                        items(filteredSheetAreas, key = { it.id }) { area ->
                            val chosen = selectedAreaFilterId == area.id
                            val areaLabel = if (lang == AppLanguage.UR) area.nameUr else area.nameEn
                            val cityLabel = LocationHelper.cityDisplayName(area.city, lang)
                            Surface(
                                onClick = {
                                    selectedAreaFilterId = area.id
                                    showAreaFilterSheet = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (chosen) BrandPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = areaLabel,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = if (chosen) BrandPrimary else MaterialTheme.colorScheme.onSurface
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
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    val detailsTarget = detailsBooking
    if (detailsTarget != null) {
        ModalBottomSheet(onDismissRequest = { detailsBooking = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = MadadStrings.bookingDetailsTitle.get(lang),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "#${detailsTarget.id.take(20)} • ${detailsTarget.serviceTitle}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = BrandPrimary
                )
                DetailRow(MadadStrings.customerLabel.get(lang), detailsTarget.customerName)
                if (detailsTarget.customerPhone.isNotBlank()) {
                    DetailRow(MadadStrings.customerPhoneLabel.get(lang), detailsTarget.customerPhone)
                }
                DetailRow(MadadStrings.areaLocationLabel.get(lang), detailsTarget.areaLabel)
                DetailRow(
                    MadadStrings.scheduledTimeLabel.get(lang),
                    detailsTarget.proposedAtText ?: detailsTarget.preferredAtText
                )
                DetailRow(
                    MadadStrings.estimatedAmountLabel.get(lang),
                    MadadStrings.formatPkr(detailsTarget.estimatedPricePkr, lang)
                )
                if (detailsTarget.issueDescription.isNotBlank()) {
                    DetailRow(MadadStrings.issueDescriptionLabel.get(lang), detailsTarget.issueDescription)
                }
                Spacer(modifier = Modifier.height(4.dp))
                when (detailsTarget.status) {
                    BookingStatus.REQUESTED.value -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onBookingTransition(detailsTarget, BookingStatus.DECLINED, "Provider unavailable", null)
                                    detailsBooking = null
                                },
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(MadadStrings.declineBookingBtn.get(lang), color = BrandError)
                            }
                            Button(
                                onClick = {
                                    onBookingTransition(detailsTarget, BookingStatus.ACCEPTED, "Booking accepted", null)
                                    detailsBooking = null
                                },
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(MadadStrings.acceptRequestBtn.get(lang))
                            }
                        }
                    }
                    BookingStatus.ACCEPTED.value -> {
                        Button(
                            onClick = {
                                onBookingTransition(detailsTarget, BookingStatus.IN_PROGRESS, "Work started", null)
                                detailsBooking = null
                            },
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(MadadStrings.startJobBtn.get(lang))
                        }
                    }
                    BookingStatus.IN_PROGRESS.value -> {
                        Button(
                            onClick = {
                                onBookingTransition(detailsTarget, BookingStatus.COMPLETED, "Job completed", null)
                                detailsBooking = null
                            },
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(MadadStrings.completeJobBtn.get(lang))
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        detailsBooking = null
                        onOpenChat(detailsTarget)
                    },
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(MadadStrings.chatNowCta.get(lang), color = BrandPrimary)
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    val statusTarget = updateStatusBooking
    if (statusTarget != null) {
        ModalBottomSheet(onDismissRequest = { updateStatusBooking = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = MadadStrings.updateBookingStatusTitle.get(lang),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "${statusTarget.serviceTitle} • ${statusTarget.customerName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                when (statusTarget.status) {
                    BookingStatus.ACCEPTED.value -> {
                        Button(
                            onClick = {
                                onBookingTransition(statusTarget, BookingStatus.IN_PROGRESS, "Work started", null)
                                updateStatusBooking = null
                            },
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(MadadStrings.startJobBtn.get(lang))
                        }
                        OutlinedButton(
                            onClick = {
                                onBookingTransition(statusTarget, BookingStatus.CANCELLED, "Booking cancelled", null)
                                updateStatusBooking = null
                            },
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(MadadStrings.declineBookingBtn.get(lang), color = BrandError)
                        }
                    }
                    BookingStatus.IN_PROGRESS.value -> {
                        Button(
                            onClick = {
                                onBookingTransition(statusTarget, BookingStatus.COMPLETED, "Job completed", null)
                                updateStatusBooking = null
                            },
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(MadadStrings.completeJobBtn.get(lang))
                        }
                    }
                    else -> {
                        OutlinedButton(
                            onClick = {
                                proposeDialogBooking = statusTarget
                                updateStatusBooking = null
                            },
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(MadadStrings.proposeTimeBtn.get(lang))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    val reviewTarget = reviewDialogBooking
    if (reviewTarget != null) {
        AlertDialog(
            onDismissRequest = { reviewDialogBooking = null },
            title = { Text(MadadStrings.reviewDialogTitle.get(lang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${reviewTarget.customerName} • ${reviewTarget.serviceTitle}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    val matchingReview = remember(reviews, reviewTarget.id) {
                        reviews.firstOrNull { it.bookingId == reviewTarget.id }
                    }
                    if (matchingReview != null) {
                        val stars = matchingReview.rating.coerceIn(1L, 5L).toInt()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            repeat(5) { idx ->
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (idx < stars) BrandWarning else MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$stars.0",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        if (matchingReview.comment.isNotBlank()) {
                            Text(
                                text = "\"${matchingReview.comment}\"",
                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic)
                            )
                        }
                    } else {
                        Text(
                            text = MadadStrings.reviewPendingNote.get(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { reviewDialogBooking = null }) {
                    Text(MadadStrings.closeBtn.get(lang))
                }
            }
        )
    }

    val target = proposeDialogBooking
    if (target != null) {
        ProposeTimeDialog(
            lang = lang,
            initialTime = target.proposedAtText ?: target.preferredAtText,
            onDismiss = { proposeDialogBooking = null },
            onConfirm = { newTime ->
                onBookingTransition(
                    target,
                    BookingStatus.TIME_PROPOSED,
                    "Proposed time: $newTime",
                    newTime
                )
                proposeDialogBooking = null
            }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.6f)
        )
    }
}

@Composable
private fun ProviderBookingCard(
    booking: Booking,
    lang: AppLanguage,
    onViewDetails: () -> Unit = {},
    onAccept: () -> Unit,
    onOpenUpdateStatus: (() -> Unit)? = null,
    onViewReview: (() -> Unit)? = null,
    onDecline: () -> Unit,
    onProposeTime: () -> Unit,
    onStartJob: () -> Unit,
    onCompleteJob: () -> Unit
) {
    val (statusLabel, statusColor) = when (booking.status) {
        BookingStatus.REQUESTED.value -> MadadStrings.statusFilterPending.get(lang) to BrandPrimary
        BookingStatus.TIME_PROPOSED.value -> MadadStrings.statusTimeProposedLabel.get(lang) to BrandWarning
        BookingStatus.ACCEPTED.value -> MadadStrings.statusAcceptedLabel.get(lang) to BrandPrimaryBright
        BookingStatus.IN_PROGRESS.value -> MadadStrings.statusFilterInProgress.get(lang) to BrandSecondary
        BookingStatus.COMPLETED.value -> MadadStrings.statusFilterCompleted.get(lang) to Color(0xFF7C4DFF)
        BookingStatus.DECLINED.value, BookingStatus.CANCELLED.value -> MadadStrings.statusDeclinedLabel.get(lang) to BrandError
        else -> booking.status to BrandPrimary
    }

    val serviceLower = booking.serviceTitle.lowercase()
    val leadingIcon = when {
        serviceLower.contains("electr") || serviceLower.contains("wiring") || serviceLower.contains("solar") -> Icons.Outlined.Bolt
        serviceLower.contains("tap") || serviceLower.contains("motor") || serviceLower.contains("pipe") -> Icons.Outlined.Plumbing
        serviceLower.contains("plumb") || serviceLower.contains("home") -> Icons.Outlined.Home
        else -> Icons.Outlined.Build
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewDetails)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BrandPrimary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${booking.id.take(15)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = statusColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = booking.serviceTitle,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = booking.areaLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${booking.proposedAtText ?: booking.preferredAtText} • ${MadadStrings.formatPkr(booking.estimatedPricePkr, lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = MadadStrings.viewDetailsBtn.get(lang),
                            tint = BrandPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onViewDetails,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = MadadStrings.viewDetailsBtn.get(lang),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                when (booking.status) {
                    BookingStatus.REQUESTED.value -> {
                        Button(
                            onClick = onAccept,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = MadadStrings.acceptRequestBtn.get(lang),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    BookingStatus.ACCEPTED.value,
                    BookingStatus.IN_PROGRESS.value,
                    BookingStatus.TIME_PROPOSED.value -> {
                        val actionClick = onOpenUpdateStatus ?: {
                            if (booking.status == BookingStatus.ACCEPTED.value) onStartJob()
                            else if (booking.status == BookingStatus.IN_PROGRESS.value) onCompleteJob()
                            else onProposeTime()
                        }
                        OutlinedButton(
                            onClick = actionClick,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = BrandPrimary.copy(alpha = 0.08f)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = MadadStrings.updateStatusBtn.get(lang),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    BookingStatus.COMPLETED.value -> {
                        OutlinedButton(
                            onClick = { onViewReview?.invoke() ?: onViewDetails() },
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = BrandWarning,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = MadadStrings.viewReviewBtn.get(lang),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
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

@Composable
fun ProviderServicesTabScreen(
    lang: AppLanguage,
    provider: ProviderProfile,
    categories: List<ServiceCategory>,
    servicesState: UiState<List<ProviderService>>,
    isBusy: Boolean,
    onBack: (() -> Unit)? = null,
    onSaveService: (ProviderService, onDone: () -> Unit) -> Unit,
    onDeleteService: (String) -> Unit,
    onCreateCustomCategory: (suspend (nameEn: String, nameUr: String, iconKey: String) -> Result<ServiceCategory>)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    var editingService by remember { mutableStateOf<ProviderService?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .let { if (onBack != null) it.statusBarsPadding() else it },
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (onBack != null) {
                        Surface(
                            onClick = onBack,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("services_back_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = MadadStrings.backContentDesc.get(lang),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Text(
                        text = MadadStrings.myServicesTitle.get(lang),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            when (servicesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = BrandPrimary)
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        Text(text = servicesState.message, color = MaterialTheme.colorScheme.error)
                    }
                }

                is UiState.Success -> {
                    val list = servicesState.data
                    if (list.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = MadadStrings.noServicesYetTitle.get(lang),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = MadadStrings.noServicesYetSubtitle.get(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(list, key = { it.id }) { svc ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (lang == AppLanguage.UR && !svc.titleUr.isNullOrBlank()) {
                                                svc.titleUr
                                            } else {
                                                svc.title
                                            },
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        if (svc.description.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = svc.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        val priceText = if (svc.priceMaxPkr > svc.priceMinPkr) {
                                            "${MadadStrings.formatPkr(svc.priceMinPkr, lang)} - ${MadadStrings.formatPkr(svc.priceMaxPkr, lang)}"
                                        } else {
                                            MadadStrings.formatPkr(svc.priceMinPkr, lang)
                                        }
                                        Text(
                                            text = priceText,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = BrandPrimary
                                        )
                                    }

                                    IconButton(onClick = { editingService = svc }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = MadadStrings.editServiceTitle.get(lang),
                                            tint = BrandPrimary
                                        )
                                    }
                                    IconButton(onClick = { onDeleteService(svc.id) }) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = MadadStrings.deleteServiceDesc.get(lang),
                                            tint = BrandError
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = BrandPrimary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_service_fab")
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = MadadStrings.addServiceTitle.get(lang)
            )
        }
    }

    if (showAddDialog || editingService != null) {
        val defaultCatId = editingService?.categoryId?.takeIf { it.isNotBlank() }
            ?: provider.categoryIds.firstOrNull()
            ?: categories.firstOrNull()?.id
            ?: "plumber"
        SaveServiceDialog(
            lang = lang,
            initialService = editingService,
            defaultCategoryId = defaultCatId,
            categories = categories,
            isBusy = isBusy,
            onCreateCustomCategory = onCreateCustomCategory,
            onDismiss = {
                showAddDialog = false
                editingService = null
            },
            onSave = { svc ->
                onSaveService(svc) {
                    showAddDialog = false
                    editingService = null
                }
            }
        )
    }
}

@Composable
fun SaveServiceDialog(
    lang: AppLanguage,
    initialService: ProviderService?,
    defaultCategoryId: String,
    categories: List<ServiceCategory> = emptyList(),
    isBusy: Boolean,
    onCreateCustomCategory: (suspend (nameEn: String, nameUr: String, iconKey: String) -> Result<ServiceCategory>)? = null,
    onDismiss: () -> Unit,
    onSave: (ProviderService) -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf(initialService?.title.orEmpty()) }
    var description by remember { mutableStateOf(initialService?.description.orEmpty()) }
    var minPrice by remember { mutableStateOf((initialService?.priceMinPkr ?: 1000L).toString()) }
    var maxPrice by remember { mutableStateOf((initialService?.priceMaxPkr ?: 2000L).toString()) }
    var selectedCategoryId by remember(initialService?.id, defaultCategoryId) {
        mutableStateOf(initialService?.categoryId?.takeIf { it.isNotBlank() } ?: defaultCategoryId)
    }
    var showNewCatField by remember { mutableStateOf(false) }
    var newCatName by remember { mutableStateOf("") }
    var createCatBusy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initialService == null) MadadStrings.addServiceTitle.get(lang)
                else MadadStrings.editServiceTitle.get(lang)
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it.take(80)
                        errorMsg = null
                    },
                    singleLine = true,
                    placeholder = { Text(MadadStrings.serviceTitleHint.get(lang)) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (categories.isNotEmpty() || onCreateCustomCategory != null) {
                    Text(
                        text = MadadStrings.serviceCategoryLabel.get(lang),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories, key = { it.id }) { cat ->
                            val selected = selectedCategoryId == cat.id
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategoryId = cat.id },
                                label = { Text(if (lang == AppLanguage.UR) cat.nameUr else cat.nameEn) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("service_dialog_cat_${cat.id}")
                            )
                        }
                        if (onCreateCustomCategory != null) {
                            item(key = "add_new_cat_chip") {
                                FilterChip(
                                    selected = showNewCatField,
                                    onClick = { showNewCatField = !showNewCatField },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(MadadStrings.addNewCategoryBtn.get(lang)) },
                                    modifier = Modifier.testTag("service_dialog_add_cat_chip")
                                )
                            }
                        }
                    }
                    if (showNewCatField && onCreateCustomCategory != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newCatName,
                                onValueChange = {
                                    newCatName = it.take(50)
                                    errorMsg = null
                                },
                                singleLine = true,
                                placeholder = { Text(MadadStrings.newCategoryNameHint.get(lang)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("service_dialog_new_cat_input")
                            )
                            Button(
                                enabled = !createCatBusy && newCatName.trim().length >= 2,
                                onClick = {
                                    createCatBusy = true
                                    scope.launch {
                                        val res = onCreateCustomCategory(newCatName.trim(), "", "work")
                                        createCatBusy = false
                                        res.onSuccess { created ->
                                            selectedCategoryId = created.id
                                            newCatName = ""
                                            showNewCatField = false
                                        }.onFailure { err ->
                                            errorMsg = err.message
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("service_dialog_new_cat_save_btn")
                            ) {
                                if (createCatBusy) {
                                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                } else {
                                    Text(MadadStrings.addAndSelectCategoryBtn.get(lang), maxLines = 1)
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(300) },
                    maxLines = 2,
                    placeholder = { Text(MadadStrings.serviceDescHint.get(lang)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minPrice,
                        onValueChange = { minPrice = it.filter { c -> c.isDigit() }.take(7) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text(MadadStrings.serviceMinPriceHint.get(lang)) },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxPrice,
                        onValueChange = { maxPrice = it.filter { c -> c.isDigit() }.take(7) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text(MadadStrings.serviceMaxPriceHint.get(lang)) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (errorMsg != null) {
                    Text(text = errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy && title.trim().length >= 2,
                onClick = {
                    val minVal = minPrice.toLongOrNull() ?: 500L
                    val maxVal = maxOf(minVal, maxPrice.toLongOrNull() ?: minVal)
                    onSave(
                        ProviderService(
                            id = initialService?.id.orEmpty(),
                            providerId = initialService?.providerId.orEmpty(),
                            categoryId = selectedCategoryId.ifBlank { defaultCategoryId },
                            title = title.trim(),
                            description = description.trim(),
                            priceType = if (maxVal > minVal) PriceType.STARTING_FROM.value else PriceType.FIXED.value,
                            priceMinPkr = minVal,
                            priceMaxPkr = maxVal,
                            active = true
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
            ) {
                Text(MadadStrings.saveServiceBtn.get(lang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(MadadStrings.backContentDesc.get(lang))
            }
        }
    )
}

@Composable
private fun ProposeTimeDialog(
    lang: AppLanguage,
    initialTime: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var timeText by remember { mutableStateOf(initialTime) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(MadadStrings.proposeTimeTitle.get(lang)) },
        text = {
            OutlinedTextField(
                value = timeText,
                onValueChange = { timeText = it.take(60) },
                singleLine = true,
                placeholder = { Text(MadadStrings.proposedTimeHint.get(lang)) },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                enabled = timeText.trim().length >= 3,
                onClick = { onConfirm(timeText.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
            ) {
                Text(MadadStrings.sendProposalBtn.get(lang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(MadadStrings.backContentDesc.get(lang))
            }
        }
    )
}
