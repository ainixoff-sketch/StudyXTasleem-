package com.example.data.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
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
import com.example.data.model.Class9Chapter
import com.example.data.model.Class9SamplePaper
import com.example.data.model.Class9Subject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object KharePdfHelper {

    private const val PAGE_WIDTH = 595 // A4 ~72dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f

    fun generateChapterPdf(
        context: Context,
        subject: Class9Subject,
        chapter: Class9Chapter
    ): File {
        val lines = buildList {
            add("KHARE ${subject.name.uppercase()} • CLASS 9 NCERT (2026–27)")
            add("${subject.textbookTitle}")
            add("")
            add("CHAPTER ${chapter.number}: ${chapter.title.uppercase()}")
            add("")
            add("1. CHAPTER SUMMARY")
            add(chapter.summary)
            add("")
            if (chapter.teachingLesson.isNotBlank()) {
                add("2. CONCEPT TEACHING GUIDE")
                addAll(chapter.teachingLesson.split("\n"))
                add("")
            }
            if (chapter.solvedExample.isNotBlank()) {
                add("3. SOLVED STEP-BY-STEP EXAMPLE")
                addAll(chapter.solvedExample.split("\n"))
                add("")
            }
            if (chapter.keyPoints.isNotEmpty()) {
                add("4. KEY NCERT POINTS")
                chapter.keyPoints.forEachIndexed { idx, pt ->
                    add("• ${idx + 1}. $pt")
                }
                add("")
            }
            if (chapter.formulas.isNotEmpty()) {
                add("5. IMPORTANT FORMULAS & RULES")
                chapter.formulas.forEach { f -> add("  - $f") }
                add("")
            }
            add("6. NCERT QUESTIONS & STEP-BY-STEP SOLUTIONS")
            chapter.questions.forEachIndexed { idx, q ->
                add("")
                add("Q${idx + 1} [${q.referenceTag} | ${q.type.label} | ${q.marks}M]: ${q.question}")
                add("Solution:")
                addAll(q.solution.split("\n"))
            }
        }
        val safeName = "khare_${subject.id}_ch${chapter.number}"
        return writePdfDocument(
            context = context,
            fileBaseName = safeName,
            headerTitle = "Khare ${subject.name} — Class 9 NCERT (2026–27)",
            bodyLines = lines
        )
    }

    fun generateSamplePaperPdf(
        context: Context,
        paper: Class9SamplePaper
    ): File {
        val lines = buildList {
            add("KHARE ${paper.subjectName.uppercase()} • SAMPLE PAPER (${paper.session})")
            add(paper.title)
            add("Max Marks: ${paper.totalMarks}   |   Duration: ${paper.duration}")
            add("")
            add("GENERAL INSTRUCTIONS:")
            paper.instructions.forEach { add("• $it") }
            add("")
            add("QUESTIONS & MARKING SCHEME SOLUTIONS:")
            paper.questions.forEach { q ->
                add("")
                add("${q.qNumber} (${q.sectionLabel}) [${q.marks} Marks]:")
                addAll(q.question.split("\n"))
                q.options.forEachIndexed { idx, opt ->
                    add("   (${('A' + idx)}) $opt")
                }
                add("Marking Scheme Solution:")
                addAll(q.solution.split("\n"))
            }
        }
        val safeName = "khare_paper_${paper.id}"
        return writePdfDocument(
            context = context,
            fileBaseName = safeName,
            headerTitle = "Khare ${paper.subjectName} — Sample Paper ${paper.session}",
            bodyLines = lines
        )
    }

    fun renderPdfPages(pdfFile: File): List<Bitmap> {
        val bitmaps = mutableListOf<Bitmap>()
        var descriptor: ParcelFileDescriptor? = null
        var renderer: PdfRenderer? = null
        try {
            descriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(descriptor)
            for (i in 0 until renderer.pageCount) {
                val page = renderer.openPage(i)
                val bitmap = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                bitmaps.add(bitmap)
            }
        } finally {
            try {
                renderer?.close()
            } catch (_: Exception) {
            }
            try {
                descriptor?.close()
            } catch (_: Exception) {
            }
        }
        return bitmaps
    }

    fun sharePdf(context: Context, pdfFile: File, title: String): Boolean {
        return try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share or Save Class 9 PDF"))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun printOrSavePdf(context: Context, pdfFile: File, jobName: String): Boolean {
        return try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
            val adapter = object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder(pdfFile.name)
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .build()
                    callback?.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    if (destination == null) {
                        callback?.onWriteFailed("Invalid output descriptor")
                        return
                    }
                    try {
                        FileInputStream(pdfFile).use { input ->
                            FileOutputStream(destination.fileDescriptor).use { output ->
                                input.copyTo(output)
                            }
                        }
                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.localizedMessage ?: "Failed to write PDF")
                    }
                }
            }
            printManager.print(jobName, adapter, null)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openOfficialNcertPortal(context: Context): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://ncert.nic.in/textbook.php"))
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun writePdfDocument(
        context: Context,
        fileBaseName: String,
        headerTitle: String,
        bodyLines: List<String>
    ): File {
        val dir = File(context.cacheDir, "khare_pdfs").apply { mkdirs() }
        val safeBase = fileBaseName.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(64).ifBlank { "khare_class9" }
        val outFile = File(dir, "$safeBase.pdf")

        val document = PdfDocument()
        val headerPaint = Paint().apply {
            color = Color.rgb(0, 120, 150)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val titlePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 10.5f
            typeface = Typeface.DEFAULT
            isAntiAlias = true
        }
        val rulePaint = Paint().apply {
            color = Color.rgb(0, 180, 216)
            strokeWidth = 1.5f
        }

        val maxLineWidth = PAGE_WIDTH - (MARGIN * 2)
        val wrappedLines = mutableListOf<Pair<String, Boolean>>()
        bodyLines.forEach { rawLine ->
            val isHeading = rawLine.startsWith("KHARE ") ||
                rawLine.startsWith("CHAPTER ") ||
                rawLine.matches(Regex("^\\d+\\.\\s+.*")) ||
                rawLine.startsWith("Q") && rawLine.contains("]:") ||
                rawLine.startsWith("GENERAL INSTRUCTIONS") ||
                rawLine.startsWith("QUESTIONS & MARKING")
            if (rawLine.isBlank()) {
                wrappedLines.add("" to false)
            } else {
                val paint = if (isHeading) titlePaint else bodyPaint
                wrapParagraph(rawLine, paint, maxLineWidth).forEach { wLine ->
                    wrappedLines.add(wLine to isHeading)
                }
            }
        }

        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas

        fun drawHeader(c: Canvas, num: Int) {
            c.drawColor(Color.WHITE)
            c.drawText(headerTitle, MARGIN, 28f, headerPaint)
            c.drawText("Page $num", PAGE_WIDTH - MARGIN - 40f, 28f, headerPaint)
            c.drawLine(MARGIN, 34f, PAGE_WIDTH - MARGIN, 34f, rulePaint)
        }

        drawHeader(canvas, pageNumber)
        var y = 56f

        wrappedLines.forEach { (line, isHeading) ->
            val step = if (line.isBlank()) 9f else if (isHeading) 17f else 15f
            if (y + step > PAGE_HEIGHT - MARGIN) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                drawHeader(canvas, pageNumber)
                y = 56f
            }
            if (line.isNotBlank()) {
                canvas.drawText(line, MARGIN, y, if (isHeading) titlePaint else bodyPaint)
            }
            y += step
        }

        document.finishPage(page)
        FileOutputStream(outFile).use { fos ->
            document.writeTo(fos)
        }
        document.close()
        return outFile
    }

    private fun wrapParagraph(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                if (current.isNotEmpty()) current.append(' ')
                current.append(word)
            } else {
                if (current.isNotEmpty()) {
                    lines.add(current.toString())
                    current = StringBuilder(word)
                } else {
                    lines.add(word)
                }
            }
        }
        if (current.isNotEmpty()) {
            lines.add(current.toString())
        }
        return lines
    }
}
