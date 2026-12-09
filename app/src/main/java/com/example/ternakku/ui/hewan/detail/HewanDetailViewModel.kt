package com.example.ternakku.ui.hewan.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.repository.HewanRepository

@Composable
fun HewanDetailScreen(
    id: Int,
    repository: HewanRepository,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit
) {
    val factory = remember(repository, id) {
        HewanDetailViewModel.factory(repository, id)
    }
    val detailViewModel: HewanDetailViewModel = viewModel(factory = factory)
    val state by detailViewModel.uiState.collectAsStateWithLifecycle()
    val hewan = state.hewan

    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.deleteSucceeded) {
        if (state.deleteSucceeded) {
            onDeleted()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack, enabled = !state.isDeleting) {
            Text("Kembali")
        }

        Text("Detail hewan", style = MaterialTheme.typography.headlineSmall)

        if (state.isLoading || state.isDeleting) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.errorMessage?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
        }

        if (hewan != null) {
            Text(hewan.nama, style = MaterialTheme.typography.titleLarge)
            Text("Jenis · ${hewan.jenis}")
            Text("Harga · Rp${hewan.harga}")
            Text("Tanggal lahir · ${hewan.tanggalLahir ?: "Belum diisi"}")
            Text("Status · ${hewan.status ?: "Belum diisi"}")

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onEdit(hewan.id) },
                    enabled = !state.isDeleting
                ) {
                    Text("Edit")
                }

                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    enabled = !state.isDeleting
                ) {
                    Text("Hapus")
                }
            }
        } else if (!state.isLoading && state.errorMessage != null) {
            TextButton(onClick = detailViewModel::load) {
                Text("Coba lagi")
            }
        }
    }

    if (showDeleteDialog && hewan != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus hewan?") },
            text = { Text("${hewan.nama} akan dihapus dari daftar.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        detailViewModel.delete()
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}