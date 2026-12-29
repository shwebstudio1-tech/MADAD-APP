package com.example.ui.auth

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.LocalizedText
import com.example.core.MadadStrings
import com.example.core.MobileSessionSecurity
import com.example.core.ProviderAuthCheckResult
import com.example.core.ProviderCredentialMetadata
import com.example.core.ProviderCredentialStore
import com.example.ui.provider.CnicVisualTransformation
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryBright
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWaveDeep
import com.example.ui.theme.BrandWaveTint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SoftAuthWaveBackground(
    darkMode: Boolean,
    content: @Composable () -> Unit
) {
    val baseBg = MaterialTheme.colorScheme.background
    val waveTint = if (darkMode) BrandPrimary.copy(alpha = 0.16f) else BrandWaveTint.copy(alpha = 0.65f)
    val waveMid = if (darkMode) BrandPrimary.copy(alpha = 0.28f) else BrandWaveDeep.copy(alpha = 0.24f)
    val waveBottom = if (darkMode) BrandPrimary.copy(alpha = 0.45f) else BrandPrimaryBright.copy(alpha = 0.85f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(baseBg)
            .drawWithCache {
                val w = size.width
                val h = size.height

                val topRightPath = Path().apply {
                    moveTo(w * 0.45f, 0f)
                    cubicTo(w * 0.60f, h * 0.10f, w * 0.82f, h * 0.08f, w, h * 0.18f)
                    lineTo(w, 0f)
                    close()
                }
                val midLeftPath = Path().apply {
                    moveTo(0f, h * 0.16f)
                    cubicTo(w * 0.16f, h * 0.22f, w * 0.14f, h * 0.38f, 0f, h * 0.46f)
                    close()
                }
                val backWave = Path().apply {
                    moveTo(0f, h * 0.87f)
                    cubicTo(w * 0.28f, h * 0.82f, w * 0.62f, h * 0.94f, w, h * 0.86f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                val frontWave = Path().apply {
                    moveTo(0f, h * 0.92f)
                    cubicTo(w * 0.34f, h * 0.98f, w * 0.68f, h * 0.88f, w, h * 0.93f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                val midTint = waveTint.copy(alpha = 0.45f)
                val frontBrush = Brush.horizontalGradient(listOf(BrandPrimary, waveBottom))

                onDrawBehind {
                    drawPath(path = topRightPath, color = waveTint)
                    drawPath(path = midLeftPath, color = midTint)
                    drawPath(path = backWave, color = waveMid)
                    drawPath(path = frontWave, brush = frontBrush)
                }
            }
    ) {
        content()
    }
}

@Composable
fun MadadBrandHeader(
    lang: AppLanguage,
    showTagline: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .drawWithCache {
                    val w = size.width
                    val h = size.height

                    val badgePath = Path().apply {
                        moveTo(w * 0.18f, h * 0.14f)
                        cubicTo(w * 0.45f, h * 0.05f, w * 0.78f, h * 0.08f, w * 0.86f, h * 0.28f)
                        cubicTo(w * 0.94f, h * 0.52f, w * 0.76f, h * 0.82f, w * 0.48f, h * 0.90f)
                        cubicTo(w * 0.24f, h * 0.84f, w * 0.10f, h * 0.56f, w * 0.18f, h * 0.14f)
                        close()
                    }
                    val badgeBrush = Brush.linearGradient(
                        colors = listOf(BrandPrimary, BrandPrimaryBright, BrandSecondary),
                        start = Offset(0f, h),
                        end = Offset(w, 0f)
                    )
                    val tTopBarPath = Path().apply {
                        moveTo(w * 0.30f, h * 0.35f)
                        lineTo(w * 0.70f, h * 0.35f)
                    }
                    val tStemPath = Path().apply {
                        moveTo(w * 0.50f, h * 0.35f)
                        lineTo(w * 0.50f, h * 0.67f)
                    }
                    val emblemStroke = Stroke(width = w * 0.105f, cap = StrokeCap.Round)
                    val dotColor = Color.White.copy(alpha = 0.9f)
                    val dotRadius = w * 0.045f
                    val dotCenter = Offset(w * 0.72f, h * 0.25f)

                    onDrawBehind {
                        drawPath(path = badgePath, brush = badgeBrush)
                        drawPath(path = tTopBarPath, color = Color.White, style = emblemStroke)
                        drawPath(path = tStemPath, color = Color.White, style = emblemStroke)
                        drawCircle(color = dotColor, radius = dotRadius, center = dotCenter)
                    }
                }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = MadadStrings.appName.get(lang),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                letterSpacing = 1.2.sp
            ),
            color = BrandPrimary
        )

        if (showTagline) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = MadadStrings.tagline.get(lang),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LanguageTogglePill(
    lang: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shadowElevation = 2.dp,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("language_toggle_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = MadadStrings.languageLabel.get(lang),
                tint = BrandPrimary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (lang == AppLanguage.EN) "اردو" else "EN",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun GradientPillButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = Color.Transparent
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(28.dp), clip = false)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(BrandPrimaryBright, BrandPrimary)
                ),
                shape = RoundedCornerShape(28.dp)
            )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.2.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ),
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

@Composable
fun GoogleMarkIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val stroke = size.width * 0.20f
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -145f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 155f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.50f),
            end = Offset(size.width - inset * 0.4f, size.height * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun GoogleOutlinePillButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(28.dp), clip = false)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = BrandPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                GoogleMarkIcon()
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun PhoneOutlinePillButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.2.dp, BrandPrimary.copy(alpha = 0.65f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = BrandPrimary
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(28.dp), clip = false)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Phone,
                contentDescription = null,
                tint = BrandPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private data class WelcomeSlide(
    val drawableRes: Int,
    val headline: LocalizedText,
    val subtitle: LocalizedText,
    val contentDesc: LocalizedText
)

