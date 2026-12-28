package com.example.pelayanankasir.util

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class ReminderWorker(
    private val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        tampilkanNotifikasi(
            "Pengingat Kasir Warung",
            "Jangan lupa lakukan Tutup Kas harian dan cadangkan data secara berkala."
        )
        return Result.success()
    }

    private fun tampilkanNotifikasi(judul: String, pesan: String) {
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "pengingat_warung_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Pengingat Operasional", NotificationManager.IMPORTANCE_DEFAULT)
            manager.createNotificationChannel(channel)
        }
        val notif = NotificationCompat.Builder(appContext, channelId)
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle(judul)
            .setContentText(pesan)
            .setAutoCancel(true)
            .build()
        manager.notify(1001, notif)
    }

    companion object {
        fun jadwalkanPengingatHarian(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "pengingat_tutup_kas",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
