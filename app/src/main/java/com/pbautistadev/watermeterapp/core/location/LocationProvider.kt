package com.pbautistadev.watermeterapp.core.location

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class LocationProvider(
    private val context: Context
) {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Pair<String, String> {
        val fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(context)

        return suspendCancellableCoroutine { continuation ->
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->
                    if (location != null) {
                        continuation.resume(
                            Pair(
                                location.latitude.toString(),
                                location.longitude.toString()
                            )
                        )
                    } else {
                        continuation.resume(Pair("0.0", "0.0"))
                    }
                }
                .addOnFailureListener {
                    continuation.resume(Pair("0.0", "0.0"))
                }
        }
    }
}