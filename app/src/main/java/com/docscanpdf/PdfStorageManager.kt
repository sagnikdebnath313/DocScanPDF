package com.docscanpdf

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ScannedPdf(
    val file: File,
    val name: String,
    val sizeBytes: Long,
    val lastModified: Long
)

object PdfStorageManager {

    private fun getScansDir(context: Context): File {
        val dir = File(context.filesDir, "scans")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun listScans(context: Context): List<ScannedPdf> {
        return getScansDir(context)
            .listFiles { file -> file.isFile && file.extension.equals("pdf", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?.map {
                ScannedPdf(
                    file = it,
                    name = it.name,
                    sizeBytes = it.length(),
                    lastModified = it.lastModified()
                )
            }
            ?: emptyList()
    }

    fun saveFromUri(context: Context, sourceUri: Uri): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val destFile = File(getScansDir(context), "Scan_$timestamp.pdf")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: error("Unable to read scanned PDF from URI.")
        return destFile
    }

    fun renamePdf(context: Context, file: File, newBaseName: String): File? {
        val cleanName = newBaseName.trim().replace(Regex("[^a-zA-Z0-9._ -]"), "_")
        if (cleanName.isEmpty()) return null
        val finalName = if (cleanName.endsWith(".pdf", ignoreCase = true)) cleanName else "$cleanName.pdf"
        val target = File(getScansDir(context), finalName)
        if (target.exists()) return null
        return if (file.renameTo(target)) target else null
    }

    fun deletePdf(file: File): Boolean = file.delete()

    fun getShareableUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun exportToDownloads(context: Context, sourceFile: File): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, sourceFile.name)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/DocScanPDF")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    sourceFile.inputStream().use { it.copyTo(out) }
                } ?: return false
                true
            } else {
                @Suppress("DEPRECATION")
                val downloadsDir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "DocScanPDF"
                )
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val dest = File(downloadsDir, sourceFile.name)
                sourceFile.copyTo(dest, overwrite = true)
                true
            }
        } catch (_: Exception) {
            false
        }
    }
}
