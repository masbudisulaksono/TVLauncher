package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

data class CityPreset(
    val name: String,
    val latitude: Double,
    val longitude: Double
)

data class ResolvedLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val sourceLabel: String
)

object LocationResolver {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    val presetCities: List<CityPreset> = listOf(
        CityPreset("Jakarta", -6.2088, 106.8456),
        CityPreset("Bandung", -6.9175, 107.6191),
        CityPreset("Surabaya", -7.2575, 112.7521),
        CityPreset("Yogyakarta", -7.7956, 110.3695),
        CityPreset("Semarang", -6.9667, 110.4167),
        CityPreset("Medan", 3.5952, 98.6722),
        CityPreset("Makassar", -5.1477, 119.4327),
        CityPreset("Palembang", -2.9761, 104.7754),
        CityPreset("Denpasar", -8.6705, 115.2126),
        CityPreset("Balikpapan", -1.2379, 116.8529),
        CityPreset("Banda Aceh", 5.5483, 95.3238),
        CityPreset("Padang", -0.9471, 100.4172),
        CityPreset("Pekanbaru", 0.5071, 101.4478),
        CityPreset("Pontianak", -0.0263, 109.3425),
        CityPreset("Banjarmasin", -3.3186, 114.5944),
        CityPreset("Manado", 1.4748, 124.8421),
        CityPreset("Malang", -7.9666, 112.6326),
        CityPreset("Solo (Surakarta)", -7.5755, 110.8243),
        CityPreset("Kuala Lumpur", 3.1390, 101.6869),
        CityPreset("Singapura", 1.3521, 103.8198),
        CityPreset("Makkah", 21.4225, 39.8262),
        CityPreset("Madinah", 24.4672, 39.6111),
        CityPreset("Tokyo", 35.6762, 139.6503),
        CityPreset("London", 51.5072, -0.1276)
    )

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    suspend fun detectAutomatically(context: Context): ResolvedLocation? {
        // 1. Try Android LocationManager if permission is granted
        if (hasLocationPermission(context)) {
            val deviceLocation = getDeviceLocation(context)
            if (deviceLocation != null) {
                val city = reverseGeocodeCity(
                    context,
                    deviceLocation.latitude,
                    deviceLocation.longitude
                ) ?: "Lokasi Perangkat"
                return ResolvedLocation(
                    latitude = deviceLocation.latitude,
                    longitude = deviceLocation.longitude,
                    cityName = city,
                    sourceLabel = "GPS/Jaringan Perangkat"
                )
            }
        }

        // 2. Fallback to HTTPS IP Geolocation (essential for Android TV / Set Top Boxes without GPS)
        val ipLocation = fetchIpGeolocation()
        if (ipLocation != null) {
            return ipLocation
        }

        return null
    }

    @SuppressLint("MissingPermission")
    private suspend fun getDeviceLocation(context: Context): Location? =
        withContext(Dispatchers.Main) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@withContext null

            val providers = listOf(
                LocationManager.NETWORK_PROVIDER,
                LocationManager.GPS_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )

            var bestLast: Location? = null
            for (provider in providers) {
                runCatching {
                    if (lm.isProviderEnabled(provider)) {
                        val loc = lm.getLastKnownLocation(provider)
                        if (loc != null && (bestLast == null || loc.time > bestLast!!.time)) {
                            bestLast = loc
                        }
                    }
                }
            }
            if (bestLast != null) return@withContext bestLast

            // Request a quick fresh update from network/GPS provider
            val activeProvider = providers.firstOrNull { p ->
                runCatching { lm.isProviderEnabled(p) }.getOrDefault(false)
            } ?: return@withContext null

            withTimeoutOrNull(4500L) {
                suspendCancellableCoroutine { cont ->
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            lm.removeUpdates(this)
                            if (cont.isActive) cont.resume(location)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                        override fun onProviderEnabled(provider: String) {}
                        override fun onProviderDisabled(provider: String) {}
                    }
                    try {
                        lm.requestLocationUpdates(
                            activeProvider,
                            0L,
                            0f,
                            listener,
                            Looper.getMainLooper()
                        )
                        cont.invokeOnCancellation {
                            runCatching { lm.removeUpdates(listener) }
                        }
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeCity(
        context: Context,
        lat: Double,
        lon: Double
    ): String? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        runCatching {
            val geocoder = Geocoder(context, Locale("id", "ID"))
            val results = geocoder.getFromLocation(lat, lon, 1)
            val addr = results?.firstOrNull()
            addr?.subAdminArea ?: addr?.locality ?: addr?.adminArea ?: addr?.countryName
        }.getOrNull()
    }

    private suspend fun fetchIpGeolocation(): ResolvedLocation? = withContext(Dispatchers.IO) {
        // Primary: ipwho.is (HTTPS, no key required)
        runCatching {
            val req = Request.Builder().url("https://ipwho.is/").build()
            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    val json = JSONObject(body)
                    if (json.optBoolean("success", false)) {
                        val lat = json.optDouble("latitude", Double.NaN)
                        val lon = json.optDouble("longitude", Double.NaN)
                        val city = json.optString("city").ifBlank { json.optString("region") }
                        if (!lat.isNaN() && !lon.isNaN() && city.isNotBlank()) {
                            return@withContext ResolvedLocation(
                                latitude = lat,
                                longitude = lon,
                                cityName = city,
                                sourceLabel = "Deteksi Otomatis IP"
                            )
                        }
                    }
                }
            }
        }

        // Secondary: ipapi.co (HTTPS fallback)
        runCatching {
            val req = Request.Builder().url("https://ipapi.co/json/").build()
            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val lat = json.optDouble("latitude", Double.NaN)
                    val lon = json.optDouble("longitude", Double.NaN)
                    val city = json.optString("city").ifBlank { json.optString("region") }
                    if (!lat.isNaN() && !lon.isNaN() && city.isNotBlank()) {
                        return@withContext ResolvedLocation(
                            latitude = lat,
                            longitude = lon,
                            cityName = city,
                            sourceLabel = "Deteksi Otomatis IP"
                        )
                    }
                }
            }
        }

        null
    }
}
