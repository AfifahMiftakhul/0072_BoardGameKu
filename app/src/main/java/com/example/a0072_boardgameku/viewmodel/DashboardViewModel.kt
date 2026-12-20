package com.example.a0072_boardgameku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0072_boardgameku.repositori.AplikasiBoardGameKu
import com.example.a0072_boardgameku.repositori.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardUiState(
    val showLogoutDialog: Boolean = false,

    val jumlahBoardGame: Int? = null,
    val jumlahPeminjam: Int? = null,
    val jumlahPeminjaman: Int? = null,

    val isLoadingSummary: Boolean = false,
    val summaryError: String? = null
)

class DashboardViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val app = getApplication<AplikasiBoardGameKu>()

    private val repository = app.container.repository

    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()

    init {
        muatRingkasan()
    }

    fun muatRingkasan() {
        val accessToken = tokenManager.getAccessToken()

        if (accessToken.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(
                summaryError = "Sesi login tidak ditemukan. Silakan login kembali.",
                isLoadingSummary = false
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoadingSummary = true,
                summaryError = null
            )

            try {
                // Mengambil data Board Game
                val responseBoardGame =
                    repository.getBoardGames(accessToken)

                if (!responseBoardGame.isSuccessful) {
                    throw Exception(
                        "Gagal mengambil data Board Game. HTTP ${responseBoardGame.code()}"
                    )
                }

                val dataBoardGame = responseBoardGame.body()

                if (dataBoardGame?.success != true || dataBoardGame.data == null) {
                    throw Exception(
                        dataBoardGame?.message
                            ?: "Data Board Game gagal dimuat."
                    )
                }

                // Mengambil data Peminjam
                val responsePeminjam =
                    repository.getPeminjam(accessToken)

                if (!responsePeminjam.isSuccessful) {
                    throw Exception(
                        "Gagal mengambil data Peminjam. HTTP ${responsePeminjam.code()}"
                    )
                }

                val dataPeminjam = responsePeminjam.body()

                if (dataPeminjam?.success != true || dataPeminjam.data == null) {
                    throw Exception(
                        dataPeminjam?.message
                            ?: "Data Peminjam gagal dimuat."
                    )
                }

                // Mengambil data Peminjaman
                val responsePeminjaman =
                    repository.getPeminjaman(accessToken)

                if (!responsePeminjaman.isSuccessful) {
                    throw Exception(
                        "Gagal mengambil data Peminjaman. HTTP ${responsePeminjaman.code()}"
                    )
                }

                val dataPeminjaman = responsePeminjaman.body()

                if (dataPeminjaman?.success != true || dataPeminjaman.data == null) {
                    throw Exception(
                        dataPeminjaman?.message
                            ?: "Data Peminjaman gagal dimuat."
                    )
                }

                // Memperbarui jumlah data pada Dashboard
                _uiState.value = _uiState.value.copy(
                    jumlahBoardGame = dataBoardGame.data.size,
                    jumlahPeminjam = dataPeminjam.data.size,
                    jumlahPeminjaman = dataPeminjaman.data.size,
                    isLoadingSummary = false,
                    summaryError = null
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoadingSummary = false,
                    summaryError = e.localizedMessage
                        ?: "Gagal memuat ringkasan data."
                )
            }
        }
    }

    fun showLogoutDialog() {
        _uiState.value = _uiState.value.copy(
            showLogoutDialog = true
        )
    }

    fun dismissLogoutDialog() {
        _uiState.value = _uiState.value.copy(
            showLogoutDialog = false
        )
    }
}