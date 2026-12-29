package com.example.ui.home

import android.Manifest
import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.AppLanguage
import com.example.core.GpsLocationMatch
import com.example.core.LocationHelper
import com.example.core.MadadStrings
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPrimaryBright
import com.example.ui.theme.BrandSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sinh
import kotlin.math.tan

private const val TILE_PX = 256.0
private const val MIN_ZOOM = 5
private const val MAX_ZOOM = 18
private const val PAK_MIN_LAT = 23.6
private const val PAK_MAX_LAT = 37.1
private const val PAK_MIN_LNG = 60.8
private const val PAK_MAX_LNG = 76.2

private object OsmTileCache {
    private val memory = object : LruCache<String, ImageBitmap>(84) {}

    fun getMemory(key: String): ImageBitmap? = synchronized(memory) { memory.get(key) }

    suspend fun loadTile(context: Context, z: Int, x: Int, y: Int): ImageBitmap? {
        val key = "${z}_${x}_${y}"
        getMemory(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            val cacheDir = File(context.cacheDir, "osm_tiles")
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val cacheFile = File(cacheDir, "$key.png")

            // Try local disk cache first
            if (cacheFile.exists() && cacheFile.length() > 100L) {
                val bmp = runCatching {
                    BitmapFactory.decodeFile(cacheFile.absolutePath)?.asImageBitmap()
                }.getOrNull()
                if (bmp != null) {
                    synchronized(memory) { memory.put(key, bmp) }
                    return@withContext bmp
                }
            }

            // Fetch real OpenStreetMap raster tile
            runCatching {
                val url = URL("https://tile.openstreetmap.org/$z/$x/$y.png")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4500
                    readTimeout = 6000
                    setRequestProperty("User-Agent", "TrustService-Pakistan-App/1.0 (https://trustservice.pk)")
                }
                try {
                    if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                        val bytes = conn.inputStream.use { it.readBytes() }
                        if (bytes.size > 100) {
                            runCatching { cacheFile.writeBytes(bytes) }
                            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                            if (bmp != null) {
                                synchronized(memory) { memory.put(key, bmp) }
                                return@withContext bmp
                            }
                        }
                    }
                    null
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
        }
    }
}

private fun lngToWorldX(lng: Double, zoom: Int): Double {
    val scale = TILE_PX * 2.0.pow(zoom.toDouble())
    return (lng + 180.0) / 360.0 * scale
}

