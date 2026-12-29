package com.example.ui.home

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLanguage
import com.example.core.MadadStrings
import com.example.core.MediaStorageHelper
import com.example.core.PaymentValidationHelper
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import android.graphics.Bitmap
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.EscrowConfig

private enum class PaymentChoice(
    val backendMethod: PaymentMethod,
    val badgeText: String,
    val accent: Color
) {
    JAZZCASH_ESCROW(PaymentMethod.JAZZCASH_ESCROW, "Merchant", Color(0xFFDC2626)),
    CASH_ON_DELIVERY(PaymentMethod.CASH_ON_DELIVERY, "Cash", Color(0xFF10B981))
}

@Composable
fun PaymentMethodScreen(
    lang: AppLanguage,
    draft: CustomerBookingDraft,
    isBusy: Boolean,
    submitError: String?,
    onBack: () -> Unit,
    onSubmitBooking: (
        paymentMethod: PaymentMethod,
        paymentOptionLabel: String,
        finalPricePkr: Long,
        paymentChannel: String,
        paymentReference: String?,
        receiptUri: Uri?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = !isBusy, onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var selectedChoice by rememberSaveable { mutableStateOf(PaymentChoice.JAZZCASH_ESCROW) }
    var escrowAmountInput by rememberSaveable {
        mutableStateOf(if (draft.basePricePkr > 0L) draft.basePricePkr.toString() else "")
    }
    var promoInput by rememberSaveable { mutableStateOf("") }
    var appliedDiscountPercent by rememberSaveable { mutableIntStateOf(0) }
    var promoFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var showPaymentInfoDialog by remember { mutableStateOf(false) }
    var tidReferenceInput by remember { mutableStateOf("") }
    var receiptUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    val receiptPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            localValidationError = null
            scope.launch {
                val cached = MediaStorageHelper.copyPickedImageToTempCache(context, uri)
                receiptUriString = (cached ?: uri).toString()
            }
        }
    }

    val parsedReceiptUri = remember(receiptUriString) {
        receiptUriString?.let { Uri.parse(it) }?.takeIf {
            MadadStrings.isSafeContentUri(it) || MediaStorageHelper.isAppOwnedCacheFileUri(context, it)
        }
    }
    val receiptThumbnail by produceState<ImageBitmap?>(initialValue = null, parsedReceiptUri) {
        value = if (parsedReceiptUri != null) {
            MediaStorageHelper.decodePreviewBitmap(context, parsedReceiptUri, maxDimension = 256)
        } else null
    }

    val parsedEscrowAmount = remember(escrowAmountInput) {
        escrowAmountInput.filter { it.isDigit() }.toLongOrNull() ?: 0L
    }
    val finalTotalPkr = if (selectedChoice == PaymentChoice.JAZZCASH_ESCROW) {
        parsedEscrowAmount.coerceAtLeast(0L)
    } else {
        draft.basePricePkr.coerceAtLeast(0L)
    }
    val rateDisplay = if (selectedChoice == PaymentChoice.JAZZCASH_ESCROW) {
        if (finalTotalPkr > 0L) MadadStrings.formatPkr(finalTotalPkr, lang)
        else MadadStrings.formatPkr(0L, lang)
    } else {
        draft.priceRangeLabel.ifBlank {
            if (finalTotalPkr > 0L) MadadStrings.formatPkr(finalTotalPkr, lang)
            else MadadStrings.quoteAfterInspectionLabel.get(lang)
        }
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
                        onClick = { if (!isBusy) onBack() },
                        testTag = "payment_back_btn"
                    )
                    Text(
                        text = MadadStrings.paymentMethodTitle.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    CircularHeaderIconButton(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        contentDescription = MadadStrings.securePaymentsTitle.get(lang),
                        onClick = { showPaymentInfoDialog = true },
                        testTag = "payment_info_btn"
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = MadadStrings.estimatedRateLabel.get(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = if (selectedChoice == PaymentChoice.JAZZCASH_ESCROW) {
                                        MadadStrings.payJazzCashEscrowTitle.get(lang)
                                    } else {
                                        MadadStrings.payCodTitle.get(lang)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selectedChoice == PaymentChoice.JAZZCASH_ESCROW) BrandPrimary else BrandSecondary
                                )
                            }
                            Text(
                                text = rateDisplay,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = BrandPrimary
                            )
                        }

                        val displayError = localValidationError ?: submitError
                        if (displayError != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BrandError.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = displayError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandError,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (isBusy) return@Button
                                localValidationError = null
                                if (selectedChoice == PaymentChoice.JAZZCASH_ESCROW) {
                                    if (finalTotalPkr <= 0L) {
                                        localValidationError = MadadStrings.escrowAmountRequiredError.get(lang)
                                        return@Button
                                    }
                                    if (!EscrowConfig.isBackendConfigured()) {
                                        localValidationError = MadadStrings.merchantNotConfiguredBody.get(lang)
                                        return@Button
                                    }
                                    onSubmitBooking(
                                        PaymentMethod.JAZZCASH_ESCROW,
                                        "JazzCash Merchant Escrow",
                                        finalTotalPkr,
                                        "JAZZCASH_MERCHANT",
                                        null,
                                        null
                                    )
                                } else {
                                    onSubmitBooking(
                                        PaymentMethod.CASH_ON_DELIVERY,
                                        MadadStrings.payCodTitle.en,
                                        finalTotalPkr,
                                        "CASH_ON_DELIVERY",
                                        null,
                                        null
                                    )
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(28.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("payment_proceed_btn")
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
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = MadadStrings.proceedToPayCta.get(lang),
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
            item {
            // Secure Payments Banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = BrandSecondary.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BrandSecondary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = BrandSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = MadadStrings.securePaymentsTitle.get(lang),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = MadadStrings.securePaymentsSubtitle.get(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            }

            // Option 1: JazzCash Escrow (Featured & Default)
            item(key = "pay_jazzcash_escrow") {
                PaymentOptionCard(
                    title = MadadStrings.payJazzCashEscrowTitle.get(lang),
                    subtitle = MadadStrings.payJazzCashEscrowSubtitle.get(lang),
                    badgeText = PaymentChoice.JAZZCASH_ESCROW.badgeText,
                    accent = PaymentChoice.JAZZCASH_ESCROW.accent,
                    icon = Icons.Outlined.AccountBalanceWallet,
                    selected = selectedChoice == PaymentChoice.JAZZCASH_ESCROW,
                    onClick = {
                        selectedChoice = PaymentChoice.JAZZCASH_ESCROW
                        localValidationError = null
                    },
                    testTag = "payment_option_jazzcash_escrow"
                )
            }

            if (selectedChoice == PaymentChoice.JAZZCASH_ESCROW) {
                item(key = "jazzcash_escrow_details") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, Color(0xFFDC2626).copy(alpha = 0.35f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("jazzcash_merchant_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // In-App Official JazzCash Merchant Gateway Banner (zero personal phone numbers)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFDC2626).copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFDC2626).copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = null,
                                            tint = Color(0xFFB91C1C),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = MadadStrings.merchantCheckoutTitle.get(lang),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color(0xFFB91C1C)
                                        )
                                        Text(
                                            text = MadadStrings.merchantCheckoutNote.get(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            if (!EscrowConfig.isBackendConfigured()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = BrandWarning.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, BrandWarning.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("merchant_setup_pending_banner")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = MadadStrings.merchantNotConfiguredTitle.get(lang),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = BrandWarning
                                        )
                                        Text(
                                            text = MadadStrings.merchantNotConfiguredBody.get(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Text(
                                text = MadadStrings.escrowHowItWorksNote.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // Amount Input (PKR)
                            OutlinedTextField(
                                value = escrowAmountInput,
                                onValueChange = { raw ->
                                    if (!isBusy) {
                                        escrowAmountInput = raw.filter { it.isDigit() }.take(7)
                                        localValidationError = null
                                    }
                                },
                                label = { Text(MadadStrings.escrowAmountLabel.get(lang)) },
                                placeholder = { Text(MadadStrings.escrowAmountHint.get(lang)) },
                                prefix = { Text("Rs. ", fontWeight = FontWeight.Bold) },
                                singleLine = true,
                                enabled = !isBusy,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("escrow_amount_input")
                            )
                        }
                    }
                }
            }

            // Option 2: Direct Cash on Visit
            item(key = "pay_cod") {
                PaymentOptionCard(
                    title = MadadStrings.payCodTitle.get(lang),
                    subtitle = MadadStrings.payCodSubtitle.get(lang),
                    badgeText = PaymentChoice.CASH_ON_DELIVERY.badgeText,
                    accent = PaymentChoice.CASH_ON_DELIVERY.accent,
                    icon = Icons.Outlined.Payments,
                    selected = selectedChoice == PaymentChoice.CASH_ON_DELIVERY,
                    onClick = {
                        selectedChoice = PaymentChoice.CASH_ON_DELIVERY
                        localValidationError = null
                    },
                    testTag = "payment_option_cod"
                )
            }

                item { Spacer(modifier = Modifier.height(6.dp)) }
            }
        }
    }

    if (showPaymentInfoDialog) {
        AlertDialog(
            onDismissRequest = { showPaymentInfoDialog = false },
            title = { Text(MadadStrings.securePaymentsTitle.get(lang), fontWeight = FontWeight.Bold) },
            text = { Text(MadadStrings.bookingPolicyBody.get(lang)) },
            confirmButton = {
                TextButton(onClick = { showPaymentInfoDialog = false }) {
                    Text(MadadStrings.closeBtn.get(lang))
                }
            }
        )
    }
}

@Composable
fun BookingSuccessScreen(
    lang: AppLanguage,
    bookingId: String,
    provider: ProviderProfile,
    scheduledText: String,
    categories: List<ServiceCategory>,
    onGoToMyBookings: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)
    val clipboard = LocalClipboardManager.current
    var copiedNotice by remember { mutableStateOf(false) }

    val primaryCategory = categories.firstOrNull { it.id == provider.categoryIds.firstOrNull() }
    val professionLabel = primaryCategory?.localizedName(lang)
        ?: MadadStrings.roleProviderLabel.get(lang)
    val categoryVisual = categoryVisualFor(primaryCategory?.iconKey ?: "build")
    val displayBookingId = bookingId

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onGoToMyBookings,
                            shape = RoundedCornerShape(28.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("success_go_to_bookings_btn")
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
                                        text = MadadStrings.goToMyBookingsCta.get(lang),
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

                        OutlinedButton(
                            onClick = onBackToHome,
                            shape = RoundedCornerShape(28.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("success_back_home_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Home,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = MadadStrings.backToHomeCta.get(lang),
                                color = MaterialTheme.colorScheme.onSurface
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
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { Spacer(modifier = Modifier.height(6.dp)) }

            item {
            // 3D-style Blue Checkmark + Confetti Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f - 8f

                    // Confetti pieces
                    val confetti = listOf(
                        Triple(Offset(cx - 115f, cy - 60f), -25f, Color(0xFF2563EB)),
                        Triple(Offset(cx + 105f, cy - 58f), 20f, Color(0xFFF59E0B)),
                        Triple(Offset(cx - 140f, cy + 5f), 30f, Color(0xFFF59E0B)),
                        Triple(Offset(cx + 135f, cy + 8f), -32f, Color(0xFF10B981)),
                        Triple(Offset(cx - 88f, cy + 58f), 15f, Color(0xFF60A5FA)),
                        Triple(Offset(cx + 92f, cy + 56f), -18f, Color(0xFF2563EB))
                    )
                    confetti.forEach { (pos, angle, color) ->
                        rotate(degrees = angle, pivot = pos) {
                            drawRoundRect(
                                color = color,
                                topLeft = pos,
                                size = Size(16f, 8f),
                                cornerRadius = CornerRadius(3f, 3f)
                            )
                        }
                    }

                    // Pedestal oval shadow
                    drawOval(
                        color = BrandPrimary.copy(alpha = 0.14f),
                        topLeft = Offset(cx - 90f, cy + 68f),
                        size = Size(180f, 32f)
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.9f),
                        topLeft = Offset(cx - 78f, cy + 62f),
                        size = Size(156f, 26f)
                    )

                    // Outer soft glow ring
                    drawCircle(
                        color = BrandPrimary.copy(alpha = 0.14f),
                        radius = 74f,
                        center = Offset(cx, cy)
                    )

                    // Main gradient circle
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(BrandPrimaryBright, BrandPrimary),
                            start = Offset(cx - 56f, cy - 56f),
                            end = Offset(cx + 56f, cy + 56f)
                        ),
                        radius = 60f,
                        center = Offset(cx, cy)
                    )

                    // Crisp white checkmark
                    val checkPath = Path().apply {
                        moveTo(cx - 24f, cy + 2f)
                        lineTo(cx - 6f, cy + 20f)
                        lineTo(cx + 26f, cy - 16f)
                    }
                    drawPath(
                        path = checkPath,
                        color = Color.White,
                        style = Stroke(width = 11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = MadadStrings.bookingSuccessTitle.get(lang),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = MadadStrings.bookingSuccessSubtitle.get(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Booking ID Copy Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.22f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = MadadStrings.bookingIdLabel.get(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = displayBookingId,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (copiedNotice) {
                            Text(
                                text = MadadStrings.copiedBookingIdToast.get(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(displayBookingId))
                            copiedNotice = true
                        },
                        modifier = Modifier.testTag("success_copy_booking_id")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = MadadStrings.bookingIdLabel.get(lang),
                            tint = BrandPrimary
                        )
                    }
                }
            }

            // Service Provider Summary Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(BrandPrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryVisual.icon,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = MadadStrings.serviceProviderLabel.get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = provider.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (provider.verificationStatus == VerificationStatus.VERIFIED.value) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = BrandSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = professionLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Honest Progress Stepper Timeline
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                SuccessTimelineRow(
                    title = MadadStrings.timelineConfirmedTitle.get(lang),
                    subtitle = scheduledText,
                    completed = true,
                    showBottomLine = true
                )
                SuccessTimelineRow(
                    title = MadadStrings.timelineConfirmedSubtitle.get(lang),
                    subtitle = MadadStrings.noReplyChooseAnotherHint.get(lang),
                    completed = false,
                    showBottomLine = true
                )
                SuccessTimelineRow(
                    title = MadadStrings.stepCompleted.get(lang),
                    subtitle = null,
                    completed = false,
                    showBottomLine = false
                )
            }
            }

                item { Spacer(modifier = Modifier.height(6.dp)) }
            }
        }
    }
}

