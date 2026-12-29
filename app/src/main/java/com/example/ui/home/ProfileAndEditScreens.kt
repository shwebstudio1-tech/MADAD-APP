package com.example.ui.home

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.HomeRepairService
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLanguage
import com.example.core.MadadStrings
import com.example.core.MediaStorageHelper
import com.example.data.firebase.UiState
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.MardanArea
import com.example.data.model.ProviderProfile
import com.example.data.model.ServiceCategory
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VerificationStatus
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryBright
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWarning
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun ProfileTabScreen(
    lang: AppLanguage,
    darkMode: Boolean,
    userEmail: String,
    myProvider: ProviderProfile? = null,
    profileState: UiState<UserProfile?>,
    customerBookings: List<Booking> = emptyList(),
    providerBookings: List<Booking> = emptyList(),
    areas: List<MardanArea>,
    selectedAreaId: String,
    unreadNotificationCount: Int = 0,
    linkedDeviceCount: Int = 1,
    deleteAccountBusy: Boolean = false,
    localPhotoUri: Uri? = null,
    avatarBase64: String? = null,
    onOpenNotifications: () -> Unit = {},
    onOpenEditProfile: () -> Unit = {},
    onOpenAreaPicker: () -> Unit,
    onOpenSecurityCenter: () -> Unit = {},
    onOpenHelpSupport: () -> Unit = {},
    onOpenPrivacyTerms: () -> Unit = {},
    onOpenTerms: () -> Unit = {},
    onOpenPrivacyPolicy: () -> Unit = {},
    onOpenReviews: () -> Unit = {},
    onOpenAvailability: () -> Unit = {},
    onOpenAppSettings: () -> Unit = {},
    onOpenSelectLanguage: () -> Unit = {},
    onOpenAboutApp: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onOpenBecomeProvider: () -> Unit = {},
    onOpenKycVerification: () -> Unit = {},
    onOpenManageServices: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit = {},
    isGuest: Boolean = false,
    onRequireSignIn: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profileContext = LocalContext.current
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    val profile = (profileState as? UiState.Success)?.data
    val displayName = profile?.displayName?.takeIf { it.isNotBlank() }
        ?: userEmail.takeIf { it.contains("@") }?.substringBefore("@")?.ifBlank { "Trust Service User" }
        ?: userEmail.ifBlank { "Trust Service User" }
    val areaObj = areas.firstOrNull { it.id == selectedAreaId }
    val areaName = areaObj?.let {
        val label = if (lang == AppLanguage.UR) it.nameUr else it.nameEn
        "$label, ${com.example.core.LocationHelper.cityDisplayName(it.city, lang)}"
    } ?: MadadStrings.allMardanAreas.get(lang)
    val currentRole = UserRole.fromRaw(profile?.activeRole)
    val isProviderActive = currentRole == UserRole.PROVIDER && myProvider != null

    val bookingsCount = if (isProviderActive) providerBookings.size else customerBookings.size
    val completedCount = if (isProviderActive) {
        providerBookings.count { it.status == BookingStatus.COMPLETED.value }
    } else {
        customerBookings.count { it.status == BookingStatus.COMPLETED.value }
    }
    val completedEarnings = providerBookings
        .filter { it.status == BookingStatus.COMPLETED.value }
        .sumOf { it.estimatedPricePkr }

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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Brand + Title + Bell Header (matching Image 5 Panel 1)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(BrandPrimary, BrandPrimaryBright)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "T",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = Color.White
                            )
                        }
                        Column {
                            Text(
                                text = MadadStrings.appName.get(lang),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = BrandPrimary
                            )
                            Text(
                                text = MadadStrings.profileTitle.get(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            .testTag("profile_notifications_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = MadadStrings.notificationsTitle.get(lang),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp)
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
                                        text = if (unreadNotificationCount > 9) "9+" else unreadNotificationCount.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hero Profile Card with Avatar + Camera Badge + Verified Check + Chevron
            item {
                Card(
                    onClick = onOpenEditProfile,
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_hero_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileAvatarBadge(
                            displayName = displayName,
                            localPhotoUri = localPhotoUri,
                            mediaId = profile?.avatarMediaId,
                            avatarBase64 = avatarBase64,
                            size = 64.dp,
                            badgeIcon = Icons.Outlined.CameraAlt,
                            onClick = onOpenEditProfile
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (myProvider?.verificationStatus == VerificationStatus.VERIFIED.value) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = MadadStrings.verifiedBadgeLabel.get(lang),
                                        tint = BrandSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            if (myProvider != null) {
                                Row(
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
                                        text = String.format(
                                            Locale.US,
                                            "%.1f (%d)",
                                            myProvider.ratingAvg,
                                            myProvider.reviewCount
                                        ),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "• ${MadadStrings.roleProviderLabel.get(lang)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrandPrimary
                                    )
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = BrandPrimary.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = MadadStrings.roleCustomerLabel.get(lang),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BrandPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = MadadStrings.editProfileTitle.get(lang),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3-Metric Summary Row matching Image 5 Panel 1
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileMetricTile(
                        icon = Icons.Outlined.CalendarToday,
                        iconTint = BrandPrimary,
                        value = bookingsCount.toString(),
                        label = MadadStrings.bookingsCountLabel.get(lang),
                        modifier = Modifier.weight(1f)
                    )
                    if (myProvider != null) {
                        ProfileMetricTile(
                            icon = Icons.Rounded.Star,
                            iconTint = BrandWarning,
                            value = String.format(Locale.US, "%.1f", myProvider.ratingAvg),
                            label = MadadStrings.ratingStatLabel.get(lang),
                            modifier = Modifier.weight(1f)
                        )
                        ProfileMetricTile(
                            icon = Icons.Outlined.CheckCircle,
                            iconTint = BrandPrimary,
                            value = completedCount.toString(),
                            label = MadadStrings.completedShortLabel.get(lang),
                            onClick = if (isProviderActive) onOpenWallet else null,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        ProfileMetricTile(
                            icon = Icons.Outlined.CheckCircle,
                            iconTint = BrandSecondary,
                            value = completedCount.toString(),
                            label = MadadStrings.completedShortLabel.get(lang),
                            modifier = Modifier.weight(1f)
                        )
                        ProfileMetricTile(
                            icon = Icons.Outlined.LocationOn,
                            iconTint = BrandPrimary,
                            value = areaName.substringBefore("/").trim(),
                            label = MadadStrings.areaSettingLabel.get(lang),
                            onClick = onOpenAreaPicker,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Role Switcher Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = MadadStrings.activeRoleLabel.get(lang),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = currentRole != UserRole.PROVIDER,
                                onClick = { onSwitchRole(UserRole.CUSTOMER) },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                modifier = Modifier.testTag("role_customer_button")
                            ) {
                                Text(MadadStrings.roleCustomerLabel.get(lang))
                            }
                            SegmentedButton(
                                selected = currentRole == UserRole.PROVIDER,
                                onClick = { onSwitchRole(UserRole.PROVIDER) },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                modifier = Modifier.testTag("role_provider_button")
                            ) {
                                Text(MadadStrings.roleProviderLabel.get(lang))
                            }
                        }
                    }
                }
            }

            // Grouped Account & Services Card matching Image 5 Panel 1
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        ProfileMenuRow(
                            icon = Icons.Outlined.Edit,
                            iconTint = BrandPrimary,
                            title = MadadStrings.editProfileTitle.get(lang),
                            onClick = onOpenEditProfile,
                            testTag = "profile_edit_profile_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        ProfileMenuRow(
                            icon = Icons.Outlined.Notifications,
                            iconTint = BrandPrimary,
                            title = MadadStrings.notificationsTitle.get(lang),
                            badgeCount = unreadNotificationCount,
                            onClick = onOpenNotifications,
                            testTag = "profile_notifications_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        ProfileMenuRow(
                            icon = Icons.Outlined.LocationOn,
                            iconTint = BrandPrimary,
                            title = MadadStrings.areaSettingLabel.get(lang),
                            trailingValue = areaName,
                            onClick = onOpenAreaPicker,
                            testTag = "profile_area_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        ProfileMenuRow(
                            icon = Icons.Outlined.StarOutline,
                            iconTint = BrandWarning,
                            title = MadadStrings.reviewsRatingsTitle.get(lang),
                            onClick = onOpenReviews,
                            testTag = "profile_reviews_row"
                        )

                        if (myProvider == null) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                            Surface(
                                onClick = onOpenBecomeProvider,
                                shape = RoundedCornerShape(14.dp),
                                color = BrandPrimary.copy(alpha = 0.08f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("profile_become_provider_card")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WorkOutline,
                                        contentDescription = null,
                                        tint = BrandPrimary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = MadadStrings.providerOnboardingCardTitle.get(lang),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BrandPrimary
                                        )
                                        Text(
                                            text = MadadStrings.providerOnboardingCardSubtitle.get(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = BrandPrimary
                                    )
                                }
                            }
                        } else {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                            ProfileMenuRow(
                                icon = Icons.Outlined.HomeRepairService,
                                iconTint = BrandPrimary,
                                title = MadadStrings.myServicesTitle.get(lang),
                                onClick = onOpenManageServices,
                                testTag = "profile_manage_services_row"
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                            val kycLabel = when (VerificationStatus.fromRaw(myProvider.verificationStatus)) {
                                VerificationStatus.VERIFIED -> MadadStrings.statusVerified.get(lang)
                                VerificationStatus.PENDING -> MadadStrings.statusPendingReview.get(lang)
                                VerificationStatus.REJECTED,
                                VerificationStatus.MORE_INFO_NEEDED -> MadadStrings.statusRejected.get(lang)
                                VerificationStatus.UNVERIFIED -> MadadStrings.statusUnverified.get(lang)
                            }
                            ProfileMenuRow(
                                icon = Icons.Outlined.VerifiedUser,
                                iconTint = BrandSecondary,
                                title = MadadStrings.actionVerifyKyc.get(lang),
                                trailingValue = kycLabel,
                                trailingColor = BrandSecondary,
                                onClick = onOpenKycVerification,
                                testTag = "profile_kyc_row"
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                            ProfileMenuRow(
                                icon = Icons.Outlined.WorkOutline,
                                iconTint = BrandPrimary,
                                title = MadadStrings.roleProviderLabel.get(lang),
                                trailingValue = myProvider.displayName,
                                onClick = onOpenBecomeProvider,
                                testTag = "profile_edit_provider_row"
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                            ProfileMenuRow(
                                icon = Icons.Outlined.EventAvailable,
                                iconTint = BrandPrimary,
                                title = MadadStrings.availabilityTitle.get(lang),
                                trailingValue = if (myProvider.available) MadadStrings.availabilityOnline.get(lang)
                                else MadadStrings.availabilityOffline.get(lang),
                                trailingColor = if (myProvider.available) BrandSecondary else BrandWarning,
                                onClick = onOpenAvailability,
                                testTag = "profile_availability_row"
                            )
                        }
                    }
                }
            }

            // Preferences Card (Language + Dark Mode — active working features)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        ProfileMenuRow(
                            icon = Icons.Outlined.Devices,
                            iconTint = BrandPrimary,
                            title = MadadStrings.securityCenterTitle.get(lang),
                            trailingValue = linkedDeviceCount.toString(),
                            onClick = onOpenSecurityCenter,
                            testTag = "profile_security_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        ProfileMenuRow(
                            icon = Icons.Outlined.Settings,
                            iconTint = BrandPrimary,
                            title = MadadStrings.appSettingsTitle.get(lang),
                            onClick = onOpenAppSettings,
                            testTag = "profile_app_settings_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        ProfileMenuRow(
                            icon = Icons.Outlined.Language,
                            iconTint = BrandPrimary,
                            title = MadadStrings.languageLabel.get(lang),
                            trailingValue = when (lang) {
                                AppLanguage.EN -> "English"
                                AppLanguage.UR -> "اردو (RTL)"
                                AppLanguage.PS -> "پشتو (RTL)"
                            },
                            onClick = onOpenSelectLanguage,
                            testTag = "profile_language_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(BrandPrimary.copy(alpha = 0.10f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DarkMode,
                                        contentDescription = null,
                                        tint = BrandPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = MadadStrings.darkModeLabel.get(lang),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                            Switch(
                                checked = darkMode,
                                onCheckedChange = onToggleDarkMode,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BrandPrimary,
                                    checkedBorderColor = BrandPrimary,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f),
                                    uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                ),
                                modifier = Modifier.testTag("dark_mode_switch")
                            )
                        }
                    }
                }
            }

            // Support & Legal Card (Play Store Launch Prep)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        ProfileMenuRow(
                            icon = Icons.Outlined.SupportAgent,
                            iconTint = BrandPrimary,
                            title = MadadStrings.helpSupportTitle.get(lang),
                            onClick = onOpenHelpSupport,
                            testTag = "profile_help_support_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        ProfileMenuRow(
                            icon = Icons.Outlined.Gavel,
                            iconTint = BrandPrimary,
                            title = MadadStrings.termsTitle.get(lang),
                            onClick = onOpenTerms,
                            testTag = "profile_terms_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        ProfileMenuRow(
                            icon = Icons.Outlined.PrivacyTip,
                            iconTint = BrandPrimary,
                            title = MadadStrings.privacyPolicyTitle.get(lang),
                            onClick = onOpenPrivacyPolicy,
                            testTag = "profile_privacy_terms_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        ProfileMenuRow(
                            icon = Icons.Outlined.Language,
                            iconTint = BrandPrimary,
                            title = if (lang == AppLanguage.UR) "آن لائن پرائیویسی پالیسی کھولیں" else "Online Privacy Policy",
                            onClick = { MadadStrings.openExternalUrl(profileContext, MadadStrings.PRIVACY_POLICY_URL) },
                            testTag = "profile_online_privacy_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        )
                        ProfileMenuRow(
                            icon = Icons.Outlined.Info,
                            iconTint = BrandPrimary,
                            title = MadadStrings.aboutAppTitle.get(lang),
                            onClick = onOpenAboutApp,
                            testTag = "profile_about_app_row"
                        )
                    }
                }
            }

            // Sign In (for Guests) or Logout & Delete Account (for Signed-in users)
            item {
                if (isGuest) {
                    Button(
                        onClick = onRequireSignIn,
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("profile_guest_sign_in_button")
                    ) {
                        Text(
                            text = if (lang == AppLanguage.UR) "سائن ان / اکاؤنٹ بنائیں" else "Sign In / Create Account",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, BrandError.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = BrandError.copy(alpha = 0.08f),
                            contentColor = BrandError
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = BrandError
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = MadadStrings.signOutButton.get(lang),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = BrandError
                        )
                    }
                }
            }

            if (!isGuest) {
                item {
                    OutlinedButton(
                        onClick = { showDeleteAccountDialog = true },
                        enabled = !deleteAccountBusy,
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, BrandError.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = BrandError
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("delete_account_button")
                    ) {
                        if (deleteAccountBusy) {
                            CircularProgressIndicator(
                                color = BrandError,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.DeleteForever,
                                contentDescription = null,
                                tint = BrandError,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = MadadStrings.deleteAccountBtn.get(lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BrandError
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { if (!deleteAccountBusy) showDeleteAccountDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.DeleteForever,
                    contentDescription = null,
                    tint = BrandError
                )
            },
            title = {
                Text(
                    text = MadadStrings.deleteAccountConfirmTitle.get(lang),
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = MadadStrings.deleteAccountConfirmBody.get(lang),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccount()
                    },
                    enabled = !deleteAccountBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandError),
                    modifier = Modifier.testTag("confirm_delete_account_btn")
                ) {
                    Text(MadadStrings.deleteAccountFinalCta.get(lang), color = Color.White)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showDeleteAccountDialog = false },
                    modifier = Modifier.testTag("cancel_delete_account_btn")
                ) {
                    Text(MadadStrings.cancelLinkBtn.get(lang))
                }
            }
        )
    }
}

