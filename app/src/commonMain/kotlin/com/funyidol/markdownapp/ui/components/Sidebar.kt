package com.funyidol.markdownapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.automirrored.filled.Toc
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.funyidol.markdownapp.data.LocalFileManager
import com.funyidol.markdownapp.ui.MarkdownViewModel
import com.funyidol.markdownapp.ui.SidebarTab
import com.funyidol.markdownapp.utils.MarkdownHeader
import java.io.File

@Composable
fun Sidebar(
    viewModel: MarkdownViewModel,
    modifier: Modifier = Modifier,
    onFileSelected: (File) -> Unit
) {
    val isExpanded = viewModel.isSidebarExpanded

    Row(modifier = modifier.fillMaxHeight()) {
        if (!isExpanded) {
            // Collapsed Rail View
            NavigationRail(
                modifier = Modifier.width(56.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                NavigationRailItem(
                    selected = viewModel.activeSidebarTab == SidebarTab.FOLDER_EXPLORER,
                    onClick = {
                        viewModel.activeSidebarTab = SidebarTab.FOLDER_EXPLORER
                        viewModel.isSidebarExpanded = true
                    },
                    icon = { Icon(Icons.Default.Folder, contentDescription = "Files") },
                    label = null
                )
                NavigationRailItem(
                    selected = viewModel.activeSidebarTab == SidebarTab.HEADINGS_OUTLINE,
                    onClick = {
                        viewModel.activeSidebarTab = SidebarTab.HEADINGS_OUTLINE
                        viewModel.isSidebarExpanded = true
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.Toc, contentDescription = "Outline") },
                    label = null
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { viewModel.isSidebarExpanded = true }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Expand Sidebar"
                    )
                }
            }
        } else {
            // Expanded Sidebar View
            Column(
                modifier = Modifier
                    .width(280.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                // Top Bar / Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MarkdownApp",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                    )
                    IconButton(onClick = { viewModel.isSidebarExpanded = false }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Collapse Sidebar"
                        )
                    }
                }

                TabRow(
                    selectedTabIndex = viewModel.activeSidebarTab.ordinal,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) }
                ) {
                    Tab(
                        selected = viewModel.activeSidebarTab == SidebarTab.FOLDER_EXPLORER,
                        onClick = { viewModel.activeSidebarTab = SidebarTab.FOLDER_EXPLORER },
                        text = { Text("Explorer") },
                        icon = { Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(20.dp)) }
                    )
                    Tab(
                        selected = viewModel.activeSidebarTab == SidebarTab.HEADINGS_OUTLINE,
                        onClick = { viewModel.activeSidebarTab = SidebarTab.HEADINGS_OUTLINE },
                        text = { Text("Outline") },
                        icon = { Icon(Icons.AutoMirrored.Filled.Toc, contentDescription = null, modifier = Modifier.size(20.dp)) }
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (viewModel.activeSidebarTab) {
                        SidebarTab.FOLDER_EXPLORER -> {
                            FolderExplorer(viewModel = viewModel, onFileSelected = onFileSelected)
                        }
                        SidebarTab.HEADINGS_OUTLINE -> {
                            HeadingsOutline(viewModel = viewModel)
                        }
                    }
                }
            }
        }
        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
