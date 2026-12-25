package com.projectitachi.mobile

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.util.concurrent.Executors

private val Ink = Color(0xFF080B10)
private val Panel = Color(0xFF121923)
private val Accent = Color(0xFF63E6BE)
private val Muted = Color(0xFF91A0B2)
private val executor = Executors.newSingleThreadExecutor()

data class ChatMessage(val role: String, val text: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ItachiApp(this) }
    }
}

@Composable
private fun ItachiApp(context: Context) {
    val prefs = remember { context.getSharedPreferences("itachi_mobile", Context.MODE_PRIVATE) }
    var tab by remember { mutableStateOf("Assistant") }
    var prompt by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var endpoint by remember { mutableStateOf(prefs.getString("endpoint", "https://api.groq.com/openai/v1") ?: "") }
    var apiKey by remember { mutableStateOf(prefs.getString("api_key", "") ?: "") }
    var model by remember { mutableStateOf(prefs.getString("model", "llama-3.3-70b-versatile") ?: "") }
    var systemPrompt by remember { mutableStateOf(prefs.getString("system", "You are ITACHI, a helpful personal assistant. Be clear, practical, and concise.") ?: "") }
    var taskInput by remember { mutableStateOf("") }
    var memoryInput by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf(ChatMessage("assistant", "ITACHI Mobile is ready. Connect an OpenAI-compatible provider in Settings to enable AI chat.")) }
    val tasks = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("tasks", emptySet()) ?: emptySet()) } }
    val memories = remember { mutableStateListOf<String>().apply { addAll(prefs.getStringSet("memories", emptySet()) ?: emptySet()) } }

    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Accent, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(containerColor = Ink, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Assistant", "Today", "Memory", "Settings").forEach { item ->
                    NavigationBarItem(selected = tab == item, onClick = { tab = item },
                        icon = { Text(when (item) { "Assistant" -> "✦"; "Today" -> "◷"; "Memory" -> "◇"; else -> "⚙" }) },
                        label = { Text(item) })
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("ITACHI", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text(tab, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("Personal assistant · private local notes", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(16.dp))
                when (tab) {
                    "Assistant" -> {
                        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            items(messages) { m ->
                                Surface(color = if (m.role == "user") Color(0xFF1A2930) else Panel, shape = RoundedCornerShape(15.dp)) {
                                    Column(Modifier.fillMaxWidth().padding(13.dp)) {
                                        Text(if (m.role == "user") "YOU" else "ITACHI", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(4.dp))
                                        Text(m.text, color = Color.White, lineHeight = 21.sp)
                                    }
                                }
                            }
                            if (busy) item { Text("ITACHI is thinking…", color = Muted) }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = prompt, onValueChange = { prompt = it }, modifier = Modifier.weight(1f),
                                placeholder = { Text("Ask ITACHI…") }, shape = RoundedCornerShape(15.dp), maxLines = 4)
                            Spacer(Modifier.width(7.dp))
                            Button(enabled = !busy && prompt.isNotBlank(), onClick = {
                                val question = prompt.trim()
                                prompt = ""
                                messages.add(ChatMessage("user", question))
                                if (apiKey.isBlank()) {
                                    messages.add(ChatMessage("assistant", "Add your API key in Settings first. Your key is stored only in this app's private preferences."))
                                } else {
                                    busy = true
                                    val history = messages.takeLast(20).map { it.role to it.text }
                                    val base = endpoint.trim().trimEnd('/')
                                    val key = apiKey
                                    val selectedModel = model
                                    val instruction = systemPrompt
                                    executor.execute {
                                        val answer = requestAi(base, key, selectedModel, instruction, history)
                                        (context as ComponentActivity).runOnUiThread {
                                            messages.add(ChatMessage("assistant", answer))
                                            busy = false
                                        }
                                    }
                                }
                            }, colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Ink)) { Text("Send") }
                        }
                    }
                    "Today" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = taskInput, onValueChange = { taskInput = it }, modifier = Modifier.weight(1f), placeholder = { Text("Add a task") }, singleLine = true)
                            Spacer(Modifier.width(7.dp))
                            Button(onClick = { if (taskInput.isNotBlank()) { tasks.add(taskInput.trim()); prefs.edit().putStringSet("tasks", tasks.toSet()).apply(); taskInput = "" } }) { Text("Add") }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (tasks.isEmpty()) Text("No tasks yet. Add something you want to get done.", color = Muted)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(tasks.toList()) { task ->
                                Surface(color = Panel, shape = RoundedCornerShape(12.dp)) {
                                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(task, Modifier.weight(1f), color = Color.White)
                                        TextButton(onClick = { tasks.remove(task); prefs.edit().putStringSet("tasks", tasks.toSet()).apply() }) { Text("Done") }
                                    }
                                }
                            }
                        }
                    }
                    "Memory" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = memoryInput, onValueChange = { memoryInput = it }, modifier = Modifier.weight(1f), placeholder = { Text("Save a note or preference") }, maxLines = 3)
                            Spacer(Modifier.width(7.dp))
                            Button(onClick = { if (memoryInput.isNotBlank()) { memories.add(memoryInput.trim()); prefs.edit().putStringSet("memories", memories.toSet()).apply(); memoryInput = "" } }) { Text("Save") }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (memories.isEmpty()) Text("Your saved notes stay on this device.", color = Muted)
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(memories.toList()) { note ->
                                Surface(color = Panel, shape = RoundedCornerShape(12.dp)) {
                                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(note, Modifier.weight(1f), color = Color.White)
                                        TextButton(onClick = { memories.remove(note); prefs.edit().putStringSet("memories", memories.toSet()).apply() }) { Text("Delete") }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            item { SettingField("API base URL", endpoint, { endpoint = it }) }
                            item { SettingField("API key", apiKey, { apiKey = it }, secret = true) }
                            item { SettingField("Model", model, { model = it }) }
                            item { SettingField("System instructions", systemPrompt, { systemPrompt = it }, lines = 4) }
                            item {
                                Button(onClick = {
                                    prefs.edit().putString("endpoint", endpoint.trim()).putString("api_key", apiKey.trim())
                                        .putString("model", model.trim()).putString("system", systemPrompt.trim()).apply()
                                    messages.add(ChatMessage("assistant", "Settings saved on this device."))
                                    tab = "Assistant"
                                }, modifier = Modifier.fillMaxWidth()) { Text("Save settings") }
                            }
                            item { Text("Works with OpenAI-compatible chat completion APIs. Default is Groq; choose your provider's base URL, model and key. Network requests go to that provider. Never share your API key.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp) }
                            item { Text("This Android edition provides AI chat, local tasks and local notes. Windows-only desktop automation, Windows overlay, and NVIDIA-only offline models are not part of the Android port.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingField(label: String, value: String, onChange: (String) -> Unit, secret: Boolean = false, lines: Int = 1) {
    Column {
        Text(label, color = Muted, fontSize = 12.sp)
        OutlinedTextField(value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth(),
            singleLine = lines == 1, maxLines = lines, visualTransformation = if (secret) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None)
    }
}

private fun requestAi(base: String, key: String, model: String, system: String, history: List<Pair<String, String>>): String {
    var connection: HttpURLConnection? = null
    return try {
        val url = URL("$base/chat/completions")
        connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20000
            readTimeout = 60000
            doOutput = true
            setRequestProperty("Authorization", "Bearer $key")
            setRequestProperty("Content-Type", "application/json")
        }
        val msgs = JSONArray().put(JSONObject().put("role", "system").put("content", system))
        history.forEach { (role, text) -> msgs.put(JSONObject().put("role", role).put("content", text)) }
        val body = JSONObject().put("model", model).put("messages", msgs).put("temperature", 0.6)
        OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(body.toString()) }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val response = stream.bufferedReader().use { it.readText() }
        if (code !in 200..299) "Provider error ($code): " + runCatching { JSONObject(response).optJSONObject("error")?.optString("message") }.getOrNull().orEmpty().ifBlank { response.take(500) }
        else JSONObject(response).optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")?.optString("content")?.takeIf { it.isNotBlank() }
            ?: "The provider returned an empty response."
    } catch (e: Exception) {
        "Couldn't reach the AI provider: ${e.message ?: "network error"}. Check the base URL, API key and internet connection."
    } finally {
        connection?.disconnect()
    }
}
