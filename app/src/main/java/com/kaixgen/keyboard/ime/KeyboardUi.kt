package com.kaixgen.keyboard.ime

import android.view.KeyEvent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BgDark = Color(0xFF121318)
private val KeyBg = Color(0xFF232632)
private val KeyAccent = Color(0xFF3A6FF8)
private val TextPrimary = Color(0xFFF3F4F8)

@Composable
fun KeyboardRootView(service: AllInOneImeService) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgDark)
            .padding(horizontal = 4.dp, vertical = 6.dp)
    ) {
        ModeBar(service)
        Spacer(modifier = Modifier.height(6.dp))
        when (service.currentMode) {
            KeyboardMode.STANDARD -> StandardKeyboard(service)
            KeyboardMode.CODING -> CodingKeyboard(service)
            KeyboardMode.FONTS -> FontsKeyboard(service)
            KeyboardMode.MEDIA -> MediaDrawer(service)
            KeyboardMode.TOOLS -> ToolsPanel(service)
        }
    }
}

@Composable
private fun ModeBar(service: AllInOneImeService) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        KeyboardMode.entries.forEach { mode ->
            val selected = service.currentMode == mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) KeyAccent else KeyBg)
                    .clickable { service.currentMode = mode }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode.label,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun StandardKeyboard(service: AllInOneImeService) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val suggestion = service.hinglishSuggestion
        if (suggestion != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(KeyAccent)
                    .clickable { service.applyHinglishSuggestion() }
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(text = "${service.currentWordBuffer} → $suggestion", color = TextPrimary, fontSize = 13.sp)
            }
        } else {
            Text(
                text = if (service.isHinglishEnabled) "Hinglish: ON" else "English",
                color = Color(0xFF9EA4B8),
                fontSize = 12.sp,
                modifier = Modifier
                    .clickable { service.isHinglishEnabled = !service.isHinglishEnabled }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
    QwertyGrid(service)
}

@Composable
private fun CodingKeyboard(service: AllInOneImeService) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        KeyButton("Esc", Modifier.weight(1f)) { service.sendNavigationKey(KeyEvent.KEYCODE_ESCAPE) }
        KeyButton("Tab", Modifier.weight(1f)) { service.insertText("    ") }
        KeyButton(
            label = "Ctrl",
            modifier = Modifier.weight(1f),
            highlight = service.isCtrlActive
        ) { service.isCtrlActive = !service.isCtrlActive }
        KeyButton("←", Modifier.weight(1f)) { service.sendNavigationKey(KeyEvent.KEYCODE_DPAD_LEFT) }
        KeyButton("↓", Modifier.weight(1f)) { service.sendNavigationKey(KeyEvent.KEYCODE_DPAD_DOWN) }
        KeyButton("↑", Modifier.weight(1f)) { service.sendNavigationKey(KeyEvent.KEYCODE_DPAD_UP) }
        KeyButton("→", Modifier.weight(1f)) { service.sendNavigationKey(KeyEvent.KEYCODE_DPAD_RIGHT) }
    }
    Spacer(modifier = Modifier.height(4.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf("{", "[", "(", "<", ";", "/", "\\", "|", "&", "$").forEach { sym ->
            KeyButton(sym, Modifier.weight(1f)) { service.commitCharacter(sym) }
        }
    }
    Spacer(modifier = Modifier.height(4.dp))
    QwertyGrid(service)
}

@Composable
private fun FontsKeyboard(service: AllInOneImeService) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        FontStyle.entries.forEach { style ->
            KeyButton(
                label = style.label,
                modifier = Modifier.weight(1f),
                highlight = service.activeFontStyle == style
            ) { service.activeFontStyle = style }
        }
    }
    QwertyGrid(service)
}

