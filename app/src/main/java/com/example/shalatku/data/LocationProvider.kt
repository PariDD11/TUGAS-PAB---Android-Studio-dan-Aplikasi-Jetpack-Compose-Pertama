package com.example.shalatku.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

// Stage 4: one-shot device location. Returns null when the permission is not granted
// or no location is available. The ViewModel then falls back to a fixed city.
class LocationProvider(private val context: Context) {

    @SuppressLint("MissingPermission") // permission is checked in hasPermission()
    suspend fun getLastLocation(): Pair<Double, Double>? {
        if (!hasPermission()) return null
        val client = LocationServices.getFusedLocationProviderClient(context)
        // Ask for a fresh fix first (lastLocation can be stale or null on a fresh emulator),
        // but never wait longer than 5 s for it: then use the last known location instead
        val tokenSource = CancellationTokenSource()
        val fresh = withTimeoutOrNull(5_000L) {
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
                .awaitOrNull()
        }
        if (fresh == null) tokenSource.cancel() // stop the pending location request
        val location = fresh ?: withTimeoutOrNull(2_000L) { client.lastLocation.awaitOrNull() }
        return location?.let { it.latitude to it.longitude }
    }

    private fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private suspend fun Task<Location?>.awaitOrNull(): Location? =
        suspendCancellableCoroutine { cont ->
            addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
            addOnFailureListener { if (cont.isActive) cont.resume(null) }
        }
}
