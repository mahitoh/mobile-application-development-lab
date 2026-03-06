package org.example

import org.example.model.Student
import org.example.io.ExcelReader
import org.example.io.ExcelWriter
import org.example.service.GradeCalculator
import org.example.service.ResultProcessor
import org.example.ui.MainUI

/**
 * Grade Calculator System - Kotlin JVM Desktop Application
 *
 * Supports BOTH GUI and Console modes:
 *   - Run with --console flag for text-based console interface
 *   - Run with --gui flag (or no flag) for JavaFX GUI
 *
 * Features Demonstrated:
 * - Object-Oriented Programming (OOP)
 * - Functional Programming (Lambdas & Higher-Order Functions)
 * - File Processing (Excel read/write with Apache POI)
 * - GUI Development (JavaFX)
 * - Console I/O
 * - Modular Project Structure
 *
 * @author Grade Calculator Team
 * @version 1.0
 */
fun main(args: Array<String>) {
    println("""
        ╔══════════════════════════════════════════════════════════════╗
        ║           GRADE CALCULATOR SYSTEM - Kotlin JVM              ║
        ║              GUI & Console Application                       ║
        ╠══════════════════════════════════════════════════════════════╣
        ║  Demonstrates:                                               ║
        ║  • OOP (Classes, Data Classes, Objects)                      ║
        ║  • Lambdas & Higher-Order Functions                          ║
        ║  • File Handling (Excel with Apache POI)                     ║
        ║  • GUI Development (JavaFX)                                  ║
        ║  • Console I/O                                               ║
        ╚══════════════════════════════════════════════════════════════╝
    """.trimIndent())

    // ═══════════════════════════════════════════════════════════════════
    // MILESTONE 2 DEMONSTRATION: Functional Programming Concepts
    // ═══════════════════════════════════════════════════════════════════
    println("\n" + "═".repeat(60))
    println("📘 MILESTONE 2: Functional Programming Demonstration")
    println("═".repeat(60))

    // 1. Create sample student data
    val students = listOf(
        Student("Alice Johnson", "CS101", "Data Structures", 9.5, 18.5, 65.0),
        Student("Bob Smith", "CS101", "Data Structures", 8.0, 15.0, 58.0),
        Student("Carol White", "CS101", "Data Structures", 10.0, 20.0, 72.0),
        Student("David Brown", "CS102", "Algorithms", 7.0, 12.0, 25.0),  // Will fail
        Student("Emma Wilson", "CS102", "Algorithms", 9.0, 19.0, 68.0)
    )

    // ───────────────────────────────────────────────────────────────────
    // TASK 1: Two functions operating on data class
    // ───────────────────────────────────────────────────────────────────
    println("\n📌 TASK 1: Functions on Data Class (calculateTotal, assignGrade)")
    println("-".repeat(60))
    
    students.forEach { student ->
        student.calculateTotal()   // Function 1: Calculate total
        student.assignGrade()      // Function 2: Assign grade
    }
    
    students.forEach { println("  ${it.name}: Total=${it.total}, Grade=${it.grade}") }

    // ───────────────────────────────────────────────────────────────────
    // TASK 2: Higher-order functions (map, filter, forEach)
    // ───────────────────────────────────────────────────────────────────
    println("\n📌 TASK 2: Higher-Order Functions (map, filter, forEach)")
    println("-".repeat(60))

    // Using map() - Transform students to their names
    val names = students.map { it.name }
    println("  map { it.name } → $names")

    // Using filter() - Get students with grade A
    val gradeAStudents = students.filter { it.grade == "A" }
    println("  filter { it.grade == \"A\" } → ${gradeAStudents.map { it.name }}")

    // Using filter() - Get failed students
    val failedStudents = students.filter { it.grade == "F" }
    println("  filter { it.grade == \"F\" } → ${failedStudents.map { it.name }}")

    // Using forEach() with lambda
    print("  forEach { print(grade) } → ")
    students.forEach { print("${it.grade} ") }
    println()

    // ───────────────────────────────────────────────────────────────────
    // TASK 3: Lambda passed to custom higher-order function
    // ───────────────────────────────────────────────────────────────────
    println("\n📌 TASK 3: Lambda Passed to Custom Higher-Order Function")
    println("-".repeat(60))

    // Custom higher-order function: filterStudents(predicate)
    val customFiltered = GradeCalculator.filterStudents(students) { student ->
        student.total >= 80  // Lambda: filter students with total >= 80
    }
    println("  filterStudents { it.total >= 80 } → ${customFiltered.map { "${it.name}(${it.total})" }}")

    // Custom higher-order function: mapTotals(transform)
    val roundedTotals = GradeCalculator.mapTotals(students) { total ->
        "%.0f%%".format(total)  // Lambda: format as percentage
    }
    println("  mapTotals { \"%.0f%%\".format(it) } → $roundedTotals")

    // Lambda stored in variable (gradeRule)
    println("  gradeRule lambda: GradeCalculator.gradeRule(85.0) → ${GradeCalculator.gradeRule(85.0)}")
    println("  gradeRule lambda: GradeCalculator.gradeRule(45.0) → ${GradeCalculator.gradeRule(45.0)}")

    // ───────────────────────────────────────────────────────────────────
    // TASK 4: Collection operations demonstration
    // ───────────────────────────────────────────────────────────────────
    println("\n📌 TASK 4: Collection Operations")
    println("-".repeat(60))

    // sortedByDescending - Rank students
    val ranked = students.sortedByDescending { it.total }
    println("  Ranked by total (desc):")
    ranked.forEachIndexed { i, s -> println("    ${i + 1}. ${s.name} - ${s.total}") }

    // groupBy - Group by grade
    val byGrade = students.groupBy { it.grade }
    println("  Grouped by grade: ${byGrade.mapValues { it.value.map { s -> s.name } }}")

    // average - Calculate class average
    val average = students.map { it.total }.average()
    println("  Class average: ${"%.2f".format(average)}")

    // count with predicate
    val passCount = students.count { it.grade != "F" }
    println("  Passed count: $passCount / ${students.size}")

    println("\n" + "═".repeat(60))
    println("✅ Milestone 2 Demonstration Complete!")
    println("═".repeat(60))

    // ═══════════════════════════════════════════════════════════════════
    // MODE SELECTION: --console for CLI, --gui (or default) for JavaFX
    // ═══════════════════════════════════════════════════════════════════
    val mode = args.firstOrNull()?.lowercase() ?: ""

    if (mode == "--console") {
        println("\n📟 Starting Console Mode...\n")
        ConsoleApp.run()
    } else {
        println("\n🚀 Launching Grade Calculator GUI...\n")
        MainUI.launch()
    }
}

