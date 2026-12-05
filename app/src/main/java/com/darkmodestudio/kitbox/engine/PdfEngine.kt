package com.darkmodestudio.kitbox.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility
import com.tom_roush.pdfbox.multipdf.Splitter
import com.tom_roush.pdfbox.pdmodel.PDDocument
import java.io.File

object PdfEngine {
    fun init(context: Context) {
        PDFBoxResourceLoader.init(context.applicationContext)
    }

    fun mergePdfs(context: Context, uris: List<Uri>, outName: String): Result<Uri> = runCatching {
        init(context)
        require(uris.size >= 2) { "Select at least 2 PDFs to merge" }
        val tempFiles = uris.mapIndexed { idx, uri ->
            File(context.cacheDir, "merge_in_$idx.pdf").apply {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    outputStream().use { input.copyTo(it) }
                } ?: error("Cannot read PDF #$idx")
            }
        }
        val mergedOut = File(context.cacheDir, "merged_out.pdf")
        val merger = PDFMergerUtility().apply {
            destinationFileName = mergedOut.absolutePath
            tempFiles.forEach { addSource(it) }
        }
        merger.mergeDocuments(null)
        val resultUri = ExportManager.saveToDownloads(context, outName, "application/pdf") { os ->
            mergedOut.inputStream().use { it.copyTo(os) }
        }.getOrThrow()
        tempFiles.forEach { it.delete() }
        mergedOut.delete()
        resultUri
    }

    fun splitPdf(
        context: Context,
        uri: Uri,
        startPage: Int,
        endPage: Int,
        outName: String
    ): Result<Uri> = runCatching {
        init(context)
        val doc = context.contentResolver.openInputStream(uri)?.use { PDDocument.load(it) }
            ?: error("Unable to open PDF")
        doc.use { source ->
            val safeStart = startPage.coerceIn(1, source.numberOfPages)
            val safeEnd = endPage.coerceIn(safeStart, source.numberOfPages)
            val splitter = Splitter().apply {
                setStartPage(safeStart)
                setEndPage(safeEnd)
                setSplitAtPage(safeEnd - safeStart + 1)
            }
            val splitDocs = splitter.split(source)
            val targetDoc = splitDocs.firstOrNull() ?: error("No pages extracted")
            val resultUri = ExportManager.saveToDownloads(context, outName, "application/pdf") { os ->
                targetDoc.save(os)
            }.getOrThrow()
            splitDocs.forEach { it.close() }
            resultUri
        }
    }

    fun compressPdf(context: Context, uri: Uri, scale: Float = 0.75f, outName: String): Result<Uri> =
        runCatching {
            val tempIn = File(context.cacheDir, "compress_in.pdf")
            context.contentResolver.openInputStream(uri)?.use { input ->
                tempIn.outputStream().use { input.copyTo(it) }
            } ?: error("Cannot read PDF")

            val pfd = ParcelFileDescriptor.open(tempIn, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            val outPdf = PdfDocument()

            renderer.use { r ->
                for (i in 0 until r.pageCount) {
                    val page = r.openPage(i)
                    val w = (page.width * scale).toInt().coerceAtLeast(200)
                    val h = (page.height * scale).toInt().coerceAtLeast(200)
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    Canvas(bmp).drawColor(Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()

                    val pageInfo = PdfDocument.PageInfo.Builder(w, h, i + 1).create()
                    val outPage = outPdf.startPage(pageInfo)
                    outPage.canvas.drawBitmap(bmp, 0f, 0f, null)
                    outPdf.finishPage(outPage)
                    bmp.recycle()
                }
            }
            pfd.close()
            tempIn.delete()

            val resultUri = ExportManager.saveToDownloads(context, outName, "application/pdf") { os ->
                outPdf.writeTo(os)
            }.getOrThrow()
            outPdf.close()
            resultUri
        }

    fun imagesToPdf(context: Context, uris: List<Uri>, outName: String): Result<Uri> = runCatching {
        require(uris.isNotEmpty()) { "Select at least 1 image" }
        val pdf = PdfDocument()
        uris.forEachIndexed { idx, uri ->
            val bmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            } ?: error("Cannot decode image #$idx")
            val pageInfo = PdfDocument.PageInfo.Builder(bmp.width, bmp.height, idx + 1).create()
            val page = pdf.startPage(pageInfo)
            page.canvas.drawBitmap(bmp, 0f, 0f, null)
            pdf.finishPage(page)
            bmp.recycle()
        }
        val resultUri = ExportManager.saveToDownloads(context, outName, "application/pdf") { os ->
            pdf.writeTo(os)
        }.getOrThrow()
        pdf.close()
        resultUri
    }
}
