package com.lia.assistant.ui
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lia.assistant.data.GeminiClient
import kotlinx.coroutines.launch
private data class ChatMessage(val text: String, val fromUser: Boolean)

@Composable
fun ChatScreen(apiKey: String, initialText: String, onInitialTextConsumed: () -> Unit, onListen: () -> Unit, onSpeak: (String) -> Unit) {
    val messages = remember { mutableStateListOf(ChatMessage("नमस्ते! मैं LIA हूँ। मुझसे कुछ भी पूछें।", false)) }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(initialText) { if (initialText.isNotBlank()) { input = initialText; onInitialTextConsumed() } }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Chat with LIA", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(messages) { message ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
                    Surface(color = if (message.fromUser) Color(0xFF6540A8) else Color(0xFF24213D), shape = RoundedCornerShape(18.dp)) {
                        Text(message.text, Modifier.widthIn(max = 290.dp).padding(13.dp), color = Color.White)
                    }
                }
            }
            if (busy) item { Text("LIA सोच रही है…", color = Color(0xFFBDA4E8)) }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f), placeholder = { Text("Ask me anything…") }, maxLines = 4)
            IconButton(onClick = onListen) { Icon(Icons.Default.Mic, "Speak", tint = Color(0xFFB56BFF)) }
            IconButton(enabled = input.isNotBlank() && !busy, onClick = {
                val question = input.trim(); input = ""; messages.add(ChatMessage(question, true)); busy = true
                scope.launch {
                    try { val answer = GeminiClient.ask(apiKey, question); messages.add(ChatMessage(answer, false)); onSpeak(answer) }
                    catch (e: Exception) { messages.add(ChatMessage(e.message ?: "कनेक्शन में समस्या आई।", false)) }
                    finally { busy = false }
                }
            }) { Icon(Icons.Default.Send, "Send", tint = Color(0xFFB56BFF)) }
        }
    }
}
