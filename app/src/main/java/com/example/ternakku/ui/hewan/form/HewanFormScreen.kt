package com.example.ternakku.ui.hewan.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.repository.HewanRepository

@Composable
fun HewanFormScreen(
    id: Int?,
    repository: HewanRepository,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val factory = remember(repository, id) {
        HewanFormViewModel.factory(repository, id)
    }
    val formViewModel: HewanFormViewModel = viewModel(factory = factory)
    val state by formViewModel.uiState.collectAsStateWithLifecycle()
    val canEdit = state.isReady && !state.isSaving && !state.saveSucceeded

    LaunchedEffect(state.saveSucceeded) {
        if (state.saveSucceeded) onSaved()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack, enabled = !state.isSaving) {
            Text("Kembali")
        }

        Text(
            text = if (id == null) "Tambah hewan" else "Edit hewan",
            style = MaterialTheme.typography.headlineSmall
        )

        if (state.isLoading || state.isSaving) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.errorMessage?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
        }

        if (state.isReady) {
            OutlinedTextField(
                value = state.nama,
                onValueChange = formViewModel::setNama,
                label = { Text("Nama hewan") },
                singleLine = true,
                enabled = canEdit,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.jenis,
                onValueChange = formViewModel::setJenis,
                label = { Text("Jenis hewan") },
                singleLine = true,
                enabled = canEdit,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.harga,
                onValueChange = formViewModel::setHarga,
                label = { Text("Harga (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                enabled = canEdit,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.tanggalLahir,
                onValueChange = formViewModel::setTanggalLahir,
                label = { Text("Tanggal lahir (opsional)") },
                placeholder = { Text("YYYY-MM-DD") },
                singleLine = true,
                enabled = canEdit,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("tersedia", "terjual").forEach { status ->
                    FilterChip(
                        selected = state.status == status,
                        onClick = { formViewModel.setStatus(status) },
                        label = { Text(status.replaceFirstChar { it.uppercaseChar() }) },
                        enabled = canEdit
                    )
                }
            }

            Button(
                onClick = formViewModel::save,
                enabled = canEdit,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.isSaving) "Menyimpan…" else "Simpan")
            }
        } else if (!state.isLoading && state.errorMessage != null) {
            TextButton(onClick = formViewModel::load) {
                Text("Coba lagi")
            }
        }
    }
}