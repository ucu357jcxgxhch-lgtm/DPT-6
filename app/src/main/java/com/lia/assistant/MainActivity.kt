package com.lia.assistant
import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.lia.assistant.data.ApiKeyStore
import com.lia.assistant.ui.ChatScreen
import com.lia.assistant.ui.HomeScreen
import com.lia.assistant.ui.SettingsScreen
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { LiaApp() } }
}
private enum class Page { HOME, CHAT, SETTINGS }

@Composable
private fun LiaApp() {
    val context = LocalContext.current
    var page by remember { mutableStateOf(Page.HOME) }
    var apiKey by remember { mutableStateOf(ApiKeyStore.get(context)) }
    var recognizedText by remember { mutableStateOf("") }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status -> if (status == TextToSpeech.SUCCESS) engineLanguagePlaceholder() }
        tts = engine
        onDispose { engine.stop(); engine.shutdown(); tts = null }
    }
    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        recognizedText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
        if (recognizedText.isNotBlank()) page = Page.CHAT
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "LIA से बोलकर पूछें")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            }
            runCatching { speechLauncher.launch(intent) }
        }
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFB56BFF), secondary = Color(0xFF38E7E0), background = Color(0xFF080817), surface = Color(0xFF17152D))) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF080817)) {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (page) {
                        Page.HOME -> HomeScreen(onTalk = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }, onChat = { page = Page.CHAT })
                        Page.CHAT -> ChatScreen(apiKey, recognizedText, { recognizedText = "" },
                            { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                            { text -> tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "lia-reply") })
                        Page.SETTINGS -> SettingsScreen(apiKey) { ApiKeyStore.save(context, it); apiKey = it.trim() }
                    }
                }
                NavigationBar(containerColor = Color(0xFF17152D)) {
                    NavigationBarItem(page == Page.HOME, { page = Page.HOME }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") })
                    NavigationBarItem(page == Page.CHAT, { page = Page.CHAT }, icon = { Icon(Icons.Default.Chat, null) }, label = { Text("Chat") })
                    NavigationBarItem(page == Page.SETTINGS, { page = Page.SETTINGS }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Settings") })
                }
            }
        }
    }
}
private fun engineLanguagePlaceholder() = Unit
