package com.example.ui.home

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Carpenter
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.FormatPaint
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Plumbing
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import com.example.R
import com.example.core.AppLanguage
import com.example.core.MadadStrings
import com.example.data.model.MardanArea
import com.example.data.model.ProviderProfile
import com.example.data.model.ServiceCategory
import com.example.data.model.VerificationStatus
import com.example.ui.DiscoveryFilters
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryBright
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWarning
import com.example.ui.theme.CatCarpenterBrown
import com.example.ui.theme.CatCleanerCyan
import com.example.ui.theme.CatElectricianAmber
import com.example.ui.theme.CatMasonOrange
import com.example.ui.theme.CatPainterTeal
import com.example.ui.theme.CatPlumberBlue
import com.example.ui.theme.CatTutorPurple
import com.example.ui.theme.HomeBannerEnd
import com.example.ui.theme.HomeBannerStart
import com.example.ui.theme.SpecialOfferEnd
import com.example.ui.theme.SpecialOfferStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

data class CategoryVisual(
    val icon: ImageVector,
    val accent: Color
)

fun categoryVisualFor(iconKey: String): CategoryVisual = when (iconKey.lowercase()) {
    "plumbing" -> CategoryVisual(Icons.Rounded.Plumbing, CatPlumberBlue)
    "bolt" -> CategoryVisual(Icons.Rounded.ElectricBolt, CatElectricianAmber)
    "carpenter" -> CategoryVisual(Icons.Rounded.Carpenter, CatCarpenterBrown)
    "format_paint" -> CategoryVisual(Icons.Rounded.FormatPaint, CatPainterTeal)
    "ac_unit" -> CategoryVisual(Icons.Rounded.AcUnit, CatCleanerCyan)
    "cleaning_services" -> CategoryVisual(Icons.Rounded.CleaningServices, CatPlumberBlue)
    "build" -> CategoryVisual(Icons.Rounded.Build, CatMasonOrange)
    "school" -> CategoryVisual(Icons.Rounded.School, CatTutorPurple)
    "engineering" -> CategoryVisual(Icons.Rounded.Engineering, CatMasonOrange)
    "solar_power" -> CategoryVisual(Icons.Rounded.WbSunny, CatElectricianAmber)
    "camera" -> CategoryVisual(Icons.Rounded.Videocam, CatTutorPurple)
    "computer" -> CategoryVisual(Icons.Rounded.Computer, CatPlumberBlue)
    "local_shipping" -> CategoryVisual(Icons.Rounded.LocalShipping, CatCarpenterBrown)
    "design_services" -> CategoryVisual(Icons.Rounded.DesignServices, CatPainterTeal)
    "handyman" -> CategoryVisual(Icons.Rounded.Handyman, CatMasonOrange)
    "home_repair" -> CategoryVisual(Icons.Rounded.HomeRepairService, BrandPrimary)
    "work", "more_horiz" -> CategoryVisual(Icons.Rounded.WorkOutline, BrandPrimary)
    else -> CategoryVisual(Icons.Rounded.WorkOutline, BrandPrimary)
}

