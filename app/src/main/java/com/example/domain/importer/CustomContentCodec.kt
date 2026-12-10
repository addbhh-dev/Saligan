package com.example.domain.importer

object CustomContentCodec {

    private val bracketLineRegex = Regex("^\\s*\\[([A-Za-z])(?:\\s*-\\s*[^\\]]+)?]\\s*(.*)$")

    /**
     * Formats non-blank per-choice rationales into the importer's standard:
     * `[A] ...` / `[A - Correct] ...` multi-line format.
     */
    fun formatPerChoiceRationales(
        rationales: List<String>,
        correctIndex: Int
    ): String {
        val lines = rationales.mapIndexedNotNull { index, raw ->
            val clean = raw.trim()
            if (clean.isEmpty()) {
                null
            } else {
                val letter = ('A' + index)
                if (index == correctIndex) "[$letter - Correct] $clean" else "[$letter] $clean"
            }
        }
        return lines.joinToString("\n")
    }

    /**
     * Parses `[A] ...` / `[A - Correct] ...` lines back into individual per-choice rationale strings.
     * Falls back to placing unformatted rationale text into the correct choice's slot.
     */
    fun parsePerChoiceRationales(
        rawRationale: String,
        correctIndex: Int,
        choiceCount: Int = 4
    ): List<String> {
        val slots = MutableList(choiceCount) { "" }
        val trimmed = rawRationale.trim()
        if (trimmed.isEmpty() || trimmed == "Imported study question.") {
            return slots
        }

        var matchedAny = false
        var lastSlotIndex: Int? = null
        trimmed.lines().forEach { line ->
            val match = bracketLineRegex.matchEntire(line)
            if (match != null) {
                val letter = match.groupValues[1].uppercase().firstOrNull()
                val text = match.groupValues[2].trim()
                val idx = if (letter != null) letter - 'A' else -1
                if (idx in 0 until choiceCount) {
                    matchedAny = true
                    lastSlotIndex = idx
                    slots[idx] = if (slots[idx].isEmpty()) text else "${slots[idx]} $text".trim()
                }
            } else if (matchedAny && line.isNotBlank() && lastSlotIndex != null) {
                val idx = lastSlotIndex!!
                slots[idx] = "${slots[idx]} ${line.trim()}".trim()
            }
        }

        if (!matchedAny) {
            val targetIdx = correctIndex.coerceIn(0, (choiceCount - 1).coerceAtLeast(0))
            if (targetIdx in slots.indices) {
                slots[targetIdx] = trimmed
            }
        }
        return slots
    }
}
