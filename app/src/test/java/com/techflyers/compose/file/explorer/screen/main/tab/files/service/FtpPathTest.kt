package com.techflyers.compose.file.explorer.screen.main.tab.files.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.nio.file.Files

class FtpPathTest {

    private val home = Files.createTempDirectory("ftp_home").toFile().canonicalFile
    private fun resolve(currentDir: String, path: String) = FtpSession.resolveInside(home.path, currentDir, path)

    @Test
    fun pathsInsideHomeResolve() {
        assertEquals(home.path, resolve("/", ""))
        assertEquals(File(home, "a/b.txt").path, resolve("/", "a/b.txt"))
        assertEquals(File(home, "a/b.txt").path, resolve("/a", "b.txt"))
        assertEquals(File(home, "x").path, resolve("/a", "../x"))
    }

    @Test
    fun pathsLeavingHomeAreRefused() {
        assertNull(resolve("/", "../DCIM"))
        assertNull(resolve("/a", "../../etc"))
        assertNull(resolve("/", "/../../"))
        // Sibling folder whose name starts with the home folder's name.
        assertNull(resolve("/", "../${home.name}2/secret"))
    }
}
