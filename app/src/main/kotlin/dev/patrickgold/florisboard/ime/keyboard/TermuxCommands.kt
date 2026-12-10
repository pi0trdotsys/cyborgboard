package dev.patrickgold.florisboard.ime.keyboard

/** The command snippets shown on the Termux panel of the Programmer layout; one command per line. */
object TermuxCommands {
    const val MAX_COMMANDS = 20

    val DEFAULTS: String = listOf(
        "ls -la", "cd ..", "cd ~", "pwd",
        "clear", "exit", "pkg install ", "pkg update",
        "pkg upgrade", "pkg search ", "git status", "git add .",
        "git commit -m \"\"", "git push", "git pull", "nano ",
        "python ", "chmod +x ", "./", " && ",
    ).joinToString("\n")

    /** Blank lines are dropped, spaces at the end of a line are kept (e.g. "nano "), the list is capped. */
    fun parse(text: String): List<String> =
        text.split('\n').map { it.trimEnd('\r') }.filter { it.isNotBlank() }.distinct().take(MAX_COMMANDS)

    fun format(commands: List<String>): String = commands.joinToString("\n")
}
