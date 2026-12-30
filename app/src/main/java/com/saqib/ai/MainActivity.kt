package com.saqib.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val blue = Color(0xFF599AFF)
private val gray = Color(0xFFA2A6AE)
private val panel = Color(0xFF161719)

class MainActivity : ComponentActivity() {
    private val chat by viewModels<ChatViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = blue, background = Color.Black)) {
                val state by chat.state.collectAsStateWithLifecycle()
                Chat(state, chat::send)
            }
        }
    }
}

@Composable
private fun Chat(state: ChatState, send: (String) -> Unit) {
    val list = rememberLazyListState()
    val messages = state.messages
    LaunchedEffect(messages.size, state.replying) {
        if (messages.isNotEmpty()) list.animateScrollToItem(messages.lastIndex + if (state.replying) 1 else 0)
    }
    Surface(color = Color.Black, contentColor = Color.White) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(horizontal = 18.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.mark), null, Modifier.size(30.dp))
                Text("SAQIB AI", Modifier.padding(start = 10.dp).weight(1f), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Box(Modifier.size(6.dp).background(blue, CircleShape))
                Text("Offline demo", Modifier.padding(start = 7.dp), color = gray, fontSize = 13.sp)
            }
            HorizontalDivider(color = Color(0xFF222326))
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(), state = list,
                contentPadding = PaddingValues(vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp, if (messages.isEmpty()) Alignment.CenterVertically else Alignment.Top)
            ) {
                if (messages.isEmpty()) item {
                    Text("Hello.", color = blue, fontSize = 38.sp, lineHeight = 46.sp, fontWeight = FontWeight.SemiBold)
                    Text("What’s on your mind?", fontSize = 30.sp, lineHeight = 37.sp, letterSpacing = (-1).sp)
                    Text("Replies are simulated on this device.", Modifier.padding(top = 12.dp, bottom = 22.dp), color = gray)
                    listOf("Help me plan my day", "Give me a creative idea").forEach { prompt ->
                        OutlinedButton(onClick = { send(prompt) }, border = BorderStroke(1.dp, Color(0xFF36383D))) {
                            Text(prompt, color = Color.White)
                            Text("  ↗", color = blue)
                        }
                    }
                }
                items(messages) { message ->
                    if (message.fromUser) {
                        Row(Modifier.fillMaxWidth().padding(start = 40.dp), horizontalArrangement = Arrangement.End) {
                            Text(message.text, Modifier.background(panel, RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp)).padding(16.dp))
                        }
                    } else {
                        Column {
                            Text("SAQIB AI   /   SIMULATED", color = blue, fontSize = 11.sp, letterSpacing = 1.sp)
                            Text(message.text, Modifier.padding(top = 6.dp), lineHeight = 24.sp)
                        }
                    }
                }
                if (state.replying) item { Text("Simulating reply…", color = blue) }
            }
            Composer(state.replying, send)
        }
    }
}

@Composable
private fun Composer(busy: Boolean, send: (String) -> Unit) {
    var draft by rememberSaveable { mutableStateOf("") }
    val enabled = !busy && draft.isNotBlank()
    fun submit() {
        if (enabled) {
            send(draft)
            draft = ""
        }
    }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp).background(panel, RoundedCornerShape(30.dp))
            .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = draft, onValueChange = { draft = it.take(4000) },
            modifier = Modifier.weight(1f).semantics { contentDescription = "Message" },
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
            cursorBrush = SolidColor(blue), maxLines = 5,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { submit() }),
            decorationBox = { field ->
                Box {
                    if (draft.isEmpty()) Text("Message SAQIB AI", color = gray)
                    field()
                }
            }
        )
        FilledIconButton(onClick = ::submit, enabled = enabled, modifier = Modifier.size(48.dp).semantics { contentDescription = "Send" }) {
            Text("↑", fontSize = 24.sp)
        }
    }
}
