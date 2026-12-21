package com.lia.assistant.ui
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(onTalk: () -> Unit, onChat: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "lia-orb")
    val pulse by transition.animateFloat(0.9f, 1.06f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "pulse")
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF09091B), Color(0xFF171033), Color(0xFF080817)))).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.Center) {
            Text("LIA ", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black)
            Text("AI", color = Color(0xFFC16BFF), fontSize = 34.sp, fontWeight = FontWeight.Black)
        }
        Text("Y O U R   A I   A S S I S T A N T", color = Color(0xFFB9A9D8), fontSize = 10.sp)
        Spacer(Modifier.height(42.dp))
        Text("Hi, I'm LIA", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
        Text("Always here for you", color = Color(0xFFBFA8E8), fontSize = 15.sp)
        Spacer(Modifier.weight(1f))
        Box(Modifier.size((210 * pulse).dp).shadow(28.dp, CircleShape).background(Brush.radialGradient(listOf(Color(0xFF9B55FF), Color(0xFF29205F), Color(0xFF101025))), CircleShape), contentAlignment = Alignment.Center) {
            Box(Modifier.size(168.dp).background(Color(0xFF15122F), CircleShape), contentAlignment = Alignment.Center) { Text("🎙", fontSize = 58.sp) }
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = onTalk, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8144E8))) {
            Text("Tap to Talk", fontSize = 18.sp, modifier = Modifier.padding(horizontal = 28.dp, vertical = 6.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text("Speak naturally in Hindi, Hinglish or English", color = Color(0xFFAAA2C4), fontSize = 12.sp)
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onChat, modifier = Modifier.fillMaxWidth()) { Text("Chat with LIA", modifier = Modifier.padding(8.dp)) }
    }
}
