package org.example.model

import org.example.service.GradeCalculator

/**
 * Student data class representing a student's academic record.
 * Demonstrates OOP principles with encapsulation and data modelling.
 *
 * OPEN FOR EXTENSION (OCP):
 * Grade assignment is fully delegated to [GradeCalculator.strategy].
 * Changing the grading scale requires only swapping the strategy —
 * this class never needs to be modified.
 *
 * @property name       Student's full name
 * @property courseCode Course identifier (e.g., CS101)
 * @property courseName Full course name
 * @property attendance Attendance score (default max 10)
 * @property ca         Continuous Assessment score (default max 20)
 * @property exam       Examination score (default max 70)
 * @property total      Computed total score
 * @property grade      Assigned grade (populated after [process] is called)
 */
data class Student(
    val name: String,
    val courseCode: String,
    val courseName: String,
    val scores: Map<String, Double>, // Component Name -> Score
    var total: Double = 0.0,
    var grade: String = "",
    var gpa: Double = 0.0
) {
    /**
     * Get specific score component by name.
     */
    fun getScore(componentName: String): Double = scores[componentName] ?: 0.0

    // Convenience getters for old structure compatibility in UI
    val attendance: Double get() = getScore("Attendance")
    val ca: Double get() = getScore("CA")
    val exam: Double get() = getScore("Exam")

    fun calculateTotal(): Double {
        total = scores.values.sum()
        return total
    }

    fun assignGrade(): String {
        grade = GradeCalculator.calculateGrade(total)
        gpa = GradeCalculator.strategy.getGpa(total)
        return grade
    }

    fun process() {
        calculateTotal()
        assignGrade()
    }

    override fun toString(): String =
        "Student(name='$name', course='$courseCode - $courseName', " +
        "scores=$scores, total=$total, grade='$grade')"
}
