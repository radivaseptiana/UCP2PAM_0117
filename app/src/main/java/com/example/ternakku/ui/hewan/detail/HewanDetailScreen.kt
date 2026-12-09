package com.example.ternakku.ui.hewan.list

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
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanListUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val items: List<HewanDto> = emptyList(),
    val errorMessage: String? = null
) {
    val filteredItems: List<HewanDto>
        get() {
            val keyword = query.trim()
            if (keyword.isEmpty()) return items

            return items.filter { hewan ->
                hewan.nama.contains(keyword, ignoreCase = true) ||
                        hewan.jenis.contains(keyword, ignoreCase = true)
            }
        }
}

class HewanListViewModel(
    private val repository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanListUiState())
    val uiState = _uiState.asStateFlow()

    private var lastRefreshKey: Int? = null
    private var loadJob: Job? = null

    fun setQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun load(refreshKey: Int, force: Boolean = false) {
        if (!force && lastRefreshKey == refreshKey) return

        lastRefreshKey = refreshKey
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        loadJob = viewModelScope.launch {
            try {
                val items = repository.getAll()
                _uiState.update { it.copy(isLoading = false, items = items) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApiException) {
                showError(error.message ?: "Gagal memuat daftar hewan.")
            } catch (_: IOException) {
                showError("Tidak bisa terhubung ke server.")
            } catch (_: Exception) {
                showError("Terjadi kesalahan saat memuat daftar.")
            }
        }
    }

    private fun showError(message: String) {
        _uiState.update { it.copy(isLoading = false, errorMessage = message) }
    }

    companion object {
        fun factory(repository: HewanRepository): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer { HewanListViewModel(repository) }
            }
        }
    }
}