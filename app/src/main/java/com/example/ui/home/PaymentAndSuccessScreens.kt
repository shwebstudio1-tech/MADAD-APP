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
import kotlinx.coroutines.withContext

private enum class PaymentChoice(
    val backendMethod: PaymentMethod,
    val badgeText: String,
    val accent: Color
) {
    CARD(PaymentMethod.DIRECT_TRANSFER_AGREED, "VISA", Color(0xFF1D4ED8)),
    JAZZCASH(PaymentMethod.DIRECT_TRANSFER_AGREED, "Jazz", Color(0xFFD97706)),
    EASYPAISA(PaymentMethod.DIRECT_TRANSFER_AGREED, "ep", Color(0xFF059669)),
    BANK_TRANSFER(PaymentMethod.DIRECT_TRANSFER_AGREED, "IBFT", Color(0xFF2563EB)),
    CASH_ON_DELIVERY(PaymentMethod.CASH_ON_DELIVERY, "COD", Color(0xFF10B981))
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
    var selectedChoice by rememberSaveable { mutableStateOf(PaymentChoice.CASH_ON_DELIVERY) }
    var promoInput by rememberSaveable { mutableStateOf("") }
    var appliedDiscountPercent by rememberSaveable { mutableIntStateOf(0) }
    var promoFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var showPaymentInfoDialog by remember { mutableStateOf(false) }
    var tidReferenceInput by rememberSaveable { mutableStateOf("") }
    var receiptUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    val receiptPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            receiptUriString = uri.toString()
            localValidationError = null
        }
    }

    val parsedReceiptUri = remember(receiptUriString) {
        receiptUriString?.let { Uri.parse(it) }?.takeIf { MadadStrings.isSafeContentUri(it) }
    }
    val receiptThumbnail by produceState<ImageBitmap?>(initialValue = null, parsedReceiptUri) {
        value = if (parsedReceiptUri != null) {
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(parsedReceiptUri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        } else null
    }

    val discountPkr = (draft.basePricePkr * appliedDiscountPercent) / 100L
    val finalTotalPkr = (draft.basePricePkr - discountPkr).coerceAtLeast(0L)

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
                                    text = MadadStrings.totalAmountLabel.get(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                if (appliedDiscountPercent > 0) {
                                    Text(
                                        text = "${MadadStrings.promoDiscountLabel.get(lang)} ($appliedDiscountPercent%): -${MadadStrings.formatPkr(discountPkr, lang)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandSecondary
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (appliedDiscountPercent > 0) {
                                    Text(
                                        text = MadadStrings.formatPkr(draft.basePricePkr, lang),
                                        style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.LineThrough),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = MadadStrings.formatPkr(finalTotalPkr, lang),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrandPrimary
                                )
                            }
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
                                val validation = PaymentValidationHelper.validateBookingPaymentInput(
                                    channel = selectedChoice.name,
                                    reference = tidReferenceInput
                                )
                                if (!validation.valid) {
                                    localValidationError = MadadStrings.invalidTidError.get(lang)
                                    return@Button
                                }
                                val label = when (selectedChoice) {
                                    PaymentChoice.CARD -> MadadStrings.payCardTitle.en
                                    PaymentChoice.JAZZCASH -> MadadStrings.methodJazzCash.en
                                    PaymentChoice.EASYPAISA -> MadadStrings.methodEasyPaisa.en
                                    PaymentChoice.BANK_TRANSFER -> MadadStrings.methodBankTransfer.en
                                    PaymentChoice.CASH_ON_DELIVERY -> MadadStrings.payCodTitle.en
                                }
                                onSubmitBooking(
                                    selectedChoice.backendMethod,
                                    label,
                                    finalTotalPkr,
                                    validation.normalizedChannel,
                                    validation.normalizedReference.takeIf { it.isNotBlank() },
                                    if (selectedChoice != PaymentChoice.CASH_ON_DELIVERY) parsedReceiptUri else null
                                )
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

            // Payment Choices
            item {
            PaymentOptionCard(
                title = MadadStrings.payCardTitle.get(lang),
                subtitle = MadadStrings.payCardSubtitle.get(lang),
                badgeText = PaymentChoice.CARD.badgeText,
                accent = PaymentChoice.CARD.accent,
                icon = Icons.Outlined.CreditCard,
                selected = selectedChoice == PaymentChoice.CARD,
                onClick = {
                    selectedChoice = PaymentChoice.CARD
                    localValidationError = null
                },
                testTag = "payment_option_card"
            )
            PaymentOptionCard(
                title = MadadStrings.methodJazzCash.get(lang),
                subtitle = MadadStrings.payJazzCashSubtitle.get(lang),
                badgeText = PaymentChoice.JAZZCASH.badgeText,
                accent = PaymentChoice.JAZZCASH.accent,
                icon = Icons.Outlined.AccountBalanceWallet,
                selected = selectedChoice == PaymentChoice.JAZZCASH,
                onClick = {
                    selectedChoice = PaymentChoice.JAZZCASH
                    localValidationError = null
                },
                testTag = "payment_option_jazzcash"
            )
            PaymentOptionCard(
                title = MadadStrings.methodEasyPaisa.get(lang),
                subtitle = MadadStrings.payEasyPaisaSubtitle.get(lang),
                badgeText = PaymentChoice.EASYPAISA.badgeText,
                accent = PaymentChoice.EASYPAISA.accent,
                icon = Icons.Outlined.AccountBalanceWallet,
                selected = selectedChoice == PaymentChoice.EASYPAISA,
                onClick = {
                    selectedChoice = PaymentChoice.EASYPAISA
                    localValidationError = null
                },
                testTag = "payment_option_easypaisa"
            )
            PaymentOptionCard(
                title = MadadStrings.methodBankTransfer.get(lang),
                subtitle = MadadStrings.payBankSubtitle.get(lang),
                badgeText = PaymentChoice.BANK_TRANSFER.badgeText,
                accent = PaymentChoice.BANK_TRANSFER.accent,
                icon = Icons.Outlined.AccountBalance,
                selected = selectedChoice == PaymentChoice.BANK_TRANSFER,
                onClick = {
                    selectedChoice = PaymentChoice.BANK_TRANSFER
                    localValidationError = null
                },
                testTag = "payment_option_bank"
            )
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

            if (selectedChoice != PaymentChoice.CASH_ON_DELIVERY) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, selectedChoice.accent.copy(alpha = 0.28f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.ReceiptLong,
                                    contentDescription = null,
                                    tint = selectedChoice.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = MadadStrings.paymentTidLabel.get(lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Text(
                                text = MadadStrings.transferInstructionsNote.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = tidReferenceInput,
                                onValueChange = {
                                    tidReferenceInput = it.take(64)
                                    localValidationError = null
                                },
                                label = { Text(MadadStrings.paymentTidLabel.get(lang)) },
                                placeholder = { Text(MadadStrings.paymentTidHint.get(lang)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandPrimary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_tid_input")
                            )

                            Text(
                                text = MadadStrings.paymentReceiptLabel.get(lang),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        receiptPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("payment_attach_receipt_btn")
                                ) {
                                    Icon(
                                        imageVector = if (parsedReceiptUri != null) Icons.Rounded.CheckCircle else Icons.Outlined.UploadFile,
                                        contentDescription = null,
                                        tint = if (parsedReceiptUri != null) BrandSecondary else BrandPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (parsedReceiptUri != null) {
                                            MadadStrings.receiptAttachedBadge.get(lang)
                                        } else {
                                            MadadStrings.attachReceiptBtn.get(lang)
                                        },
                                        color = if (parsedReceiptUri != null) BrandSecondary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (receiptThumbnail != null) {
                                    Image(
                                        bitmap = receiptThumbnail!!,
                                        contentDescription = MadadStrings.receiptAttachedBadge.get(lang),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Promo Code Row
            item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = promoInput,
                            onValueChange = { promoInput = it.uppercase() },
                            placeholder = {
                                Text(
                                    text = MadadStrings.promoCodeHint.get(lang),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Outlined.LocalOffer, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                                focusedBorderColor = BrandPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("payment_promo_input")
                        )
                        Button(
                            onClick = {
                                when (promoInput.trim().uppercase()) {
                                    "MADAD20" -> {
                                        appliedDiscountPercent = 20
                                        promoFeedback = true to MadadStrings.promoAppliedMsg.get(lang)
                                    }
                                    "MADAD10" -> {
                                        appliedDiscountPercent = 10
                                        promoFeedback = true to MadadStrings.promoAppliedMsg.get(lang)
                                    }
                                    else -> {
                                        appliedDiscountPercent = 0
                                        promoFeedback = false to MadadStrings.promoInvalidMsg.get(lang)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("payment_apply_promo_btn")
                        ) {
                            Text(MadadStrings.applyPromoBtn.get(lang), fontWeight = FontWeight.Bold)
                        }
                    }
                    promoFeedback?.let { (success, msg) ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (success) BrandSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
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
    val professionLabel = primaryCategory?.let { if (lang == AppLanguage.UR) it.nameUr else it.nameEn }
        ?: MadadStrings.roleProviderLabel.get(lang)
    val categoryVisual = categoryVisualFor(primaryCategory?.iconKey ?: "build")
    val displayBookingId = "#${bookingId.uppercase()}"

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
                    }
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = BrandSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Progress Stepper Timeline
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                SuccessTimelineRow(
                    title = MadadStrings.stepBookingConfirmed.get(lang),
                    subtitle = scheduledText,
                    completed = true,
                    showBottomLine = true
                )
                SuccessTimelineRow(
                    title = MadadStrings.stepServiceInProgress.get(lang),
                    subtitle = MadadStrings.stepWeWillNotify.get(lang),
                    completed = true,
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
