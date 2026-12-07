package com.example.allinonekeyboard.ime

enum class KeyboardMode {
    STANDARD,
    CODING,
    FONTS,
    MEDIA,
    TOOLS
}

object FontMapper {
    private val boldSerifUpper = ('A'..'Z').zip(0x1D400..0x1D419).toMap()
    private val boldSerifLower = ('a'..'z').zip(0x1D41A..0x1D433).toMap()

    fun toBoldSerif(input: Char): String {
        val codePoint = boldSerifUpper[input] ?: boldSerifLower[input] ?: return input.toString()
        return String(Character.toChars(codePoint))
    }
}
