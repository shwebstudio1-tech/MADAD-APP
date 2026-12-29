package com.example.ui.home

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.core.AppLanguage
import com.example.core.AppPreferences
import com.example.core.MadadStrings
import com.example.core.MediaStorageHelper
import com.example.core.ThemeMode
import com.example.ui.components.BrandedSubScreenHeader
import com.example.ui.components.CenteredEmblemHero
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.SkyInfoBanner
import com.example.ui.theme.BrandOnPrimary
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryBright
import com.example.ui.theme.BrandPrimaryDark
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWaveTint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AppSettingsScreen(
    lang: AppLanguage,
    preferences: AppPreferences,
    onThemeModeChange: (ThemeMode) -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onPushAlertsToggle: (Boolean) -> Unit,
    onEmailNotifsToggle: (Boolean) -> Unit,
    onOpenAbout: () -> Unit,
    onResetSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var cacheBytes by remember { mutableLongStateOf(MediaStorageHelper.getLocalCacheSizeBytes(context)) }
    var showResetDialog by remember { mutableStateOf(false) }

    val currentLangDisplay = when (preferences.language) {
        AppLanguage.EN -> "English"
        AppLanguage.UR -> "اردو"
        AppLanguage.PS -> "پشتو"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BrandedSubScreenHeader(
                lang = lang,
                onBack = onBack,
                backTestTag = "settings_back_btn",
                trailingIcon = Icons.Outlined.Settings,
                trailingContentDesc = MadadStrings.appSettingsTitle.get(lang)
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
                        icon = Icons.Outlined.Settings,
                        title = MadadStrings.appSettingsTitle.get(lang),
                        subtitle = MadadStrings.appSettingsSubtitle.get(lang),
                        badgeSize = 64.dp
                    )
                }

                // Appearance Section
                item {
                    SettingsSectionCard(
                        icon = Icons.Outlined.Palette,
                        title = MadadStrings.appearanceSection.get(lang)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SettingsRowIcon(Icons.Outlined.WbSunny)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = MadadStrings.themeModeLabel.get(lang),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = MadadStrings.themeModeSub.get(lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(4.dp)
                                ) {
                                    val modes = listOf(
                                        ThemeMode.LIGHT to MadadStrings.themeLight.get(lang),
                                        ThemeMode.DARK to MadadStrings.themeDark.get(lang),
                                        ThemeMode.AUTO to MadadStrings.themeAuto.get(lang)
                                    )
                                    modes.forEach { (mode, label) ->
                                        val selected = preferences.themeMode == mode
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(18.dp))
                                                .background(
                                                    if (selected) MaterialTheme.colorScheme.primary
                                                    else Color.Transparent
                                                )
                                                .clickable { onThemeModeChange(mode) }
                                                .padding(vertical = 8.dp)
                                                .testTag("theme_mode_${mode.code}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (selected) BrandOnPrimary
                                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenLanguagePicker)
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("settings_language_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SettingsRowIcon(Icons.Outlined.Language)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = MadadStrings.languageLabel.get(lang),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = MadadStrings.selectLanguageSub.get(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = currentLangDisplay,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Notifications Section
                item {
                    SettingsSectionCard(
                        icon = Icons.Outlined.Notifications,
                        title = MadadStrings.notificationsSection.get(lang)
                    ) {
                        SettingsSwitchRow(
                            icon = Icons.Outlined.NotificationsActive,
                            title = MadadStrings.pushNotifsLabel.get(lang),
                            subtitle = MadadStrings.pushNotifsSub.get(lang),
                            checked = preferences.pushAlertsEnabled,
                            onCheckedChange = onPushAlertsToggle,
                            testTag = "settings_push_switch"
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        SettingsSwitchRow(
                            icon = Icons.Outlined.MailOutline,
                            title = MadadStrings.emailNotifsLabel.get(lang),
                            subtitle = MadadStrings.emailNotifsSub.get(lang),
                            checked = preferences.emailNotifsEnabled,
                            onCheckedChange = onEmailNotifsToggle,
                            testTag = "settings_email_switch"
                        )
                    }
                }

                // Other Settings Section
                item {
                    SettingsSectionCard(
                        icon = Icons.Outlined.Shield,
                        title = MadadStrings.otherSettingsSection.get(lang)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    scope.launch {
                                        val remaining = withContext(Dispatchers.IO) {
                                            MediaStorageHelper.clearAllLocalCache(context)
                                        }
                                        cacheBytes = remaining
                                        Toast.makeText(
                                            context,
                                            MadadStrings.cacheClearedToast.get(lang),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("settings_clear_cache_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SettingsRowIcon(Icons.Outlined.DeleteOutline)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = MadadStrings.clearCacheLabel.get(lang),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = MadadStrings.clearCacheSub.get(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = MediaStorageHelper.formatCacheSize(cacheBytes),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenAbout)
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("settings_about_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SettingsRowIcon(Icons.Outlined.Info)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = MadadStrings.aboutAppTitle.get(lang),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Version ${BuildConfig.VERSION_NAME}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
                    text = MadadStrings.resetSettingsBtn.get(lang),
                    leadingIcon = Icons.Rounded.Refresh,
                    onClick = { showResetDialog = true },
                    testTag = "reset_settings_btn"
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = {
                Text(
                    text = MadadStrings.resetSettingsConfirmTitle.get(lang),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            },
            text = {
                Text(MadadStrings.resetSettingsConfirmBody.get(lang))
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetSettings()
                        Toast.makeText(
                            context,
                            MadadStrings.settingsResetToast.get(lang),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.testTag("confirm_reset_settings_btn")
                ) {
                    Text(MadadStrings.resetFilters.get(lang))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(MadadStrings.cancelLinkBtn.get(lang))
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
            content()
        }
    }
}

@Composable
private fun SettingsRowIcon(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsRowIcon(icon)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BrandPrimary,
                checkedBorderColor = BrandPrimary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f),
                uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

private data class LanguageOptionItem(
    val language: AppLanguage,
    val title: String,
    val subtitle: String,
    val badgeCode: String,
    val badgeColor: Color
)

@Composable
fun SelectLanguageScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var selectedLang by rememberSaveable(currentLanguage) { mutableStateOf(currentLanguage) }

    val options = remember {
        listOf(
            LanguageOptionItem(
                language = AppLanguage.EN,
                title = "English",
                subtitle = "Use English language",
                badgeCode = "EN",
                badgeColor = BrandPrimary
            ),
            LanguageOptionItem(
                language = AppLanguage.UR,
                title = "اردو",
                subtitle = "اردو زبان استعمال کریں",
                badgeCode = "PK",
                badgeColor = BrandSecondary
            ),
            LanguageOptionItem(
                language = AppLanguage.PS,
                title = "پشتو",
                subtitle = "پښتو ژبه وکاروئ",
                badgeCode = "PK",
                badgeColor = BrandPrimaryBright
            )
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BrandedSubScreenHeader(
                lang = selectedLang,
                onBack = onBack,
                backTestTag = "language_back_btn",
                trailingIcon = Icons.Outlined.Public,
                trailingContentDesc = MadadStrings.selectLanguageTitle.get(selectedLang)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 6.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CenteredEmblemHero(
                    icon = Icons.Outlined.Public,
                    title = MadadStrings.selectLanguageTitle.get(selectedLang),
                    subtitle = MadadStrings.selectLanguageSubtitle.get(selectedLang),
                    isCircle = true
                )

                options.forEach { opt ->
                    val isSelected = selectedLang == opt.language
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedLang = opt.language }
                            .testTag("lang_option_${opt.language.code}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedLang = opt.language }
                            )
                            Surface(
                                shape = CircleShape,
                                color = opt.badgeColor.copy(alpha = 0.16f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = opt.badgeCode,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = opt.badgeColor
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = opt.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = opt.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                SkyInfoBanner(text = MadadStrings.languageTipBanner.get(selectedLang))
            }

            Box(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(vertical = 14.dp)
            ) {
                GradientPrimaryButton(
                    text = MadadStrings.continueBtn.get(selectedLang),
                    trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = {
                        onSelectLanguage(selectedLang)
                        onBack()
                    },
                    testTag = "language_continue_btn"
                )
            }
        }
    }
}

@Composable
fun LogoutConfirmationScreen(
    lang: AppLanguage,
    onConfirmLogout: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onCancel)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BrandedSubScreenHeader(
                lang = lang,
                onBack = onCancel,
                backTestTag = "logout_back_btn",
                trailingIcon = Icons.AutoMirrored.Rounded.Logout,
                trailingContentDesc = MadadStrings.logoutTitle.get(lang)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
            // Custom 3D-inspired Cobalt Exit Door Illustration
            val pedestalShadowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Soft circular pedestal shadow
                    drawOval(
                        color = pedestalShadowColor,
                        topLeft = Offset(w * 0.14f, h * 0.72f),
                        size = Size(w * 0.72f, h * 0.18f)
                    )
                    drawOval(
                        color = BrandPrimary.copy(alpha = 0.12f),
                        topLeft = Offset(w * 0.22f, h * 0.74f),
                        size = Size(w * 0.56f, h * 0.12f)
                    )

                    // Floating side accent blocks
                    drawRoundRect(
                        color = BrandPrimaryBright.copy(alpha = 0.8f),
                        topLeft = Offset(w * 0.16f, h * 0.50f),
                        size = Size(w * 0.1f, h * 0.12f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )
                    drawRoundRect(
                        color = BrandPrimary.copy(alpha = 0.55f),
                        topLeft = Offset(w * 0.74f, h * 0.42f),
                        size = Size(w * 0.1f, h * 0.12f),
                        cornerRadius = CornerRadius(14f, 14f)
                    )

                    // Cobalt exit door body
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(BrandPrimaryBright, BrandPrimary, BrandPrimaryDark)
                        ),
                        topLeft = Offset(w * 0.29f, h * 0.14f),
                        size = Size(w * 0.42f, h * 0.62f),
                        cornerRadius = CornerRadius(26f, 26f)
                    )
                    // Inner bevel
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.2f),
                        topLeft = Offset(w * 0.33f, h * 0.18f),
                        size = Size(w * 0.34f, h * 0.54f),
                        cornerRadius = CornerRadius(18f, 18f),
                        style = Stroke(width = 3f)
                    )

                    // White exit frame & arrow
                    val framePath = Path().apply {
                        moveTo(w * 0.52f, h * 0.34f)
                        lineTo(w * 0.40f, h * 0.34f)
                        lineTo(w * 0.40f, h * 0.56f)
                        lineTo(w * 0.52f, h * 0.56f)
                    }
                    drawPath(
                        path = framePath,
                        color = Color.White,
                        style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.46f, h * 0.45f),
                        end = Offset(w * 0.63f, h * 0.45f),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )
                    val arrowHead = Path().apply {
                        moveTo(w * 0.56f, h * 0.37f)
                        lineTo(w * 0.64f, h * 0.45f)
                        lineTo(w * 0.56f, h * 0.53f)
                    }
                    drawPath(
                        path = arrowHead,
                        color = Color.White,
                        style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = MadadStrings.logoutTitle.get(lang),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = MadadStrings.logoutConfirmQuestion.get(lang),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))
            GradientPrimaryButton(
                text = MadadStrings.yesLogoutBtn.get(lang),
                trailingIcon = Icons.AutoMirrored.Rounded.Logout,
                onClick = onConfirmLogout,
                testTag = "confirm_logout_yes_btn"
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_logout_cancel_btn")
            ) {
                Text(
                    text = MadadStrings.cancelLinkBtn.get(lang),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SkyInfoBanner(
                icon = Icons.Outlined.VerifiedUser,
                text = MadadStrings.logoutSafeNotice.get(lang)
            )
            }
        }
    }
}

@Composable
fun AboutAppScreen(
    lang: AppLanguage,
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    fun launchEmail() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:shwebstudio1@gmail.com")
            putExtra(Intent.EXTRA_SUBJECT, "Trust Service App Feedback")
        }
        val ok = runCatching { context.startActivity(intent) }.isSuccess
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
                backTestTag = "about_back_btn",
                trailingIcon = Icons.Outlined.Info,
                trailingContentDesc = MadadStrings.aboutAppTitle.get(lang),
                showBottomWave = false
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
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            // Branded Hero Banner with subtle landmark art
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_pakistan_hero_1796822843917),
                            contentDescription = MadadStrings.heroIllustrationDesc.get(lang),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.18f)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(BrandPrimaryDark, BrandPrimary, BrandPrimaryBright)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = BrandOnPrimary,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = MadadStrings.appName.get(lang),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Connect • Book • Grow",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = MadadStrings.aboutAppSubtitle.get(lang),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Details Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AboutInfoRow(
                            icon = Icons.Outlined.Layers,
                            title = MadadStrings.appVersionLabel.get(lang),
                            subtitle = "${BuildConfig.VERSION_NAME} (${MadadStrings.latestBadge.get(lang)})"
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        AboutInfoRow(
                            icon = Icons.Outlined.Business,
                            title = MadadStrings.developedByLabel.get(lang),
                            subtitle = MadadStrings.developedByValue.get(lang)
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        AboutInfoRow(
                            icon = Icons.Outlined.Email,
                            title = MadadStrings.contactUsLabel.get(lang),
                            subtitle = "shwebstudio1@gmail.com",
                            onClick = { launchEmail() },
                            testTag = "about_contact_row"
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        AboutInfoRow(
                            icon = Icons.Outlined.LocationOn,
                            title = MadadStrings.websiteLabel.get(lang),
                            subtitle = MadadStrings.websiteValue.get(lang)
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        AboutInfoRow(
                            icon = Icons.Outlined.VerifiedUser,
                            title = MadadStrings.termsTitle.get(lang),
                            subtitle = MadadStrings.termsSubtitle.get(lang),
                            onClick = onOpenTerms,
                            testTag = "about_terms_row"
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        AboutInfoRow(
                            icon = Icons.Outlined.Shield,
                            title = MadadStrings.privacyPolicyTitle.get(lang),
                            subtitle = MadadStrings.privacyPolicySubtitle.get(lang),
                            onClick = onOpenPrivacy,
                            testTag = "about_privacy_row"
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        AboutInfoRow(
                            icon = Icons.Outlined.Language,
                            title = if (lang == AppLanguage.UR) "آن لائن پرائیویسی پالیسی" else "Online Privacy Policy",
                            subtitle = MadadStrings.PRIVACY_POLICY_URL,
                            onClick = { MadadStrings.openExternalUrl(context, MadadStrings.PRIVACY_POLICY_URL) },
                            testTag = "about_privacy_online_row"
                        )
                    }
                }
            }

            // Footer badge
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = MadadStrings.madeWithLoveFooter.get(lang),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 16.dp)
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun AboutInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    testTag: String? = null
) {
    val rowMod = Modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .padding(horizontal = 16.dp, vertical = 14.dp)

    Row(
        modifier = rowMod,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsRowIcon(icon)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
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
        if (onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
