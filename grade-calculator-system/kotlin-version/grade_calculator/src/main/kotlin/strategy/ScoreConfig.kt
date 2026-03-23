package org.example.strategy

/**
 * ScoreConfig - Open/Closed design point for score component definitions.
 *
 * WHY THIS EXISTS:
 * The original code hardcoded attendance max=10, CA max=20, exam max=70
 * in both Student.kt and ResultProcessor.kt. Adding a new component (e.g., a
 * lab quiz worth 10%, reducing the exam to 60%) required multiple file edits.
 *
 * HOW TO EXTEND:
 * Provide a different ScoreConfig implementation to change component structure.
 * Both GradeCalculator and ResultProcessor accept an optional ScoreConfig.
 *
 * Example — new config with a Lab component:
 *   val labConfig = ScoreConfig(
 *       components = listOf(
 *           ScoreComponent("Attendance", maxScore = 10.0),
 *           ScoreComponent("Lab",        maxScore = 10.0),
 *           ScoreComponent("CA",         maxScore = 10.0),
 *           ScoreComponent("Exam",       maxScore = 70.0),
 *       )
 *   )
 */
data class ScoreComponent(
    val name: String,
    val maxScore: Double
)

data class ScoreConfig(
    val components: List<ScoreComponent>
) {
    /** Sum of all component maxima (must equal 100 for a valid config). */
    val totalMax: Double get() = components.sumOf { it.maxScore }

    companion object {
        /**
         * The default configuration that matches the original system:
         *   Attendance (10) + CA (20) + Exam (70) = 100
         */
        val DEFAULT = ScoreConfig(
            components = listOf(
                ScoreComponent("Attendance", maxScore = 10.0),
                ScoreComponent("CA",         maxScore = 20.0),
                ScoreComponent("Exam",       maxScore = 70.0),
            )
        )

        /**
         * Example alternate config — Lab + Midterm + Exam.
         * Demonstrates how easy it is to add configs without changing
         * GradeCalculator, ResultProcessor, or the Student model.
         */
        val LAB_MIDTERM_FINAL = ScoreConfig(
            components = listOf(
                ScoreComponent("Lab",     maxScore = 10.0),
                ScoreComponent("Midterm", maxScore = 30.0),
                ScoreComponent("Final",   maxScore = 60.0),
            )
        )
    }
}
