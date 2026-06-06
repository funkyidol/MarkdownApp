package com.funyidol.markdownapp.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Manages all file I/O operations for the Markdown editor.
 * All public methods are suspend and run on [Dispatchers.IO].
 */
object LocalFileManager {
    /**
     * Initializes the workspace directory at the given path.
     * Populates it with template markdown files if empty.
     */
    suspend fun initializeWorkspace(workspaceDir: File): File = withContext(Dispatchers.IO) {
        if (!workspaceDir.exists()) {
            workspaceDir.mkdirs()
        }

        val files = workspaceDir.listFiles()
        if (files.isNullOrEmpty()) {
            createDefaultFiles(workspaceDir)
        }

        workspaceDir
    }

    private suspend fun createDefaultFiles(workspaceDir: File) = withContext(Dispatchers.IO) {
        val welcomeFile = File(workspaceDir, "Welcome.md")
        welcomeFile.writeText(
            """# Welcome to MarkdownApp!
            |
            |This is a powerful Markdown editor built with **Compose Multiplatform** and **Material 3**.
            |
            |## Features
            |* **Split Editor**: Edit on the left, see HTML preview on the right.
            |* **Live Document Stats**: Line, column, word, and character counters.
            |* **Document Outline**: Fast-jump between sections with the header sidebar.
            |* **Workspace Explorer**: Manage your files and folders inside the app.
            |
            |### Getting Started
            |1. Click on the headers in the **Outline Sidebar** to navigate quickly.
            |2. Create new files using the top bar actions or Folder Explorer sidebar.
            |3. Try editing this text! See the live preview and outline update in real-time.
            |
            |Happy writing!
            """.trimMargin()
        )

        val formattingGuide = File(workspaceDir, "Markdown_Guide.md")
        formattingGuide.writeText(
            """# Markdown Formatting Guide
            |
            |Here's a quick cheat sheet for Markdown syntax supported by this editor:
            |
            |## Basic Styles
            |* *Italic text* or _italic text_
            |* **Bold text** or __bold text__
            |* ***Bold and italic***
            |* ~~Strikethrough~~
            |
            |## Lists
            |
            |### Unordered
            |- Item A
            |- Item B
            |  - Sub-item B.1
            |  - Sub-item B.2
            |
            |### Ordered
            |1. First item
            |2. Second item
            |3. Third item
            |
            |## Code Blocks
            |
            |Inline `code` looks like this.
            |
            |Fenced code block:
            |```kotlin
            |fun greet() {
            |    println("Hello, World!")
            |}
            |```
            |
            |## Blockquotes
            |
            |> "The best way to predict the future is to invent it."
            |> - Alan Kay
            |
            |## Links & Images
            |[Markdown Guide Website](https://www.markdownguide.org)
            |
            |![Kotlin Logo](https://kotlinlang.org/assets/images/twitter-card/kotlin_800.png)
            """.trimMargin()
        )

        val notesFolder = File(workspaceDir, "Notes")
        notesFolder.mkdirs()
        val scratchFile = File(notesFolder, "Scratchpad.md")
        scratchFile.writeText("# Scratchpad\n\nUse this file to jot down quick notes, ideas, or reminders.")
    }

    /**
     * Lists files and folders in a directory, folders first, then files, sorted alphabetically.
     * Hidden files and directories starting with '.' are filtered out.
     */
    suspend fun listDirectoryContents(directory: File): List<File> = withContext(Dispatchers.IO) {
        if (!directory.exists() || !directory.isDirectory) return@withContext emptyList()
        val files = directory.listFiles() ?: return@withContext emptyList()
        files
            .filter { !it.name.startsWith(".") }
            .sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase() })
    }

    /**
     * Reads the entire content of a text file.
     */
    suspend fun readFile(file: File): String = withContext(Dispatchers.IO) {
        if (file.exists() && file.isFile) {
            file.readText()
        } else {
            ""
        }
    }

    /**
     * Writes content to a file, creating parent directories if needed.
     */
    suspend fun writeFile(file: File, content: String) = withContext(Dispatchers.IO) {
        file.parentFile?.mkdirs()
        file.writeText(content)
    }

    /**
     * Creates a new file in the specified parent directory.
     */
    suspend fun createFile(parent: File, name: String, content: String = ""): File = withContext(Dispatchers.IO) {
        val file = File(parent, name)
        file.parentFile?.mkdirs()
        file.writeText(content)
        file
    }

    /**
     * Creates a new subdirectory in the specified parent directory.
     */
    suspend fun createDirectory(parent: File, name: String): File = withContext(Dispatchers.IO) {
        val dir = File(parent, name)
        dir.mkdirs()
        dir
    }

    /**
     * Deletes a file or directory recursively.
     */
    suspend fun deleteFileOrDirectory(file: File): Boolean = withContext(Dispatchers.IO) {
        if (!file.exists()) false
        else file.deleteRecursively()
    }

    /**
     * Renames a file or directory. Returns null on failure.
     */
    suspend fun renameFileOrDirectory(file: File, newName: String): File? = withContext(Dispatchers.IO) {
        val dest = File(file.parentFile, newName)
        if (file.renameTo(dest)) dest else null
    }
}
