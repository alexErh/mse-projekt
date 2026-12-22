package de.thm.mse.wise2627.skinsentry.data

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element

/**
 * Prüft, dass Datenbank und Fotos in beiden Regeldateien ausgeschlossen sind. Liest die XML direkt
 * aus `src/main/res`; Gradle startet Unit-Tests im Modulordner.
 */
class BackupRulesTest {

    private val excluded = setOf("database" to ".", "file" to "${FilePhotoStore.DIRECTORY}/")

    private fun excludesOf(parent: Element): Set<Pair<String, String>> {
        val nodes = parent.getElementsByTagName("exclude")
        return (0 until nodes.length)
            .map { nodes.item(it) as Element }
            .map { it.getAttribute("domain") to it.getAttribute("path") }
            .toSet()
    }

    private fun root(name: String): Element =
        DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File("src/main/res/xml/$name.xml"))
            .documentElement

    @Test
    fun fullBackupExcludesDatabaseAndPhotos() {
        assertEquals(excluded, excludesOf(root("backup_rules")))
    }

    @Test
    fun cloudBackupAndDeviceTransferExcludeDatabaseAndPhotos() {
        val rules = root("data_extraction_rules")
        for (section in listOf("cloud-backup", "device-transfer")) {
            val element = rules.getElementsByTagName(section).item(0) as Element
            assertEquals(section, excluded, excludesOf(element))
        }
    }
}
