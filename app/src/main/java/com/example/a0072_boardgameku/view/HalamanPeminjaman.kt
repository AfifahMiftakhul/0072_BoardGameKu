package com.example.a0072_boardgameku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0072_boardgameku.modeldata.DataPeminjaman
import com.example.a0072_boardgameku.ui.theme.AquaGreen
import com.example.a0072_boardgameku.ui.theme.DarkNavy
import com.example.a0072_boardgameku.ui.theme.Ocean
import com.example.a0072_boardgameku.viewmodel.PeminjamanViewModel

@Composable
fun HalamanPeminjaman(
    onKembali: () -> Unit = {},
    peminjamanViewModel: PeminjamanViewModel = viewModel()
) {
    val uiState by peminjamanViewModel.uiState.collectAsState()

    // Board Game yang sedang dipilih
    val boardGameTerpilih = uiState.daftarBoardGame.firstOrNull {
        it.id_board_game == uiState.idBoardGameTerpilih
    }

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

            // HEADER
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Peminjaman",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        TextButton(onClick = onKembali) {
                            Text(
                                text = "Kembali",
                                color = AquaGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Kelola transaksi peminjaman dan pengembalian.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.75f)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // TOMBOL TAMBAH
                    Button(
                        onClick = peminjamanViewModel::bukaDialogTambah,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !uiState.isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AquaGreen,
                            contentColor = DarkNavy
                        )
                    ) {
                        Text(
                            text = "+ Tambah Peminjaman",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Daftar Peminjaman (${uiState.daftarPeminjaman.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AquaGreen
                    )
                }
            }

            // LOADING DATA
            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = AquaGreen
                        )
                    }
                }
            }

            // PESAN ERROR
            if (uiState.pesan != null && !uiState.tampilDialogTambah) {
                item {
                    Column {
                        Text(
                            text = uiState.pesan!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )

                        TextButton(
                            onClick = peminjamanViewModel::muatSemuaData
                        ) {
                            Text(
                                text = "Muat Ulang Data",
                                color = AquaGreen
                            )
                        }
                    }
                }
            }

            // KONDISI DAFTAR KOSONG
            if (
                !uiState.isLoading &&
                uiState.daftarPeminjaman.isEmpty() &&
                uiState.pesan == null
            ) {
                item {
                    Text(
                        text = "Belum ada transaksi peminjaman.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        color = Color.White.copy(alpha = 0.75f)
                    )
                }
            }

            // DAFTAR TRANSAKSI
            items(
                items = uiState.daftarPeminjaman,
                key = { it.id_peminjaman }
            ) { data ->

                ItemPeminjaman(
                    data = data,

                    namaPeminjam = data.peminjam?.nama_peminjam
                        ?: uiState.daftarPeminjam.firstOrNull {
                            it.id_peminjam == data.id_peminjam
                        }?.nama_peminjam
                        ?: "Peminjam tidak ditemukan",

                    namaBoardGame = data.board_game?.nama_games
                        ?: uiState.daftarBoardGame.firstOrNull {
                            it.id_board_game == data.id_board_game
                        }?.nama_games
                        ?: "Board Game tidak ditemukan",

                    onKembalikan = {
                        peminjamanViewModel.bukaDialogPengembalian(
                            data.id_peminjaman
                        )
                    }
                )
            }
        }
    }

    // POPUP TAMBAH PEMINJAMAN
    if (uiState.tampilDialogTambah) {

        var peminjamTerbuka by remember {
            mutableStateOf(false)
        }

        var boardGameTerbuka by remember {
            mutableStateOf(false)
        }

        AlertDialog(
            onDismissRequest = peminjamanViewModel::tutupDialogTambah,
            title = {
                Text(
                    text = "Tambah Peminjaman",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    // PILIH PEMINJAM
                    Text(
                        text = "Peminjam",
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )

                    Box {
                        OutlinedButton(
                            onClick = {
                                peminjamTerbuka = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !uiState.isLoading &&
                                    uiState.daftarPeminjam.isNotEmpty(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = uiState.daftarPeminjam.firstOrNull {
                                    it.id_peminjam == uiState.idPeminjamTerpilih
                                }?.nama_peminjam ?: "Pilih Peminjam",
                                color = Color.White
                            )
                        }

                        DropdownMenu(
                            expanded = peminjamTerbuka,
                            onDismissRequest = {
                                peminjamTerbuka = false
                            },
                            containerColor = Ocean
                        ) {
                            uiState.daftarPeminjam.forEach { peminjam ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = peminjam.nama_peminjam,
                                                color = Color.White
                                            )

                                            Text(
                                                text = peminjam.no_telpon,
                                                fontSize = 12.sp,
                                                color = Color.White.copy(
                                                    alpha = 0.7f
                                                )
                                            )
                                        }
                                    },
                                    onClick = {
                                        peminjamanViewModel.pilihPeminjam(
                                            peminjam.id_peminjam
                                        )
                                        peminjamTerbuka = false
                                    }
                                )
                            }
                        }
                    }

                    if (
                        !uiState.isLoading &&
                        uiState.daftarPeminjam.isEmpty()
                    ) {
                        Text(
                            text = "Belum ada data Peminjam. Tambahkan melalui menu Peminjam.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    // PILIH BOARD GAME
                    Text(
                        text = "Board Game",
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )

                    Box {
                        OutlinedButton(
                            onClick = {
                                boardGameTerbuka = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !uiState.isLoading &&
                                    uiState.daftarBoardGame.any { it.stok > 0 },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = boardGameTerpilih?.nama_games
                                    ?: "Pilih Board Game",
                                color = Color.White
                            )
                        }

                        DropdownMenu(
                            expanded = boardGameTerbuka,
                            onDismissRequest = {
                                boardGameTerbuka = false
                            },
                            containerColor = Ocean
                        ) {
                            uiState.daftarBoardGame.forEach { game ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = game.nama_games,
                                                color = Color.White
                                            )

                                            Text(
                                                text = "Stok tersedia: ${game.stok}",
                                                fontSize = 12.sp,
                                                color = Color.White.copy(
                                                    alpha = 0.7f
                                                )
                                            )
                                        }
                                    },
                                    enabled = game.stok > 0,
                                    onClick = {
                                        peminjamanViewModel.pilihBoardGame(
                                            game.id_board_game
                                        )
                                        boardGameTerbuka = false
                                    }
                                )
                            }
                        }
                    }

                    if (
                        !uiState.isLoading &&
                        uiState.daftarBoardGame.isEmpty()
                    ) {
                        Text(
                            text = "Belum ada data Board Game. Tambahkan melalui menu Board Game.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    // INFORMASI STOK DAN BATAS MAKSIMAL
                    if (boardGameTerpilih != null) {
                        Text(
                            text = "Stok tersedia: ${boardGameTerpilih.stok} unit",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )

                        Text(
                            text = "Maksimal peminjaman: ${boardGameTerpilih.stok} unit",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AquaGreen
                        )
                    } else {
                        Text(
                            text = "Pilih Board Game untuk melihat stok dan batas maksimal peminjaman.",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }

                    // JUMLAH PEMINJAMAN
                    OutlinedTextField(
                        value = uiState.jumlah,
                        onValueChange = peminjamanViewModel::onJumlahChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Jumlah")
                        },
                        placeholder = {
                            Text("Masukkan jumlah pinjaman")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        enabled = !uiState.isLoading &&
                                !uiState.isSaving,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            disabledTextColor = Color.White.copy(alpha = 0.5f),
                            focusedBorderColor = AquaGreen,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.6f),
                            focusedLabelColor = AquaGreen,
                            unfocusedLabelColor = Color.White,
                            focusedPlaceholderColor = Color.White.copy(alpha = 0.6f),
                            unfocusedPlaceholderColor = Color.White.copy(alpha = 0.6f),
                            cursorColor = AquaGreen
                        )
                    )

                    // TANGGAL OTOMATIS
                    Text(
                        text = "Tanggal pinjam akan dicatat otomatis oleh sistem saat transaksi disimpan.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )

                    // PESAN VALIDASI
                    if (uiState.pesan != null) {
                        Text(
                            text = uiState.pesan!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    if (uiState.isLoading) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = AquaGreen
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = peminjamanViewModel::tambahPeminjaman,
                    enabled = !uiState.isSaving && !uiState.isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AquaGreen,
                        contentColor = DarkNavy
                    )
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            color = DarkNavy,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Simpan",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = peminjamanViewModel::tutupDialogTambah,
                    enabled = !uiState.isSaving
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

    // POPUP KONFIRMASI PENGEMBALIAN
    if (uiState.idPengembalian != null) {
        AlertDialog(
            onDismissRequest = {
                peminjamanViewModel.tutupDialogPengembalian()
            },
            title = {
                Text(
                    text = "Konfirmasi Pengembalian",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin board game ini sudah dikembalikan?",
                    color = Color.White
                )
            },
            confirmButton = {
                Button(
                    onClick = peminjamanViewModel::konfirmasiPengembalian,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AquaGreen,
                        contentColor = DarkNavy
                    )
                ) {
                    Text(
                        text = "Ya, Kembalikan",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = peminjamanViewModel::tutupDialogPengembalian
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
fun ItemPeminjaman(
    data: DataPeminjaman,
    namaPeminjam: String,
    namaBoardGame: String,
    onKembalikan: () -> Unit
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
                text = "Transaksi #${data.id_peminjaman}",
                fontSize = 12.sp,
                color = AquaGreen
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = namaPeminjam,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = namaBoardGame,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.85f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Jumlah: ${data.jumlah}",
                color = Color.White
            )

            Text(
                text = "Tanggal pinjam: ${data.tanggal_pinjam.substringBefore("T")}",
                color = Color.White.copy(alpha = 0.85f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (data.status_pengembalian) {
                Text(
                    text = "Sudah dikembalikan",
                    color = AquaGreen,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Tanggal kembali: ${
                        data.tanggal_kembali?.substringBefore("T") ?: "-"
                    }",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            } else {
                Text(
                    text = "Belum dikembalikan",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onKembalikan,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AquaGreen,
                        contentColor = DarkNavy
                    )
                ) {
                    Text(
                        text = "Kembalikan",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}