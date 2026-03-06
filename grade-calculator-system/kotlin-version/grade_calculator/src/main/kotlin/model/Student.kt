package org.example.model

/**
 * Student data class representing a student's academic record.
 * Demonstrates OOP principles with encapsulation and data modeling.
 *
 * @property name Student's full name
 * @property courseCode Course identifier (e.g., CS101)
 * @property courseName Full course name
 * @property attendance Attendance score (max 10%)
 * @property ca Continuous Assessment score (max 20%)
 * @property exam Examination score (max 70%)
 * @property total Computed total score
 * @property grade Assigned grade based on total
 */
data class Student(
    val name: String,
    val courseCode: String,
    val courseName: String,
    val attendance: Double,
    val ca: Double,
    val exam: Double,
    var total: Double = 0.0,
    var grade: String = ""
) {
    /**
     * Calculate the total score from all components.
     * Formula: Total = Attendance + CA + Exam
     * @return The calculated total score
     */
    fun calculateTotal(): Double {
        total = attendance + ca + exam
        return total
    }

    /**
     * Assign grade based on the total score using the grading scale.
     * Grade Scale:
     * - A: 70-100
     * - B: 60-69
     * - C: 50-59
     * - D: 45-49
     * - F: 0-44
     * @return The assigned grade
     */
    fun assignGrade(): String {
        grade = when {
            total >= 70 -> "A"
            total >= 60 -> "B"
            total >= 50 -> "C"
            total >= 45 -> "D"
            else -> "F"
        }
        return grade
    }

    /**
     * Process the student record: calculate total and assign grade.
     * Convenience method combining both operations.
     */
    fun process() {
        calculateTotal()
        assignGrade()
    }

    override fun toString(): String {
        return "Student(name='$name', course='$courseCode - $courseName', " +
                "attendance=$attendance, ca=$ca, exam=$exam, total=$total, grade='$grade')"
    }
}
