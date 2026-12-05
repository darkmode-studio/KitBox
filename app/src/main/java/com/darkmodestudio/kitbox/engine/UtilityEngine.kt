package com.darkmodestudio.kitbox.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlin.math.roundToInt

object UtilityEngine {
    fun generateQrBitmap(content: String, sizePx: Int = 512): Result<Bitmap> = runCatching {
        require(content.isNotBlank()) { "Enter text or URL for QR" }
        val matrix = MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        bmp
    }

    fun createInvoicePdf(
        context: Context,
        businessName: String,
        clientName: String,
        itemDesc: String,
        amountText: String,
        outName: String
    ): Result<Uri> = runCatching {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 24f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 14f
        }
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 2f
        }

        canvas.drawText("INVOICE", 48f, 72f, titlePaint)
        canvas.drawText("From: $businessName", 48f, 116f, bodyPaint)
        canvas.drawText("Bill To: $clientName", 48f, 142f, bodyPaint)
        canvas.drawLine(48f, 168f, 547f, 168f, linePaint)
        canvas.drawText("Description", 48f, 200f, titlePaint.apply { textSize = 14f })
        canvas.drawText("Amount", 450f, 200f, titlePaint)
        canvas.drawText(itemDesc, 48f, 232f, bodyPaint)
        canvas.drawText(amountText, 450f, 232f, bodyPaint)
        canvas.drawLine(48f, 260f, 547f, 260f, linePaint)
        canvas.drawText("Total: $amountText", 420f, 294f, titlePaint.apply { textSize = 16f })

        pdf.finishPage(page)
        val uri = ExportManager.saveToDownloads(context, outName, "application/pdf") { os ->
            pdf.writeTo(os)
        }.getOrThrow()
        pdf.close()
        uri
    }

    fun hexToRgbHsl(hexInput: String): Result<String> = runCatching {
        val clean = hexInput.trim().removePrefix("#")
        val colorInt = Color.parseColor("#$clean")
        val r = Color.red(colorInt)
        val g = Color.green(colorInt)
        val b = Color.blue(colorInt)
        val rf = r / 255f
        val gf = g / 255f
        val bf = b / 255f
        val max = maxOf(rf, gf, bf)
        val min = minOf(rf, gf, bf)
        val l = (max + min) / 2f
        val d = max - min
        val s = if (d == 0f) 0f else d / (1f - kotlin.math.abs(2f * l - 1f))
        val h = when {
            d == 0f -> 0f
            max == rf -> 60f * (((gf - bf) / d) % 6f)
            max == gf -> 60f * (((bf - rf) / d) + 2f)
            else -> 60f * (((rf - gf) / d) + 4f)
        }.let { if (it < 0f) it + 360f else it }

        "RGB($r, $g, $b)  |  HSL(${h.roundToInt()}°, ${(s * 100).roundToInt()}%, ${(l * 100).roundToInt()}%)"
    }
}
