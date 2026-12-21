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
            val summaryRows = listOf(
                "Total Penjualan" to CurrencyFormatter.formatRupiah(report.totalSales),
                "Penjualan Tunai" to CurrencyFormatter.formatRupiah(report.cashSales),
                "Penjualan Non-Tunai" to CurrencyFormatter.formatRupiah(report.nonCashSales),
                "Total Pengeluaran" to CurrencyFormatter.formatRupiah(report.totalExpenses),
                "Laba Bersih" to CurrencyFormatter.formatRupiah(report.netProfit),
                "Jumlah Transaksi" to "${report.transactionCount} Transaksi"
            )
            summaryRows.forEach { (label, value) ->
                canvas.drawText(label, 48f, y, bodyPaint)
                canvas.drawText(value, 320f, y, headerPaint)
                y += 18f
            }

            y += 16f
            canvas.drawLine(40f, y, 555f, y, linePaint)
            y += 24f

            canvas.drawText("2. Menu Terlaris", 40f, y, headerPaint)
            y += 20f
            if (report.topMenus.isEmpty()) {
                canvas.drawText("- Tidak ada data penjualan menu pada periode ini -", 48f, y, bodyPaint)
                y += 18f
            } else {
                report.topMenus.take(10).forEachIndexed { idx, menu ->
                    canvas.drawText("${idx + 1}. ${menu.menuName} (${menu.totalQty} porsi)", 48f, y, bodyPaint)
                    canvas.drawText(CurrencyFormatter.formatRupiah(menu.totalRevenue), 360f, y, bodyPaint)
                    y += 18f
                }
            }

            y += 16f
            canvas.drawLine(40f, y, 555f, y, linePaint)
            y += 24f

            canvas.drawText("3. Rincian Harian", 40f, y, headerPaint)
            y += 20f
            report.dailyBreakdown.take(14).forEach { day ->
                val line = "${FormatTanggal.formatIndo(day.date)} | Masuk: ${CurrencyFormatter.formatRupiah(day.totalSales)} | Keluar: ${CurrencyFormatter.formatRupiah(day.totalExpenses)} | Bersih: ${CurrencyFormatter.formatRupiah(day.netProfit)}"
                canvas.drawText(line, 48f, y, bodyPaint)
                y += 16f
            }

            pdfDocument.finishPage(page)
            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan / Simpan Laporan"))
    }
}