package com.example.ui.home

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.MadadStrings
import com.example.data.firebase.UiState
import com.example.data.model.Complaint
import com.example.data.model.ComplaintStatus
import com.example.ui.components.BrandedSubScreenHeader
import com.example.ui.components.CenteredEmblemHero
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SkyInfoBanner
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandOnPrimary
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWarning
import kotlinx.coroutines.launch

private data class SupportFaqItem(
    val questionEn: String,
    val questionUr: String,
    val answerEn: String,
    val answerUr: String,
    val icon: ImageVector? = null
)

private val POPULAR_TOPICS = listOf(
    SupportFaqItem(
        questionEn = "How to book a service?",
        questionUr = "سروس کیسے بک کریں؟",
        answerEn = "Pick a category on Home, choose a verified provider in your city, select your service and preferred time, then confirm with COD or direct transfer TID.",
        answerUr = "ہوم سے کیٹیگری منتخب کریں، تصدیق شدہ ماہر چنیں، وقت اور سروس منتخب کریں اور کیش یا TID سے بکنگ کنفرم کریں۔",
        icon = Icons.Outlined.EventAvailable
    ),
    SupportFaqItem(
        questionEn = "Payment methods",
        questionUr = "ادائیگی کے طریقے",
        answerEn = "Pay Cash on Delivery (COD) after job completion, or pay via JazzCash or EasyPaisa and enter your Transaction ID (TID).",
        answerUr = "کام مکمل ہونے پر نقد ادا کریں یا جاز کیش یا ایزی پیسہ سے ادائیگی کر کے TID درج کریں۔",
        icon = Icons.Outlined.CreditCard
    ),
    SupportFaqItem(
        questionEn = "Track my booking",
        questionUr = "میری بکنگ ٹریک کریں",
        answerEn = "Open the Bookings tab and tap Track Order on any active request to follow live status updates, chat, or open the route in Google Maps.",
        answerUr = "بکنگز ٹیب میں کسی بھی درخواست پر Track Order دبائیں تاکہ لائیو اسٹیٹس، چیٹ اور میپ دیکھ سکیں۔",
        icon = Icons.Outlined.LocationOn
    ),
    SupportFaqItem(
        questionEn = "Cancel a booking",
        questionUr = "بکنگ منسوخ کریں",
        answerEn = "You can cancel directly from Booking Tracking anytime before the provider starts the job. For disputes after work starts, open a ticket below.",
        answerUr = "کام شروع ہونے سے پہلے بکنگ ٹریکنگ سے آسانی سے منسوخ کر سکتے ہیں۔ بعد میں مسئلہ ہو تو نیچے شکایت درج کریں۔",
        icon = Icons.Outlined.Cancel
    )
)

private val MARDAN_FAQS = listOf(
    SupportFaqItem(
        questionEn = "How are service prices and payments handled?",
        questionUr = "سروس کی قیمت اور ادائیگی کیسے ہوتی ہے؟",
        answerEn = "Every booking shows the provider's estimated PKR rate or inspection quote before you confirm. Pay the provider directly via Cash on Visit after the job is completed.",
        answerUr = "ہر بکنگ سے پہلے اندازاً ریٹ دکھایا جاتا ہے۔ کام مکمل ہونے پر کاریگر کو براہِ راست نقد ادائیگی کریں۔"
    ),
    SupportFaqItem(
        questionEn = "How do providers get verified on Trust Service?",
        questionUr = "ٹرسٹ سروس پر ماہرین کی تصدیق کیسے ہوتی ہے؟",
        answerEn = "Providers upload their CNIC photo, selfie, and optional trade certificate in KYC Verification. Our admin team reviews submissions manually before issuing the Verified badge.",
        answerUr = "ماہرین اپنا شناختی کارڈ، سیلفی اور ہنر کا سرٹیفکیٹ اپ لوڈ کرتے ہیں۔ ہماری ایڈمن ٹیم دستی جائزے کے بعد تصدیق شدہ بیج دیتی ہے۔"
    ),
    SupportFaqItem(
        questionEn = "What if a technician does not respond or there is a dispute?",
        questionUr = "اگر کاریگر جواب نہ دے یا کوئی مسئلہ ہو تو کیا کریں؟",
        answerEn = "You can call or WhatsApp the provider, choose another provider from Booking Tracking, cancel before work starts, or open a support ticket below with your Booking ID.",
        answerUr = "آپ کاریگر کو کال یا واٹس ایپ کر سکتے ہیں، بکنگ ٹریکنگ سے دوسرا کاریگر چن سکتے ہیں، کام سے پہلے منسوخ کر سکتے ہیں، یا نیچے شکایت درج کر سکتے ہیں۔"
    )
)

