package com.example.ui.provider

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.MadadStrings
import com.example.core.PaymentValidationHelper
import com.example.data.firebase.UiState
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.ProviderProfile
import com.example.data.model.ServiceCategory
import com.example.data.model.VerificationStatus
import android.widget.Toast
import com.example.data.model.EscrowConfig
import com.example.data.model.EscrowStatus
import com.example.data.model.PaymentRecord
import com.example.data.model.ProviderWallet
import com.example.data.model.WithdrawalMethod
import com.example.data.model.WithdrawalRequest
import com.example.data.model.WithdrawalStatus
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryBright
import com.example.ui.theme.BrandSecondary
import com.google.firebase.Timestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

private data class WalletLedgerItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val dateLabel: String,
    val amountPkr: Long,
    val isCredit: Boolean,
    val sortEpochSec: Long,
    val statusBadge: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderWalletScreen(
    lang: AppLanguage,
    provider: ProviderProfile,
    categories: List<ServiceCategory>,
    bookingsState: UiState<List<Booking>>,
    withdrawalsState: UiState<List<WithdrawalRequest>>,
    walletState: UiState<ProviderWallet?> = UiState.Success(null),
    paymentRecordsState: UiState<List<PaymentRecord>> = UiState.Success(emptyList()),
    unreadNotificationCount: Int,
    onBackToDashboard: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenWithdraw: (availableBalancePkr: Long) -> Unit,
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
    val wallet = (walletState as? UiState.Success)?.data
    val paymentRecords = (paymentRecordsState as? UiState.Success)?.data.orEmpty()
    val withdrawals = (withdrawalsState as? UiState.Success)?.data.orEmpty()

    val availableBalancePkr = (wallet?.availableBalancePkr ?: 0L).coerceAtLeast(0L)
    val heldBalancePkr = (wallet?.heldBalancePkr ?: 0L).coerceAtLeast(0L)
    val pendingWithdrawalPkr = (wallet?.pendingWithdrawalPkr ?: 0L).coerceAtLeast(0L)
    val totalWithdrawnPkr = (wallet?.totalWithdrawnPkr ?: 0L).coerceAtLeast(0L)
    val totalCommissionPkr = (wallet?.totalCommissionPkr ?: 0L).coerceAtLeast(0L)
    val totalEarningsPkr = (wallet?.totalEarnedPkr ?: 0L).coerceAtLeast(0L)

    val completedBookings = remember(bookings) {
        bookings.filter { it.status == BookingStatus.COMPLETED.value }
    }
    val thisMonthEarningsPkr = remember(paymentRecords) {
        val nowCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Karachi"))
        val curYear = nowCal.get(Calendar.YEAR)
        val curMonth = nowCal.get(Calendar.MONTH)
        paymentRecords.filter { rec ->
            if (rec.escrowStatus != EscrowStatus.RELEASED.value) return@filter false
            val ts = rec.releasedAt ?: rec.updatedAt ?: rec.createdAt ?: return@filter false
            val c = Calendar.getInstance(TimeZone.getTimeZone("Asia/Karachi")).apply {
                time = ts.toDate()
            }
            c.get(Calendar.YEAR) == curYear && c.get(Calendar.MONTH) == curMonth
        }.sumOf { it.providerNetPkr }
    }

    var selectedPeriodName by rememberSaveable { mutableStateOf(EarningsPeriod.THIS_MONTH.name) }
    val selectedPeriod = remember(selectedPeriodName) {
        EarningsPeriod.entries.firstOrNull { it.name == selectedPeriodName } ?: EarningsPeriod.THIS_MONTH
    }
    var selectedBucketIndex by remember(selectedPeriod) { mutableStateOf<Int?>(null) }
    var showAllTransactionsSheet by remember { mutableStateOf(false) }

    val analytics = remember(paymentRecords, completedBookings, selectedPeriod, lang) {
        computeEarningsAnalytics(
            paymentRecords = paymentRecords,
            completedBookings = completedBookings,
            period = selectedPeriod,
            lang = lang
        )
    }

    val ledgerItems = remember(paymentRecords, withdrawals, lang) {
        val payItems = paymentRecords.map { rec ->
            val ts = rec.releasedAt ?: rec.verifiedAt ?: rec.createdAt
            val statusBadge = when (EscrowStatus.fromRaw(rec.escrowStatus)) {
                EscrowStatus.INITIATED -> MadadStrings.escrowInitiatedLabel.get(lang)
                EscrowStatus.HELD -> MadadStrings.heldInEscrowLabel.get(lang)
                EscrowStatus.RELEASED -> MadadStrings.escrowReleasedLabel.get(lang)
                EscrowStatus.FAILED -> MadadStrings.escrowFailedLabel.get(lang)
                EscrowStatus.REFUNDED -> MadadStrings.escrowRefundedLabel.get(lang)
                else -> rec.escrowStatus
            }
            WalletLedgerItem(
                id = "pay_${rec.bookingId}",
                title = "${rec.serviceTitle} (${rec.customerName})",
                subtitle = "Ref: ${rec.merchantTxnRefNo.ifBlank { rec.bookingId.take(10) }}",
                dateLabel = MadadStrings.formatPktTimestamp(ts),
                amountPkr = rec.providerNetPkr,
                isCredit = true,
                sortEpochSec = ts?.seconds ?: 0L,
                statusBadge = statusBadge
            )
        }
        val wItems = withdrawals.map { w ->
            val ts = w.updatedAt ?: w.createdAt
            WalletLedgerItem(
                id = "wd_${w.id}",
                title = "${MadadStrings.withdrawalDebitLabel.get(lang)} (${w.method})",
                subtitle = w.accountLabel,
                dateLabel = MadadStrings.formatPktTimestamp(ts),
                amountPkr = w.amountPkr,
                isCredit = false,
                sortEpochSec = ts?.seconds ?: 0L,
                statusBadge = w.status
            )
        }
        (payItems + wItems).sortedByDescending { it.sortEpochSec }
    }

    val primaryCategory = categories.firstOrNull { it.id in provider.categoryIds }?.let {
        if (lang == AppLanguage.UR) it.nameUr else it.nameEn
    } ?: MadadStrings.navServices.get(lang)
    val isVerified = VerificationStatus.fromRaw(provider.verificationStatus) == VerificationStatus.VERIFIED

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
            // Top Bar: Back + MADAD Brand + Notification Bell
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
                        .testTag("wallet_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = MadadStrings.backContentDesc.get(lang),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Brush.linearGradient(listOf(BrandPrimaryBright, BrandPrimary))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "T",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                    }
                    Text(
                        text = MadadStrings.appName.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = BrandPrimary
                    )
                }

                Surface(
                    onClick = onOpenNotifications,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("wallet_notifications_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = MadadStrings.notificationsTitle.get(lang),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                        if (unreadNotificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 8.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(BrandError),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = unreadNotificationCount.coerceAtMost(9).toString(),
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Provider Identity Row
            Surface(
                onClick = onOpenEditProfile,
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wallet_provider_header")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(64.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = BrandPrimary.copy(alpha = 0.14f),
                            border = BorderStroke(2.dp, BrandPrimary.copy(alpha = 0.35f)),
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
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(BrandPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = provider.displayName,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isVerified) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = MadadStrings.statusVerified.get(lang),
                                    tint = BrandSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = primaryCategory,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = MadadStrings.actionEditProfile.get(lang),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Available Balance Gradient Hero Card + Withdraw CTA
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(BrandPrimaryBright, BrandPrimary))
                        )
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = MadadStrings.availableBalanceLabel.get(lang),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.92f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (walletState is UiState.Loading) "…" else MadadStrings.formatPkr(availableBalancePkr, lang),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("wallet_available_balance_text")
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = MadadStrings.instantPayoutsSubtitle.get(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                    }

                    Button(
                        onClick = { onOpenWithdraw(availableBalancePkr) },
                        enabled = walletState !is UiState.Loading && availableBalancePkr >= EscrowConfig.MIN_WITHDRAWAL_PKR,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = BrandPrimary,
                            disabledContainerColor = Color.White.copy(alpha = 0.45f),
                            disabledContentColor = Color.White.copy(alpha = 0.9f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wallet_withdraw_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = MadadStrings.withdrawBtn.get(lang),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (walletState !is UiState.Loading && availableBalancePkr < EscrowConfig.MIN_WITHDRAWAL_PKR) {
                        Text(
                            text = MadadStrings.walletNoBalanceHint.get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            // 3 Escrow Metric Stat Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WalletMetricCard(
                    icon = Icons.Outlined.VerifiedUser,
                    label = MadadStrings.heldInEscrowLabel.get(lang),
                    value = MadadStrings.formatPkr(heldBalancePkr, lang),
                    modifier = Modifier.weight(1f)
                )
                WalletMetricCard(
                    icon = Icons.Outlined.CalendarToday,
                    label = MadadStrings.pendingWithdrawalLabel.get(lang),
                    value = MadadStrings.formatPkr(pendingWithdrawalPkr, lang),
                    modifier = Modifier.weight(1f)
                )
                WalletMetricCard(
                    icon = Icons.Outlined.BarChart,
                    label = MadadStrings.totalWithdrawnLabel.get(lang),
                    value = MadadStrings.formatPkr(totalWithdrawnPkr, lang),
                    modifier = Modifier.weight(1f)
                )
            }

            // Lifetime Summary Row (Net Earned & 10% Commission)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WalletMetricCard(
                    icon = Icons.Outlined.WorkOutline,
                    label = MadadStrings.totalEarningsLabel.get(lang),
                    value = MadadStrings.formatPkr(totalEarningsPkr, lang),
                    modifier = Modifier.weight(1f)
                )
                WalletMetricCard(
                    icon = Icons.Outlined.Info,
                    label = MadadStrings.commissionInfoLabel.get(lang),
                    value = MadadStrings.formatPkr(totalCommissionPkr, lang),
                    modifier = Modifier.weight(1f)
                )
            }

            // Earnings Analytics Chart Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = MadadStrings.earningsAnalyticsTitle.get(lang),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = selectedPeriod.subtitle(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandSecondary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.UR) "${analytics.jobCount} مکمل" else "${analytics.jobCount} jobs",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = BrandSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Multi-Range Filter Chips (Today / This Week / This Month / All Time)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EarningsPeriod.entries.forEach { period ->
                            val isSelected = period == selectedPeriod
                            Surface(
                                onClick = {
                                    selectedPeriodName = period.name
                                    selectedBucketIndex = null
                                },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) BrandPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = if (isSelected) null else BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("wallet_period_${period.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = period.label(lang),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Period Summary KPI Row
                    val focusedIdx = selectedBucketIndex?.takeIf { it in analytics.buckets.indices }
                    val displayTotal = if (focusedIdx != null) analytics.buckets[focusedIdx].amountPkr else analytics.totalPkr
                    val displayLabel = if (focusedIdx != null) {
                        analytics.buckets[focusedIdx].label
                    } else {
                        selectedPeriod.label(lang)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = displayLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = MadadStrings.formatPkr(displayTotal, lang),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.5).sp
                                ),
                                color = if (focusedIdx != null) BrandPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (lang == AppLanguage.UR) "زیادہ سے زیادہ" else "Peak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatCompactPkr(analytics.peakPkr),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BrandSecondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (lang == AppLanguage.UR) "اوسط" else "Avg",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatCompactPkr(analytics.avgPkr),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    EarningsAreaChart(
                        buckets = analytics.buckets,
                        selectedIndex = focusedIdx,
                        onSelectBucket = { idx ->
                            selectedBucketIndex = if (selectedBucketIndex == idx) null else idx
                        },
                        emptyNote = if (lang == AppLanguage.UR) {
                            "اس مدت میں ابھی کوئی مکمل کمائی نہیں۔ بکنگ مکمل ہوتے ہی گراف اپڈیٹ ہوگا۔"
                        } else {
                            "No completed earnings in this period yet. Tap a point later to inspect exact amounts."
                        }
                    )
                }
            }

            // Recent Transactions Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = MadadStrings.recentTransactionsTitle.get(lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = { showAllTransactionsSheet = true },
                    modifier = Modifier.testTag("wallet_view_all_transactions")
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

            if (bookingsState is UiState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BrandPrimary)
                }
            } else if (ledgerItems.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = MadadStrings.noTransactionsYet.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    )
                }
            } else {
                ledgerItems.take(4).forEach { item ->
                    WalletTransactionCard(item = item, lang = lang)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showAllTransactionsSheet) {
        ModalBottomSheet(onDismissRequest = { showAllTransactionsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = MadadStrings.allTransactionsTitle.get(lang),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                if (ledgerItems.isEmpty()) {
                    Text(
                        text = MadadStrings.noTransactionsYet.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        modifier = Modifier.height(340.dp)
                    ) {
                        items(ledgerItems, key = { it.id }) { item ->
                            WalletTransactionCard(item = item, lang = lang)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletMetricCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BrandPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp,
                    lineHeight = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EarningsAreaChart(
    buckets: List<EarningsBucket>,
    selectedIndex: Int?,
    onSelectBucket: (Int) -> Unit,
    emptyNote: String
) {
    val rawMax = buckets.maxOfOrNull { it.amountPkr } ?: 0L
    val hasEarnings = rawMax > 0L
    val ceiling = remember(rawMax) { computeNiceChartCeiling(rawMax) }
    val step = ceiling / 4L
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val lineColor = if (hasEarnings) BrandPrimary else MaterialTheme.colorScheme.outlineVariant
    val accentFillTop = if (hasEarnings) BrandPrimary.copy(alpha = 0.26f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Y-axis Labels (aligned to 5 dashed horizontal gridlines)
            Column(
                modifier = Modifier
                    .width(40.dp)
                    .height(164.dp)
                    .padding(top = 6.dp, bottom = 6.dp, end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                listOf(ceiling, step * 3L, step * 2L, step, 0L).forEach { tick ->
                    Text(
                        text = formatAxisTick(tick),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            // Interactive Smooth Area Chart Canvas
            Box(modifier = Modifier.weight(1f)) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(164.dp)
                        .testTag("wallet_earnings_chart_canvas")
                        .pointerInput(buckets) {
                            detectTapGestures { offset ->
                                if (buckets.size < 2) return@detectTapGestures
                                val padH = 12.dp.toPx()
                                val usableW = (size.width - padH * 2f).coerceAtLeast(1f)
                                val frac = ((offset.x - padH) / usableW).coerceIn(0f, 1f)
                                val idx = kotlin.math.round(frac * (buckets.size - 1)).toInt()
                                    .coerceIn(0, buckets.lastIndex)
                                onSelectBucket(idx)
                            }
                        }
                ) {
                    val padH = 12.dp.toPx()
                    val padV = 12.dp.toPx()
                    val usableW = (size.width - padH * 2f).coerceAtLeast(10f)
                    val usableH = (size.height - padV * 2f).coerceAtLeast(10f)
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                    // 5 dashed horizontal gridlines
                    for (i in 0..4) {
                        val y = padV + usableH * (i / 4f)
                        drawLine(
                            color = gridColor,
                            start = Offset(padH, y),
                            end = Offset(size.width - padH, y),
                            strokeWidth = if (i == 4) 1.2.dp.toPx() else 0.9.dp.toPx(),
                            pathEffect = if (i == 4) null else dashEffect
                        )
                    }

                    if (buckets.size >= 2) {
                        val stepX = usableW / (buckets.size - 1).coerceAtLeast(1)
                        val points = buckets.mapIndexed { idx, bucket ->
                            val ratio = (bucket.amountPkr.toFloat() / ceiling.toFloat()).coerceIn(0f, 1f)
                            Offset(
                                x = padH + idx * stepX,
                                y = padV + usableH * (1f - ratio)
                            )
                        }

                        // Active vertical guide line when tapped
                        if (selectedIndex != null && selectedIndex in points.indices) {
                            val activePt = points[selectedIndex]
                            drawLine(
                                color = BrandPrimary.copy(alpha = 0.45f),
                                start = Offset(activePt.x, padV),
                                end = Offset(activePt.x, padV + usableH),
                                strokeWidth = 1.2.dp.toPx(),
                                pathEffect = dashEffect
                            )
                        }

                        val linePath = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                val prev = points[i - 1]
                                val cur = points[i]
                                val midX = (prev.x + cur.x) / 2f
                                cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
                            }
                        }

                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(points.last().x, padV + usableH)
                            lineTo(points.first().x, padV + usableH)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    accentFillTop,
                                    accentFillTop.copy(alpha = 0.01f)
                                ),
                                startY = padV,
                                endY = padV + usableH
                            )
                        )

                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(
                                width = if (hasEarnings) 2.8.dp.toPx() else 1.8.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = if (hasEarnings) null else dashEffect
                            )
                        )

                        points.forEachIndexed { idx, pt ->
                            val isActive = idx == selectedIndex
                            if (isActive) {
                                drawCircle(
                                    color = BrandPrimary.copy(alpha = 0.18f),
                                    radius = 10.dp.toPx(),
                                    center = pt
                                )
                            }
                            if (hasEarnings || isActive) {
                                drawCircle(
                                    color = surfaceColor,
                                    radius = if (isActive) 5.5.dp.toPx() else 3.5.dp.toPx(),
                                    center = pt
                                )
                                drawCircle(
                                    color = if (isActive) BrandPrimary else lineColor,
                                    radius = if (isActive) 5.5.dp.toPx() else 3.5.dp.toPx(),
                                    center = pt,
                                    style = Stroke(width = if (isActive) 2.5.dp.toPx() else 2.dp.toPx())
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dynamic X-axis Labels aligned under every data point
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 42.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            buckets.forEachIndexed { idx, bucket ->
                val isSelected = idx == selectedIndex
                Text(
                    text = bucket.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp
                    ),
                    color = if (isSelected) BrandPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.clickable { onSelectBucket(idx) }
                )
            }
        }

        if (!hasEarnings) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = emptyNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun WalletTransactionCard(
    item: WalletLedgerItem,
    lang: AppLanguage
) {
    val accentColor = if (item.isCredit) BrandSecondary else BrandError
    val prefix = if (item.isCredit) "+ " else "- "

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.isCredit) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$prefix${MadadStrings.formatPkr(item.amountPkr, lang)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = accentColor
                )
                Text(
                    text = item.statusBadge ?: item.dateLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WithdrawalRequestScreen(
    lang: AppLanguage,
    availableBalancePkr: Long,
    defaultAccountPhone: String,
    savedDefaultMethod: String = "",
    savedDefaultAccount: String = "",
    savedDefaultBank: String = "",
    savedDefaultTitle: String = "",
    isBusy: Boolean,
    serverError: String?,
    onBack: () -> Unit,
    onSubmitWithdrawal: (
        amountPkr: Long,
        feePkr: Long,
        method: WithdrawalMethod,
        accountLabel: String,
        accountRaw: String,
        bankName: String,
        holderTitle: String
    ) -> Unit
) {
    BackHandler(enabled = !isBusy, onBack = onBack)
    val context = LocalContext.current
    var amountInput by rememberSaveable {
        mutableStateOf(
            if (availableBalancePkr >= EscrowConfig.MIN_WITHDRAWAL_PKR) availableBalancePkr.toString() else ""
        )
    }
    var selectedMethod by rememberSaveable {
        mutableStateOf(
            if (savedDefaultMethod.equals("EASYPAISA", ignoreCase = true)) WithdrawalMethod.EASYPAISA
            else WithdrawalMethod.JAZZCASH
        )
    }
    var accountPhone by rememberSaveable {
        mutableStateOf(savedDefaultAccount.ifBlank { defaultAccountPhone })
    }
    var holderName by rememberSaveable {
        mutableStateOf(savedDefaultTitle)
    }
    var localError by remember { mutableStateOf<String?>(null) }

    val parsedAmount = remember(amountInput) {
        amountInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
    }

    Scaffold(
        modifier = Modifier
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
                    Surface(
                        onClick = { if (!isBusy) onBack() },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("withdrawal_back_button")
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
                        text = MadadStrings.withdrawalRequestTitle.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Server Balance Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = BrandPrimary.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = MadadStrings.availableBalanceLabel.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = MadadStrings.formatPkr(availableBalancePkr, lang),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrandPrimary
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                tint = BrandSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                // Amount Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = MadadStrings.withdrawAmountTitle.get(lang),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { raw ->
                                    if (!isBusy) {
                                        amountInput = raw.filter { it.isDigit() }.take(7)
                                        localError = null
                                    }
                                },
                                placeholder = { Text(MadadStrings.enterAmountMinHint.get(lang)) },
                                prefix = { Text("Rs. ", fontWeight = FontWeight.Bold) },
                                singleLine = true,
                                enabled = !isBusy,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("withdrawal_amount_input")
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(500L, 1000L, 2000L, 5000L)
                                    .filter { it <= availableBalancePkr }
                                    .forEach { preset ->
                                        FilterChip(
                                            selected = parsedAmount == preset,
                                            onClick = {
                                                if (!isBusy) {
                                                    amountInput = preset.toString()
                                                    localError = null
                                                }
                                            },
                                            label = { Text("Rs. $preset") },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        )
                                    }
                                if (availableBalancePkr >= EscrowConfig.MIN_WITHDRAWAL_PKR) {
                                    FilterChip(
                                        selected = parsedAmount == availableBalancePkr,
                                        onClick = {
                                            if (!isBusy) {
                                                amountInput = availableBalancePkr.toString()
                                                localError = null
                                            }
                                        },
                                        label = { Text("Max") },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    )
                                }
                            }
                        }
                    }
                }

                // Payout Method & Account Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = MadadStrings.payoutMethodLabel.get(lang),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilterChip(
                                    selected = selectedMethod == WithdrawalMethod.JAZZCASH,
                                    onClick = { if (!isBusy) selectedMethod = WithdrawalMethod.JAZZCASH },
                                    label = { Text(MadadStrings.methodJazzCash.get(lang)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandPrimary.copy(alpha = 0.16f),
                                        selectedLabelColor = BrandPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("withdrawal_method_jazzcash")
                                )
                                FilterChip(
                                    selected = selectedMethod == WithdrawalMethod.EASYPAISA,
                                    onClick = { if (!isBusy) selectedMethod = WithdrawalMethod.EASYPAISA },
                                    label = { Text(MadadStrings.methodEasyPaisa.get(lang)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandSecondary.copy(alpha = 0.16f),
                                        selectedLabelColor = BrandSecondary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("withdrawal_method_easypaisa")
                                )
                            }

                            OutlinedTextField(
                                value = accountPhone,
                                onValueChange = {
                                    if (!isBusy) {
                                        accountPhone = it.take(20)
                                        localError = null
                                    }
                                },
                                label = { Text(MadadStrings.payoutAccountLabel.get(lang)) },
                                placeholder = { Text(MadadStrings.payoutAccountHint.get(lang)) },
                                singleLine = true,
                                enabled = !isBusy,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("withdrawal_account_input")
                            )

                            OutlinedTextField(
                                value = holderName,
                                onValueChange = {
                                    if (!isBusy) {
                                        holderName = it.take(50)
                                        localError = null
                                    }
                                },
                                label = { Text(MadadStrings.holderNameLabel.get(lang)) },
                                placeholder = { Text(MadadStrings.holderNameHint.get(lang)) },
                                singleLine = true,
                                enabled = !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("withdrawal_holder_input")
                            )
                        }
                    }
                }

                // Summary Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = MadadStrings.withdrawalFeeLabel.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Rs. 0",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = BrandSecondary
                                )
                            }
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = MadadStrings.youWillReceiveLabel.get(lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = MadadStrings.formatPkr(parsedAmount, lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrandPrimary
                                )
                            }
                            Text(
                                text = MadadStrings.transactionsSecureNote.get(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                val errMsg = localError ?: serverError
                if (errMsg != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandError.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandError,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            if (isBusy) return@Button
                            localError = null
                            if (parsedAmount < EscrowConfig.MIN_WITHDRAWAL_PKR) {
                                localError = MadadStrings.minWithdrawalError.get(lang)
                                return@Button
                            }
                            if (parsedAmount > availableBalancePkr) {
                                localError = MadadStrings.insufficientBalanceError.get(lang)
                                return@Button
                            }
                            val validation = PaymentValidationHelper.validateWithdrawalInput(
                                method = selectedMethod,
                                accountRaw = accountPhone,
                                holderTitle = holderName,
                                bankName = ""
                            )
                            if (!validation.valid) {
                                localError = MadadStrings.invalidPayoutAccountError.get(lang)
                                return@Button
                            }
                            onSubmitWithdrawal(
                                parsedAmount,
                                0L,
                                selectedMethod,
                                validation.formattedAccountLabel,
                                accountPhone.trim(),
                                "",
                                holderName.trim()
                            )
                        },
                        enabled = !isBusy && availableBalancePkr >= EscrowConfig.MIN_WITHDRAWAL_PKR,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("withdrawal_submit_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = MadadStrings.requestWithdrawalCta.get(lang),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

private enum class EarningsPeriod {
    TODAY,
    THIS_WEEK,
    THIS_MONTH,
    ALL_TIME;

    fun label(lang: AppLanguage): String = when (this) {
        TODAY -> if (lang == AppLanguage.UR) "آج" else "Today"
        THIS_WEEK -> if (lang == AppLanguage.UR) "یہ ہفتہ" else "This Week"
        THIS_MONTH -> if (lang == AppLanguage.UR) "یہ مہینہ" else "This Month"
        ALL_TIME -> if (lang == AppLanguage.UR) "مکمل" else "All Time"
    }

    fun subtitle(lang: AppLanguage): String = when (this) {
        TODAY -> if (lang == AppLanguage.UR) "آج کے اوقات کے مطابق" else "Hourly breakdown (PKT)"
        THIS_WEEK -> if (lang == AppLanguage.UR) "گزشتہ 7 دنوں کی تفصیل" else "Daily breakdown (Mon–Sun)"
        THIS_MONTH -> if (lang == AppLanguage.UR) "اس مہینے کے ہفتہ وار اعداد" else "Weekly breakdown"
        ALL_TIME -> if (lang == AppLanguage.UR) "گزشتہ 6 مہینوں کا رجحان" else "Last 6 months trend"
    }
}

private data class EarningsBucket(
    val label: String,
    val amountPkr: Long
)

private data class EarningsAnalyticsData(
    val buckets: List<EarningsBucket>,
    val totalPkr: Long,
    val peakPkr: Long,
    val avgPkr: Long,
    val jobCount: Int
)

private fun computeNiceChartCeiling(rawMax: Long): Long {
    if (rawMax <= 0L) return 1000L
    val candidates = listOf(400L, 1000L, 2000L, 4000L, 8000L, 10000L, 20000L, 40000L, 80000L, 100000L, 200000L, 500000L)
    candidates.firstOrNull { it >= rawMax }?.let { return it }
    val step = ((rawMax + 3L) / 4L)
    val mag = Math.pow(10.0, kotlin.math.floor(kotlin.math.log10(step.toDouble()))).toLong().coerceAtLeast(1L)
    val roundedStep = kotlin.math.ceil(step.toDouble() / mag.toDouble()).toLong() * mag
    return roundedStep * 4L
}

private fun formatAxisTick(tick: Long): String = when {
    tick >= 100_000L -> "${tick / 1000L}k"
    tick >= 1_000L && tick % 1_000L == 0L -> "${tick / 1_000L}k"
    tick >= 1_000L -> String.format("%.1fk", tick / 1000.0)
    else -> tick.toString()
}

private fun formatCompactPkr(amount: Long): String = when {
    amount >= 100_000L -> "Rs ${amount / 1000L}k"
    amount >= 1_000L && amount % 1_000L == 0L -> "Rs ${amount / 1000L}k"
    amount >= 1_000L -> String.format("Rs %.1fk", amount / 1000.0)
    else -> "Rs $amount"
}

private fun computeEarningsAnalytics(
    paymentRecords: List<PaymentRecord>,
    completedBookings: List<Booking>,
    period: EarningsPeriod,
    lang: AppLanguage
): EarningsAnalyticsData {
    val tz = TimeZone.getTimeZone("Asia/Karachi")
    val now = Calendar.getInstance(tz)
    val curYear = now.get(Calendar.YEAR)
    val curMonth = now.get(Calendar.MONTH)
    val curDayOfYear = now.get(Calendar.DAY_OF_YEAR)
    val curWeekYear = now.get(Calendar.WEEK_OF_YEAR)

    // Combine server-released escrow records with legacy/cash completed bookings without double counting
    val releasedBookingIds = paymentRecords
        .filter { it.escrowStatus == EscrowStatus.RELEASED.value }
        .map { it.bookingId }
        .toSet()

    val entries = mutableListOf<Pair<Timestamp, Long>>()
    paymentRecords.forEach { rec ->
        if (rec.escrowStatus == EscrowStatus.RELEASED.value) {
            val ts = rec.releasedAt ?: rec.updatedAt ?: rec.createdAt ?: return@forEach
            entries.add(ts to rec.providerNetPkr.coerceAtLeast(0L))
        }
    }
    completedBookings.forEach { b ->
        if (b.id !in releasedBookingIds) {
            val ts = b.completedAt ?: b.updatedAt ?: b.createdAt ?: return@forEach
            val amt = (b.finalAmountPkr ?: b.estimatedPricePkr).coerceAtLeast(0L)
            entries.add(ts to amt)
        }
    }

    val buckets: List<EarningsBucket>
    var jobCount = 0

    when (period) {
        EarningsPeriod.TODAY -> {
            val labels = listOf("12a", "4a", "8a", "12p", "4p", "8p")
            val sums = LongArray(6)
            entries.forEach { (ts, amt) ->
                val c = Calendar.getInstance(tz).apply { time = ts.toDate() }
                if (c.get(Calendar.YEAR) == curYear && c.get(Calendar.DAY_OF_YEAR) == curDayOfYear) {
                    val idx = (c.get(Calendar.HOUR_OF_DAY) / 4).coerceIn(0, 5)
                    sums[idx] += amt
                    jobCount++
                }
            }
            buckets = labels.mapIndexed { idx, lbl -> EarningsBucket(lbl, sums[idx]) }
        }

        EarningsPeriod.THIS_WEEK -> {
            val labels = if (lang == AppLanguage.UR) {
                listOf("پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ", "اتوار")
            } else {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            }
            val sums = LongArray(7)
            entries.forEach { (ts, amt) ->
                val c = Calendar.getInstance(tz).apply {
                    firstDayOfWeek = Calendar.MONDAY
                    time = ts.toDate()
                }
                if (c.get(Calendar.YEAR) == curYear && c.get(Calendar.WEEK_OF_YEAR) == curWeekYear) {
                    val dow = c.get(Calendar.DAY_OF_WEEK)
                    val idx = when (dow) {
                        Calendar.MONDAY -> 0
                        Calendar.TUESDAY -> 1
                        Calendar.WEDNESDAY -> 2
                        Calendar.THURSDAY -> 3
                        Calendar.FRIDAY -> 4
                        Calendar.SATURDAY -> 5
                        else -> 6
                    }
                    sums[idx] += amt
                    jobCount++
                }
            }
            buckets = labels.mapIndexed { idx, lbl -> EarningsBucket(lbl, sums[idx]) }
        }

        EarningsPeriod.THIS_MONTH -> {
            val labels = listOf("1–7", "8–14", "15–21", "22+")
            val sums = LongArray(4)
            entries.forEach { (ts, amt) ->
                val c = Calendar.getInstance(tz).apply { time = ts.toDate() }
                if (c.get(Calendar.YEAR) == curYear && c.get(Calendar.MONTH) == curMonth) {
                    val dom = c.get(Calendar.DAY_OF_MONTH)
                    val idx = when {
                        dom <= 7 -> 0
                        dom <= 14 -> 1
                        dom <= 21 -> 2
                        else -> 3
                    }
                    sums[idx] += amt
                    jobCount++
                }
            }
            buckets = labels.mapIndexed { idx, lbl -> EarningsBucket(lbl, sums[idx]) }
        }

        EarningsPeriod.ALL_TIME -> {
            val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            val keys = mutableListOf<Pair<Int, Int>>()
            val labels = mutableListOf<String>()
            for (offset in 5 downTo 0) {
                val c = Calendar.getInstance(tz).apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    add(Calendar.MONTH, -offset)
                }
                val y = c.get(Calendar.YEAR)
                val m = c.get(Calendar.MONTH)
                keys.add(y to m)
                labels.add(monthNames[m])
            }
            val sums = LongArray(6)
            entries.forEach { (ts, amt) ->
                val c = Calendar.getInstance(tz).apply { time = ts.toDate() }
                val key = c.get(Calendar.YEAR) to c.get(Calendar.MONTH)
                val idx = keys.indexOf(key)
                if (idx >= 0) {
                    sums[idx] += amt
                }
                jobCount++
            }
            buckets = labels.mapIndexed { idx, lbl -> EarningsBucket(lbl, sums[idx]) }
        }
    }

    val totalPkr = if (period == EarningsPeriod.ALL_TIME) {
        entries.sumOf { it.second }
    } else {
        buckets.sumOf { it.amountPkr }
    }
    val peakPkr = buckets.maxOfOrNull { it.amountPkr } ?: 0L
    val nonZero = buckets.count { it.amountPkr > 0L }.coerceAtLeast(1)
    val avgPkr = if (buckets.any { it.amountPkr > 0L }) buckets.sumOf { it.amountPkr } / nonZero else 0L

    return EarningsAnalyticsData(
        buckets = buckets,
        totalPkr = totalPkr,
        peakPkr = peakPkr,
        avgPkr = avgPkr,
        jobCount = jobCount
    )
}
