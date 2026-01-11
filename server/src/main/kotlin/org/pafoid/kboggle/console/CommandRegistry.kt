package org.pafoid.kboggle.console

object CommandRegistry {
    private val commands = mutableMapOf<String, Command>()
    private var pendingConfirmation: (() -> String)? = null

    fun register(command: Command) {
        commands[command.name] = command
    }

    fun register(commands: List<Command>) {
        commands.map {
            this.commands[it.name] = it
        }
    }

    fun execute(input: String): String {
        val trimmedInput = input.trim().lowercase()

        // Check for confirmation response
        if (pendingConfirmation != null) {
            return when (trimmedInput) {
                "y", "yes" -> {
                    val result = pendingConfirmation!!.invoke()
                    pendingConfirmation = null
                    result
                }
                "n", "no" -> {
                    pendingConfirmation = null
                    "Operation cancelled."
                }
                else -> "Please confirm with 'y' or 'n'"
            }
        }

        val parts = input.trim().split(" ")
        val commandName = parts[0].lowercase()
        val args = parts.drop(1)

        val command = commands[commandName]
        return command?.execute(args) ?: "Unknown command: $commandName"
    }

    fun requestConfirmation(message: String, action: () -> String) {
        pendingConfirmation = action
        println("$message (y/n)")
    }

    fun listCommands(): String {
        return commands.values.joinToString("\n") {
            "${it.name} - ${it.description}"
        }
    }
}