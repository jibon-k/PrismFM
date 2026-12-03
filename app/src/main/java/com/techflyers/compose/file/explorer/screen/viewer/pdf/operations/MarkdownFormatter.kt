package com.techflyers.compose.file.explorer.screen.viewer.pdf.operations

import kotlin.math.roundToInt

/**
 * One line of PDF text with what the PDF says about its look. Positions are in page points from the top.
 * [fontSize] is 0 for OCR'd text, which has no font information; each OCR'd line is a whole text block.
 */
data class PdfTextLine(
    val text: String,
    val fontSize: Float = 0f,
    val bold: Boolean = false,
    val top: Float = 0f,
    val bottom: Float = 0f,
    val left: Float = 0f
)

/**
 * Turns PDF text lines into Markdown: bigger fonts become headings, bullet and numbered lines become
 * lists, lines are joined into paragraphs (re-joining hyphenated words), and page numbers and running
 * headers/footers are dropped. Tables and images are not reconstructed.
 */
object MarkdownFormatter {

    private val bulletRegex = Regex("""^[•◦▪▫●○■□–·∙‣⁃]\s*""")
    private val numberedRegex = Regex("""^\d{1,3}[.)]\s+""")
    // What CommonMark would read as an ordered-list marker at the start of a paragraph.
    private val listMarkerLookalike = Regex("""^(\d{1,9})([.)])(\s)""")
    private val pageNumberRegex = Regex("""^(page\s*)?\d{1,4}(\s*(of|/)\s*\d{1,4})?$""", RegexOption.IGNORE_CASE)
    private val sentenceEnd = Regex("""[.!?:;"”)\]]$""")

    fun format(pages: List<List<PdfTextLine>>): String {
        val cleaned = removeRunningHeaders(pages.map { page -> page.filter { it.text.isNotBlank() && !isPageNumber(it.text) } })
        val all = cleaned.flatten()
        val body = bodySize(all)
        val headingLevels = headingLevels(all, body)

        val out = StringBuilder()
        var paragraph = StringBuilder()
        var inList = false

        fun flush() {
            if (paragraph.isNotEmpty()) {
                out.append(paragraph).append("\n\n")
                paragraph = StringBuilder()
            }
            inList = false
        }

        for ((pageIndex, page) in cleaned.withIndex()) {
            var prev: PdfTextLine? = null
            for (line in page) {
                val text = line.text.trim()
                val level = headingLevels[sizeKey(line.fontSize)]
                val bullet = bulletRegex.find(text)
                val numbered = numberedRegex.find(text)

                when {
                    level != null && text.length <= 120 -> {
                        flush()
                        out.append("#".repeat(level)).append(' ').append(text).append("\n\n")
                    }
                    bullet != null || (numbered != null && startsBlock(prev, line)) -> {
                        // Consecutive items make one tight list.
                        if (inList && paragraph.isNotEmpty()) {
                            out.append(paragraph).append('\n')
                            paragraph = StringBuilder()
                        } else {
                            flush()
                        }
                        paragraph.append(if (bullet != null) "- " + text.substring(bullet.range.last + 1) else text)
                        inList = true
                    }
                    paragraph.isNotEmpty() && !startsBlock(prev, line) -> {
                        // List items continue on lines indented under the item text.
                        if (inList && prev != null && line.left < prev.left - 2f && line.fontSize > 0f) {
                            flush()
                            paragraph.append(escape(styled(text, line, body)))
                        } else {
                            appendJoined(paragraph, text)
                        }
                    }
                    else -> {
                        // A paragraph that runs over a page break continues if it didn't end a sentence.
                        val continues = prev == null && pageIndex > 0 && paragraph.isNotEmpty() &&
                            !sentenceEnd.containsMatchIn(paragraph) && text.first().isLowerCase()
                        if (continues) appendJoined(paragraph, text) else {
                            flush()
                            paragraph.append(escape(styled(text, line, body)))
                        }
                    }
                }
                prev = line
            }
            // Keep a paragraph open across the page break; [continues] above decides whether it joins.
            if (paragraph.isNotEmpty() && (sentenceEnd.containsMatchIn(paragraph) || inList)) flush()
        }
        flush()
        return out.toString().trimEnd() + "\n"
    }

