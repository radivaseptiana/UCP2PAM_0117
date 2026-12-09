package com.example.ternakku.ui.hewan.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.data.remote.dto.HewanRequest
import com.example.ternakku.data.repository.ApiException
import com.example.ternakku.data.repository.HewanRepository
import java.io.IOException
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val datePattern = Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}")

data class HewanFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val harga: String = "",
    val tanggalLahir: String = "",
    val status: String = "tersedia",
    val isReady: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveSucceeded: Boolean = false,
    val errorMessage: String? = null
)

class HewanFormViewModel(
    private val repository: HewanRepository,
    private val id: Int?
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanFormUiState(isReady = id == null))
    val uiState = _uiState.asStateFlow()

    init {
        if (id != null) load()
    }

    fun load() {
        val hewanId = id ?: return
        val state = _uiState.value
        if (state.isLoading || state.isSaving || state.isReady) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        launchRequest("Gagal memuat data hewan.") {
            val hewan = repository.getById(hewanId)
            _uiState.update {
                it.copy(
                    nama = hewan.nama,
                    jenis = hewan.jenis,
                    harga = hewan.harga.toString(),
                    tanggalLahir = hewan.tanggalLahir.orEmpty(),
                    status = hewan.status ?: "tersedia",
                    isReady = true,
                    isLoading = false
                )
            }
        }
    }

    fun setNama(value: String) {
        _uiState.update { it.copy(nama = value, errorMessage = null) }
    }

    fun setJenis(value: String) {
        _uiState.update { it.copy(jenis = value, errorMessage = null) }
    }

    fun setHarga(value: String) {
        _uiState.update { it.copy(harga = value, errorMessage = null) }
    }

    fun setTanggalLahir(value: String) {
        _uiState.update { it.copy(tanggalLahir = value, errorMessage = null) }
    }

    fun setStatus(value: String) {
        _uiState.update { it.copy(status = value, errorMessage = null) }
    }

    fun save() {
        val state = _uiState.value
        if (!state.isReady || state.isSaving || state.saveSucceeded) return

        val nama = state.nama.trim()
        val jenis = state.jenis.trim()
        if (nama.isEmpty() || jenis.isEmpty()) {
            showError("Nama dan jenis hewan wajib diisi.")
            return
        }

        val harga = state.harga.trim().toIntOrNull()
        if (harga == null || harga <= 0) {
            showError("Harga harus berupa bilangan bulat lebih dari 0.")
            return
        }

        val tanggalLahir = state.tanggalLahir.trim().takeIf { it.isNotEmpty() }
        if (tanggalLahir != null && !isValidDate(tanggalLahir)) {
            showError("Masukkan tanggal lahir yang valid dengan format YYYY-MM-DD.")
            return
        }

        val request = HewanRequest(
            nama = nama,
            jenis = jenis,
            harga = harga,
            tanggalLahir = tanggalLahir,
            status = state.status
        )

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        launchRequest("Gagal menyimpan data hewan.") {
            if (id == null) {
                repository.create(request)
            } else {
                repository.update(id, request)
            }

            _uiState.update { it.copy(isSaving = false, saveSucceeded = true) }
        }
    }

    private fun isValidDate(value: String): Boolean {
        if (!datePattern.matches(value)) return false

        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply {
            isLenient = false
        }

        return try {
            formatter.parse(value) != null
        } catch (_: ParseException) {
            false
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
            it.copy(isLoading = false, isSaving = false, errorMessage = message)
        }
    }

    companion object {
        fun factory(repository: HewanRepository, id: Int?): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer { HewanFormViewModel(repository, id) }
            }
        }
    }
}