package com.smartwaste.projekpmob1


import com.google.firebase.database.Exclude


data class Report(
    @get:Exclude
    var id: String = "",
    val lokasi: String = "",
    val jenisSampah: String = "",
    val deskripsi: String = "",
    val imageUrl: String = "",
    val timestamp: Long = 0,
    var status: String = "Menunggu"
) {

    constructor() : this("", "", "", "", "", 0, "Menunggu")
}



