package com.example.core

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.data.model.MardanArea
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class PakistanCityMeta(
    val cityKey: String,
    val nameEn: String,
    val nameUr: String,
    val provinceEn: String,
    val centerLat: Double,
    val centerLng: Double,
    val defaultAreaId: String,
    val showPinOnMap: Boolean = true
)

data class MardanAreaCoords(
    val areaId: String,
    val nameEn: String,
    val nameUr: String,
    val lat: Double,
    val lng: Double,
    val city: String = "Mardan"
)

data class GpsLocationMatch(
    val areaId: String,
    val areaNameEn: String,
    val areaNameUr: String,
    val city: String,
    val distanceKm: Double,
    val latitude: Double,
    val longitude: Double,
    val resolvedAddress: String
)

object LocationHelper {
    val PAKISTAN_CITIES = listOf(
        PakistanCityMeta("Islamabad", "Islamabad", "اسلام آباد", "ICT", 33.6844, 73.0479, "isb_blue_area", true),
        PakistanCityMeta("Rawalpindi", "Rawalpindi", "راولپنڈی", "Punjab", 33.5651, 73.0169, "rwp_saddar", false),
        PakistanCityMeta("Lahore", "Lahore", "لاہور", "Punjab", 31.5204, 74.3587, "lhr_gulberg", true),
        PakistanCityMeta("Karachi", "Karachi", "کراچی", "Sindh", 24.8607, 67.0011, "khi_clifton", true),
        PakistanCityMeta("Peshawar", "Peshawar", "پشاور", "KPK", 34.0151, 71.5249, "psh_hayatabad", true),
        PakistanCityMeta("Mardan", "Mardan", "مردان", "KPK", 34.1986, 72.0404, "city_bazaar", false),
        PakistanCityMeta("Faisalabad", "Faisalabad", "فیصل آباد", "Punjab", 31.4504, 73.1350, "fsd_d_ground", false),
        PakistanCityMeta("Multan", "Multan", "ملتان", "Punjab", 30.1575, 71.5249, "mux_cantt", true),
        PakistanCityMeta("Quetta", "Quetta", "کوئٹہ", "Balochistan", 30.1798, 66.9750, "uet_jinnah_town", true),
        PakistanCityMeta("Hyderabad", "Hyderabad", "حیدرآباد", "Sindh", 25.3960, 68.3578, "hyd_latifabad", true),
        PakistanCityMeta("Abbottabad", "Abbottabad", "ایبٹ آباد", "KPK", 34.1688, 73.2215, "abt_supply", false),
        PakistanCityMeta("Gujranwala", "Gujranwala", "گوجرانوالہ", "Punjab", 32.1877, 74.1945, "guj_model_town", false),
        PakistanCityMeta("Sialkot", "Sialkot", "سیالکوٹ", "Punjab", 32.4945, 74.5229, "skt_cantt", false),
        PakistanCityMeta("Swat", "Swat", "سوات", "KPK", 34.7717, 72.3602, "swt_mingora", false)
    )

