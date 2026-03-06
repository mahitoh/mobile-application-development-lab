package org.example.service

import org.example.model.Student

/**
 * ResultProcessor - Service class for processing student results.
 * Orchestrates the grade calculation workflow using higher-order functions.
 */
object ResultProcessor {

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
     * Demonstrates functional approach - creates new processed copies.
     * @param students List of students to process
     * @return List of processed student data
     */
    fun processWithMap(students: List<Student>): List<Student> {
        return students.map { student ->
            student.apply {
                calculateTotal()
                assignGrade()
            }
        }
    }

    /**
     * Validate student data before processing.
     * @param student The student to validate
     * @return Pair of (isValid, errorMessage)
     */
    fun validateStudent(student: Student): Pair<Boolean, String> {
        return when {
            student.name.isBlank() -> Pair(false, "Student name is empty")
            student.attendance < 0 || student.attendance > 10 ->
                Pair(false, "Attendance must be between 0 and 10")
            student.ca < 0 || student.ca > 20 ->
                Pair(false, "CA must be between 0 and 20")
            student.exam < 0 || student.exam > 70 ->
                Pair(false, "Exam must be between 0 and 70")
            else -> Pair(true, "Valid")
        }
    }

    /**
     * Validate all students and return validation results.
     * @param students List of students to validate
     * @return List of validation results (studentName, isValid, message)
     */
    fun validateAll(students: List<Student>): List<Triple<String, Boolean, String>> {
        return students.map { student ->
            val (isValid, message) = validateStudent(student)
            Triple(student.name, isValid, message)
        }
    }

    /**
     * Process only valid students.
     * @param students List of students
     * @return List of valid processed students
     */
    fun processValidOnly(students: List<Student>): List<Student> {
        return students
            .filter { validateStudent(it).first }
            .also { validStudents ->
                validStudents.forEach { it.process() }
            }
    }

    /**
     * Generate summary statistics for processed students.
     * @param students List of processed students
     * @return Statistics map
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
            "passedCount" to students.count { it.grade != "F" },
            "failedCount" to students.count { it.grade == "F" }
        )
    }

    /**
     * Print student results to console.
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

        // Print statistics
        val stats = generateStatistics(students)
        println("\nSTATISTICS:")
        println("-".repeat(40))
        println("Total Students: ${stats["totalStudents"]}")
        println("Class Average: ${"%.2f".format(stats["classAverage"])}")
        println("Pass Rate: ${"%.1f".format(stats["passRate"])}%")
        println("Highest Score: ${"%.1f".format(stats["highestScore"])}")
        println("Lowest Score: ${"%.1f".format(stats["lowestScore"])}")
        println("Passed: ${stats["passedCount"]} | Failed: ${stats["failedCount"]}")
        println("\nGrade Distribution: ${stats["gradeDistribution"]}")
        println("=".repeat(100))
    }
}
