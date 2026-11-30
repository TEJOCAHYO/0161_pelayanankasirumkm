package com.example.pelayanankasir.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pelayanankasir.KasirApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(kasirApplication().authRepository)
        }
        initializer {
            BerandaViewModel(
                authRepository = kasirApplication().authRepository,
                tutupKasRepository = kasirApplication().tutupKasRepository,
                laporanRepository = kasirApplication().laporanRepository
            )
        }
        initializer {
            MenuViewModel(
                menuRepository = kasirApplication().menuRepository,
                kategoriMenuRepository = kasirApplication().kategoriMenuRepository
            )
        }
        initializer {
            TransaksiViewModel(
                transaksiRepository = kasirApplication().transaksiRepository,
                menuRepository = kasirApplication().menuRepository
            )
        }
        initializer {
            PengeluaranViewModel(
                pengeluaranRepository = kasirApplication().pengeluaranRepository,
                kategoriPengeluaranRepository = kasirApplication().kategoriPengeluaranRepository
            )
        }
        initializer {
            TutupKasViewModel(kasirApplication().tutupKasRepository)
        }
        initializer {
            LaporanViewModel(kasirApplication().laporanRepository)
        }
        initializer {
            PengaturanViewModel(
                authRepository = kasirApplication().authRepository,
                userRepository = kasirApplication().userRepository,
                laporanRepository = kasirApplication().laporanRepository
            )
        }
    }
}

fun CreationExtras.kasirApplication(): KasirApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KasirApplication)