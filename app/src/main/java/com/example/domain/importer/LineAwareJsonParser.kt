package com.example.domain.importer

sealed interface JsonAstNode {
    val line: Int
}

data class JsonAstEntry(
    val keyLine: Int,
    val value: JsonAstNode
)

data class JsonAstObject(
    override val line: Int,
    val entries: LinkedHashMap<String, JsonAstEntry>
) : JsonAstNode

data class JsonAstArray(
    override val line: Int,
    val items: List<JsonAstNode>
) : JsonAstNode

data class JsonAstString(
    override val line: Int,
    val value: String
) : JsonAstNode

data class JsonAstNumber(
    override val line: Int,
    val raw: String,
    val doubleValue: Double,
    val intValue: Int?
) : JsonAstNode

data class JsonAstBoolean(
    override val line: Int,
    val value: Boolean
) : JsonAstNode

data class JsonAstNull(
    override val line: Int
) : JsonAstNode

data class JsonSyntaxFailure(
    val line: Int,
    val column: Int,
    val detail: String
)

sealed interface JsonParseResult {
    data class Success(val root: JsonAstNode) : JsonParseResult
    data class Failure(val error: JsonSyntaxFailure) : JsonParseResult
}

/**
 * Recursive-descent JSON parser that tracks 1-based line and column numbers on every node and field.
 */
object LineAwareJsonParser {

    fun parse(rawInput: String): JsonParseResult {
        val text = if (rawInput.startsWith("\uFEFF")) rawInput.substring(1) else rawInput
        val parser = ParserState(text)
        return try {
            parser.skipWhitespace()
            if (parser.isAtEnd()) {
                JsonParseResult.Failure(JsonSyntaxFailure(parser.line, parser.column, "empty input"))
            } else {
                val root = parser.parseValue()
                parser.skipWhitespace()
                if (!parser.isAtEnd()) {
                    JsonParseResult.Failure(
                        JsonSyntaxFailure(
                            parser.line,
                            parser.column,
                            "unexpected trailing character '${parser.peek()}'"
                        )
                    )
                } else {
                    JsonParseResult.Success(root)
                }
            }
        } catch (e: ParseException) {
            JsonParseResult.Failure(JsonSyntaxFailure(e.line, e.column, e.detail))
        }
    }

    private class ParseException(
        val line: Int,
        val column: Int,
        val detail: String
    ) : RuntimeException(detail)

    private class ParserState(private val input: String) {
        var index: Int = 0
        var line: Int = 1
        var column: Int = 1

        fun isAtEnd(): Boolean = index >= input.length

        fun peek(): Char = input[index]

        fun advance(): Char {
            val ch = input[index++]
            if (ch == '\n') {
                line++
                column = 1
            } else {
                column++
            }
            return ch
        }

        fun skipWhitespace() {
            while (!isAtEnd()) {
                when (peek()) {
                    ' ', '\t', '\r', '\n' -> advance()
                    else -> return
                }
            }
        }

        fun parseValue(): JsonAstNode {
            skipWhitespace()
            if (isAtEnd()) fail("unexpected end of JSON")
            return when (val ch = peek()) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> JsonAstString(line, parseString())
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                '-', in '0'..'9' -> parseNumber()
                else -> fail("unexpected character '$ch'")
            }
        }

        private fun parseObject(): JsonAstObject {
            val startLine = line
            expect('{')
            val entries = LinkedHashMap<String, JsonAstEntry>()
            skipWhitespace()
            if (!isAtEnd() && peek() == '}') {
                advance()
                return JsonAstObject(startLine, entries)
            }
            while (true) {
                skipWhitespace()
                if (isAtEnd() || peek() != '"') {
                    fail("expected object property name in quotes")
                }
                val keyLine = line
                val key = parseString()
                skipWhitespace()
                if (isAtEnd() || peek() != ':') {
                    fail("expected ':' after key '$key'")
                }
                advance()
                val value = parseValue()
                entries[key] = JsonAstEntry(keyLine, value)
                skipWhitespace()
                if (isAtEnd()) fail("unclosed object starting at line $startLine")
                when (peek()) {
                    ',' -> advance()
                    '}' -> {
                        advance()
                        return JsonAstObject(startLine, entries)
                    }
                    else -> fail("expected ',' or '}' in object")
                }
            }
        }

