package com.example.absensi.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AbsensiScreen(vm: AbsensiViewModel = viewModel()) {
    val context = LocalContext.current
    val formatter = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale("id", "ID"))

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { hasil ->
        val diizinkan = hasil[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                hasil[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (diizinkan) vm.ambilLokasi(context) else vm.pesan = "Izin lokasi ditolak"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Sistem Absensi", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = vm.nama, onValueChange = { vm.nama = it },
            label = { Text("Nama") }, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = vm.nip, onValueChange = { vm.nip = it },
            label = { Text("NIP") }, modifier = Modifier.fillMaxWidth()
        )

        OutlinedButton(
            onClick = {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Ambil Lokasi (Lat, Long)") }

        Text("Latitude : ${vm.latitude ?: "-"}")
        Text("Longitude : ${vm.longitude ?: "-"}")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { vm.kirim("Masuk") }, modifier = Modifier.weight(1f)) {
                Text("Absen Masuk")
            }
            Button(onClick = { vm.kirim("Pulang") }, modifier = Modifier.weight(1f)) {
                Text("Absen Pulang")
            }
        }

        if (vm.pesan.isNotEmpty()) {
            Text(vm.pesan, color = MaterialTheme.colorScheme.primary)
        }

        HorizontalDivider()
        Text("Riwayat Absensi", fontWeight = FontWeight.Bold)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.riwayat) { a ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${a.nama} (${a.nip}) - ${a.tipe}", fontWeight = FontWeight.SemiBold)
                        Text("Lat: ${a.latitude}, Long: ${a.longitude}")
                        Text(formatter.format(Date(a.waktu)), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
