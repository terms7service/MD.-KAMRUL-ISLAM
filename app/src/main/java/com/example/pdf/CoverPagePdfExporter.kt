package com.example.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.CoverLayoutTemplate
import com.example.data.CoverPageState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object CoverPagePdfExporter {

    private const val PAGE_WIDTH_PT = 595
    private const val PAGE_HEIGHT_PT = 842

    suspend fun generateShareablePdf(
        context: Context,
        state: CoverPageState,
        logoBitmap: Bitmap?
    ): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "shared_pdfs").apply { mkdirs() }
        dir.listFiles()?.forEach { file ->
            if (file.isFile && file.name.endsWith(".pdf")) {
                file.delete()
            }
        }

        val outFile = File(dir, "${state.pdfBaseName()}.pdf")
        FileOutputStream(outFile).use { stream ->
            writePdf(context, state, logoBitmap, stream)
        }

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
    }

    suspend fun writePdfToUri(
        context: Context,
        state: CoverPageState,
        logoBitmap: Bitmap?,
        destinationUri: Uri
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                writePdf(context, state, logoBitmap, out)
            } ?: return@withContext false
            true
        }.getOrDefault(false)
    }

    fun writePdf(
        context: Context,
        state: CoverPageState,
        logoBitmap: Bitmap?,
        outputStream: OutputStream
    ) {
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH_PT, PAGE_HEIGHT_PT, 1).create()
            val page = document.startPage(pageInfo)
            drawCoverPage(context, page.canvas, state, logoBitmap)
            document.finishPage(page)
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    fun buildShareIntent(context: Context, pdfUri: Uri, state: CoverPageState): Intent {
        val courseLine = listOf(state.courseCode.trim(), state.courseTitle.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" - ")
        val shareSubject = "${state.courseCode.trim().ifEmpty { "Cover Page" }} Cover Page"

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            putExtra(Intent.EXTRA_SUBJECT, shareSubject)
            if (courseLine.isNotEmpty()) {
                putExtra(Intent.EXTRA_TEXT, courseLine)
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share ${state.pdfBaseName()}.pdf")
    }

    fun printCoverPage(
        context: Context,
        state: CoverPageState,
        logoBitmap: Bitmap?,
        onError: (String) -> Unit
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            onError("Print service unavailable on this device")
            return
        }

        val jobName = state.pdfBaseName()
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onWriteCancelled()
                    return
                }
                try {
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        writePdf(context, state, logoBitmap, out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (t: Throwable) {
                    callback.onWriteFailed(t.message ?: "Failed to generate print document")
                }
            }
        }

        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        printManager.print(jobName, adapter, attributes)
    }

    private fun drawCoverPage(
        context: Context,
        canvas: Canvas,
        state: CoverPageState,
        logoBitmap: Bitmap?
    ) {
        val serifBase = runCatching {
            ResourcesCompat.getFont(context, R.font.libre_baskerville)
        }.getOrNull() ?: Typeface.SERIF
        val sansBase = runCatching {
            ResourcesCompat.getFont(context, R.font.plus_jakarta_sans)
        }.getOrNull() ?: Typeface.SANS_SERIF

        val fonts = CoverPagePdfLayouts.PdfFonts(
            serifRegular = Typeface.create(serifBase, Typeface.NORMAL),
            serifBold = Typeface.create(serifBase, Typeface.BOLD),
            sansBold = Typeface.create(sansBase, Typeface.BOLD)
        )
        val accent = state.accentTheme.primaryArgb.toInt()
        val accentTint = state.accentTheme.tintArgb.toInt()

        when (state.layoutTemplate) {
            CoverLayoutTemplate.CLASSIC_FRAME ->
                CoverPagePdfLayouts.drawClassicFrame(canvas, state, logoBitmap, accent, fonts)

            CoverLayoutTemplate.MODERN_SIDEBAR ->
                CoverPagePdfLayouts.drawModernSidebar(canvas, state, logoBitmap, accent, accentTint, fonts)

            CoverLayoutTemplate.MINIMAL_ACADEMIC ->
                CoverPagePdfLayouts.drawMinimalAcademic(canvas, state, logoBitmap, accent, fonts)

            CoverLayoutTemplate.ROYAL_BANNER ->
                CoverPagePdfLayouts.drawRoyalBanner(canvas, state, logoBitmap, accent, accentTint, fonts)

            CoverLayoutTemplate.GEOMETRIC_CARD ->
                CoverPagePdfLayouts.drawGeometricCard(canvas, state, logoBitmap, accent, accentTint, fonts)
        }
    }
}
