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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.NotificationsActive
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
    onBack: () -> Unit,
    onConfirmLocation: (areaId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var draftAreaId by rememberSaveable { mutableStateOf(selectedAreaId) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var gpsBusy by remember { mutableStateOf(false) }
    var gpsStatusNote by remember { mutableStateOf<String?>(null) }
    var gpsLat by rememberSaveable { mutableDoubleStateOf(lastGpsLat) }
    var gpsLng by rememberSaveable { mutableDoubleStateOf(lastGpsLng) }
    var gpsAddress by rememberSaveable { mutableStateOf(lastGpsAddress) }

    fun triggerRealGpsFetch() {
        gpsBusy = true
        gpsStatusNote = MadadStrings.gpsDetectingLabel.get(lang)
        scope.launch {
            val res = LocationHelper.fetchCurrentMardanLocation(context)
            gpsBusy = false
            res.onSuccess { match ->
                draftAreaId = match.areaId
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

    val filteredAreas = remember(areas, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) areas
        else areas.filter {
            it.nameEn.lowercase().contains(q) || it.nameUr.lowercase().contains(q)
        }
    }

    val activeArea = areas.firstOrNull { it.id == draftAreaId }
    val activeLabel = activeArea?.let {
        "${if (lang == AppLanguage.UR) it.nameUr else it.nameEn}, ${MadadStrings.defaultCityMardan.get(lang)}"
    } ?: MadadStrings.allMardanAreas.get(lang)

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
                        modifier = Modifier.size(44.dp)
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
                        MardanMapHeroGraphic(modifier = Modifier.size(width = 220.dp, height = 120.dp))
                        Spacer(modifier = Modifier.height(6.dp))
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
                                    modifier = Modifier
                                        .weight(1f)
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
                                        LocationHelper.openAreaOrCoordsInMaps(
                                            context = context,
                                            areaId = draftAreaId.ifBlank { "city_bazaar" },
                                            lat = gpsLat.takeIf { it != 0.0 },
                                            lng = gpsLng.takeIf { it != 0.0 },
                                            label = activeLabel
                                        )
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.testTag("location_open_maps_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Map,
                                        contentDescription = null,
                                        tint = BrandSecondary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = MadadStrings.openInMapsBtn.get(lang),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // "or" divider
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        Text(
                            text = MadadStrings.orDividerLabel.get(lang).lowercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    }
                }

                // Search Area Input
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

                // Popular Areas Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = MadadStrings.popularAreasTitle.get(lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(
                            onClick = { draftAreaId = "" },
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

                // 3-Column Popular Area Cards (chunked cleanly for LazyColumn)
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
                                onClick = { draftAreaId = area.id },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun AreaGridCard(
    area: MardanArea,
    lang: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = areaVisualFor(area.id)
    val label = if (lang == AppLanguage.UR) area.nameUr else area.nameEn

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) BrandPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        shadowElevation = if (selected) 3.dp else 1.dp,
        modifier = modifier
            .height(108.dp)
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
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(visual.second.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.first,
                        contentDescription = label,
                        tint = visual.second,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 12.sp,
                        lineHeight = 14.sp
                    ),
                    color = if (selected) BrandPrimary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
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

private fun areaVisualFor(areaId: String): Pair<ImageVector, Color> = when (areaId) {
    "sheikh_maltoon" -> Icons.Outlined.LocationCity to BrandPrimary
    "par_hoti" -> Icons.Outlined.Park to BrandSecondary
    "city_bazaar" -> Icons.Outlined.Storefront to BrandWarning
    "baghdada" -> Icons.Outlined.Apartment to Color(0xFF0284C7)
    "gujar_garhi" -> Icons.Outlined.Park to Color(0xFF0D9488)
    "college_chowk" -> Icons.Outlined.School to Color(0xFF7C3AED)
    else -> Icons.Outlined.LocationOn to BrandPrimary
}

@Composable
private fun MardanMapHeroGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft ground oval shadow
        drawOval(
            brush = Brush.horizontalGradient(listOf(HomeBannerStart, HomeBannerEnd, HomeBannerStart)),
            topLeft = Offset(w * 0.08f, h * 0.62f),
            size = Size(w * 0.84f, h * 0.32f)
        )

        // Folded 3-panel map
        val leftPanel = Path().apply {
            moveTo(w * 0.16f, h * 0.72f)
            lineTo(w * 0.38f, h * 0.62f)
            lineTo(w * 0.38f, h * 0.86f)
            lineTo(w * 0.16f, h * 0.88f)
            close()
        }
        val midPanel = Path().apply {
            moveTo(w * 0.38f, h * 0.62f)
            lineTo(w * 0.62f, h * 0.70f)
            lineTo(w * 0.62f, h * 0.90f)
            lineTo(w * 0.38f, h * 0.86f)
            close()
        }
        val rightPanel = Path().apply {
            moveTo(w * 0.62f, h * 0.70f)
            lineTo(w * 0.84f, h * 0.60f)
            lineTo(w * 0.84f, h * 0.84f)
            lineTo(w * 0.62f, h * 0.90f)
            close()
        }
        drawPath(leftPanel, color = Color(0xFFE0ECFF))
        drawPath(midPanel, color = Color(0xFFCDE2FF))
        drawPath(rightPanel, color = Color(0xFFE8F1FF))

        // Road line across map
        val roadPath = Path().apply {
            moveTo(w * 0.20f, h * 0.80f)
            quadraticTo(w * 0.50f, h * 0.72f, w * 0.80f, h * 0.74f)
        }
        drawPath(
            path = roadPath,
            color = Color.White,
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )

        // Two small decorative trees
        drawCircle(color = BrandSecondary, radius = w * 0.045f, center = Offset(w * 0.17f, h * 0.60f))
        drawCircle(color = BrandSecondary.copy(alpha = 0.85f), radius = w * 0.04f, center = Offset(w * 0.83f, h * 0.57f))

        // Blue 3D-like pin
        val pinCenter = Offset(w * 0.50f, h * 0.34f)
        val pinPath = Path().apply {
            moveTo(pinCenter.x, h * 0.72f)
            quadraticTo(w * 0.37f, h * 0.49f, pinCenter.x - w * 0.11f, pinCenter.y)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(
                    left = pinCenter.x - w * 0.11f,
                    top = pinCenter.y - w * 0.11f,
                    right = pinCenter.x + w * 0.11f,
                    bottom = pinCenter.y + w * 0.11f
                ),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            quadraticTo(w * 0.63f, h * 0.49f, pinCenter.x, h * 0.72f)
            close()
        }
        drawPath(
            path = pinPath,
            brush = Brush.verticalGradient(listOf(BrandPrimaryBright, BrandPrimary))
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.048f,
            center = pinCenter
        )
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
                it.type.startsWith("BOOKING") || it.type.startsWith("NEW_MESSAGE") || it.type.startsWith("WITHDRAWAL")
            }
            "OFFERS" -> notifications.filter {
                !it.type.startsWith("BOOKING") && !it.type.startsWith("NEW_MESSAGE")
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
                            if (!rel.isNullOrBlank() && (notif.type.startsWith("BOOKING") || notif.type == "NEW_MESSAGE")) {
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

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notif.readFlag) MaterialTheme.colorScheme.surface else BrandPrimary.copy(alpha = 0.06f)
        ),
        border = BorderStroke(
            1.dp,
            if (notif.readFlag) MaterialTheme.colorScheme.outline.copy(alpha = 0.25f) else BrandPrimary.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (notif.readFlag) 1.dp else 2.dp),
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
