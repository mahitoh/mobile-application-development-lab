package org.example.console

import org.example.model.Student

/**
 * ConsoleContext - Shared mutable state passed to every [ConsoleCommand].
 *
 * Commands read from and write to this context instead of accessing
 * private fields from a monolithic ConsoleApp object. This makes each
 * command independently testable and keeps state in one place.
 */
data class ConsoleContext(
    var students: MutableList<Student> = mutableListOf(),
    var isProcessed: Boolean = false,
    var loadedFile: String = ""
)
