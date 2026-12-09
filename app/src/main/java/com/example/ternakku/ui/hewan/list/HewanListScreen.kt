package com.example.ternakku.ui.hewan.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.repository.HewanRepository

@Composable
fun HewanListScreen(
    repository: HewanRepository,
    refreshKey: Int,
    onDetail: (Int) -> Unit,
    onTambah: () -> Unit,
    onLogout: () -> Unit
) {
    val factory = remember(repository) { HewanListViewModel.factory(repository) }
    val listViewModel: HewanListViewModel = viewModel(factory = factory)
    val state by listViewModel.uiState.collectAsStateWithLifecycle()
    val visibleHewan = state.filteredItems
    val errorMessage = state.errorMessage

    LaunchedEffect(refreshKey) {
        listViewModel.load(refreshKey)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Daftar hewan", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onLogout) { Text("Keluar") }
        }

        OutlinedTextField(
            value = state.query,
            onValueChange = listViewModel::setQuery,
            label = { Text("Cari nama atau jenis") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = onTambah) {
            Text("Tambah hewan")
        }

        when {
            state.isLoading -> {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            errorMessage != null -> {
                Text(errorMessage, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { listViewModel.load(refreshKey, force = true) }) {
                    Text("Coba lagi")
                }
            }

            visibleHewan.isEmpty() -> {
                Text(
                    if (state.query.isBlank()) "Belum ada data hewan."
                    else "Hewan yang kamu cari tidak ditemukan."
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visibleHewan, key = { it.id }) { hewan ->
                        OutlinedCard(
                            onClick = { onDetail(hewan.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(hewan.nama, style = MaterialTheme.typography.titleMedium)
                                Text("${hewan.jenis} · Rp${hewan.harga}")
                                hewan.status?.let { Text(it) }
                            }
                        }
                    }
                }
            }
        }
    }
}