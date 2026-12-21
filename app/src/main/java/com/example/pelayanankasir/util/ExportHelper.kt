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

