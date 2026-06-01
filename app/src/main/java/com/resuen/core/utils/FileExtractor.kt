package com.resuen.core.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Xml
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfReader
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.util.zip.ZipInputStream

object FileExtractor {

    data class FileMeta(
        val name: String,
        val size: Long,
        val extension: String
    )

    fun getFileMeta(context: Context, uri: Uri): FileMeta? {
        var name = "unknown"
        var size = 0L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIndex != -1) name = cursor.getString(nameIndex)
                if (sizeIndex != -1) size = cursor.getLong(sizeIndex)
            }
        }
        val ext = name.substringAfterLast(".", "").lowercase()
        return FileMeta(name, size, ext)
    }

    fun extractText(context: Context, uri: Uri): String {
        val meta = getFileMeta(context, uri) ?: return ""
        val inputStream = context.contentResolver.openInputStream(uri) ?: return ""
        
        return try {
            when (meta.extension) {
                "pdf" -> extractFromPdf(inputStream)
                "docx" -> extractFromDocx(inputStream)
                else -> throw IllegalArgumentException("Unsupported file format: ${meta.extension}")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        } finally {
            try {
                inputStream.close()
            } catch (ignored: Exception) {}
        }
    }

    private fun extractFromPdf(inputStream: InputStream): String {
        val reader = PdfReader(inputStream)
        val pdfDoc = PdfDocument(reader)
        val sb = StringBuilder()
        val numberOfPages = pdfDoc.numberOfPages
        for (i in 1..numberOfPages) {
            val text = PdfTextExtractor.getTextFromPage(pdfDoc.getPage(i))
            sb.append(text).append("\n")
        }
        pdfDoc.close()
        reader.close()
        return sb.toString().trim()
    }

    private fun extractFromDocx(inputStream: InputStream): String {
        val zipInputStream = ZipInputStream(inputStream)
        var entry = zipInputStream.nextEntry
        var docxText = ""
        while (entry != null) {
            if (entry.name == "word/document.xml") {
                val sb = StringBuilder()
                val parser = Xml.newPullParser()
                parser.setInput(zipInputStream, "UTF-8")
                var eventType = parser.eventType
                var inParagraph = false
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    when (eventType) {
                        XmlPullParser.START_TAG -> {
                            if (parser.name == "p") {
                                inParagraph = true
                            } else if (parser.name == "t") {
                                if (inParagraph) {
                                    try {
                                        sb.append(parser.nextText())
                                    } catch (e: Exception) {
                                        // Skip empty tag issues
                                    }
                                }
                            }
                        }
                        XmlPullParser.END_TAG -> {
                            if (parser.name == "p") {
                                sb.append("\n")
                                inParagraph = false
                            }
                        }
                    }
                    eventType = parser.next()
                }
                docxText = sb.toString().trim()
                break
            }
            entry = zipInputStream.nextEntry
        }
        zipInputStream.close()
        return docxText
    }
}
