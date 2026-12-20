package com.example.a0072_boardgameku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0072_boardgameku.modeldata.DataBoardGame
import com.example.a0072_boardgameku.modeldata.DataPeminjam
import com.example.a0072_boardgameku.modeldata.DataPeminjaman
import com.example.a0072_boardgameku.modeldata.RequestPeminjaman
import com.example.a0072_boardgameku.repositori.AplikasiBoardGameKu
import com.example.a0072_boardgameku.repositori.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class PeminjamanUiState(
    val daftarPeminjaman: List<DataPeminjaman> = emptyList(),
    val daftarPeminjam: List<DataPeminjam> = emptyList(),
    val daftarBoardGame: List<DataBoardGame> = emptyList(),

    val idPeminjamTerpilih: Int? = null,
    val idBoardGameTerpilih: Int? = null,
    val jumlah: String = "1",

    val tampilDialogTambah: Boolean = false,
    val idPengembalian: Int? = null,

    val pesan: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false
)

class PeminjamanViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val app = application as AplikasiBoardGameKu
    private val repository = app.container.repository
    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(PeminjamanUiState())
    val uiState = _uiState.asStateFlow()

    init {
        muatSemuaData()
    }

    private fun ambilToken(): String? {
        return tokenManager.getAccessToken()
    }

    // Mengambil semua data dari backend
    fun muatSemuaData() {
        val token = ambilToken()

        if (token.isNullOrBlank()) {
            tampilkanPesan(
                "Sesi login tidak ditemukan. Silakan login kembali."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                pesan = null
            )

            try {
                perbaruiSemuaData(token)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    pesan = null
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    pesan = e.localizedMessage
                        ?: "Gagal mengambil data."
                )
            }
        }
    }

    // Mengambil Board Game, Peminjam, dan Peminjaman
    private suspend fun perbaruiSemuaData(token: String) {

        // 1. Mengambil Board Game
        val responseBoardGame = repository.getBoardGames(token)

        if (!responseBoardGame.isSuccessful) {
            throw Exception(
                "Gagal mengambil Board Game. HTTP ${responseBoardGame.code()}"
            )
        }

        val bodyBoardGame = responseBoardGame.body()
            ?: throw Exception("Respons Board Game kosong.")

        if (!bodyBoardGame.success) {
            throw Exception(bodyBoardGame.message)
        }

        val daftarGame: List<DataBoardGame> =
            bodyBoardGame.data
                ?: throw Exception("Data Board Game tidak tersedia.")

        // 2. Mengambil Peminjam
        val responsePeminjam = repository.getPeminjam(token)

        if (!responsePeminjam.isSuccessful) {
            throw Exception(
                "Gagal mengambil Peminjam. HTTP ${responsePeminjam.code()}"
            )
        }

        val bodyPeminjam = responsePeminjam.body()
            ?: throw Exception("Respons Peminjam kosong.")

        if (!bodyPeminjam.success) {
            throw Exception(bodyPeminjam.message)
        }

        val daftarOrang: List<DataPeminjam> =
            bodyPeminjam.data
                ?: throw Exception("Data Peminjam tidak tersedia.")

        // 3. Mengambil Peminjaman
        val responsePeminjaman = repository.getPeminjaman(token)

        if (!responsePeminjaman.isSuccessful) {
            throw Exception(
                "Gagal mengambil Peminjaman. HTTP ${responsePeminjaman.code()}"
            )
        }

        val bodyPeminjaman = responsePeminjaman.body()
            ?: throw Exception("Respons transaksi kosong.")

        if (!bodyPeminjaman.success) {
            throw Exception(bodyPeminjaman.message)
        }

        val daftarTransaksi: List<DataPeminjaman> =
            bodyPeminjaman.data
                ?: throw Exception("Data Peminjaman tidak tersedia.")

        // Memperbarui semua daftar
        _uiState.value = _uiState.value.copy(
            daftarBoardGame = daftarGame,
            daftarPeminjam = daftarOrang,
            daftarPeminjaman = daftarTransaksi
        )
    }

    // Membuka dialog tambah
    fun bukaDialogTambah() {
        val token = ambilToken()

        if (token.isNullOrBlank()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            return
        }

        _uiState.value = _uiState.value.copy(
            tampilDialogTambah = true,
            idPeminjamTerpilih = null,
            idBoardGameTerpilih = null,
            jumlah = "1",
            isLoading = true,
            pesan = null
        )

        viewModelScope.launch {
            try {
                perbaruiSemuaData(token)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    pesan = null
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    pesan = e.localizedMessage
                        ?: "Gagal memuat pilihan data."
                )
            }
        }
    }

    // Menutup dialog tambah
    fun tutupDialogTambah() {
        if (_uiState.value.isSaving) return

        _uiState.value = _uiState.value.copy(
            tampilDialogTambah = false,
            idPeminjamTerpilih = null,
            idBoardGameTerpilih = null,
            jumlah = "1",
            pesan = null
        )
    }

    // Memilih Peminjam berdasarkan ID database
    fun pilihPeminjam(id: Int) {
        val peminjam = _uiState.value.daftarPeminjam
            .firstOrNull { it.id_peminjam == id }

        if (peminjam == null) {
            tampilkanPesan("Data Peminjam tidak ditemukan.")
            return
        }

        _uiState.value = _uiState.value.copy(
            idPeminjamTerpilih = peminjam.id_peminjam,
            pesan = null
        )
    }

    // Memilih Board Game berdasarkan ID database
    fun pilihBoardGame(id: Int) {
        val boardGame = _uiState.value.daftarBoardGame
            .firstOrNull { it.id_board_game == id }

        if (boardGame == null) {
            tampilkanPesan("Data Board Game tidak ditemukan.")
            return
        }

        if (boardGame.stok <= 0) {
            _uiState.value = _uiState.value.copy(
                idBoardGameTerpilih = null,
                jumlah = "1",
                pesan = "Board Game tersebut sedang tidak tersedia."
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            idBoardGameTerpilih = boardGame.id_board_game,
            jumlah = "1",
            pesan = null
        )
    }

    // Mengambil stok Board Game yang sedang dipilih
    fun getStokBoardGameTerpilih(): Int? {
        val state = _uiState.value
        val idBoardGame = state.idBoardGameTerpilih ?: return null

        return state.daftarBoardGame
            .firstOrNull {
                it.id_board_game == idBoardGame
            }?.stok
    }

    // Validasi jumlah berdasarkan stok tersedia
    fun onJumlahChange(value: String) {
        val state = _uiState.value

        when {
            value.isEmpty() -> {
                _uiState.value = state.copy(
                    jumlah = "",
                    pesan = null
                )
            }

            value.any { !it.isDigit() } -> {
                tampilkanPesan("Jumlah hanya boleh berupa angka.")
            }

            value.length > 12 -> {
                tampilkanPesan("Jumlah maksimal 12 angka.")
            }

            else -> {
                val jumlahBaru = value.toIntOrNull()
                val stokTersedia = getStokBoardGameTerpilih()

                if (
                    jumlahBaru != null &&
                    stokTersedia != null &&
                    jumlahBaru > stokTersedia
                ) {
                    tampilkanPesan(
                        "Jumlah maksimal $stokTersedia sesuai stok tersedia."
                    )
                    return
                }

                _uiState.value = state.copy(
                    jumlah = value,
                    pesan = null
                )
            }
        }
    }

    // Menyimpan transaksi ke backend
    fun tambahPeminjaman() {
        val state = _uiState.value

        // Memastikan Peminjam sudah dipilih
        val idPeminjam = state.idPeminjamTerpilih

        if (idPeminjam == null) {
            tampilkanPesan("Pilih Peminjam terlebih dahulu.")
            return
        }

        val peminjam = state.daftarPeminjam
            .firstOrNull { it.id_peminjam == idPeminjam }

        if (peminjam == null) {
            tampilkanPesan("Data Peminjam tidak ditemukan.")
            return
        }

        // Memastikan Board Game sudah dipilih
        val idBoardGame = state.idBoardGameTerpilih

        if (idBoardGame == null) {
            tampilkanPesan("Pilih Board Game terlebih dahulu.")
            return
        }

        val boardGame = state.daftarBoardGame
            .firstOrNull { it.id_board_game == idBoardGame }

        if (boardGame == null) {
            tampilkanPesan("Data Board Game tidak ditemukan.")
            return
        }

        // Validasi jumlah
        val jumlahPinjam = state.jumlah.toIntOrNull()

        when {
            peminjam.id_admin != boardGame.id_admin -> {
                tampilkanPesan(
                    "Peminjam dan Board Game bukan milik Admin yang sama."
                )
                return
            }

            state.jumlah.isBlank() -> {
                tampilkanPesan("Jumlah peminjaman wajib diisi.")
                return
            }

            state.jumlah.length > 12 -> {
                tampilkanPesan("Jumlah maksimal 12 angka.")
                return
            }

            jumlahPinjam == null -> {
                tampilkanPesan("Jumlah harus berupa angka yang valid.")
                return
            }

            jumlahPinjam < 1 -> {
                tampilkanPesan("Jumlah peminjaman minimal 1.")
                return
            }

            boardGame.stok <= 0 -> {
                tampilkanPesan("Stok Board Game sedang habis.")
                return
            }

            jumlahPinjam > boardGame.stok -> {
                tampilkanPesan(
                    "Stok tidak mencukupi. Stok tersedia: ${boardGame.stok}."
                )
                return
            }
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
                // Ambil stok terbaru sebelum menyimpan transaksi
                perbaruiSemuaData(token)

                val stateTerbaru = _uiState.value

                val peminjamTerbaru = stateTerbaru.daftarPeminjam
                    .firstOrNull {
                        it.id_peminjam == idPeminjam
                    }

                val boardGameTerbaru = stateTerbaru.daftarBoardGame
                    .firstOrNull {
                        it.id_board_game == idBoardGame
                    }

                if (peminjamTerbaru == null) {
                    throw Exception("Data Peminjam tidak ditemukan.")
                }

                if (boardGameTerbaru == null) {
                    throw Exception("Data Board Game tidak ditemukan.")
                }

                if (
                    peminjamTerbaru.id_admin != boardGameTerbaru.id_admin
                ) {
                    throw Exception(
                        "Peminjam dan Board Game bukan milik Admin yang sama."
                    )
                }

                if (boardGameTerbaru.stok <= 0) {
                    throw Exception(
                        "Stok Board Game sedang habis."
                    )
                }

                if (jumlahPinjam > boardGameTerbaru.stok) {
                    throw Exception(
                        "Stok tidak mencukupi. Stok terbaru tersedia: ${boardGameTerbaru.stok}."
                    )
                }

                val request = RequestPeminjaman(
                    id_peminjam = peminjamTerbaru.id_peminjam,
                    id_board_game = boardGameTerbaru.id_board_game,
                    jumlah = jumlahPinjam
                )

                val response = repository.addPeminjaman(
                    accessToken = token,
                    request = request
                )

                if (!response.isSuccessful) {
                    throw Exception(
                        ambilPesanError(
                            response.errorBody()?.string()
                        ) ?: "Gagal menyimpan Peminjaman. HTTP ${response.code()}"
                    )
                }

                val body = response.body()
                    ?: throw Exception("Respons penyimpanan kosong.")

                if (!body.success) {
                    throw Exception(body.message)
                }

                // Ambil ulang stok dan transaksi setelah berhasil
                perbaruiSemuaData(token)

                _uiState.value = _uiState.value.copy(
                    tampilDialogTambah = false,
                    idPeminjamTerpilih = null,
                    idBoardGameTerpilih = null,
                    jumlah = "1",
                    isSaving = false,
                    pesan = null
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    pesan = e.localizedMessage
                        ?: "Gagal menyimpan Peminjaman."
                )
            }
        }
    }

    // Membuka dialog pengembalian
    fun bukaDialogPengembalian(id: Int) {
        _uiState.value = _uiState.value.copy(
            idPengembalian = id,
            pesan = null
        )
    }

    // Menutup dialog pengembalian
    fun tutupDialogPengembalian() {
        _uiState.value = _uiState.value.copy(
            idPengembalian = null
        )
    }

    // Konfirmasi pengembalian melalui backend
    fun konfirmasiPengembalian() {
        val id = _uiState.value.idPengembalian ?: return
        val token = ambilToken()

        if (token.isNullOrBlank()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            return
        }

        val transaksi = _uiState.value.daftarPeminjaman
            .firstOrNull { it.id_peminjaman == id }

        if (transaksi == null) {
            tampilkanPesan("Transaksi tidak ditemukan.")
            return
        }

        if (transaksi.status_pengembalian) {
            _uiState.value = _uiState.value.copy(
                idPengembalian = null,
                pesan = "Transaksi ini sudah dikembalikan."
            )
            return
        }

        viewModelScope.launch {
            try {
                val response = repository.returnBoardGame(
                    accessToken = token,
                    id = id
                )

                if (!response.isSuccessful) {
                    throw Exception(
                        ambilPesanError(
                            response.errorBody()?.string()
                        ) ?: "Gagal mengembalikan Board Game. HTTP ${response.code()}"
                    )
                }

                val body = response.body()
                    ?: throw Exception("Respons pengembalian kosong.")

                if (!body.success) {
                    throw Exception(body.message)
                }

                // Ambil ulang status transaksi dan stok terbaru
                perbaruiSemuaData(token)

                _uiState.value = _uiState.value.copy(
                    idPengembalian = null,
                    pesan = null
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    pesan = e.localizedMessage
                        ?: "Gagal memproses pengembalian."
                )
            }
        }
    }

    private fun tampilkanPesan(pesan: String) {
        _uiState.value = _uiState.value.copy(
            pesan = pesan
        )
    }

    private fun ambilPesanError(json: String?): String? {
        return try {
            if (json.isNullOrBlank()) return null

            Json.parseToJsonElement(json)
                .jsonObject["message"]
                ?.jsonPrimitive
                ?.content

        } catch (e: Exception) {
            null
        }
    }
}