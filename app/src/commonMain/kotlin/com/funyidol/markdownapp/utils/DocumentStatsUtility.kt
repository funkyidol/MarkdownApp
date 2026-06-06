package com.funyidol.markdownapp.utils

data class LineColumn(val line: Int, val column: Int)

data class DocumentStats(
    val wordCount: Int,
    val charCountWithSpaces: Int,
    val charCountNoSpaces: Int
)

object DocumentStatsUtility {
    fun getStats(text: String): DocumentStats {
        val wordCount = if (text.isBlank()) {
            0
        } else {
            text.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
        }
        val charCountWithSpaces = text.length
        val charCountNoSpaces = text.count { !it.isWhitespace() }
        return DocumentStats(wordCount, charCountWithSpaces, charCountNoSpaces)
    }

    fun getLineAndColumn(text: String, offset: Int): LineColumn {
        val safeOffset = offset.coerceIn(0, text.length)
        var line = 1
        var lastNewlineIndex = -1
        
        for (i in 0 until safeOffset) {
            if (text[i] == '\n') {
                line++
                lastNewlineIndex = i
            }
        }
        
        val column = safeOffset - lastNewlineIndex
        return LineColumn(line, column)
    }
}
