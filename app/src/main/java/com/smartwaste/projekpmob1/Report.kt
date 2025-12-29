package com.smartwaste.projekpmob1

import com.google.firebase.database.Exclude

data class Report(
    @get:Exclude // Exclude from being serialized to Firebase
    var id: String = "", // To hold the Firebase key
    val lokasi: String = "",
    val jenisSampah: String = "",
    val deskripsi: String = "",
    val imageUrl: String = "",
    val timestamp: Long = 0,
    var status: String = "Menunggu" // Default status
)