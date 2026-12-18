package ir.scorika.core.music.parser

import ir.scorika.core.music.model.Score
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.charset.StandardCharsets
import javax.xml.XMLConstants
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.xml.sax.InputSource
import java.io.StringReader

/** Imports plain MusicXML or compressed MXL without extracting archive paths to disk. */
class MusicXmlImporter(
    private val parser: MusicXmlParser = MusicXmlParser(),
) {
    fun import(input: InputStream, fileName: String): Score {
        val bytes = input.use { readBounded(it, MAX_ARCHIVE_BYTES) }
        return if (fileName.endsWith(".mxl", ignoreCase = true)) {
            parser.parse(readMxl(bytes))
        } else {
            parser.parse(String(bytes, StandardCharsets.UTF_8).removePrefix("\uFEFF"))
        }
    }

    private fun readMxl(bytes: ByteArray): String {
        require(bytes.isNotEmpty()) { "MXL archive is empty" }
        val entries = linkedMapOf<String, ByteArray>()
        var archiveBytes = 0
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (!entry.isDirectory) {
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val count = zip.read(buffer)
                        if (count < 0) break
                        total += count
                        archiveBytes += count
                        require(total <= MAX_ENTRY_BYTES) { "MXL entry is too large: " + entry.name }
                        require(archiveBytes <= MAX_ARCHIVE_BYTES) { "MXL archive expands beyond the supported size" }
                        output.write(buffer, 0, count)
                    }
                    entries[entry.name] = output.toByteArray()
                }
                zip.closeEntry()
            }
        }
        val container = entries["META-INF/container.xml"]
            ?: entries.entries.firstOrNull { it.key.endsWith("/container.xml") }?.value
            ?: throw IllegalArgumentException("MXL container.xml is missing")
        val rootPath = readRootFilePath(String(container, StandardCharsets.UTF_8))
        val scoreBytes = entries[rootPath]
            ?: throw IllegalArgumentException("MXL root MusicXML file was not found: " + rootPath)
        return String(scoreBytes, StandardCharsets.UTF_8).removePrefix("\uFEFF")
    }

    private fun readRootFilePath(xml: String): String {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            isExpandEntityReferences = false
            runCatching { isXIncludeAware = false }
            runCatching { setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true) }
            runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
            runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
            runCatching { setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) }
            runCatching { setAttribute("http://javax.xml.XMLConstants/property/accessExternalDTD", "") }
            runCatching { setAttribute("http://javax.xml.XMLConstants/property/accessExternalSchema", "") }
        }
        val document = factory.newDocumentBuilder().apply {
            setEntityResolver { _, _ -> InputSource(StringReader("")) }
        }.parse(InputSource(StringReader(xml)))
        val nodes = document.getElementsByTagName("rootfile")
        require(nodes.length > 0) { "MXL container has no rootfile entry" }
        val path = (nodes.item(0) as org.w3c.dom.Element).getAttribute("full-path")
        require(path.isNotBlank()) { "MXL rootfile full-path is empty" }
        return path
    }

    private fun readBounded(input: InputStream, maximum: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            require(total <= maximum) { "Input file exceeds the supported size" }
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    private companion object {
        const val MAX_ENTRY_BYTES = 64 * 1024 * 1024
        const val MAX_ARCHIVE_BYTES = 128 * 1024 * 1024
    }
}
