package com.example.data.pdf

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.Class9Chapter
import com.example.data.model.Class9Subject
import java.io.File
import java.io.FileOutputStream

object OfflineCacheHelper {

    fun offlineDir(context: Context): File =
        File(context.filesDir, "offline_class9").apply { mkdirs() }

    fun adminPdfDir(context: Context): File =
        File(context.filesDir, "admin_pdfs").apply { mkdirs() }

    fun saveChapterOffline(context: Context, subject: Class9Subject, chapter: Class9Chapter): File {
        val pdfFile = KharePdfHelper.generateChapterPdf(context, subject, chapter)
        val offlinePdf = File(offlineDir(context), "${subject.id}_ch${chapter.number}.pdf")
        pdfFile.copyTo(offlinePdf, overwrite = true)
        return offlinePdf
    }

    fun removeChapterOffline(context: Context, subjectId: String, chapterNumber: Int) {
        val file = File(offlineDir(context), "${subjectId}_ch$chapterNumber.pdf")
        if (file.exists()) file.delete()
    }

    fun getOfflineChapterFile(context: Context, subjectId: String, chapterNumber: Int): File? {
        val file = File(offlineDir(context), "${subjectId}_ch$chapterNumber.pdf")
        return file.takeIf { it.exists() }
    }

    fun saveUploadedAdminPdf(context: Context, uri: Uri, titleSlug: String): String {
        val cleanSlug = titleSlug.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .ifBlank { "study_doc" }
            .take(40)
        val outFile = File(adminPdfDir(context), "${cleanSlug}_${System.currentTimeMillis()}.pdf")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        }
        return outFile.absolutePath
    }

    fun sharePlainText(context: Context, subjectTitle: String, textBody: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subjectTitle)
                putExtra(Intent.EXTRA_TEXT, textBody)
            }
            context.startActivity(Intent.createChooser(intent, "Share via"))
            true
        } catch (_: Exception) {
            false
        }
    }
}
