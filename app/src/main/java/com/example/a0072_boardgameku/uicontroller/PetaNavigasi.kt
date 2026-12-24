package com.example.a0072_boardgameku.uicontroller

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.a0072_boardgameku.uicontroller.route.*
import com.example.a0072_boardgameku.view.*

@Composable
fun PetaNavigasi(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route
    ) {

        // LOGIN
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onRegisterClick = {
                    navController.navigate(DestinasiRegister.route)
                },
                onLoginSuccess = {
                    navController.navigate(DestinasiDashboard.route) {
                        popUpTo(DestinasiLogin.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // REGISTER
        composable(DestinasiRegister.route) {
            HalamanRegister(
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        // DASHBOARD
        composable(DestinasiDashboard.route) {
            HalamanDashboard(
                onBoardGameClick = {
                    navController.navigate(DestinasiBoardGame.route)
                },
                onPeminjamClick = {
                    navController.navigate(DestinasiPeminjam.route)
                },
                onPeminjamanClick = {
                    navController.navigate(DestinasiPeminjaman.route)
                },
                onLogoutClick = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiDashboard.route) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // BOARD GAME
        composable(DestinasiBoardGame.route) {
            HalamanBoardGame(
                onKembali = {
                    navController.popBackStack()
                }
            )
        }

        // PEMINJAM
        composable(DestinasiPeminjam.route) {
            HalamanPeminjam(
                onKembali = {
                    navController.popBackStack()
                }
            )
        }

        // PEMINJAMAN
        composable(DestinasiPeminjaman.route) {
            HalamanPeminjaman(
                onKembali = {
                    navController.popBackStack()
                }
            )
        }
    }
}