fun FolderExplorer(
    viewModel: MarkdownViewModel,
    onFileSelected: (File) -> Unit
) {
    val workspace = viewModel.workspaceDir
    var showNewFileDialogForDir by remember { mutableStateOf<File?>(null) }
    var showNewFolderDialogForDir by remember { mutableStateOf<File?>(null) }
    var showRenameDialogForFile by remember { mutableStateOf<File?>(null) }
    var showDeleteConfirmForFile by remember { mutableStateOf<File?>(null) }

    if (workspace == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var workspaceContents by remember(workspace, viewModel.fileSystemTrigger) {
        mutableStateOf<List<File>>(emptyList())
    }
    LaunchedEffect(workspace, viewModel.fileSystemTrigger) {
        workspaceContents = LocalFileManager.listDirectoryContents(workspace)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Folder Explorer Action Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { showNewFileDialogForDir = workspace },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.NoteAdd,
                    contentDescription = "New File in Workspace",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { showNewFolderDialogForDir = workspace },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CreateNewFolder,
                    contentDescription = "New Folder in Workspace",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { viewModel.refreshFileSystem() },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh Filesystem",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 4.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.HomeWork,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "WORKSPACE",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (workspaceContents.isEmpty()) {
                item {
                    Text(
                        text = "Workspace is empty.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(workspaceContents) { item ->
                    FileTreeItem(
                        file = item,
                        depth = 1,
                        viewModel = viewModel,
                        onFileClick = onFileSelected,
                        onNewFile = { showNewFileDialogForDir = it },
                        onNewFolder = { showNewFolderDialogForDir = it },
                        onRename = { showRenameDialogForFile = it },
                        onDelete = { showDeleteConfirmForFile = it }
                    )
                }
            }
        }
    }

    // Dialogs
    showNewFileDialogForDir?.let { dir ->
        InputDialog(
            title = "New Markdown File",
            hint = "filename.md",
            onDismiss = { showNewFileDialogForDir = null },
            onConfirm = { name ->
                viewModel.createFile(dir, name)
                showNewFileDialogForDir = null
            }
        )
    }

    showNewFolderDialogForDir?.let { dir ->
        InputDialog(
            title = "New Folder",
            hint = "Folder Name",
            onDismiss = { showNewFolderDialogForDir = null },
            onConfirm = { name ->
                viewModel.createFolder(dir, name)
                showNewFolderDialogForDir = null
            }
        )
    }

    showRenameDialogForFile?.let { file ->
        InputDialog(
            title = "Rename ${if (file.isDirectory) "Folder" else "File"}",
            hint = "New Name",
            initialValue = file.name,
            onDismiss = { showRenameDialogForFile = null },
            onConfirm = { newName ->
                viewModel.renameFileOrFolder(file, newName)
                showRenameDialogForFile = null
            }
        )
    }

    showDeleteConfirmForFile?.let { file ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirmForFile = null },
            title = { Text("Delete ${if (file.isDirectory) "Folder" else "File"}") },
            text = { Text("Are you sure you want to delete '${file.name}'? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteFileOrFolder(file)
                        showDeleteConfirmForFile = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmForFile = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileTreeItem(
    file: File,
    depth: Int,
    viewModel: MarkdownViewModel,
    onFileClick: (File) -> Unit,
    onNewFile: (File) -> Unit,
    onNewFolder: (File) -> Unit,
    onRename: (File) -> Unit,
    onDelete: (File) -> Unit
) {
    val isDirectory = file.isDirectory
    val isExpanded = viewModel.expandedFolders.contains(file.absolutePath)
    val isActive = viewModel.activeFile?.absolutePath == file.absolutePath

    var showMenu by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 4.dp)
                .clip(MaterialTheme.shapes.small)
                .background(
                    if (isActive) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerLow
                )
                .combinedClickable(
                    onClick = {
                        if (isDirectory) {
                            viewModel.toggleFolder(file.absolutePath)
                        } else {
                            onFileClick(file)
                        }
                    },
                    onLongClick = { showMenu = true }
                )
                .padding(
                    start = (depth * 12 + 4).dp,
                    end = 8.dp,
                    top = 6.dp,
                    bottom = 6.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when {
                    isDirectory && isExpanded -> Icons.Default.FolderOpen
                    isDirectory -> Icons.Default.Folder
                    else -> Icons.Default.Description
                },
                contentDescription = null,
                tint = when {
                    isActive -> MaterialTheme.colorScheme.onSecondaryContainer
                    isDirectory -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = file.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isActive) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            // Inline Options Button
            Box {
                IconButton(
                    onClick = { showMenu = true },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Options",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    if (isDirectory) {
                        DropdownMenuItem(
                            text = { Text("New File") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.NoteAdd, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                onNewFile(file)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("New Folder") },
                            leadingIcon = { Icon(Icons.Default.CreateNewFolder, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                onNewFolder(file)
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Rename") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = {
                            showMenu = false
                            onRename(file)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                        onClick = {
                            showMenu = false
                            onDelete(file)
                        }
                    )
                }
            }
        }

        if (isDirectory && isExpanded) {
            var children by remember(file) { mutableStateOf<List<File>>(emptyList()) }
            LaunchedEffect(file) {
                children = LocalFileManager.listDirectoryContents(file)
            }
            children.forEach { child ->
                FileTreeItem(
                    file = child,
                    depth = depth + 1,
                    viewModel = viewModel,
                    onFileClick = onFileClick,
                    onNewFile = onNewFile,
                    onNewFolder = onNewFolder,
                    onRename = onRename,
                    onDelete = onDelete
                )
            }
        }
    }
}

@Composable
fun HeadingsOutline(viewModel: MarkdownViewModel) {
    val headers = viewModel.headers
    val activeFile = viewModel.activeFile

    if (activeFile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "No active file selected",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
        return
    }

    if (headers.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No headings found.\nUse '#', '##', etc. in your Markdown file to generate an outline.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                Text(
                    text = "OUTLINE: ${activeFile.name}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            items(headers) { header ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable {
                            viewModel.requestScrollToLine(header.lineIndex)
                        }
                        .padding(
                            start = ((header.level - 1) * 12).dp,
                            top = 6.dp,
                            bottom = 6.dp,
                            end = 8.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = header.text,
                        style = when (header.level) {
                            1 -> MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            2 -> MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            else -> MaterialTheme.typography.bodySmall
                        },
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun InputDialog(
    title: String,
    hint: String,
    initialValue: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialValue) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(hint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (text.isNotBlank()) {
                                onConfirm(text)
                            }
                        }
                    ) {
                        Text("Confirm")
                    }
                }
            }
        }
    }
}
