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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0072_boardgameku.modeldata.DataBoardGame
import com.example.a0072_boardgameku.viewmodel.BoardGameViewModel

@Composable
fun HalamanBoardGame(
    onKembali: () -> Unit = {},
    boardGameViewModel: BoardGameViewModel = viewModel()
) {
    val uiState by boardGameViewModel.uiState.collectAsState()

    val daftarTampil = uiState.daftarBoardGame.filter {
        it.nama_games.contains(
            uiState.pencarian,
            ignoreCase = true
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold { innerPadding ->

            // Seluruh halaman menggunakan satu LazyColumn
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // HEADER DAN KONTROL HALAMAN
                item {
                    Column {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Board Game",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )

                            TextButton(
                                onClick = onKembali
                            ) {
                                Text("Kembali")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Kelola daftar dan stok board game Anda.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Pencarian
                        OutlinedTextField(
                            value = uiState.pencarian,
                            onValueChange = boardGameViewModel::onPencarianChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text("Cari Board Game")
                            },
                            placeholder = {
                                Text("Masukkan nama board game")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Tombol Tambah
                        Button(
                            onClick = boardGameViewModel::bukaDialogTambah,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("+  Tambah Board Game")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Daftar Board Game (${daftarTampil.size})",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // KONDISI KETIKA DATA KOSONG
                if (daftarTampil.isEmpty()) {
                    item {
                        Text(
                            text = if (uiState.pencarian.isBlank()) {
                                "Belum ada data Board Game."
                            } else {
                                "Board Game tidak ditemukan."
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {

                    // DAFTAR BOARD GAME
                    items(
                        items = daftarTampil,
                        key = { it.id_board_game }
                    ) { data ->

                        ItemBoardGame(
                            data = data,
                            onEdit = {
                                boardGameViewModel.bukaDialogEdit(data)
                            },
                            onHapus = {
                                boardGameViewModel.bukaDialogHapus(
                                    data.id_board_game
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    // POPUP TAMBAH DAN EDIT
    if (uiState.tampilDialog) {
        AlertDialog(
            onDismissRequest = boardGameViewModel::tutupDialog,
            title = {
                Text(
                    if (uiState.idEdit == null) {
                        "Tambah Board Game"
                    } else {
                        "Edit Board Game"
                    }
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.namaGames,
                        onValueChange = boardGameViewModel::onNamaGamesChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Nama Board Game")
                        },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = uiState.stok,
                        onValueChange = boardGameViewModel::onStokChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Stok")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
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
                    onClick = boardGameViewModel::simpanBoardGame
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = boardGameViewModel::tutupDialog
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // POPUP HAPUS
    if (uiState.idHapus != null) {
        AlertDialog(
            onDismissRequest = boardGameViewModel::tutupDialogHapus,
            title = {
                Text("Hapus Board Game")
            },
            text = {
                Text("Apakah Anda yakin ingin menghapus Board Game ini?")
            },
            confirmButton = {
                Button(
                    onClick = boardGameViewModel::hapusBoardGame
                ) {
                    Text("Ya, Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = boardGameViewModel::tutupDialogHapus
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun ItemBoardGame(
    data: DataBoardGame,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = data.nama_games,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Stok tersedia: ${data.stok}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Edit")
                }

                Button(
                    onClick = onHapus,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Hapus")
                }
            }
        }
    }
}