@Composable
private fun ProfileMetricTile(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    trailingValue: String? = null,
    trailingColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(BrandError),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        } else if (!trailingValue.isNullOrBlank()) {
            Text(
                text = trailingValue,
                style = MaterialTheme.typography.labelLarge,
                color = trailingColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 150.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EditProfileScreen(
    lang: AppLanguage,
    userEmail: String,
    userProfile: UserProfile?,
    myProvider: ProviderProfile?,
    categories: List<ServiceCategory>,
    areas: List<MardanArea>,
    selectedAreaId: String,
    localPhotoUri: Uri?,
    avatarBase64: String? = null,
    isBusy: Boolean,
    serverError: String?,
    onSelectLocalPhoto: (Uri) -> Unit,
    onBack: () -> Unit,
    onSave: (
        displayName: String,
        phoneE164: String?,
        selectedAreaId: String,
        providerBio: String?,
        pickedAvatarUri: Uri?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var fullName by rememberSaveable(userProfile?.displayName) {
        mutableStateOf(
            userProfile?.displayName.orEmpty().ifBlank {
                if (userEmail.contains("@")) userEmail.substringBefore("@") else ""
            }
        )
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val placeholderNumbers = remember { setOf("+923001234567", "03001234567", "923001234567") }
    var phoneInput by rememberSaveable(userProfile?.phoneE164, myProvider?.phoneE164) {
        val candidate = userProfile?.phoneE164?.takeIf { it.isNotBlank() }
            ?: myProvider?.phoneE164?.takeIf { it.isNotBlank() }
            ?: if (userEmail.startsWith("+")) userEmail else ""
        val clean = candidate.replace(" ", "").replace("-", "")
        mutableStateOf(if (clean in placeholderNumbers) "" else candidate)
    }
    var draftAreaId by rememberSaveable(selectedAreaId) {
        mutableStateOf(selectedAreaId)
    }
    var bioInput by rememberSaveable(myProvider?.bio) {
        mutableStateOf(myProvider?.bio.orEmpty().take(150))
    }
    var areaDropdownExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            localError = null
            scope.launch {
                val cached = MediaStorageHelper.copyPickedImageToTempCache(context, uri)
                onSelectLocalPhoto(cached ?: uri)
            }
        }
    }

    val selectedAreaLabel = areas.firstOrNull { it.id == draftAreaId }?.let {
        "${if (lang == AppLanguage.UR) it.nameUr else it.nameEn}, ${com.example.core.LocationHelper.cityDisplayName(it.city, lang)}"
    } ?: MadadStrings.allMardanAreas.get(lang)

    val professionLabel = remember(myProvider, categories, lang) {
        myProvider?.categoryIds.orEmpty().mapNotNull { id ->
            categories.firstOrNull { it.id == id }?.let {
                if (lang == AppLanguage.UR) it.nameUr else it.nameEn
            }
        }.joinToString(", ").ifBlank { MadadStrings.roleProviderLabel.get(lang) }
    }

    fun handleSave() {
        localError = null
        val trimmedName = fullName.trim()
        if (trimmedName.length < 2) {
            localError = MadadStrings.fullNameLabel.get(lang)
            return
        }
        val rawPhone = phoneInput.trim()
        val normalizedPhone = if (rawPhone.isBlank()) {
            null
        } else {
            MadadStrings.normalizePakistanPhoneToE164(rawPhone) ?: run {
                localError = MadadStrings.invalidPhoneHint.get(lang)
                return
            }
        }
        onSave(
            trimmedName,
            normalizedPhone,
            draftAreaId,
            if (myProvider != null) bioInput.trim().take(150) else null,
            localPhotoUri
        )
    }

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
                        testTag = "edit_profile_back_btn"
                    )
                    Text(
                        text = MadadStrings.editProfileTitle.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Button(
                        onClick = { handleSave() },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("edit_profile_save_btn")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = MadadStrings.saveChangesBtn.get(lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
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
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Avatar + Change Photo Pill
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ProfileAvatarBadge(
                        displayName = fullName.ifBlank { "T" },
                        localPhotoUri = localPhotoUri,
                        mediaId = userProfile?.avatarMediaId,
                        avatarBase64 = avatarBase64,
                        size = 96.dp,
                        badgeIcon = Icons.Outlined.Edit,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.testTag("edit_profile_change_photo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = MadadStrings.changePhotoBtn.get(lang),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                val errorMsg = localError ?: serverError
                if (!errorMsg.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BrandError.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg,
                            color = BrandError,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Full Name
                EditProfileFieldLabel(MadadStrings.fullNameLabel.get(lang))
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; localError = null },
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Outlined.Person, contentDescription = null, tint = BrandPrimary)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = BrandPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_name_input")
                )

                // Email Address (read-only when signed in via Google / Email)
                val resolvedEmail = userProfile?.email?.takeIf { it.contains("@") }
                    ?: userEmail.takeIf { it.contains("@") }
                if (!resolvedEmail.isNullOrBlank()) {
                    EditProfileFieldLabel(MadadStrings.emailLabel.get(lang))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Email,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = resolvedEmail,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Phone Number
                EditProfileFieldLabel(MadadStrings.phoneDisplayLabel.get(lang))
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it; localError = null },
                    singleLine = true,
                    placeholder = { Text(MadadStrings.payoutAccountHint.get(lang).substringBefore(" or ")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    leadingIcon = {
                        Icon(Icons.Outlined.Phone, contentDescription = null, tint = BrandPrimary)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = BrandPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_phone_input")
                )

                // Profession (read-only if registered as provider)
                if (myProvider != null) {
                    EditProfileFieldLabel(MadadStrings.professionReadOnlyLabel.get(lang))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WorkOutline,
                                contentDescription = null,
                                tint = BrandPrimary
                            )
                            Text(
                                text = professionLabel,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Location / Mardan Area Selector Dropdown
                EditProfileFieldLabel(MadadStrings.areaLocationLabel.get(lang))
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        onClick = { areaDropdownExpanded = true },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_area_selector")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = BrandPrimary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = selectedAreaLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (areaDropdownExpanded) {
                        AreaPickerBottomSheet(
                            lang = lang,
                            areas = areas,
                            selectedAreaId = draftAreaId,
                            includeAllOption = false,
                            onSelectArea = { pickedId ->
                                if (pickedId.isNotBlank()) {
                                    draftAreaId = pickedId
                                }
                                areaDropdownExpanded = false
                            },
                            onDismiss = { areaDropdownExpanded = false }
                        )
                    }
                }

                // Bio with 150-char counter (shown when provider profile exists)
                if (myProvider != null) {
                    EditProfileFieldLabel(MadadStrings.providerBioLabel.get(lang))
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { if (it.length <= 150) bioInput = it },
                        minLines = 3,
                        maxLines = 4,
                        supportingText = {
                            Text(
                                text = "${bioInput.length}/150",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = BrandPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_profile_bio_input")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun EditProfileFieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 2.dp)
    )
}

@Composable
private fun ProfileAvatarBadge(
    displayName: String,
    localPhotoUri: Uri?,
    mediaId: String? = null,
    avatarBase64: String? = null,
    size: Dp,
    badgeIcon: ImageVector,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val decodedBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        localPhotoUri,
        mediaId,
        avatarBase64
    ) {
        value = when {
            localPhotoUri != null -> decodeScaledUriBitmap(context, localPhotoUri, 256)
            !avatarBase64.isNullOrBlank() -> withContext(Dispatchers.IO) {
                MediaStorageHelper.decodeBase64ToImageBitmap(mediaId, avatarBase64)
            }
            else -> null
        }
    }

    Box(
        modifier = Modifier
            .size(size)
            .clickable(onClick = onClick)
    ) {
        Surface(
            shape = CircleShape,
            color = BrandPrimary.copy(alpha = 0.14f),
            border = BorderStroke(2.dp, BrandPrimary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxSize()
        ) {
            if (decodedBitmap != null) {
                Image(
                    bitmap = decodedBitmap!!,
                    contentDescription = displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = BrandPrimary.copy(alpha = 0.08f),
                            radius = this.size.minDimension * 0.45f,
                            center = Offset(this.size.width * 0.35f, this.size.height * 0.30f)
                        )
                    }
                    Text(
                        text = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "T",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = BrandPrimary
                    )
                }
            }
        }

        Surface(
            shape = CircleShape,
            color = BrandPrimary,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

private suspend fun decodeScaledUriBitmap(
    context: Context,
    uri: Uri,
    maxDimension: Int
): ImageBitmap? = MediaStorageHelper.decodePreviewBitmap(context, uri, maxDimension)
