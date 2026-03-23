package org.example.io

import com.lowagie.text.*
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import org.example.model.Student
import java.awt.Color
import java.io.File
import java.io.FileOutputStream

/**
 * PdfWriter - Handles exporting student results to PDF files.
 * Uses OpenPDF library for PDF generation.
 */
object PdfWriter {

    /**
     * Export processed student results to a PDF file.
     * @param students List of processed students
     * @param outputPath Path for the output file
     * @return Path to the created file
     */
    fun exportToPdf(students: List<Student>, outputPath: String = "results_report.pdf"): String {
        val document = Document(PageSize.A4)
        val file = File(outputPath)
        
        try {
            PdfWriter.getInstance(document, FileOutputStream(file))
            document.open()

            // Header Font
            val titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22f, Color.DARK_GRAY)
            val headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, Color.WHITE)
            val dataFont = FontFactory.getFont(FontFactory.HELVETICA, 10f, Color.BLACK)
            val footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9f, Color.GRAY)

            // Title
            val title = Paragraph("Student Performance Report", titleFont).apply {
                alignment = Element.ALIGN_CENTER
                spacingAfter = 20f
            }
            document.add(title)

            // Metadata
            val metaData = Paragraph("Generated on: ${java.time.LocalDateTime.now()} | Total Students: ${students.size}", footerFont).apply {
                alignment = Element.ALIGN_RIGHT
                spacingAfter = 10f
            }
            document.add(metaData)

            // Table
            val table = PdfPTable(9).apply {
                widthPercentage = 100f
                setWidths(floatArrayOf(3f, 1.5f, 3.5f, 1.2f, 1.2f, 1.2f, 1.5f, 1f, 1f))
            }

            // Table Headers
            listOf("Student Name", "Code", "Course Name", "Att.", "CA", "Exam", "Total", "Grd", "GPA").forEach { headerText ->
                val cell = PdfPCell(Phrase(headerText, headerFont)).apply {
                    backgroundColor = Color(59, 130, 246) // ACCENT_BLUE-ish
                    setPadding(8f)
                    horizontalAlignment = Element.ALIGN_CENTER
                }
                table.addCell(cell)
            }

            // Student Data
            students.forEach { student ->
                val cells = listOf(
                    student.name,
                    student.courseCode,
                    student.courseName,
                    "%.1f".format(student.attendance),
                    "%.1f".format(student.ca),
                    "%.1f".format(student.exam),
                    "%.1f".format(student.total),
                    student.grade,
                    "%.2f".format(student.gpa)
                )

                cells.forEachIndexed { index, cellText ->
                    val cell = PdfPCell(Phrase(cellText, dataFont)).apply {
                        setPadding(6f)
                        horizontalAlignment = if (index >= 3) Element.ALIGN_CENTER else Element.ALIGN_LEFT
                        
                        // Grade color coding (using Strategy patterns)
                        if (index == 7) {
                            val hex = when {
                                cellText.startsWith("A") || cellText == "4.0" -> "#22C55E"
                                cellText.startsWith("B") || cellText == "3.0" -> "#4ADE80"
                                cellText.startsWith("C") || cellText == "2.0" -> "#FBBF24"
                                cellText.startsWith("D") || cellText == "1.0" -> "#F97316"
                                cellText == "F" || cellText == "0.0" -> "#EF4444"
                                else -> "#FFFFFF"
                            }
                            backgroundColor = Color.decode(hex)
                        }
                    }
                    table.addCell(cell)
                }
            }

            document.add(table)

            // Statistics Section
            document.add(Paragraph(" ").apply { spacingAfter = 20f })
            val statsHeader = Paragraph("Class Statistics Summary", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14f, Color.DARK_GRAY))
            document.add(statsHeader)
            
            val classAverage = students.map { it.total }.average()
            val passCount = students.count { org.example.service.GradeCalculator.strategy.isPassing(it.grade) }
            val passRate = (passCount.toDouble() / students.size) * 100

            val statsParagraph = Paragraph().apply {
                add(Chunk("Class Average: ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11f)))
                add(Chunk("%.2f\n".format(classAverage), dataFont))
                add(Chunk("Pass Rate: ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11f)))
                add(Chunk("%.1f%% (Based on ${org.example.service.GradeCalculator.strategy.schemeName})\n".format(passRate), dataFont))
                add(Chunk("Highest Score: ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11f)))
                add(Chunk("%.1f\n".format(students.maxOfOrNull { it.total } ?: 0.0), dataFont))
            }
            document.add(statsParagraph)

            // Footer
            val footer = Paragraph("\nEnd of Report - Grade Calculator Pro", footerFont).apply {
                alignment = Element.ALIGN_CENTER
            }
            document.add(footer)

        } finally {
            document.close()
        }
        
        return file.absolutePath
    }
}
