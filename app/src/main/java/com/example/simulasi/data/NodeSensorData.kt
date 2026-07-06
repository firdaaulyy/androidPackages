package com.example.simulasi.data

data class NodeSensorData(
    val status: String = "",
    val sensorHujan: String = "",
    val sensorGetar: String = "",
    val suhu: String = "",
    val kelembapan: String = "",
    val klasifikasiSuara: String = "",

    val durasiHujan: String = "",
    val jamMulaiHujan: String = "",
    val jamSelesaiHujan: String = "",

    val riwayatMingguan: List<Double> = emptyList(),

    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)