package com.smile.beggary.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

/**
 * 🛰️ Official Geotagging Utility
 * Ensures every survey is locked to a physical location per BRD requirements.
 * Hardened for high-reliability GPS locks in real-world field conditions.
 */
class LocationHelper(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    fun getCurrentLocation(onLocationResult: (Location?) -> Unit) {
        val cancellationTokenSource = CancellationTokenSource()
        
        Log.d("LocationHelper", "Starting High-Accuracy GPS Lock Request...")

        // 🛡️ High-Trust Fresh Lock
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).addOnSuccessListener { location: Location? ->
            if (location != null) {
                Log.d("LocationHelper", "Fresh Geotag Lock successful at: ${location.latitude}, ${location.longitude}")
                onLocationResult(location)
            } else {
                // 🔄 Fallback to Last Known if Fresh Lock hangs (happens on some mobiles)
                fusedLocationClient.lastLocation.addOnSuccessListener { last: Location? ->
                    Log.d("LocationHelper", "Falling back to Last Known Location: ${last != null}")
                    onLocationResult(last)
                }
            }
        }.addOnFailureListener {
            Log.e("LocationHelper", "Hardware GPS Failure", it)
            // 🔄 Final attempt fallback
            fusedLocationClient.lastLocation.addOnSuccessListener { last: Location? ->
                if (last != null) {
                    onLocationResult(last)
                } else {
                    onLocationResult(null)
                }
            }.addOnFailureListener { 
                onLocationResult(null)
            }
        }
    }
}
