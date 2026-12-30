package com.saqib.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Message(val text: String, val fromUser: Boolean)

data class ChatState(val messages: List<Message> = emptyList(), val replying: Boolean = false)

class ChatViewModel : ViewModel() {
    private val current = MutableStateFlow(ChatState())
    val state = current.asStateFlow()

    fun send(input: String) {
        val text = input.trim()
        if (text.isEmpty() || current.value.replying) return
        val conversation = current.value.messages + Message(text, true)
        current.value = ChatState(conversation, replying = true)
        viewModelScope.launch {
            delay(550)
            val reply = when {
                "plan" in text.lowercase() ->
                    "Choose one goal, block 25 minutes for the first step, then take a five-minute break. Finish by writing down what comes next."
                "idea" in text.lowercase() ->
                    "Try a photo journal. Capture one detail from your day and add a single sentence about why it caught your eye."
                else -> "You wrote “${text.take(100)}${if (text.length > 100) "…" else ""}”. This is an offline demo. Try asking for a plan or an idea."
            }
            current.value = ChatState(conversation + Message(reply, false))
        }
    }
}
