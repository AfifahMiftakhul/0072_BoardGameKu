package com.example.a0072_boardgameku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0072_boardgameku.modeldata.DataBoardGame
import com.example.a0072_boardgameku.modeldata.RequestBoardGame
import com.example.a0072_boardgameku.repositori.AplikasiBoardGameKu
import com.example.a0072_boardgameku.repositori.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BoardGameUiState(
    val daftarBoardGame: List<DataBoardGame> = emptyList(),
    val pencarian: String = "",
    val tampilDialog: Boolean = false,
    val idEdit: Int? = null,
    val namaGames: String = "",
    val stok: String = "",
    val idHapus: Int? = null,
    val pesan: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false
)

class BoardGameViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val app = getApplication<AplikasiBoardGameKu>()
    private val repository = app.container.repository
    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(BoardGameUiState())
    val uiState = _uiState.asStateFlow()

    init {
        muatBoardGame()
    }

    private fun ambilToken(): String? {
        return tokenManager.getAccessToken()
    }

    // Mengambil data Board Game dari backend
    fun muatBoardGame() {
        val token = ambilToken()

        if (token.isNullOrBlank()) {
            _uiState.value = _uiState.value.copy(
                pesan = "Sesi login tidak ditemukan. Silakan login kembali."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                pesan = null
            )

            try {
                val response = repository.getBoardGames(token)

                if (!response.isSuccessful) {
                    throw Exception(
                        "Gagal mengambil Board Game. HTTP ${response.code()}"
                    )
                }

                val body = response.body()

                if (body?.success != true || body.data == null) {
                    throw Exception(
                        body?.message ?: "Data Board Game gagal dimuat."
                    )
                }

                _uiState.value = _uiState.value.copy(
                    daftarBoardGame = body.data,
                    isLoading = false,
                    pesan = null
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    pesan = e.localizedMessage
                        ?: "Terjadi kesalahan saat mengambil data."
                )
            }
        }
    }

    fun onPencarianChange(value: String) {
        _uiState.value = _uiState.value.copy(
            pencarian = value
        )
    }

    fun bukaDialogTambah() {
        _uiState.value = _uiState.value.copy(
            tampilDialog = true,
            idEdit = null,
            namaGames = "",
            stok = "",
            pesan = null
        )
    }

    fun bukaDialogEdit(data: DataBoardGame) {
        _uiState.value = _uiState.value.copy(
            tampilDialog = true,
            idEdit = data.id_board_game,
            namaGames = data.nama_games,
            stok = data.stok.toString(),
            pesan = null
        )
    }

    fun onNamaGamesChange(value: String) {
        when {
            value.length > 20 -> {
                _uiState.value = _uiState.value.copy(
                    pesan = "Nama Board Game maksimal 20 karakter."
                )
            }

            value.any {
                !it.isLetterOrDigit() && it != ' '
            } -> {
                _uiState.value = _uiState.value.copy(
                    pesan = "Nama hanya boleh berisi huruf, angka, dan spasi."
                )
            }

            else -> {
                _uiState.value = _uiState.value.copy(
                    namaGames = value,
                    pesan = null
                )
            }
        }
    }

    fun onStokChange(value: String) {
        when {
            value.any { !it.isDigit() } -> {
                if (value.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        pesan = "Stok hanya boleh berupa angka."
                    )
                }
            }

            value.length > 2 -> {
                _uiState.value = _uiState.value.copy(
                    pesan = "Stok maksimal 2 angka."
                )
            }

            else -> {
                _uiState.value = _uiState.value.copy(
                    stok = value,
                    pesan = null
                )
            }
        }
    }

    // Validasi dan menyimpan Board Game melalui API
    fun simpanBoardGame() {
        val state = _uiState.value
        val namaBersih = state.namaGames.trim()
            .replace(Regex("\\s+"), " ")
        val jumlahStok = state.stok.toIntOrNull()

        val namaSudahAda = state.daftarBoardGame.any { data ->
            data.nama_games.trim()
                .replace(Regex("\\s+"), " ")
                .equals(namaBersih, ignoreCase = true) &&
                    data.id_board_game != state.idEdit
        }

        when {
            namaBersih.isBlank() -> {
                tampilkanPesan("Nama Board Game wajib diisi.")
                return
            }

            namaBersih.length > 20 -> {
                tampilkanPesan("Nama Board Game maksimal 20 karakter.")
                return
            }

            namaBersih.any {
                !it.isLetterOrDigit() && it != ' '
            } -> {
                tampilkanPesan(
                    "Nama hanya boleh berisi huruf, angka, dan spasi."
                )
                return
            }

            namaSudahAda -> {
                tampilkanPesan("Nama Board Game sudah terdaftar.")
                return
            }

            state.stok.isBlank() -> {
                tampilkanPesan("Stok wajib diisi.")
                return
            }

            jumlahStok == null -> {
                tampilkanPesan("Stok harus berupa angka yang valid.")
                return
            }

            else -> Unit
        }

        val token = ambilToken()

        if (token.isNullOrBlank()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                pesan = null
            )

            try {
                val request = RequestBoardGame(
                    nama_games = namaBersih,
                    stok = jumlahStok
                )

                val response = if (state.idEdit == null) {
                    repository.addBoardGame(token, request)
                } else {
                    repository.updateBoardGame(
                        token,
                        state.idEdit,
                        request
                    )
                }

                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    val daftarTerbaru = repository.getBoardGames(token)

                    val dataTerbaru = daftarTerbaru.body()

                    if (
                        daftarTerbaru.isSuccessful &&
                        dataTerbaru?.success == true &&
                        dataTerbaru.data != null
                    ) {
                        _uiState.value = _uiState.value.copy(
                            daftarBoardGame = dataTerbaru.data,
                            tampilDialog = false,
                            idEdit = null,
                            namaGames = "",
                            stok = "",
                            isSaving = false,
                            pesan = null
                        )
                    } else {
                        throw Exception(
                            dataTerbaru?.message
                                ?: "Data tersimpan, tetapi daftar gagal diperbarui."
                        )
                    }
                } else {
                    throw Exception(
                        body?.message
                            ?: "Gagal menyimpan Board Game. HTTP ${response.code()}"
                    )
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    pesan = e.localizedMessage
                        ?: "Gagal menyimpan Board Game."
                )
            }
        }
    }

    fun tutupDialog() {
        _uiState.value = _uiState.value.copy(
            tampilDialog = false,
            namaGames = "",
            stok = "",
            idEdit = null,
            pesan = null
        )
    }

    fun bukaDialogHapus(id: Int) {
        _uiState.value = _uiState.value.copy(
            idHapus = id,
            pesan = null
        )
    }

    fun tutupDialogHapus() {
        _uiState.value = _uiState.value.copy(
            idHapus = null
        )
    }

    // Menghapus data melalui backend
    fun hapusBoardGame() {
        val id = _uiState.value.idHapus ?: return
        val token = ambilToken()

        if (token.isNullOrBlank()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            return
        }

        viewModelScope.launch {
            try {
                val response = repository.deleteBoardGame(token, id)
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    val daftarTerbaru = repository.getBoardGames(token)
                    val dataTerbaru = daftarTerbaru.body()

                    if (
                        daftarTerbaru.isSuccessful &&
                        dataTerbaru?.success == true &&
                        dataTerbaru.data != null
                    ) {
                        _uiState.value = _uiState.value.copy(
                            daftarBoardGame = dataTerbaru.data,
                            idHapus = null,
                            pesan = null
                        )
                    } else {
                        throw Exception(
                            "Data berhasil dihapus, tetapi daftar gagal diperbarui."
                        )
                    }
                } else {
                    throw Exception(
                        body?.message
                            ?: "Gagal menghapus Board Game. HTTP ${response.code()}"
                    )
                }

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    idHapus = null,
                    pesan = e.localizedMessage
                        ?: "Gagal menghapus Board Game."
                )
            }
        }
    }

    private fun tampilkanPesan(pesan: String) {
        _uiState.value = _uiState.value.copy(
            pesan = pesan
        )
    }
}