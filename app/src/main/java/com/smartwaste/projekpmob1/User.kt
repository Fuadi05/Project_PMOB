package com.smartwaste.projekpmob1


data class User(
    var userId: String = "",
    var username: String = "",
    var email: String = "",
    var poin: Int = 0,
    var totalLaporan: Int = 0
) {
    constructor() : this("", "", "", 0, 0)
}

