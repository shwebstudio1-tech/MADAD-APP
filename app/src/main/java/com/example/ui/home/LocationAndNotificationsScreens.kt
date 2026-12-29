package com.example.ui.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppLanguage
import com.example.core.LocationHelper
import com.example.core.MadadNotificationManager
import com.example.core.MadadStrings
import com.example.data.model.AppNotification
import com.example.data.model.MardanArea
import com.example.ui.theme.BrandError
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryBright
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandWarning
import com.example.ui.theme.HomeBannerEnd
import com.example.ui.theme.HomeBannerStart
import kotlinx.coroutines.launch

@Composable
fun LocationSelectionScreen(
    lang: AppLanguage,
    areas: List<MardanArea>,
    selectedAreaId: String,
    lastGpsLat: Double = 0.0,
    lastGpsLng: Double = 0.0,
    lastGpsAddress: String = "",
    onSaveGpsLocation: (areaId: String, lat: Double, lng: Double, address: String) -> Unit = { _, _, _, _ -> },
    onCreateCustomArea: (suspend (city: String, nameEn: String, nameUr: String) -> Result<MardanArea>)? = null,
    onBack: () -> Unit,
    onConfirmLocation: (areaId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var draftAreaId by rememberSaveable { mutableStateOf(selectedAreaId) }
    val initialCity = remember(areas, selectedAreaId) {
        areas.firstOrNull { it.id == selectedAreaId }?.city.orEmpty()
    }
    var selectedCityFilter by rememberSaveable { mutableStateOf(initialCity) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var gpsBusy by remember { mutableStateOf(false) }
    var gpsStatusNote by remember { mutableStateOf<String?>(null) }
    var gpsLat by rememberSaveable { mutableDoubleStateOf(lastGpsLat) }
    var gpsLng by rememberSaveable { mutableDoubleStateOf(lastGpsLng) }
    var gpsAddress by rememberSaveable { mutableStateOf(lastGpsAddress) }
    var showInAppMapPicker by rememberSaveable { mutableStateOf(false) }
    var initialMapSearchQuery by rememberSaveable { mutableStateOf("") }
    var showAddAreaDialog by rememberSaveable { mutableStateOf(false) }
    var addedAreaError by remember { mutableStateOf<String?>(null) }

    val availableCities = remember(areas) {
        val fromAreas = areas.map { it.city }.filter { it.isNotBlank() }.distinct()
        val ordered = LocationHelper.PAKISTAN_CITIES.map { it.cityKey }.filter { it in fromAreas }
        val extras = fromAreas.filter { it !in ordered }.sorted()
        ordered + extras
    }

    fun triggerRealGpsFetch() {
        gpsBusy = true
        gpsStatusNote = MadadStrings.gpsDetectingLabel.get(lang)
        scope.launch {
            val res = LocationHelper.fetchCurrentMardanLocation(context)
            gpsBusy = false
            res.onSuccess { match ->
                draftAreaId = match.areaId
                selectedCityFilter = match.city
                gpsLat = match.latitude
                gpsLng = match.longitude
                gpsAddress = match.resolvedAddress
                gpsStatusNote = match.resolvedAddress
                onSaveGpsLocation(match.areaId, match.latitude, match.longitude, match.resolvedAddress)
            }.onFailure { err ->
                gpsStatusNote = err.message ?: MadadStrings.gpsPermissionDeniedNote.get(lang)
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            triggerRealGpsFetch()
        } else {
            gpsStatusNote = MadadStrings.gpsPermissionDeniedNote.get(lang)
        }
    }

    fun requestOrFetchGps() {
        if (LocationHelper.hasLocationPermission(context)) {
            triggerRealGpsFetch()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val cityFilteredAreas = remember(areas, selectedCityFilter, searchQuery) {
        areas.filter { area ->
            val cityMatch = selectedCityFilter.isBlank() ||
                area.city.equals(selectedCityFilter, ignoreCase = true)
            cityMatch && LocationHelper.areaMatchesQuery(area, searchQuery)
        }
    }
    val widenedToAllCities = remember(cityFilteredAreas, selectedCityFilter, searchQuery) {
        searchQuery.isNotBlank() && selectedCityFilter.isNotBlank() && cityFilteredAreas.isEmpty()
    }
    val filteredAreas = remember(areas, cityFilteredAreas, widenedToAllCities, searchQuery) {
        if (widenedToAllCities) {
            areas.filter { LocationHelper.areaMatchesQuery(it, searchQuery) }
        } else {
            cityFilteredAreas
        }
    }

    val activeArea = areas.firstOrNull { it.id == draftAreaId }
    val activeLabel = activeArea?.let {
        val areaName = it.localizedName(lang)
        val cityName = LocationHelper.cityDisplayName(it.city, lang)
        "$areaName, $cityName"
    } ?: if (selectedCityFilter.isNotBlank()) {
        "${LocationHelper.cityDisplayName(selectedCityFilter, lang)}, Pakistan"
    } else {
        MadadStrings.allMardanAreas.get(lang)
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
                        onClick = onBack,
                        testTag = "location_back_btn"
                    )
                    Surface(
                        shape = CircleShape,
                        color = BrandPrimary.copy(alpha = 0.12f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = { onConfirmLocation(draftAreaId) },
                        shape = RoundedCornerShape(28.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .height(54.dp)
                            .testTag("location_confirm_button")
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = MadadStrings.confirmLocationCta.get(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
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
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = MadadStrings.selectYourLocationTitle.get(lang),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = MadadStrings.selectYourLocationSubtitle.get(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        PakistanCitiesMapCard(
                            lang = lang,
                            selectedCity = selectedCityFilter.ifBlank { activeArea?.city.orEmpty() },
                            onSelectCity = { cityMeta ->
                                selectedCityFilter = cityMeta.cityKey
                                val firstInCity = areas.firstOrNull {
                                    it.city.equals(cityMeta.cityKey, ignoreCase = true)
                                }
                                if (firstInCity != null) {
                                    draftAreaId = firstInCity.id
                                    gpsLat = 0.0
                                    gpsLng = 0.0
                                    gpsAddress = ""
                                }
                            },
                            onOpenFullMap = {
                                showInAppMapPicker = true
                            }
                        )
                    }
                }

                // Current GPS Location + Maps Card
                item {
                    Card(
                        onClick = { if (!gpsBusy) requestOrFetchGps() },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("location_current_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(BrandPrimary.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (gpsBusy) {
                                        CircularProgressIndicator(
                                            color = BrandPrimary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.MyLocation,
                                            contentDescription = null,
                                            tint = BrandPrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = MadadStrings.currentLocationLabel.get(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = activeLabel,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val subNote = gpsStatusNote ?: gpsAddress.takeIf { it.isNotBlank() }
                                    if (!subNote.isNullOrBlank()) {
                                        Text(
                                            text = subNote,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { if (!gpsBusy) requestOrFetchGps() },
                                    shape = RoundedCornerShape(20.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("location_detect_gps_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MyLocation,
                                        contentDescription = null,
                                        tint = BrandPrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = MadadStrings.detectGpsAreaBtn.get(lang),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        initialMapSearchQuery = ""
                                        showInAppMapPicker = true
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    border = BorderStroke(1.dp, BrandSecondary.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("location_open_maps_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Map,
                                        contentDescription = null,
                                        tint = BrandSecondary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = MadadStrings.pickOnMapBtn.get(lang),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = BrandSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Search City or Area Input
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        shape = RoundedCornerShape(26.dp),
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null)
                        },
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
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("location_search_input")
                    )
                }

                // Pakistan Major Cities Filter Chips Row
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item(key = "city_all") {
                            val isSelected = selectedCityFilter.isBlank()
                            Surface(
                                onClick = {
                                    selectedCityFilter = ""
                                    draftAreaId = ""
                                },
                                shape = RoundedCornerShape(22.dp),
                                color = if (isSelected) BrandPrimary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("location_city_chip_all")
                            ) {
                                Text(
                                    text = if (lang == AppLanguage.UR) "تمام شہر" else "All Cities",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                        items(availableCities, key = { "city_$it" }) { cityKey ->
                            val isSelected = selectedCityFilter.equals(cityKey, ignoreCase = true)
                            val cityLabel = LocationHelper.cityDisplayName(cityKey, lang)
                            Surface(
                                onClick = {
                                    selectedCityFilter = cityKey
                                    val firstInCity = areas.firstOrNull {
                                        it.city.equals(cityKey, ignoreCase = true)
                                    }
                                    if (firstInCity != null && areas.firstOrNull { it.id == draftAreaId }?.city != cityKey) {
                                        draftAreaId = firstInCity.id
                                    }
                                },
                                shape = RoundedCornerShape(22.dp),
                                color = if (isSelected) BrandPrimary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("location_city_chip_${cityKey.lowercase()}")
                            ) {
                                Text(
                                    text = cityLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Popular Areas Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when {
                                widenedToAllCities -> MadadStrings.showingAllCitiesMatchesNote.get(lang)
                                selectedCityFilter.isNotBlank() ->
                                    "${LocationHelper.cityDisplayName(selectedCityFilter, lang)} • ${if (lang == AppLanguage.UR) "علاقے" else "Areas"}"
                                else -> MadadStrings.popularAreasTitle.get(lang)
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (onCreateCustomArea != null) {
                                TextButton(
                                    onClick = {
                                        addedAreaError = null
                                        showAddAreaDialog = true
                                    },
                                    modifier = Modifier.testTag("location_add_area_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Text(
                                        text = if (lang == AppLanguage.UR) "نیا علاقہ" else "Add Area",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = BrandSecondary
                                    )
                                }
                            }
                            TextButton(
                                onClick = {
                                    selectedCityFilter = ""
                                    draftAreaId = ""
                                },
                                modifier = Modifier.testTag("location_all_areas_btn")
                            ) {
                                Text(
                                    text = MadadStrings.allMardanAreas.get(lang),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (draftAreaId.isBlank()) BrandSecondary else BrandPrimary
                                )
                            }
                        }
                    }
                }

                if (filteredAreas.isEmpty()) {
                    item(key = "empty_location_search") {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = MadadStrings.noMatchingLocationsLabel.get(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                OutlinedButton(
                                    onClick = {
                                        initialMapSearchQuery = searchQuery.trim()
                                        showInAppMapPicker = true
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("location_search_on_map_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Map,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (searchQuery.isNotBlank()) {
                                            "${MadadStrings.searchOnMapActionLabel.get(lang)}: \"${searchQuery.trim()}\""
                                        } else {
                                            MadadStrings.searchOnMapActionLabel.get(lang)
                                        }
                                    )
                                }
                                if (onCreateCustomArea != null) {
                                    Button(
                                        onClick = {
                                            addedAreaError = null
                                            showAddAreaDialog = true
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("location_empty_add_area_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (lang == AppLanguage.UR) "اپنا علاقہ شامل کریں" else "Add Custom Area"
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // 3-Column Popular Area Cards
                    val rows = filteredAreas.chunked(3)
                    items(rows) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { area ->
                                val isSelected = draftAreaId == area.id
                                AreaGridCard(
                                    area = area,
                                    lang = lang,
                                    selected = isSelected,
                                    showCityTag = selectedCityFilter.isBlank() || widenedToAllCities,
                                    onClick = {
                                        draftAreaId = area.id
                                        selectedCityFilter = area.city
                                        gpsLat = 0.0
                                        gpsLng = 0.0
                                        gpsAddress = ""
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }

    if (showInAppMapPicker) {
        val cityMeta = LocationHelper.coordsForCity(selectedCityFilter.ifBlank { activeArea?.city })
        val fallbackCoords = if (draftAreaId.isNotBlank()) LocationHelper.coordsForArea(draftAreaId) else null
        val startLat = gpsLat.takeIf { it != 0.0 }
            ?: fallbackCoords?.lat
            ?: cityMeta?.centerLat
            ?: 33.6844
        val startLng = gpsLng.takeIf { it != 0.0 }
            ?: fallbackCoords?.lng
            ?: cityMeta?.centerLng
            ?: 73.0479
        val startZoom = if (gpsLat != 0.0 || fallbackCoords != null) 14 else if (cityMeta != null) 12 else 6

        InAppMapPickerDialog(
            lang = lang,
            initialLat = startLat,
            initialLng = startLng,
            initialZoom = startZoom,
            initialSearchQuery = initialMapSearchQuery,
            onDismiss = {
                initialMapSearchQuery = ""
                showInAppMapPicker = false
            },
            onConfirmLocation = { pickedAreaId, pickedCity, pickedLat, pickedLng, pickedAddress ->
                draftAreaId = pickedAreaId
                selectedCityFilter = pickedCity
                gpsLat = pickedLat
                gpsLng = pickedLng
                gpsAddress = pickedAddress
                gpsStatusNote = pickedAddress
                initialMapSearchQuery = ""
                showInAppMapPicker = false
                onSaveGpsLocation(pickedAreaId, pickedLat, pickedLng, pickedAddress)
            }
        )
    }

    if (showAddAreaDialog && onCreateCustomArea != null) {
        AddCustomAreaDialog(
            lang = lang,
            initialCity = selectedCityFilter.ifBlank { activeArea?.city.orEmpty() },
            initialAreaName = searchQuery.trim(),
            onCreateCustomArea = onCreateCustomArea,
            onCreated = { created ->
                draftAreaId = created.id
                selectedCityFilter = created.city
                searchQuery = ""
                gpsLat = 0.0
                gpsLng = 0.0
                gpsAddress = ""
                showAddAreaDialog = false
            },
            onDismiss = { showAddAreaDialog = false }
        )
    }
}

@Composable
fun AddCustomAreaDialog(
    lang: AppLanguage,
    initialCity: String = "",
    initialAreaName: String = "",
    onCreateCustomArea: suspend (city: String, nameEn: String, nameUr: String) -> Result<MardanArea>,
    onCreated: (MardanArea) -> Unit,
    onDismiss: () -> Unit
) {
    val isUrdu = lang == AppLanguage.UR
    val scope = rememberCoroutineScope()
    var cityInput by rememberSaveable { mutableStateOf(initialCity.ifBlank { "Islamabad" }) }
    var nameEnInput by rememberSaveable { mutableStateOf(initialAreaName) }
    var nameUrInput by rememberSaveable { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val quickCities = remember {
        LocationHelper.PAKISTAN_CITIES.map { it.cityKey }
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(
                text = if (isUrdu) "نیا علاقہ شامل کریں" else "Add Custom Area",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isUrdu) {
                        "اگر آپ کا شہر یا علاقہ فہرست میں نہیں ہے تو یہاں شامل کریں۔"
                    } else {
                        "If your city or neighbourhood isn't listed yet, add it here."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickCities, key = { "dlg_city_$it" }) { cityKey ->
                        val selected = cityInput.equals(cityKey, ignoreCase = true)
                        Surface(
                            onClick = { cityInput = cityKey },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) BrandPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = LocationHelper.cityDisplayName(cityKey, lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = cityInput,
                    onValueChange = {
                        cityInput = it
                        errorMsg = null
                    },
                    label = { Text(if (isUrdu) "شہر کا نام" else "City") },
                    placeholder = { Text("e.g. Islamabad, Lahore, Swabi") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_area_city_input")
                )

                OutlinedTextField(
                    value = nameEnInput,
                    onValueChange = {
                        nameEnInput = it
                        errorMsg = null
                    },
                    label = { Text(if (isUrdu) "علاقے کا نام (انگریزی)" else "Area / Sector Name") },
                    placeholder = { Text("e.g. F-10 Markaz, Gulshan Block 4") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_area_name_en_input")
                )

                OutlinedTextField(
                    value = nameUrInput,
                    onValueChange = { nameUrInput = it },
                    label = { Text(if (isUrdu) "علاقے کا نام اردو (اختیاری)" else "Urdu Name (Optional)") },
                    placeholder = { Text("ایف ٹین مرکز") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_area_name_ur_input")
                )

                if (!errorMsg.isNullOrBlank()) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                    val cleanCity = cityInput.trim()
                    val cleanEn = nameEnInput.trim()
                    if (cleanCity.length < 2) {
                        errorMsg = if (isUrdu) "شہر کا نام لکھیں" else "Please enter a valid city name."
                        return@Button
                    }
                    if (cleanEn.length < 2) {
                        errorMsg = if (isUrdu) "علاقے کا نام کم از کم 2 حروف کا ہو" else "Area name must be at least 2 characters."
                        return@Button
                    }
                    isSaving = true
                    errorMsg = null
                    scope.launch {
                        val res = onCreateCustomArea(cleanCity, cleanEn, nameUrInput.trim())
                        isSaving = false
                        res.onSuccess { created ->
                            onCreated(created)
                        }.onFailure { err ->
                            errorMsg = err.message ?: if (isUrdu) "علاقہ محفوظ نہ ہو سکا، سائن ان چیک کریں" else "Could not save area. Please make sure you're signed in."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("custom_area_save_btn")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(if (isUrdu) "شامل کریں" else "Save Area")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSaving,
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("custom_area_cancel_btn")
            ) {
                Text(if (isUrdu) "منسوخ" else "Cancel")
            }
        }
    )
}

@Composable
private fun AreaGridCard(
    area: MardanArea,
    lang: AppLanguage,
    selected: Boolean,
    showCityTag: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = areaVisualFor(area.id)
    val label = area.localizedName(lang)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        shadowElevation = if (selected) 3.dp else 1.dp,
        modifier = modifier
            .height(if (showCityTag) 118.dp else 108.dp)
            .testTag("location_area_card_${area.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(visual.second.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.first,
                        contentDescription = label,
                        tint = visual.second,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        lineHeight = 14.sp
                    ),
                    color = if (selected) BrandPrimary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (showCityTag && area.city.isNotBlank()) {
                    Text(
                        text = LocationHelper.cityDisplayName(area.city, lang),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(18.dp)
                )
            }
        }
    }
}

private fun areaVisualFor(areaId: String): Pair<ImageVector, Color> = when {
    areaId.contains("dha") || areaId.contains("bahria") || areaId.contains("gulberg") || areaId.contains("blue_area") ->
        Icons.Outlined.Apartment to BrandPrimary
    areaId.contains("bazaar") || areaId.contains("commercial") || areaId.contains("saddar") || areaId.contains("mall") || areaId.contains("tariq") || areaId.contains("pechs") ->
        Icons.Outlined.Storefront to BrandWarning
    areaId.contains("university") || areaId.contains("college") ->
        Icons.Outlined.School to Color(0xFF7C3AED)
    areaId.contains("clifton") || areaId.contains("model") || areaId.contains("par_hoti") || areaId.contains("gujar") || areaId.contains("mingora") || areaId.contains("saidu") ->
        Icons.Outlined.Park to BrandSecondary
    areaId.contains("cantt") || areaId.contains("hayatabad") || areaId.contains("town") || areaId.contains("maltoon") ->
        Icons.Outlined.LocationCity to Color(0xFF0284C7)
    else -> Icons.Outlined.LocationOn to BrandPrimary
}

@Composable
private fun PakistanCitiesMapCard(
    lang: AppLanguage,
    selectedCity: String,
    onSelectCity: (com.example.core.PakistanCityMeta) -> Unit,
    onOpenFullMap: () -> Unit
) {
    val mapCities = remember { LocationHelper.PAKISTAN_CITIES.filter { it.showPinOnMap } }
    val bgTop = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    val bgBottom = MaterialTheme.colorScheme.surface
    val landColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    val borderColor = BrandPrimary.copy(alpha = 0.65f)
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)

    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pakistan_map_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Map,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (lang == AppLanguage.UR) "پاکستان کے بڑے شہر" else "Major Cities Across Pakistan",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                TextButton(
                    onClick = onOpenFullMap,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("pakistan_map_open_gmaps_btn")
                ) {
                    Text(
                        text = MadadStrings.fullMapBtn.get(lang),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = BrandPrimary
                    )
                }
            }

            // Projected Pakistan Silhouette + All 14 City Dots + Major City Pins
            androidx.compose.foundation.layout.BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
            ) {
                val mapW = maxWidth
                val mapH = maxHeight
                val allCities = remember { LocationHelper.PAKISTAN_CITIES }
                val activeCityHaloColor = BrandPrimary.copy(alpha = 0.28f)
                val secondaryDotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                val pinDotColor = BrandPrimary

                // Coordinate projection across Pakistan bounding box (lat 23.8..36.8, lng 60.8..75.8)
                fun projX(lng: Double): Float = (((lng - 60.8) / (75.8 - 60.8)).toFloat()).coerceIn(0.05f, 0.95f)
                fun projY(lat: Double): Float = (((36.8 - lat) / (36.8 - 23.8)).toFloat()).coerceIn(0.05f, 0.95f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Subtle coordinate grid
                    for (i in 1..4) {
                        val y = h * i / 5f
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                    }
                    for (i in 1..5) {
                        val x = w * i / 6f
                        drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                    }

                    // Simplified accurate Pakistan outline (lat, lng pairs)
                    val borderCoords = listOf(
                        24.9 to 61.6, 25.4 to 66.6, 24.8 to 67.0, 23.9 to 68.2,
                        24.4 to 70.9, 27.9 to 70.5, 28.9 to 71.9, 30.8 to 73.7,
                        31.6 to 74.6, 32.5 to 74.7, 33.9 to 74.1, 35.9 to 74.4,
                        36.6 to 72.5, 35.9 to 71.3, 34.0 to 71.1, 32.9 to 69.3,
                        31.2 to 67.6, 29.8 to 66.1, 29.5 to 61.5, 27.2 to 62.6,
                        25.2 to 61.6
                    )
                    val pakPath = Path().apply {
                        borderCoords.forEachIndexed { idx, (lat, lng) ->
                            val x = projX(lng) * w
                            val y = projY(lat) * h
                            if (idx == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    drawPath(pakPath, color = landColor)
                    drawPath(pakPath, color = borderColor, style = Stroke(width = 3f, cap = StrokeCap.Round))

                    // Connecting backbone corridor (Karachi -> Hyderabad -> Multan -> Faisalabad -> Lahore -> Gujranwala -> Islamabad -> Mardan -> Peshawar)
                    val mainRoute = listOf(
                        24.86 to 67.00, 25.40 to 68.36, 30.16 to 71.52,
                        31.45 to 73.14, 31.52 to 74.36, 32.19 to 74.19,
                        33.68 to 73.05, 34.20 to 72.04, 34.02 to 71.52
                    )
                    val routePath = Path().apply {
                        mainRoute.forEachIndexed { idx, (lat, lng) ->
                            val x = projX(lng) * w
                            val y = projY(lat) * h
                            if (idx == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                    drawPath(
                        routePath,
                        color = BrandPrimary.copy(alpha = 0.42f),
                        style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                    )
                    // Western spur (Multan -> Quetta) & Northern spur (Mardan -> Swat)
                    drawLine(
                        color = BrandPrimary.copy(alpha = 0.28f),
                        start = Offset(projX(71.52) * w, projY(30.16) * h),
                        end = Offset(projX(66.97) * w, projY(30.18) * h),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = BrandPrimary.copy(alpha = 0.28f),
                        start = Offset(projX(72.04) * w, projY(34.20) * h),
                        end = Offset(projX(72.36) * w, projY(34.77) * h),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round
                    )

                    // Plot all 14 Pakistan cities at their real projected coordinates
                    allCities.forEach { cityMeta ->
                        val cx = projX(cityMeta.centerLng) * w
                        val cy = projY(cityMeta.centerLat) * h
                        val isCitySelected = selectedCity.equals(cityMeta.cityKey, ignoreCase = true)
                        if (isCitySelected) {
                            drawCircle(color = activeCityHaloColor, radius = 16f, center = Offset(cx, cy))
                            drawCircle(color = Color.White, radius = 8f, center = Offset(cx, cy))
                            drawCircle(color = pinDotColor, radius = 5.5f, center = Offset(cx, cy))
                        } else if (cityMeta.showPinOnMap) {
                            drawCircle(color = Color.White, radius = 6.5f, center = Offset(cx, cy))
                            drawCircle(color = pinDotColor, radius = 4f, center = Offset(cx, cy))
                        } else {
                            drawCircle(color = Color.White.copy(alpha = 0.9f), radius = 4.5f, center = Offset(cx, cy))
                            drawCircle(color = secondaryDotColor, radius = 3f, center = Offset(cx, cy))
                        }
                    }
                }

                // Interactive Major City Pins positioned with zero-overlap offsets around their true dots
                mapCities.forEach { cityMeta ->
                    val isSelected = selectedCity.equals(cityMeta.cityKey, ignoreCase = true) ||
                        (selectedCity.equals("Rawalpindi", ignoreCase = true) && cityMeta.cityKey == "Islamabad")
                    val xDp = mapW * projX(cityMeta.centerLng)
                    val yDp = mapH * projY(cityMeta.centerLat)

                    val (offsetX, offsetY, maxReserveW) = when (cityMeta.cityKey) {
                        "Peshawar" -> Triple(-74.dp, -24.dp, 78.dp)
                        "Islamabad" -> Triple(-32.dp, 8.dp, 82.dp)
                        "Lahore" -> Triple(-56.dp, 8.dp, 68.dp)
                        "Multan" -> Triple(-66.dp, -12.dp, 68.dp)
                        "Quetta" -> Triple(-68.dp, -12.dp, 66.dp)
                        "Karachi" -> Triple(-70.dp, -14.dp, 70.dp)
                        "Hyderabad" -> Triple(10.dp, -16.dp, 84.dp)
                        else -> Triple(-32.dp, -12.dp, 76.dp)
                    }

                    val startPadding = (xDp + offsetX).coerceIn(4.dp, (mapW - maxReserveW).coerceAtLeast(4.dp))
                    val topPadding = (yDp + offsetY).coerceIn(4.dp, (mapH - 28.dp).coerceAtLeast(4.dp))

                    Surface(
                        onClick = { onSelectCity(cityMeta) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) BrandPrimary else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, if (isSelected) Color.White else BrandPrimary.copy(alpha = 0.45f)),
                        shadowElevation = if (isSelected) 4.dp else 1.dp,
                        modifier = Modifier
                            .padding(start = startPadding, top = topPadding)
                            .testTag("map_pin_${cityMeta.cityKey.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 7.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else BrandPrimary)
                            )
                            Text(
                                text = if (lang == AppLanguage.UR) cityMeta.nameUr else cityMeta.nameEn,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (lang == AppLanguage.UR)
                    "اسلام آباد، راولپنڈی، لاہور، کراچی، پشاور، مردان، فیصل آباد، ملتان، کوئٹہ اور دیگر بڑے شہر دستیاب ہیں"
                else
                    "Tap any city pin or chip: Islamabad, Pindi, Lahore, Karachi, Peshawar, Mardan, Multan, Quetta & more",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun NotificationsCenterScreen(
    lang: AppLanguage,
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenRelatedBooking: (bookingId: String) -> Unit = {},
    onPushPermissionGranted: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var selectedFilter by rememberSaveable { mutableStateOf("ALL") }
    var hasNotifPermission by remember {
        mutableStateOf(MadadNotificationManager.hasNotificationPermission(context))
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || MadadNotificationManager.hasNotificationPermission(context)
        if (hasNotifPermission) {
            MadadNotificationManager.createNotificationChannels(context)
            onPushPermissionGranted()
        }
    }

    val filtered = remember(notifications, selectedFilter) {
        when (selectedFilter) {
            "BOOKINGS" -> notifications.filter {
                it.type.startsWith("BOOKING") || it.type.startsWith("NEW_MESSAGE") || it.type == "DIRECT_CHAT_MESSAGE" || it.type.startsWith("WITHDRAWAL")
            }
            "OFFERS" -> notifications.filter {
                !it.type.startsWith("BOOKING") && !it.type.startsWith("NEW_MESSAGE") && it.type != "DIRECT_CHAT_MESSAGE"
            }
            else -> notifications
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
                        onClick = onBack,
                        testTag = "notifications_back_btn"
                    )
                    Text(
                        text = MadadStrings.notificationsTitle.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = onClearAll,
                        enabled = notifications.isNotEmpty(),
                        modifier = Modifier.testTag("notifications_clear_all_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = if (notifications.isNotEmpty()) BrandPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = MadadStrings.clearAllBtn.get(lang),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (notifications.isNotEmpty()) BrandPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = BrandPrimary.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = MadadStrings.enablePushAlertsTitle.get(lang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = MadadStrings.enablePushAlertsSubtitle.get(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                    modifier = Modifier.testTag("notifications_enable_push_btn")
                                ) {
                                    Text(
                                        text = MadadStrings.enablePushAlertsBtn.get(lang),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = BrandSecondary.copy(alpha = 0.10f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = BrandSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = MadadStrings.pushAlertsActiveChip.get(lang),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = BrandSecondary
                                )
                            }
                        }
                    }
                }

                item {
                    val chips = listOf(
                        "ALL" to MadadStrings.notifFilterAll.get(lang),
                        "BOOKINGS" to MadadStrings.notifFilterBookings.get(lang),
                        "OFFERS" to MadadStrings.notifFilterOffers.get(lang)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(chips, key = { it.first }) { (key, label) ->
                            val selected = selectedFilter == key
                            Surface(
                                onClick = { selectedFilter = key },
                                shape = RoundedCornerShape(22.dp),
                                color = if (selected) BrandPrimary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                ),
                                shadowElevation = if (selected) 2.dp else 0.dp,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("notif_filter_${key.lowercase()}")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                items(filtered, key = { it.id }) { notif ->
                    NotificationRichCard(
                        notif = notif,
                        onClick = {
                            if (!notif.readFlag) onMarkRead(notif.id)
                            val rel = notif.relatedId
                            if (!rel.isNullOrBlank() && (notif.type.startsWith("BOOKING") || notif.type == "NEW_MESSAGE" || notif.type == "DIRECT_CHAT_MESSAGE")) {
                                onOpenRelatedBooking(rel)
                            }
                        }
                    )
                }

                // Caught-up footer matching Image 5 Panel 3
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(BrandPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = MadadStrings.notificationsCaughtUpTitle.get(lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = MadadStrings.notificationsCaughtUpSubtitle.get(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationRichCard(
    notif: AppNotification,
    onClick: () -> Unit
) {
    val (icon, tint) = when {
        notif.type.contains("COMPLETED") -> Icons.Rounded.CheckCircle to BrandSecondary
        notif.type.contains("ACCEPTED") || notif.type.contains("CONFIRMED") -> Icons.Rounded.CheckCircle to BrandPrimary
        notif.type.contains("IN_PROGRESS") -> Icons.Rounded.DirectionsCar to BrandPrimaryBright
        notif.type.contains("MESSAGE") -> Icons.Outlined.ChatBubbleOutline to BrandPrimary
        notif.type.contains("OFFER") -> Icons.Outlined.LocalOffer to BrandWarning
        else -> Icons.Outlined.Campaign to BrandPrimary
    }

    val unreadContainerColor = BrandPrimary.copy(alpha = 0.08f).compositeOver(MaterialTheme.colorScheme.surface)

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notif.readFlag) MaterialTheme.colorScheme.surface else unreadContainerColor
        ),
        border = BorderStroke(
            1.dp,
            if (notif.readFlag) MaterialTheme.colorScheme.outline.copy(alpha = 0.25f) else BrandPrimary.copy(alpha = 0.35f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (notif.readFlag) 0.5.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notification_card_${notif.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notif.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (notif.readFlag) FontWeight.Bold else FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = MadadStrings.formatPktTimeOnly(notif.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = notif.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            if (!notif.readFlag) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(BrandPrimary)
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
