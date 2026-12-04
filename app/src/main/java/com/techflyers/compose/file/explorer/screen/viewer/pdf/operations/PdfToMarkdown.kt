package com.techflyers.compose.file.explorer.screen.viewer.pdf.operations

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.techflyers.compose.file.explorer.screen.main.tab.files.search.ai.MlKitOcrEngine
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

/**
 * PDF to Markdown. PDFBox gives each line's font size and weight, which [MarkdownFormatter] turns into
 * headings, lists and paragraphs; pages without a text layer (scans) are OCR'd block by block.
 */
object PdfToMarkdown {

    /** @throws com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException for a locked PDF */
    suspend fun convert(context: Context, uri: Uri, onProgress: (done: Int, total: Int) -> Unit): String =
        withContext(Dispatchers.IO) {
            PDFBoxResourceLoader.init(context.applicationContext)
            val pages = ArrayList<List<PdfTextLine>>()
            // A local file is read in place; a content:// stream has to be loaded whole.
            val document = uri.path?.takeIf { uri.scheme == "file" }?.let { PDDocument.load(File(it)) }
                ?: context.contentResolver.openInputStream(uri)?.use { PDDocument.load(it) }
                ?: error("Unable to read PDF")
            document.use { doc ->
                val total = doc.numberOfPages
                var scans: ScanReader? = null
                try {
                    for (index in 0 until total) {
                        currentCoroutineContext().ensureActive()
                        var lines = LineStripper(index).linesOf(doc)
                        if (lines.sumOf { it.text.trim().length } < MIN_TEXT_LAYER) {
                            val reader = scans ?: ScanReader(context, uri).also { scans = it }
                            reader.blocks(index)?.let { blocks -> lines = blocks.map { PdfTextLine(it) } }
                        }
                        pages += lines
                        withContext(Dispatchers.Main) { onProgress(index + 1, total) }
                    }
                } finally {
                    scans?.close()
                }
            }
            MarkdownFormatter.format(pages)
        }

    private const val MIN_TEXT_LAYER = 20

    /** OCR for pages that are images; opened only if the PDF has such pages. */
    private class ScanReader(context: Context, uri: Uri) {
        private val pfd: ParcelFileDescriptor? = runCatching { context.contentResolver.openFileDescriptor(uri, "r") }.getOrNull()
        private val renderer = pfd?.let { runCatching { PdfRenderer(it) }.getOrNull() }
        private val ocr = MlKitOcrEngine()

        suspend fun blocks(index: Int): List<String>? {
            val renderer = renderer ?: return null
            return try {
                renderer.openPage(index).use { ocr.recognizePageBlocks(it) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        }

        fun close() {
            ocr.close()
            renderer?.close()
            pfd?.close()
        }
    }

    /** Collects one page's lines, keeping the positions and fonts PDFBox reports for each character. */
    private class LineStripper(pageIndex: Int) : PDFTextStripper() {
        private val lines = ArrayList<PdfTextLine>()
        private val text = StringBuilder()
        private val positions = ArrayList<TextPosition>()
        private var separatorPending = false
        private val cellEdges = ArrayList<Float>() // end and start x at each column break

        init {
            sortByPosition = true
            startPage = pageIndex + 1
            endPage = pageIndex + 1
        }

        fun linesOf(doc: PDDocument): List<PdfTextLine> {
            runCatching { getText(doc) }
            emitLine()
            return lines
        }

        override fun writeString(string: String, textPositions: MutableList<TextPosition>) {
            if (separatorPending) {
                separatorPending = false
                val last = positions.lastOrNull()
                val next = textPositions.firstOrNull()
                // A gap over 0.8 em is a column break (word spaces are about 0.25 em, table cells can sit under 1 em apart); the formatter turns runs of them into tables.
                val columnGap = last != null && next != null &&
                    next.xDirAdj - (last.xDirAdj + last.widthDirAdj) > size(last) * 0.8f
                if (columnGap) cellEdges += listOf(last!!.xDirAdj + last.widthDirAdj, next!!.xDirAdj)
                text.append(if (columnGap) '\t' else ' ')
            }
            text.append(string)
            positions += textPositions
        }

        override fun writeWordSeparator() {
            separatorPending = true
        }

        override fun writeLineSeparator() = emitLine()

        private fun emitLine() {
            val line = text.toString().trim()
            if (line.isNotEmpty() && positions.isNotEmpty()) {
                val sizes = positions.map { size(it) }.sorted()
                lines += PdfTextLine(
                    text = line,
                    fontSize = sizes[sizes.size / 2],
                    bold = positions.count(::isBold) >= positions.size * 0.8,
                    mono = positions.count(::isMono) >= positions.size * 0.8,
                    top = positions.minOf { it.yDirAdj - it.heightDir },
                    bottom = positions.maxOf { it.yDirAdj },
                    left = positions.minOf { it.xDirAdj },
                    cellCenters = if (cellEdges.isEmpty()) emptyList() else
                        (listOf(positions.first().xDirAdj) + cellEdges + (positions.last().let { it.xDirAdj + it.widthDirAdj }))
                            .chunked(2) { (start, end) -> (start + end) / 2 }
                )
            }
            text.setLength(0)
            positions.clear()
            cellEdges.clear()
            separatorPending = false
        }

        private fun size(tp: TextPosition): Float {
            val pt = tp.fontSizeInPt
            return if (pt.isFinite() && pt > 0.5f) pt else tp.yScale.coerceAtLeast(1f)
        }

        private fun isMono(tp: TextPosition): Boolean {
            val font = tp.font ?: return false
            val name = font.name.orEmpty().lowercase()
            return font.fontDescriptor?.isFixedPitch == true ||
                listOf("mono", "courier", "consol", "menlo", "code").any { it in name }
        }

        private fun isBold(tp: TextPosition): Boolean {
            val font = tp.font ?: return false
            val name = font.name.orEmpty().lowercase()
            val descriptor = font.fontDescriptor
            return "bold" in name || "black" in name || "heavy" in name || "semibold" in name ||
                descriptor?.isForceBold == true || (descriptor?.fontWeight ?: 0f) >= 600f
        }
    }
}
