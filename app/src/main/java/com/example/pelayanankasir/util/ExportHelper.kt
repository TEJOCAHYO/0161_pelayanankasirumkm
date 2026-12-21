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
        return try {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            if (!dir.exists()) dir.mkdirs()

            val fileName = "Laporan_Keuangan_${report.from}_sd_${report.to}.pdf"
            val file = File(dir, fileName)

            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Ukuran A4
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.parseColor("#0B6E4F")
                textSize = 18f
                isFakeBoldText = true
            }
            val headerPaint = Paint().apply {
                color = Color.BLACK
                textSize = 13f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 11f
            }
            val linePaint = Paint().apply {
                color = Color.LTGRAY
                strokeWidth = 1f
            }

            var y = 48f
            canvas.drawText("LAPORAN KEUANGAN WARUNG MAKAN", 40f, y, titlePaint)
            y += 22f
            canvas.drawText("Periode: ${FormatTanggal.formatIndo(report.from)} s/d ${FormatTanggal.formatIndo(report.to)}", 40f, y, bodyPaint)
            y += 14f
            canvas.drawLine(40f, y, 555f, y, linePaint)
            y += 24f

            canvas.drawText("1. Ringkasan Keuangan", 40f, y, headerPaint)
            y += 20f
            }