package org.example.console

import org.example.io.ExcelReader
import org.example.io.ExcelWriter
import org.example.service.GradeCalculator
import org.example.service.ResultProcessor

// ─────────────────────────────────────────────────────────────────────────────
// ANSI color / box-drawing helpers (imported from Main.kt constants via
// object references; duplicating here keeps commands self-contained)
// ─────────────────────────────────────────────────────────────────────────────

private object CC {
    const val RESET   = "\u001B[0m"
    const val BOLD    = "\u001B[1m"
    const val DIM     = "\u001B[2m"
    const val RED     = "\u001B[31m"
    const val GREEN   = "\u001B[32m"
    const val YELLOW  = "\u001B[33m"
    const val CYAN    = "\u001B[36m"
    const val MAGENTA = "\u001B[35m"
    const val GRAY    = "\u001B[90m"
}

// Box chars (ASCII-safe for Windows)
private val isWin = System.getProperty("os.name")?.lowercase()?.contains("win") == true
private object BB {
    val TL = if (isWin) "+" else "┌"
    val TR = if (isWin) "+" else "┐"
    val BL = if (isWin) "+" else "└"
    val BR = if (isWin) "+" else "┘"
    val H  = if (isWin) "-" else "─"
    val V  = if (isWin) "|" else "│"
    val L  = if (isWin) "+" else "├"
    val R  = if (isWin) "+" else "┤"
}

// ─────────────────────────────────────────────────────────────────────────────
// Helper: colour a grade label
// ─────────────────────────────────────────────────────────────────────────────
private fun gradeColor(grade: String): String = when (grade) {
    "A", "A+", "A-", "4.0" -> CC.GREEN
    "B", "B+", "B-", "3.0" -> CC.CYAN
    "C", "C+", "C-", "2.0" -> CC.YELLOW
    "D", "D+", "D-", "1.0" -> CC.MAGENTA
    else                    -> CC.RED
}

// ─────────────────────────────────────────────────────────────────────────────
// COMMAND: help
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Prints the help table dynamically from whatever commands are registered.
 * No hardcoded command list — new commands appear here automatically.
 */
object HelpCommand : ConsoleCommand {
    override val names       = listOf("help", "?", "h")
    override val syntax      = "help"
    override val description = "Show all available commands"

