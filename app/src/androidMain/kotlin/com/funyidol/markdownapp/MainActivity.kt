package com.funyidol.markdownapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.funyidol.markdownapp.data.LocalFileManager
import com.funyidol.markdownapp.ui.MarkdownViewModel
import com.funyidol.markdownapp.utils.CrashReporter
import com.funyidol.markdownapp.ui.components.EditorAndPreview
import com.funyidol.markdownapp.ui.components.InputDialog
import com.funyidol.markdownapp.ui.components.Sidebar
import com.funyidol.markdownapp.ui.theme.MarkdownAppTheme
import java.io.File
import kotlinx.serialization.Serializable

@Serializable
private object FolderExplorerKey : NavKey

@Serializable
private data class DocumentEditorKey(val filePath: String) : NavKey

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3AdaptiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        CrashReporter.initialize(filesDir.resolve("logs").absolutePath)
        setContent {
            MarkdownAppTheme {
                val viewModel: MarkdownViewModel = viewModel()
                
                // Initialize the workspace and select default file
                LaunchedEffect(Unit) {
                    val workspace = LocalFileManager.initializeWorkspace(filesDir.resolve("workspace"))
                    viewModel.initialize(workspace)
                }

                // Collect save notifications
                LaunchedEffect(Unit) {
                    viewModel.onNotification = { message ->
                        android.widget.Toast.makeText(
                            this@MainActivity,
                            message,
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                val windowAdaptiveInfo = currentWindowAdaptiveInfo()
                val isWideScreen = windowAdaptiveInfo.windowSizeClass.isWidthAtLeastBreakpoint(600)

                val backStack: MutableList<NavKey> = rememberNavBackStack(FolderExplorerKey)

                val directive = remember(windowAdaptiveInfo) {
                    calculatePaneScaffoldDirective(windowAdaptiveInfo)
                        .copy(horizontalPartitionSpacerSize = 0.dp)
                }
                val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(directive = directive)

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

                        NavDisplay(
                            backStack = backStack,
                            onBack = {
                                if (backStack.size > 1) {
                                    backStack.removeAt(backStack.size - 1)
                                }
                            },
                            sceneStrategy = listDetailStrategy,
                            entryProvider = entryProvider {
                                entry<FolderExplorerKey>(
                                    metadata = ListDetailSceneStrategy.listPane(
                                        detailPlaceholder = {
                                            EditorAndPreview(
                                                viewModel = viewModel,
                                                isWideScreen = isWideScreen
                                            )
                                        }
                                    )
                                ) { _ ->
                                    Sidebar(
                                        viewModel = viewModel,
                                        onFileSelected = { file ->
                                            viewModel.selectFile(file)
                                            if (!isWideScreen) {
                                                backStack.add(DocumentEditorKey(file.absolutePath))
                                            }
                                        }
                                    )
                                }
                                entry<DocumentEditorKey>(
                                    metadata = ListDetailSceneStrategy.detailPane()
                                ) { key ->
                                    LaunchedEffect(key.filePath) {
                                        val file = File(key.filePath)
                                        if (file.exists() && viewModel.activeFile?.absolutePath != file.absolutePath) {
                                            viewModel.selectFile(file)
                                        }
                                    }

                                    EditorAndPreview(
                                        viewModel = viewModel,
                                        isWideScreen = isWideScreen
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
