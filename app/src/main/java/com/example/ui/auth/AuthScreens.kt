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
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import androidx.compose.runtime.mutableIntStateOf
import com.example.core.AppLanguage
import com.example.core.LocalizedText
import com.example.core.MadadStrings
import com.example.core.MobileSessionSecurity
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
                    val mPath = Path().apply {
                        moveTo(w * 0.29f, h * 0.66f)
                        lineTo(w * 0.36f, h * 0.34f)
                        lineTo(w * 0.50f, h * 0.54f)
                        lineTo(w * 0.64f, h * 0.34f)
                        lineTo(w * 0.71f, h * 0.66f)
                    }
                    val mStroke = Stroke(width = w * 0.095f, cap = StrokeCap.Round)
                    val dotColor = Color.White.copy(alpha = 0.9f)
                    val dotRadius = w * 0.045f
                    val dotCenter = Offset(w * 0.72f, h * 0.25f)

                    onDrawBehind {
                        drawPath(path = badgePath, brush = badgeBrush)
                        drawPath(path = mPath, color = Color.White, style = mStroke)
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
fun DemoModePill(
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = BrandSecondary.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.45f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("welcome_demo_mode_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.PlayCircleOutline,
                contentDescription = MadadStrings.enterDemoMode.get(lang),
                tint = BrandSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = MadadStrings.demoModeShort.get(lang),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = BrandSecondary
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
    onEnterDemoMode: () -> Unit,
    onToggleLanguage: () -> Unit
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DemoModePill(
                        lang = lang,
                        onClick = onEnterDemoMode
                    )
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
                    value = withContext(Dispatchers.IO) {
                        val opts = BitmapFactory.Options().apply {
                            inSampleSize = 2
                            inPreferredConfig = Bitmap.Config.RGB_565
                        }
                        buildMap {
                            slides.forEach { slide ->
                                BitmapFactory.decodeResource(context.resources, slide.drawableRes, opts)
                                    ?.asImageBitmap()
                                    ?.let { put(slide.drawableRes, it) }
                            }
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                                    .width(dotWidth)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (isSelected) BrandPrimary else MaterialTheme.colorScheme.outline
                                    )
                                    .clickable(role = Role.Button) {
                                        pagerScope.launch {
                                            pagerState.animateScrollToPage(index)
                                        }
                                    }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    GradientPillButton(
                        text = MadadStrings.getStarted.get(lang),
                        isLoading = false,
                        onClick = onGetStarted,
                        modifier = Modifier.testTag("get_started_button")
                    )

                    Spacer(modifier = Modifier.height(24.dp))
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
    onEnterDemoMode: () -> Unit,
    onClearMessages: () -> Unit
) {
    BackHandler { onBack() }

    var isSignUpMode by rememberSaveable { mutableStateOf(false) }
    var fullName by rememberSaveable { mutableStateOf("") }
    var phoneInput by rememberSaveable { mutableStateOf(initialPhone) }
    var emailInput by rememberSaveable { mutableStateOf(initialEmail) }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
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
                    Text(
                        text = if (isSignUpMode) MadadStrings.createAccountTitle.get(lang) else MadadStrings.welcomeBack.get(lang),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 28.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isSignUpMode) MadadStrings.signUpToContinue.get(lang) else MadadStrings.signInToContinue.get(lang),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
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
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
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
                        text = if (isSignUpMode) MadadStrings.signUpButton.get(lang) else MadadStrings.signInButton.get(lang),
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
                        text = MadadStrings.signInWithGoogle.get(lang),
                        isLoading = isLoading,
                        onClick = onSignInWithGoogle,
                        modifier = Modifier.testTag("google_sign_in_button")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    PhoneOutlinePillButton(
                        text = MadadStrings.continueWithPhone.get(lang),
                        isLoading = isLoading,
                        onClick = onContinueWithPhone,
                        modifier = Modifier.testTag("login_phone_sign_in_button")
                    )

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
                                text = if (isSignUpMode) MadadStrings.signInLink.get(lang) else MadadStrings.signUpLink.get(lang),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = BrandPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onEnterDemoMode,
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_demo_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlayCircleOutline,
                            contentDescription = null,
                            tint = BrandSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = MadadStrings.enterDemoMode.get(lang),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = BrandSecondary
                        )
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
    onEnterDemoMode: () -> Unit,
    onSignOut: () -> Unit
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
                Box(modifier = Modifier.fillMaxWidth()) {
                    LanguageTogglePill(
                        lang = lang,
                        onToggle = onToggleLanguage,
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                MadadBrandHeader(lang = lang, showTagline = false)
                Spacer(modifier = Modifier.height(32.dp))

                Surface(
                    shape = CircleShape,
                    color = BrandPrimary.copy(alpha = 0.12f),
                    modifier = Modifier.size(88.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.MarkEmailRead,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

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
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Text(
                        text = MadadStrings.verifyEmailSubtitle.get(lang),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    if (statusMessage != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isError) MaterialTheme.colorScheme.error else BrandSecondary,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(26.dp))

                    GradientPillButton(
                        text = MadadStrings.iveVerifiedContinue.get(lang),
                        isLoading = isLoading,
                        onClick = onCheckVerified,
                        modifier = Modifier.testTag("verify_email_continue_button")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = onResendVerification,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, BrandPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("resend_verification_button")
                    ) {
                        Text(
                            text = MadadStrings.resendVerification.get(lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = BrandPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = onSignOut,
                        enabled = !isLoading,
                        modifier = Modifier.testTag("verify_email_sign_out_button")
                    ) {
                        Text(
                            text = MadadStrings.useAnotherAccount.get(lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedButton(
                        onClick = onEnterDemoMode,
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("verify_demo_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlayCircleOutline,
                            contentDescription = null,
                            tint = BrandSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = MadadStrings.enterDemoMode.get(lang),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = BrandSecondary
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
    onChangePhone: () -> Unit,
    onEnterDemoMode: () -> Unit
) {
    BackHandler {
        if (otpSentPhoneE164 != null) onChangePhone() else onBack()
    }

    var phoneInput by rememberSaveable { mutableStateOf(initialPhone.ifBlank { "+92" }) }
    var otpInput by rememberSaveable { mutableStateOf("") }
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
                                text = if (otpSentPhoneE164 == null) {
                                    MadadStrings.phoneAuthTitle.get(lang)
                                } else {
                                    MadadStrings.enterOtpTitle.get(lang)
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
                                text = if (otpSentPhoneE164 == null) {
                                    MadadStrings.phoneAuthSubtitle.get(lang)
                                } else {
                                    MadadStrings.otpSentToPrefix.get(lang) + MobileSessionSecurity.maskPhoneE164(otpSentPhoneE164)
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
                                Text(
                                    text = displayError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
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

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedButton(
                                onClick = onEnterDemoMode,
                                shape = RoundedCornerShape(28.dp),
                                border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("phone_auth_demo_mode_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayCircleOutline,
                                    contentDescription = null,
                                    tint = BrandSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = MadadStrings.enterDemoMode.get(lang),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = BrandSecondary
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}
