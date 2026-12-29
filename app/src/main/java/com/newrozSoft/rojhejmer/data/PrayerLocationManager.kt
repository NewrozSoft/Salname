package com.newrozSoft.rojhejmer.data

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
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

data class UserLocationResult(
    val latitude: Double,
    val longitude: Double,
    val cityName: String
)

class PrayerLocationManager(private val context: Context) {

    private val dbHelper = PrayerTimesDatabaseHelper.getInstance(context)
    private val locationManager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    private val mainHandler = Handler(Looper.getMainLooper())

    fun hasLocationPermission(): Boolean {
        val finePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return finePermission || coarsePermission
    }

    fun isGpsEnabled(): Boolean {
        return locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
                locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
    }

    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation(onResult: (UserLocationResult?) -> Unit) {
        val lm = locationManager
        if (!hasLocationPermission() || lm == null) {
            onResult(null)
            return
        }

        // All blocking work (last-known lookup, Geocoder lookup, SQLite fallback) runs off the
        // main thread so app startup and UI interaction are never blocked by GPS resolution.
        backgroundExecutor.execute {
            var lastLocation: Location? = null
            try {
                if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    lastLocation = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                }
                if (lastLocation == null && lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    lastLocation = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                }

                if (lastLocation != null) {
                    val lat = lastLocation.latitude
                    val lng = lastLocation.longitude
                    val city = resolveCityName(lat, lng)
                    postResult(onResult, UserLocationResult(lat, lng, city))
                    return@execute
                }

                val provider = when {
                    lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                    lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                    else -> null
                }

                if (provider == null) {
                    postResult(onResult, null)
                    return@execute
                }

                // Listener registration needs a Looper, so register it on the main thread.
                mainHandler.post {
                    var handled = false
                    val singleListener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            if (handled) return
                            handled = true
                            try {
                                lm.removeUpdates(this)
                            } catch (_: Exception) {}
                            val lat = location.latitude
                            val lng = location.longitude
                            backgroundExecutor.execute {
                                val city = resolveCityName(lat, lng)
                                postResult(onResult, UserLocationResult(lat, lng, city))
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                        override fun onProviderEnabled(provider: String) {}
                        override fun onProviderDisabled(provider: String) {}
                    }

                    // Give up if no fix arrives, so the UI does not wait forever.
                    val timeout = Runnable {
                        if (!handled) {
                            handled = true
                            try {
                                lm.removeUpdates(singleListener)
                            } catch (_: Exception) {}
                            onResult(null)
                        }
                    }
                    mainHandler.postDelayed(timeout, 20_000L)

                    try {
                        lm.requestLocationUpdates(
                            provider,
                            0L,
                            0f,
                            singleListener,
                            Looper.getMainLooper()
                        )
                    } catch (_: Exception) {
                        handled = true
                        mainHandler.removeCallbacks(timeout)
                        postResult(onResult, null)
                    }
                }
            } catch (_: Exception) {
                postResult(onResult, null)
            }
        }
    }

    private fun postResult(onResult: (UserLocationResult?) -> Unit, result: UserLocationResult?) {
        mainHandler.post { onResult(result) }
    }

    @Suppress("UNUSED_PARAMETER")
    fun resolveCityName(lat: Double, lng: Double, lang: AppLanguage = AppLanguage.SORANI): String {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                val city = address.locality ?: address.subAdminArea ?: address.adminArea ?: address.countryName
                if (!city.isNullOrBlank() && !city.contains("°")) {
                    return city
                }
            }
        } catch (_: Exception) {}

        // Fallback: Resolve nearest city name from offline SQLite database
        val nearestCity = dbHelper.getNearestCityName(lat, lng)
        if (!nearestCity.isNullOrBlank()) {
            return nearestCity
        }

        return String.format(Locale.US, "%.2f, %.2f", lat, lng)
    }

    companion object {
        private val backgroundExecutor: ExecutorService =
            Executors.newSingleThreadExecutor { runnable ->
                Thread(runnable, "PrayerLocationWorker").apply { isDaemon = true }
            }
    }
}
