package com.techflyers.compose.file.explorer.screen.main.tab.files.service.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class LanRemoteClientPathTest {
    private fun conn(host: String, rootPath: String = "/", port: Int = 445) =
        NetworkConnectionModel(
            id = "t", name = "t", type = "LAN/SMB", host = host, port = port,
            username = "u", password = "p", rootPath = rootPath
        )

    /** Mimics the UI: list [path], then open the child [name] using the path listDirectory gave it. */
    private fun child(c: NetworkConnectionModel, path: String, name: String) =
        "${LanRemoteClient.listingParent(c, path)}/$name"

    private fun url(c: NetworkConnectionModel, path: String) = LanRemoteClient.buildUrl(c, path, isDirectory = true)

    @Test
    fun shareInHostField_subfolderWithSpaces() {
        val c = conn("\\\\SERVER\\share")
        assertEquals("smb://SERVER/share/", url(c, "/"))
        val sub = child(c, "/", "Andy Weir")
        assertEquals("/share/Andy Weir", sub)
        // jcifs-ng does not percent-decode, so the space must stay raw (issue #135)
        assertEquals("smb://SERVER/share/Andy Weir/", url(c, sub))
    }

    @Test
    fun shareAndBasePathInRootField() {
        val c = conn("SERVER", rootPath = "/share/Books")
        assertEquals("smb://SERVER/share/Books/", url(c, "/"))
        val sub = child(c, "/", "Andy Weir")
        assertEquals("/share/Books/Andy Weir", sub)
        assertEquals("smb://SERVER/share/Books/Andy Weir/", url(c, sub))
    }

    @Test
    fun subSubfolder_keepsShareOnceAndSpecialCharsRaw() {
        val c = conn("smb://SERVER/share")
        val sub = child(c, "/", "Gabriel García Márquez")
        val subSub = child(c, sub, "The Egg and Other Stories [2017]")
        assertEquals("/share/Gabriel García Márquez/The Egg and Other Stories [2017]", subSub)
        assertEquals(
            "smb://SERVER/share/Gabriel García Márquez/The Egg and Other Stories [2017]/",
            url(c, subSub)
        )
        assertEquals(
            "smb://SERVER/share/Gabriel García Márquez/The Egg and Other Stories [2017]/notes, v1.txt",
            LanRemoteClient.buildUrl(c, "$subSub/notes, v1.txt")
        )
    }

    @Test
    fun shareNameStartingWithHostNameIsNotTrimmed() {
        val c = conn("NAS/NASMedia")
        assertEquals("smb://NAS/NASMedia/Andy Weir/", url(c, child(c, "/", "Andy Weir")))
    }

    @Test
    fun nonDefaultPortKept() {
        val c = conn("SERVER:1445/share")
        assertEquals("smb://SERVER:1445/share/Andy Weir/", url(c, child(c, "/", "Andy Weir")))
    }
}
