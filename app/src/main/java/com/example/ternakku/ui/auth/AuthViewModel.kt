package com.example.ternakku.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.data.repository.ApiException
import com.example.ternakku.data.repository.AuthRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registrationSucceeded: Boolean = false
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        submit {
            repository.login(email, password)
            AuthUiState()
        }
    }

    fun register(username: String, email: String, password: String) {
        submit {
            repository.register(username, email, password)
            AuthUiState(registrationSucceeded = true)
        }
    }

    private fun submit(request: suspend () -> AuthUiState) {
        if (_uiState.value.isLoading) return
        _uiState.value = AuthUiState(isLoading = true)

        viewModelScope.launch {
            _uiState.value = try {
                request()
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApiException) {
                AuthUiState(errorMessage = error.message ?: "Permintaan gagal.")
            } catch (_: IOException) {
                AuthUiState(errorMessage = "Tidak bisa terhubung ke server.")
            } catch (_: Exception) {
                AuthUiState(errorMessage = "Terjadi kesalahan. Coba lagi.")
            }
        }
    }

    companion object {
        fun factory(repository: AuthRepository): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer { AuthViewModel(repository) }
            }
        }
    }
}