package com.example.a0072_boardgameku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0072_boardgameku.modeldata.DataPeminjam
import com.example.a0072_boardgameku.ui.theme.AquaGreen
import com.example.a0072_boardgameku.ui.theme.DarkNavy
import com.example.a0072_boardgameku.ui.theme.Ocean
import com.example.a0072_boardgameku.viewmodel.PeminjamViewModel

@Composable
fun HalamanPeminjam(
    onKembali: () -> Unit = {},
    peminjamViewModel: PeminjamViewModel = viewModel()
) {
    val uiState by peminjamViewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkNavy
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // HEADER DAN TOMBOL TAMBAH
            item {
                Column {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Peminjam",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        TextButton(
                            onClick = onKembali
                        ) {
                            Text(
                                text = "Kembali",
                                color = AquaGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Kelola data peminjam board game.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.75f)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // TOMBOL TAMBAH
                    Button(
                        onClick = peminjamViewModel::bukaDialogTambah,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AquaGreen,
                            contentColor = DarkNavy
                        )
                    ) {
                        Text(
                            text = "+ Tambah Peminjam",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Daftar Peminjam (${uiState.daftarPeminjam.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AquaGreen
                    )
                }
            }

            // KONDISI DATA KOSONG
            if (uiState.daftarPeminjam.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada data peminjam.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
            } else {

                // DAFTAR PEMINJAM
                items(
                    items = uiState.daftarPeminjam,
                    key = { it.id_peminjam }
                ) { data ->

                    ItemPeminjam(
                        data = data,
                        onHapus = {
                            peminjamViewModel.bukaDialogHapus(
                                data.id_peminjam
                            )
                        }
                    )
                }
            }
        }
    }

    // POPUP TAMBAH PEMINJAM
    if (uiState.tampilDialogTambah) {
        AlertDialog(
            onDismissRequest = peminjamViewModel::tutupDialogTambah,
            title = {
                Text(
                    text = "Tambah Peminjam",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = uiState.namaPeminjam,
                        onValueChange = peminjamViewModel::onNamaPeminjamChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Nama Peminjam")
                        },
                        placeholder = {
                            Text("Masukkan nama peminjam")
                        },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = uiState.noTelpon,
                        onValueChange = peminjamViewModel::onNoTelponChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Nomor Telepon")
                        },
                        placeholder = {
                            Text("Masukkan nomor telepon")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone
                        )
                    )

                    if (uiState.pesan != null) {
                        Text(
                            text = uiState.pesan!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = peminjamViewModel::simpanPeminjam,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AquaGreen,
                        contentColor = DarkNavy
                    )
                ) {
                    Text(
                        text = "Simpan",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = peminjamViewModel::tutupDialogTambah
                ) {
                    Text(
                        text = "Batal",
                        color = AquaGreen
                    )
                }
            },
            containerColor = Ocean
        )
    }

    // POPUP KONFIRMASI HAPUS
    if (uiState.idHapus != null) {
        AlertDialog(
            onDismissRequest = peminjamViewModel::tutupDialogHapus,
            title = {
                Text(
                    text = "Hapus Peminjam",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin menghapus data peminjam ini?",
                    color = Color.White
                )
            },
            confirmButton = {
                Button(
                    onClick = peminjamViewModel::hapusPeminjam,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AquaGreen,
                        contentColor = DarkNavy
                    )
                ) {
                    Text(
                        text = "Ya, Hapus",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = peminjamViewModel::tutupDialogHapus
                ) {
                    Text(
                        text = "Batal",
                        color = AquaGreen
                    )
                }
            },
            containerColor = Ocean
        )
    }
}

@Composable
fun ItemPeminjam(
    data: DataPeminjam,
    onHapus: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Ocean
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = data.nama_peminjam,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = data.no_telpon,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.75f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onHapus,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Hapus Peminjam",
                    color = AquaGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}