private fun latToWorldY(lat: Double, zoom: Int): Double {
    val clamped = lat.coerceIn(-85.0511, 85.0511)
    val rad = Math.toRadians(clamped)
    val scale = TILE_PX * 2.0.pow(zoom.toDouble())
    return (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0 * scale
}

private fun worldXToLng(worldX: Double, zoom: Int): Double {
    val scale = TILE_PX * 2.0.pow(zoom.toDouble())
    return worldX / scale * 360.0 - 180.0
}

private fun worldYToLat(worldY: Double, zoom: Int): Double {
    val scale = TILE_PX * 2.0.pow(zoom.toDouble())
    val n = PI - 2.0 * PI * worldY / scale
    return Math.toDegrees(atan(sinh(n)))
}

@Composable
fun InAppMapPickerDialog(
    lang: AppLanguage,
    initialLat: Double,
    initialLng: Double,
    initialZoom: Int = 13,
    initialSearchQuery: String = "",
    onDismiss: () -> Unit,
    onConfirmLocation: (
        areaId: String,
        city: String,
        lat: Double,
        lng: Double,
        resolvedAddress: String
    ) -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    var centerLat by remember { mutableDoubleStateOf(initialLat.coerceIn(PAK_MIN_LAT, PAK_MAX_LAT)) }
    var centerLng by remember { mutableDoubleStateOf(initialLng.coerceIn(PAK_MIN_LNG, PAK_MAX_LNG)) }
    var zoom by remember { mutableIntStateOf(initialZoom.coerceIn(MIN_ZOOM, MAX_ZOOM)) }
    var pinchAccumulator by remember { mutableFloatStateOf(1f) }
    var viewportPx by remember { mutableStateOf(IntSize.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    var resolvedAddress by remember { mutableStateOf("") }
    var isGeocoding by remember { mutableStateOf(false) }
    var gpsBusy by remember { mutableStateOf(false) }
    var gpsError by remember { mutableStateOf<String?>(null) }

    var mapSearchQuery by remember(initialSearchQuery) { mutableStateOf(initialSearchQuery) }
    var searchResults by remember { mutableStateOf<List<GpsLocationMatch>>(emptyList()) }
    var isSearchingLocation by remember { mutableStateOf(false) }
    var showSearchSuggestions by remember(initialSearchQuery) { mutableStateOf(initialSearchQuery.isNotBlank()) }

    val loadedTiles = remember { mutableStateMapOf<String, ImageBitmap>() }
    val requestedTileKeys = remember { mutableSetOf<String>() }

    val nearestMatch = remember(centerLat, centerLng) {
        LocationHelper.findNearestPakistanArea(centerLat, centerLng)
    }

    fun jumpToSearchMatch(match: GpsLocationMatch) {
        centerLat = match.latitude.coerceIn(PAK_MIN_LAT, PAK_MAX_LAT)
        centerLng = match.longitude.coerceIn(PAK_MIN_LNG, PAK_MAX_LNG)
        zoom = 14
        resolvedAddress = match.resolvedAddress
        showSearchSuggestions = false
        keyboardController?.hide()
    }

    LaunchedEffect(mapSearchQuery, showSearchSuggestions) {
        val clean = mapSearchQuery.trim()
        if (!showSearchSuggestions || clean.length < 2) {
            searchResults = emptyList()
            isSearchingLocation = false
            return@LaunchedEffect
        }
        isSearchingLocation = true
        delay(320)
        searchResults = LocationHelper.forwardGeocodePakistan(context, clean)
        isSearchingLocation = false
    }

    // Debounced real reverse-geocoding for the exact pin coordinates inside the app
    LaunchedEffect(centerLat, centerLng) {
        isGeocoding = true
        gpsError = null
        delay(450)
        val geocoded = LocationHelper.reverseGeocodeAddress(context, centerLat, centerLng)
        resolvedAddress = geocoded?.takeIf { it.isNotBlank() }
            ?: run {
                val (nearest, _) = LocationHelper.findNearestPakistanArea(centerLat, centerLng)
                val areaLabel = if (lang == AppLanguage.UR) nearest.nameUr else nearest.nameEn
                val cityLabel = LocationHelper.cityDisplayName(nearest.city, lang)
                "$areaLabel, $cityLabel"
            }
        isGeocoding = false
    }

    fun triggerGpsJump() {
        gpsBusy = true
        gpsError = null
        scope.launch {
            val res = LocationHelper.fetchCurrentMardanLocation(context)
            gpsBusy = false
            res.onSuccess { match ->
                centerLat = match.latitude.coerceIn(PAK_MIN_LAT, PAK_MAX_LAT)
                centerLng = match.longitude.coerceIn(PAK_MIN_LNG, PAK_MAX_LNG)
                zoom = 15
                resolvedAddress = match.resolvedAddress
            }.onFailure { err ->
                gpsError = err.message ?: MadadStrings.gpsPermissionDeniedNote.get(lang)
            }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            triggerGpsJump()
        } else {
            gpsError = MadadStrings.gpsPermissionDeniedNote.get(lang)
        }
    }

    fun onMyLocationClick() {
        if (LocationHelper.hasLocationPermission(context)) {
            triggerGpsJump()
        } else {
            permLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Load visible OpenStreetMap tiles whenever center or zoom changes
    LaunchedEffect(centerLat, centerLng, zoom, viewportPx) {
        if (viewportPx.width <= 0 || viewportPx.height <= 0) return@LaunchedEffect
        val maxIndex = (1 shl zoom) - 1
        val cwx = lngToWorldX(centerLng, zoom)
        val cwy = latToWorldY(centerLat, zoom)
        val minTx = floor((cwx - viewportPx.width / 2.0) / TILE_PX).toInt().coerceIn(0, maxIndex)
        val maxTx = floor((cwx + viewportPx.width / 2.0) / TILE_PX).toInt().coerceIn(0, maxIndex)
        val minTy = floor((cwy - viewportPx.height / 2.0) / TILE_PX).toInt().coerceIn(0, maxIndex)
        val maxTy = floor((cwy + viewportPx.height / 2.0) / TILE_PX).toInt().coerceIn(0, maxIndex)

        for (tx in minTx..maxTx) {
            for (ty in minTy..maxTy) {
                val key = "${zoom}_${tx}_${ty}"
                if (loadedTiles.containsKey(key) || !requestedTileKeys.add(key)) continue
                val cached = OsmTileCache.getMemory(key)
                if (cached != null) {
                    loadedTiles[key] = cached
                } else {
                    launch {
                        val bmp = OsmTileCache.loadTile(context, zoom, tx, ty)
                        if (bmp != null) {
                            loadedTiles[key] = bmp
                        } else {
                            requestedTileKeys.remove(key)
                        }
                    }
                }
            }
        }
    }

    val pinLiftDp by animateDpAsState(targetValue = if (isDragging) 14.dp else 0.dp, label = "pin_lift")
    val mapBgColor = MaterialTheme.colorScheme.surfaceVariant
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(mapBgColor)
                .testTag("in_app_map_picker_dialog")
        ) {
            // Interactive Slippy Map Canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .onSizeChanged { viewportPx = it }
                    .pointerInput(zoom) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            isDragging = true
                            val curWx = lngToWorldX(centerLng, zoom) - pan.x.toDouble()
                            val curWy = latToWorldY(centerLat, zoom) - pan.y.toDouble()
                            centerLng = worldXToLng(curWx, zoom).coerceIn(PAK_MIN_LNG, PAK_MAX_LNG)
                            centerLat = worldYToLat(curWy, zoom).coerceIn(PAK_MIN_LAT, PAK_MAX_LAT)

                            pinchAccumulator *= gestureZoom
                            if (pinchAccumulator > 1.32f && zoom < MAX_ZOOM) {
                                zoom += 1
                                pinchAccumulator = 1f
                            } else if (pinchAccumulator < 0.76f && zoom > MIN_ZOOM) {
                                zoom -= 1
                                pinchAccumulator = 1f
                            }
                            isDragging = false
                        }
                    }
                    .pointerInput(zoom, viewportPx) {
                        detectTapGestures { tapOffset ->
                            if (viewportPx.width <= 0 || viewportPx.height <= 0) return@detectTapGestures
                            val dx = tapOffset.x - viewportPx.width / 2f
                            val dy = tapOffset.y - viewportPx.height / 2f
                            val targetWx = lngToWorldX(centerLng, zoom) + dx.toDouble()
                            val targetWy = latToWorldY(centerLat, zoom) + dy.toDouble()
                            centerLng = worldXToLng(targetWx, zoom).coerceIn(PAK_MIN_LNG, PAK_MAX_LNG)
                            centerLat = worldYToLat(targetWy, zoom).coerceIn(PAK_MIN_LAT, PAK_MAX_LAT)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val cwx = lngToWorldX(centerLng, zoom)
                    val cwy = latToWorldY(centerLat, zoom)

                    // Subtle offline/loading grid underneath tiles
                    val step = 64f
                    var gx = 0f
                    while (gx < w) {
                        drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                        gx += step
                    }
                    var gy = 0f
                    while (gy < h) {
                        drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                        gy += step
                    }

                    // Draw loaded OpenStreetMap tiles
                    val maxIndex = (1 shl zoom) - 1
                    val minTx = floor((cwx - w / 2.0) / TILE_PX).toInt().coerceIn(0, maxIndex)
                    val maxTx = floor((cwx + w / 2.0) / TILE_PX).toInt().coerceIn(0, maxIndex)
                    val minTy = floor((cwy - h / 2.0) / TILE_PX).toInt().coerceIn(0, maxIndex)
                    val maxTy = floor((cwy + h / 2.0) / TILE_PX).toInt().coerceIn(0, maxIndex)

                    for (tx in minTx..maxTx) {
                        for (ty in minTy..maxTy) {
                            val key = "${zoom}_${tx}_${ty}"
                            val bmp = loadedTiles[key] ?: continue
                            val drawX = (tx * TILE_PX - (cwx - w / 2.0)).roundToInt()
                            val drawY = (ty * TILE_PX - (cwy - h / 2.0)).roundToInt()
                            drawImage(
                                image = bmp,
                                dstOffset = IntOffset(drawX, drawY),
                                dstSize = IntSize(TILE_PX.roundToInt() + 1, TILE_PX.roundToInt() + 1)
                            )
                        }
                    }

                    // Draw nearby Pakistan city markers as subtle guides
                    LocationHelper.PAKISTAN_CITIES.forEach { city ->
                        val px = (lngToWorldX(city.centerLng, zoom) - (cwx - w / 2.0)).toFloat()
                        val py = (latToWorldY(city.centerLat, zoom) - (cwy - h / 2.0)).toFloat()
                        if (px in -20f..(w + 20f) && py in -20f..(h + 20f)) {
                            drawCircle(color = Color.White, radius = 8f, center = Offset(px, py))
                            drawCircle(color = BrandPrimary, radius = 5f, center = Offset(px, py))
                        }
                    }
                }

                // Fixed center crosshair pin (Uber/Careem/InDrive style)
                Box(
                    modifier = Modifier.align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = 2.dp)
                            .size(width = 14.dp, height = 6.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.28f))
                    )
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier
                            .offset(y = (-22).dp - pinLiftDp)
                            .size(48.dp)
                    )
                }

                // OpenStreetMap attribution pill (required by license)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp, bottom = 228.dp)
                ) {
                    Text(
                        text = "© OpenStreetMap",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Top Header Bar + Quick City Jump Chips
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shadowElevation = 5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = Color.Transparent,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("in_app_map_back_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = MadadStrings.backContentDesc.get(lang),
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = MadadStrings.mapPickerTitle.get(lang),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = MadadStrings.mapPickerHint.get(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Live Search City / Sector / Area in Pakistan
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = mapSearchQuery,
                            onValueChange = {
                                mapSearchQuery = it
                                showSearchSuggestions = it.trim().length >= 2
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(22.dp),
                            leadingIcon = {
                                Icon(Icons.Outlined.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (isSearchingLocation) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else if (mapSearchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            mapSearchQuery = ""
                                            searchResults = emptyList()
                                            showSearchSuggestions = false
                                        }
                                    ) {
                                        Icon(Icons.Outlined.Close, contentDescription = MadadStrings.clearSearchDesc.get(lang))
                                    }
                                }
                            },
                            placeholder = {
                                Text(
                                    text = MadadStrings.mapSearchPlaceholder.get(lang),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    val first = searchResults.firstOrNull()
                                    if (first != null) {
                                        jumpToSearchMatch(first)
                                    } else if (mapSearchQuery.trim().length >= 2) {
                                        scope.launch {
                                            isSearchingLocation = true
                                            val matches = LocationHelper.forwardGeocodePakistan(context, mapSearchQuery)
                                            isSearchingLocation = false
                                            searchResults = matches
                                            matches.firstOrNull()?.let { jumpToSearchMatch(it) }
                                        }
                                    }
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedBorderColor = BrandPrimary,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("map_picker_search_input")
                        )

                        if (showSearchSuggestions && (searchResults.isNotEmpty() || (!isSearchingLocation && mapSearchQuery.trim().length >= 2))) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            if (searchResults.isEmpty()) {
                                Text(
                                    text = MadadStrings.noMatchingLocationsLabel.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 176.dp)
                                ) {
                                    items(searchResults, key = { "${it.areaId}_${it.resolvedAddress}" }) { match ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .clickable { jumpToSearchMatch(match) }
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.LocationOn,
                                                contentDescription = null,
                                                tint = BrandPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = match.resolvedAddress,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val nearestSubtitle = if (lang == AppLanguage.UR) {
                                                    "${match.areaNameUr} • ${LocationHelper.cityDisplayName(match.city, lang)}"
                                                } else {
                                                    "${match.areaNameEn} • ${LocationHelper.cityDisplayName(match.city, lang)}"
                                                }
                                                Text(
                                                    text = nearestSubtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(LocationHelper.PAKISTAN_CITIES, key = { it.cityKey }) { city ->
                        val isNear = nearestMatch.first.city.equals(city.cityKey, ignoreCase = true)
                        Surface(
                            onClick = {
                                centerLat = city.centerLat
                                centerLng = city.centerLng
                                zoom = 12
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = if (isNear) BrandPrimary else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(
                                1.dp,
                                if (isNear) Color.White else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("map_picker_city_${city.cityKey.lowercase()}")
                        ) {
                            Text(
                                text = if (lang == AppLanguage.UR) city.nameUr else city.nameEn,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isNear) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Floating Zoom (+ / -) and Live GPS Controls
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 228.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { if (zoom < MAX_ZOOM) zoom += 1 },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("in_app_map_zoom_in_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Zoom in",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    onClick = { if (zoom > MIN_ZOOM) zoom -= 1 },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("in_app_map_zoom_out_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Remove,
                            contentDescription = "Zoom out",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    onClick = { if (!gpsBusy) onMyLocationClick() },
                    shape = CircleShape,
                    color = BrandPrimary,
                    shadowElevation = 5.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("in_app_map_gps_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (gpsBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = MadadStrings.detectGpsAreaBtn.get(lang),
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Bottom Address Confirmation Sheet
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BrandPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isGeocoding) {
                                CircularProgressIndicator(
                                    color = BrandPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            val nearest = nearestMatch.first
                            val nearestTitle = if (lang == AppLanguage.UR) {
                                "${nearest.nameUr}، ${LocationHelper.cityDisplayName(nearest.city, lang)}"
                            } else {
                                "${nearest.nameEn}, ${LocationHelper.cityDisplayName(nearest.city, lang)}"
                            }
                            Text(
                                text = nearestTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isGeocoding && resolvedAddress.isBlank()) {
                                    MadadStrings.locatingAddressLabel.get(lang)
                                } else {
                                    resolvedAddress.ifBlank { nearestTitle }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = String.format(Locale.US, "%.5f, %.5f", centerLat, centerLng),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!gpsError.isNullOrBlank()) {
                        Text(
                            text = gpsError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            maxLines = 2
                        )
                    }

                    Button(
                        onClick = {
                            val nearest = nearestMatch.first
                            val finalAddress = resolvedAddress.ifBlank {
                                "${nearest.nameEn}, ${nearest.city} (${String.format(Locale.US, "%.4f", centerLat)}, ${String.format(Locale.US, "%.4f", centerLng)})"
                            }
                            onConfirmLocation(
                                nearest.areaId,
                                nearest.city,
                                centerLat,
                                centerLng,
                                finalAddress
                            )
                        },
                        shape = RoundedCornerShape(28.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("in_app_map_confirm_btn")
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
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = MadadStrings.confirmThisLocationBtn.get(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
