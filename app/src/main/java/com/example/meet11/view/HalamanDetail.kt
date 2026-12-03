package com.example.meet11.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.meet11.modeldata.DataSiswa
import com.example.meet11.viewmodel.DetailViewModel
import com.example.meet11.viewmodel.StatusUIDetail
import com.example.meet11.viewmodel.provider.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailSiswaScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.statusUIDetail
    val sedangMenghapus = viewModel.sedangMenghapus
    val context = LocalContext.current

    var tampilDialogHapus by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = "Detail Data Siswa") },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navigateToEditItem(viewModel.idSiswa) }
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Data Siswa"
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val state = uiState) {
                is StatusUIDetail.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is StatusUIDetail.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = "Gagal memuat detail siswa")
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.getSatuSiswa() }) {
                            Text(text = "Coba Lagi")
                        }
                    }
                }

                is StatusUIDetail.Success -> {
                    BodyDetailSiswa(
                        siswa = state.satusiswa,
                        sedangMenghapus = sedangMenghapus,
                        onDeleteClick = { tampilDialogHapus = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (tampilDialogHapus) {
        AlertDialog(
            onDismissRequest = {
                if (!sedangMenghapus) tampilDialogHapus = false
            },
            title = { Text(text = "Konfirmasi Hapus") },
            text = { Text(text = "Apakah Anda yakin ingin menghapus data?") },
            confirmButton = {
                TextButton(
                    enabled = !sedangMenghapus,
                    onClick = {
                        tampilDialogHapus = false
                        viewModel.hapusSatuSiswa { berhasil ->
                            if (berhasil) {
                                Toast.makeText(
                                    context,
                                    "Data berhasil dihapus",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navigateBack()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Gagal menghapus data siswa",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                ) {
                    Text(
                        text = if (sedangMenghapus) "Menghapus..." else "Hapus",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !sedangMenghapus,
                    onClick = { tampilDialogHapus = false }
                ) {
                    Text(text = "Batal")
                }
            }
        )
    }
}

@Composable
private fun BodyDetailSiswa(
    siswa: DataSiswa,
    sedangMenghapus: Boolean,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailRowItem(label = "Nama", value = siswa.nama)
                DetailRowItem(label = "Alamat", value = siswa.alamat)
                DetailRowItem(label = "Telepon", value = siswa.telpon)
            }
        }

        OutlinedButton(
            onClick = onDeleteClick,
            enabled = !sedangMenghapus,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (sedangMenghapus) "Menghapus..." else "Hapus",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun DetailRowItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}