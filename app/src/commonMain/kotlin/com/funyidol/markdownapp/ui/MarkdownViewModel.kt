package com.funyidol.markdownapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.funyidol.markdownapp.data.LocalFileManager
import com.funyidol.markdownapp.utils.DocumentStats
import com.funyidol.markdownapp.utils.DocumentStatsUtility
import com.funyidol.markdownapp.utils.LineColumn
import com.funyidol.markdownapp.utils.MarkdownHeader
import com.funyidol.markdownapp.utils.MarkdownParser
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class OpenDocument(
    val file: File,
    val isTemp: Boolean = false,
    val displayName: String = file.name
)

enum class SidebarTab {
    FOLDER_EXPLORER,
    HEADINGS_OUTLINE
}

class MarkdownViewModel : ViewModel() {
    var workspaceDir by mutableStateOf<File?>(null)
        private set

    var activeFile by mutableStateOf<File?>(null)
        private set

    var activeFileContent by mutableStateOf("")
        private set

    var openDocuments by mutableStateOf<List<OpenDocument>>(emptyList())
        private set

    var showSaveAsDialogForDoc by mutableStateOf<OpenDocument?>(null)

    var expandedFolders by mutableStateOf<Set<String>>(emptySet())
        private set

    var isSidebarExpanded by mutableStateOf(true)

    var activeSidebarTab by mutableStateOf(SidebarTab.FOLDER_EXPLORER)

    var stats by mutableStateOf(DocumentStats(0, 0, 0))
        private set

    var headers by mutableStateOf<List<MarkdownHeader>>(emptyList())
        private set

    var cursorLineColumn by mutableStateOf(LineColumn(1, 1))

    // Flow for editor scroll requests (e.g., when clicking outline item)
    private val _scrollToLine = MutableSharedFlow<Int>()
    val scrollToLine: SharedFlow<Int> = _scrollToLine.asSharedFlow()

    // File manager refresh trigger
    var fileSystemTrigger by mutableStateOf(0)
        private set

    // Notification callback - platform-specific (Toast on Android, Snackbar on desktop)
    var onNotification: ((String) -> Unit)? = null

    // Debounced auto-save pipeline — buffers keystrokes before writing to disk
    private val _saveChannel = MutableSharedFlow<String>(extraBufferCapacity = 1)

    init {
        viewModelScope.launch {
            _saveChannel
                .debounce(300)
                .collectLatest { content ->
                    activeFile?.let { file ->
                        withContext(Dispatchers.IO) {
                            LocalFileManager.writeFile(file, content)
                        }
                    }
                }
        }
    }

    fun initialize(workspace: File) {
        if (workspaceDir == null) {
            workspaceDir = workspace
            viewModelScope.launch(Dispatchers.IO) {
                val welcomeFile = File(workspace, "Welcome.md")
                if (welcomeFile.exists()) {
                    selectFile(welcomeFile)
                } else {
                    val files = LocalFileManager.listDirectoryContents(workspace)
                    val firstFile = files.firstOrNull { !it.isDirectory }
                    if (firstFile != null) {
                        selectFile(firstFile)
                    }
                }
            }
        }
    }

    fun selectFile(file: File) {
        if (file.isDirectory) return
        activeFile = file
        viewModelScope.launch(Dispatchers.IO) {
            val content = LocalFileManager.readFile(file)
            activeFileContent = content
            updateStatsAndHeaders(content)

            // Add to openDocuments if not already open
            val alreadyOpen = openDocuments.any { it.file.absolutePath == file.absolutePath }
            if (!alreadyOpen) {
                val isTemp = file.absolutePath.contains("${File.separator}.temp${File.separator}")
                val displayName = if (isTemp) {
                    if (file.name.startsWith("temp_")) {
                        val number = file.nameWithoutExtension.substringAfter("temp_")
                        "Untitled $number"
                    } else {
                        file.name
                    }
                } else {
                    file.name
                }
                openDocuments = openDocuments + OpenDocument(file, isTemp = isTemp, displayName = displayName)
            }
        }
    }