@Composable
private fun MediaDrawer(service: AllInOneImeService) {
    val stickers = listOf(
        "Mogambo khush hua!",
        "Picture abhi baaki hai!",
        "All is well",
        "Jhukega nahi!"
    )
    val kaomojis = listOf("¯\\_(ツ)_/¯", "(づ｡◕‿‿◕｡)づ", "(╯°□°)╯︵ ┻━┻", "🔥❤️😂🚀")

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Hindi Dialogue Stickers", color = Color(0xFF9EA4B8), fontSize = 12.sp)
        stickers.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { text ->
                    KeyButton(text, Modifier.weight(1f)) { service.insertText(text) }
                }
            }
        }
        Text("Kaomoji & Emojis", color = Color(0xFF9EA4B8), fontSize = 12.sp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            kaomojis.forEach { k ->
                KeyButton(k, Modifier.weight(1f)) { service.insertText(k) }
            }
        }
    }
}

@Composable
private fun ToolsPanel(service: AllInOneImeService) {
    var expr by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            KeyButton("Undo", Modifier.weight(1f)) { service.sendCtrlShortcut('Z') }
            KeyButton("Redo", Modifier.weight(1f)) { service.sendCtrlShortcut('Y') }
            KeyButton("Select All", Modifier.weight(1f)) { service.sendCtrlShortcut('A') }
            KeyButton("Copy", Modifier.weight(1f)) { service.sendCtrlShortcut('C') }
            KeyButton("Paste", Modifier.weight(1f)) { service.sendCtrlShortcut('V') }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (expr.isEmpty()) "Calc: 0" else "Calc: $expr",
                color = TextPrimary,
                fontSize = 14.sp,
                modifier = Modifier
                    .weight(2f)
                    .background(KeyBg, RoundedCornerShape(6.dp))
                    .padding(10.dp)
            )
            KeyButton("C", Modifier.weight(0.7f)) { expr = "" }
            KeyButton("Insert", Modifier.weight(1f), highlight = true) {
                if (expr.isNotEmpty()) service.insertText(expr)
            }
        }
        listOf(
            listOf("7", "8", "9", "+"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "*"),
            listOf("0", ".", "=", "/")
        ).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { btn ->
                    KeyButton(btn, Modifier.weight(1f)) {
                        if (btn == "=") {
                            expr = evalSimple(expr)
                        } else {
                            expr += btn
                        }
                    }
                }
            }
        }
    }
}

private fun evalSimple(expr: String): String {
    return try {
        val ops = listOf('+', '-', '*', '/')
        val op = ops.firstOrNull { expr.contains(it) } ?: return expr
        val parts = expr.split(op)
        if (parts.size != 2) return expr
        val a = parts[0].toDouble()
        val b = parts[1].toDouble()
        val res = when (op) {
            '+' -> a + b
            '-' -> a - b
            '*' -> a * b
            '/' -> if (b != 0.0) a / b else 0.0
            else -> 0.0
        }
        if (res % 1.0 == 0.0) res.toLong().toString() else res.toString()
    } catch (_: Exception) {
        expr
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QwertyGrid(service: AllInOneImeService) {
    val rows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        rows.forEachIndexed { idx, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (idx == 2) {
                    KeyButton("⇧", Modifier.weight(1.4f), highlight = service.isShifted) {
                        service.isShifted = !service.isShifted
                    }
                }
                row.forEach { key ->
                    val label = if (service.isShifted) key.uppercase() else key
                    KeyButton(label, Modifier.weight(1f)) { service.commitCharacter(key) }
                }
                if (idx == 2) {
                    KeyButton("⌫", Modifier.weight(1.4f)) { service.handleBackspace() }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            KeyButton(",", Modifier.weight(1f)) { service.commitCharacter(",") }
            Box(
                modifier = Modifier
                    .weight(4.5f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(KeyBg)
                    .combinedClickable(
                        onClick = { service.commitSpace() },
                        onLongClick = { service.openImePicker() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("Space", color = TextPrimary, fontSize = 13.sp)
            }
            KeyButton(".", Modifier.weight(1f)) { service.commitCharacter(".") }
            KeyButton("↵", Modifier.weight(1.5f), highlight = true) { service.handleEnter() }
        }
    }
}

@Composable
private fun KeyButton(
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (highlight) KeyAccent else KeyBg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 14.sp,
            maxLines = 1
        )
    }
}
