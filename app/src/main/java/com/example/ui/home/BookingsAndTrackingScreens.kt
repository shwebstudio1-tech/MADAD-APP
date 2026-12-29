package com.example.ui.home

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.HomeRepairService
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLanguage
import com.example.core.LocationHelper
import com.example.core.MadadStrings
import com.example.data.firebase.UiState
import com.example.data.model.Booking
import com.example.data.model.BookingEvent
import com.example.data.model.BookingMessage
import com.example.data.model.BookingMessageType
import com.example.data.model.BookingStatus
import com.example.data.model.EscrowConfig
import com.example.data.model.EscrowStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.ProviderProfile
import com.example.data.model.ServiceCategory
import com.example.data.model.VerificationStatus
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryBright
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWarning
import com.example.ui.theme.HomeBannerStart
import java.util.Locale

@Composable
fun BookingsTabScreen(
    lang: AppLanguage,
    bookingsState: UiState<List<Booking>>,
    providers: List<ProviderProfile>,
    categories: List<ServiceCategory>,
    unreadNotificationCount: Int,
    onOpenNotifications: () -> Unit,
    onBrowseServices: () -> Unit,
    onTrackBooking: (Booking) -> Unit,
    onOpenChat: (Booking) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by rememberSaveable { mutableStateOf("ALL") }
    val bookings = (bookingsState as? UiState.Success)?.data.orEmpty()

    val filtered = remember(bookings, selectedFilter) {
        when (selectedFilter) {
            "UPCOMING" -> bookings.filter {
                it.status in listOf(
                    BookingStatus.REQUESTED.value,
                    BookingStatus.ACCEPTED.value,
                    BookingStatus.TIME_PROPOSED.value,
                    BookingStatus.IN_PROGRESS.value
                )
            }
            "COMPLETED" -> bookings.filter { it.status == BookingStatus.COMPLETED.value }
            "CANCELLED" -> bookings.filter {
                it.status in listOf(BookingStatus.CANCELLED.value, BookingStatus.DECLINED.value)
            }
            "DISPUTED" -> bookings.filter { it.status == BookingStatus.DISPUTED.value }
            else -> bookings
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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header matching Image 4 Panel 1
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = MadadStrings.myBookingsTitle.get(lang),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = MadadStrings.manageBookingsSubtitle.get(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = onOpenNotifications,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bookings_notifications_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = MadadStrings.notificationsTitle.get(lang),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(25.dp)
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
            }

            // Filter Pills: All / Upcoming / Completed / Cancelled
            item {
                val chips = listOf(
                    "ALL" to MadadStrings.allCategoriesOption.get(lang),
                    "UPCOMING" to MadadStrings.filterUpcoming.get(lang),
                    "COMPLETED" to MadadStrings.filterCompleted.get(lang),
                    "CANCELLED" to MadadStrings.filterCancelled.get(lang)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chips, key = { it.first }) { (key, label) ->
                        val selected = selectedFilter == key
                        Surface(
                            onClick = { selectedFilter = key },
                            shape = RoundedCornerShape(22.dp),
                            color = if (selected) BrandPrimary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            shadowElevation = if (selected) 2.dp else 0.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("customer_bookings_filter_${key.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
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
                                .padding(vertical = 36.dp),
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
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = null,
                                        tint = BrandPrimary,
                                        modifier = Modifier.size(46.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = MadadStrings.noBookingsTitle.get(lang),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = MadadStrings.noBookingsSubtitle.get(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = onBrowseServices,
                                        shape = RoundedCornerShape(24.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                        modifier = Modifier.testTag("bookings_browse_cta")
                                    ) {
                                        Text(MadadStrings.browseServicesCta.get(lang))
                                    }
                                }
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { booking ->
                            val provider = providers.firstOrNull {
                                it.userId == booking.providerId || it.id == booking.providerId
                            }
                            val catIconKey = categories.firstOrNull {
                                provider?.categoryIds?.contains(it.id) == true
                            }?.iconKey ?: "build"
                            CustomerBookingRichCard(
                                booking = booking,
                                provider = provider,
                                categoryIconKey = catIconKey,
                                lang = lang,
                                onViewDetails = { onTrackBooking(booking) },
                                onTrackOrder = { onTrackBooking(booking) },
                                onOpenChat = { onOpenChat(booking) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerBookingRichCard(
    booking: Booking,
    provider: ProviderProfile?,
    categoryIconKey: String,
    lang: AppLanguage,
    onViewDetails: () -> Unit,
    onTrackOrder: () -> Unit,
    onOpenChat: () -> Unit
) {
    val visual = categoryVisualFor(categoryIconKey)
    val (statusLabel, statusBg, statusFg) = bookingStatusColors(booking.status, lang)
    val dateParts = (booking.proposedAtText ?: booking.preferredAtText).split("•", ",")
    val dateText = dateParts.firstOrNull()?.trim().orEmpty().ifBlank { booking.preferredAtText }
    val timeText = dateParts.getOrNull(1)?.trim().orEmpty()

    Card(
        onClick = onTrackOrder,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("customer_booking_card_${booking.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(54.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(visual.accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = visual.icon,
                            contentDescription = booking.serviceTitle,
                            tint = visual.accent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(BrandSecondary)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = booking.providerName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = statusBg) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = statusFg,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = booking.serviceTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (provider != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = BrandWarning,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f (%d)", provider.ratingAvg, provider.reviewCount),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Date / Time / Mardan Location Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (timeText.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = booking.areaLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = MadadStrings.totalAmountLabel.get(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = MadadStrings.formatPkr(booking.estimatedPricePkr, lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = BrandPrimary
                )
            }

            // Action Buttons matching Image 4 Panel 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenChat,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("booking_chat_btn_${booking.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = MadadStrings.chatBtnShort.get(lang),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onTrackOrder,
                    shape = RoundedCornerShape(22.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("booking_track_btn_${booking.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(listOf(BrandPrimary, BrandPrimaryBright)),
                                RoundedCornerShape(22.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = MadadStrings.trackOrderBtn.get(lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookingTrackingScreen(
    lang: AppLanguage,
    booking: Booking,
    provider: ProviderProfile?,
    categories: List<ServiceCategory>,
    eventsState: UiState<List<BookingEvent>>,
    onBack: () -> Unit,
    onOpenChat: () -> Unit,
    onCustomerTransition: (newStatus: BookingStatus, note: String, confirmedTime: String?) -> Unit,
    onSubmitReview: (rating: Long, comment: String, onDone: () -> Unit) -> Unit,
    onReleaseEscrow: (onDone: (Result<Unit>) -> Unit) -> Unit = {},
    onChooseAnotherProvider: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val events = (eventsState as? UiState.Success)?.data.orEmpty()
    val category = categories.firstOrNull { provider?.categoryIds?.contains(it.id) == true }
    val visual = categoryVisualFor(category?.iconKey ?: "build")
    val profession = category?.localizedName(lang) ?: booking.serviceTitle
    val contactPhone = (provider?.publicContactPhone()?.takeIf { it.isNotBlank() } ?: booking.providerPhone).orEmpty().trim()

    var showReviewDialog by remember { mutableStateOf(false) }
    var showCancelConfirm by remember { mutableStateOf(false) }
    var showReleaseConfirm by remember { mutableStateOf(false) }
    var releaseBusy by remember { mutableStateOf(false) }
    var pendingChooseAnotherAfterCancel by remember { mutableStateOf(false) }

    val statusEnum = BookingStatus.fromRaw(booking.status)
    val stepIndex = when (statusEnum) {
        BookingStatus.REQUESTED, BookingStatus.TIME_PROPOSED -> 1
        BookingStatus.ACCEPTED -> 2
        BookingStatus.IN_PROGRESS -> 3
        BookingStatus.COMPLETED -> 4
        BookingStatus.DECLINED, BookingStatus.CANCELLED, BookingStatus.DISPUTED -> 1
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
                        testTag = "tracking_back_btn"
                    )
                    Text(
                        text = MadadStrings.bookingTrackingTitle.get(lang),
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
                                    "Trust Service Booking #${booking.id}: ${booking.serviceTitle} with ${booking.providerName} (${booking.areaLabel}) • Status: ${booking.status}"
                                )
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(shareIntent, MadadStrings.shareProviderLabel.get(lang)))
                            }
                        },
                        testTag = "tracking_share_btn"
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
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
                        Button(
                            onClick = {
                                MadadStrings.launchSafeDialer(
                                    context = context,
                                    rawPhone = provider?.phoneE164,
                                    unavailableMessage = MadadStrings.phoneUnavailableToast.get(lang)
                                )
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandPrimary.copy(alpha = 0.12f),
                                contentColor = BrandPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("tracking_call_provider_btn")
                        ) {
                            Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = MadadStrings.callProviderCta.get(lang),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenChat,
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.5.dp, BrandPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("tracking_chat_now_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = MadadStrings.chatNowCta.get(lang),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = BrandPrimary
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
                .consumeWindowInsets(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Provider Summary + Copyable Booking ID Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(62.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(visual.accent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = visual.icon,
                                            contentDescription = profession,
                                            tint = visual.accent,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface)
                                            .padding(2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(BrandSecondary)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = booking.providerName,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (provider?.verificationStatus == VerificationStatus.VERIFIED.value) {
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
                                        text = "$profession • ${booking.areaLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (provider != null) {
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
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                }
                            }

                            Surface(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Booking ID", booking.id))
                                    Toast.makeText(
                                        context,
                                        MadadStrings.copiedBookingIdToast.get(lang),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tracking_copy_id")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = MadadStrings.bookingIdLabel.get(lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "#${booking.id}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Outlined.ContentCopy,
                                        contentDescription = MadadStrings.copyBookingIdDesc.get(lang),
                                        tint = BrandPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Proposed-Time or Review or Cancel Customer Action Banner
                if (statusEnum == BookingStatus.TIME_PROPOSED) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = BrandWarning.copy(alpha = 0.12f)),
                            border = BorderStroke(1.dp, BrandWarning.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${MadadStrings.statusTimeProposedLabel.get(lang)}: ${booking.proposedAtText ?: booking.preferredAtText}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BrandWarning
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            onCustomerTransition(BookingStatus.CANCELLED, "Customer declined proposed time", null)
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(MadadStrings.cancelBookingBtn.get(lang), color = BrandError)
                                    }
                                    Button(
                                        onClick = {
                                            val newSlot = booking.proposedAtText ?: booking.preferredAtText
                                            onCustomerTransition(BookingStatus.ACCEPTED, "Customer accepted proposed time", newSlot)
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(MadadStrings.acceptProposedTimeBtn.get(lang))
                                    }
                                }
                            }
                        }
                    }
                } else if (statusEnum == BookingStatus.COMPLETED && !booking.reviewed) {
                    item {
                        Button(
                            onClick = { showReviewDialog = true },
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("tracking_rate_review_btn")
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = MadadStrings.rateAndReviewBtn.get(lang),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }

                // JazzCash Escrow Status & Buyer Release Card
                if (booking.paymentMethod == PaymentMethod.JAZZCASH_ESCROW.value) {
                    val escrow = EscrowStatus.fromRaw(booking.escrowStatus)
                    val escrowLabel = when (escrow) {
                        EscrowStatus.INITIATED -> MadadStrings.escrowInitiatedLabel.get(lang)
                        EscrowStatus.HELD -> MadadStrings.escrowHeldLabel.get(lang)
                        EscrowStatus.RELEASED -> MadadStrings.escrowReleasedLabel.get(lang)
                        EscrowStatus.FAILED -> MadadStrings.escrowFailedLabel.get(lang)
                        EscrowStatus.REFUNDED -> MadadStrings.escrowRefundedLabel.get(lang)
                        else -> MadadStrings.escrowInitiatedLabel.get(lang)
                    }
                    val escrowTint = when (escrow) {
                        EscrowStatus.HELD -> BrandPrimary
                        EscrowStatus.RELEASED -> BrandSecondary
                        EscrowStatus.FAILED -> BrandError
                        EscrowStatus.REFUNDED -> BrandWarning
                        else -> BrandWarning
                    }
                    val canBuyerRelease = statusEnum == BookingStatus.COMPLETED && escrow == EscrowStatus.HELD
                    item(key = "tracking_escrow_card") {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = escrowTint.copy(alpha = 0.08f)),
                            border = BorderStroke(1.dp, escrowTint.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tracking_escrow_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = MadadStrings.escrowBadgeTitle.get(lang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = escrowTint
                                    )
                                    Text(
                                        text = MadadStrings.formatPkr(booking.estimatedPricePkr, lang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = escrowLabel,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!booking.paymentReference.isNullOrBlank()) {
                                    Text(
                                        text = "Ref: ${booking.paymentReference}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (canBuyerRelease) {
                                    Button(
                                        onClick = { if (!releaseBusy) showReleaseConfirm = true },
                                        enabled = !releaseBusy,
                                        shape = RoundedCornerShape(18.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("tracking_release_escrow_btn")
                                    ) {
                                        if (releaseBusy) {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = MadadStrings.confirmWorkReleaseBtn.get(lang),
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4-Step Live Status Timeline matching Image 4 Panel 2
                item {
                    val requestedEvt = events.firstOrNull { it.newStatus == BookingStatus.REQUESTED.value }
                    val acceptedEvt = events.firstOrNull { it.newStatus == BookingStatus.ACCEPTED.value }
                    val inProgEvt = events.firstOrNull { it.newStatus == BookingStatus.IN_PROGRESS.value }
                    val completedEvt = events.firstOrNull { it.newStatus == BookingStatus.COMPLETED.value }

                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        TrackingTimelineNode(
                            title = MadadStrings.timelineConfirmedTitle.get(lang),
                            subtitle = requestedEvt?.createdAt?.let { MadadStrings.formatPktTimestamp(it) }
                                ?: MadadStrings.timelineConfirmedSubtitle.get(lang),
                            badgeText = if (stepIndex >= 1) MadadStrings.stepCompleted.get(lang) else null,
                            badgeColor = BrandPrimary,
                            icon = Icons.Rounded.Check,
                            done = stepIndex >= 1,
                            active = stepIndex == 1,
                            showLineBelow = true
                        )

                        TrackingTimelineNode(
                            title = MadadStrings.timelineOnTheWayTitle.get(lang),
                            subtitle = if (stepIndex >= 2) {
                                acceptedEvt?.createdAt?.let { MadadStrings.formatPktTimestamp(it) }
                                    ?: MadadStrings.timelineOnTheWayEta.get(lang)
                            } else {
                                MadadStrings.stepWeWillNotify.get(lang)
                            },
                            badgeText = if (stepIndex == 2 || stepIndex == 3) MadadStrings.timelineLiveBadge.get(lang) else null,
                            badgeColor = BrandPrimary,
                            icon = Icons.Rounded.DirectionsCar,
                            done = stepIndex >= 3,
                            active = stepIndex == 2,
                            showLineBelow = true,
                            extraContent = {
                                MardanRoutePreviewCard(
                                    areaId = booking.areaId,
                                    distanceLabel = MadadStrings.timelineDistanceLabel.get(lang),
                                    areaLabel = booking.areaLabel,
                                    openInMapsLabel = MadadStrings.openInMapsBtn.get(lang)
                                )
                            }
                        )

                        TrackingTimelineNode(
                            title = MadadStrings.timelineInProgressTitle.get(lang),
                            subtitle = inProgEvt?.createdAt?.let { MadadStrings.formatPktTimestamp(it) }
                                ?: "${MadadStrings.scheduledTimeLabel.get(lang)}: ${booking.preferredAtText}",
                            badgeText = if (stepIndex == 3) MadadStrings.timelineLiveBadge.get(lang) else null,
                            badgeColor = BrandWarning,
                            icon = Icons.Rounded.Home,
                            done = stepIndex >= 4,
                            active = stepIndex == 3,
                            showLineBelow = true
                        )

                        TrackingTimelineNode(
                            title = MadadStrings.timelineCompletedTitle.get(lang),
                            subtitle = completedEvt?.createdAt?.let { MadadStrings.formatPktTimestamp(it) }
                                ?: MadadStrings.timelineCompletedSubtitle.get(lang),
                            badgeText = if (stepIndex >= 4) MadadStrings.stepCompleted.get(lang) else null,
                            badgeColor = BrandSecondary,
                            icon = Icons.Rounded.Check,
                            done = stepIndex >= 4,
                            active = false,
                            showLineBelow = false
                        )
                    }
                }

                // Call & WhatsApp buttons when provider contact is available
                if (contactPhone.isNotBlank() && statusEnum != BookingStatus.CANCELLED) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    MadadStrings.launchSafeDialer(
                                        context = context,
                                        rawPhone = contactPhone,
                                        unavailableMessage = MadadStrings.phoneUnavailableToast.get(lang)
                                    )
                                },
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tracking_call_btn")
                            ) {
                                Text(MadadStrings.callProviderCta.get(lang), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Button(
                                onClick = {
                                    MadadStrings.launchWhatsAppChat(
                                        context = context,
                                        rawPhone = contactPhone,
                                        prefilledText = "Assalam-o-Alaikum, regarding Trust Service booking ${booking.id}.",
                                        unavailableMessage = MadadStrings.whatsappUnavailableToast.get(lang)
                                    )
                                },
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF16A34A),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tracking_whatsapp_btn")
                            ) {
                                Text(MadadStrings.whatsappProviderCta.get(lang), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                // Choose Another Provider when karigar hasn't responded or declined
                if (statusEnum == BookingStatus.REQUESTED || statusEnum == BookingStatus.DECLINED) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = MadadStrings.noReplyChooseAnotherHint.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Button(
                                    onClick = {
                                        if (statusEnum == BookingStatus.DECLINED) {
                                            onChooseAnotherProvider()
                                        } else {
                                            pendingChooseAnotherAfterCancel = true
                                            showCancelConfirm = true
                                        }
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("tracking_choose_another_btn")
                                ) {
                                    Text(
                                        text = MadadStrings.chooseAnotherProviderCta.get(lang),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                if (statusEnum == BookingStatus.REQUESTED || statusEnum == BookingStatus.ACCEPTED) {
                    item {
                        OutlinedButton(
                            onClick = {
                                pendingChooseAnotherAfterCancel = false
                                showCancelConfirm = true
                            },
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, BrandError.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("tracking_cancel_booking_btn")
                        ) {
                            Text(
                                text = MadadStrings.cancelBookingBtn.get(lang),
                                color = BrandError,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }

    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = {
                showCancelConfirm = false
                pendingChooseAnotherAfterCancel = false
            },
            title = { Text(MadadStrings.confirmCancelTitle.get(lang), fontWeight = FontWeight.Bold) },
            text = { Text(MadadStrings.confirmCancelBody.get(lang)) },
            confirmButton = {
                Button(
                    onClick = {
                        val chooseAnother = pendingChooseAnotherAfterCancel
                        showCancelConfirm = false
                        pendingChooseAnotherAfterCancel = false
                        onCustomerTransition(BookingStatus.CANCELLED, "Cancelled by customer", null)
                        if (chooseAnother) {
                            onChooseAnotherProvider()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandError),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("tracking_confirm_cancel_btn")
                ) {
                    Text(MadadStrings.confirmActionBtn.get(lang), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCancelConfirm = false
                        pendingChooseAnotherAfterCancel = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(MadadStrings.keepBookingBtn.get(lang))
                }
            }
        )
    }

    if (showReleaseConfirm) {
        val gross = booking.estimatedPricePkr
        val comm = EscrowConfig.calculateCommissionPkr(gross)
        val net = EscrowConfig.calculateProviderNetPkr(gross)
        AlertDialog(
            onDismissRequest = { if (!releaseBusy) showReleaseConfirm = false },
            title = { Text(MadadStrings.confirmWorkReleaseTitle.get(lang), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(MadadStrings.confirmWorkReleaseBody.get(lang))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Total Held: ${MadadStrings.formatPkr(gross, lang)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "Platform Commission (${EscrowConfig.COMMISSION_PERCENT}%): -${MadadStrings.formatPkr(comm, lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "To Provider Wallet: ${MadadStrings.formatPkr(net, lang)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = BrandSecondary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (releaseBusy) return@Button
                        releaseBusy = true
                        onReleaseEscrow { res ->
                            releaseBusy = false
                            showReleaseConfirm = false
                            res.onSuccess {
                                Toast.makeText(
                                    context,
                                    MadadStrings.escrowReleasedToast.get(lang),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }.onFailure { err ->
                                Toast.makeText(
                                    context,
                                    err.message ?: "Unable to release payment.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    enabled = !releaseBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("tracking_confirm_release_escrow_btn")
                ) {
                    Text(MadadStrings.confirmActionBtn.get(lang), color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { if (!releaseBusy) showReleaseConfirm = false },
                    enabled = !releaseBusy,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(MadadStrings.cancelLinkBtn.get(lang))
                }
            }
        )
    }

    if (showReviewDialog) {
        SubmitReviewDialog(
            lang = lang,
            providerName = booking.providerName,
            onDismiss = { showReviewDialog = false },
            onSubmit = { rating, comment ->
                onSubmitReview(rating, comment) {
                    showReviewDialog = false
                }
            }
        )
    }
}

@Composable
private fun TrackingTimelineNode(
    title: String,
    subtitle: String,
    badgeText: String?,
    badgeColor: Color,
    icon: ImageVector,
    done: Boolean,
    active: Boolean,
    showLineBelow: Boolean,
    extraContent: (@Composable () -> Unit)? = null
) {
    val circleBg = when {
        done -> BrandPrimary
        active -> Color.White
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val circleTint = when {
        done -> Color.White
        active -> BrandPrimary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = circleBg,
                border = if (active) BorderStroke(2.5.dp, BrandPrimary) else null,
                shadowElevation = if (done || active) 2.dp else 0.dp,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = circleTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (showLineBelow) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(if (extraContent != null) 144.dp else 40.dp)
                        .background(
                            if (done) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (showLineBelow) 12.dp else 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (done || active) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                if (!badgeText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = badgeColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (active) BrandPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (extraContent != null) {
                Spacer(modifier = Modifier.height(10.dp))
                extraContent()
            }
        }
    }
}

@Composable
private fun MardanRoutePreviewCard(
    areaId: String,
    distanceLabel: String,
    areaLabel: String,
    openInMapsLabel: String
) {
    val context = LocalContext.current
    Card(
        onClick = {
            LocationHelper.openAreaOrCoordsInMaps(
                context = context,
                areaId = areaId,
                label = areaLabel
            )
        },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .testTag("tracking_route_maps_card")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(color = Color(0xFFEAF3EC))

                // Soft city blocks
                drawRect(color = Color(0xFFDCEADF), topLeft = Offset(w * 0.06f, h * 0.14f), size = androidx.compose.ui.geometry.Size(w * 0.20f, h * 0.28f))
                drawRect(color = Color(0xFFDCEADF), topLeft = Offset(w * 0.34f, h * 0.12f), size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.22f))
                drawRect(color = Color(0xFFDCEADF), topLeft = Offset(w * 0.65f, h * 0.56f), size = androidx.compose.ui.geometry.Size(w * 0.26f, h * 0.28f))

                // Road grid
                drawLine(Color.White, Offset(0f, h * 0.46f), Offset(w, h * 0.38f), strokeWidth = 10f)
                drawLine(Color.White, Offset(w * 0.32f, 0f), Offset(w * 0.42f, h), strokeWidth = 10f)
                drawLine(Color.White, Offset(w * 0.72f, 0f), Offset(w * 0.66f, h), strokeWidth = 8f)

                // Active blue route path
                val route = Path().apply {
                    moveTo(w * 0.20f, h * 0.74f)
                    cubicTo(w * 0.35f, h * 0.48f, w * 0.52f, h * 0.78f, w * 0.78f, h * 0.48f)
                }
                drawPath(
                    path = route,
                    color = BrandPrimary,
                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                )
                drawCircle(color = BrandPrimaryDarkGlow(), radius = 14f, center = Offset(w * 0.20f, h * 0.74f))
                drawCircle(color = BrandPrimary, radius = 9f, center = Offset(w * 0.20f, h * 0.74f))
            }

            // Destination Pin + Distance Bubble
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = distanceLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = areaLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BrandSecondary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Map,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = openInMapsLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun BrandPrimaryDarkGlow(): Color = Color(0x441D63DC)

@Composable
private fun SubmitReviewDialog(
    lang: AppLanguage,
    providerName: String,
    onDismiss: () -> Unit,
    onSubmit: (rating: Long, comment: String) -> Unit
) {
    var rating by remember { mutableLongStateOf(5L) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = MadadStrings.submitReviewTitle.get(lang),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = providerName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    (1L..5L).forEach { star ->
                        IconButton(onClick = { rating = star }) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "$star",
                                tint = BrandWarning,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { if (it.length <= 500) comment = it },
                    placeholder = { Text(MadadStrings.reviewCommentHint.get(lang)) },
                    minLines = 3,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(rating, comment.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(MadadStrings.submitReviewBtn.get(lang))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(MadadStrings.closeBtn.get(lang))
            }
        }
    )
}

@Composable
fun BookingChatScreen(
    lang: AppLanguage,
    booking: Booking,
    currentUserId: String,
    otherPartyName: String,
    otherPartyPhone: String?,
    messagesState: UiState<List<BookingMessage>>,
    sendBusy: Boolean,
    onBack: () -> Unit,
    onSendMessage: (text: String, messageType: BookingMessageType, locationLabel: String?) -> Unit,
    isDirectChat: Boolean = false,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var draftText by rememberSaveable(booking.id) { mutableStateOf("") }
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp
            ) {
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
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularHeaderIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = MadadStrings.backContentDesc.get(lang),
                            onClick = onBack,
                            testTag = "chat_back_btn"
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.size(44.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(BrandPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Build,
                                    contentDescription = otherPartyName,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(BrandSecondary)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = otherPartyName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!isDirectChat) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(BrandSecondary)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                }
                                Text(
                                    text = if (isDirectChat) {
                                        "${MadadStrings.directChatSubtitle.get(lang)} • ${booking.serviceTitle}"
                                    } else {
                                        "${MadadStrings.onlineLabel.get(lang)} • ${booking.serviceTitle}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDirectChat) MaterialTheme.colorScheme.onSurfaceVariant else BrandSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (!otherPartyPhone.isNullOrBlank()) {
                            CircularHeaderIconButton(
                                icon = Icons.Outlined.Call,
                                contentDescription = MadadStrings.callUserDesc.get(lang),
                                onClick = {
                                    MadadStrings.launchSafeDialer(
                                        context = context,
                                        rawPhone = otherPartyPhone,
                                        unavailableMessage = MadadStrings.phoneUnavailableToast.get(lang)
                                    )
                                },
                                testTag = "chat_call_btn"
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Quick Share Area Pill (only when area label is known)
                        if (booking.areaLabel.isNotBlank()) {
                            Surface(
                                onClick = {
                                    onSendMessage(
                                        "${MadadStrings.sharedLocationTitle.get(lang)}: ${booking.areaLabel}",
                                        BookingMessageType.LOCATION,
                                        booking.areaLabel
                                    )
                                },
                                shape = RoundedCornerShape(18.dp),
                                color = BrandPrimary.copy(alpha = 0.10f),
                                modifier = Modifier.testTag("chat_share_location_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = BrandPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = MadadStrings.shareLocationChip.get(lang),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = BrandPrimary
                                    )
                                }
                            }
                        }

                        val isChatOpen = isDirectChat || booking.status in listOf(
                            BookingStatus.REQUESTED.value,
                            BookingStatus.ACCEPTED.value,
                            BookingStatus.TIME_PROPOSED.value,
                            BookingStatus.IN_PROGRESS.value
                        )
                        if (isChatOpen) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = draftText,
                                    onValueChange = { if (it.length <= 500) draftText = it },
                                    placeholder = {
                                        Text(
                                            text = MadadStrings.typeMessagePlaceholder.get(lang),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    shape = RoundedCornerShape(26.dp),
                                    maxLines = 3,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.colorScheme.background,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                        focusedBorderColor = BrandPrimary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("chat_message_input")
                                )

                                Surface(
                                    onClick = {
                                        val clean = draftText.trim()
                                        if (clean.isNotEmpty() && !sendBusy) {
                                            onSendMessage(clean, BookingMessageType.TEXT, null)
                                            draftText = ""
                                        }
                                    },
                                    shape = CircleShape,
                                    color = if (draftText.isNotBlank()) BrandPrimary else BrandPrimary.copy(alpha = 0.4f),
                                    modifier = Modifier
                                        .size(50.dp)
                                        .testTag("chat_send_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = MadadStrings.sendMessageDesc.get(lang),
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = MadadStrings.payDirectlyOnVisitNote.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(12.dp)
                                )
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
                .consumeWindowInsets(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (messagesState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrandPrimary)
                    }
                }

                is UiState.Error -> {
                    Text(
                        text = messagesState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                is UiState.Success -> {
                    if (messages.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isDirectChat) {
                                    MadadStrings.directChatNoMessagesHint.get(lang)
                                } else {
                                    MadadStrings.noMessagesYetNote.get(lang)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(messages, key = { it.id.ifBlank { "${it.senderId}_${it.text.hashCode()}" } }) { msg ->
                                val isMine = msg.senderId == currentUserId
                                if (msg.messageType == BookingMessageType.LOCATION.value) {
                                    LocationChatCardBubble(
                                        message = msg,
                                        isMine = isMine,
                                        lang = lang,
                                        onViewOnMap = {
                                            com.example.core.LocationHelper.openAreaOrCoordsInMaps(
                                                context = context,
                                                areaId = booking.areaId,
                                                label = msg.locationLabel ?: booking.areaLabel
                                            )
                                        }
                                    )
                                } else {
                                    TextChatBubble(message = msg, isMine = isMine)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TextChatBubble(
    message: BookingMessage,
    isMine: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isMine) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(BrandPrimary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.HomeRepairService,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 18.dp
            ),
            color = if (isMine) BrandPrimary else MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = MadadStrings.formatPktTimeOnly(message.createdAt),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = if (isMine) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isMine) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationChatCardBubble(
    message: BookingMessage,
    isMine: Boolean,
    lang: AppLanguage,
    onViewOnMap: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f)),
            modifier = Modifier.widthIn(max = 270.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BrandPrimary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = MadadStrings.sharedLocationTitle.get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = message.locationLabel ?: message.text,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                OutlinedButton(
                    onClick = onViewOnMap,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Map,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = MadadStrings.viewOnMapBtn.get(lang),
                        color = BrandPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun bookingStatusColors(status: String, lang: AppLanguage): Triple<String, Color, Color> = when (BookingStatus.fromRaw(status)) {
    BookingStatus.REQUESTED -> Triple(MadadStrings.statusRequestedLabel.get(lang), BrandPrimary.copy(alpha = 0.12f), BrandPrimary)
    BookingStatus.ACCEPTED -> Triple(MadadStrings.statusAcceptedLabel.get(lang), BrandSecondary.copy(alpha = 0.14f), BrandSecondary)
    BookingStatus.TIME_PROPOSED -> Triple(MadadStrings.statusTimeProposedLabel.get(lang), BrandWarning.copy(alpha = 0.14f), BrandWarning)
    BookingStatus.IN_PROGRESS -> Triple(MadadStrings.statusInProgressLabel.get(lang), BrandPrimaryBright.copy(alpha = 0.14f), BrandPrimary)
    BookingStatus.COMPLETED -> Triple(MadadStrings.stepCompleted.get(lang), BrandSecondary.copy(alpha = 0.16f), BrandSecondary)
    BookingStatus.DECLINED -> Triple(MadadStrings.statusDeclinedLabel.get(lang), BrandError.copy(alpha = 0.12f), BrandError)
    BookingStatus.CANCELLED -> Triple(MadadStrings.statusCancelledLabel.get(lang), BrandError.copy(alpha = 0.12f), BrandError)
    BookingStatus.DISPUTED -> Triple(MadadStrings.statusDisputedLabel.get(lang), BrandError.copy(alpha = 0.14f), BrandError)
}
