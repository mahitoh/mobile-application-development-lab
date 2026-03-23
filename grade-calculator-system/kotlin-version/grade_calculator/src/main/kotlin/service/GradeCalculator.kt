package org.example.service

import org.example.model.Student
import org.example.strategy.GradingStrategy
import org.example.strategy.StandardGradingStrategy

/**
 * GradeCalculator - Service class for grade computation logic.
 *
 * OPEN FOR EXTENSION (OCP):
 * All grade-assignment logic is delegated to a [GradingStrategy].
 * To switch grading scales (e.g., GPA, Plus/Minus), simply supply a
 * different strategy — zero changes to this file or any other class.
 *
 * CLOSED FOR MODIFICATION:
 * The calculation pipeline (calculateTotal, calculateGrade, rank, etc.)
 * never needs to change when a new grading policy is introduced.
 *
 * Usage:
 *   // Default — StandardGradingStrategy (A/B/C/D/F)
 *   GradeCalculator.calculateGrade(55.0)
 *
 *   // With a custom strategy
 *   GradeCalculator.withStrategy(GpaGradingStrategy).calculateGrade(55.0)
 */
object GradeCalculator {

    // ─────────────────────────────────────────────────────────────────
    // Active strategy (defaults to the original A–F scale)
    // ─────────────────────────────────────────────────────────────────

    /** The currently active grading strategy. Swap this to change behavior. */
    var strategy: GradingStrategy = StandardGradingStrategy
        private set

    /**
     * Returns a scoped view of GradeCalculator that uses [newStrategy],
     * without permanently replacing the global strategy.
     *
     * Example:
     *   val gpaCalc = GradeCalculator.withStrategy(GpaGradingStrategy)
     *   val grade   = gpaCalc.calculateGrade(78.0)   // "3.0"
     */
    fun withStrategy(newStrategy: GradingStrategy): ScopedCalculator =
        ScopedCalculator(newStrategy)

    /**
     * Permanently sets the active strategy for the entire application run.
     * Call this once at startup (e.g., based on a config file setting).
     */
    fun setStrategy(newStrategy: GradingStrategy) {
        strategy = newStrategy
    }

    // ─────────────────────────────────────────────────────────────────
    // Lambda façade — kept for backward compat & demo of lambda concept
    // ─────────────────────────────────────────────────────────────────

    /**
     * Lambda that delegates to the active strategy.
     * Demonstrates functional programming concept while staying extensible.
     */
    val gradeRule: (Double) -> String = { score -> strategy.assign(score) }

    // ─────────────────────────────────────────────────────────────────
    // Core calculation methods
    // ─────────────────────────────────────────────────────────────────

    /**
     * Calculate total score from individual components.
     * @param attendance Attendance score
     * @param ca Continuous Assessment score
     * @param exam Examination score
     * @return Summed total score
     */
    fun calculateTotal(attendance: Double, ca: Double, exam: Double): Double =
        attendance + ca + exam

    /**
     * Assign a grade using the active [strategy].
     * @param total The total score
     * @return Grade string as defined by the strategy (e.g., "A", "3.0", "B+")
     */
    fun calculateGrade(total: Double): String = strategy.assign(total)

    /**
     * Higher-order function: Apply a transformation to each student's total.
     * Demonstrates HOF / functional programming concepts.
     */
    fun <T> mapTotals(students: List<Student>, transform: (Double) -> T): List<T> =
        students.map { transform(it.total) }

    /**
     * Higher-order function: Filter students based on a predicate.
     */
    fun filterStudents(students: List<Student>, predicate: (Student) -> Boolean): List<Student> =
        students.filter(predicate)

    /**
     * Get students who failed according to the active strategy.
     */
    fun getFailedStudents(students: List<Student>): List<Student> =
        students.filter { !strategy.isPassing(it.grade) }

    /**
     * Get students who passed according to the active strategy.
     */
    fun getPassedStudents(students: List<Student>): List<Student> =
        students.filter { strategy.isPassing(it.grade) }

    /**
     * Calculate the class average total score.
     */
    fun calculateClassAverage(students: List<Student>): Double =
        if (students.isNotEmpty()) students.map { it.total }.average() else 0.0

    /**
     * Calculate pass rate as a percentage using the active strategy's pass rule.
     */
    fun calculatePassRate(students: List<Student>): Double {
        if (students.isEmpty()) return 0.0
        val passed = students.count { strategy.isPassing(it.grade) }
        return (passed.toDouble() / students.size) * 100
    }

    /**
     * Rank students by total score (descending).
     */
    fun rankStudents(students: List<Student>): List<Student> =
        students.sortedByDescending { it.total }

    /**
     * Get grade distribution count map.
     * Returns counts for all grade labels the active strategy defines,
     * including zeroes for grades with no students.
     */
    fun getGradeDistribution(students: List<Student>): Map<String, Int> {
        val counts = students.groupingBy { it.grade }.eachCount()
        // Ensure every label from the strategy appears (even if count = 0)
        return strategy.gradeLabels.associateWith { label -> counts[label] ?: 0 }
    }

    // ─────────────────────────────────────────────────────────────────
    // Scoped calculator (returned by withStrategy)
    // ─────────────────────────────────────────────────────────────────

    /**
     * A lightweight calculator bound to a specific [GradingStrategy].
     * Does NOT mutate the global GradeCalculator strategy.
     */
    class ScopedCalculator(private val scopeStrategy: GradingStrategy) {

        fun calculateGrade(total: Double): String = scopeStrategy.assign(total)

        fun getFailedStudents(students: List<Student>): List<Student> =
            students.filter { !scopeStrategy.isPassing(it.grade) }

        fun getPassedStudents(students: List<Student>): List<Student> =
            students.filter { scopeStrategy.isPassing(it.grade) }

        fun getGradeDistribution(students: List<Student>): Map<String, Int> {
            val counts = students.groupingBy { it.grade }.eachCount()
            return scopeStrategy.gradeLabels.associateWith { counts[it] ?: 0 }
        }
    }
}