    fun updateContent(newContent: String) {
        activeFileContent = newContent
        updateStatsAndHeaders(newContent)
        _saveChannel.tryEmit(newContent)
    }

    fun updateCursorOffset(offset: Int) {
        cursorLineColumn = DocumentStatsUtility.getLineAndColumn(activeFileContent, offset)
    }

    private fun updateStatsAndHeaders(content: String) {
        stats = DocumentStatsUtility.getStats(content)
        headers = MarkdownParser.parseHeaders(content)
    }

    fun toggleFolder(folderPath: String) {
        expandedFolders = if (expandedFolders.contains(folderPath)) {
            expandedFolders - folderPath
        } else {
            expandedFolders + folderPath
        }
    }

    fun requestScrollToLine(lineIndex: Int) {
        viewModelScope.launch {
            _scrollToLine.emit(lineIndex)
        }
    }

    fun createFile(parentDir: File, name: String) {
        val sanitizedName = if (name.endsWith(".md")) name else "$name.md"
        viewModelScope.launch(Dispatchers.IO) {
            val newFile = LocalFileManager.createFile(parentDir, sanitizedName, "# $name\n\nWrite your content here...")
            refreshFileSystem()
            selectFile(newFile)

            // Ensure parent is expanded
            var current = parentDir
            val workspacePath = workspaceDir?.absolutePath ?: ""
            while (current.absolutePath != workspacePath && current.absolutePath.startsWith(workspacePath)) {
                expandedFolders = expandedFolders + current.absolutePath
                current = current.parentFile ?: break
            }
        }
    }

