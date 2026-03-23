package org.example.console

/**
 * ConsoleCommandRegistry - Central registry for all [ConsoleCommand] objects.
 *
 * OPEN FOR EXTENSION:
 * Call [register] to add a new command at startup — the help menu and
 * dispatch loop update automatically. No edits to ConsoleApp needed.
 *
 * Example:
 *   ConsoleCommandRegistry.register(MedianCommand)
 *   ConsoleCommandRegistry.register(GpaSchemeCommand)
 */
object ConsoleCommandRegistry {

    private val commands: MutableList<ConsoleCommand> = mutableListOf()

    /** Register one or more commands. */
    fun register(vararg cmds: ConsoleCommand) {
        commands.addAll(cmds)
    }

    /**
     * Dispatch an input token to the matching command, if any.
     * @param token   The first word the user typed (e.g. "load")
     * @param args    Remaining tokens after the command keyword
     * @param context Shared mutable state
     * @return true if a command was found and executed, false otherwise
     */
    fun dispatch(token: String, args: List<String>, context: ConsoleContext): Boolean {
        val cmd = commands.find { token in it.names } ?: return false
        cmd.execute(args, context)
        return true
    }

    /** All registered commands, in registration order. */
    fun all(): List<ConsoleCommand> = commands.toList()
}
