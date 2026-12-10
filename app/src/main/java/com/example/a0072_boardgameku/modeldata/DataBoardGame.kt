package com.example.a0072_boardgameku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class DataBoardGame(
    val id_board_game: Int = 0,
    val id_admin: Int = 0,
    val nama_games: String = "",
    val stok: Int = 0
)