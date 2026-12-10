package com.example.a0072_boardgameku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class DataPeminjam(
    val id_peminjam: Int = 0,
    val id_admin: Int = 0,
    val nama_peminjam: String = "",
    val no_telpon: String = ""
)