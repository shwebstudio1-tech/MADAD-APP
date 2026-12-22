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

data class MardanAreaCoords(
    val areaId: String,
    val nameEn: String,
    val nameUr: String,
    val lat: Double,
    val lng: Double
)

data class GpsLocationMatch(
    val areaId: String,
    val areaNameEn: String,
    val areaNameUr: String,
    val distanceKm: Double,
    val latitude: Double,
    val longitude: Double,
    val resolvedAddress: String
)

object LocationHelper {
    val MARDAN_COORDS = listOf(
        MardanAreaCoords("sheikh_maltoon", "Sheikh Maltoon Town", "شیخ ملتون ٹاؤن", 34.1806, 72.0195),
        MardanAreaCoords("par_hoti", "Par Hoti", "پار ہوتی", 34.2055, 72.0545),
        MardanAreaCoords("city_bazaar", "City Center / Bazaar", "سٹی سینٹر / بازار", 34.1986, 72.0404),
        MardanAreaCoords("baghdada", "Baghdada", "بغدادہ", 34.2122, 72.0258),
        MardanAreaCoords("gujar_garhi", "Gujar Garhi", "گوجر گڑھی", 34.2335, 72.0110),
        MardanAreaCoords("college_chowk", "College Chowk", "کالج چوک", 34.1950, 72.0470),
        MardanAreaCoords("takht_bhai_road", "Takht Bhai Road", "تخت بھائی روڈ", 34.2280, 71.9950)
    )

    fun coordsForArea(areaId: String?): MardanAreaCoords {
        return MARDAN_COORDS.firstOrNull { it.areaId == areaId }
            ?: MARDAN_COORDS[2] // City Center / Bazaar fallback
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

    fun findNearestMardanArea(lat: Double, lng: Double): Pair<MardanAreaCoords, Double> {
        var best = MARDAN_COORDS.first()
        var bestDist = haversineKm(lat, lng, best.lat, best.lng)
        for (candidate in MARDAN_COORDS.drop(1)) {
            val d = haversineKm(lat, lng, candidate.lat, candidate.lng)
            if (d < bestDist) {
                best = candidate
                bestDist = d
            }
        }
        return best to bestDist
    }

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
        val (nearest, distKm) = findNearestMardanArea(lat, lng)
        val resolvedAddress = reverseGeocodeAddress(context, lat, lng)
            ?: "${nearest.nameEn}, Mardan (${String.format(Locale.US, "%.4f", lat)}, ${String.format(Locale.US, "%.4f", lng)})"

        return Result.success(
            GpsLocationMatch(
                areaId = nearest.areaId,
                areaNameEn = nearest.nameEn,
                areaNameUr = nearest.nameUr,
                distanceKm = distKm,
                latitude = lat,
                longitude = lng,
                resolvedAddress = resolvedAddress
            )
        )
    }

    private suspend fun reverseGeocodeAddress(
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
        val displayLabel = label?.takeIf { it.isNotBlank() } ?: "${fallback.nameEn}, Mardan"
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
}
