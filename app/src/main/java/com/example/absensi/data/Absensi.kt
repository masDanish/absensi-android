package com.example.absensi.data

data class Absensi(
    val id: String = "",
    val nama: String = "",
    val nip: String = "",
    val tipe: String = "Masuk",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val waktu: Long = 0L
)
