package org.example.service

import org.example.model.Student

/**
 * GradeCalculator - Service class for grade computation logic.
 * Demonstrates functional programming with lambdas and higher-order functions.
 */
object GradeCalculator {

    /**
     * Lambda function for determining grade based on score.
     * Grade Scale:
     * - A: 70-100
     * - B: 60-69
     * - C: 50-59
     * - D: 45-49
     * - F: 0-44
     */
    val gradeRule: (Double) -> String = { score ->
        when {
            score >= 70 -> "A"
            score >= 60 -> "B"
            score >= 50 -> "C"
            score >= 45 -> "D"
            else -> "F"
        }
    }

    /**
     * Calculate total score from components.
     * @param attendance Attendance score (max 10%)
     * @param ca Continuous Assessment score (max 20%)
     * @param exam Examination score (max 70%)
     * @return Total score
     */
    fun calculateTotal(attendance: Double, ca: Double, exam: Double): Double {
        return attendance + ca + exam
    }

    /**
     * Calculate grade using the gradeRule lambda.
     * @param total The total score
     * @return Grade string (A, B, C, D, or F)
     */
    fun calculateGrade(total: Double): String = gradeRule(total)

    /**
     * Higher-order function: Apply a transformation to each student's total.
     * @param students List of students
     * @param transform Transformation function to apply
     * @return List of transformed values
     */
    fun <T> mapTotals(students: List<Student>, transform: (Double) -> T): List<T> {
        return students.map { transform(it.total) }
    }

    /**
     * Higher-order function: Filter students based on a predicate.
     * @param students List of students
     * @param predicate Filter condition
     * @return Filtered list of students
     */
    fun filterStudents(students: List<Student>, predicate: (Student) -> Boolean): List<Student> {
        return students.filter(predicate)
    }

    /**
     * Get students who failed (grade F).
     * Demonstrates use of filter higher-order function with lambda.
     */
    fun getFailedStudents(students: List<Student>): List<Student> {
        return students.filter { it.grade == "F" }
    }

    /**
     * Get students who passed (grade A, B, C, or D).
     */
    fun getPassedStudents(students: List<Student>): List<Student> {
        return students.filter { it.grade != "F" }
    }

    /**
     * Calculate class average.
     * @param students List of students
     * @return Average total score
     */
    fun calculateClassAverage(students: List<Student>): Double {
        return if (students.isNotEmpty()) {
            students.map { it.total }.average()
        } else {
            0.0
        }
    }

    /**
     * Calculate pass rate as percentage.
     * @param students List of students
     * @return Pass rate percentage
     */
    fun calculatePassRate(students: List<Student>): Double {
        return if (students.isNotEmpty()) {
            val passedCount = students.count { it.grade != "F" }
            (passedCount.toDouble() / students.size) * 100
        } else {
            0.0
        }
    }

    /**
     * Rank students by total score (descending).
     * @param students List of students
     * @return List of students sorted by total (highest first)
     */
    fun rankStudents(students: List<Student>): List<Student> {
        return students.sortedByDescending { it.total }
    }

    /**
     * Get grade distribution statistics.
     * @param students List of students
     * @return Map of grade to count
     */
    fun getGradeDistribution(students: List<Student>): Map<String, Int> {
        return students.groupingBy { it.grade }.eachCount()
    }
}
