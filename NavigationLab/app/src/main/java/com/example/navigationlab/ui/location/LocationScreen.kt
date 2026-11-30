package com.example.navigationlab.ui.location

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.platform.LocalLocale

@Composable
fun LocationScreen(
    viewModel: LocationViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    fun hasFinePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasLocationPermission(): Boolean {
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

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        if (hasLocationPermission()) {
            val accessType = if (hasFinePermission()) "Precise" else "Approximate"
            viewModel.refreshLocation(accessType)
        }
    }

    fun requestLocationPermission() {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    fun refreshLocation() {
        if (hasLocationPermission()) {
            val accessType = if (hasFinePermission()) "Precise" else "Approximate"
            viewModel.refreshLocation(accessType)
        } else {
            requestLocationPermission()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Lokasi Perangkat", style = MaterialTheme.typography.headlineMedium)

        when (val state = uiState) {
            LocationUiState.Idle -> {
                Text("Tekan tombol untuk mendapatkan lokasi perangkat.")
            }

            LocationUiState.Loading -> {
                CircularProgressIndicator()
                Text("Sedang mengambil lokasi...")
            }

            is LocationUiState.Success -> {
                Text("Jenis Akses: ${state.accessType}")
                Text("Latitude: ${state.location.latitude}")
                Text("Longitude: ${state.location.longitude}")
                Text(
                    "Accuracy: ${
                        state.location.accuracy?.let {
                            "%.2f meter".format(Locale.getDefault(), it)
                        } ?: "Tidak tersedia"
                    }"
                )

                val formattedTime = SimpleDateFormat(
                    "dd MMM yyyy, HH:mm:ss",
                    LocalLocale.current.platformLocale
                ).format(Date(state.location.timestamp))

                Text("Terakhir diperbarui: $formattedTime")
            }

            is LocationUiState.Error -> {
                Text(state.message)

                if (state.permissionDenied) {
                    Button(
                        onClick = { requestLocationPermission() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Minta Izin Lagi")
                    }
                }
            }
        }

        Button(
            onClick = { refreshLocation() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Perbarui Lokasi")
        }

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kembali")
        }
    }
}