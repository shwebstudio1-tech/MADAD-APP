package com.example.ui.ai

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "TrustAiViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class AiMode {
    BUYER,
    PROVIDER
}

data class AiMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String
)

sealed interface AiChatUiState {
    data object Idle : AiChatUiState
    data object Loading : AiChatUiState
    data class Streaming(val partialText: String) : AiChatUiState
    data class Success(val lastReply: String) : AiChatUiState
    data class Error(val message: String) : AiChatUiState
}

private data class AiPromptChip(
    val labelEn: String,
    val labelUr: String,
    val promptEn: String,
    val promptUr: String
)

private val BUYER_CHIPS = listOf(
    AiPromptChip(
        labelEn = "Which service?",
        labelUr = "کون سی سروس؟",
        promptEn = "My kitchen sink pipe is leaking and water is coming under the cabinet. Which service should I book and what should I check before the technician arrives?",
        promptUr = "میرے کچن سنک کا پائپ لیک ہو رہا ہے۔ کون سی سروس بک کروں اور کاریگر کے آنے سے پہلے کیا چیک کروں؟"
    ),
    AiPromptChip(
        labelEn = "Estimate cost (PKR)",
        labelUr = "تخمینی خرچ",
        promptEn = "Give me a typical Pakistan PKR price range for common AC servicing, electrical socket repair, and plumbing leak fixing.",
        promptUr = "پاکستان میں اے سی سروس، الیکٹریکل ساکٹ مرمت اور پلمبنگ لیک فکسنگ کا عام ریٹ (PKR) بتائیں۔"
    ),
    AiPromptChip(
        labelEn = "Escrow safety",
        labelUr = "پیمنٹ سیفٹی",
        promptEn = "How does JazzCash escrow payment protect me on Trust Service? When should I release payment or confirm completion?",
        promptUr = "ٹرسٹ سروس میں جیز کیش ایسکرو پیمنٹ مجھے کیسے محفوظ رکھتی ہے اور کام مکمل ہونے کی تصدیق کب کروں؟"
    ),
    AiPromptChip(
        labelEn = "Booking tips",
        labelUr = "بکنگ ٹپس",
        promptEn = "Write a short, clear message I can send to a service provider explaining my problem and asking for their best price and arrival time.",
        promptUr = "سروس پرووائیڈر کو بھیجنے کے لیے ایک مختصر پیغام لکھیں جس میں مسئلہ، ریٹ اور آنے کے وقت کا پوچھا جائے۔"
    )
)

private val PROVIDER_CHIPS = listOf(
    AiPromptChip(
        labelEn = "Write my bio",
        labelUr = "بایو لکھیں",
        promptEn = "Write a trustworthy, professional short bio (3-4 lines) for my Trust Service provider profile that helps win more bookings.",
        promptUr = "میرے ٹرسٹ سروس پرووائیڈر پروفائل کے لیے ایک پروفیشنل اور قابلِ اعتماد مختصر بایو لکھیں۔"
    ),
    AiPromptChip(
        labelEn = "Pricing advice",
        labelUr = "ریٹ مشورہ",
        promptEn = "Suggest fair starting prices in PKR for standard home services in Pakistan and how to quote transparently so customers accept quickly.",
        promptUr = "پاکستان میں عام ہوم سروسز کے لیے مناسب ابتدائی ریٹ (PKR) اور شفاف کوٹیشن دینے کا طریقہ بتائیں۔"
    ),
    AiPromptChip(
        labelEn = "Reply to buyer",
        labelUr = "کسٹمر کو جواب",
        promptEn = "Draft a polite message to a buyer confirming that I saw their request, asking one clarifying question, and sharing that I can arrive on time.",
        promptUr = "کسٹمر کو بھیجنے کے لیے ایک شائستہ جواب لکھیں کہ میں نے ان کی درخواست دیکھ لی ہے اور وقت پر پہنچ سکتا ہوں۔"
    ),
    AiPromptChip(
        labelEn = "Win more jobs",
        labelUr = "زیادہ آرڈرز",
        promptEn = "Based on my current Trust Service profile stats, give me 4 practical steps to get verified faster and win more bookings.",
        promptUr = "میرے موجودہ پروفائل کے مطابق 4 عملی مشورے دیں جن سے جلدی ویریفیکیشن ہو اور زیادہ بکنگز ملیں۔"
    )
)

class TrustAiViewModel : ViewModel() {

    private val buyerHistory = mutableListOf<Content>()
    private val providerHistory = mutableListOf<Content>()

