package org.example.io

import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.example.model.Student
import java.io.File
import java.io.FileOutputStream

/**
 * ExcelWriter - Handles writing processed student results to Excel files.
 * Uses Apache POI library for Excel generation.
 * Demonstrates file output with formatted styling.
 */
object ExcelWriter {

    /**
     * Write processed student results to an Excel file.
     * Creates a formatted Excel file with headers and student data.
     *
     * @param students List of processed students
     * @param outputPath Path for the output file (default: results_output.xlsx)
     * @return Path to the created file
     */
    fun writeResults(students: List<Student>, outputPath: String = "results_output.xlsx"): String {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Results")

        // Create header style
        val headerStyle = workbook.createCellStyle().apply {
            fillForegroundColor = IndexedColors.DARK_BLUE.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER

            val headerFont = workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.index
                fontHeightInPoints = 12
            }
            setFont(headerFont)
        }

        // Create data style
        val dataStyle = workbook.createCellStyle().apply {
            alignment = HorizontalAlignment.CENTER
        }

        // Create grade styles (color-coded)
        val gradeStyles = mapOf(
            "A" to createGradeStyle(workbook, IndexedColors.GREEN),
            "B" to createGradeStyle(workbook, IndexedColors.LIGHT_GREEN),
            "C" to createGradeStyle(workbook, IndexedColors.YELLOW),
            "D" to createGradeStyle(workbook, IndexedColors.ORANGE),
            "F" to createGradeStyle(workbook, IndexedColors.RED)
        )

        // Create header row
        val scoreConfig = org.example.service.ResultProcessor.scoreConfig
        val scoreComponentNames = scoreConfig.components.map { it.name }
        
        val headers = mutableListOf("Name", "Course Code", "Course Name")
        headers.addAll(scoreComponentNames)
        headers.addAll(listOf("Total", "Grade"))

        val headerRow = sheet.createRow(0)
        headers.forEachIndexed { index, header ->
            val cell = headerRow.createCell(index)
            cell.setCellValue(header)
            cell.cellStyle = headerStyle
        }

        // Create data rows
        students.forEachIndexed { studentIndex, student ->
            val row = sheet.createRow(studentIndex + 1)
            var col = 0
            
            row.createCell(col++).apply { setCellValue(student.name); cellStyle = dataStyle }
            row.createCell(col++).apply { setCellValue(student.courseCode); cellStyle = dataStyle }
            row.createCell(col++).apply { setCellValue(student.courseName); cellStyle = dataStyle }
            
            // Dynamic score components
            scoreComponentNames.forEach { componentName ->
                row.createCell(col++).apply { setCellValue(student.getScore(componentName)); cellStyle = dataStyle }
            }
            
            row.createCell(col++).apply { setCellValue(student.total); cellStyle = dataStyle }
            row.createCell(col++).apply {
                setCellValue(student.grade)
                cellStyle = gradeStyles[student.grade] ?: dataStyle
            }
        }

        // Auto-size columns
        headers.indices.forEach { sheet.autoSizeColumn(it) }

        // Write to file
        val file = File(outputPath)
        FileOutputStream(file).use { fos ->
            workbook.write(fos)
        }
        workbook.close()

        return file.absolutePath
    }

    /**
     * Create a cell style with grade-specific background color.
     */
    private fun createGradeStyle(
        workbook: XSSFWorkbook,
        color: IndexedColors
    ): org.apache.poi.xssf.usermodel.XSSFCellStyle {
        return workbook.createCellStyle().apply {
            fillForegroundColor = color.index
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER

            val font = workbook.createFont().apply {
                bold = true
            }
            setFont(font)
        }
    }

    /**
     * Write failed students to a separate Excel file.
     * Demonstrates filtering with higher-order functions.
     *
     * @param students List of all processed students
     * @param outputPath Path for the output file
     * @return Path to the created file, or null if no failed students
     */
    fun writeFailedStudents(
        students: List<Student>,
        outputPath: String = "failed_students.xlsx"
    ): String? {
        val failedStudents = students.filter { it.grade == "F" }

        return if (failedStudents.isNotEmpty()) {
            writeResults(failedStudents, outputPath)
        } else {
            null
        }
    }

    /**
     * Write a statistics summary sheet.
     *
     * @param students List of processed students
     * @param outputPath Path for the output file
     * @return Path to the created file
     */
    fun writeStatistics(
        students: List<Student>,
        outputPath: String = "statistics.xlsx"
    ): String {
        val workbook = XSSFWorkbook()
        val sheet = workbook.createSheet("Statistics")

        // Header style
        val headerStyle = workbook.createCellStyle().apply {
            val font = workbook.createFont().apply { bold = true }
            setFont(font)
        }

        var rowNum = 0

        // Title
        val titleRow = sheet.createRow(rowNum++)
        titleRow.createCell(0).apply {
            setCellValue("Grade Calculator - Statistics Report")
            cellStyle = headerStyle
        }

        rowNum++ // Empty row


        val stats = listOf(
            "Total Students" to students.size,

            "Class Average" to "%.2f".format(students.map { it.total }.average()),


            "Median Score" to "%.1f".format(students.map { it.total }.sorted().let { scores ->
                if (scores.size % 2 == 0) {
                    (scores[scores.size / 2 - 1] + scores[scores.size / 2]) / 2
                } else {
                    scores[scores.size / 2]
                }
            }),


            "Mode Score" to "%.1f".format(students.map { it.total }
                .groupingBy { it }
                .eachCount()
                .maxByOrNull { it.value }?.key ?: 0.0),


            "Standard Deviation" to "%.2f".format(

                students.map { it.total }.let { scores ->
                    val mean = scores.average()
                    kotlin.math.sqrt(scores.map { (it - mean) * (it - mean) }.average())
                }
            ),

            "Highest Score" to "%.1f".format(students.maxOfOrNull { it.total } ?: 0.0),

            "Lowest Score" to "%.1f".format(students.minOfOrNull { it.total } ?: 0.0),

            "Passed" to students.count { it.grade != "F" },

            "Failed" to students.count { it.grade == "F" },

            "Pass Rate" to "%.1f%%".format(

                if (students.isNotEmpty())

                    students.count { it.grade != "F" }.toDouble() / students.size * 100
                else 0.0

            )

        )


        stats.forEach { (label, value) ->
            val row = sheet.createRow(rowNum++)
            row.createCell(0).apply {
                setCellValue(label)
                cellStyle = headerStyle
            }
            row.createCell(1).setCellValue(value.toString())
        }

        rowNum++ // Empty row

        // Calculate grade distribution
        val distribution = students.groupingBy { it.grade }.eachCount().mapValues { it.value.toDouble() }

        // Grade Distribution
        sheet.createRow(rowNum++).createCell(0).apply {
            setCellValue("Grade Distribution")
            cellStyle = headerStyle
        }


        listOf("A", "B", "C", "D", "F").forEach { grade ->

            val row = sheet.createRow(rowNum++)

            row.createCell(0).setCellValue("Grade $grade")

            row.createCell(1).setCellValue((distribution[grade] ?: 0).toDouble())

        }

        // Auto-size
        sheet.autoSizeColumn(0)
        sheet.autoSizeColumn(1)

        // Write
        val file = File(outputPath)
        FileOutputStream(file).use { fos ->
            workbook.write(fos)
        }
        workbook.close()

        return file.absolutePath
    }
}