private val SUPPORT_TOPICS = listOf(
    "Booking Issue" to "بکنگ کا مسئلہ",
    "Payment / TID" to "ادائیگی / TID",
    "Provider KYC" to "ماہر کی تصدیق",
    "Safety / Conduct" to "حفاظت / شکایت",
    "Account Help" to "اکاؤنٹ مدد"
)

private data class GuideStep(
    val titleEn: String,
    val titleUr: String,
    val bodyEn: String,
    val bodyUr: String
)

private val QUICK_GUIDES = listOf(
    GuideStep(
        "1. Book a Trusted Expert",
        "1. قابل اعتماد ماہر بک کریں",
        "Select your city and area across Pakistan, browse a category (Plumber, Electrician, AC, Painter), pick a verified provider, and choose your preferred time.",
        "اپنا شہر اور علاقہ منتخب کریں، کیٹیگری چنیں، تصدیق شدہ ماہر دیکھیں اور پسندیدہ وقت طے کریں۔"
    ),
    GuideStep(
        "2. Pay Directly on Visit",
        "2. کام کے بعد براہِ راست ادائیگی",
        "Check the estimated PKR rate before booking and pay the technician directly in cash once the job is complete.",
        "بکنگ سے پہلے اندازاً قیمت دیکھیں اور کام مکمل ہونے پر کاریگر کو براہِ راست ادائیگی کریں۔"
    ),
    GuideStep(
        "3. Track & Leave a Review",
        "3. ٹریکنگ اور ریویو",
        "Monitor live booking updates, chat inside the app, and rate your experience once the job is marked completed.",
        "لائیو اپڈیٹس دیکھیں، ایپ میں چیٹ کریں اور کام مکمل ہونے پر ریٹنگ دیں۔"
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HelpSupportScreen(
    lang: AppLanguage,
    userComplaintsState: UiState<List<Complaint>>,
    submitBusy: Boolean,
    submitError: String?,
    onSubmitTicket: (reason: String, description: String, bookingId: String?, onDone: () -> Unit) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedTopicIdx by rememberSaveable { mutableIntStateOf(0) }
    var bookingIdInput by rememberSaveable { mutableStateOf("") }
    var descriptionInput by rememberSaveable { mutableStateOf("") }
    var expandedTopicIndex by rememberSaveable { mutableIntStateOf(-1) }
    var expandedFaqIndex by rememberSaveable { mutableIntStateOf(0) }
    var showGuidesDialog by remember { mutableStateOf(false) }

    val tickets = (userComplaintsState as? UiState.Success)?.data.orEmpty()
    val query = searchQuery.trim().lowercase()
    val filteredTopics = remember(query) {
        if (query.isEmpty()) POPULAR_TOPICS
        else POPULAR_TOPICS.filter {
            query in it.questionEn.lowercase() ||
                query in it.answerEn.lowercase() ||
                query in it.questionUr.lowercase()
        }
    }
    val filteredFaqs = remember(query) {
        if (query.isEmpty()) MARDAN_FAQS
        else MARDAN_FAQS.filter {
            query in it.questionEn.lowercase() ||
                query in it.answerEn.lowercase() ||
                query in it.questionUr.lowercase()
        }
    }

    fun openEmailSupport() {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:shwebstudio1@gmail.com")
            putExtra(Intent.EXTRA_SUBJECT, "Trust Service Pakistan Support")
        }
        val ok = runCatching { context.startActivity(emailIntent) }.isSuccess
        if (!ok) {
            Toast.makeText(context, "shwebstudio1@gmail.com", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BrandedSubScreenHeader(
                lang = lang,
                onBack = onBack,
                backTestTag = "support_back_btn",
                trailingIcon = Icons.Outlined.HeadsetMic,
                trailingContentDesc = MadadStrings.helpSupportTitle.get(lang),
                onTrailingClick = { openEmailSupport() },
                trailingTestTag = "support_header_call_btn",
                screenTitle = MadadStrings.helpSupportTitle.get(lang),
                screenSubtitle = MadadStrings.helpHeroSubtitle.get(lang),
                screenTitleIcon = Icons.Outlined.SupportAgent
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            // Search Bar (Index 0)
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(80) },
                    placeholder = { Text(MadadStrings.searchHelpHint.get(lang)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = MadadStrings.clearSearchDesc.get(lang)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("support_search_input")
                )
            }

            // 2x2 Quick Action Grid (Index 1)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HelpGridTile(
                            icon = Icons.Outlined.Forum,
                            title = MadadStrings.helpGridFaqsTitle.get(lang),
                            subtitle = MadadStrings.helpGridFaqsSub.get(lang),
                            onClick = {
                                scope.launch {
                                    listState.animateScrollToItem(index = 4 + filteredTopics.size.coerceAtLeast(1))
                                }
                            },
                            testTag = "help_tile_faqs",
                            modifier = Modifier.weight(1f)
                        )
                        HelpGridTile(
                            icon = Icons.Outlined.PlayCircleOutline,
                            title = MadadStrings.helpGridGuidesTitle.get(lang),
                            subtitle = MadadStrings.helpGridGuidesSub.get(lang),
                            onClick = { showGuidesDialog = true },
                            testTag = "help_tile_guides",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HelpGridTile(
                            icon = Icons.Outlined.Email,
                            title = MadadStrings.helpGridContactTitle.get(lang),
                            subtitle = MadadStrings.helpGridContactSub.get(lang),
                            onClick = { openEmailSupport() },
                            testTag = "help_tile_contact",
                            modifier = Modifier.weight(1f)
                        )
                        HelpGridTile(
                            icon = Icons.Outlined.HeadsetMic,
                            title = MadadStrings.helpGridLiveTitle.get(lang),
                            subtitle = MadadStrings.helpGridLiveSub.get(lang),
                            onClick = {
                                scope.launch {
                                    listState.animateScrollToItem(
                                        index = 5 + filteredTopics.size + filteredFaqs.size
                                    )
                                }
                            },
                            testTag = "help_tile_live",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Popular Topics Heading (Index 2)
            item {
                Text(
                    text = MadadStrings.popularTopicsTitle.get(lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }

            // Popular Topics Card List
            if (filteredTopics.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            filteredTopics.forEachIndexed { idx, topic ->
                                val expanded = expandedTopicIndex == idx
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedTopicIndex = if (expanded) -1 else idx
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = topic.icon ?: Icons.AutoMirrored.Outlined.HelpOutline,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (lang == AppLanguage.EN) topic.questionEn else topic.questionUr,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = if (expanded) Icons.Rounded.ExpandLess
                                            else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AnimatedVisibility(visible = expanded) {
                                        Text(
                                            text = if (lang == AppLanguage.EN) topic.answerEn else topic.answerUr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(start = 46.dp, top = 8.dp)
                                        )
                                    }
                                }
                                if (idx < filteredTopics.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Immediate Help Banner
            item {
                SkyInfoBanner(
                    icon = Icons.Outlined.SupportAgent,
                    text = MadadStrings.immediateHelpTitle.get(lang),
                    subtitle = MadadStrings.immediateHelpSub.get(lang),
                    trailing = {
                        Button(
                            onClick = {
                                scope.launch {
                                    listState.animateScrollToItem(
                                        index = 5 + filteredTopics.size + filteredFaqs.size
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("help_chat_now_btn")
                        ) {
                            Text(
                                text = MadadStrings.supportChatNowCta.get(lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }
                    }
                )
            }

            // FAQ Section
            item {
                Text(
                    text = MadadStrings.faqSectionTitle.get(lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }

            items(filteredFaqs.indices.toList()) { idx ->
                val faq = filteredFaqs[idx]
                val expanded = expandedFaqIndex == idx
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedFaqIndex = if (expanded) -1 else idx }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (lang == AppLanguage.EN) faq.questionEn else faq.questionUr,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AnimatedVisibility(visible = expanded) {
                            Text(
                                text = if (lang == AppLanguage.EN) faq.answerEn else faq.answerUr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                }
            }

            // Submit Support Ticket Form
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
                            text = MadadStrings.submitTicketTitle.get(lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Text(
                            text = MadadStrings.ticketTopicLabel.get(lang),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SUPPORT_TOPICS.forEachIndexed { idx, (en, ur) ->
                                FilterChip(
                                    selected = selectedTopicIdx == idx,
                                    onClick = { selectedTopicIdx = idx },
                                    label = { Text(if (lang == AppLanguage.EN) en else ur) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = bookingIdInput,
                            onValueChange = { bookingIdInput = it.take(64) },
                            label = { Text(MadadStrings.ticketBookingIdLabel.get(lang)) },
                            placeholder = { Text(MadadStrings.ticketBookingIdHint.get(lang)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("support_booking_id_input")
                        )
                        OutlinedTextField(
                            value = descriptionInput,
                            onValueChange = { descriptionInput = it.take(600) },
                            label = { Text(MadadStrings.ticketDescriptionLabel.get(lang)) },
                            placeholder = { Text(MadadStrings.ticketDescriptionHint.get(lang)) },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("support_description_input")
                        )

                        if (!submitError.isNullOrBlank()) {
                            Text(
                                text = submitError,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = BrandError
                            )
                        }

                        GradientPrimaryButton(
                            text = MadadStrings.submitTicketBtn.get(lang),
                            leadingIcon = Icons.Outlined.ConfirmationNumber,
                            loading = submitBusy,
                            onClick = {
                                val reasonText = SUPPORT_TOPICS.getOrNull(selectedTopicIdx)?.first ?: "Support"
                                onSubmitTicket(reasonText, descriptionInput, bookingIdInput) {
                                    descriptionInput = ""
                                    bookingIdInput = ""
                                    Toast.makeText(
                                        context,
                                        MadadStrings.ticketSubmittedToast.get(lang),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            testTag = "support_submit_btn"
                        )
                    }
                }
            }

            // My Support Tickets History
            item {
                Text(
                    text = MadadStrings.myTicketsTitle.get(lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }

            if (userComplaintsState is UiState.Loading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BrandPrimary)
                    }
                }
            } else if (tickets.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = MadadStrings.noTicketsYet.get(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(tickets, key = { it.id }) { ticket ->
                    val statusColor = when (ComplaintStatus.fromRaw(ticket.status)) {
                        ComplaintStatus.OPEN -> BrandError
                        ComplaintStatus.IN_REVIEW -> BrandWarning
                        ComplaintStatus.RESOLVED -> BrandSecondary
                        ComplaintStatus.DISMISSED -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = ticket.reason,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = statusColor.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = ticket.status,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = statusColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = ticket.description,
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (!ticket.resolution.isNullOrBlank()) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                Text(
                                    text = ticket.resolution,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = BrandSecondary
                                )
                            }
                            Text(
                                text = MadadStrings.formatPktTimestamp(ticket.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    if (showGuidesDialog) {
        AlertDialog(
            onDismissRequest = { showGuidesDialog = false },
            title = {
                Text(
                    text = MadadStrings.quickGuidesDialogTitle.get(lang),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    QUICK_GUIDES.forEach { step ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.EN) step.titleEn else step.titleUr,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (lang == AppLanguage.EN) step.bodyEn else step.bodyUr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGuidesDialog = false }) {
                    Text(MadadStrings.closeBtn.get(lang))
                }
            }
        )
    }
}

@Composable
private fun HelpGridTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = BrandOnPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class LegalSection(
    val titleEn: String,
    val titleUr: String,
    val bodyEn: String,
    val bodyUr: String,
    val icon: ImageVector = Icons.Outlined.Shield,
    val iconTint: Color? = null
)

private val PRIVACY_SECTIONS = listOf(
    LegalSection(
        titleEn = "Information We Collect",
        titleUr = "جو معلومات ہم جمع کرتے ہیں",
        bodyEn = "Trust Service collects only the profile details you provide (name, email, city/area, and optional phone number) to connect customers and local service providers across Pakistan. Photo Picker is used without scanning your gallery.",
        bodyUr = "ٹرسٹ سروس صرف وہی پروفائل معلومات محفوظ کرتا ہے جو آپ فراہم کرتے ہیں (نام، ای میل، شہر/علاقہ اور اختیاری فون نمبر)۔ گیلری تک مکمل رسائی نہیں لی جاتی۔",
        icon = Icons.Outlined.VerifiedUser,
        iconTint = BrandSecondary
    ),
    LegalSection(
        titleEn = "How We Use Your Data",
        titleUr = "ڈیٹا کا استعمال",
        bodyEn = "Your information is used strictly to confirm bookings, match nearby city areas via foreground GPS when tapped, send status updates, and resolve support tickets.",
        bodyUr = "آپ کا ڈیٹا صرف بکنگ کی تصدیق، قریبی شہر اور علاقے کی تلاش، نوٹیفکیشنز اور سپورٹ کے لیے استعمال ہوتا ہے۔",
        icon = Icons.Outlined.Settings
    ),
    LegalSection(
        titleEn = "Data Security & Payments",
        titleUr = "ڈیٹا سیکیورٹی اور ادائیگیاں",
        bodyEn = "Trust Service uses Firebase Authentication, Cloud Firestore, and FCM for accounts, bookings, and alerts. In-app JazzCash payments are processed directly through the official JazzCash Merchant Gateway via our secure backend (credentials are never stored inside the app). We store booking payment references, escrow amounts, and status records for payouts (10% platform commission). We do not store card numbers or bank IBANs.",
        bodyUr = "ٹرسٹ سروس اکاؤنٹس، بکنگز اور الرٹس کے لیے فائر بیس استعمال کرتا ہے۔ ایپ کے اندر جاز کیش ادائیگیاں آفیشل جاز کیش مرچنٹ گیٹ وے کے ذریعے محفوظ بیک اینڈ سے پروسیس ہوتی ہیں۔ ہم صرف بکنگ ریفرنس، ایسکرو رقم اور پے آؤٹ ریکارڈ محفوظ کرتے ہیں۔ کارڈ نمبر یا IBAN جمع نہیں کیا جاتا۔",
        icon = Icons.Outlined.Lock
    ),
    LegalSection(
        titleEn = "Sharing Your Information",
        titleUr = "معلومات کی شیئرنگ",
        bodyEn = "We do not sell your personal data to third-party advertisers. Booking contact details are shared only with the provider or customer involved in that specific job.",
        bodyUr = "ہم آپ کا ڈیٹا کسی اشتہاری کمپنی کو فروخت نہیں کرتے۔ رابطہ معلومات صرف متعلقہ بکنگ کے فریقین کو دکھائی جاتی ہیں۔",
        icon = Icons.Outlined.Share
    ),
    LegalSection(
        titleEn = "Your Rights & Account Deletion",
        titleUr = "آپ کے حقوق اور اکاؤنٹ حذف کرنا",
        bodyEn = "You can permanently delete your Trust Service account and profile data anytime from Profile -> Delete Account (recent sign-in required for security).",
        bodyUr = "آپ کسی بھی وقت پروفائل سے اپنا اکاؤنٹ اور ذاتی ڈیٹا مستقل طور پر حذف کر سکتے ہیں۔",
        icon = Icons.Outlined.ManageAccounts
    )
)

private val TERMS_SECTIONS = listOf(
    LegalSection(
        titleEn = "1. Acceptance of Terms",
        titleUr = "1. شرائط کی قبولیت",
        bodyEn = "By using Trust Service, you agree to these Terms and Conditions connecting customers across Pakistan with independent local service providers.",
        bodyUr = "ٹرسٹ سروس استعمال کرنے کا مطلب ہے کہ آپ ان شرائط و ضوابط سے متفق ہیں جو پورے پاکستان کے صارفین اور ماہرین کو آپس میں جوڑتے ہیں۔"
    ),
    LegalSection(
        titleEn = "2. JazzCash Escrow & Cash on Visit",
        titleUr = "2. جاز کیش ایسکرو اور نقد ادائیگی",
        bodyEn = "Buyers can pay via Cash on Visit or In-App JazzCash Merchant Escrow. Merchant payments remain safely held in escrow until the provider finishes the job and the buyer confirms completion. Upon release, 90% is credited to the provider's wallet (10% platform commission) and can be withdrawn via JazzCash or EasyPaisa (Min. PKR 500).",
        bodyUr = "خریدار وزٹ پر نقد یا ایپ کے اندر جاز کیش مرچنٹ ایسکرو سے ادائیگی کر سکتے ہیں۔ رقم کام مکمل ہونے اور خریدار کی تصدیق تک محفوظ ہولڈ رہتی ہے۔ ریلیز کے بعد 90% پرووائیڈر کے والیٹ میں شامل ہو جاتی ہے (10% پلیٹ فارم کمیشن) جو کم از کم 500 روپے جاز کیش یا ایزی پیسہ پر نکالی جا سکتی ہے۔"
    ),
    LegalSection(
        titleEn = "3. User Responsibilities",
        titleUr = "3. صارف کی ذمہ داریاں",
        bodyEn = "Keep your account secure, provide accurate city and address details, and submit truthful KYC documents if registering as a service provider.",
        bodyUr = "اپنے اکاؤنٹ کو محفوظ رکھیں، درست شہر اور پتہ فراہم کریں اور پرووائیڈر بننے کے لیے درست شناختی دستاویزات جمع کرائیں۔"
    ),
    LegalSection(
        titleEn = "4. Changes & Support",
        titleUr = "4. تبدیلیاں اور رابطہ",
        bodyEn = "We may update these terms as the marketplace grows. For questions or disputes, open Help & Support or email shwebstudio1@gmail.com.",
        bodyUr = "ہم وقت کے ساتھ ان شرائط کو اپڈیٹ کر سکتے ہیں۔ کسی بھی سوال یا شکایت کے لیے ہیلپ اینڈ سپورٹ یا shwebstudio1@gmail.com پر رابطہ کریں۔"
    )
)

@Composable
fun TermsConditionsScreen(
    lang: AppLanguage,
    initiallyAccepted: Boolean,
    onAccept: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var agreed by rememberSaveable(initiallyAccepted) { mutableStateOf(initiallyAccepted) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BrandedSubScreenHeader(
                lang = lang,
                onBack = onBack,
                backTestTag = "terms_back_btn",
                trailingIcon = Icons.Outlined.Description,
                trailingContentDesc = MadadStrings.termsTitle.get(lang)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    CenteredEmblemHero(
                        icon = Icons.Outlined.Balance,
                        title = MadadStrings.termsTitle.get(lang),
                        subtitle = MadadStrings.termsSubtitle.get(lang)
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            TERMS_SECTIONS.forEachIndexed { idx, section ->
                                Column(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.EN) section.titleEn else section.titleUr,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.EN) section.bodyEn else section.bodyUr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (idx < TERMS_SECTIONS.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
                                        modifier = Modifier.padding(horizontal = 18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { agreed = !agreed }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = agreed,
                            onCheckedChange = { agreed = it },
                            modifier = Modifier.testTag("terms_agree_checkbox")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = MadadStrings.agreeTermsCheckbox.get(lang),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                GradientPrimaryButton(
                    text = MadadStrings.continueBtn.get(lang),
                    leadingIcon = Icons.Rounded.Check,
                    enabled = agreed,
                    onClick = {
                        onAccept()
                        Toast.makeText(
                            context,
                            MadadStrings.termsAcceptedToast.get(lang),
                            Toast.LENGTH_SHORT
                        ).show()
                        onBack()
                    },
                    testTag = "terms_continue_btn"
                )
            }
        }
    }
}

@Composable
fun PrivacyPolicyScreen(
    lang: AppLanguage,
    onAcknowledge: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var expandedIdx by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BrandedSubScreenHeader(
                lang = lang,
                onBack = onBack,
                backTestTag = "privacy_back_btn",
                trailingIcon = Icons.Outlined.Shield,
                trailingContentDesc = MadadStrings.privacyPolicyTitle.get(lang)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    CenteredEmblemHero(
                        icon = Icons.Outlined.Lock,
                        title = MadadStrings.privacyPolicyTitle.get(lang),
                        subtitle = MadadStrings.privacyPolicySubtitle.get(lang)
                    )
                }

                items(PRIVACY_SECTIONS.indices.toList()) { idx ->
                    val item = PRIVACY_SECTIONS[idx]
                    val expanded = expandedIdx == idx
                    val tint = item.iconTint ?: MaterialTheme.colorScheme.primary
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedIdx = if (expanded) -1 else idx }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(tint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (lang == AppLanguage.EN) item.titleEn else item.titleUr,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!expanded) {
                                        Text(
                                            text = if (lang == AppLanguage.EN) item.bodyEn else item.bodyUr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess
                                    else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Text(
                                    text = if (lang == AppLanguage.EN) item.bodyEn else item.bodyUr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 52.dp, top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        MadadStrings.openExternalUrl(context, MadadStrings.PRIVACY_POLICY_URL)
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("privacy_open_online_btn")
                ) {
                    Text(
                        text = if (lang == AppLanguage.UR) "آن لائن پرائیویسی پالیسی کھولیں" else "Open Online Privacy Policy",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
                GradientPrimaryButton(
                    text = MadadStrings.iUnderstandBtn.get(lang),
                    leadingIcon = Icons.Outlined.VerifiedUser,
                    onClick = {
                        onAcknowledge()
                        Toast.makeText(
                            context,
                            MadadStrings.privacyAckToast.get(lang),
                            Toast.LENGTH_SHORT
                        ).show()
                        onBack()
                    },
                    testTag = "privacy_understand_btn"
                )
            }
        }
    }
}

@Composable
fun PrivacyTermsScreen(
    lang: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    PrivacyPolicyScreen(
        lang = lang,
        onAcknowledge = {},
        onBack = onBack,
        modifier = modifier
    )
}