        private fun parseArray(): JsonAstArray {
            val startLine = line
            expect('[')
            val items = mutableListOf<JsonAstNode>()
            skipWhitespace()
            if (!isAtEnd() && peek() == ']') {
                advance()
                return JsonAstArray(startLine, items)
            }
            while (true) {
                val item = parseValue()
                items.add(item)
                skipWhitespace()
                if (isAtEnd()) fail("unclosed array starting at line $startLine")
                when (peek()) {
                    ',' -> advance()
                    ']' -> {
                        advance()
                        return JsonAstArray(startLine, items)
                    }
                    else -> fail("expected ',' or ']' in array")
                }
            }
        }

        private fun parseString(): String {
            val startLine = line
            val startCol = column
            expect('"')
            val sb = StringBuilder()
            while (!isAtEnd()) {
                val ch = advance()
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (isAtEnd()) throw ParseException(line, column, "unterminated escape sequence")
                        when (val esc = advance()) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                val hex = StringBuilder()
                                repeat(4) {
                                    if (isAtEnd()) fail("invalid unicode escape")
                                    hex.append(advance())
                                }
                                val code = hex.toString().toIntOrNull(16)
                                    ?: fail("invalid unicode escape '\\u$hex'")
                                sb.append(code.toChar())
                            }
                            else -> fail("invalid escape '\\$esc'")
                        }
                    }
                    '\n', '\r' -> throw ParseException(startLine, startCol, "unterminated string literal")
                    else -> sb.append(ch)
                }
            }
            throw ParseException(startLine, startCol, "unterminated string literal")
        }

        private fun parseBoolean(): JsonAstBoolean {
            val startLine = line
            return if (peek() == 't') {
                expectLiteral("true")
                JsonAstBoolean(startLine, true)
            } else {
                expectLiteral("false")
                JsonAstBoolean(startLine, false)
            }
        }

        private fun parseNull(): JsonAstNull {
            val startLine = line
            expectLiteral("null")
            return JsonAstNull(startLine)
        }

        private fun parseNumber(): JsonAstNumber {
            val startLine = line
            val sb = StringBuilder()
            if (peek() == '-') sb.append(advance())
            if (isAtEnd() || peek() !in '0'..'9') fail("expected digit in number")
            if (peek() == '0') {
                sb.append(advance())
            } else {
                while (!isAtEnd() && peek() in '0'..'9') sb.append(advance())
            }
            var isFloat = false
            if (!isAtEnd() && peek() == '.') {
                isFloat = true
                sb.append(advance())
                if (isAtEnd() || peek() !in '0'..'9') fail("expected fractional digit in number")
                while (!isAtEnd() && peek() in '0'..'9') sb.append(advance())
            }
            if (!isAtEnd() && (peek() == 'e' || peek() == 'E')) {
                isFloat = true
                sb.append(advance())
                if (!isAtEnd() && (peek() == '+' || peek() == '-')) sb.append(advance())
                if (isAtEnd() || peek() !in '0'..'9') fail("expected exponent digit")
                while (!isAtEnd() && peek() in '0'..'9') sb.append(advance())
            }
            val raw = sb.toString()
            val dbl = raw.toDoubleOrNull() ?: fail("invalid number '$raw'")
            val intVal = if (!isFloat) raw.toIntOrNull() else null
            return JsonAstNumber(startLine, raw, dbl, intVal)
        }

        private fun expect(expected: Char) {
            if (isAtEnd() || peek() != expected) {
                fail("expected '$expected'")
            }
            advance()
        }

        private fun expectLiteral(literal: String) {
            for (expected in literal) {
                if (isAtEnd() || peek() != expected) fail("invalid token; expected '$literal'")
                advance()
            }
        }

        private fun fail(detail: String): Nothing {
            throw ParseException(line, column, detail)
        }
    }
}