    /** True if [line] starts a new block: a vertical gap bigger than a normal line spacing, or a font change. */
    private fun startsBlock(prev: PdfTextLine?, line: PdfTextLine): Boolean {
        if (prev == null || line.fontSize == 0f || prev.fontSize == 0f) return true
        val height = (prev.bottom - prev.top).coerceAtLeast(prev.fontSize)
        val gap = line.top - prev.bottom
        return gap > height * 0.7f || gap < -height * 2 || sizeKey(line.fontSize) != sizeKey(prev.fontSize) || line.bold != prev.bold
    }

    private fun appendJoined(paragraph: StringBuilder, text: String) {
        val last = paragraph.lastOrNull()
        if (last == '-' && paragraph.length >= 2 && paragraph[paragraph.length - 2].isLetter() && text.first().isLowerCase()) {
            paragraph.setLength(paragraph.length - 1)
            paragraph.append(text)
        } else {
            paragraph.append(' ').append(text)
        }
    }

    // Bold only for a whole line set in bold body text, which is usually a run-in subheading.
    private fun styled(text: String, line: PdfTextLine, body: Float) =
        if (line.bold && line.fontSize > 0f && sizeKey(line.fontSize) == sizeKey(body)) "**$text**" else text

    /** Stops body text that happens to start with Markdown syntax from turning into a heading, quote or list. */
    private fun escape(text: String) = when {
        text.startsWith("**") -> text
        text.first() in "#>+-*=" -> "\\$text"
        listMarkerLookalike.containsMatchIn(text) -> text.replaceFirst(listMarkerLookalike, "$1\\\\$2$3")
        else -> text
    }

    private fun isPageNumber(text: String) = pageNumberRegex.matches(text.trim())

    private fun sizeKey(size: Float) = (size * 2).roundToInt()

    /** The most common font size by amount of text: the body text. */
    private fun bodySize(lines: List<PdfTextLine>): Float =
        lines.filter { it.fontSize > 0f }
            .groupBy { sizeKey(it.fontSize) }
            .maxByOrNull { (_, group) -> group.sumOf { it.text.length } }
            ?.key?.div(2f) ?: 0f

    /** Font sizes clearly bigger than the body, largest first, as heading levels 1–3. */
    private fun headingLevels(lines: List<PdfTextLine>, body: Float): Map<Int, Int> {
        if (body <= 0f) return emptyMap()
        return lines.filter { it.fontSize >= body * 1.15f && it.text.trim().length <= 120 }
            .map { sizeKey(it.fontSize) }
            .distinct()
            .sortedDescending()
            .withIndex()
            .associate { (index, key) -> key to minOf(index + 1, 3) }
    }

    /**
     * Drops lines repeated at the top or bottom of most pages (running headers and footers).
     * Page numbers are removed before this, so lines are compared exactly.
     */
    private fun removeRunningHeaders(pages: List<List<PdfTextLine>>): List<List<PdfTextLine>> {
        if (pages.size < 3) return pages
        fun key(line: PdfTextLine) = line.text.trim().lowercase()
        val edges = pages.flatMap { page -> (page.take(2) + page.takeLast(2)).map(::key).distinct() }
        val repeated = edges.groupingBy { it }.eachCount().filterValues { it >= pages.size / 2 + 1 }.keys
        if (repeated.isEmpty()) return pages
        return pages.map { page ->
            page.filterIndexed { index, line ->
                val atEdge = index < 2 || index >= page.size - 2
                !(atEdge && key(line) in repeated)
            }
        }
    }
}
