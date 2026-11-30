package com.example.navigationlab.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import kotlinx.coroutines.tasks.await

class DefaultLocationRepository(
    private val context: Context,
    private val client: FusedLocationProviderClient
) : LocationRepository {
    override suspend fun getCurrentLocation(): Result<DeviceLocation> {
        return try {
            val finePermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            val coarsePermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!finePermission && !coarsePermission) {
                return Result.failure(
                    SecurityException("Izin lokasi belum diberikan.")
                )
            }

            val priority = if (finePermission) {
                Priority.PRIORITY_HIGH_ACCURACY
            } else {
                Priority.PRIORITY_BALANCED_POWER_ACCURACY
            }

            val location = client.getCurrentLocation(
                priority,
                null
            ).await()

            if (location == null) {
                Result.failure(
                    Exception("Lokasi tidak tersedia. Pastikan GPS aktif dan coba lagi.")
                )
            } else {
                Result.success(
                    DeviceLocation(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        accuracy = location.accuracy,
                        timestamp = location.time
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}