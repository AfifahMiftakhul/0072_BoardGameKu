package com.example.a0072_boardgameku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0072_boardgameku.modeldata.DataPeminjam
import com.example.a0072_boardgameku.modeldata.RequestPeminjam
import com.example.a0072_boardgameku.repositori.AplikasiBoardGameKu
import com.example.a0072_boardgameku.repositori.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class PeminjamUiState(
    val daftarPeminjam: List<DataPeminjam> = emptyList(),
    val tampilDialogTambah: Boolean = false,
    val namaPeminjam: String = "",
    val noTelpon: String = "",
    val idHapus: Int? = null,
    val pesan: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false
)

class PeminjamViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val app = getApplication<AplikasiBoardGameKu>()
    private val repository = app.container.repository
    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(PeminjamUiState())
    val uiState = _uiState.asStateFlow()

    init {
        muatPeminjam()
    }

    private fun ambilToken(): String? {
        return tokenManager.getAccessToken()
    }

    // Mengambil data Peminjam dari backend
    fun muatPeminjam() {
        val token = ambilToken()

        if (token.isNullOrBlank()) {
            tampilkanPesan("Sesi login tidak ditemukan. Silakan login kembali.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                pesan = null
            )

            try {
                val daftar = ambilDaftarTerbaru(token)

                _uiState.value = _uiState.value.copy(
                    daftarPeminjam = daftar,
                    isLoading = false,
                    pesan = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    pesan = e.localizedMessage
                        ?: "Gagal mengambil data Peminjam."
                )
            }
        }
    }

    // Mengambil daftar terbaru dari API
    private suspend fun ambilDaftarTerbaru(
        token: String
    ): List<DataPeminjam> {
        val response = repository.getPeminjam(token)

        if (!response.isSuccessful) {
            throw Exception(
                ambilPesanError(response.errorBody()?.string())
                    ?: "Gagal mengambil data Peminjam. HTTP ${response.code()}"
            )
        }

        val body = response.body()

        if (body?.success != true || body.data == null) {
            throw Exception(
                body?.message ?: "Data Peminjam gagal dimuat."
            )
        }

        return body.data
    }

    // Membuka dialog tambah
    fun bukaDialogTambah() {
        _uiState.value = _uiState.value.copy(
            tampilDialogTambah = true,
            namaPeminjam = "",
            noTelpon = "",
            pesan = null
        )
    }

    // Menutup dialog tambah
    fun tutupDialogTambah() {
        _uiState.value = _uiState.value.copy(
            tampilDialogTambah = false,
            namaPeminjam = "",
            noTelpon = "",
            pesan = null
        )
    }

    // Input nama maksimal 12 karakter
    fun onNamaPeminjamChange(value: String) {
        when {
            value.length > 12 -> {
                tampilkanPesan("Nama Peminjam maksimal 12 karakter.")
            }

            value.any {
                !it.isLetterOrDigit() && it != ' '
            } -> {
                tampilkanPesan(
                    "Nama hanya boleh berisi huruf, angka, dan spasi."
                )
            }

            else -> {
                _uiState.value = _uiState.value.copy(
                    namaPeminjam = value,
                    pesan = null
                )
            }
        }
    }

    // Input nomor telepon maksimal 12 angka
    // Boleh menggunakan tanda + di awal nomor
    fun onNoTelponChange(value: String) {
        val formatValid = value.isEmpty() ||
                value.all { it.isDigit() } ||
                (
                        value.startsWith("+") &&
                                value.drop(1).all { it.isDigit() }
                        )

        val jumlahAngka = value.count { it.isDigit() }

        when {
            !formatValid -> {
                tampilkanPesan(
                    "Nomor telepon hanya boleh berisi angka dan tanda + di awal."
                )
            }

            jumlahAngka > 12 -> {
                tampilkanPesan(
                    "Nomor telepon maksimal 12 angka."
                )
            }

            else -> {
                _uiState.value = _uiState.value.copy(
                    noTelpon = value,
                    pesan = null
                )
            }
        }
    }

    // Menyimpan Peminjam melalui API
    fun simpanPeminjam() {
        val state = _uiState.value

        val namaBersih = state.namaPeminjam.trim()
            .replace(Regex("\\s+"), " ")

        val nomorBersih = state.noTelpon.trim()
        val nomorNormal = nomorBersih.filter { it.isDigit() }

        // Nomor dibandingkan berdasarkan angka,
        // sehingga format + dan tanpa + tetap dianggap sama.
        val nomorSudahAda = state.daftarPeminjam.any { data ->
            data.no_telpon.filter { it.isDigit() } == nomorNormal
        }

        when {
            namaBersih.isBlank() -> {
                tampilkanPesan("Nama Peminjam wajib diisi.")
                return
            }

            namaBersih.length > 12 -> {
                tampilkanPesan("Nama Peminjam maksimal 12 karakter.")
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

            nomorBersih.isBlank() || nomorNormal.isBlank() -> {
                tampilkanPesan("Nomor telepon wajib diisi.")
                return
            }

            nomorNormal.length > 12 -> {
                tampilkanPesan("Nomor telepon maksimal 12 angka.")
                return
            }

            nomorSudahAda -> {
                tampilkanPesan("Nomor telepon sudah terdaftar.")
                return
            }
        }

        val token = ambilToken()

        if (token.isNullOrBlank()) {
            tampilkanPesan("Sesi login tidak ditemukan. Silakan login kembali.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                pesan = null
            )

            try {
                val request = RequestPeminjam(
                    nama_peminjam = namaBersih,
                    no_telpon = nomorBersih
                )

                val response = repository.addPeminjam(
                    accessToken = token,
                    request = request
                )

                if (!response.isSuccessful || response.body()?.success != true) {
                    throw Exception(
                        ambilPesanError(response.errorBody()?.string())
                            ?: response.body()?.message
                            ?: "Gagal menyimpan Peminjam. HTTP ${response.code()}"
                    )
                }

                // Ambil ulang daftar dari backend
                val daftarTerbaru = ambilDaftarTerbaru(token)

                _uiState.value = _uiState.value.copy(
                    daftarPeminjam = daftarTerbaru,
                    tampilDialogTambah = false,
                    namaPeminjam = "",
                    noTelpon = "",
                    isSaving = false,
                    pesan = null
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    pesan = e.localizedMessage
                        ?: "Gagal menyimpan Peminjam."
                )
            }
        }
    }

    // Membuka dialog hapus
    fun bukaDialogHapus(id: Int) {
        _uiState.value = _uiState.value.copy(
            idHapus = id,
            pesan = null
        )
    }

    // Menutup dialog hapus
    fun tutupDialogHapus() {
        _uiState.value = _uiState.value.copy(
            idHapus = null
        )
    }

    // Menghapus Peminjam melalui API
    fun hapusPeminjam() {
        val id = _uiState.value.idHapus ?: return
        val token = ambilToken()

        if (token.isNullOrBlank()) {
            tampilkanPesan("Sesi login tidak ditemukan.")
            return
        }

        viewModelScope.launch {
            try {
                val response = repository.deletePeminjam(
                    accessToken = token,
                    id = id
                )

                if (!response.isSuccessful || response.body()?.success != true) {
                    throw Exception(
                        ambilPesanError(response.errorBody()?.string())
                            ?: response.body()?.message
                            ?: "Gagal menghapus Peminjam. HTTP ${response.code()}"
                    )
                }

                val daftarTerbaru = ambilDaftarTerbaru(token)

                _uiState.value = _uiState.value.copy(
                    daftarPeminjam = daftarTerbaru,
                    idHapus = null,
                    pesan = null
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    idHapus = null,
                    pesan = e.localizedMessage
                        ?: "Gagal menghapus Peminjam."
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