package com.example.pelayanankasir.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.pelayanankasir.data.model.FinancialReportDto
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter

object ExportHelper {

    fun exportLaporanCsv(context: Context, report: FinancialReportDto): Result<File> {
        return try {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            if (!dir.exists()) dir.mkdirs()

            val fileName = "Laporan_Keuangan_${report.from}_sd_${report.to}.csv"
            val file = File(dir, fileName)

            FileWriter(file).use { writer ->
                writer.append("LAPORAN KEUANGAN WARUNG MAKAN\n")
                writer.append("Periode,${report.from} s/d ${report.to}\n\n")
                writer.append("RINGKASAN UTAMA,NOMINAL\n")
                writer.append("Total Penjualan,${report.totalSales.toLong()}\n")
                writer.append("Penjualan Tunai,${report.cashSales.toLong()}\n")
                writer.append("Penjualan Non-Tunai,${report.nonCashSales.toLong()}\n")
                writer.append("Total Pengeluaran,${report.totalExpenses.toLong()}\n")
                writer.append("Laba Bersih,${report.netProfit.toLong()}\n")
                writer.append("Jumlah Transaksi,${report.transactionCount}\n\n")

                writer.append("RINCIAN HARIAN\n")
                writer.append("Tanggal,Total Penjualan,Total Pengeluaran,Laba Bersih\n")
                report.dailyBreakdown.forEach { day ->
                    writer.append("${day.date},${day.totalSales.toLong()},${day.totalExpenses.toLong()},${day.netProfit.toLong()}\n")
                }

                writer.append("\nMENU TERLARIS\n")
                writer.append("Nama Menu,Jumlah Terjual,Omzet\n")
                report.topMenus.forEach { item ->
                    writer.append("\"${item.menuName}\",${item.totalQty},${item.totalRevenue.toLong()}\n")
                }
            }
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportLaporanPdf(context: Context, report: FinancialReportDto): Result<File> {
