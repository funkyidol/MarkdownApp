package com.funyidol.markdownapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.jetbrains.skia.Image
import com.funyidol.markdownapp.data.LocalFileManager
import com.funyidol.markdownapp.ui.MarkdownViewModel
import com.funyidol.markdownapp.utils.CrashReporter
import com.funyidol.markdownapp.ui.components.EditorAndPreview
import com.funyidol.markdownapp.ui.components.InputDialog
import com.funyidol.markdownapp.ui.components.Sidebar
import com.funyidol.markdownapp.ui.theme.MarkdownAppTheme
import java.io.File

fun main() = application {
    val crashLogDir = File(System.getProperty("user.home"), ".markdownapp/logs")
    CrashReporter.initialize(crashLogDir.absolutePath)

    val viewModel = remember { MarkdownViewModel() }

    LaunchedEffect(Unit) {
        val homeDir = System.getProperty("user.home")
        val workspace = File(homeDir, "Documents/MarkdownApp")
        LocalFileManager.initializeWorkspace(workspace)
        viewModel.initialize(workspace)
    }

    // Snackbar-like notification handling
    var notificationMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        viewModel.onNotification = { message ->
            notificationMessage = message
        }
    }

    val iconPainter = remember {
        try {
            val iconStream = javaClass.classLoader.getResourceAsStream("markmpdown_1024.png")
            iconStream?.use { stream ->
                val skiaImage = Image.makeFromEncoded(stream.readBytes())
                BitmapPainter(skiaImage.toComposeImageBitmap())
            }
        } catch (_: Exception) {
            null
        }
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "MarKmpDown",
        icon = iconPainter,
        state = rememberWindowState(width = 1200.dp, height = 800.dp)
    ) {
        MarkdownAppTheme {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .onKeyEvent { keyEvent ->
                        if (keyEvent.type == KeyEventType.KeyDown && (keyEvent.isCtrlPressed || keyEvent.isMetaPressed)) {
                            when (keyEvent.key) {
                                Key.S -> {
                                    viewModel.triggerSaveActiveDocument()
                                    true
                                }
                                Key.N -> {
                                    viewModel.createNewTempDocument()
                                    true
                                }
                                Key.Tab -> {
                                    viewModel.activeSidebarTab = if (viewModel.activeSidebarTab == com.funyidol.markdownapp.ui.SidebarTab.FOLDER_EXPLORER) {
                                        com.funyidol.markdownapp.ui.SidebarTab.HEADINGS_OUTLINE
                                    } else {
                                        com.funyidol.markdownapp.ui.SidebarTab.FOLDER_EXPLORER
                                    }
                                    true
                                }
                                else -> false
                            }
                        } else {
                            false
                        }
                    }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    // Dialog to save new temp documents
                    viewModel.showSaveAsDialogForDoc?.let { doc ->
                        InputDialog(
                            title = "Save Document",
                            hint = "filename.md",
                            initialValue = "Document.md",
                            onDismiss = { viewModel.showSaveAsDialogForDoc = null },
                            onConfirm = { name ->
                                viewModel.saveTempDocumentAs(doc, name)
                                viewModel.showSaveAsDialogForDoc = null
                            }
                        )
                    }

                    // Sidebar + Editor in a simple Row (always wide on desktop)
                    Row(modifier = Modifier.fillMaxSize()) {
                        Sidebar(
                            viewModel = viewModel,
                            onFileSelected = { file ->
                                viewModel.selectFile(file)
                            }
                        )
                        EditorAndPreview(
                            viewModel = viewModel,
                            isWideScreen = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
