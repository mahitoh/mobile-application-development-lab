package org.example.service

import org.example.model.Student
import org.example.strategy.ScoreConfig

/**
 * ResultProcessor - Service class for processing student results.
 * Orchestrates the grade calculation workflow using higher-order functions.
 *
 * OPEN FOR EXTENSION (OCP):
 * Validation bounds are driven by [ScoreConfig] rather than hardcoded numbers.
 * To support a new assessment structure (e.g., Lab + Midterm + Final),
 * pass in a different [ScoreConfig] — this class never needs to change.
 *
 * All other behaviour (process, statistics, print) is unchanged.
 */
object ResultProcessor {

    // ─────────────────────────────────────────────────────────────────
    // Active score config (defaults to the original 3-component scheme)
    // ─────────────────────────────────────────────────────────────────

    /** The currently active score configuration. */
    var scoreConfig: ScoreConfig = ScoreConfig.DEFAULT
        private set

    /** Permanently sets the active score config. Call once at startup. */
    fun setScoreConfig(config: ScoreConfig) {
        scoreConfig = config
    }

    private fun calculateMedian(scores: List<Double>): Double {
        val sortedScores = scores.sorted()
        val middle = sortedScores.size / 2
        return if (sortedScores.size % 2 == 0) {
            (sortedScores[middle - 1] + sortedScores[middle]) / 2
        } else {
            sortedScores[middle]
        }
    }

    private fun calculateMode(scores: List<Double>): Double {
        return scores.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key ?: 0.0
    }

    private fun calculateStandardDeviation(scores: List<Double>, mean: Double): Double {
        val variance = scores.map { (it - mean) * (it - mean) }.average()
        return kotlin.math.sqrt(variance)
    }

    // ─────────────────────────────────────────────────────────────────
    // Processing
    // ─────────────────────────────────────────────────────────────────

    /**
     * Process a list of students: calculate totals and assign grades.
     * Uses forEach higher-order function with lambda.
     * @param students List of students to process
     * @return The same list with totals and grades computed
     */
    fun process(students: List<Student>): List<Student> {
        students.forEach { student ->
            student.calculateTotal()
            student.assignGrade()
        }
        return students
    }

    /**
     * Process students using map transformation.
     * Demonstrates functional approach — creates processed copies in-place.
     */
    fun processWithMap(students: List<Student>): List<Student> =
        students.map { student ->
            student.apply {
                calculateTotal()
                assignGrade()
            }
        }

    // ─────────────────────────────────────────────────────────────────
    // Validation (driven by ScoreConfig — open for extension)
    // ─────────────────────────────────────────────────────────────────

    /**
     * Validate a student against the active [scoreConfig].
     *
     * The original code hardcoded:
     *   attendance ∈ [0, 10], ca ∈ [0, 20], exam ∈ [0, 70]
     *
     * Now the validation rules come from [scoreConfig.components], so
     * any new assessment structure is automatically validated correctly.
     *
     * @param student The student to validate
     * @return Pair(isValid, errorMessage)
     */
    fun validateStudent(student: Student): Pair<Boolean, String> {
        if (student.name.isBlank()) {
            return Pair(false, "Student name is empty")
        }

        val components = scoreConfig.components

        for (component in components) {
            val score = student.getScore(component.name)
            if (score < 0 || score > component.maxScore) {
                return Pair(
                    false,
                    "${component.name} must be between 0 and ${component.maxScore}"
                )
            }
        }

        return Pair(true, "Valid")
    }

    /**
     * Validate all students and return a triple: (name, isValid, message).
     */
    fun validateAll(students: List<Student>): List<Triple<String, Boolean, String>> =
        students.map { student ->
            val (isValid, message) = validateStudent(student)
            Triple(student.name, isValid, message)
        }

    /**
     * Process only students that pass validation.
     */
    fun processValidOnly(students: List<Student>): List<Student> =
        students
            .filter { validateStudent(it).first }
            .also { valid -> valid.forEach { it.process() } }

    // ─────────────────────────────────────────────────────────────────
    // Statistics
    // ─────────────────────────────────────────────────────────────────

    /**
     * Generate summary statistics for a list of processed students.
     * @param students List of processed students
     * @return Map of statistic name → value
     */
    fun generateStatistics(students: List<Student>): Map<String, Any> {
        if (students.isEmpty()) {
            return mapOf(
                "totalStudents" to 0,
                "classAverage" to 0.0,
                "passRate" to 0.0,
                "highestScore" to 0.0,
                "lowestScore" to 0.0,
                "gradeDistribution" to emptyMap<String, Int>()
            )
        }

        return mapOf(
            "totalStudents" to students.size,
            "classAverage" to GradeCalculator.calculateClassAverage(students),
            "passRate" to GradeCalculator.calculatePassRate(students),
            "highestScore" to students.maxOf { it.total },
            "lowestScore" to students.minOf { it.total },
            "gradeDistribution" to GradeCalculator.getGradeDistribution(students),
            "passedCount" to GradeCalculator.getPassedStudents(students).size,
            "failedCount" to GradeCalculator.getFailedStudents(students).size
        )
    }

    // ─────────────────────────────────────────────────────────────────
    // Console output
    // ─────────────────────────────────────────────────────────────────

    /**
     * Print student results to console in formatted table.
     * @param students List of students to print
     */
    fun printResults(students: List<Student>) {
        println("\n${"=".repeat(100)}")
        println("GRADE CALCULATOR RESULTS")
        println("=".repeat(100))
        println(
            String.format(
                "%-20s %-10s %-20s %10s %10s %10s %10s %6s",
                "Name", "Code", "Course", "Attend", "CA", "Exam", "Total", "Grade"
            )
        )
        println("-".repeat(100))

        students.forEach { student ->
            println(
                String.format(
                    "%-20s %-10s %-20s %10.1f %10.1f %10.1f %10.1f %6s",
                    student.name.take(20),
                    student.courseCode,
                    student.courseName.take(20),
                    student.attendance,
                    student.ca,
                    student.exam,
                    student.total,
                    student.grade
                )
            )
        }

        println("=".repeat(100))

        val stats = generateStatistics(students)
        println("\nSTATISTICS:")
        println("-".repeat(40))
        println("Total Students : ${stats["totalStudents"]}")
        println("Class Average  : ${"%.2f".format(stats["classAverage"])}")
        println("Pass Rate      : ${"%.1f".format(stats["passRate"])}%")
        println("Highest Score  : ${"%.1f".format(stats["highestScore"])}")
        println("Lowest Score   : ${"%.1f".format(stats["lowestScore"])}")
        println("Passed         : ${stats["passedCount"]} | Failed: ${stats["failedCount"]}")
        println("\nGrade Distribution: ${stats["gradeDistribution"]}")
        println("=".repeat(100))
    }
}
