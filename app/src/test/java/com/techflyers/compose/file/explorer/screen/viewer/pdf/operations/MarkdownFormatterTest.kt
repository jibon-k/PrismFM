package com.techflyers.compose.file.explorer.screen.viewer.pdf.operations

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownFormatterTest {

    /** Lines laid out top to bottom at 14 pt spacing; [gapBefore] adds extra space above a line. */
    private class Page {
        val lines = mutableListOf<PdfTextLine>()
        private var y = 50f
        fun line(text: String, size: Float = 10f, bold: Boolean = false, left: Float = 72f, gapBefore: Float = 0f) {
            y += gapBefore
            lines += PdfTextLine(text, size, bold, top = y, bottom = y + size, left = left)
            y += size + 4f
        }
    }

    private fun page(block: Page.() -> Unit) = Page().apply(block).lines

    @Test
    fun headingsListsAndParagraphs() {
        val md = MarkdownFormatter.format(listOf(page {
            line("Olympic Running", size = 20f)
            line("Introduction", size = 14f, gapBefore = 10f)
            line("The fastest times for women's and men's", gapBefore = 10f)
            line("track races, from 100m to 10000m.")
            line("• first point", gapBefore = 10f)
            line("• second point")
            line("1. numbered item", gapBefore = 10f)
        }))
        assertEquals(
            """
            # Olympic Running

            ## Introduction

            The fastest times for women's and men's track races, from 100m to 10000m.

            - first point
            - second point
            1. numbered item

            """.trimIndent(),
            md
        )
    }

    @Test
    fun hyphenatedWordsAreRejoined() {
        val md = MarkdownFormatter.format(listOf(page {
            line("an impor-")
            line("tant result")
        }))
        assertEquals("an important result\n", md)
    }

    @Test
    fun paragraphContinuesAcrossAPageBreak() {
        val md = MarkdownFormatter.format(listOf(
            page { line("this sentence runs over") },
            page { line("the page break.") }
        ))
        assertEquals("this sentence runs over the page break.\n", md)
    }

    @Test
    fun pageNumbersAndRunningHeadersAreDropped() {
        val pages = (1..4).map { n ->
            page {
                line("Chapter 2 · Time series")
                line("Body text on page $n.", gapBefore = 10f)
                line("Page $n of 4", gapBefore = 10f)
            }
        }
        val md = MarkdownFormatter.format(pages)
        assertFalse(md.contains("Chapter 2"))
        assertFalse(md.contains("of 4"))
        assertTrue(md.contains("Body text on page 3."))
    }

    @Test
    fun boldBodyLineAndMarkdownLookalikesAreHandled() {
        val md = MarkdownFormatter.format(listOf(page {
            line("Definition", bold = true)
            line("# not a heading", gapBefore = 10f)
            line("1999. A year, not a list", gapBefore = 10f)
        }))
        assertTrue(md, md.contains("**Definition**"))
        assertTrue(md, md.contains("\\# not a heading"))
        assertTrue(md, md.contains("1999\\. A year, not a list"))
    }

    @Test
    fun ocrBlocksBecomeParagraphs() {
        val md = MarkdownFormatter.format(listOf(listOf(PdfTextLine("First block."), PdfTextLine("Second block."))))
        assertEquals("First block.\n\nSecond block.\n", md)
    }
}
