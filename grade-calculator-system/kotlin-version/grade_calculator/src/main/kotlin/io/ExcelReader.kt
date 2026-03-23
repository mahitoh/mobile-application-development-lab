package org.example.io

import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.example.model.Student
import java.io.File
import java.io.FileInputStream

/**
 * ExcelReader - Handles reading student data from Excel files.
 * Uses Apache POI library for Excel processing.
 * Demonstrates file handling and data parsing.
 */
object ExcelReader {

    /**
     * Read students from an Excel file.
     * Expected format:
     * Row 1: Headers (Student Name, Course Code, Course Name, Attendance, CA, Exam)
     * Row 2+: Student data
     *
     * @param filePath Path to the Excel file (.xlsx)
     * @return List of Student objects
     * @throws Exception if file cannot be read or format is invalid
     */
    fun readExcel(filePath: String): List<Student> {
        val file = File(filePath)
        if (!file.exists()) {
            throw IllegalArgumentException("File not found: $filePath")
        }

        val students = mutableListOf<Student>()

        FileInputStream(file).use { fis ->
            val workbook = WorkbookFactory.create(fis)
            val sheet = workbook.getSheetAt(0)

            // Skip header row, process data rows
            val rowIterator = sheet.iterator()
            if (rowIterator.hasNext()) {
                rowIterator.next() // Skip header row
            }

            while (rowIterator.hasNext()) {
                val row = rowIterator.next()
                try {
                    val student = parseRow(row)
                    if (student != null) {
                        students.add(student)
                    }
                } catch (e: Exception) {
                    println("Warning: Could not parse row ${row.rowNum + 1}: ${e.message}")
                }
            }

            workbook.close()
        }

        return students
    }

    /**
     * Parse a single row into a Student object.
     * @param row Excel row to parse
     * @return Student object or null if row is empty
     */
    private fun parseRow(row: Row): Student? {
        val nameCell = row.getCell(0) ?: return null
        val name = getCellStringValue(nameCell)
        if (name.isBlank()) return null

        val courseCode = getCellStringValue(row.getCell(1))
        val courseName = getCellStringValue(row.getCell(2))

        // Read scores dynamically based on the active config
        val scoreConfig = org.example.service.ResultProcessor.scoreConfig
        val scores = mutableMapOf<String, Double>()
        
        scoreConfig.components.forEachIndexed { index, component ->
            // Column 3 is the first score column
            val scoreValue = getCellNumericValue(row.getCell(3 + index))
            scores[component.name] = scoreValue
        }

        return Student(
            name = name,
            courseCode = courseCode,
            courseName = courseName,
            scores = scores
        )
    }

    /**
     * Safely get string value from a cell.
     * Handles different cell types.
     */
    private fun getCellStringValue(cell: org.apache.poi.ss.usermodel.Cell?): String {
        if (cell == null) return ""
        return when (cell.cellType) {
            CellType.STRING -> cell.stringCellValue
            CellType.NUMERIC -> cell.numericCellValue.toString()
            CellType.BOOLEAN -> cell.booleanCellValue.toString()
            CellType.FORMULA -> cell.stringCellValue
            else -> ""
        }
    }

    /**
     * Safely get numeric value from a cell.
     * Handles string numbers and defaults to 0.
     */
    private fun getCellNumericValue(cell: org.apache.poi.ss.usermodel.Cell?): Double {
        if (cell == null) return 0.0
        return when (cell.cellType) {
            CellType.NUMERIC -> cell.numericCellValue
            CellType.STRING -> cell.stringCellValue.toDoubleOrNull() ?: 0.0
            CellType.FORMULA -> cell.numericCellValue
            else -> 0.0
        }
    }

    /**
     * Validate Excel file format.
     * Checks if file has expected column structure.
     * @param filePath Path to the Excel file
     * @return Pair of (isValid, message)
     */
    fun validateFormat(filePath: String): Pair<Boolean, String> {
        try {
            val file = File(filePath)
            if (!file.exists()) {
                return Pair(false, "File not found")
            }

            FileInputStream(file).use { fis ->
                val workbook = WorkbookFactory.create(fis)
                val sheet = workbook.getSheetAt(0)
                val headerRow = sheet.getRow(0)

                if (headerRow == null) {
                    workbook.close()
                    return Pair(false, "Empty file - no header row found")
                }

                // Check minimum columns (6 required)
                if (headerRow.lastCellNum < 6) {
                    workbook.close()
                    return Pair(false, "Missing columns. Expected: Name, Code, Course, Attendance, CA, Exam")
                }

                workbook.close()
                return Pair(true, "Format valid")
            }
        } catch (e: Exception) {
            return Pair(false, "Error reading file: ${e.message}")
        }
    }

    /**
     * Get row count from Excel file (excluding header).
     * @param filePath Path to the Excel file
     * @return Number of data rows
     */
    fun getRowCount(filePath: String): Int {
        val file = File(filePath)
        if (!file.exists()) return 0

        return FileInputStream(file).use { fis ->
            val workbook = WorkbookFactory.create(fis)
            val sheet = workbook.getSheetAt(0)
            val count = maxOf(0, sheet.lastRowNum) // Exclude header
            workbook.close()
            count
        }
    }
}
