package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Lesson
import com.example.data.LessonCatalog
import com.example.data.MiaAiRepository
import com.example.data.ProgressRepository
import com.example.speech.PronunciationSpeaker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "MiaViewModel"

private const val DEFAULT_MIA_WELCOME =
    "Olá! Eu sou a Mia, a tua professora de inglês 💜\n\n" +
        "Fala comigo sem medo de errar! Podes escrever em português ou tentar uma frase em inglês " +
        "(como «Hello, Mia!» ou «Good morning!») e eu ajudo-te com muita calma."

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isFromMia: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

data class ChatUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(id = "welcome", isFromMia = true, text = DEFAULT_MIA_WELCOME)
    ),
    val isBusy: Boolean = false,
    val activeLessonLabel: String? = null,
    val errorMessage: String? = null,
    val lastFailedPrompt: String? = null
)

class MiaViewModel(application: Application) : AndroidViewModel(application) {

    private val progressRepository = ProgressRepository(application.applicationContext)
    private val aiRepository = MiaAiRepository()
    private val speaker = PronunciationSpeaker(application.applicationContext)

    val lessons: List<Lesson> = LessonCatalog.lessons

    val completedLessonIds: StateFlow<Set<Int>> = progressRepository.completedLessonIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptySet()
        )

    private val _chatState = MutableStateFlow(ChatUiState())
    val chatState: StateFlow<ChatUiState> = _chatState.asStateFlow()

    init {
        aiRepository.startNewSession(DEFAULT_MIA_WELCOME)
    }

    fun speakEnglish(text: String, slow: Boolean = false) {
        speaker.speakEnglish(text, slow = slow)
    }

    fun toggleLessonCompleted(lessonId: Int) {
        viewModelScope.launch {
            val currentlyDone = lessonId in completedLessonIds.value
            progressRepository.toggleLessonCompleted(lessonId, !currentlyDone)
        }
    }

    fun markLessonCompleted(lessonId: Int) {
        viewModelScope.launch {
            progressRepository.toggleLessonCompleted(lessonId, true)
        }
    }

    fun startLessonPracticeInChat(lesson: Lesson) {
        val starter = lesson.chatStarterPt
        aiRepository.startNewSession(starter)
        _chatState.value = ChatUiState(
            messages = listOf(
                ChatMessage(
                    id = "lesson_starter_${lesson.id}_${System.currentTimeMillis()}",
                    isFromMia = true,
                    text = starter
                )
            ),
            isBusy = false,
            activeLessonLabel = lesson.label,
            errorMessage = null,
            lastFailedPrompt = null
        )
    }

    fun resetChat() {
        aiRepository.startNewSession(DEFAULT_MIA_WELCOME)
        _chatState.value = ChatUiState(
            messages = listOf(
                ChatMessage(
                    id = "welcome_${System.currentTimeMillis()}",
                    isFromMia = true,
                    text = DEFAULT_MIA_WELCOME
                )
            )
        )
    }

    fun sendMessage(rawText: String) {
        val prompt = rawText.trim()
        if (prompt.isEmpty() || _chatState.value.isBusy) return

        val userMessage = ChatMessage(isFromMia = false, text = prompt)
        val streamingId = UUID.randomUUID().toString()
        val miaPlaceholder = ChatMessage(
            id = streamingId,
            isFromMia = true,
            text = "",
            isStreaming = true
        )

        _chatState.update { state ->
            state.copy(
                messages = state.messages + userMessage + miaPlaceholder,
                isBusy = true,
                errorMessage = null,
                lastFailedPrompt = null
            )
        }

        viewModelScope.launch {
            val accumulated = StringBuilder()
            try {
                val greeting = _chatState.value.messages.firstOrNull()?.text ?: DEFAULT_MIA_WELCOME
                aiRepository.sendMessageStream(prompt, greeting).collect { chunk ->
                    accumulated.append(chunk)
                    val currentText = accumulated.toString()
                    _chatState.update { state ->
                        state.copy(
                            messages = state.messages.map { msg ->
                                if (msg.id == streamingId) {
                                    msg.copy(text = currentText, isStreaming = true)
                                } else {
                                    msg
                                }
                            }
                        )
                    }
                }

                if (accumulated.isBlank()) {
                    throw IllegalStateException("A Mia recebeu uma resposta vazia do servidor.")
                }

                _chatState.update { state ->
                    state.copy(
                        messages = state.messages.map { msg ->
                            if (msg.id == streamingId) {
                                msg.copy(text = accumulated.toString().trim(), isStreaming = false)
                            } else {
                                msg
                            }
                        },
                        isBusy = false
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat response timed out", e)
                handleChatFailure(
                    streamingId = streamingId,
                    failedPrompt = prompt,
                    message = "A ligação demorou muito tempo. Verifica a tua internet e tenta novamente."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI chat failed", e)
                val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Não foi possível falar com a Mia agora."
                handleChatFailure(
                    streamingId = streamingId,
                    failedPrompt = prompt,
                    message = detail
                )
            }
        }
    }

    fun retryLastMessage() {
        val prompt = _chatState.value.lastFailedPrompt ?: return
        _chatState.update { state ->
            state.copy(errorMessage = null, lastFailedPrompt = null)
        }
        sendMessage(prompt)
    }

    private fun handleChatFailure(streamingId: String, failedPrompt: String, message: String) {
        _chatState.update { state ->
            state.copy(
                messages = state.messages.filterNot { it.id == streamingId },
                isBusy = false,
                errorMessage = message,
                lastFailedPrompt = failedPrompt
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        speaker.shutdown()
    }
}