    override fun execute(args: List<String>, context: ConsoleContext) {
        println("\n${CC.YELLOW}${CC.BOLD}COMMANDS:${CC.RESET}")
        println(BB.TL + BB.H.repeat(60) + BB.TR)
        ConsoleCommandRegistry.all()
            .filter { it.names.first() != "help" }   // print help last
            .forEach { cmd ->
                val line = "  ${CC.CYAN}${cmd.syntax.padEnd(22)}${CC.RESET}${cmd.description}"
                println("${BB.V}$line".padEnd(60) + BB.V)
            }
        // print help itself
        val helpLine = "  ${CC.CYAN}help".padEnd(22) + "${CC.RESET}Show this help"
        println("${BB.V}$helpLine".padEnd(60) + BB.V)
        println(BB.BL + BB.H.repeat(60) + BB.BR + "\n")
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMMAND: load
// ─────────────────────────────────────────────────────────────────────────────

object LoadCommand : ConsoleCommand {
    override val names       = listOf("load", "open", "l")
    override val syntax      = "load <file>"
    override val description = "Load students from an Excel (.xlsx) file"

    override fun execute(args: List<String>, context: ConsoleContext) {
        val path = args.getOrNull(0) ?: run {
            print("\n${CC.CYAN}>${CC.RESET} Path to .xlsx: ")
            readLine()?.trim() ?: ""
        }

        if (path.isEmpty()) {
            println("${CC.RED}✗${CC.RESET} No path provided\n")
            return
        }

        try {
            val loaded = ExcelReader.readExcel(path)
            if (loaded.isEmpty()) {
                println("${CC.RED}✗${CC.RESET} No students found in file\n")
                return
            }
            context.students    = loaded.toMutableList()
            context.isProcessed = false
            context.loadedFile  = path.substringAfterLast("/").substringAfterLast("\\")
            println("${CC.GREEN}✓${CC.RESET} Loaded ${context.students.size} students " +
                    "from ${CC.BOLD}${context.loadedFile}${CC.RESET}\n")
        } catch (e: Exception) {
            println("${CC.RED}✗${CC.RESET} Error: ${e.message}\n")
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMMAND: process
// ─────────────────────────────────────────────────────────────────────────────

object ProcessCommand : ConsoleCommand {
    override val names       = listOf("process", "calc", "p")
    override val syntax      = "process"
    override val description = "Calculate totals and assign grades"

    override fun execute(args: List<String>, context: ConsoleContext) {
        if (context.students.isEmpty()) {
            println("\n${CC.RED}✗${CC.RESET} No data — load a file first\n")
            return
        }
        if (context.isProcessed) {
            println("\n${CC.YELLOW}!${CC.RESET} Already processed\n")
            return
        }
        ResultProcessor.process(context.students)
        context.isProcessed = true
        println("\n${CC.GREEN}✓${CC.RESET} Processed ${context.students.size} students " +
                "[scheme: ${CC.CYAN}${GradeCalculator.strategy.schemeName}${CC.RESET}]\n")
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMMAND: view
// ─────────────────────────────────────────────────────────────────────────────

object ViewCommand : ConsoleCommand {
    override val names       = listOf("view", "list", "v")
    override val syntax      = "view"
    override val description = "View all students in a table"

    override fun execute(args: List<String>, context: ConsoleContext) {
        if (context.students.isEmpty()) {
            println("\n${CC.RED}✗${CC.RESET} No data\n")
            return
        }
        val status = if (context.isProcessed) "${CC.GREEN}processed${CC.RESET}"
                     else "${CC.YELLOW}raw${CC.RESET}"
        println()
        println("${CC.CYAN}${BB.TL}${BB.H.repeat(76)}${BB.TR}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET} STUDENTS  [$status]  ${CC.DIM}${context.loadedFile}${CC.RESET}"
            .padEnd(76 + CC.DIM.length + CC.RESET.length * 2) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.L}${BB.H.repeat(76)}${BB.R}${CC.RESET}")
        printStudentTable(context)
        println("${CC.CYAN}${BB.BL}${BB.H.repeat(76)}${BB.BR}${CC.RESET}\n")
    }

    fun printStudentTable(context: ConsoleContext) {
        println("${CC.CYAN}${BB.V}${CC.RESET} Name                 Code      Course           Att   CA   Exam  Total Grade"
            .padEnd(76) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.L}${BB.H.repeat(76)}${BB.R}${CC.RESET}")

        context.students.forEach { s ->
            val gc   = gradeColor(s.grade)
            val line = "  ${s.name.take(20).padEnd(20)} ${s.courseCode.padEnd(8)} " +
                       "${s.courseName.take(14).padEnd(14)} " +
                       "${"%.1f".format(s.attendance).padStart(4)} " +
                       "${"%.1f".format(s.ca).padStart(4)} " +
                       "${"%.1f".format(s.exam).padStart(4)} " +
                       "${"%.1f".format(s.total).padStart(6)} " +
                       "$gc${s.grade}${CC.RESET}"
            println("${CC.CYAN}${BB.V}${CC.RESET}$line".padEnd(76 + gc.length + CC.RESET.length) +
                    "${CC.CYAN}${BB.V}${CC.RESET}")
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMMAND: stats
// ─────────────────────────────────────────────────────────────────────────────

object StatsCommand : ConsoleCommand {
    override val names       = listOf("stats", "statistics", "s")
    override val syntax      = "stats"
    override val description = "View class statistics and grade distribution"

    override fun execute(args: List<String>, context: ConsoleContext) {
        if (!context.isProcessed) {
            println("\n${CC.RED}✗${CC.RESET} Run 'process' first\n")
            return
        }

        val stats = ResultProcessor.generateStatistics(context.students)
        val dist  = @Suppress("UNCHECKED_CAST")
                    (stats["gradeDistribution"] as? Map<String, Int>) ?: emptyMap()
        val labels = GradeCalculator.strategy.gradeLabels

        println()
        println("${CC.CYAN}${BB.TL}${BB.H.repeat(46)}${BB.TR}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET} ${CC.BOLD}STATISTICS${CC.RESET}".padEnd(46 + CC.BOLD.length + CC.RESET.length) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.L}${BB.H.repeat(46)}${BB.R}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET}  Scheme            : ${GradeCalculator.strategy.schemeName}".padEnd(46) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET}  Total Students    : ${stats["totalStudents"]}".padEnd(46) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET}  Class Average     : ${"%.2f".format(stats["classAverage"])}".padEnd(46) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET}  Pass Rate         : ${"%.1f".format(stats["passRate"])}%".padEnd(46) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET}  Highest Score     : ${"%.1f".format(stats["highestScore"])}".padEnd(46) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET}  Lowest Score      : ${"%.1f".format(stats["lowestScore"])}".padEnd(46) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET}  Passed            : ${stats["passedCount"]}".padEnd(46) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET}  Failed            : ${stats["failedCount"]}".padEnd(46) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.L}${BB.H.repeat(46)}${BB.R}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET} ${CC.BOLD}Grade Distribution${CC.RESET}".padEnd(46 + CC.BOLD.length + CC.RESET.length) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.L}${BB.H.repeat(46)}${BB.R}${CC.RESET}")

        labels.forEach { grade ->
            val count = dist[grade] ?: 0
            val gc    = gradeColor(grade)
            val bar   = "#".repeat(count)
            println("${CC.CYAN}${BB.V}${CC.RESET}  $gc${grade.padEnd(4)}${CC.RESET}: ${count.toString().padStart(3)}  $bar"
                .padEnd(46 + gc.length + CC.RESET.length) + "${CC.CYAN}${BB.V}${CC.RESET}")
        }

        println("${CC.CYAN}${BB.BL}${BB.H.repeat(46)}${BB.BR}${CC.RESET}\n")
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMMAND: rank
// ─────────────────────────────────────────────────────────────────────────────

object RankCommand : ConsoleCommand {
    override val names       = listOf("rank", "rankings", "r")
    override val syntax      = "rank"
    override val description = "Show students ranked by total score"

    override fun execute(args: List<String>, context: ConsoleContext) {
        if (!context.isProcessed) {
            println("\n${CC.RED}✗${CC.RESET} Run 'process' first\n")
            return
        }

        val ranked = GradeCalculator.rankStudents(context.students)
        println()
        println("${CC.CYAN}${BB.TL}${BB.H.repeat(58)}${BB.TR}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET} ${CC.BOLD}RANKINGS${CC.RESET}".padEnd(58 + CC.BOLD.length + CC.RESET.length) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.L}${BB.H.repeat(58)}${BB.R}${CC.RESET}")
        println("${CC.CYAN}${BB.V}${CC.RESET} #   Name                     Total   Grade".padEnd(58) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.L}${BB.H.repeat(58)}${BB.R}${CC.RESET}")

        ranked.forEachIndexed { i, s ->
            val rankStr = when (i) {
                0    -> "${CC.YELLOW}1${CC.RESET}  "
                1    -> "${CC.GRAY}2${CC.RESET}  "
                2    -> "${CC.RED}3${CC.RESET}  "
                else -> "${i + 1}".padEnd(3)
            }
            val gc   = gradeColor(s.grade)
            val line = "  $rankStr${s.name.take(23).padEnd(23)} " +
                       "${"%.1f".format(s.total).padStart(7)}   $gc${s.grade}${CC.RESET}"
            println("${CC.CYAN}${BB.V}${CC.RESET}$line".padEnd(58 + gc.length + CC.RESET.length) + "${CC.CYAN}${BB.V}${CC.RESET}")
        }

        println("${CC.CYAN}${BB.BL}${BB.H.repeat(58)}${BB.BR}${CC.RESET}\n")
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMMAND: filter
// ─────────────────────────────────────────────────────────────────────────────

object FilterCommand : ConsoleCommand {
    override val names       = listOf("filter", "find", "f")
    override val syntax      = "filter <grade>"
    override val description = "Filter and display students by grade label"

    override fun execute(args: List<String>, context: ConsoleContext) {
        if (!context.isProcessed) {
            println("\n${CC.RED}✗${CC.RESET} Run 'process' first\n")
            return
        }

        val validLabels = GradeCalculator.strategy.gradeLabels
        val target = (args.getOrNull(0) ?: run {
            print("\n${CC.CYAN}>${CC.RESET} Grade (${validLabels.joinToString("/")}): ")
            readLine()?.trim() ?: ""
        }).uppercase()

        if (target !in validLabels) {
            println("${CC.RED}✗${CC.RESET} Invalid grade. Valid: ${validLabels.joinToString(", ")}\n")
            return
        }

        val filtered = context.students.filter { it.grade == target }
        if (filtered.isEmpty()) {
            println("${CC.YELLOW}!${CC.RESET} No students with grade $target\n")
            return
        }

        val gc = gradeColor(target)
        println()
        println("${CC.CYAN}${BB.TL}${BB.H.repeat(76)}${BB.TR}${CC.RESET}")
        println("${CC.CYAN}│${CC.RESET} GRADE $gc$target${CC.RESET} — ${filtered.size} students"
            .padEnd(76 + gc.length + CC.RESET.length) + "${CC.CYAN}${BB.V}${CC.RESET}")
        println("${CC.CYAN}${BB.L}${BB.H.repeat(76)}${BB.R}${CC.RESET}")

        val sub = ConsoleContext(filtered.toMutableList(), true, context.loadedFile)
        ViewCommand.printStudentTable(sub)

        println("${CC.CYAN}${BB.BL}${BB.H.repeat(76)}${BB.BR}${CC.RESET}\n")
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMMAND: export
// ─────────────────────────────────────────────────────────────────────────────

object ExportCommand : ConsoleCommand {
    override val names       = listOf("export", "save", "e")
    override val syntax      = "export <file>"
    override val description = "Export all processed results to an Excel file"

    override fun execute(args: List<String>, context: ConsoleContext) {
        if (!context.isProcessed) {
            println("\n${CC.RED}✗${CC.RESET} Run 'process' first\n")
            return
        }

        val path = args.getOrNull(0) ?: run {
            print("${CC.CYAN}>${CC.RESET} Output path (.xlsx): ")
            readLine()?.trim() ?: ""
        }

        if (path.isEmpty()) {
            println("${CC.RED}✗${CC.RESET} No path provided\n")
            return
        }

        try {
            ExcelWriter.writeResults(context.students, path)
            println("${CC.GREEN}✓${CC.RESET} Exported to $path\n")
        } catch (e: Exception) {
            println("${CC.RED}✗${CC.RESET} Export error: ${e.message}\n")
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMMAND: export-failed
// ─────────────────────────────────────────────────────────────────────────────

object ExportFailedCommand : ConsoleCommand {
    override val names       = listOf("export-failed", "failed", "ef")
    override val syntax      = "export-failed"
    override val description = "Export only failed students to Excel"

    override fun execute(args: List<String>, context: ConsoleContext) {
        if (!context.isProcessed) {
            println("\n${CC.RED}✗${CC.RESET} Run 'process' first\n")
            return
        }

        val failed = GradeCalculator.getFailedStudents(context.students)
        if (failed.isEmpty()) {
            println("\n${CC.GREEN}✓${CC.RESET} No failed students — nothing to export\n")
            return
        }

        print("${CC.CYAN}>${CC.RESET} Output path (.xlsx): ")
        val path = readLine()?.trim() ?: ""
        if (path.isEmpty()) {
            println("${CC.RED}✗${CC.RESET} No path provided\n")
            return
        }

        try {
            ExcelWriter.writeFailedStudents(failed, path)
            println("${CC.GREEN}✓${CC.RESET} Exported ${failed.size} failed students to $path\n")
        } catch (e: Exception) {
            println("${CC.RED}✗${CC.RESET} Export error: ${e.message}\n")
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// COMMAND: scheme  (NEW — demonstrates OCP extension with zero core changes)
// ─────────────────────────────────────────────────────────────────────────────

object SchemeCommand : ConsoleCommand {
    override val names       = listOf("scheme", "scale", "sc")
    override val syntax      = "scheme [standard|gpa|plusminus]"
    override val description = "Switch the active grading scheme"

    override fun execute(args: List<String>, context: ConsoleContext) {
        val choice = args.getOrNull(0)?.lowercase() ?: run {
            println("\n${CC.CYAN}Available grading schemes:${CC.RESET}")
            println("  1. standard  — A / B / C / D / F  (default)")
            println("  2. gpa       — 4.0 / 3.0 / 2.0 / 1.0 / 0.0")
            println("  3. plusminus — A+ / A / A- / B+ … / F")
            print("\n${CC.CYAN}>${CC.RESET} Choose (standard/gpa/plusminus): ")
            readLine()?.trim()?.lowercase() ?: ""
        }

        val (strategy, label) = when (choice) {
            "standard", "1" ->
                org.example.strategy.StandardGradingStrategy to "Standard (A–F)"
            "gpa", "2" ->
                org.example.strategy.GpaGradingStrategy to "GPA (4.0 Scale)"
            "plusminus", "plus", "3" ->
                org.example.strategy.PlusMinusGradingStrategy to "Plus/Minus (A+–F)"
            else -> {
                println("${CC.RED}✗${CC.RESET} Unknown scheme: $choice\n")
                return
            }
        }

        GradeCalculator.setStrategy(strategy)
        // If data was already processed, re-process with the new scheme
        if (context.isProcessed) {
            ResultProcessor.process(context.students)
            println("${CC.GREEN}✓${CC.RESET} Switched to ${CC.CYAN}$label${CC.RESET} and re-processed grades\n")
        } else {
            println("${CC.GREEN}✓${CC.RESET} Switched to ${CC.CYAN}$label${CC.RESET}\n")
        }
    }
}
