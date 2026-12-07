package com.kaixgen.keyboard.ime

enum class KeyboardMode(val label: String) {
    STANDARD("Type"),
    CODING("Code"),
    FONTS("Fonts"),
    MEDIA("Media"),
    TOOLS("Tools")
}

enum class FontStyle(val label: String) {
    NORMAL("Normal"),
    BOLD_SERIF("𝐁𝐨𝐥𝐝"),
    MONOSPACE("𝙼𝚘𝚗𝚘"),
    SCRIPT("𝒮𝒸𝓇𝒾𝓅𝓉")
}

object FontMapper {
    private val boldUpper = ('A'..'Z').zip(0x1D400..0x1D419).toMap()
    private val boldLower = ('a'..'z').zip(0x1D41A..0x1D433).toMap()
    private val monoUpper = ('A'..'Z').zip(0x1D670..0x1D689).toMap()
    private val monoLower = ('a'..'z').zip(0x1D68A..0x1D6A3).toMap()

    fun transform(input: String, style: FontStyle): String {
        if (style == FontStyle.NORMAL) return input
        return buildString {
            for (ch in input) {
                val cp = when (style) {
                    FontStyle.BOLD_SERIF -> boldUpper[ch] ?: boldLower[ch]
                    FontStyle.MONOSPACE -> monoUpper[ch] ?: monoLower[ch]
                    FontStyle.SCRIPT -> boldUpper[ch]?.plus(0xD0) ?: boldLower[ch]?.plus(0xD0)
                    FontStyle.NORMAL -> null
                }
                if (cp != null) append(String(Character.toChars(cp))) else append(ch)
            }
        }
    }
}

object HinglishDictionary {
    private val words = mapOf(
        "namaste" to "नमस्ते",
        "kya" to "क्या",
        "kaise" to "कैसे",
        "bhai" to "भाई",
        "acha" to "अच्छा",
        "accha" to "अच्छा",
        "haan" to "हाँ",
        "nahi" to "नहीं",
        "pyaar" to "प्यार",
        "shukriya" to "शुक्रिया",
        "theek" to "ठीक",
        "chal" to "चल",
        "ghar" to "घर",
        "dost" to "दोस्त",
        "hindi" to "हिंदी",
        "india" to "इंडिया",
        "bharat" to "भारत",
        "kal" to "कल",
        "aaj" to "आज",
        "abhi" to "अभी",
        "karo" to "करो",
        "karna" to "करना",
        "hai" to "है",
        "ho" to "हो",
        "tum" to "तुम",
        "hum" to "हम",
        "main" to "मैं",
        "aur" to "और",
        "sab" to "सब",
        "bahut" to "बहुत",
        "mast" to "मस्त"
    )

    fun translate(word: String): String? = words[word.lowercase()]
}