@Composable
fun HomeScreen(
    lang: AppLanguage,
    darkMode: Boolean,
    categories: List<ServiceCategory>,
    areas: List<MardanArea>,
    providers: List<ProviderProfile>,
    selectedAreaId: String,
    filters: DiscoveryFilters,
    unreadNotificationCount: Int,
    onOpenAreaPicker: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenFilterSheet: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onExploreCategories: () -> Unit,
    onSelectCategory: (ServiceCategory) -> Unit,
    onSelectProvider: (ProviderProfile) -> Unit,
    onOpenHelpSupport: () -> Unit = {},
    hasProviderProfile: Boolean = false,
    onOpenProviderMode: () -> Unit = {},
    isGuest: Boolean = false,
    onRequireSignIn: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val selectedArea = areas.firstOrNull { it.id == selectedAreaId }
    val areaLabel = when {
        selectedArea == null -> MadadStrings.defaultCityMardan.get(lang)
        else -> "${selectedArea.localizedName(lang)}, ${com.example.core.LocationHelper.cityDisplayName(selectedArea.city, lang)}"
    }

    val trimmedQuery = filters.searchQuery.trim().lowercase()
    val filteredCategories = if (trimmedQuery.isEmpty()) {
        categories
    } else {
        categories.filter {
            it.nameEn.lowercase().contains(trimmedQuery) ||
                it.nameUr.lowercase().contains(trimmedQuery) ||
                it.namePs?.lowercase()?.contains(trimmedQuery) == true
        }
    }
    val filteredProviders = if (trimmedQuery.isEmpty()) {
        providers
    } else {
        val matchingCatIds = filteredCategories.map { it.id }.toSet()
        providers.filter { p ->
            p.displayName.lowercase().contains(trimmedQuery) ||
                p.bio.lowercase().contains(trimmedQuery) ||
                p.categoryIds.any { it in matchingCatIds }
        }
    }
    val isUnfiltered = trimmedQuery.isEmpty()
    val useFourByTwo = isUnfiltered && filteredCategories.size >= 7
    val displayCategories = if (useFourByTwo) {
        filteredCategories.take(7)
    } else {
        filteredCategories.take(6)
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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
        ) {
            item {
            // Top Bar: Location selector + Notification bell
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onOpenAreaPicker,
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("home_area_selector_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = MadadStrings.areaSettingLabel.get(lang),
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = areaLabel,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Surface(
                    onClick = onOpenNotifications,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_notifications_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = MadadStrings.notificationsTitle.get(lang),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(26.dp)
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

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar + Filter Icon Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = filters.searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(26.dp)
                        )
                    },
                    trailingIcon = {
                        if (filters.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = MadadStrings.clearSearchDesc.get(lang),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    placeholder = {
                        Text(
                            text = MadadStrings.searchPlaceholder.get(lang),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = BrandPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_search_input")
                )

                val hasActiveFilters = filters.verifiedOnly || filters.availableOnly
                Surface(
                    onClick = onOpenFilterSheet,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (hasActiveFilters) BrandPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    ),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("home_filter_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = MadadStrings.filterButtonDesc.get(lang),
                            tint = if (hasActiveFilters) BrandPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Auto-sliding Hero Promo Carousel (Sheet B2)
            HomeHeroCarousel(
                lang = lang,
                darkMode = darkMode,
                onExploreClick = onExploreCategories,
                onSupportClick = onOpenHelpSupport
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Popular Categories Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = MadadStrings.popularCategories.get(lang),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 21.sp,
                        letterSpacing = (-0.3).sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4 x 2 Grid (7 categories + More) when unfiltered, 3-col compact grid when searching
            if (useFourByTwo) {
                val firstRow = displayCategories.take(4)
                val secondRow = displayCategories.drop(4).take(3)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        firstRow.forEach { cat ->
                            PopularCategoryTile(
                                category = cat,
                                lang = lang,
                                compact = true,
                                onClick = { onSelectCategory(cat) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        secondRow.forEach { cat ->
                            PopularCategoryTile(
                                category = cat,
                                lang = lang,
                                compact = true,
                                onClick = { onSelectCategory(cat) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        MoreCategoryTile(
                            lang = lang,
                            onClick = onExploreCategories,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                val rows = displayCategories.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowCats ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowCats.forEach { cat ->
                                PopularCategoryTile(
                                    category = cat,
                                    lang = lang,
                                    compact = false,
                                    onClick = { onSelectCategory(cat) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - rowCats.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            if (displayCategories.isEmpty() && filteredProviders.isEmpty() && !isUnfiltered) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = MadadStrings.noMatchingCategoriesLabel.get(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = MadadStrings.clearSearchDesc.get(lang),
                                color = BrandPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Prominent Provider Mode / Earn with Trust Service card
            ProviderModeBannerCard(
                lang = lang,
                hasProviderProfile = hasProviderProfile,
                onClick = onOpenProviderMode
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Support Quick Banner Card
            SupportQuickBannerCard(
                lang = lang,
                onClick = onOpenHelpSupport
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Special Info Banner Card
            SpecialOfferBannerCard(
                lang = lang,
                darkMode = darkMode,
                onClick = onExploreCategories
            )

            val topProviders = filteredProviders.sortedByDescending { it.ratingAvg }.take(6)
            if (topProviders.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = MadadStrings.topRatedProvidersTitle.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    TextButton(onClick = onExploreCategories) {
                        Text(
                            text = MadadStrings.viewAll.get(lang),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = BrandPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(topProviders, key = { it.id.ifBlank { it.userId } }) { provider ->
                        val cat = categories.firstOrNull { it.id == provider.categoryIds.firstOrNull() }
                        val visual = categoryVisualFor(cat?.iconKey ?: "build")
                        Surface(
                            onClick = { onSelectProvider(provider) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .width(118.dp)
                                .testTag("home_top_provider_${provider.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .clip(CircleShape)
                                        .background(visual.accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = visual.icon,
                                        contentDescription = provider.displayName,
                                        tint = visual.accent,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = provider.displayName,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (provider.verificationStatus == VerificationStatus.VERIFIED.value) {
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = null,
                                            tint = BrandSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = BrandWarning,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = String.format(java.util.Locale.US, "%.1f", provider.ratingAvg),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HomeHeroCarousel(
    lang: AppLanguage,
    darkMode: Boolean,
    onExploreClick: () -> Unit,
    onSupportClick: () -> Unit
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    LaunchedEffect(pagerState.settledPage) {
        delay(5000L)
        if (!pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % 3)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_hero_carousel")
        ) { page ->
            when (page) {
                0 -> HomeHeroBannerCard(
                    lang = lang,
                    darkMode = darkMode,
                    onExploreClick = onExploreClick
                )
                1 -> HomePromoHeroSlide(
                    lang = lang,
                    darkMode = darkMode,
                    onExploreClick = onExploreClick
                )
                else -> HomeSupportHeroSlide(
                    lang = lang,
                    darkMode = darkMode,
                    onSupportClick = onSupportClick
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                val isSelected = pagerState.currentPage == index
                val dotWidth by animateDpAsState(
                    targetValue = if (isSelected) 22.dp else 7.dp,
                    label = "hero_dot_width"
                )
                Box(
                    modifier = Modifier
                        .height(7.dp)
                        .width(dotWidth)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) BrandPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
                        )
                )
            }
        }
    }
}

@Composable
private fun HomePromoHeroSlide(
    lang: AppLanguage,
    darkMode: Boolean,
    onExploreClick: () -> Unit
) {
    val bannerBrush = if (darkMode) {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            )
        )
    } else {
        Brush.horizontalGradient(listOf(SpecialOfferStart, SpecialOfferEnd))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(if (lang.isRtl) 224.dp else 206.dp)
            .testTag("home_special_offer_slide")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(bannerBrush)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandPrimary
                ) {
                    Text(
                        text = MadadStrings.specialOfferBadge.get(lang),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Column {
                    Text(
                        text = MadadStrings.specialOfferTitle.get(lang),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            lineHeight = if (lang == AppLanguage.UR) 28.sp else 26.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "${MadadStrings.specialOfferSubtitle.get(lang)} • ${MadadStrings.promoCodeBadge.get(lang)}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onExploreClick,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandPrimary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = MadadStrings.exploreNow.get(lang),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .weight(0.75f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                BrandPrimaryBright.copy(alpha = 0.25f),
                                BrandPrimary.copy(alpha = 0.16f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .shadow(6.dp, RoundedCornerShape(22.dp), clip = false)
                        .background(
                            brush = Brush.linearGradient(listOf(BrandPrimaryBright, BrandPrimary)),
                            shape = RoundedCornerShape(22.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = MadadStrings.specialOfferTitle.get(lang),
                        tint = Color.White,
                        modifier = Modifier.size(42.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeSupportHeroSlide(
    lang: AppLanguage,
    darkMode: Boolean,
    onSupportClick: () -> Unit
) {
    val bannerBrush = if (darkMode) {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            )
        )
    } else {
        Brush.horizontalGradient(listOf(HomeBannerStart, HomeBannerEnd))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(if (lang.isRtl) 224.dp else 206.dp)
            .testTag("home_support_hero_slide")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(bannerBrush)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandPrimary
                ) {
                    Text(
                        text = MadadStrings.support24x7Title.get(lang),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Column {
                    Text(
                        text = MadadStrings.supportHeroHeadline.get(lang),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            lineHeight = if (lang == AppLanguage.UR) 28.sp else 26.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = MadadStrings.supportHeroTagline.get(lang),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onSupportClick,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandPrimary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = MadadStrings.getHelpCta.get(lang),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .weight(0.75f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                BrandPrimary.copy(alpha = 0.16f),
                                BrandPrimaryBright.copy(alpha = 0.25f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .shadow(6.dp, CircleShape, clip = false)
                        .background(
                            brush = Brush.linearGradient(listOf(BrandPrimaryBright, BrandPrimary)),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = MadadStrings.support24x7Title.get(lang),
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeroBannerCard(
    lang: AppLanguage,
    darkMode: Boolean,
    onExploreClick: () -> Unit
) {
    val context = LocalContext.current
    val techBitmap by produceState<ImageBitmap?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            val opts = BitmapFactory.Options().apply {
                inSampleSize = 2
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(
                context.resources,
                R.drawable.home_technician_hero_1796841852888,
                opts
            )?.asImageBitmap()
        }
    }

    val bannerBrush = if (darkMode) {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
            )
        )
    } else {
        Brush.horizontalGradient(listOf(HomeBannerStart, HomeBannerEnd))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(if (lang.isRtl) 224.dp else 206.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(bannerBrush)
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1.22f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandPrimary
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = MadadStrings.trustedPlatformBadge.get(lang),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = MadadStrings.statusVerified.get(lang),
                                tint = BrandSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = MadadStrings.homeBannerHeadline.get(lang),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            lineHeight = if (lang == AppLanguage.UR) 28.sp else 26.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = MadadStrings.homeBannerTagline.get(lang),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onExploreClick,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandPrimary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_explore_now_button")
                ) {
                    Text(
                        text = MadadStrings.exploreNow.get(lang),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            Box(
                modifier = Modifier
                    .weight(0.88f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.BottomCenter
            ) {
                val bmp = techBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = MadadStrings.homeTechnicianDesc.get(lang),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun PopularCategoryTile(
    category: ServiceCategory,
    lang: AppLanguage,
    compact: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = categoryVisualFor(category.iconKey)
    val label = if (lang == AppLanguage.UR) category.nameUr else category.nameEn

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier
            .heightIn(min = if (compact) 104.dp else 118.dp)
            .minimumInteractiveComponentSize()
            .testTag("category_card_${category.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = if (compact) 12.dp else 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 48.dp else 58.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(visual.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = label,
                    tint = visual.accent,
                    modifier = Modifier.size(if (compact) 28.dp else 34.dp)
                )
            }
            Spacer(modifier = Modifier.height(if (compact) 8.dp else 10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 12.5.sp else 14.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MoreCategoryTile(
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = MadadStrings.moreCategoryLabel.get(lang)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = modifier
            .heightIn(min = 104.dp)
            .minimumInteractiveComponentSize()
            .testTag("category_card_more")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = label,
                    tint = BrandPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                ),
                color = BrandPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SupportQuickBannerCard(
    lang: AppLanguage,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("home_support_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(BrandPrimary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SupportAgent,
                    contentDescription = MadadStrings.support24x7Title.get(lang),
                    tint = BrandPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = MadadStrings.support24x7Title.get(lang),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = MadadStrings.support24x7Subtitle.get(lang),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = MadadStrings.getHelpCta.get(lang),
                tint = BrandPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun SpecialOfferBannerCard(
    lang: AppLanguage,
    darkMode: Boolean,
    onClick: () -> Unit
) {
    val offerBrush = if (darkMode) {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.surface
            )
        )
    } else {
        Brush.horizontalGradient(listOf(SpecialOfferStart, SpecialOfferEnd))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("home_special_offer_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(offerBrush)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .shadow(4.dp, RoundedCornerShape(18.dp), clip = false)
                    .background(
                        brush = Brush.linearGradient(listOf(BrandPrimaryBright, BrandPrimary)),
                        shape = RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CardGiftcard,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandPrimary
                ) {
                    Text(
                        text = MadadStrings.specialOfferBadge.get(lang),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = MadadStrings.specialOfferTitle.get(lang),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        letterSpacing = (-0.2).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = MadadStrings.specialOfferSubtitle.get(lang),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(BrandPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = MadadStrings.exploreNow.get(lang),
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ProviderModeBannerCard(
    lang: AppLanguage,
    hasProviderProfile: Boolean,
    onClick: () -> Unit
) {
    val title = if (hasProviderProfile) {
        MadadStrings.providerDashboardTitle.get(lang)
    } else {
        MadadStrings.providerOnboardingCardTitle.get(lang)
    }
    val subtitle = if (hasProviderProfile) {
        MadadStrings.providerDashboardSubtitle.get(lang)
    } else {
        MadadStrings.providerOnboardingCardSubtitle.get(lang)
    }
    val ctaLabel = if (hasProviderProfile) {
        MadadStrings.openDashboardCta.get(lang)
    } else {
        MadadStrings.joinNowCta.get(lang)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("home_provider_mode_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(BrandPrimary, BrandSecondary)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkOutline,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = MadadStrings.providerModeBadge.get(lang),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = ctaLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = BrandPrimary,
                        maxLines = 1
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
}

