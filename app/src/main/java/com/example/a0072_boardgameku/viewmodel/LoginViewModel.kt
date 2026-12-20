package com.example.a0072_boardgameku.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0072_boardgameku.modeldata.RequestAuth
import com.example.a0072_boardgameku.repositori.AplikasiBoardGameKu
import com.example.a0072_boardgameku.repositori.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false,
    val isLoading: Boolean = false,
    val loginSuccess: Boolean = false
)

class LoginViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val app = getApplication<AplikasiBoardGameKu>()

    private val repository = app.container.repository

    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.value = _uiState.value.copy(
            email = email,
            message = null,
            isError = false
        )
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(
            password = password,
            message = null,
            isError = false
        )
    }

    fun togglePasswordVisibility() {
        _uiState.value = _uiState.value.copy(
            passwordVisible = !_uiState.value.passwordVisible
        )
    }

    fun login() {
        val state = _uiState.value
        val email = state.email.trim()
        val password = state.password

        when {
            email.isBlank() -> {
                tampilkanError("Email wajib diisi.")
                return
            }

            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                tampilkanError("Format email tidak valid.")
                return
            }

            password.isBlank() -> {
                tampilkanError("Password wajib diisi.")
                return
            }
        }

        _uiState.value = state.copy(
            isLoading = true,
            message = null,
            isError = false
        )

        viewModelScope.launch {
            try {
                val response = repository.login(
                    RequestAuth(
                        email = email,
                        password = password
                    )
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    val data = body?.data

                    if (body?.success == true && data != null) {

                        // Simpan sesi Admin
                        tokenManager.saveSession(
                            idAdmin = data.admin.id_admin,
                            email = data.admin.email,
                            accessToken = data.accessToken,
                            refreshToken = data.refreshToken
                        )

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            loginSuccess = true,
                            message = "Login berhasil.",
                            isError = false
                        )

                    } else {
                        tampilkanError(
                            body?.message ?: "Login gagal."
                        )
                    }

                } else {
                    val pesan = ambilPesanError(
                        response.errorBody()?.string()
                    )

                    tampilkanError(
                        pesan ?: "Login gagal. Periksa email dan password."
                    )
                }

            } catch (e: Exception) {
                tampilkanError(
                    "Tidak dapat terhubung ke server. Periksa koneksi."
                )
            }
        }
    }

    private fun tampilkanError(pesan: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            loginSuccess = false,
            message = pesan,
            isError = true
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

    fun resetLoginSuccess() {
        _uiState.value = _uiState.value.copy(
            loginSuccess = false
        )
    }
}