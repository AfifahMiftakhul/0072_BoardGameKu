package com.example.a0072_boardgameku.modeldata

import kotlinx.serialization.Serializable

// Respons umum dari backend
@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

// Respons Health Check
@Serializable
data class HealthResponse(
    val success: Boolean,
    val message: String
)

// Data Admin
@Serializable
data class DataAdmin(
    val id_admin: Int,
    val email: String
)

// Request Register dan Login
@Serializable
data class RequestAuth(
    val email: String,
    val password: String
)

// Request Refresh Token
@Serializable
data class RequestRefreshToken(
    val refreshToken: String
)

// Respons Login
@Serializable
data class DataLogin(
    val admin: DataAdmin,
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: String
)

// Respons Refresh Token
@Serializable
data class DataToken(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: String
)

// Request Tambah dan Update Board Game
@Serializable
data class RequestBoardGame(
    val nama_games: String,
    val stok: Int
)

// Request Tambah Peminjam
@Serializable
data class RequestPeminjam(
    val nama_peminjam: String,
    val no_telpon: String
)

// Request Tambah Peminjaman
@Serializable
data class RequestPeminjaman(
    val id_peminjam: Int,
    val id_board_game: Int,
    val jumlah: Int
)