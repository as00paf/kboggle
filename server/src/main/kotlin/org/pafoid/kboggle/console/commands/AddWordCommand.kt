package org.pafoid.kboggle.console.commands

import game.Boggle
import org.pafoid.kboggle.console.Command
import org.pafoid.kboggle.console.CommandRegistry
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class AddWordCommand : Command {
    override val name = "addword"
    override val description = "Add a word to dictionary (usage: addword <word>)"

    private val dictionaryPath = Boggle.DICTIONARY
    private val backupDir = "/backups"

    override fun execute(args: List<String>): String {
        if (args.isEmpty()) {
            return "Usage: addword <word>"
        }

        val word = args[0].lowercase().trim()

        // Validation
        if (!word.matches(Regex("[a-zàâäçéèêëïîôùûü]+"))) {
            return "Error: Word must contain only letters"
        }

        if (word.length < 3) {
            return "Error: Word must be at least 3 characters long"
        }

        if (word.length > 16) {
            return "Error: Word is too long (max 16 characters)"
        }

        val dictionaryFile = File(dictionaryPath)

        if (!dictionaryFile.exists()) {
            return "Error: Dictionary file not found at $dictionaryPath"
        }

        // Check if word already exists
        val existingWords = dictionaryFile.readLines().map { it.lowercase().trim() }
        if (existingWords.contains(word)) {
            return "Word '$word' already exists in dictionary."
        }

        // Request confirmation with details
        val currentSize = existingWords.size
        CommandRegistry.requestConfirmation(
            """
            Add word '$word' to dictionary?
            Current dictionary size: $currentSize words
            A backup will be created automatically.
            """.trimIndent()
        ) {
            addWordToDictionary(word, dictionaryFile, existingWords)
        }

        return ""
    }

    private fun addWordToDictionary(word: String, file: File, existingWords: List<String>): String {
        return try {
            // Create backup first
            createBackup(file)

            // Add word in alphabetical order
            val updatedWords = (existingWords + word).sorted()
            file.writeText(updatedWords.joinToString("\n"))

            """
            ✓ Successfully added '$word' to dictionary
            Dictionary size: ${existingWords.size} → ${updatedWords.size} words
            Backup created in $backupDir
            """.trimIndent()
        } catch (e: Exception) {
            "✗ Error adding word: ${e.message}"
        }
    }

    private fun createBackup(file: File) {
        val backupDirectory = File(backupDir)
        if (!backupDirectory.exists()) {
            backupDirectory.mkdirs()
        }

        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val backupFile = File(backupDirectory, "dictionary_backup_$timestamp.txt")

        file.copyTo(backupFile, overwrite = false)
    }
}