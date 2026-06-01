package com.resuen.core.utils

import android.content.Context
import android.os.Environment
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.LineSeparator
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {

    fun exportToPdf(context: Context, enhancedText: String, originalFileName: String): File {
        val dateString = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val cleanName = originalFileName.substringBeforeLast(".").replace(" ", "_")
        val pdfFileName = "ResuEN_Enhanced_${cleanName}_$dateString.pdf"
        
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs()
        }
        
        val pdfFile = File(downloadsDir, pdfFileName)
        
        val writer = PdfWriter(pdfFile.absolutePath)
        val pdfDoc = PdfDocument(writer)
        val document = Document(pdfDoc)
        
        // Define clean resume typography colors (Charcoal & Navy Accents)
        val primaryColor = DeviceRgb(79, 70, 229) // Deep Indigo #4F46E5
        val textColor = DeviceRgb(30, 41, 59) // Slate-800
        
        // Document margin (half-inch margins for premium layout)
        document.setMargins(36f, 36f, 36f, 36f)
        
        val lines = enhancedText.split("\n")
        
        for (line in lines) {
            val trimmedLine = line.trim()
            if (trimmedLine.isEmpty()) {
                document.add(Paragraph("\n").setFontSize(6f))
                continue
            }
            
            // Check if it's a section header: ALL CAPS or starts with standard header names
            val isHeader = trimmedLine.matches(Regex("^[A-Z\\s]{3,}$"))
            
            if (isHeader) {
                // Section Header
                val headerPara = Paragraph(trimmedLine)
                    .setFontSize(13f)
                    .setBold()
                    .setFontColor(primaryColor)
                    .setMarginTop(12f)
                    .setMarginBottom(4f)
                document.add(headerPara)
                
                // Add a dashed or solid divider line below section header
                val lineDrawer = SolidLine(1f)
                lineDrawer.color = primaryColor
                val separator = LineSeparator(lineDrawer)
                    .setMarginBottom(8f)
                document.add(separator)
            } else if (trimmedLine.startsWith("---") || trimmedLine.startsWith("==")) {
                // Skip horizontal lines since we build dividers automatically
                continue
            } else {
                // Regular paragraph
                val bodyPara = Paragraph(trimmedLine)
                    .setFontSize(10f)
                    .setFontColor(textColor)
                    .setLineSpacing(1.2f)
                    .setMarginBottom(4f)
                
                // Highlight bold statements or bullet lists if they start with '-' or '*'
                if (trimmedLine.startsWith("-") || trimmedLine.startsWith("•") || trimmedLine.startsWith("*")) {
                    bodyPara.setPaddingLeft(12f)
                }
                
                document.add(bodyPara)
            }
        }
        
        document.close()
        pdfDoc.close()
        writer.close()
        
        return pdfFile
    }
}
