package ir.scorika.core.music

import ir.scorika.core.music.parser.MusicXmlImporter
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Test

class MusicXmlImporterTest {
    @Test fun readsCompressedMxlUsingContainerRootfile() {
        val scoreXml = "<score-partwise><part-list/><part id=\"P1\"><measure number=\"1\"/></part></score-partwise>"
        val containerXml = """
            <?xml version="1.0"?>
            <container><rootfiles><rootfile full-path="scores/main.musicxml"
                media-type="application/vnd.recordare.musicxml+xml"/></rootfiles></container>
        """.trimIndent()
        val bytes = ByteArrayOutputStream().also { output ->
            ZipOutputStream(output).use { zip ->
                zip.putNextEntry(ZipEntry("META-INF/container.xml"))
                zip.write(containerXml.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("scores/main.musicxml"))
                zip.write(scoreXml.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }.toByteArray()

        val score = MusicXmlImporter().import(ByteArrayInputStream(bytes), "sample.mxl")
        assertEquals(1, score.parts.size)
        assertEquals("P1", score.parts.single().id)
    }
}