    val PAKISTAN_AREA_COORDS = listOf(
        // Islamabad
        MardanAreaCoords("isb_blue_area", "Blue Area", "بلیو ایریا", 33.7104, 73.0551, "Islamabad"),
        MardanAreaCoords("isb_f6_f7", "F-6 / F-7 Markaz", "ایف 6 / ایف 7 مرکز", 33.7294, 73.0680, "Islamabad"),
        MardanAreaCoords("isb_g9_g10", "G-9 / G-10 Markaz", "جی 9 / جی 10 مرکز", 33.6889, 73.0156, "Islamabad"),
        MardanAreaCoords("isb_dha", "DHA Islamabad", "ڈی ایچ اے اسلام آباد", 33.5361, 73.1534, "Islamabad"),
        MardanAreaCoords("isb_bahria", "Bahria Town", "بحریہ ٹاؤن", 33.5225, 73.0951, "Islamabad"),

        // Rawalpindi (Pindi)
        MardanAreaCoords("rwp_saddar", "Saddar", "صدر", 33.5973, 73.0479, "Rawalpindi"),
        MardanAreaCoords("rwp_satellite", "Satellite Town", "سیٹلائٹ ٹاؤن", 33.6362, 73.0715, "Rawalpindi"),
        MardanAreaCoords("rwp_commercial", "Commercial Market", "کمرشل مارکیٹ", 33.6416, 73.0695, "Rawalpindi"),
        MardanAreaCoords("rwp_chaklala", "Chaklala Scheme 3", "چکلالہ اسکیم 3", 33.5931, 73.0965, "Rawalpindi"),
        MardanAreaCoords("rwp_adiala", "Adiala Road", "اڈیالہ روڈ", 33.5416, 73.0355, "Rawalpindi"),

        // Lahore
        MardanAreaCoords("lhr_gulberg", "Gulberg", "گلبرگ", 31.5122, 74.3516, "Lahore"),
        MardanAreaCoords("lhr_dha", "DHA Lahore", "ڈی ایچ اے لاہور", 31.4715, 74.4079, "Lahore"),
        MardanAreaCoords("lhr_model_town", "Model Town", "ماڈل ٹاؤن", 31.4826, 74.3248, "Lahore"),
        MardanAreaCoords("lhr_johar_town", "Johar Town", "جوہر ٹاؤن", 31.4697, 74.2728, "Lahore"),
        MardanAreaCoords("lhr_mall_road", "Mall Road / Anarkali", "مال روڈ / انارکلی", 31.5680, 74.3106, "Lahore"),

        // Karachi
        MardanAreaCoords("khi_clifton", "Clifton / DHA", "کلفٹن / ڈی ایچ اے", 24.8138, 67.0300, "Karachi"),
        MardanAreaCoords("khi_gulshan", "Gulshan-e-Iqbal", "گلشنِ اقبال", 24.9180, 67.0971, "Karachi"),
        MardanAreaCoords("khi_nazimabad", "North Nazimabad", "نارتھ ناظم آباد", 24.9372, 67.0422, "Karachi"),
        MardanAreaCoords("khi_pechs", "PECHS / Tariq Road", "پی ای سی ایچ ایس / طارق روڈ", 24.8719, 67.0604, "Karachi"),
        MardanAreaCoords("khi_saddar", "Saddar", "صدر", 24.8607, 67.0290, "Karachi"),

        // Peshawar
        MardanAreaCoords("psh_hayatabad", "Hayatabad", "حیات آباد", 33.9977, 71.4342, "Peshawar"),
        MardanAreaCoords("psh_university_town", "University Town", "یونیورسٹی ٹاؤن", 34.0005, 71.4959, "Peshawar"),
        MardanAreaCoords("psh_saddar", "Saddar", "صدر", 34.0080, 71.5414, "Peshawar"),
        MardanAreaCoords("psh_warsak", "Warsak Road", "ورسک روڈ", 34.0410, 71.5310, "Peshawar"),
        MardanAreaCoords("psh_ring_road", "Ring Road / GT Road", "رنگ روڈ / جی ٹی روڈ", 33.9885, 71.5855, "Peshawar"),

        // Mardan (original IDs preserved for Firestore compatibility)
        MardanAreaCoords("sheikh_maltoon", "Sheikh Maltoon Town", "شیخ ملتون ٹاؤن", 34.1806, 72.0195, "Mardan"),
        MardanAreaCoords("par_hoti", "Par Hoti", "پار ہوتی", 34.2055, 72.0545, "Mardan"),
        MardanAreaCoords("city_bazaar", "City Bazaar", "سٹی بازار", 34.1986, 72.0404, "Mardan"),
        MardanAreaCoords("baghdada", "Baghdada", "بغدادہ", 34.2122, 72.0258, "Mardan"),
        MardanAreaCoords("gujar_garhi", "Gujar Garhi", "گجر گڑھی", 34.2335, 72.0110, "Mardan"),
        MardanAreaCoords("college_chowk", "College Chowk / Bank Road", "کالج چوک / بینک روڈ", 34.1950, 72.0470, "Mardan"),
        MardanAreaCoords("takht_bhai_road", "Takht Bhai Road", "تخت بھائی روڈ", 34.2280, 71.9950, "Mardan"),

        // Faisalabad
        MardanAreaCoords("fsd_d_ground", "D Ground / Peoples Colony", "ڈی گراؤنڈ / پیپلز کالونی", 31.4106, 73.1128, "Faisalabad"),
        MardanAreaCoords("fsd_kohinoor", "Kohinoor City", "کوہِ نور سٹی", 31.4136, 73.1180, "Faisalabad"),
        MardanAreaCoords("fsd_clock_tower", "Clock Tower / Bazaar", "گھنٹہ گھر / بازار", 31.4187, 73.0791, "Faisalabad"),
        MardanAreaCoords("fsd_madina", "Madina Town", "مدینہ ٹاؤن", 31.4258, 73.1200, "Faisalabad"),

        // Multan
        MardanAreaCoords("mux_cantt", "Multan Cantt", "ملتان کینٹ", 30.1968, 71.4424, "Multan"),
        MardanAreaCoords("mux_gulgasht", "Gulgasht Colony", "گلگشت کالونی", 30.2248, 71.4718, "Multan"),
        MardanAreaCoords("mux_bosan", "Bosan Road", "بوسن روڈ", 30.2512, 71.4912, "Multan"),
        MardanAreaCoords("mux_hussain_agahi", "Hussain Agahi", "حسین آگاہی", 30.1978, 71.4697, "Multan"),

        // Quetta
        MardanAreaCoords("uet_jinnah_town", "Jinnah Town", "جناح ٹاؤن", 30.1930, 66.9825, "Quetta"),
        MardanAreaCoords("uet_satellite", "Satellite Town", "سیٹلائٹ ٹاؤن", 30.1650, 66.9960, "Quetta"),
        MardanAreaCoords("uet_zarghoon", "Zarghoon Road", "زرغون روڈ", 30.1830, 67.0120, "Quetta"),

        // Hyderabad
        MardanAreaCoords("hyd_latifabad", "Latifabad", "لطیف آباد", 25.3665, 68.3489, "Hyderabad"),
        MardanAreaCoords("hyd_qasimabad", "Qasimabad", "قاسم آباد", 25.4008, 68.3327, "Hyderabad"),
        MardanAreaCoords("hyd_saddar", "Saddar", "صدر", 25.3924, 68.3737, "Hyderabad"),

        // Abbottabad
        MardanAreaCoords("abt_supply", "Supply Bazaar", "سپلائی بازار", 34.1688, 73.2215, "Abbottabad"),
        MardanAreaCoords("abt_mandian", "Mandian", "مانڈیاں", 34.1979, 73.2377, "Abbottabad"),
        MardanAreaCoords("abt_jinnahabad", "Jinnahabad", "جناح آباد", 34.1852, 73.2292, "Abbottabad"),

        // Gujranwala
        MardanAreaCoords("guj_model_town", "Model Town", "ماڈل ٹاؤن", 32.1617, 74.1883, "Gujranwala"),
        MardanAreaCoords("guj_satellite", "Satellite Town", "سیٹلائٹ ٹاؤن", 32.1748, 74.1782, "Gujranwala"),
        MardanAreaCoords("guj_cantt", "Gujranwala Cantt", "گوجرانوالہ کینٹ", 32.2266, 74.1604, "Gujranwala"),

        // Sialkot
        MardanAreaCoords("skt_cantt", "Sialkot Cantt", "سیالکوٹ کینٹ", 32.5177, 74.5441, "Sialkot"),
        MardanAreaCoords("skt_kashmir", "Kashmir Road", "کشمیر روڈ", 32.4958, 74.5133, "Sialkot"),
        MardanAreaCoords("skt_saddar", "Saddar Bazaar", "صدر بازار", 32.5131, 74.5477, "Sialkot"),

        // Swat
        MardanAreaCoords("swt_mingora", "Mingora City", "مینگورہ سٹی", 34.7717, 72.3602, "Swat"),
        MardanAreaCoords("swt_saidu", "Saidu Sharif", "سیدو شریف", 34.7495, 72.3578, "Swat")
    )

