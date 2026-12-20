package com.example.a0072_boardgameku.viewmodel

import android.app.Application
import android.util.Log
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0072_boardgameku.modeldata.RequestAuth
import com.example.a0072_boardgameku.repositori.AplikasiBoardGameKu
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class RegisterUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false,
    val isLoading: Boolean = false,
    val registerSuccess: Boolean = false
)

class RegisterViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val app = getApplication<AplikasiBoardGameKu>()
    private val repository = app.container.repository

    private val _uiState = MutableStateFlow(RegisterUiState())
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

    fun register() {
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

            password.length < 8 -> {
                tampilkanError("Password minimal 8 karakter.")
                return
            }

            password.toByteArray(Charsets.UTF_8).size > 72 -> {
                tampilkanError("Password maksimal 72 byte.")
                return
            }
        }

        _uiState.value = state.copy(
            isLoading = true,
            message = null,
            isError = false,
            registerSuccess = false
        )

        viewModelScope.launch {
            try {
                Log.d("RegisterViewModel", "Mengirim permintaan registrasi")

                val response = repository.register(
                    RequestAuth(
                        email = email,
                        password = password
                    )
                )

                Log.d(
                    "RegisterViewModel",
                    "HTTP Status: ${response.code()}"
                )

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body?.success == true && body.data != null) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            registerSuccess = true,
                            message = "Registrasi berhasil. Silakan login.",
                            isError = false
                        )
                    } else {
                        tampilkanError(
                            body?.message ?: "Registrasi gagal."
                        )
                    }
                } else {
                    val errorJson = response.errorBody()?.string()
                    Log.e("RegisterViewModel", "Respons error: $errorJson")

                    tampilkanError(
                        ambilPesanError(errorJson)
                            ?: "Registrasi gagal. HTTP ${response.code()}"
                    )
                }

            } catch (e: Exception) {
                Log.e(
                    "RegisterViewModel",
                    "Terjadi kesalahan saat registrasi",
                    e
                )

                tampilkanError(
                    "Error: ${e.javaClass.simpleName} - " +
                            (e.localizedMessage ?: "Tidak diketahui")
                )
            }
        }
    }

    private fun tampilkanError(pesan: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            registerSuccess = false,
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

    fun resetRegisterSuccess() {
        _uiState.value = _uiState.value.copy(
            registerSuccess = false
        )
    }
}