    private val _buyerMessages = MutableStateFlow<List<AiMessage>>(emptyList())
    val buyerMessages: StateFlow<List<AiMessage>> = _buyerMessages.asStateFlow()

    private val _providerMessages = MutableStateFlow<List<AiMessage>>(emptyList())
    val providerMessages: StateFlow<List<AiMessage>> = _providerMessages.asStateFlow()

    private val _uiState = MutableStateFlow<AiChatUiState>(AiChatUiState.Idle)
    val uiState: StateFlow<AiChatUiState> = _uiState.asStateFlow()

    private var lastFailedMode: AiMode? = null
    private var lastFailedPrompt: String? = null
    private var lastFailedContext: String = ""

    private fun buildSystemInstruction(mode: AiMode): Content {
        val roleInstructions = if (mode == AiMode.BUYER) {
            """
            You are Trust Service AI, the helpful in-app assistant for buyers/customers on the Trust Service local services marketplace in Pakistan.
            Help buyers:
            - Identify the right service category for their home/business problem.
            - Estimate realistic, honest Pakistan PKR price ranges (always state estimates vary by parts & complexity).
            - Understand booking steps, provider verification badges, and JazzCash escrow payment protection.
            - Draft clear messages to send to providers or prepare before a technician arrives.
            Rules:
            - Always reply in the SAME language the user writes in (English, Roman Urdu, or Urdu script).
            - Keep replies concise, well-structured with short bullets when helpful, warm, and practical.
            - Never invent specific phone numbers, fake provider names, or guarantee exact quotes.
            - Never ask for passwords, OTPs, CNIC numbers, or card PINs.
            """.trimIndent()
        } else {
            """
            You are Trust Service AI, the smart business co-pilot for service providers on the Trust Service local services marketplace in Pakistan.
            Help providers:
            - Write polished, trustworthy profile bios and service descriptions ready to copy & paste.
            - Suggest fair, competitive Pakistan PKR pricing and transparent quotes.
            - Draft polite, professional customer chat replies, follow-ups, and arrival confirmations.
            - Improve profile trust, complete KYC verification smoothly, manage bookings, and grow ratings/earnings.
            Rules:
            - Always reply in the SAME language the user writes in (English, Roman Urdu, or Urdu script).
            - Keep drafts concise, natural, and directly copy-pasteable with no unnecessary fluff.
            - Use the live profile context provided in the prompt when giving personalized advice.
            - Never ask for passwords, OTPs, bank PINs, or private credentials.
            """.trimIndent()
        }
        return content { text(roleInstructions) }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        mode: AiMode
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = buildSystemInstruction(mode),
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    // Lazy initialization ensures Firebase.ai is only accessed upon first inference.
    // gemini-4-hydrogen rejects ThinkingLevel.MINIMAL with HTTP 400, so LOW is used.
    private val primaryBuyerModel by lazy {
        createModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, AiMode.BUYER)
    }
    private val fallbackBuyerModel by lazy {
        createModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, AiMode.BUYER)
    }
    private val primaryProviderModel by lazy {
        createModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, AiMode.PROVIDER)
    }
    private val fallbackProviderModel by lazy {
        createModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, AiMode.PROVIDER)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        mode: AiMode,
        block: suspend (GenerativeModel) -> T
    ): T {
        val primary = if (mode == AiMode.BUYER) primaryBuyerModel else primaryProviderModel
        val fallback = if (mode == AiMode.BUYER) fallbackBuyerModel else fallbackProviderModel
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun sendMessage(
        mode: AiMode,
        userText: String,
        contextSummary: String,
        appendUserBubble: Boolean = true
    ) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty()) return
        if (_uiState.value is AiChatUiState.Loading || _uiState.value is AiChatUiState.Streaming) {
            return
        }

        val targetMessages = if (mode == AiMode.BUYER) _buyerMessages else _providerMessages
        val targetHistory = if (mode == AiMode.BUYER) buyerHistory else providerHistory

        if (appendUserBubble) {
            targetMessages.value = targetMessages.value + AiMessage(isUser = true, text = trimmed)
        }

        lastFailedMode = mode
        lastFailedPrompt = trimmed
        lastFailedContext = contextSummary

        val promptWithContext = if (contextSummary.isNotBlank()) {
            "[Live app context: $contextSummary]\n\nUser message: $trimmed"
        } else {
            trimmed
        }

        viewModelScope.launch {
            _uiState.value = AiChatUiState.Loading
            try {
                val replyText = runWithFallback(mode) { model ->
                    _uiState.value = AiChatUiState.Loading
                    val chat = model.startChat(history = targetHistory.toList())
                    val accumulated = StringBuilder()
                    chat.sendMessageStream(promptWithContext).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _uiState.value = AiChatUiState.Streaming(accumulated.toString())
                        }
                    }
                    accumulated.toString()
                }

                if (replyText.isNotBlank()) {
                    targetHistory.add(content("user") { text(promptWithContext) })
                    targetHistory.add(content("model") { text(replyText) })
                    targetMessages.value = targetMessages.value + AiMessage(isUser = false, text = replyText)
                    lastFailedPrompt = null
                    lastFailedMode = null
                    _uiState.value = AiChatUiState.Success(replyText)
                } else {
                    Log.e(TAG, "AI returned empty response for mode=$mode")
                    _uiState.value = AiChatUiState.Error("Empty response received. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI request timed out after fallback attempt", e)
                _uiState.value = AiChatUiState.Error("Request timed out. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI chat failed for mode=$mode", e)
                _uiState.value = AiChatUiState.Error(
                    e.localizedMessage ?: "Unable to reach AI right now. Please try again."
                )
            }
        }
    }

    fun retryLast() {
        val mode = lastFailedMode ?: return
        val prompt = lastFailedPrompt ?: return
        sendMessage(
            mode = mode,
            userText = prompt,
            contextSummary = lastFailedContext,
            appendUserBubble = false
        )
    }

    fun clearChat(mode: AiMode) {
        if (mode == AiMode.BUYER) {
            buyerHistory.clear()
            _buyerMessages.value = emptyList()
        } else {
            providerHistory.clear()
            _providerMessages.value = emptyList()
        }
        if (lastFailedMode == mode) {
            lastFailedMode = null
            lastFailedPrompt = null
        }
        _uiState.value = AiChatUiState.Idle
    }

    fun resetErrorIfIdle() {
        if (_uiState.value is AiChatUiState.Error) {
            _uiState.value = AiChatUiState.Idle
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrustAiAssistantSheet(
    mode: AiMode,
    lang: AppLanguage,
    contextSummary: String,
    viewModel: TrustAiViewModel,
    onDismiss: () -> Unit
) {
    val isUrdu = lang == AppLanguage.UR
    val isProvider = mode == AiMode.PROVIDER
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    val messagesFlow = if (isProvider) viewModel.providerMessages else viewModel.buyerMessages
    val messages by messagesFlow.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var inputText by rememberSaveable(mode) { mutableStateOf("") }
    val listState = rememberLazyListState()

    val chips = if (isProvider) PROVIDER_CHIPS else BUYER_CHIPS
    val isBusy = uiState is AiChatUiState.Loading || uiState is AiChatUiState.Streaming
    val streamingText = (uiState as? AiChatUiState.Streaming)?.partialText
    val errorText = (uiState as? AiChatUiState.Error)?.message

    val accentColor = if (isProvider) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.primary
    }
    val accentContainer = if (isProvider) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val onAccentContainer = if (isProvider) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    val totalItems = messages.size + (if (isBusy) 1 else 0) + (if (errorText != null) 1 else 0)
    LaunchedEffect(totalItems, streamingText?.length) {
        if (totalItems > 0) {
            listState.animateScrollToItem((totalItems - 1).coerceAtLeast(0))
        }
    }

    val title = remember(isProvider, isUrdu) {
        when {
            isProvider && isUrdu -> "پرووائیڈر AI اسسٹنٹ"
            isProvider -> "Provider AI Co-Pilot"
            isUrdu -> "ٹرسٹ سروس AI"
            else -> "Trust Service AI"
        }
    }
    val subtitle = remember(isProvider, isUrdu) {
        when {
            isProvider && isUrdu -> "بایو، ریٹس اور کسٹمر جوابات کے لیے مدد"
            isProvider -> "Bios, fair PKR quotes & customer replies"
            isUrdu -> "سروس، ریٹ اور بکنگ رہنمائی"
            else -> "Service matcher, PKR estimates & escrow help"
        }
    }

    fun submit(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty() || isBusy) return
        inputText = ""
        viewModel.sendMessage(mode = mode, userText = cleaned, contextSummary = contextSummary)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("ai_sheet_container")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accentContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = accentContainer,
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isProvider) Icons.Rounded.Handyman else Icons.Rounded.ShoppingBag,
                                    contentDescription = null,
                                    tint = onAccentContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isProvider) {
                                        if (isUrdu) "پرووائیڈر" else "Provider"
                                    } else {
                                        if (isUrdu) "خریدار" else "Buyer"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp
                                    ),
                                    color = onAccentContainer
                                )
                            }
                        }
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.clearChat(mode) },
                        modifier = Modifier.testTag("ai_sheet_clear_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = if (isUrdu) "چیٹ صاف کریں" else "Clear chat",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("ai_sheet_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = if (isUrdu) "بند کریں" else "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Conversation list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 380.dp),
                contentPadding = PaddingValues(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty() && !isBusy && errorText == null) {
                    item {
                        Surface(
                            color = accentContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.18f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isProvider) {
                                        if (isUrdu) "اپنے کام کو بڑھانے کے لیے پوچھیں" else "Ask anything to grow your business"
                                    } else {
                                        if (isUrdu) "آج میں آپ کی کیا مدد کروں؟" else "How can I help you today?"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = onAccentContainer
                                )
                                Text(
                                    text = if (isProvider) {
                                        if (isUrdu) {
                                            "میں آپ کا بایو، سروس کی تفصیل، مناسب PKR ریٹس اور کسٹمر کو بھیجنے والے جوابات لکھ سکتا ہوں۔"
                                        } else {
                                            "I can draft your bio, service descriptions, fair PKR quotes, and polite customer replies. English, Roman Urdu, or Urdu supported."
                                        }
                                    } else {
                                        if (isUrdu) {
                                            "اپنا مسئلہ بتائیں — میں صحیح سروس، تخمینی خرچ (PKR) اور محفوظ بکنگ کا طریقہ بتاؤں گا۔"
                                        } else {
                                            "Describe your issue and I'll suggest the right service, typical PKR estimates, and booking tips. English, Roman Urdu, or Urdu supported."
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = onAccentContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    AiMessageBubble(
                        message = msg,
                        isProvider = isProvider,
                        isUrdu = isUrdu,
                        onCopy = {
                            clipboard.setText(AnnotatedString(msg.text))
                            Toast.makeText(
                                context,
                                if (isUrdu) "کاپی ہو گیا" else "Copied to clipboard",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }

                if (isBusy) {
                    item(key = "streaming_indicator") {
                        if (!streamingText.isNullOrEmpty()) {
                            AiMessageBubble(
                                message = AiMessage(id = "streaming", isUser = false, text = streamingText),
                                isProvider = isProvider,
                                isUrdu = isUrdu,
                                showCopy = false,
                                onCopy = {}
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = accentColor
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = if (isUrdu) "سوچ رہا ہے..." else "Thinking...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (errorText != null) {
                    item(key = "error_banner") {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_sheet_error_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = errorText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { viewModel.retryLast() },
                                    modifier = Modifier.testTag("ai_sheet_retry_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isUrdu) "دوبارہ" else "Retry")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Quick prompt chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chips.forEachIndexed { index, chip ->
                    SuggestionChip(
                        onClick = {
                            submit(if (isUrdu) chip.promptUr else chip.promptEn)
                        },
                        enabled = !isBusy,
                        label = {
                            Text(
                                text = if (isUrdu) chip.labelUr else chip.labelEn,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ai_sheet_chip_$index")
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Input row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = {
                        inputText = it
                        if (errorText != null) viewModel.resetErrorIfIdle()
                    },
                    placeholder = {
                        Text(
                            text = if (isProvider) {
                                if (isUrdu) "پرووائیڈر AI سے پوچھیں..." else "Ask in English, Roman Urdu or Urdu..."
                            } else {
                                if (isUrdu) "اپنا مسئلہ یا سوال لکھیں..." else "Ask in English, Roman Urdu or Urdu..."
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submit(inputText) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_sheet_input")
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(
                    onClick = { submit(inputText) },
                    enabled = inputText.isNotBlank() && !isBusy,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = accentColor,
                        contentColor = if (isProvider) {
                            MaterialTheme.colorScheme.onSecondary
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_sheet_send_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = if (isUrdu) "بھیجیں" else "Send"
                    )
                }
            }
        }
    }
}

@Composable
private fun AiMessageBubble(
    message: AiMessage,
    isProvider: Boolean,
    isUrdu: Boolean,
    showCopy: Boolean = true,
    onCopy: () -> Unit
) {
    val isUser = message.isUser
    val userContainer = if (isProvider) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.primary
    }
    val onUserContainer = if (isProvider) {
        MaterialTheme.colorScheme.onSecondary
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (isUser) userContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = if (isUser) onUserContainer else MaterialTheme.colorScheme.onSurface
                )
                if (!isUser && showCopy) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onCopy,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("ai_msg_copy_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = if (isUrdu) "کاپی کریں" else "Copy",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isUrdu) "کاپی" else "Copy",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}
