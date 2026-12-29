package com.example.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.LocationHelper
import com.example.core.MadadStrings
import com.example.data.firebase.UiState
import com.example.data.model.MardanArea
import com.example.data.model.ProviderProfile
import com.example.data.model.ServiceCategory
import com.example.data.model.VerificationStatus
import com.example.ui.DiscoveryFilters
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWarning

@Composable
fun CategoriesTabScreen(
    lang: AppLanguage,
    categories: List<ServiceCategory>,
    areas: List<MardanArea>,
    selectedAreaId: String,
    filters: DiscoveryFilters,
    providersState: UiState<List<ProviderProfile>>,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectProvider: (ProviderProfile) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allProviders = (providersState as? UiState.Success)?.data.orEmpty()
    val filteredProviders = remember(allProviders, categories, selectedAreaId, filters) {
        val query = filters.searchQuery.trim().lowercase()
        val categoryById = categories.associateBy { it.id }
        allProviders.filter { p ->
            val matchesArea = selectedAreaId.isBlank() || p.coverageAreaIds.contains(selectedAreaId)
            val matchesCategory = filters.selectedCategoryId.isBlank() || p.categoryIds.contains(filters.selectedCategoryId)
            val matchesVerified = !filters.verifiedOnly || p.verificationStatus == VerificationStatus.VERIFIED.value
            val matchesAvailable = !filters.availableOnly || p.available
            val matchesQuery = query.isBlank() ||
                p.displayName.lowercase().contains(query) ||
                p.bio.lowercase().contains(query) ||
                p.categoryIds.any { catId ->
                    val cat = categoryById[catId]
                    catId.lowercase().contains(query) ||
                        cat?.nameEn?.lowercase()?.contains(query) == true ||
                        cat?.nameUr?.lowercase()?.contains(query) == true
                }
            matchesArea && matchesCategory && matchesVerified && matchesAvailable && matchesQuery
        }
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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = MadadStrings.navCategories.get(lang),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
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
                            Icon(Icons.Outlined.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (filters.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Outlined.Close, contentDescription = MadadStrings.clearSearchDesc.get(lang))
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                text = MadadStrings.searchPlaceholder.get(lang),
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
                            .testTag("categories_search_input")
                    )

                    Surface(
                        onClick = onOpenFilterSheet,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (filters.verifiedOnly || filters.availableOnly) BrandPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        ),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("categories_filter_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Tune,
                                contentDescription = MadadStrings.filterButtonDesc.get(lang),
                                tint = if (filters.verifiedOnly || filters.availableOnly) BrandPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = filters.selectedCategoryId.isBlank(),
                            onClick = { onSelectCategory("") },
                            label = { Text(MadadStrings.allCategoriesOption.get(lang)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("chip_category_all")
                        )
                    }
                    items(categories, key = { it.id }) { cat ->
                        val selected = filters.selectedCategoryId == cat.id
                        val visual = categoryVisualFor(cat.iconKey)
                        val label = if (lang == AppLanguage.UR) cat.nameUr else cat.nameEn
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(if (selected) "" else cat.id) },
                            leadingIcon = {
                                Icon(
                                    imageVector = visual.icon,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else visual.accent,
                                    modifier = Modifier.size(19.dp)
                                )
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("chip_category_${cat.id}")
                        )
                    }
                }
            }

            item {
                Text(
                    text = MadadStrings.matchingProvidersTitle.get(lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            when (providersState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = BrandPrimary)
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Text(
                                text = providersState.message,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    if (filteredProviders.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = MadadStrings.noProvidersInAreaTitle.get(lang),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = MadadStrings.noProvidersInAreaSubtitle.get(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    if (filters.selectedCategoryId.isNotBlank() || filters.searchQuery.isNotBlank() || filters.verifiedOnly || filters.availableOnly) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        OutlinedButton(onClick = onResetFilters) {
                                            Text(MadadStrings.resetFilters.get(lang))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(filteredProviders, key = { it.id.ifBlank { it.userId } }) { provider ->
                            ProviderSummaryCard(
                                provider = provider,
                                areas = areas,
                                lang = lang,
                                onClick = { onSelectProvider(provider) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderSummaryCard(
    provider: ProviderProfile,
    areas: List<MardanArea>,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val areaNames = provider.coverageAreaIds.mapNotNull { areaId ->
        areas.firstOrNull { it.id == areaId }?.localizedName(lang)
    }.take(3).joinToString(" • ")

    val minRate = provider.minRatePkr ?: 0L
    val maxRate = provider.maxRatePkr ?: 0L
    val rateLabel = when {
        minRate > 0L && maxRate > minRate ->
            "${MadadStrings.estimatedRateLabel.get(lang)}: ${MadadStrings.formatPkr(minRate, lang)}–${MadadStrings.formatPkr(maxRate, lang)}"
        minRate > 0L ->
            "${MadadStrings.startingFromPrefix.get(lang)} ${MadadStrings.formatPkr(minRate, lang)}"
        else ->
            MadadStrings.quoteAfterInspectionLabel.get(lang)
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("provider_card_${provider.id.ifBlank { provider.userId }}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = provider.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (provider.verificationStatus == VerificationStatus.VERIFIED.value) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = MadadStrings.verifiedBadgeLabel.get(lang),
                                tint = BrandSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (areaNames.isNotBlank()) {
                        Text(
                            text = areaNames,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (provider.reviewCount > 0L) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = BrandWarning,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(java.util.Locale.US, "%.1f (%d)", provider.ratingAvg, provider.reviewCount),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            if (provider.bio.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = provider.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = rateLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${provider.experienceYears} ${MadadStrings.yearsExpSuffix.get(lang)}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (provider.available) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandSecondary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = MadadStrings.availableNowLabel.get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrandSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AreaPickerBottomSheet(
    lang: AppLanguage,
    areas: List<MardanArea>,
    selectedAreaId: String,
    onSelectArea: (String) -> Unit,
    onDismiss: () -> Unit,
    includeAllOption: Boolean = true,
    onOpenFullMapOrLocation: (() -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredAreas = remember(areas, searchQuery) {
        if (searchQuery.isBlank()) areas
        else areas.filter { LocationHelper.areaMatchesQuery(it, searchQuery) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = MadadStrings.selectAreaTitle.get(lang),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = MadadStrings.clearSearchDesc.get(lang))
                        }
                    }
                },
                placeholder = {
                    Text(
                        text = MadadStrings.searchAreaPlaceholder.get(lang),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = BrandPrimary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("area_picker_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (includeAllOption && searchQuery.isBlank()) {
                    item(key = "all_areas_option") {
                        AreaOptionRow(
                            title = MadadStrings.allMardanAreas.get(lang),
                            subtitle = null,
                            selected = selectedAreaId.isBlank(),
                            onClick = {
                                onSelectArea("")
                                onDismiss()
                            }
                        )
                    }
                }
                if (filteredAreas.isEmpty()) {
                    item(key = "empty_areas") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = MadadStrings.noMatchingLocationsLabel.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (onOpenFullMapOrLocation != null) {
                                OutlinedButton(
                                    onClick = {
                                        onDismiss()
                                        onOpenFullMapOrLocation()
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(MadadStrings.searchOnMapActionLabel.get(lang))
                                }
                            }
                        }
                    }
                } else {
                    items(filteredAreas, key = { it.id }) { area ->
                        val areaName = if (lang == AppLanguage.UR) area.nameUr else area.nameEn
                        val cityLabel = LocationHelper.cityDisplayName(area.city, lang)
                        AreaOptionRow(
                            title = areaName,
                            subtitle = cityLabel,
                            selected = selectedAreaId == area.id,
                            onClick = {
                                onSelectArea(area.id)
                                onDismiss()
                            }
                        )
                    }
                }
            }
            if (onOpenFullMapOrLocation != null && filteredAreas.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenFullMapOrLocation()
                    },
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("area_picker_open_full_location_btn")
                ) {
                    Text(MadadStrings.searchOnMapActionLabel.get(lang))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AreaOptionRow(
    title: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                ),
                color = if (selected) BrandPrimary else MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (selected) {
            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = BrandPrimary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterProvidersBottomSheet(
    lang: AppLanguage,
    initialFilters: DiscoveryFilters,
    onApply: (verifiedOnly: Boolean, availableOnly: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var verifiedOnly by remember(initialFilters) { mutableStateOf(initialFilters.verifiedOnly) }
    var availableOnly by remember(initialFilters) { mutableStateOf(initialFilters.availableOnly) }

    val switchColors = SwitchDefaults.colors(
        checkedThumbColor = Color.White,
        checkedTrackColor = BrandPrimary,
        checkedBorderColor = BrandPrimary,
        uncheckedThumbColor = Color.White,
        uncheckedTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f),
        uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = MadadStrings.filterTitle.get(lang),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (verifiedOnly) BrandPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.background,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (verifiedOnly) BrandPrimary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Switch) { verifiedOnly = !verifiedOnly }
                    .testTag("filter_verified_row")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = MadadStrings.filterVerifiedOnly.get(lang),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (verifiedOnly) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f).padding(end = 12.dp)
                    )
                    Switch(
                        checked = verifiedOnly,
                        onCheckedChange = { verifiedOnly = it },
                        colors = switchColors,
                        modifier = Modifier.testTag("filter_verified_switch")
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (availableOnly) BrandSecondary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.background,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (availableOnly) BrandSecondary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Switch) { availableOnly = !availableOnly }
                    .testTag("filter_available_row")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = MadadStrings.filterAvailableOnly.get(lang),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (availableOnly) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f).padding(end = 12.dp)
                    )
                    Switch(
                        checked = availableOnly,
                        onCheckedChange = { availableOnly = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BrandSecondary,
                            checkedBorderColor = BrandSecondary,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f),
                            uncheckedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier.testTag("filter_available_switch")
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        verifiedOnly = false
                        availableOnly = false
                        onApply(false, false)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("filter_reset_button")
                ) {
                    Text(MadadStrings.resetFilters.get(lang))
                }
                Button(
                    onClick = {
                        onApply(verifiedOnly, availableOnly)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("filter_apply_button")
                ) {
                    Text(MadadStrings.applyFilters.get(lang))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
