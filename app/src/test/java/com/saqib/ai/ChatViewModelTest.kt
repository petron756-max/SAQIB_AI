package com.saqib.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.*

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {
    @Before fun setup() = Dispatchers.setMain(StandardTestDispatcher())
    @After fun cleanup() = Dispatchers.resetMain()

    @Test fun ignoresWhitespace() {
        val chat = ChatViewModel()
        chat.send("   ")
        Assert.assertEquals(ChatState(), chat.state.value)
    }

    @Test fun repliesInOrderAndBlocksDuplicateSends() = runTest {
        val chat = ChatViewModel()
        chat.send(" Plan ")
        chat.send("duplicate")
        Assert.assertEquals(ChatState(listOf(Message("Plan", true)), true), chat.state.value)
        advanceUntilIdle()
        Assert.assertFalse(chat.state.value.replying)
        Assert.assertTrue(chat.state.value.messages.last().text.contains("25 minutes"))
        chat.send("hello")
        advanceUntilIdle()
        Assert.assertEquals(listOf(true, false, true, false), chat.state.value.messages.map { it.fromUser })
        Assert.assertTrue(chat.state.value.messages.last().text.contains("offline demo"))
    }
}