@Composable
fun WelcomeScreen(
    lang: AppLanguage,
    darkMode: Boolean,
    onGetStarted: () -> Unit,
    onToggleLanguage: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {}
) {
    SoftAuthWaveBackground(darkMode = darkMode) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LanguageTogglePill(
                        lang = lang,
                        onToggle = onToggleLanguage
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                MadadBrandHeader(lang = lang, showTagline = true)
                Spacer(modifier = Modifier.height(14.dp))

                val slides = remember {
                    listOf(
                        WelcomeSlide(
                            drawableRes = R.drawable.img_pakistan_hero_1796822843917,
                            headline = MadadStrings.welcomeHeadline,
                            subtitle = MadadStrings.welcomeSubtitle,
                            contentDesc = MadadStrings.heroIllustrationDesc
                        ),
                        WelcomeSlide(
                            drawableRes = R.drawable.service_experts_hero_1796832704144,
                            headline = MadadStrings.welcomeSlide2Headline,
                            subtitle = MadadStrings.welcomeSlide2Subtitle,
                            contentDesc = MadadStrings.heroSlide2Desc
                        ),
                        WelcomeSlide(
                            drawableRes = R.drawable.easy_booking_hero_1796832705139,
                            headline = MadadStrings.welcomeSlide3Headline,
                            subtitle = MadadStrings.welcomeSlide3Subtitle,
                            contentDesc = MadadStrings.heroSlide3Desc
                        )
                    )
                }

                val pagerState = rememberPagerState(pageCount = { slides.size })
                val pagerScope = rememberCoroutineScope()

                LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
                    if (!pagerState.isScrollInProgress) {
                        delay(3500)
                        val nextPage = (pagerState.currentPage + 1) % slides.size
                        pagerState.animateScrollToPage(nextPage)
                    }
                }

                val context = LocalContext.current
                val slideBitmaps by produceState<Map<Int, ImageBitmap>>(initialValue = emptyMap(), context) {
                    val opts = BitmapFactory.Options().apply {
                        inSampleSize = 2
                        inPreferredConfig = Bitmap.Config.RGB_565
                    }
                    val loaded = mutableMapOf<Int, ImageBitmap>()
                    slides.forEach { slide ->
                        val bmp = withContext(Dispatchers.IO) {
                            BitmapFactory.decodeResource(context.resources, slide.drawableRes, opts)
                                ?.asImageBitmap()
                        }
                        if (bmp != null) {
                            loaded[slide.drawableRes] = bmp
                            value = loaded.toMap()
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("welcome_hero_pager")
                    ) { page ->
                        val slide = slides[page]
                        val bmp = slideBitmaps[slide.drawableRes]
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = slide.contentDesc.get(lang),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize())
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier.widthIn(max = 440.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val activeSlide = slides[pagerState.currentPage]
                    AnimatedContent(
                        targetState = activeSlide,
                        label = "welcome_slide_copy"
                    ) { slide ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 104.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = slide.headline.get(lang),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 27.sp,
                                    lineHeight = 34.sp
                                ),
                                color = BrandPrimary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = slide.subtitle.get(lang),
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        slides.indices.forEach { index ->
                            val isSelected = pagerState.currentPage == index
                            val dotWidth by animateDpAsState(
                                targetValue = if (isSelected) 22.dp else 8.dp,
                                label = "dot_width_$index"
                            )
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clickable(role = Role.Button) {
                                        pagerScope.launch {
                                            pagerState.animateScrollToPage(index)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(dotWidth)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (isSelected) BrandPrimary else MaterialTheme.colorScheme.outline
                                        )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GradientPillButton(
                        text = MadadStrings.getStarted.get(lang),
                        isLoading = false,
                        onClick = onGetStarted,
                        modifier = Modifier.testTag("get_started_button")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    TextButton(
                        onClick = onOpenPrivacyPolicy,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("welcome_privacy_policy_link")
                    ) {
                        Text(
                            text = if (lang == AppLanguage.UR) {
                                "پرائیویسی پالیسی اور شرائط دیکھیں"
                            } else {
                                "Privacy Policy & Terms"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(
    lang: AppLanguage,
    darkMode: Boolean,
    isLoading: Boolean,
    authError: String?,
    infoMessage: String?,
    initialEmail: String,
    initialRememberMe: Boolean,
    initialPhone: String,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onEmailSignIn: (email: String, password: String, rememberMe: Boolean) -> Unit,
    onEmailSignUp: (fullName: String, normalizedPhone: String, email: String, password: String, rememberMe: Boolean) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    onSignInWithGoogle: () -> Unit,
    onContinueWithPhone: () -> Unit,
    onProviderCnicLogin: () -> Unit,
    onClearMessages: () -> Unit,
    isProviderFlow: Boolean = false,
    initialSignUpMode: Boolean = false
) {
    BackHandler { onBack() }

    val roleAccent = if (isProviderFlow) BrandSecondary else BrandPrimary
    var isSignUpMode by rememberSaveable(isProviderFlow, initialSignUpMode) {
        mutableStateOf(initialSignUpMode)
    }
    var fullName by rememberSaveable { mutableStateOf("") }
    var phoneInput by rememberSaveable { mutableStateOf(initialPhone) }
    var emailInput by rememberSaveable { mutableStateOf(initialEmail) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by rememberSaveable { mutableStateOf(initialRememberMe) }
    var localError by remember { mutableStateOf<String?>(null) }

    fun validateAndSubmit() {
        localError = null
        onClearMessages()

        val cleanEmail = emailInput.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            localError = MadadStrings.invalidEmailError.get(lang)
            return
        }
        if (isSignUpMode) {
            if (passwordInput.length < 8 ||
                !passwordInput.any { it.isLetter() } ||
                !passwordInput.any { it.isDigit() }
            ) {
                localError = MadadStrings.weakSignupPasswordError.get(lang)
                return
            }
        } else if (passwordInput.length < 6) {
            localError = MadadStrings.shortPasswordError.get(lang)
            return
        }

        if (isSignUpMode) {
            val cleanName = fullName.trim()
            if (cleanName.length < 2) {
                localError = MadadStrings.enterNameError.get(lang)
                return
            }
            val trimmedPhone = phoneInput.trim()
            val normalizedPhone = if (trimmedPhone.isNotEmpty()) {
                val parsed = MadadStrings.normalizePakistanPhoneToE164(trimmedPhone)
                if (parsed == null) {
                    localError = MadadStrings.invalidPhoneHint.get(lang)
                    return
                }
                parsed
            } else {
                ""
            }
            onEmailSignUp(cleanName, normalizedPhone, cleanEmail, passwordInput, rememberMe)
        } else {
            onEmailSignIn(cleanEmail, passwordInput, rememberMe)
        }
    }

    fun triggerForgotPassword() {
        localError = null
        onClearMessages()
        val cleanEmail = emailInput.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            localError = MadadStrings.enterEmailForResetError.get(lang)
            return
        }
        onForgotPassword(cleanEmail)
    }

    SoftAuthWaveBackground(darkMode = darkMode) {
        Scaffold(
            containerColor = Color.Transparent,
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
                        .widthIn(max = 560.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("login_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = MadadStrings.backContentDesc.get(lang),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            LanguageTogglePill(
                                lang = lang,
                                onToggle = onToggleLanguage
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        MadadBrandHeader(lang = lang, showTagline = false)
                        Spacer(modifier = Modifier.height(20.dp))

                        Column(
                            modifier = Modifier.widthIn(max = 440.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = roleAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, roleAccent.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag(if (isProviderFlow) "provider_role_badge" else "buyer_role_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isProviderFlow) Icons.Outlined.WorkOutline else Icons.Outlined.ShoppingBag,
                                        contentDescription = null,
                                        tint = roleAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isProviderFlow) {
                                            MadadStrings.serviceProviderBadge.get(lang)
                                        } else {
                                            MadadStrings.serviceBuyerBadge.get(lang)
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        ),
                                        color = roleAccent
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = when {
                                    isProviderFlow && isSignUpMode -> MadadStrings.providerRegisterTitle.get(lang)
                                    isProviderFlow -> MadadStrings.providerPortalTitle.get(lang)
                                    isSignUpMode -> MadadStrings.buyerSignUpTitle.get(lang)
                                    else -> MadadStrings.buyerLoginTitle.get(lang)
                                },
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = when {
                                    isProviderFlow && isSignUpMode -> MadadStrings.providerRegisterSubtitle.get(lang)
                                    isProviderFlow -> MadadStrings.providerPortalSubtitle.get(lang)
                                    isSignUpMode -> MadadStrings.buyerSignUpSubtitle.get(lang)
                                    else -> MadadStrings.buyerLoginSubtitle.get(lang)
                                },
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            if (isProviderFlow) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Surface(
                                    shape = RoundedCornerShape(28.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, roleAccent.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        val signInSelected = !isSignUpMode
                                        Surface(
                                            onClick = {
                                                if (isSignUpMode) {
                                                    isSignUpMode = false
                                                    localError = null
                                                    onClearMessages()
                                                }
                                            },
                                            shape = RoundedCornerShape(24.dp),
                                            color = if (signInSelected) roleAccent else Color.Transparent,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("provider_mode_signin_tab")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = MadadStrings.providerTabSignIn.get(lang),
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = if (signInSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = {
                                                if (!isSignUpMode) {
                                                    isSignUpMode = true
                                                    localError = null
                                                    onClearMessages()
                                                }
                                            },
                                            shape = RoundedCornerShape(24.dp),
                                            color = if (!signInSelected) roleAccent else Color.Transparent,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("provider_mode_register_tab")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = MadadStrings.providerTabRegister.get(lang),
                                                    style = MaterialTheme.typography.labelLarge.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = if (!signInSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }

                                if (isSignUpMode) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(
                                            MadadStrings.providerStepAccount.get(lang) to true,
                                            MadadStrings.providerStepDetails.get(lang) to false,
                                            MadadStrings.providerStepPhotos.get(lang) to false
                                        ).forEach { (stepLabel, active) ->
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (active) roleAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (active) roleAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                                ),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = stepLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = if (active) roleAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            val fieldColors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = roleAccent,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                            )

                            if (isSignUpMode) {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = {
                                        fullName = it
                                        localError = null
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    placeholder = { Text(MadadStrings.fullNameLabel.get(lang)) },
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("signup_name_input")
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = {
                                        phoneInput = it
                                        localError = null
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Phone,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    placeholder = { Text(MadadStrings.optionalPhoneLabel.get(lang)) },
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_phone_input")
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = {
                                    emailInput = it
                                    localError = null
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    capitalization = KeyboardCapitalization.None,
                                    autoCorrectEnabled = false
                                ),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Email,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                placeholder = { Text(MadadStrings.emailLabel.get(lang)) },
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_email_input")
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = {
                                    passwordInput = it
                                    localError = null
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { passwordVisible = !passwordVisible },
                                        modifier = Modifier.testTag("password_visibility_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (passwordVisible) {
                                                MadadStrings.hidePasswordDesc.get(lang)
                                            } else {
                                                MadadStrings.showPasswordDesc.get(lang)
                                            },
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                placeholder = { Text(MadadStrings.passwordLabel.get(lang)) },
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_input")
                            )

                            if (!isSignUpMode) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = rememberMe,
                                            onCheckedChange = { rememberMe = it },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = BrandPrimary,
                                                uncheckedColor = MaterialTheme.colorScheme.outline
                                            ),
                                            modifier = Modifier.testTag("remember_me_checkbox")
                                        )
                                        Text(
                                            text = MadadStrings.rememberMe.get(lang),
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    TextButton(
                                        onClick = { triggerForgotPassword() },
                                        enabled = !isLoading,
                                        modifier = Modifier.testTag("forgot_password_button")
                                    ) {
                                        Text(
                                            text = MadadStrings.forgotPassword.get(lang),
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            ),
                                            color = BrandPrimary
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.height(18.dp))
                            }

                            val displayError = localError ?: authError
                            if (displayError != null) {
                                Text(
                                    text = displayError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                            }

                            if (infoMessage != null) {
                                Text(
                                    text = infoMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BrandSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                            }

                            GradientPillButton(
                                text = when {
                                    isProviderFlow && isSignUpMode -> MadadStrings.providerStartVerificationCta.get(lang)
                                    isSignUpMode -> MadadStrings.signUpButton.get(lang)
                                    else -> MadadStrings.signInButton.get(lang)
                                },
                                isLoading = isLoading,
                                onClick = { validateAndSubmit() },
                                modifier = Modifier.testTag("email_auth_submit_button")
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                )
                                Text(
                                    text = MadadStrings.orContinueWith.get(lang),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            GoogleOutlinePillButton(
                                text = MadadStrings.continueWithGoogleInstant.get(lang),
                                isLoading = isLoading,
                                onClick = onSignInWithGoogle,
                                modifier = Modifier.testTag("google_sign_in_button")
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = onContinueWithPhone,
                                    enabled = !isLoading,
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface,
                                    shadowElevation = 3.dp,
                                    border = BorderStroke(1.2.dp, BrandPrimary.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .size(56.dp)
                                        .testTag("login_phone_sign_in_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Phone,
                                            contentDescription = MadadStrings.continueWithPhone.get(lang),
                                            tint = BrandPrimary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }

                                if (isProviderFlow && !isSignUpMode) {
                                    Surface(
                                        onClick = onProviderCnicLogin,
                                        enabled = !isLoading,
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surface,
                                        shadowElevation = 3.dp,
                                        border = BorderStroke(1.2.dp, BrandSecondary.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .size(56.dp)
                                            .testTag("login_provider_cnic_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Outlined.Badge,
                                                contentDescription = MadadStrings.providerCnicLoginButton.get(lang),
                                                tint = BrandSecondary,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (isSignUpMode) MadadStrings.alreadyHaveAccount.get(lang) else MadadStrings.dontHaveAccount.get(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = {
                                        isSignUpMode = !isSignUpMode
                                        localError = null
                                        onClearMessages()
                                    },
                                    modifier = Modifier.testTag("toggle_auth_mode_button")
                                ) {
                                    Text(
                                        text = when {
                                            isProviderFlow && isSignUpMode -> MadadStrings.providerTabSignIn.get(lang)
                                            isProviderFlow -> MadadStrings.providerTabRegister.get(lang)
                                            isSignUpMode -> MadadStrings.signInLink.get(lang)
                                            else -> MadadStrings.signUpLink.get(lang)
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = roleAccent
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun computeResendCooldownSec(
    lastSentAtMs: Long,
    nowMs: Long = System.currentTimeMillis()
): Int {
    if (lastSentAtMs <= 0L) return 0
    val elapsed = nowMs - lastSentAtMs
    if (elapsed >= 60_000L) return 0
    return (((60_000L - elapsed) + 999L) / 1000L).toInt().coerceAtLeast(1)
}

@Composable
fun VerifyEmailScreen(
    lang: AppLanguage,
    darkMode: Boolean,
    userEmail: String,
    isLoading: Boolean,
    statusMessage: String?,
    isError: Boolean,
    onToggleLanguage: () -> Unit,
    onCheckVerified: () -> Unit,
    onResendVerification: () -> Unit,
    onContinueWithGoogle: () -> Unit,
    onSignOut: () -> Unit,
    isSendingVerification: Boolean = false,
    lastSentAtMs: Long = 0L,
    onEnsureVerificationSent: () -> Unit = {},
    onCheckVerifiedSilently: () -> Unit = {},
    onEditMistypedEmail: () -> Unit = {},
    onVerifyWithPhone: () -> Unit = {}
) {
    var resendSecondsLeft by remember(lastSentAtMs) {
        mutableIntStateOf(computeResendCooldownSec(lastSentAtMs))
    }

    LaunchedEffect(userEmail) {
        if (userEmail.isNotBlank()) {
            onEnsureVerificationSent()
        }
    }

    LaunchedEffect(lastSentAtMs) {
        while (true) {
            val remaining = computeResendCooldownSec(lastSentAtMs)
            resendSecondsLeft = remaining
            if (remaining <= 0) break
            delay(1000L)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onCheckVerifiedSilently()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    SoftAuthWaveBackground(darkMode = darkMode) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            LanguageTogglePill(
                                lang = lang,
                                onToggle = onToggleLanguage,
                                modifier = Modifier.align(Alignment.CenterEnd)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        MadadBrandHeader(lang = lang, showTagline = false)
                        Spacer(modifier = Modifier.height(28.dp))

                        Surface(
                            shape = CircleShape,
                            color = BrandPrimary.copy(alpha = 0.12f),
                            modifier = Modifier.size(84.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.MarkEmailRead,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Column(
                            modifier = Modifier.widthIn(max = 440.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = MadadStrings.verifyEmailTitle.get(lang),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            if (userEmail.isNotBlank()) {
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = BrandPrimary,
                                    textAlign = TextAlign.Center
                                )
                                TextButton(
                                    onClick = onEditMistypedEmail,
                                    enabled = !isLoading || isSendingVerification,
                                    modifier = Modifier.testTag("verify_edit_email_button")
                                ) {
                                    Text(
                                        text = MadadStrings.editMistypedEmail.get(lang),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = BrandPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }

                            Text(
                                text = MadadStrings.verifyEmailSubtitle.get(lang),
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            if (!statusMessage.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isError) {
                                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f)
                                    } else {
                                        BrandSecondary.copy(alpha = 0.12f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (isError) {
                                            MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                                        } else {
                                            BrandSecondary.copy(alpha = 0.35f)
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = statusMessage,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = if (isError) {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        } else {
                                            BrandSecondary
                                        },
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(22.dp))

                            GradientPillButton(
                                text = MadadStrings.iveVerifiedContinue.get(lang),
                                isLoading = isLoading && !isSendingVerification,
                                onClick = onCheckVerified,
                                modifier = Modifier.testTag("verify_email_continue_button")
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            val canResend = !isLoading && !isSendingVerification && resendSecondsLeft == 0
                            OutlinedButton(
                                onClick = onResendVerification,
                                enabled = canResend,
                                shape = RoundedCornerShape(28.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (canResend) BrandPrimary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("resend_verification_button")
                            ) {
                                Text(
                                    text = when {
                                        isSendingVerification -> MadadStrings.sendingVerificationLink.get(lang)
                                        resendSecondsLeft > 0 ->
                                            "${MadadStrings.resendEmailInPrefix.get(lang)}${resendSecondsLeft}s"
                                        else -> MadadStrings.resendVerification.get(lang)
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                    color = if (canResend) BrandPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            GoogleOutlinePillButton(
                                text = MadadStrings.continueWithGoogleInstant.get(lang),
                                isLoading = isLoading && !isSendingVerification,
                                onClick = onContinueWithGoogle,
                                modifier = Modifier.testTag("verify_email_google_button")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = onVerifyWithPhone,
                                enabled = !isLoading || isSendingVerification,
                                shape = RoundedCornerShape(28.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("verify_email_phone_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Phone,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = MadadStrings.verifyWithPhoneInstead.get(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            TextButton(
                                onClick = onSignOut,
                                enabled = !isLoading || isSendingVerification,
                                modifier = Modifier.testTag("verify_email_sign_out_button")
                            ) {
                                Text(
                                    text = MadadStrings.useAnotherAccount.get(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhoneAuthScreen(
    lang: AppLanguage,
    darkMode: Boolean,
    initialPhone: String,
    isLoading: Boolean,
    otpSentPhoneE164: String?,
    authError: String?,
    infoMessage: String?,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSendOtp: (normalizedE164: String, isResend: Boolean) -> Unit,
    onVerifyOtp: (otpCode: String) -> Unit,
    onContinueWithGoogle: () -> Unit,
    onChangePhone: () -> Unit,
    linkModeTitle: String? = null,
    linkModeSubtitle: String? = null,
    showGoogleAlternative: Boolean = true,
    showContinueLaterFallback: Boolean = false,
    onContinueLater: (() -> Unit)? = null
) {
    BackHandler {
        if (otpSentPhoneE164 != null) onChangePhone() else onBack()
    }

    var phoneInput by rememberSaveable { mutableStateOf(initialPhone.ifBlank { "+92" }) }
    var otpInput by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    var resendSecondsLeft by rememberSaveable(otpSentPhoneE164) { mutableIntStateOf(if (otpSentPhoneE164 != null) 60 else 0) }

    LaunchedEffect(otpSentPhoneE164, resendSecondsLeft) {
        if (otpSentPhoneE164 != null && resendSecondsLeft > 0) {
            delay(1000)
            resendSecondsLeft -= 1
        }
    }

    fun submitPhone() {
        localError = null
        val normalized = MadadStrings.normalizePakistanPhoneToE164(phoneInput)
        if (normalized == null) {
            localError = MadadStrings.invalidPhoneHint.get(lang)
            return
        }
        onSendOtp(normalized, false)
    }

    fun submitOtp() {
        localError = null
        val cleanOtp = otpInput.trim()
        if (!MobileSessionSecurity.isValidSixDigitOtp(cleanOtp)) {
            localError = MadadStrings.invalidOtpError.get(lang)
            return
        }
        onVerifyOtp(cleanOtp)
    }

    SoftAuthWaveBackground(darkMode = darkMode) {
        Scaffold(
            containerColor = Color.Transparent,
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
                        .widthIn(max = 560.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { if (otpSentPhoneE164 != null) onChangePhone() else onBack() },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("phone_auth_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = MadadStrings.backContentDesc.get(lang),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            LanguageTogglePill(
                                lang = lang,
                                onToggle = onToggleLanguage
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        MadadBrandHeader(lang = lang, showTagline = false)
                        Spacer(modifier = Modifier.height(22.dp))

                        Surface(
                            shape = CircleShape,
                            color = BrandPrimary.copy(alpha = 0.12f),
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (otpSentPhoneE164 == null) Icons.Outlined.Phone else Icons.Outlined.Sms,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Column(
                            modifier = Modifier.widthIn(max = 440.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = when {
                                    otpSentPhoneE164 != null -> MadadStrings.enterOtpTitle.get(lang)
                                    !linkModeTitle.isNullOrBlank() -> linkModeTitle
                                    else -> MadadStrings.phoneAuthTitle.get(lang)
                                },
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = when {
                                    otpSentPhoneE164 != null -> MadadStrings.otpSentToPrefix.get(lang) + MobileSessionSecurity.maskPhoneE164(otpSentPhoneE164)
                                    !linkModeSubtitle.isNullOrBlank() -> linkModeSubtitle
                                    else -> MadadStrings.phoneAuthSubtitle.get(lang)
                                },
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(22.dp))

                            if (otpSentPhoneE164 == null) {
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = {
                                        phoneInput = it
                                        localError = null
                                    },
                                    label = { Text(MadadStrings.phoneDisplayLabel.get(lang)) },
                                    placeholder = { Text("03001234567 / +923001234567") },
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Phone,
                                            contentDescription = null,
                                            tint = BrandPrimary
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BrandPrimary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("phone_auth_number_input")
                                )
                            } else {
                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = { raw ->
                                        val digitsOnly = raw.filter { it.isDigit() }.take(6)
                                        otpInput = digitsOnly
                                        localError = null
                                    },
                                    label = { Text(MadadStrings.otpCodeLabel.get(lang)) },
                                    placeholder = { Text("••••••") },
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = null,
                                            tint = BrandPrimary
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BrandPrimary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("phone_auth_otp_input")
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            val displayError = localError ?: authError
                            if (!displayError.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    Text(
                                        text = displayError,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }

                            if (!infoMessage.isNullOrBlank()) {
                                Text(
                                    text = infoMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BrandSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                            }

                            if (otpSentPhoneE164 == null) {
                                GradientPillButton(
                                    text = MadadStrings.sendOtpBtn.get(lang),
                                    isLoading = isLoading,
                                    onClick = { submitPhone() },
                                    modifier = Modifier.testTag("phone_auth_send_otp_button")
                                )
                            } else {
                                GradientPillButton(
                                    text = MadadStrings.verifyOtpBtn.get(lang),
                                    isLoading = isLoading,
                                    onClick = { submitOtp() },
                                    modifier = Modifier.testTag("phone_auth_verify_otp_button")
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = {
                                            otpInput = ""
                                            localError = null
                                            onChangePhone()
                                        },
                                        enabled = !isLoading,
                                        modifier = Modifier.testTag("phone_auth_change_number_button")
                                    ) {
                                        Text(
                                            text = MadadStrings.changePhoneBtn.get(lang),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    TextButton(
                                        onClick = {
                                            resendSecondsLeft = 60
                                            onSendOtp(otpSentPhoneE164, true)
                                        },
                                        enabled = !isLoading && resendSecondsLeft == 0,
                                        modifier = Modifier.testTag("phone_auth_resend_otp_button")
                                    ) {
                                        Text(
                                            text = if (resendSecondsLeft > 0) {
                                                "${MadadStrings.resendOtpInPrefix.get(lang)}${resendSecondsLeft}s"
                                            } else {
                                                MadadStrings.resendOtpBtn.get(lang)
                                            },
                                            color = if (resendSecondsLeft == 0) BrandPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            if (showGoogleAlternative) {
                                Spacer(modifier = Modifier.height(14.dp))
                                GoogleOutlinePillButton(
                                    text = MadadStrings.continueWithGoogleInstant.get(lang),
                                    isLoading = isLoading,
                                    onClick = onContinueWithGoogle,
                                    modifier = Modifier.testTag("phone_auth_google_fallback_button")
                                )
                            }

                            if (showContinueLaterFallback && onContinueLater != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = onContinueLater,
                                    shape = RoundedCornerShape(28.dp),
                                    border = BorderStroke(1.2.dp, BrandPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("phone_auth_continue_later_button")
                                ) {
                                    Text(
                                        text = MadadStrings.continueWithoutSmsFallback.get(lang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = BrandPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BrandPrimary.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.22f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Security,
                                        contentDescription = null,
                                        tint = BrandPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = MadadStrings.phoneAuthSecurityNote.get(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProviderCnicLoginScreen(
    lang: AppLanguage,
    darkMode: Boolean,
    isLoading: Boolean,
    authError: String?,
    verifiedAwaitingCloudMeta: ProviderCredentialMetadata?,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onCredentialsVerified: (ProviderCredentialMetadata, String) -> Unit,
    onContinueWithGoogle: () -> Unit,
    onContinueWithPhone: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var cnicDigits by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    fun submitCnicLogin() {
        localError = null
        if (!ProviderCredentialStore.isValidCnic(cnicDigits)) {
            localError = MadadStrings.invalidCnicError.get(lang)
            return
        }
        if (passwordInput.length < 6) {
            localError = MadadStrings.shortPasswordError.get(lang)
            return
        }
        checking = true
        scope.launch {
            val result = ProviderCredentialStore.verifyCredentials(
                context = context,
                rawCnic = cnicDigits,
                rawPassword = passwordInput
            )
            checking = false
            when (result) {
                is ProviderAuthCheckResult.Success -> {
                    onCredentialsVerified(result.metadata, passwordInput)
                }
                ProviderAuthCheckResult.NotFound -> {
                    localError = MadadStrings.providerCnicNotFoundError.get(lang)
                }
                ProviderAuthCheckResult.WrongPassword -> {
                    localError = MadadStrings.providerCnicWrongPasswordError.get(lang)
                }
                is ProviderAuthCheckResult.LockedOut -> {
                    localError = "${MadadStrings.providerCnicLockedPrefix.get(lang)}${result.secondsRemaining}s"
                }
            }
        }
    }

    SoftAuthWaveBackground(darkMode = darkMode) {
        Scaffold(
            containerColor = Color.Transparent,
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
                        .widthIn(max = 560.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("provider_cnic_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = MadadStrings.backContentDesc.get(lang),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            LanguageTogglePill(lang = lang, onToggle = onToggleLanguage)
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        MadadBrandHeader(lang = lang, showTagline = false)
                        Spacer(modifier = Modifier.height(20.dp))

                        Column(
                            modifier = Modifier.widthIn(max = 440.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = BrandSecondary.copy(alpha = 0.14f),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Badge,
                                        contentDescription = null,
                                        tint = BrandSecondary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = MadadStrings.providerCnicLoginTitle.get(lang),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 26.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = MadadStrings.providerCnicLoginSubtitle.get(lang),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(22.dp))

                            val fieldColors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = BrandPrimary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                            )

                            OutlinedTextField(
                                value = cnicDigits,
                                onValueChange = {
                                    cnicDigits = ProviderCredentialStore.normalizeCnicDigits(it)
                                    localError = null
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                visualTransformation = CnicVisualTransformation,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Badge,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                label = { Text(MadadStrings.cnicNumberLabel.get(lang)) },
                                placeholder = { Text(MadadStrings.cnicPlaceholder.get(lang)) },
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("provider_cnic_login_input")
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = {
                                    passwordInput = it
                                    localError = null
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(28.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { passwordVisible = !passwordVisible },
                                        modifier = Modifier.testTag("provider_cnic_password_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (passwordVisible) {
                                                MadadStrings.hidePasswordDesc.get(lang)
                                            } else {
                                                MadadStrings.showPasswordDesc.get(lang)
                                            }
                                        )
                                    }
                                },
                                label = { Text(MadadStrings.passwordLabel.get(lang)) },
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("provider_cnic_login_password_input")
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            val displayErr = localError ?: authError
                            if (displayErr != null) {
                                Text(
                                    text = displayErr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }

                            if (verifiedAwaitingCloudMeta != null) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = BrandSecondary.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = MadadStrings.providerCnicVerifiedCloudPrompt.get(lang),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        if (verifiedAwaitingCloudMeta.providerName.isNotBlank()) {
                                            Text(
                                                text = "${verifiedAwaitingCloudMeta.providerName} • ${verifiedAwaitingCloudMeta.maskedCnic}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = BrandSecondary
                                            )
                                        }
                                        GoogleOutlinePillButton(
                                            text = MadadStrings.continueWithGoogleInstant.get(lang),
                                            isLoading = isLoading,
                                            onClick = onContinueWithGoogle,
                                            modifier = Modifier.testTag("provider_cnic_cloud_google_btn")
                                        )
                                        PhoneOutlinePillButton(
                                            text = MadadStrings.continueWithPhone.get(lang),
                                            isLoading = isLoading,
                                            onClick = { onContinueWithPhone(verifiedAwaitingCloudMeta.phoneE164) },
                                            modifier = Modifier.testTag("provider_cnic_cloud_phone_btn")
                                        )
                                    }
                                }
                            } else {
                                GradientPillButton(
                                    text = MadadStrings.providerCnicLoginCta.get(lang),
                                    isLoading = isLoading || checking,
                                    onClick = { submitCnicLogin() },
                                    modifier = Modifier.testTag("provider_cnic_login_submit_button")
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoleSelectionScreen(
    lang: AppLanguage,
    darkMode: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSelectBuyer: () -> Unit,
    onSelectProvider: () -> Unit
) {
    BackHandler { onBack() }

    SoftAuthWaveBackground(darkMode = darkMode) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("role_select_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = MadadStrings.backContentDesc.get(lang),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            LanguageTogglePill(lang = lang, onToggle = onToggleLanguage)
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        MadadBrandHeader(lang = lang, showTagline = false)
                        Spacer(modifier = Modifier.height(26.dp))

                        Text(
                            text = MadadStrings.roleSelectTitle.get(lang),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 26.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = MadadStrings.roleSelectSubtitle.get(lang),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        RoleChoiceCard(
                            title = MadadStrings.continueAsBuyerTitle.get(lang),
                            subtitle = MadadStrings.continueAsBuyerSubtitle.get(lang),
                            icon = Icons.Outlined.ShoppingBag,
                            accent = BrandPrimary,
                            onClick = onSelectBuyer,
                            modifier = Modifier.testTag("role_select_buyer_card")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        RoleChoiceCard(
                            title = MadadStrings.continueAsProviderTitle.get(lang),
                            subtitle = MadadStrings.continueAsProviderSubtitle.get(lang),
                            icon = Icons.Outlined.WorkOutline,
                            accent = BrandSecondary,
                            onClick = onSelectProvider,
                            modifier = Modifier.testTag("role_select_provider_card")
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleChoiceCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.38f)),
        shadowElevation = 3.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}