// ═══════════════════════════════════════════════════════════════════════════
// CONSOLE APPLICATION — Interactive text-based menu
// ═══════════════════════════════════════════════════════════════════════════
object ConsoleApp {
    private var students: MutableList<Student> = mutableListOf()
    private var isProcessed = false
    private var loadedFile = ""

    fun run() {
        while (true) {
            println("""
                ═══════════════════════════════════════
                         MAIN MENU
                ═══════════════════════════════════════
                  1. Load Excel File
                  2. Process Grades
                  3. View All Students
                  4. View Statistics
                  5. View Rankings
                  6. Filter by Grade
                  7. Export Results to Excel
                  8. Export Failed Students
                  9. Exit
                ═══════════════════════════════════════
            """.trimIndent())
            print("Select option (1-9): ")

            when (readLine()?.trim()) {
                "1" -> loadFile()
                "2" -> processGrades()
                "3" -> viewAllStudents()
                "4" -> viewStatistics()
                "5" -> viewRankings()
                "6" -> filterByGrade()
                "7" -> exportResults()
                "8" -> exportFailed()
                "9" -> {
                    println("\nGoodbye!")
                    return
                }
                else -> println("\n❌ Invalid option. Please enter 1-9.\n")
            }
        }
    }

    private fun loadFile() {
        print("\nEnter Excel file path (.xlsx): ")
        val path = readLine()?.trim() ?: ""

        if (path.isEmpty()) {
            println("❌ No path entered.\n")
            return
        }

        try {
            val loaded = ExcelReader.readExcel(path)
            if (loaded.isEmpty()) {
                println("❌ No students found in file.\n")
                return
            }
            students = loaded.toMutableList()
            isProcessed = false
            loadedFile = path.substringAfterLast("/").substringAfterLast("\\")
            println("\n✅ Loaded ${students.size} students from \"$loadedFile\".\n")
        } catch (e: Exception) {
            println("\n❌ Error: ${e.message}\n")
        }
    }

    private fun processGrades() {
        if (students.isEmpty()) {
            println("\n❌ No students loaded. Load a file first (option 1).\n")
            return
        }
        if (isProcessed) {
            println("\n✅ Grades already calculated.\n")
            return
        }

        ResultProcessor.process(students)
        isProcessed = true
        println("\n✅ Grades calculated for ${students.size} students!\n")
    }

    private fun viewAllStudents() {
        if (students.isEmpty()) {
            println("\n❌ No students loaded.\n")
            return
        }

        val status = if (isProcessed) "PROCESSED" else "RAW DATA"
        println("\n${"═".repeat(100)}")
        println("STUDENT DATA [$status] — $loadedFile")
        println("═".repeat(100))
        printStudentTable(students)
        println("═".repeat(100) + "\n")
    }

