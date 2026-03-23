package org.example.console

/**
 * ConsoleCommand - Open/Closed design point for the console menu.
 *
 * WHY THIS EXISTS:
 * The original ConsoleApp had a giant `when (command)` block.
 * Adding a new CLI command required opening that block and editing it —
 * violating the Open/Closed Principle.
 *
 * HOW TO EXTEND:
 * Implement this interface, register the instance with [ConsoleCommandRegistry],
 * and the command becomes available automatically. No edits to ConsoleApp.
 *
 * Example — adding a "median" command:
 *   object MedianCommand : ConsoleCommand {
 *       override val names  = listOf("median")
 *       override val syntax = "median"
 *       override val description = "Print the median score"
 *       override fun execute(args: List<String>, context: ConsoleContext) {
 *           val sorted = context.students.map { it.total }.sorted()
 *           println("Median: ${sorted[sorted.size / 2]}")
 *       }
 *   }
 *   // In main() or a setup block:
 *   ConsoleCommandRegistry.register(MedianCommand)
 */
interface ConsoleCommand {

    /**
     * One or more keyword aliases that trigger this command.
     * The first element is the canonical name shown in help output.
     * Example: listOf("load", "open", "l")
     */
    val names: List<String>

    /**
     * Short usage string shown in the help table.
     * Example: "load <file>"
     */
    val syntax: String

    /**
     * One-line description shown in the help table.
     * Example: "Load students from an Excel file"
     */
    val description: String

    /**
     * Execute the command.
     * @param args   Remaining tokens after the command keyword
     * @param context Shared mutable state (students list, processed flag, etc.)
     */
    fun execute(args: List<String>, context: ConsoleContext)
}
