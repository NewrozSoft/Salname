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
import androidx.core.content.ContextCompat
import java.util.Locale

data class UserLocationResult(
    val latitude: Double,
    val longitude: Double,
    val cityName: String
)

class PrayerLocationManager(private val context: Context) {

    private val dbHelper = PrayerTimesDatabaseHelper.getInstance(context)
    private val locationManager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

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
        if (!hasLocationPermission() || locationManager == null) {
            onResult(null)
            return
        }

        var lastLocation: Location? = null
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            }
            if (lastLocation == null && locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                lastLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            }

            if (lastLocation != null) {
                val city = resolveCityName(lastLocation.latitude, lastLocation.longitude)
                onResult(UserLocationResult(lastLocation.latitude, lastLocation.longitude, city))
                return
            }

            // Single location update fallback listener
            val singleListener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    val city = resolveCityName(location.latitude, location.longitude)
                    onResult(UserLocationResult(location.latitude, location.longitude, city))
                    try {
                        locationManager.removeUpdates(this)
                    } catch (_: Exception) {}
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                override fun onProviderEnabled(provider: String) {}
                override fun onProviderDisabled(provider: String) {}
            }

            val provider = when {
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                else -> null
            }

            if (provider != null) {
                try {
                    locationManager.requestLocationUpdates(provider, 0L, 0f, singleListener)
                } catch (_: Exception) {
                    onResult(null)
                }
            } else {
                onResult(null)
            }
        } catch (_: Exception) {
            onResult(null)
        }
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
}
