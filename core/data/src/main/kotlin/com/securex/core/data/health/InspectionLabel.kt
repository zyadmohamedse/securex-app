package com.securex.core.data.health

private const val MAX_LABEL_INPUT_UNITS = 512
private const val MAX_LABEL_OUTPUT_UNITS = 120

/** Display text only. Never changes the canonical package used for identity or Settings actions. */
internal fun inspectionLabel(label: CharSequence?): String? {
    if (label == null) return null
    val input = label.subSequence(0, minOf(label.length, MAX_LABEL_INPUT_UNITS)).toString()
    val output = StringBuilder(MAX_LABEL_OUTPUT_UNITS)
    var index = 0
    var spacePending = false
    var hasBaseCharacter = false
    while (index < input.length) {
        val codePoint = input.codePointAt(index)
        index += Character.charCount(codePoint)
        if (codePoint in 0xD800..0xDFFF) continue // Drop unpaired UTF-16 units.
        if (Character.getType(codePoint) == Character.FORMAT.toInt() &&
            codePoint != 0x200C && codePoint != 0x200D
        ) {
            continue // Preserve Arabic/emoji joining.
        }
        if (Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint) ||
            Character.isISOControl(codePoint)
        ) {
            spacePending = output.isNotEmpty()
            continue
        }
        val needed = Character.charCount(codePoint) + if (spacePending) 1 else 0
        if (output.length + needed > MAX_LABEL_OUTPUT_UNITS) break
        if (spacePending) output.append(' ')
        output.appendCodePoint(codePoint)
        when (Character.getType(codePoint)) {
            Character.FORMAT.toInt(), Character.NON_SPACING_MARK.toInt(),
            Character.COMBINING_SPACING_MARK.toInt(), Character.ENCLOSING_MARK.toInt() -> Unit

            else -> hasBaseCharacter = true
        }
        spacePending = false
    }
    return output.toString().takeIf { hasBaseCharacter }
}
