package dev.limber.storage

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

class DesktopDataDirTest {

    private val home = "/home/sam"

    @Test
    fun macOsUsesApplicationSupport() = assertEquals(File("/Users/sam/Library/Application Support/Limber"), desktopDataDir("Mac OS X", "/Users/sam", emptyMap()))

    @Test
    fun linuxUsesXdgDataHome() = assertEquals(File("/data/limber"), desktopDataDir("Linux", home, mapOf("XDG_DATA_HOME" to "/data")))

    @Test
    fun linuxFallsBackToLocalShare() {
        assertEquals(File("$home/.local/share/limber"), desktopDataDir("Linux", home, emptyMap()))
        assertEquals(File("$home/.local/share/limber"), desktopDataDir("Linux", home, mapOf("XDG_DATA_HOME" to " ")))
    }

    @Test
    fun otherSystemsUseAHomeFolder() = assertEquals(File("$home/.limber"), desktopDataDir("FreeBSD", home, emptyMap()))
}