    // Backwards-compatible alias for existing callers
    val MARDAN_COORDS: List<MardanAreaCoords> get() = PAKISTAN_AREA_COORDS

    fun cityDisplayName(cityKey: String, lang: AppLanguage): String {
        val meta = PAKISTAN_CITIES.firstOrNull { it.cityKey.equals(cityKey, ignoreCase = true) }
        if (meta == null) return cityKey
        return if (lang == AppLanguage.UR) meta.nameUr else meta.nameEn
    }

    fun coordsForArea(areaId: String?): MardanAreaCoords {
        return PAKISTAN_AREA_COORDS.firstOrNull { it.areaId == areaId }
            ?: PAKISTAN_AREA_COORDS.first() // Islamabad Blue Area default
    }

    fun coordsForCity(cityName: String?): PakistanCityMeta? {
        if (cityName.isNullOrBlank()) return null
        return PAKISTAN_CITIES.firstOrNull {
            it.cityKey.equals(cityName, ignoreCase = true) ||
                it.nameEn.equals(cityName, ignoreCase = true) ||
                it.nameUr == cityName
        }
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun findNearestPakistanArea(lat: Double, lng: Double): Pair<MardanAreaCoords, Double> {
        var best = PAKISTAN_AREA_COORDS.first()
        var bestDist = haversineKm(lat, lng, best.lat, best.lng)
        for (candidate in PAKISTAN_AREA_COORDS.drop(1)) {
            val d = haversineKm(lat, lng, candidate.lat, candidate.lng)
            if (d < bestDist) {
                best = candidate
                bestDist = d
            }
        }
        return best to bestDist
    }

    fun findNearestMardanArea(lat: Double, lng: Double): Pair<MardanAreaCoords, Double> =
        findNearestPakistanArea(lat, lng)

    fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2.0)
        return 2.0 * r * asin(sqrt(a))
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentMardanLocation(context: Context): Result<GpsLocationMatch> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("Location permission is not granted."))
        }
        val client = LocationServices.getFusedLocationProviderClient(context)
        val location = suspendCancellableCoroutine<android.location.Location?> { cont ->
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { current ->
                    if (current != null) {
                        if (cont.isActive) cont.resume(current)
                    } else {
                        client.lastLocation
                            .addOnSuccessListener { last -> if (cont.isActive) cont.resume(last) }
                            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    client.lastLocation
                        .addOnSuccessListener { last -> if (cont.isActive) cont.resume(last) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                }
        } ?: return Result.failure(IllegalStateException("GPS signal unavailable. Enable Location Services and retry."))

        val lat = location.latitude
        val lng = location.longitude
        val (nearest, distKm) = findNearestPakistanArea(lat, lng)
        val resolvedAddress = reverseGeocodeAddress(context, lat, lng)
            ?: "${nearest.nameEn}, ${nearest.city} (${String.format(Locale.US, "%.4f", lat)}, ${String.format(Locale.US, "%.4f", lng)})"

        return Result.success(
            GpsLocationMatch(
                areaId = nearest.areaId,
                areaNameEn = nearest.nameEn,
                areaNameUr = nearest.nameUr,
                city = nearest.city,
                distanceKm = distKm,
                latitude = lat,
                longitude = lng,
                resolvedAddress = resolvedAddress
            )
        )
    }

    suspend fun reverseGeocodeAddress(
        context: Context,
        lat: Double,
        lng: Double
    ): String? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        runCatching {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lng, 1) { list ->
                        if (cont.isActive) cont.resume(list)
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lng, 1).orEmpty()
            }
            val first = addresses.firstOrNull() ?: return@runCatching null
            listOfNotNull(
                first.subLocality?.takeIf { it.isNotBlank() },
                first.thoroughfare?.takeIf { it.isNotBlank() },
                first.locality?.takeIf { it.isNotBlank() },
                first.adminArea?.takeIf { it.isNotBlank() }
            ).distinct().joinToString(", ").ifBlank { first.getAddressLine(0) }
        }.getOrNull()
    }

    fun normalizeLocationQuery(rawQuery: String): String {
        val raw = rawQuery.trim().lowercase()
        return when (raw) {
            "pindi" -> "rawalpindi"
            "isb" -> "islamabad"
            "lhr" -> "lahore"
            "khi" -> "karachi"
            "psh", "pesh" -> "peshawar"
            "fsd" -> "faisalabad"
            "mux" -> "multan"
            "hyd" -> "hyderabad"
            "abt", "abbott" -> "abbottabad"
            "guj" -> "gujranwala"
            "skt" -> "sialkot"
            "swt" -> "swat"
            "qta", "uet" -> "quetta"
            "mrd" -> "mardan"
            else -> raw
        }
    }

    fun areaMatchesQuery(
        areaId: String,
        nameEn: String,
        nameUr: String,
        city: String,
        rawQuery: String
    ): Boolean {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return true
        val norm = normalizeLocationQuery(trimmed)
        val cityUr = cityDisplayName(city, AppLanguage.UR)
        val haystack = listOf(areaId, nameEn, nameUr, city, cityUr)
            .joinToString(" ")
            .lowercase()
        if (haystack.contains(norm) || haystack.contains(trimmed.lowercase())) return true
        val tokens = trimmed.lowercase().split(" ", ",", "•")
            .map { normalizeLocationQuery(it) }
            .filter { it.isNotBlank() }
        return tokens.isNotEmpty() && tokens.all { token -> haystack.contains(token) }
    }

    fun areaMatchesQuery(area: MardanArea, rawQuery: String): Boolean =
        areaMatchesQuery(
            areaId = area.id,
            nameEn = area.resolvedNameEn(),
            nameUr = area.nameUr,
            city = area.city,
            rawQuery = rawQuery
        )

    suspend fun forwardGeocodePakistan(
        context: Context,
        rawQuery: String
    ): List<GpsLocationMatch> = withContext(Dispatchers.IO) {
        val clean = rawQuery.trim()
        if (clean.length < 2) return@withContext emptyList()
        val norm = normalizeLocationQuery(clean)

        val localMatches = PAKISTAN_AREA_COORDS
            .filter {
                areaMatchesQuery(
                    areaId = it.areaId,
                    nameEn = it.nameEn,
                    nameUr = it.nameUr,
                    city = it.city,
                    rawQuery = clean
                )
            }
            .take(5)
            .map { area ->
                GpsLocationMatch(
                    areaId = area.areaId,
                    areaNameEn = area.nameEn,
                    areaNameUr = area.nameUr,
                    city = area.city,
                    distanceKm = 0.0,
                    latitude = area.lat,
                    longitude = area.lng,
                    resolvedAddress = "${area.nameEn}, ${area.city}"
                )
            }

        val cityMatches = PAKISTAN_CITIES
            .filter {
                it.cityKey.lowercase().contains(norm) ||
                    it.nameEn.lowercase().contains(norm) ||
                    it.nameUr.contains(clean)
            }
            .take(3)
            .mapNotNull { city ->
                val defaultArea = coordsForArea(city.defaultAreaId)
                if (localMatches.any { it.city.equals(city.cityKey, ignoreCase = true) && it.areaId == defaultArea.areaId }) {
                    null
                } else {
                    GpsLocationMatch(
                        areaId = defaultArea.areaId,
                        areaNameEn = city.nameEn,
                        areaNameUr = city.nameUr,
                        city = city.cityKey,
                        distanceKm = 0.0,
                        latitude = city.centerLat,
                        longitude = city.centerLng,
                        resolvedAddress = "${city.nameEn}, ${city.provinceEn}, Pakistan"
                    )
                }
            }

        val geocoderMatches = if (Geocoder.isPresent()) {
            runCatching {
                val geocoder = Geocoder(context, Locale.getDefault())
                val queryWithCountry = if (clean.contains("pakistan", ignoreCase = true)) clean else "$clean, Pakistan"
                val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocationName(queryWithCountry, 5) { list ->
                            if (cont.isActive) cont.resume(list)
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocationName(queryWithCountry, 5).orEmpty()
                }
                addresses.mapNotNull { addr ->
                    val lat = addr.latitude
                    val lng = addr.longitude
                    if (lat !in 23.6..37.1 || lng !in 60.8..76.2) return@mapNotNull null
                    val (nearest, distKm) = findNearestPakistanArea(lat, lng)
                    val label = listOfNotNull(
                        addr.featureName?.takeIf { it.isNotBlank() && !it.equals("Pakistan", true) },
                        addr.subLocality?.takeIf { it.isNotBlank() },
                        addr.locality?.takeIf { it.isNotBlank() },
                        addr.adminArea?.takeIf { it.isNotBlank() }
                    ).distinct().joinToString(", ").ifBlank {
                        addr.getAddressLine(0) ?: "${nearest.nameEn}, ${nearest.city}"
                    }
                    GpsLocationMatch(
                        areaId = nearest.areaId,
                        areaNameEn = nearest.nameEn,
                        areaNameUr = nearest.nameUr,
                        city = nearest.city,
                        distanceKm = distKm,
                        latitude = lat,
                        longitude = lng,
                        resolvedAddress = label
                    )
                }
            }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        (cityMatches + localMatches + geocoderMatches)
            .distinctBy { it.resolvedAddress.lowercase() }
            .take(6)
    }

    fun openAreaOrCoordsInMaps(
        context: Context,
        areaId: String?,
        lat: Double? = null,
        lng: Double? = null,
        label: String? = null
    ) {
        val fallback = coordsForArea(areaId)
        val targetLat = lat?.takeIf { it != 0.0 } ?: fallback.lat
        val targetLng = lng?.takeIf { it != 0.0 } ?: fallback.lng
        val displayLabel = label?.takeIf { it.isNotBlank() }
            ?: "${fallback.nameEn}, ${fallback.city}, Pakistan"
        val geoUri = Uri.parse(
            "geo:$targetLat,$targetLng?q=$targetLat,$targetLng(${Uri.encode(displayLabel)})"
        )
        val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)
        val launchedGeo = runCatching { context.startActivity(geoIntent) }.isSuccess
        if (!launchedGeo) {
            val webUri = Uri.parse("https://maps.google.com/?q=$targetLat,$targetLng")
            val webOk = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }.isSuccess
            if (!webOk) {
                Toast.makeText(context, displayLabel, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun openPakistanOverviewInMaps(context: Context) {
        val geoUri = Uri.parse("geo:30.3753,69.3451?z=5&q=Pakistan")
        val launchedGeo = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, geoUri)) }.isSuccess
        if (!launchedGeo) {
            val webUri = Uri.parse("https://maps.google.com/?ll=30.3753,69.3451&z=5")
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
        }
    }
}
