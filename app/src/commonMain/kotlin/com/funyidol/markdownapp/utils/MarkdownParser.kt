package com.funyidol.markdownapp.utils

data class MarkdownHeader(
    val text: String,
    val level: Int,
    val lineIndex: Int,
    val charOffset: Int
)

object MarkdownParser {
    /**
     * Parses the markdown content and extracts headers, ignoring headers inside code blocks.
     */
    fun parseHeaders(content: String): List<MarkdownHeader> {
        val headers = mutableListOf<MarkdownHeader>()
        val lines = content.split(Regex("\\r?\\n"))
        var inCodeBlock = false
        var currentOffset = 0

        for (i in lines.indices) {
            val line = lines[i]
            val trimmedLine = line.trim()

            // Toggle code block state
            if (trimmedLine.startsWith("```")) {
                inCodeBlock = !inCodeBlock
                currentOffset += line.length + 1 // +1 for newline character
                continue
            }

            if (!inCodeBlock) {
                // Check if the line is a header
                // Match patterns like "# Title", "## Subtitle", etc.
                // Level must be 1 to 6. Must be followed by space.
                val matchResult = Regex("^(#{1,6})\\s+(.*)$").matchEntire(line)
                if (matchResult != null) {
                    val hashes = matchResult.groupValues[1]
                    val title = matchResult.groupValues[2].trim()
                    headers.add(
                        MarkdownHeader(
                            text = title,
                            level = hashes.length,
                            lineIndex = i,
                            charOffset = currentOffset
                        )
                    )
                }
            }

            currentOffset += line.length + 1 // +1 for newline character
        }
        return headers
    }
}
