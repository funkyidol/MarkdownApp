package com.funyidol.markdownapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.funyidol.markdownapp.ui.MarkdownViewModel
import java.io.File
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EditorAndPreview(
    viewModel: MarkdownViewModel,
    modifier: Modifier = Modifier,
    isWideScreen: Boolean = true
) {
    val activeFile = viewModel.activeFile
    val activeContent = viewModel.activeFileContent

    if (activeFile == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Book,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Welcome to MarkdownApp",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Select a file from the sidebar or create a new draft.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { viewModel.createNewTempDocument() }) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Create New Draft")
                }
            }
        }
        return
    }

    var textFieldValue by remember(activeFile.absolutePath) {
        mutableStateOf(TextFieldValue(activeContent))
    }

    // Keep state updated if file changes or auto-saves external changes
    LaunchedEffect(activeContent) {
        if (textFieldValue.text != activeContent) {
            textFieldValue = textFieldValue.copy(text = activeContent)
        }
    }

    // Handle scroll to line request
    var requestScrollToLineIndex by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) {
        viewModel.scrollToLine.collectLatest { lineIndex ->
            requestScrollToLineIndex = lineIndex
        }
    }

    // View Modes for Mobile vs Desktop
    var activeTab by remember { mutableStateOf(0) } // 0 = Editor, 1 = Preview, 2 = Split (if wide)

    Column(modifier = modifier.fillMaxSize()) {
        // Toolbar with Document Info & Actions
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = androidx.compose.ui.graphics.RectangleShape
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeFile.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = activeFile.parentFile?.name ?: "Workspace",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Split/Toggle controls
                if (isWideScreen) {
                    SingleChoiceSegmentedButtonRow {
                        SegmentedButton(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                        ) {
                            Text("Editor")
                        }
                        SegmentedButton(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                        ) {
                            Text("Preview")
                        }
                        SegmentedButton(
                            selected = activeTab == 2,
                            onClick = { activeTab = 2 },
                            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                        ) {
                            Text("Split")
                        }
                    }
                } else {
                    // Mobile tabs
                    SingleChoiceSegmentedButtonRow {
                        SegmentedButton(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Editor")
                        }
                        SegmentedButton(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = "Preview")
                        }
                    }
                }
            }
        }

        // Document Tabs Bar
        val openDocs = viewModel.openDocuments
        if (openDocs.isNotEmpty()) {
            val tabState = remember {
                derivedStateOf {
                    val idx = viewModel.openDocuments.indexOfFirst { it.file.absolutePath == activeFile.absolutePath }
                    idx.coerceIn(0, viewModel.openDocuments.lastIndex.coerceAtLeast(0))
                }
            }
            ScrollableTabRow(
                selectedTabIndex = tabState.value,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
                edgePadding = 8.dp,
                divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) }
            ) {
                viewModel.openDocuments.forEach { doc ->
                    val isSelected = doc.file.absolutePath == activeFile.absolutePath
                    Tab(
                        selected = isSelected,
                        onClick = { viewModel.selectFile(doc.file) },
                        modifier = Modifier.height(40.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = doc.displayName + if (doc.isTemp) " *" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = { viewModel.closeTab(doc) },
                                modifier = Modifier.size(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close tab",
                                    modifier = Modifier.size(12.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Editor and Preview Area
        val showEditor = activeTab == 0 || (isWideScreen && activeTab == 2)
        val showPreview = activeTab == 1 || (isWideScreen && activeTab == 2)

        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (showEditor) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(8.dp)
                ) {
                    // Line number gutter & editor input side-by-side
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Line numbers
                        val lines = textFieldValue.text.split("\n")
                        val lineCount = lines.size.coerceAtLeast(1)
                        val lineNumbersText = (1..lineCount).joinToString("\n") { it.toString() }

                        Text(
                            text = lineNumbersText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .width(32.dp),
                            style = TextStyle(textAlign = androidx.compose.ui.text.style.TextAlign.End)
                        )

                        VerticalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(end = 8.dp)
                        )

                        // Rich Highlight Text Field
                        BasicTextField(
                            value = textFieldValue,
                            onValueChange = { newValue ->
                                textFieldValue = newValue
                                viewModel.updateContent(newValue.text)
                                viewModel.updateCursorOffset(newValue.selection.start)
                            },
                            visualTransformation = MarkdownVisualTransformation(MaterialTheme.colorScheme),
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            decorationBox = { innerTextField ->
                                if (textFieldValue.text.isEmpty()) {
                                    Text(
                                        text = "Write your Markdown here...",
                                        style = TextStyle(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }
                }
            }

            if (showEditor && showPreview) {
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }

            if (showPreview) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(16.dp)
                ) {
                    MarkdownPreview(
                        content = textFieldValue.text,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Status Bar
        Card(
            modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            shape = androidx.compose.ui.graphics.RectangleShape
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Words: ${viewModel.stats.wordCount}  |  Chars: ${viewModel.stats.charCountWithSpaces} (${viewModel.stats.charCountNoSpaces} no spaces)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Ln ${viewModel.cursorLineColumn.line}, Col ${viewModel.cursorLineColumn.column}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MarkdownPreview(
    content: String,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val lines = content.split("\n")
        var inCodeBlock = false
        val codeBlockContent = StringBuilder()

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.startsWith("```")) {
                if (inCodeBlock) {
                    // Render completed code block
                    CodeBlockItem(codeBlockContent.toString())
                    codeBlockContent.clear()
                    inCodeBlock = false
                } else {
                    inCodeBlock = true
                }
                continue
            }

            if (inCodeBlock) {
                codeBlockContent.append(line).append("\n")
                continue
            }

            when {
                trimmed.startsWith("# ") -> {
                    Text(
                        text = trimmed.substring(2),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                trimmed.startsWith("## ") -> {
                    Text(
                        text = trimmed.substring(3),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                    )
                }
                trimmed.startsWith("### ") -> {
                    Text(
                        text = trimmed.substring(4),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                trimmed.startsWith("> ") -> {
                    BlockquoteItem(trimmed.substring(2))
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    BulletListItem(trimmed.substring(2))
                }
                trimmed.matches(Regex("^\\d+\\.\\s+.*")) -> {
                    val dotIdx = trimmed.indexOf('.')
                    NumberedListItem(
                        number = trimmed.substring(0, dotIdx),
                        text = trimmed.substring(dotIdx + 1).trim()
                    )
                }
                trimmed.isEmpty() -> {
                    Spacer(modifier = Modifier.height(4.dp))
                }
                else -> {
                    MarkdownRichText(line)
                }
            }
        }
        
        if (inCodeBlock && codeBlockContent.isNotEmpty()) {
            CodeBlockItem(codeBlockContent.toString())
        }
    }
}

@Composable
fun CodeBlockItem(code: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small)
            .padding(12.dp)
    ) {
        Text(
            text = code.trimEnd(),
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.horizontalScroll(rememberScrollState())
        )
    }
}

@Composable
fun BlockquoteItem(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.outline)
                .align(Alignment.CenterVertically)
                .padding(vertical = 8.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun BulletListItem(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        MarkdownRichText(text, modifier = Modifier.weight(1f))
    }
}

@Composable
fun NumberedListItem(number: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "$number.",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        MarkdownRichText(text, modifier = Modifier.weight(1f))
    }
}

@Composable
fun MarkdownRichText(
    text: String,
    modifier: Modifier = Modifier
) {
    // Basic bold/italic inline parser using AnnotatedString
    val annotatedString = buildAnnotatedString {
        var cursor = 0
        val len = text.length

        while (cursor < len) {
            val boldMatch = Regex("\\*\\*(.*?)\\*\\*").find(text, cursor)
            val italicMatch = Regex("\\*(.*?)\\*").find(text, cursor)
            val codeMatch = Regex("`(.*?)`").find(text, cursor)

            val nextMatch = listOfNotNull(boldMatch, italicMatch, codeMatch)
                .minByOrNull { it.range.first }

            if (nextMatch == null) {
                append(text.substring(cursor))
                break
            }

            if (nextMatch.range.first > cursor) {
                append(text.substring(cursor, nextMatch.range.first))
            }

            when (nextMatch) {
                boldMatch -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(boldMatch.groupValues[1])
                    }
                    cursor = boldMatch.range.last + 1
                }
                italicMatch -> {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(italicMatch.groupValues[1])
                    }
                    cursor = italicMatch.range.last + 1
                }
                codeMatch -> {
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = MaterialTheme.colorScheme.surfaceContainerHigh,
                            color = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        append(codeMatch.groupValues[1])
                    }
                    cursor = codeMatch.range.last + 1
                }
            }
        }
    }

    Text(
        text = annotatedString,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

class MarkdownVisualTransformation(private val colorScheme: ColorScheme) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val annotated = buildAnnotatedString {
            val raw = text.text
            val lines = raw.split("\n")
            var inCodeBlock = false

            for (i in lines.indices) {
                val line = lines[i]
                val trimmed = line.trim()

                if (trimmed.startsWith("```")) {
                    inCodeBlock = !inCodeBlock
                    withStyle(SpanStyle(color = colorScheme.secondary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)) {
                        append(line)
                    }
                } else if (inCodeBlock) {
                    withStyle(SpanStyle(color = colorScheme.onSurfaceVariant.copy(alpha = 0.8f), fontFamily = FontFamily.Monospace)) {
                        append(line)
                    }
                } else {
                    when {
                        trimmed.startsWith("#") -> {
                            val hashCount = trimmed.takeWhile { it == '#' }.length
                            if (hashCount in 1..6 && trimmed.getOrNull(hashCount)?.isWhitespace() == true) {
                                withStyle(SpanStyle(color = colorScheme.primary, fontWeight = FontWeight.Bold)) {
                                    append(line)
                                }
                            } else {
                                appendLineWithInlineStyles(line)
                            }
                        }
                        trimmed.startsWith("> ") -> {
                            withStyle(SpanStyle(color = colorScheme.secondary, fontStyle = FontStyle.Italic)) {
                                append(line)
                            }
                        }
                        else -> {
                            appendLineWithInlineStyles(line)
                        }
                    }
                }

                if (i < lines.size - 1) {
                    append("\n")
                }
            }
        }
        return TransformedText(annotated, OffsetMapping.Identity)
    }

    private fun AnnotatedString.Builder.appendLineWithInlineStyles(line: String) {
        var cursor = 0
        val len = line.length

        while (cursor < len) {
            val boldMatch = Regex("\\*\\*(.*?)\\*\\*").find(line, cursor)
            val italicMatch = Regex("\\*(.*?)\\*").find(line, cursor)
            val codeMatch = Regex("`(.*?)`").find(line, cursor)

            val nextMatch = listOfNotNull(boldMatch, italicMatch, codeMatch)
                .minByOrNull { it.range.first }

            if (nextMatch == null) {
                append(line.substring(cursor))
                break
            }

            if (nextMatch.range.first > cursor) {
                append(line.substring(cursor, nextMatch.range.first))
            }

            when (nextMatch) {
                boldMatch -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colorScheme.tertiary)) {
                        append(boldMatch.value)
                    }
                    cursor = boldMatch.range.last + 1
                }
                italicMatch -> {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(italicMatch.value)
                    }
                    cursor = italicMatch.range.last + 1
                }
                codeMatch -> {
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            color = colorScheme.primary
                        )
                    ) {
                        append(codeMatch.value)
                    }
                    cursor = codeMatch.range.last + 1
                }
            }
        }
    }
}
