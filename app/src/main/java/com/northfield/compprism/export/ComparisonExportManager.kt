package com.northfield.compprism.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.compprism.domain.model.ComparisonMatrixSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

object ComparisonExportManager {

    private const val PNG_WIDTH = 1080
    private const val PNG_HEIGHT = 1350
    private const val PDF_WIDTH = 595
    private const val PDF_HEIGHT = 842

    suspend fun exportTextFile(
        context: Context,
        fileName: String,
        content: String,
    ): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    suspend fun exportComparisonPng(
        context: Context,
        summary: ComparisonMatrixSummary,
    ): Uri = withContext(Dispatchers.IO) {
        val bitmap = Bitmap.createBitmap(PNG_WIDTH, PNG_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawPngScorecard(canvas, summary)

        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "compprism_comparison.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    suspend fun exportExecutivePdf(
        context: Context,
        summary: ComparisonMatrixSummary,
    ): Uri = withContext(Dispatchers.IO) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PDF_WIDTH, PDF_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        drawPdfBriefing(page.canvas, summary)
        document.finishPage(page)

        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "compprism_executive_briefing.pdf")
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun launchShareIntent(context: Context, uri: Uri, mimeType: String, chooserTitle: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    private fun drawPngScorecard(canvas: Canvas, summary: ComparisonMatrixSummary) {
        val fmt = NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }
        canvas.drawColor(Color.parseColor("#0B0F19"))

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
            textSize = 48f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 26f
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#34D399")
            textSize = 30f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
        }
        val indigoBar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4338CA")
        }
        val mintBar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#059669")
        }

        canvas.drawText("CompPrism Executive Terminal", 64f, 96f, headerPaint)
        canvas.drawText("4-Year Net COLA-Adjusted Total Compensation", 64f, 140f, subPaint)

        val projections = summary.projections.take(4)
        val maxGross = (projections.maxOfOrNull { it.fourYearGrossTotal } ?: 1.0).coerceAtLeast(1.0)
        var y = 200f
        for (proj in projections) {
            val rect = RectF(64f, y, 1016f, y + 230f)
            canvas.drawRoundRect(rect, 24f, 24f, cardBg)

            val title = "${proj.offer.companyName} — ${proj.offer.roleTitle}"
            canvas.drawText(title, 96f, y + 54f, headerPaint.apply { textSize = 30f })
            val colaStr = proj.offer.colaIndex.toInt().toString()
            val taxStr = proj.offer.effectiveTaxRatePct.toInt().toString()
            canvas.drawText(
                "${proj.offer.cityName} (COLA $colaStr) · Tax $taxStr%",
                96f,
                y + 92f,
                subPaint.apply { textSize = 22f },
            )
            canvas.drawText(
                "4Y Real COLA Net: ${fmt.format(proj.fourYearColaNormalizedTotal)}",
                96f,
                y + 138f,
                accentPaint,
            )

            val barMaxW = 860f
            val netRatio = (proj.fourYearNetTotal / maxGross).toFloat().coerceIn(0.05f, 1f)
            val colaRatio = (proj.fourYearColaNormalizedTotal / maxGross).toFloat().coerceIn(0.05f, 1f)
            canvas.drawRoundRect(RectF(96f, y + 160f, 96f + barMaxW * netRatio, y + 180f), 8f, 8f, indigoBar)
            canvas.drawRoundRect(RectF(96f, y + 190f, 96f + barMaxW * colaRatio, y + 210f), 8f, 8f, mintBar)
            y += 260f
        }
    }

    private fun drawPdfBriefing(canvas: Canvas, summary: ComparisonMatrixSummary) {
        val fmt = NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 11f
        }
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 10f
            typeface = Typeface.MONOSPACE
        }

        canvas.drawText("CompPrism — Executive Total-Comp Briefing", 40f, 52f, titlePaint)
        canvas.drawText(
            "4-Year RSU Vesting, Marginal Tax Drag & COLA Purchasing Power Summary",
            40f,
            72f,
            bodyPaint,
        )

        var y = 108f
        for (proj in summary.projections.take(5)) {
            canvas.drawText(
                "${proj.offer.companyName} (${proj.offer.roleTitle}) — ${proj.offer.cityName}",
                40f,
                y,
                titlePaint.apply { textSize = 13f },
            )
            y += 18f
            val grossText = fmt.format(proj.fourYearGrossTotal)
            val netText = fmt.format(proj.fourYearNetTotal)
            val colaText = fmt.format(proj.fourYearColaNormalizedTotal)
            canvas.drawText(
                "4Y Gross: $grossText | 4Y Net: $netText | 4Y COLA Real: $colaText",
                40f,
                y,
                monoPaint,
            )
            y += 16f
            for (yr in proj.yearlyBreakdowns) {
                val baseTxt = fmt.format(yr.baseSalary)
                val bonusTxt = fmt.format(yr.bonusAmount)
                val rsuTxt = fmt.format(yr.rsuVestedAmount)
                val taxTxt = fmt.format(yr.estimatedTaxDrag)
                val colaYrTxt = fmt.format(yr.colaNormalizedPurchasingPower)
                canvas.drawText(
                    "  Y${yr.yearNumber}: Base $baseTxt  Bonus $bonusTxt  RSU $rsuTxt  Tax -$taxTxt  COLA $colaYrTxt",
                    40f,
                    y,
                    monoPaint,
                )
                y += 14f
            }
            y += 18f
        }
    }
}
