package com.example.ui.provider

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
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
    val withdrawals = (withdrawalsState as? UiState.Success)?.data.orEmpty()

    val completedBookings = remember(bookings) {
        bookings.filter { it.status == BookingStatus.COMPLETED.value }
    }
    val totalEarningsPkr = remember(completedBookings) {
        completedBookings.sumOf { it.estimatedPricePkr }
    }
    val thisMonthEarningsPkr = remember(completedBookings) {
        val nowCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Karachi"))
        val curYear = nowCal.get(Calendar.YEAR)
        val curMonth = nowCal.get(Calendar.MONTH)
        completedBookings.filter { booking ->
            val ts = booking.createdAt ?: return@filter true
            val c = Calendar.getInstance(TimeZone.getTimeZone("Asia/Karachi")).apply {
                time = ts.toDate()
            }
            c.get(Calendar.YEAR) == curYear && c.get(Calendar.MONTH) == curMonth
        }.sumOf { it.estimatedPricePkr }
    }
    val withdrawnPkr = remember(withdrawals) {
        withdrawals
            .filter { it.status != WithdrawalStatus.REJECTED.value }
            .sumOf { it.amountPkr }
    }
    val availableBalancePkr = remember(totalEarningsPkr, withdrawnPkr) {
        (totalEarningsPkr - withdrawnPkr).coerceAtLeast(0L)
    }

    var showAllTimeChart by rememberSaveable { mutableStateOf(false) }
    var showAllTransactionsSheet by remember { mutableStateOf(false) }

    val weeklyBuckets = remember(completedBookings, showAllTimeChart) {
        computeWeeklyBuckets(completedBookings, onlyThisMonth = !showAllTimeChart)
    }
    val chartHighlightTotal = if (showAllTimeChart) totalEarningsPkr else thisMonthEarningsPkr

    val ledgerItems = remember(completedBookings, withdrawals, lang) {
        val earningsEntries = completedBookings.map { b ->
            WalletLedgerItem(
                id = "earn_${b.id}",
                title = MadadStrings.bookingEarningLabel.get(lang),
                subtitle = "#${b.id.take(16)}",
                dateLabel = MadadStrings.formatPktTimestamp(b.createdAt).takeIf { it != "—" } ?: b.preferredAtText,
                amountPkr = b.estimatedPricePkr,
                isCredit = true,
                sortEpochSec = b.createdAt?.seconds ?: 0L
            )
        }
        val withdrawalEntries = withdrawals.map { w ->
            val methodName = when (WithdrawalMethod.fromRaw(w.method)) {
                WithdrawalMethod.JAZZCASH -> MadadStrings.methodJazzCash.get(lang)
                WithdrawalMethod.EASYPAISA -> MadadStrings.methodEasyPaisa.get(lang)
                WithdrawalMethod.BANK_TRANSFER -> MadadStrings.methodBankTransfer.get(lang)
            }
            WalletLedgerItem(
                id = "wd_${w.id}",
                title = "${MadadStrings.withdrawalDebitLabel.get(lang)} ($methodName)",
                subtitle = "#${w.id.take(16)}",
                dateLabel = MadadStrings.formatPktTimestamp(w.createdAt),
                amountPkr = w.amountPkr,
                isCredit = false,
                sortEpochSec = w.createdAt?.seconds ?: 0L,
                statusBadge = w.status
            )
        }
        (earningsEntries + withdrawalEntries).sortedByDescending { it.sortEpochSec }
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
                            text = "M",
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

            // Available Balance Gradient Hero Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(BrandPrimaryBright, BrandPrimary))
                        )
                        .padding(horizontal = 16.dp, vertical = 18.dp),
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
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.90f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = MadadStrings.formatPkr(availableBalancePkr, lang),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        onClick = { onOpenWithdraw(availableBalancePkr) },
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("wallet_withdraw_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = MadadStrings.withdrawBtn.get(lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BrandPrimary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // 3 Metric Stat Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WalletMetricCard(
                    icon = Icons.Outlined.BarChart,
                    label = MadadStrings.totalEarningsLabel.get(lang),
                    value = MadadStrings.formatPkr(totalEarningsPkr, lang),
                    modifier = Modifier.weight(1f)
                )
                WalletMetricCard(
                    icon = Icons.Outlined.CalendarToday,
                    label = MadadStrings.thisMonthLabel.get(lang),
                    value = MadadStrings.formatPkr(thisMonthEarningsPkr, lang),
                    modifier = Modifier.weight(1f)
                )
                WalletMetricCard(
                    icon = Icons.Outlined.WorkOutline,
                    label = MadadStrings.totalBookingsLabel.get(lang),
                    value = bookings.size.toString(),
                    modifier = Modifier.weight(0.88f)
                )
            }

            // Earnings Analytics Chart Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = MadadStrings.earningsAnalyticsTitle.get(lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Surface(
                            onClick = { showAllTimeChart = !showAllTimeChart },
                            shape = RoundedCornerShape(14.dp),
                            color = BrandPrimary.copy(alpha = 0.10f),
                            modifier = Modifier.testTag("wallet_chart_period_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (showAllTimeChart) MadadStrings.allTimeLabel.get(lang)
                                    else MadadStrings.thisMonthLabel.get(lang),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BrandPrimary
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    EarningsAreaChart(
                        buckets = weeklyBuckets,
                        highlightTotalText = MadadStrings.formatPkr(chartHighlightTotal, lang),
                        emptyNote = MadadStrings.noChartDataNote.get(lang),
                        lang = lang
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

            if (bookingsState is UiState.Loading || withdrawalsState is UiState.Loading) {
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
    buckets: List<Long>,
    highlightTotalText: String,
    emptyNote: String,
    lang: AppLanguage
) {
    val maxVal = (buckets.maxOrNull() ?: 0L).coerceAtLeast(1000L)
    val step = ((maxVal + 399L) / 3L / 100L).coerceAtLeast(1L) * 100L
    val ceiling = step * 3L
    val hasEarnings = buckets.any { it > 0L }
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                // Y-axis Labels
                Column(
                    modifier = Modifier
                        .height(140.dp)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    listOf(ceiling, step * 2L, step, 0L).forEach { tick ->
                        Text(
                            text = if (tick >= 1000L) "${tick / 1000L}k" else tick.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Smooth Area Chart Canvas
                Box(modifier = Modifier.weight(1f)) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val chartW = size.width
                        val chartH = size.height
                        val padH = 14.dp.toPx()
                        val usableH = (chartH - padH * 2f).coerceAtLeast(10f)

                        // Horizontal dashed/subtle grid lines
                        for (i in 0..3) {
                            val y = padH + usableH * (i / 3f)
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(chartW, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        if (buckets.size >= 2) {
                            val stepX = chartW / (buckets.size - 1).coerceAtLeast(1)
                            val points = buckets.mapIndexed { idx, value ->
                                val ratio = (value.toFloat() / ceiling.toFloat()).coerceIn(0f, 1f)
                                Offset(
                                    x = idx * stepX,
                                    y = padH + usableH * (1f - ratio)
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
                                lineTo(points.last().x, padH + usableH)
                                lineTo(points.first().x, padH + usableH)
                                close()
                            }

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        BrandPrimary.copy(alpha = 0.28f),
                                        BrandPrimary.copy(alpha = 0.02f)
                                    ),
                                    startY = padH,
                                    endY = padH + usableH
                                )
                            )

                            drawPath(
                                path = linePath,
                                color = BrandPrimary,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )

                            points.forEach { pt ->
                                drawCircle(
                                    color = surfaceColor,
                                    radius = 5.dp.toPx(),
                                    center = pt
                                )
                                drawCircle(
                                    color = BrandPrimary,
                                    radius = 5.dp.toPx(),
                                    center = pt,
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                            }
                        }
                    }

                    // Peak Tooltip Pill
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandPrimary,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 2.dp, end = 4.dp)
                    ) {
                        Text(
                            text = highlightTotalText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 28.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("1-7", "8-14", "15-21", "22-30").forEach { rangeLabel ->
                Text(
                    text = rangeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (!hasEarnings) {
            Text(
                text = emptyNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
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
    BackHandler(onBack = onBack)

    val initialMethod = remember(savedDefaultMethod) {
        WithdrawalMethod.entries.firstOrNull { it.value == savedDefaultMethod } ?: WithdrawalMethod.JAZZCASH
    }
    var amountInput by rememberSaveable { mutableStateOf("") }
    var selectedMethod by rememberSaveable { mutableStateOf(initialMethod) }
    var accountInput by rememberSaveable { mutableStateOf(savedDefaultAccount.ifBlank { defaultAccountPhone }) }
    var bankNameInput by rememberSaveable { mutableStateOf(savedDefaultBank) }
    var holderTitleInput by rememberSaveable { mutableStateOf(savedDefaultTitle) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val parsedAmount = amountInput.toLongOrNull() ?: 0L
    val flatFeePkr = if (parsedAmount >= 500L) 50L else 0L
    val netReceivePkr = (parsedAmount - flatFeePkr).coerceAtLeast(0L)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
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
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBack,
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

                    Surface(
                        onClick = { showHelpDialog = true },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("withdrawal_help_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.HeadsetMic,
                                contentDescription = MadadStrings.withdrawalHelpTitle.get(lang),
                                tint = BrandPrimary
                            )
                        }
                    }
                }

                // Available Balance Blue Gradient Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(BrandPrimaryBright, BrandPrimary)))
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = MadadStrings.availableBalanceLabel.get(lang),
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White.copy(alpha = 0.90f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = MadadStrings.formatPkr(availableBalancePkr, lang),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                    }
                }

                // Withdraw Amount Input
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = MadadStrings.withdrawAmountTitle.get(lang),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { raw ->
                            amountInput = raw.filter { it.isDigit() }.take(7)
                            validationError = null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = {
                            Text(
                                text = if (lang == AppLanguage.UR) "روپے" else "PKR",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = BrandPrimary,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        },
                        placeholder = {
                            Text(MadadStrings.enterAmountMinHint.get(lang))
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = BrandPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("withdrawal_amount_input")
                    )

                    // Quick Amount Preset Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(500L, 1000L, 2500L, 5000L).forEach { preset ->
                            val selected = parsedAmount == preset
                            Surface(
                                onClick = {
                                    amountInput = preset.toString()
                                    validationError = null
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) BrandPrimary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) BrandPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                ),
                                shadowElevation = if (selected) 2.dp else 0.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("withdrawal_preset_$preset")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.UR) "$preset" else "Rs $preset",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Payout Method Selector + Account Field
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = MadadStrings.payoutMethodLabel.get(lang),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        if (savedDefaultAccount.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BrandSecondary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = MadadStrings.savedDefaultChip.get(lang),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BrandSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            WithdrawalMethod.JAZZCASH to MadadStrings.methodJazzCash.get(lang),
                            WithdrawalMethod.EASYPAISA to MadadStrings.methodEasyPaisa.get(lang),
                            WithdrawalMethod.BANK_TRANSFER to MadadStrings.methodBankTransfer.get(lang)
                        ).forEach { (method, label) ->
                            val selected = selectedMethod == method
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedMethod = method
                                    validationError = null
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("payout_method_${method.name.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = holderTitleInput,
                        onValueChange = {
                            holderTitleInput = it.take(60)
                            validationError = null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        label = { Text(MadadStrings.payoutHolderTitleLabel.get(lang)) },
                        placeholder = { Text(MadadStrings.payoutHolderTitleHint.get(lang)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = BrandPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("withdrawal_holder_title_input")
                    )

                    if (selectedMethod == WithdrawalMethod.BANK_TRANSFER) {
                        OutlinedTextField(
                            value = bankNameInput,
                            onValueChange = {
                                bankNameInput = it.take(60)
                                validationError = null
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            label = { Text(MadadStrings.payoutBankNameLabel.get(lang)) },
                            placeholder = { Text(MadadStrings.payoutBankNameHint.get(lang)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = BrandPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("withdrawal_bank_name_input")
                        )
                    }

                    OutlinedTextField(
                        value = accountInput,
                        onValueChange = {
                            accountInput = it.take(60)
                            validationError = null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        label = { Text(MadadStrings.payoutAccountLabel.get(lang)) },
                        placeholder = {
                            Text(
                                if (selectedMethod == WithdrawalMethod.BANK_TRANSFER) {
                                    MadadStrings.payoutIbanOrAccountHint.get(lang)
                                } else {
                                    MadadStrings.payoutAccountHint.get(lang)
                                }
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = BrandPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("withdrawal_account_input")
                    )
                }

                // Fee Summary Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandPrimary.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${MadadStrings.withdrawalFeeLabel.get(lang)} ${MadadStrings.formatPkr(50L, lang)}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${MadadStrings.youWillReceiveLabel.get(lang)} ${MadadStrings.formatPkr(netReceivePkr, lang)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                val activeError = validationError ?: serverError
                if (!activeError.isNullOrBlank()) {
                    Text(
                        text = activeError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // Request Withdrawal Primary Button
                Button(
                    onClick = {
                        when {
                            parsedAmount < 500L -> validationError = MadadStrings.minWithdrawalError.get(lang)
                            parsedAmount > availableBalancePkr -> validationError = MadadStrings.insufficientBalanceError.get(lang)
                            else -> {
                                val res = PaymentValidationHelper.validateWithdrawalInput(
                                    method = selectedMethod,
                                    accountRaw = accountInput,
                                    holderTitle = holderTitleInput,
                                    bankName = bankNameInput
                                )
                                if (!res.valid) {
                                    validationError = when (res.errorKey) {
                                        "INVALID_HOLDER_TITLE" -> MadadStrings.invalidHolderTitleError.get(lang)
                                        "INVALID_WALLET_PHONE" -> MadadStrings.invalidWalletPhoneError.get(lang)
                                        "INVALID_BANK_NAME" -> MadadStrings.invalidBankNameError.get(lang)
                                        "INVALID_BANK_ACCOUNT" -> MadadStrings.invalidBankAccountError.get(lang)
                                        else -> MadadStrings.invalidPayoutAccountError.get(lang)
                                    }
                                } else {
                                    onSubmitWithdrawal(
                                        parsedAmount,
                                        50L,
                                        selectedMethod,
                                        res.formattedAccountLabel,
                                        accountInput.trim(),
                                        bankNameInput.trim(),
                                        holderTitleInput.trim()
                                    )
                                }
                            }
                        }
                    },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("submit_withdrawal_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = MadadStrings.requestWithdrawalCta.get(lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                // OR Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                    Text(
                        text = MadadStrings.orDividerLabel.get(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                }

                // Instant Withdrawals Card
                Card(
                    onClick = {
                        selectedMethod = WithdrawalMethod.EASYPAISA
                        if (accountInput.isBlank() && defaultAccountPhone.isNotBlank()) {
                            accountInput = defaultAccountPhone
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("instant_payouts_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(52.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(BrandPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = BrandSecondary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.BottomEnd)
                                    .background(MaterialTheme.colorScheme.surface, CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = MadadStrings.instantPayoutsTitle.get(lang),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = MadadStrings.payoutVerificationHonestNote.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Security Footer Note
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = MadadStrings.transactionsSecureNote.get(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(MadadStrings.withdrawalHelpTitle.get(lang)) },
            text = { Text(MadadStrings.withdrawalHelpBody.get(lang)) },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text(MadadStrings.closeBtn.get(lang))
                }
            }
        )
    }
}

private fun computeWeeklyBuckets(
    completedBookings: List<Booking>,
    onlyThisMonth: Boolean
): List<Long> {
    val buckets = longArrayOf(0L, 0L, 0L, 0L)
    val nowCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Karachi"))
    val curYear = nowCal.get(Calendar.YEAR)
    val curMonth = nowCal.get(Calendar.MONTH)

    completedBookings.forEachIndexed { index, booking ->
        val ts: Timestamp? = booking.createdAt
        if (ts != null) {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Karachi")).apply {
                time = ts.toDate()
            }
            if (!onlyThisMonth || (cal.get(Calendar.YEAR) == curYear && cal.get(Calendar.MONTH) == curMonth)) {
                val dom = cal.get(Calendar.DAY_OF_MONTH)
                val bucketIdx = when {
                    dom <= 7 -> 0
                    dom <= 14 -> 1
                    dom <= 21 -> 2
                    else -> 3
                }
                buckets[bucketIdx] += booking.estimatedPricePkr
            }
        } else {
            val bucketIdx = index % 4
            buckets[bucketIdx] += booking.estimatedPricePkr
        }
    }
    return buckets.toList()
}
