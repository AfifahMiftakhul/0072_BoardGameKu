package com.example.a0072_boardgameku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class DataPeminjaman(
    val id_peminjaman: Int = 0,
    val id_admin: Int = 0,
    val id_peminjam: Int = 0,
    val id_board_game: Int = 0,
    val jumlah: Int = 0,
    val tanggal_pinjam: String = "",
    val tanggal_kembali: String? = null,
    val status_pengembalian: Boolean = false,

    val peminjam: DataPeminjam? = null,
    val board_game: DataBoardGame? = null
)