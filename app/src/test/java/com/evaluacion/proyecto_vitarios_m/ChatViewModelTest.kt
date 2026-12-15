package com.evaluacion.proyecto_vitarios_m

import android.app.Application
import com.evaluacion.proyecto_vitarios_m.data.local.dao.ChatMessageDao
import com.evaluacion.proyecto_vitarios_m.data.local.entity.ChatMessageEntity
import com.evaluacion.proyecto_vitarios_m.data.repository.ChatRepository
import com.evaluacion.proyecto_vitarios_m.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeChatDao : ChatMessageDao {
        private val items = MutableStateFlow<List<ChatMessageEntity>>(emptyList())
        override fun getAllMessages(): Flow<List<ChatMessageEntity>> = items
        override suspend fun insertMessage(message: ChatMessageEntity) {
            items.value = items.value + message
        }
        override suspend fun deleteAllMessages() {
            items.value = emptyList()
        }
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `sendMessage ignora texto vacio y responde automaticamente a emociones`() = runTest {
        val viewModel = ChatViewModel(Application(), ChatRepository(FakeChatDao()))

        viewModel.sendMessage("   ")
        assertTrue(viewModel.messages.value.isEmpty())

        viewModel.sendMessage("Hola, me siento muy ansioso")
        advanceTimeBy(1500)

        val msgs = viewModel.messages.first { it.size >= 2 }
        assertEquals("USER", msgs[0].sender)
        assertEquals("BOT", msgs[1].sender)
        assertTrue(msgs[1].message.contains("ansiedad", ignoreCase = true))
    }
}