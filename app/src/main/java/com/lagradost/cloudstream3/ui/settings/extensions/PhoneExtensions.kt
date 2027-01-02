package com.lagradost.cloudstream3.ui.settings.extensions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

private data class Inspection(val message: String, val titles: List<String> = emptyList())

// Inspect only. Installation and repository changes stay in the existing manager.
private fun inspect(text: String): Inspection {
    val invalid = Inspection("Paste a repository object or a list of plugins.")
    // Reject excessive nesting before the platform's recursive parser runs.
    var depth = 0
    var quoted = false
    var escaped = false
    for (ch in text) {
        when {
            escaped -> escaped = false
            quoted && ch == '\\' -> escaped = true
            ch == '"' -> quoted = !quoted
            !quoted && (ch == '[' || ch == '{') -> if (++depth > 64) return invalid
            !quoted && (ch == ']' || ch == '}') -> if (--depth < 0) return invalid
        }
    }
    if (quoted || depth != 0) return invalid
    return try {
        val input = JSONTokener(text)
        val data = input.nextValue()
        if (input.nextClean() != 0.toChar()) return invalid
        when (data) {
            is JSONObject -> {
                val links = data.optJSONArray("pluginLists") ?: return Inspection("Missing pluginLists.")
                if (links.length() == 0 || (0 until links.length()).any {
                        val link = links.optString(it).trim()
                        !link.startsWith("https://") && !link.startsWith("http://")
                    }) return Inspection("Check the URLs in pluginLists.")
                Inspection(data.optString("name", "Repository") + " · " + links.length() +
                    " plugin list(s). Open the manager to add the repository URL.")
            }
            is JSONArray -> {
                val names = (0 until data.length()).mapNotNull { index ->
                    data.optJSONObject(index)?.optString("name")?.trim()?.takeIf { it.isNotBlank() }
                }
                Inspection(names.size.toString() + " plugin(s) found in JSON.", names.take(8))
            }
            else -> invalid
        }
    } catch (_: org.json.JSONException) {
        Inspection("Invalid JSON. Check the brackets and quotes.")
    }
}

@Composable
internal fun PhoneExtensions(openManager: (String?) -> Unit) {
    var url by rememberSaveable { mutableStateOf("") }
    var json by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<Inspection?>(null) }
    val ink = Color(0xFFF4F4F6)
    val muted = Color(0xFFDEEDFF)
    val teal = Color(0xFF87E7FF)
    val field = OutlinedTextFieldDefaults.colors(
        focusedTextColor = ink, unfocusedTextColor = ink,
        focusedContainerColor = Color(0xFF172944), unfocusedContainerColor = Color(0xFF172944),
        focusedBorderColor = Color.White, unfocusedBorderColor = Color(0xFF624A73),
        cursorColor = teal
    )
    Column(
        Modifier.fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF442158), Color(0xFF080E20), Color(0xFF080E20))))
            .displayCutoutPadding().imePadding().verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text("MUHIT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 19.sp)
        Text("CINE", color = teal, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(22.dp))
        Text("Extensions", color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Button(
            onClick = { openManager(null) }, modifier = Modifier.padding(vertical = 8.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9B2549), contentColor = Color.White)
        ) { Text("Repository manager →") }
        Text("Repository URL or shortcode", color = muted, fontSize = 12.sp)
        OutlinedTextField(
            value = url, onValueChange = { url = it; result = null },
            placeholder = { Text("https://…/repo.json", color = muted) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            colors = field, shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("Or paste the repository JSON to check it", color = muted, fontSize = 12.sp)
        OutlinedTextField(
            value = json, onValueChange = { json = it; result = null },
            placeholder = { Text("""{"name":"…","pluginLists":["https://…/plugins.json"]}""", color = muted) },
            modifier = Modifier.fillMaxWidth(), minLines = 3, maxLines = 6,
            colors = field, shape = RoundedCornerShape(12.dp)
        )
        Button(
            onClick = {
                when {
                    json.length > 524288 -> result = Inspection("Use the repository URL for large lists.")
                    json.isNotBlank() -> result = inspect(json)
                    url.isNotBlank() -> openManager(url.trim())
                    else -> result = Inspection("Enter a URL or paste repository JSON.")
                }
            },
            shape = RoundedCornerShape(10.dp), modifier = Modifier.padding(vertical = 12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ink, contentColor = Color(0xFF111111))
        ) { Text("Check repository") }
        result?.let { Text(it.message, color = muted, fontSize = 13.sp) }
        Spacer(Modifier.height(18.dp))
        Text("Plugins in this repository", color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        val names = result?.titles.orEmpty()
        if (names.isEmpty()) {
            Text(if (result == null) "Nothing checked yet." else "No plugins to show yet.", color = muted)
        } else {
            names.forEach { Text(it, color = ink, modifier = Modifier.padding(vertical = 8.dp)) }
            Text("Use Repository manager to install plugins from your added repositories.", color = muted)
        }
    }
}
