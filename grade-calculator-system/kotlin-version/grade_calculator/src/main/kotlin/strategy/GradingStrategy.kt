package org.example.strategy

/**
 * GradingStrategy - Interface for pluggable grading scales.
 * Adheres to the Strategy Pattern and Open/Closed Principle.
 */
interface GradingStrategy {
    val schemeName: String
    val gradeLabels: List<String>
    
    /** Assign a grade label based on a numerical score (0-100). */
    fun assign(score: Double): String
    
    /** Determine if a grade label is considered passing. */
    fun isPassing(grade: String): Boolean

    /** Get the GPA value (4.0 scale) based on numerical score. */
    fun getGpa(score: Double): Double

    /** Get the minimum score required for a specific grade. */
    fun getMinScore(grade: String): Double
}

/**
 * Standard A-F Grading Strategy.
 */
object StandardGradingStrategy : GradingStrategy {
    override val schemeName = "Standard (A–F)"
    override val gradeLabels = listOf("A", "B", "C", "D", "F")

    override fun assign(score: Double): String = when {
        score >= 70.0 -> "A"
        score >= 60.0 -> "B"
        score >= 50.0 -> "C"
        score >= 45.0 -> "D"
        else -> "F"
    }

    override fun isPassing(grade: String): Boolean = grade != "F"

    override fun getGpa(score: Double): Double = when {
        score >= 70.0 -> 4.0
        score >= 60.0 -> 3.0
        score >= 50.0 -> 2.0
        score >= 45.0 -> 1.0
        else -> 0.0
    }

    override fun getMinScore(grade: String): Double = when(grade) {
        "A" -> 70.0
        "B" -> 60.0
        "C" -> 50.0
        "D" -> 45.0
        else -> 0.0
    }
}

/**
 * GPA 4.0 Scale Strategy.
 */
object GpaGradingStrategy : GradingStrategy {
    override val schemeName = "GPA (4.0 Scale)"
    override val gradeLabels = listOf("4.0", "3.0", "2.0", "1.0", "0.0")

    override fun assign(score: Double): String = when {
        score >= 80.0 -> "4.0"
        score >= 70.0 -> "3.0"
        score >= 60.0 -> "2.0"
        score >= 50.0 -> "1.0"
        else -> "0.0"
    }

    override fun isPassing(grade: String): Boolean = grade != "0.0"

    override fun getGpa(score: Double): Double = when {
        score >= 80.0 -> 4.0
        score >= 70.0 -> 3.0
        score >= 60.0 -> 2.0
        score >= 50.0 -> 1.0
        else -> 0.0
    }

    override fun getMinScore(grade: String): Double = when(grade) {
        "4.0" -> 80.0
        "3.0" -> 70.0
        "2.0" -> 60.0
        "1.0" -> 50.0
        else -> 0.0
    }
}

/**
 * Plus/Minus Grading Strategy.
 */
object PlusMinusGradingStrategy : GradingStrategy {
    override val schemeName = "Plus/Minus (A+–F)"
    override val gradeLabels = listOf("A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "F")

    override fun assign(score: Double): String = when {
        score >= 90.0 -> "A+"
        score >= 80.0 -> "A"
        score >= 75.0 -> "A-"
        score >= 70.0 -> "B+"
        score >= 65.0 -> "B"
        score >= 60.0 -> "B-"
        score >= 55.0 -> "C+"
        score >= 50.0 -> "C"
        score >= 45.0 -> "C-"
        score >= 40.0 -> "D+"
        score >= 35.0 -> "D"
        else -> "F"
    }

    override fun isPassing(grade: String): Boolean = grade != "F"

    override fun getGpa(score: Double): Double = when {
        score >= 80.0 -> 4.0
        score >= 75.0 -> 3.7
        score >= 70.0 -> 3.3
        score >= 65.0 -> 3.0
        score >= 60.0 -> 2.7
        score >= 55.0 -> 2.3
        score >= 50.0 -> 2.0
        score >= 45.0 -> 1.7
        score >= 40.0 -> 1.3
        score >= 35.0 -> 1.0
        else -> 0.0
    }

    override fun getMinScore(grade: String): Double = when(grade) {
        "A+" -> 90.0
        "A" -> 80.0
        "A-" -> 75.0
        "B+" -> 70.0
        "B" -> 65.0
        "B-" -> 60.0
        "C+" -> 55.0
        "C" -> 50.0
        "C-" -> 45.0
        "D+" -> 40.0
        "D" -> 35.0
        else -> 0.0
    }
}