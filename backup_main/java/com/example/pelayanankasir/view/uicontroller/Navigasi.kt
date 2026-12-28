package com.example.pelayanankasir.view.uicontroller

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pelayanankasir.data.model.MenuDto
import com.example.pelayanankasir.view.auth.LoginScreen
import com.example.pelayanankasir.view.auth.RegisterScreen
import com.example.pelayanankasir.view.beranda.BerandaScreen
import com.example.pelayanankasir.view.laporan.LaporanScreen
import com.example.pelayanankasir.view.menu.DaftarMenuScreen
import com.example.pelayanankasir.view.menu.FormMenuScreen
import com.example.pelayanankasir.view.menu.KategoriMenuScreen
import com.example.pelayanankasir.view.pengaturan.BantuanScreen
import com.example.pelayanankasir.view.pengaturan.KelolaKasirScreen
import com.example.pelayanankasir.view.pengaturan.LogAktivitasScreen
import com.example.pelayanankasir.view.pengaturan.PengaturanScreen
import com.example.pelayanankasir.view.pengeluaran.FormPengeluaranScreen
import com.example.pelayanankasir.view.pengeluaran.KategoriPengeluaranScreen
import com.example.pelayanankasir.view.pengeluaran.PengeluaranScreen
import com.example.pelayanankasir.view.transaksi.KasirScreen
import com.example.pelayanankasir.view.transaksi.RiwayatTransaksiScreen
import com.example.pelayanankasir.view.transaksi.StrukScreen
import com.example.pelayanankasir.view.tutupkas.TutupKasScreen
import com.example.pelayanankasir.viewmodel.AppViewModelProvider
import com.example.pelayanankasir.viewmodel.AuthViewModel

object Rute {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val BERANDA = "beranda"
    const val KASIR = "kasir"
    const val RIWAYAT = "riwayat"
    const val STRUK = "struk/{trxId}"
    const val MENU = "menu"
    const val FORM_MENU = "form_menu"
    const val KATEGORI_MENU = "kategori_menu"
    const val PENGELUARAN = "pengeluaran"
    const val FORM_PENGELUARAN = "form_pengeluaran"
    const val KATEGORI_PENGELUARAN = "kategori_pengeluaran"
    const val TUTUP_KAS = "tutup_kas"
    const val LAPORAN = "laporan"
    const val PENGATURAN = "pengaturan"
    const val KELOLA_KASIR = "kelola_kasir"
    const val LOG_AKTIVITAS = "log_aktivitas"
    const val BANTUAN = "bantuan"
}

