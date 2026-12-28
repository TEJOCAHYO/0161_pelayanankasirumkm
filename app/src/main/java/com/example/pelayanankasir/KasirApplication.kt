package com.example.pelayanankasir

import android.app.Application
import com.example.pelayanankasir.data.local.TokenManager
import com.example.pelayanankasir.data.network.RetrofitClient
import com.example.pelayanankasir.data.repository.AuthRepository
import com.example.pelayanankasir.data.repository.KategoriMenuRepository
import com.example.pelayanankasir.data.repository.KategoriPengeluaranRepository
import com.example.pelayanankasir.data.repository.LaporanRepository
import com.example.pelayanankasir.data.repository.MenuRepository
import com.example.pelayanankasir.data.repository.PengeluaranRepository
import com.example.pelayanankasir.data.repository.TransaksiRepository
import com.example.pelayanankasir.data.repository.TutupKasRepository
import com.example.pelayanankasir.data.repository.UserRepository

class KasirApplication : Application() {

    lateinit var tokenManager: TokenManager
        private set

    lateinit var authRepository: AuthRepository
        private set
    lateinit var userRepository: UserRepository
        private set
    lateinit var kategoriMenuRepository: KategoriMenuRepository
        private set
    lateinit var menuRepository: MenuRepository
        private set
    lateinit var transaksiRepository: TransaksiRepository
        private set
    lateinit var kategoriPengeluaranRepository: KategoriPengeluaranRepository
        private set
    lateinit var pengeluaranRepository: PengeluaranRepository
        private set
    lateinit var tutupKasRepository: TutupKasRepository
        private set
    lateinit var laporanRepository: LaporanRepository
        private set

    override fun onCreate() {
        super.onCreate()
        tokenManager = TokenManager(applicationContext)
        val apiService = RetrofitClient.getApiService(tokenManager)

        authRepository = AuthRepository(apiService, tokenManager)
        userRepository = UserRepository(apiService)
        kategoriMenuRepository = KategoriMenuRepository(apiService)
        menuRepository = MenuRepository(apiService)
        transaksiRepository = TransaksiRepository(apiService)
        kategoriPengeluaranRepository = KategoriPengeluaranRepository(apiService)
        pengeluaranRepository = PengeluaranRepository(apiService)
        tutupKasRepository = TutupKasRepository(apiService)
        laporanRepository = LaporanRepository(apiService)
    }
}

