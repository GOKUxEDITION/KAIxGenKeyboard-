package com.kaixgen.keyboard

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SetupScreen(
                        onEnableKeyboard = {
                            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                        },
                        onSelectKeyboard = {
                            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                            imm.showInputMethodPicker()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SetupScreen(
    onEnableKeyboard: () -> Unit,
    onSelectKeyboard: () -> Unit
) {
    var testText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "KAIxGen All-in-One Keyboard",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "Hinglish, Coding Mode, Unicode Fonts, Stickers & Inline Tools — 100% offline & ad-free.",
            style = MaterialTheme.typography.bodyMedium
        )
        Button(onClick = onEnableKeyboard, modifier = Modifier.fillMaxWidth()) {
            Text("Step 1: Enable KAIxGen Keyboard")
        }
        Button(onClick = onSelectKeyboard, modifier = Modifier.fillMaxWidth()) {
            Text("Step 2: Select KAIxGen Keyboard")
        }
        OutlinedTextField(
            value = testText,
            onValueChange = { testText = it },
            label = { Text("Test typing here (Hinglish, Code, Fonts, Calc)") },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        )
    }
}