@Composable
fun NavigasiUtama() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val session by authViewModel.sessionState.collectAsState()
    var selectedMenuForEdit by remember { mutableStateOf<MenuDto?>(null) }

    val startDestination = if (session.isLoggedIn) Rute.BERANDA else Rute.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Rute.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Rute.BERANDA) {
                        popUpTo(Rute.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Rute.REGISTER) }
            )
        }

        composable(Rute.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Rute.BERANDA) {
                        popUpTo(Rute.LOGIN) { inclusive = true }
                    }
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        composable(Rute.BERANDA) {
            BerandaScreen(
                onNavigateKasir = { navController.navigate(Rute.KASIR) },
                onNavigateRiwayat = { navController.navigate(Rute.RIWAYAT) },
                onNavigateMenu = { navController.navigate(Rute.MENU) },
                onNavigatePengeluaran = {
                    if (session.isPemilik) navController.navigate(Rute.PENGELUARAN)
                },
                onNavigateTutupKas = {
                    if (session.isPemilik) navController.navigate(Rute.TUTUP_KAS)
                },
                onNavigateLaporan = {
                    if (session.isPemilik) navController.navigate(Rute.LAPORAN)
                },
                onNavigatePengaturan = { navController.navigate(Rute.PENGATURAN) }
            )
        }

        composable(Rute.KASIR) {
            KasirScreen(
                onBack = { navController.popBackStack() },
                onTransactionCreated = { trx ->
                    navController.navigate("struk/${trx.id}") {
                        popUpTo(Rute.KASIR) { inclusive = true }
                    }
                }
            )
        }

        composable(Rute.RIWAYAT) {
            RiwayatTransaksiScreen(
                onBack = { navController.popBackStack() },
                onSelectTransaction = { trxId -> navController.navigate("struk/$trxId") }
            )
        }

        composable(
            route = Rute.STRUK,
            arguments = listOf(navArgument("trxId") { type = NavType.LongType })
        ) { backStackEntry ->
            val trxId = backStackEntry.arguments?.getLong("trxId") ?: 0L
            StrukScreen(
                transactionId = trxId,
                isPemilik = session.isPemilik,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Rute.MENU) {
            DaftarMenuScreen(
                isPemilik = session.isPemilik,
                onBack = { navController.popBackStack() },
                onNavigateTambahMenu = {
                    if (session.isPemilik) {
                        selectedMenuForEdit = null
                        navController.navigate(Rute.FORM_MENU)
                    }
                },
                onNavigateEditMenu = { menu ->
                    if (session.isPemilik) {
                        selectedMenuForEdit = menu
                        navController.navigate(Rute.FORM_MENU)
                    }
                },
                onNavigateKategoriMenu = {
                    if (session.isPemilik) navController.navigate(Rute.KATEGORI_MENU)
                }
            )
        }

        composable(Rute.FORM_MENU) {
            if (session.isPemilik) {
                FormMenuScreen(
                    existingMenu = selectedMenuForEdit,
                    onBack = { navController.popBackStack() }
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Rute.KATEGORI_MENU) {
            if (session.isPemilik) {
                KategoriMenuScreen(onBack = { navController.popBackStack() })
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Rute.PENGELUARAN) {
            if (session.isPemilik) {
                PengeluaranScreen(
                    isPemilik = session.isPemilik,
                    onBack = { navController.popBackStack() },
                    onNavigateTambahPengeluaran = { navController.navigate(Rute.FORM_PENGELUARAN) },
                    onNavigateKategoriPengeluaran = { navController.navigate(Rute.KATEGORI_PENGELUARAN) }
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Rute.FORM_PENGELUARAN) {
            if (session.isPemilik) {
                FormPengeluaranScreen(onBack = { navController.popBackStack() })
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Rute.KATEGORI_PENGELUARAN) {
            if (session.isPemilik) {
                KategoriPengeluaranScreen(onBack = { navController.popBackStack() })
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Rute.TUTUP_KAS) {
            if (session.isPemilik) {
                TutupKasScreen(
                    isPemilik = session.isPemilik,
                    onBack = { navController.popBackStack() }
                )
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Rute.LAPORAN) {
            if (session.isPemilik) {
                LaporanScreen(onBack = { navController.popBackStack() })
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Rute.PENGATURAN) {
            PengaturanScreen(
                onBack = { navController.popBackStack() },
                onNavigateKelolaKasir = { navController.navigate(Rute.KELOLA_KASIR) },
                onNavigateLogAktivitas = { navController.navigate(Rute.LOG_AKTIVITAS) },
                onNavigateBantuan = { navController.navigate(Rute.BANTUAN) },
                onLoggedOut = {
                    navController.navigate(Rute.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Rute.KELOLA_KASIR) {
            if (session.isPemilik) {
                KelolaKasirScreen(onBack = { navController.popBackStack() })
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Rute.LOG_AKTIVITAS) {
            if (session.isPemilik) {
                LogAktivitasScreen(onBack = { navController.popBackStack() })
            } else {
                LaunchedEffect(Unit) { navController.popBackStack() }
            }
        }

        composable(Rute.BANTUAN) {
            BantuanScreen(onBack = { navController.popBackStack() })
        }
    }
}