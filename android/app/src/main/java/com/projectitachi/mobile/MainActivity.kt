package com.projectitachi.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF080B10)
private val Panel = Color(0xFF121923)
private val Accent = Color(0xFF63E6BE)
private val Muted = Color(0xFF91A0B2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ItachiApp() }
    }
}

@Composable
private fun ItachiApp() {
    var prompt by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Assistant") }
    var messages by remember { mutableStateOf(listOf("ITACHI Mobile is ready. Add your AI provider in Settings to enable cloud responses.")) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Accent,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Assistant", "Today", "Memory", "Settings").forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Text(when(item) { "Assistant" -> "✦"; "Today" -> "◷"; "Memory" -> "◇"; else -> "⚙" }) },
                        label = { Text(item) }
                    )
                }
            }
        }) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Text("ITACHI", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text(tab, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("Your personal mobile assistant", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(20.dp))
                when (tab) {
                    "Assistant" -> {
                        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(messages) { message ->
                                Surface(color = Panel, shape = RoundedCornerShape(16.dp)) {
                                    Text(message, Modifier.padding(16.dp), color = Color.White, lineHeight = 21.sp)
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = prompt, onValueChange = { prompt = it },
                                modifier = Modifier.weight(1f),
                                placeholder = { Text("Message ITACHI…") },
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = {
                                if (prompt.isNotBlank()) {
                                    messages = messages + "You: " + prompt.trim()
                                    prompt = ""
                                }
                            }, colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
                                Text("Send", color = Ink)
                            }
                        }
                        Text("Connect an AI provider in Settings to enable real AI replies.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                    "Today" -> InfoPanel("Today", "Your daily overview and tasks will live here.")
                    "Memory" -> InfoPanel("Memory", "Your saved notes and preferences will live here.")
                    else -> InfoPanel("Settings", "Provider connection and API key setup are not wired in this build yet.")
                }
            }
        }
    }
}

@Composable
private fun InfoPanel(title: String, body: String) {
    Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text(title, color = Accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            Text(body, color = Muted, lineHeight = 22.sp)
        }
    }
}
