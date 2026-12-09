package com.example.ternakku.ui.hewan.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.data.remote.dto.HewanDto
import com.example.ternakku.data.repository.ApiException
import com.example.ternakku.data.repository.HewanRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanDetailUiState(
    val hewan: HewanDto? = null,
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val deleteSucceeded: Boolean = false,
    val errorMessage: String? = null
)

class HewanDetailViewModel(
    private val repository: HewanRepository,
    private val id: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanDetailUiState())
    val uiState = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        val state = _uiState.value
        if (state.isLoading || state.isDeleting || state.deleteSucceeded) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        launchRequest("Gagal memuat detail hewan.") {
            val hewan = repository.getById(id)
            _uiState.update { it.copy(hewan = hewan, isLoading = false) }
        }
    }

    fun delete() {
        val state = _uiState.value
        if (state.hewan == null || state.isLoading || state.isDeleting ||
            state.deleteSucceeded
        ) return

        _uiState.update { it.copy(isDeleting = true, errorMessage = null) }

        launchRequest("Gagal menghapus hewan.") {
            repository.delete(id)
            _uiState.update {
                it.copy(hewan = null, isDeleting = false, deleteSucceeded = true)
            }
        }
    }

    private fun launchRequest(fallbackMessage: String, request: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                request()
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApiException) {
                showError(error.message ?: fallbackMessage)
            } catch (_: IOException) {
                showError("Tidak bisa terhubung ke server.")
            } catch (_: Exception) {
                showError(fallbackMessage)
            }
        }
    }

    private fun showError(message: String) {
        _uiState.update {
            it.copy(isLoading = false, isDeleting = false, errorMessage = message)
        }
    }

    companion object {
        fun factory(repository: HewanRepository, id: Int): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer { HewanDetailViewModel(repository, id) }
            }
        }
    }
}