package com.lia.assistant.ui
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(currentKey: String, onSave: (String) -> Unit) {
    var key by remember(currentKey) { mutableStateOf(currentKey) }
    var saved by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Text("Gemini API key", color = Color(0xFFD7C9F3))
        OutlinedTextField(value = key, onValueChange = { key = it; saved = false }, modifier = Modifier.fillMaxWidth(), label = { Text("Paste your API key") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        Button(onClick = { onSave(key); saved = true }, modifier = Modifier.fillMaxWidth()) { Text("Save API key") }
        if (saved) Text("Key इस फोन में सेव हो गई।", color = Color(0xFF7BE0C5))
        Text("AI chat चलाने के लिए Gemini API key चाहिए। Key ऐप की private preferences में रहती है; source code में नहीं रखी जाती।", color = Color(0xFFAAA2C4))
    }
}