    private fun viewStatistics() {
        if (!isProcessed) {
            println("\n❌ Process grades first (option 2).\n")
            return
        }

        val stats = ResultProcessor.generateStatistics(students)

        println("\n${"═".repeat(50)}")
        println("CLASS STATISTICS")
        println("═".repeat(50))
        println("  Total Students:  ${stats["totalStudents"]}")
        println("  Class Average:   ${"%.2f".format(stats["classAverage"])}")
        println("  Pass Rate:       ${"%.1f".format(stats["passRate"])}%")
        println("  Highest Score:   ${"%.1f".format(stats["highestScore"])}")
        println("  Lowest Score:    ${"%.1f".format(stats["lowestScore"])}")
        println("  Passed:          ${stats["passedCount"]}")
        println("  Failed:          ${stats["failedCount"]}")
        println()

        @Suppress("UNCHECKED_CAST")
        val dist = stats["gradeDistribution"] as? Map<String, Int> ?: emptyMap()
        println("  Grade Distribution:")
        for (grade in listOf("A", "B", "C", "D", "F")) {
            val count = dist[grade] ?: 0
            val bar = "█".repeat(count)
            println("    $grade: ${count.toString().padStart(3)}  $bar")
        }
        println("═".repeat(50) + "\n")
    }

    private fun viewRankings() {
        if (!isProcessed) {
            println("\n❌ Process grades first (option 2).\n")
            return
        }

        val ranked = GradeCalculator.rankStudents(students)

        println("\n${"═".repeat(80)}")
        println("STUDENT RANKINGS (by Total Score)")
        println("═".repeat(80))
        println(
            String.format("%-6s %-25s %-10s %s", "Rank", "Name", "Total", "Grade")
        )
        println("-".repeat(80))

        ranked.forEachIndexed { i, s ->
            val medal = when (i) { 0 -> " 🥇"; 1 -> " 🥈"; 2 -> " 🥉"; else -> "" }
            println(
                String.format(
                    "%-6d %-25s %-10.2f %s%s",
                    i + 1, s.name.take(25), s.total, s.grade, medal
                )
            )
        }
        println("═".repeat(80) + "\n")
    }

    private fun filterByGrade() {
        if (!isProcessed) {
            println("\n❌ Process grades first (option 2).\n")
            return
        }

        print("\nEnter grade to filter (A/B/C/D/F): ")
        val grade = readLine()?.trim()?.uppercase() ?: ""

        if (grade !in listOf("A", "B", "C", "D", "F")) {
            println("❌ Invalid grade. Enter A, B, C, D, or F.\n")
            return
        }

        val filtered = students.filter { it.grade == grade }

        if (filtered.isEmpty()) {
            println("\nNo students with grade $grade.\n")
            return
        }

        println("\n${"═".repeat(100)}")
        println("STUDENTS WITH GRADE $grade (${filtered.size} found)")
        println("═".repeat(100))
        printStudentTable(filtered)
        println("═".repeat(100) + "\n")
    }

    private fun exportResults() {
        if (!isProcessed) {
            println("\n❌ Process grades first (option 2).\n")
            return
        }

        print("\nEnter output file path (e.g., results.xlsx): ")
        val path = readLine()?.trim() ?: ""

        if (path.isEmpty()) {
            println("❌ No path entered.\n")
            return
        }

        try {
            ExcelWriter.writeResults(students, path)
            println("\n✅ Results exported to \"$path\".\n")
        } catch (e: Exception) {
            println("\n❌ Export error: ${e.message}\n")
        }
    }

    private fun exportFailed() {
        if (!isProcessed) {
            println("\n❌ Process grades first (option 2).\n")
            return
        }

        val failed = GradeCalculator.getFailedStudents(students)
        if (failed.isEmpty()) {
            println("\n✅ No failed students — nothing to export.\n")
            return
        }

        print("\nEnter output file path (e.g., failed.xlsx): ")
        val path = readLine()?.trim() ?: ""

        if (path.isEmpty()) {
            println("❌ No path entered.\n")
            return
        }

        try {
            ExcelWriter.writeFailedStudents(failed, path)
            println("\n✅ ${failed.size} failed students exported to \"$path\".\n")
        } catch (e: Exception) {
            println("\n❌ Export error: ${e.message}\n")
        }
    }

    private fun printStudentTable(list: List<Student>) {
        println(
            String.format(
                "%-25s %-10s %-22s %8s %8s %8s %8s %7s",
                "Name", "Code", "Course", "Attend", "CA", "Exam", "Total", "Grade"
            )
        )
        println("-".repeat(100))

        list.forEach { s ->
            println(
                String.format(
                    "%-25s %-10s %-22s %8.1f %8.1f %8.1f %8.2f %7s",
                    s.name.take(25),
                    s.courseCode,
                    s.courseName.take(22),
                    s.attendance,
                    s.ca,
                    s.exam,
                    s.total,
                    s.grade
                )
            )
        }
    }
}
