package com.techflyers.compose.file.explorer.screen.viewer.pdf.core

import android.content.Context
import android.net.Uri
import com.artifex.mupdf.fitz.Context as FitzContext
import com.artifex.mupdf.fitz.Document
import com.artifex.mupdf.fitz.PDFDocument
import com.techflyers.compose.file.explorer.screen.viewer.document.core.PdfSecurityService
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Shared initialization, safe URI/file loading, and lifecycle helpers for the slim MuPDF Fitz engine.
 * Every native MuPDF handle wraps a C pointer, so callers should prefer [useDocument] / [usePdfDocument]
 * or explicitly call `destroy()` in `finally`.
 */
object MuPdfEngine {

    private val initLock = Any()

    @Volatile
    private var initialized = false

    fun ensureInit() {
        if (initialized) return
        synchronized(initLock) {
            if (!initialized) {
                FitzContext.init()
                initialized = true
            }
        }
    }

    /**
     * Opens a [Document] from [file]. Callers own the returned instance and must call `destroy()`.
     */
    fun openDocument(file: File): Document {
        ensureInit()
        return Document.openDocument(file.absolutePath)
    }

    /**
     * Opens a [Document] from [uri] (directly via path for `file://`, or via in-memory byte buffer
     * for `content://`). Callers own the returned instance and must call `destroy()`.
     */
    fun openDocument(context: Context, uri: Uri): Document {
        ensureInit()
        if (uri.scheme == "file") {
            val path = uri.path
            if (!path.isNullOrEmpty()) {
                val file = File(path)
                if (file.exists()) {
                    return Document.openDocument(file.absolutePath)
                }
            }
        }
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Unable to open PDF stream for $uri")
        return Document.openDocument(bytes, "application/pdf")
    }

    /**
     * Opens a [PDFDocument] from [uri]. Throws if the document is not a valid PDF, or is locked and [password] doesn't open it.
     */
    fun openPdfDocument(context: Context, uri: Uri, password: String? = null): PDFDocument {
        val doc = openDocument(context, uri)
        val pdf = doc.asPDF()
        if (pdf == null) {
            try { doc.destroy() } catch (_: Throwable) {}
            error("Document is not a PDF: $uri")
        }
        return unlocked(pdf, password)
    }

    /** Editing and saving a PDF that is still locked writes garbage, so refuse instead. */
    private fun unlocked(pdf: PDFDocument, password: String?): PDFDocument {
        if (pdf.needsPassword() && (password == null || !pdf.authenticatePassword(password))) {
            try { pdf.destroy() } catch (_: Throwable) {}
            throw PdfSecurityService.PasswordRequiredException()
        }
        return pdf
    }

    /**
     * Opens a [PDFDocument] from [file]. Throws if the document is not a valid PDF.
     */
    fun openPdfDocument(file: File): PDFDocument {
        val doc = openDocument(file)
        val pdf = doc.asPDF()
        if (pdf == null) {
            try { doc.destroy() } catch (_: Throwable) {}
            error("Document is not a PDF: ${file.name}")
        }
        return unlocked(pdf, null)
    }

    inline fun <T> useDocument(context: Context, uri: Uri, block: (Document) -> T): T {
        val doc = openDocument(context, uri)
        return try {
            block(doc)
        } finally {
            try { doc.destroy() } catch (_: Throwable) {}
        }
    }

    inline fun <T> useDocument(file: File, block: (Document) -> T): T {
        val doc = openDocument(file)
        return try {
            block(doc)
        } finally {
            try { doc.destroy() } catch (_: Throwable) {}
        }
    }

    inline fun <T> usePdfDocument(context: Context, uri: Uri, password: String? = null, block: (PDFDocument) -> T): T {
        val doc = openPdfDocument(context, uri, password)
        return try {
            block(doc)
        } finally {
            try { doc.destroy() } catch (_: Throwable) {}
        }
    }

    inline fun <T> usePdfDocument(file: File, block: (PDFDocument) -> T): T {
        val doc = openPdfDocument(file)
        return try {
            block(doc)
        } finally {
            try { doc.destroy() } catch (_: Throwable) {}
        }
    }

    /**
     * Parses standard PDF date strings such as `D:20250412153045+02'00'` or `D:20250412153045Z`.
     */
    fun parsePdfDate(raw: String?): Date? {
        val cleaned = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val body = cleaned.removePrefix("D:")
        val digits = buildString {
            for (ch in body) {
                if (ch.isDigit()) append(ch) else break
            }
        }
        if (digits.length < 4) return null
        val padded = digits.padEnd(14, '0').take(14)
        return runCatching {
            val fmt = SimpleDateFormat("yyyyMMddHHmmss", Locale.US).apply {
                val tzStart = digits.length
                val tzSpec = if (tzStart < body.length) body.substring(tzStart) else ""
                timeZone = parsePdfTimeZone(tzSpec)
            }
            fmt.parse(padded)
        }.getOrNull()
    }

    private fun parsePdfTimeZone(tzSpec: String): TimeZone {
        val t = tzSpec.trim()
        if (t.isEmpty() || t.startsWith("Z", ignoreCase = true)) {
            return TimeZone.getTimeZone("UTC")
        }
        val sign = when (t.firstOrNull()) {
            '+', '-' -> t.first()
            else -> return TimeZone.getDefault()
        }
        val nums = t.drop(1).replace("'", "")
        val hours = nums.take(2).padStart(2, '0')
        val mins = nums.drop(2).take(2).padEnd(2, '0')
        return TimeZone.getTimeZone("GMT$sign$hours:$mins")
    }
}