    fun createFolder(parentDir: File, name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            LocalFileManager.createDirectory(parentDir, name)
            refreshFileSystem()

            // Ensure parent is expanded
            var current = parentDir
            val workspacePath = workspaceDir?.absolutePath ?: ""
            while (current.absolutePath != workspacePath && current.absolutePath.startsWith(workspacePath)) {
                expandedFolders = expandedFolders + current.absolutePath
                current = current.parentFile ?: break
            }
        }
    }

    fun deleteFileOrFolder(file: File) {
        val isActiveFile = file.absolutePath == activeFile?.absolutePath
        val isParentOfActive = activeFile?.absolutePath?.startsWith(file.absolutePath + File.separator) == true

        viewModelScope.launch(Dispatchers.IO) {
            LocalFileManager.deleteFileOrDirectory(file)
            refreshFileSystem()

            // Remove deleted files from open documents
            openDocuments = openDocuments.filter {
                val filePath = it.file.absolutePath
                filePath != file.absolutePath && !filePath.startsWith(file.absolutePath + File.separator)
            }

            if (isActiveFile || isParentOfActive) {
                if (openDocuments.isNotEmpty()) {
                    selectFile(openDocuments.first().file)
                } else {
                    activeFile = null
                    activeFileContent = ""
                    stats = DocumentStats(0, 0, 0)
                    headers = emptyList()

                    // Try to find another file to select
                    workspaceDir?.let { dir ->
                        val files = LocalFileManager.listDirectoryContents(dir)
                        val firstFile = files.firstOrNull { !it.isDirectory }
                        if (firstFile != null) {
                            selectFile(firstFile)
                        }
                    }
                }
            }
        }
    }

    fun renameFileOrFolder(file: File, newName: String) {
        val isActive = file.absolutePath == activeFile?.absolutePath
        viewModelScope.launch(Dispatchers.IO) {
            val renamed = LocalFileManager.renameFileOrDirectory(file, newName)
            refreshFileSystem()

            if (renamed == null) {
                onNotification?.invoke("Failed to rename ${file.name}")
                return@launch
            }

            // Update name in open documents
            openDocuments = openDocuments.map {
                if (it.file.absolutePath == file.absolutePath) {
                    OpenDocument(file = renamed, isTemp = it.isTemp, displayName = renamed.name)
                } else {
                    it
                }
            }

            if (isActive) {
                selectFile(renamed)
            }
        }
    }

    fun createNewUntitledDocument(parentDir: File) {
        viewModelScope.launch(Dispatchers.IO) {
            var index = 1
            var newFile: File
            do {
                val name = "untitled$index"
                newFile = File(parentDir, "$name.md")
                index++
            } while (newFile.exists() || openDocuments.any { it.file.absolutePath == newFile.absolutePath })

            val displayName = "untitled${index - 1}"
            val initialContent = "# $displayName\n\nWrite your content here..."
            LocalFileManager.createFile(parentDir, newFile.name, initialContent)
            refreshFileSystem()
            selectFile(newFile)

            // Ensure parent is expanded
            var current = parentDir
            val workspacePath = workspaceDir?.absolutePath ?: ""
            while (current.absolutePath != workspacePath && current.absolutePath.startsWith(workspacePath)) {
                expandedFolders = expandedFolders + current.absolutePath
                current = current.parentFile ?: break
            }
        }
    }

    fun createNewTempDocument() {
        val workspace = workspaceDir ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val tempDir = File(workspace, ".temp")
            if (!tempDir.exists()) {
                tempDir.mkdirs()
            }

            // Find a unique name
            var index = 1
            var tempFile: File
            var displayName: String
            do {
                displayName = "Untitled $index"
                tempFile = File(tempDir, "temp_$index.md")
                index++
            } while (tempFile.exists() || openDocuments.any { it.file.absolutePath == tempFile.absolutePath })

            // Create the temp file
            val initialContent = "# $displayName\n\nWrite your content here..."
            LocalFileManager.createFile(tempDir, tempFile.name, initialContent)

            val newDoc = OpenDocument(
                file = tempFile,
                isTemp = true,
                displayName = displayName
            )

            openDocuments = openDocuments + newDoc
            selectFile(tempFile)
        }
    }

    fun saveTempDocumentAs(doc: OpenDocument, fileName: String) {
        val workspace = workspaceDir ?: return
        val sanitizedName = if (fileName.endsWith(".md")) fileName else "$fileName.md"
        val targetFile = File(workspace, sanitizedName)

        viewModelScope.launch(Dispatchers.IO) {
            // Read content of temp file
            val content = LocalFileManager.readFile(doc.file)

            // Write to target location
            LocalFileManager.writeFile(targetFile, content)

            // Delete the temp file
            LocalFileManager.deleteFileOrDirectory(doc.file)

            // Update openDocuments
            openDocuments = openDocuments.map {
                if (it.file.absolutePath == doc.file.absolutePath) {
                    OpenDocument(file = targetFile, isTemp = false, displayName = targetFile.name)
                } else {
                    it
                }
            }

            // If the temp file was active, switch to the saved file
            if (activeFile?.absolutePath == doc.file.absolutePath) {
                selectFile(targetFile)
            }

            refreshFileSystem()
            onNotification?.invoke("Document saved as $sanitizedName")
        }
    }

    fun triggerSaveActiveDocument() {
        val file = activeFile ?: return
        if (file.name.startsWith("temp_")) {
            // Find the open document entry
            val doc = openDocuments.find { it.file.absolutePath == file.absolutePath }
            if (doc != null) {
                showSaveAsDialogForDoc = doc
            }
        } else {
            // Save the active file
            viewModelScope.launch(Dispatchers.IO) {
                LocalFileManager.writeFile(file, activeFileContent)
            }
            onNotification?.invoke("File saved: ${file.name}")
        }
    }

    fun closeTab(doc: OpenDocument) {
        openDocuments = openDocuments.filter { it.file.absolutePath != doc.file.absolutePath }
        if (activeFile?.absolutePath == doc.file.absolutePath) {
            if (openDocuments.isNotEmpty()) {
                selectFile(openDocuments.first().file)
            } else {
                activeFile = null
                activeFileContent = ""
                stats = DocumentStats(0, 0, 0)
                headers = emptyList()
            }
        }
    }

    fun refreshFileSystem() {
        fileSystemTrigger++
    }
}