@Composable
private fun PaymentOptionCard(
    title: String,
    subtitle: String,
    badgeText: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        shadowElevation = if (selected) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = BrandPrimary)
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.12f)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    ),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SuccessTimelineRow(
    title: String,
    subtitle: String?,
    completed: Boolean,
    showBottomLine: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        if (completed) BrandPrimary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (completed) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            if (showBottomLine) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(28.dp)
                        .background(
                            if (completed) BrandPrimary.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        )
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.padding(bottom = if (showBottomLine) 8.dp else 0.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (completed) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Locked-down in-app JazzCash Merchant Checkout WebView.
 * Only permits HTTPS navigation to our backend return/checkout host and official JazzCash domains.
 * Intercepts `trustservice://payment-result?...` deep links to return directly to the app.
 */
@Composable
fun JazzCashCheckoutScreen(
    lang: AppLanguage,
    checkoutUrl: String,
    onResult: (status: String, bookingId: String, reference: String) -> Unit,
    onCancel: () -> Unit
) {
    BackHandler(onBack = onCancel)
    var pageLoading by remember { mutableStateOf(true) }
    val allowedHosts = remember(checkoutUrl) {
        val backendHost = runCatching { Uri.parse(checkoutUrl).host?.lowercase() }.getOrNull()
        setOfNotNull(
            backendHost,
            "sandbox.jazzcash.com.pk",
            "payments.jazzcash.com.pk"
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularHeaderIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = MadadStrings.backContentDesc.get(lang),
                    onClick = onCancel,
                    testTag = "jazzcash_checkout_close_btn"
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = MadadStrings.merchantCheckoutTitle.get(lang),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = MadadStrings.escrowBadgeTitle.get(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandSecondary
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .navigationBarsPadding()
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.setSupportMultipleWindows(false)
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                pageLoading = true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                pageLoading = false
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val uri = request?.url ?: return true
                                val scheme = uri.scheme?.lowercase().orEmpty()
                                if (scheme == "trustservice" && uri.host?.equals("payment-result", ignoreCase = true) == true) {
                                    val status = uri.getQueryParameter("status").orEmpty()
                                    val bookingId = uri.getQueryParameter("bookingId").orEmpty()
                                    val ref = uri.getQueryParameter("ref").orEmpty()
                                    onResult(status, bookingId, ref)
                                    return true
                                }
                                val host = uri.host?.lowercase().orEmpty()
                                val hostAllowed = allowedHosts.any { allowed ->
                                    host == allowed || host.endsWith(".$allowed")
                                }
                                return !(scheme == "https" && hostAllowed)
                            }
                        }
                        if (checkoutUrl.startsWith("https://")) {
                            loadUrl(checkoutUrl)
                        }
                    }
                }
            )
            if (pageLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BrandPrimary)
                }
            }
        }
    }
}

