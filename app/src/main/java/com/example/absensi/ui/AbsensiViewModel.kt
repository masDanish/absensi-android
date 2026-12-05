package com.example.absensi.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.absensi.data.Absensi
import com.example.absensi.data.AbsensiRepository
import com.example.absensi.util.LocationHelper

class AbsensiViewModel : ViewModel() {
    private val repo = AbsensiRepository()

    var nama by mutableStateOf("")
    var nip by mutableStateOf("")
    var latitude by mutableStateOf<Double?>(null)
    var longitude by mutableStateOf<Double?>(null)
    var pesan by mutableStateOf("")
    val riwayat = mutableStateListOf<Absensi>()

    private val listener = repo.ambilRiwayat {
        riwayat.clear()
        riwayat.addAll(it)
    }

    fun ambilLokasi(context: Context) {
        pesan = "Mengambil lokasi..."
        LocationHelper.ambilLokasi(
            context,
            onResult = { lat, lng ->
                latitude = lat
                longitude = lng
                pesan = "Lokasi berhasil didapat"
            },
            onError = { pesan = it }
        )
    }

    fun kirim(tipe: String) {
        val lat = latitude
        val lng = longitude
        if (nama.isBlank() || nip.isBlank()) { pesan = "Nama dan NIP wajib diisi"; return }
        if (lat == null || lng == null) { pesan = "Ambil lokasi dulu"; return }

        val data = Absensi(
            nama = nama, nip = nip, tipe = tipe,
            latitude = lat, longitude = lng,
            waktu = System.currentTimeMillis()
        )
        repo.simpan(
            data,
            onSuccess = { pesan = "Absen $tipe berhasil disimpan" },
            onError = { pesan = "Gagal: $it" }
        )
    }

    override fun onCleared() {
        listener.remove()
        super.onCleared()
    }
}
