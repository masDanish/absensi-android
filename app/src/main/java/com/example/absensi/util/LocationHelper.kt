package com.example.absensi.util

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

object LocationHelper {
    @SuppressLint("MissingPermission")
    fun ambilLokasi(
        context: Context,
        onResult: (Double, Double) -> Unit,
        onError: (String) -> Unit
    ) {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { loc ->
            if (loc != null) onResult(loc.latitude, loc.longitude)
            else onError("Lokasi tidak ditemukan, pastikan GPS aktif")
        }.addOnFailureListener {
            onError(it.message ?: "Gagal mengambil lokasi")
        }
    }
}
