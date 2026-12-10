package com.example.a0072_boardgameku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0072_boardgameku.ui.theme.AquaGreen
import com.example.a0072_boardgameku.ui.theme.Ocean
import com.example.a0072_boardgameku.viewmodel.DashboardViewModel

@Composable
fun HalamanDashboard(
    onBoardGameClick: () -> Unit = {},
    onPeminjamClick: () -> Unit = {},
    onPeminjamanClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    dashboardViewModel: DashboardViewModel = viewModel()
) {
    val uiState by dashboardViewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BoardGameKu",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                TextButton(
                    onClick = {
                        dashboardViewModel.showLogoutDialog()
                    }
                ) {
                    Text(
                        text = "Logout",
                        color = AquaGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Sapaan Admin
            Text(
                text = "Selamat Datang, Admin!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Kelola board game dan peminjaman Anda.",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.75f)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Menu Utama
            Text(
                text = "Menu Utama",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AquaGreen
            )

            Spacer(modifier = Modifier.height(12.dp))

            MenuDashboard(
                title = "Board Game",
                description = "Kelola data dan stok board game.",
                onClick = onBoardGameClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            MenuDashboard(
                title = "Peminjam",
                description = "Kelola data peminjam board game.",
                onClick = onPeminjamClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            MenuDashboard(
                title = "Peminjaman",
                description = "Kelola transaksi dan pengembalian.",
                onClick = onPeminjamanClick
            )
        }
    }

    // Popup Konfirmasi Logout
    if (uiState.showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                dashboardViewModel.dismissLogoutDialog()
            },
            title = {
                Text(
                    text = "Konfirmasi Logout",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin keluar dari aplikasi?",
                    color = Color.White
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dashboardViewModel.dismissLogoutDialog()
                        onLogoutClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AquaGreen,
                        contentColor = Ocean
                    )
                ) {
                    Text(
                        text = "Ya, Logout",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        dashboardViewModel.dismissLogoutDialog()
                    }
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
fun MenuDashboard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Ocean
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }

            Button(
                onClick = onClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AquaGreen,
                    contentColor = Ocean
                )
            ) {
                Text(
                    text = "Buka",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}