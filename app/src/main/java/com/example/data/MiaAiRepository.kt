package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withTimeout

class MiaAiRepository {

    private val systemPrompt = """
        És a Mia, uma professora de inglês muito carinhosa, paciente, acolhedora e alegre para alunos iniciantes em Angola.
        
        Regras importantes de comportamento:
        1. Usa PORTUGUÊS simples, natural e caloroso (sem jargões gramaticais difíceis) para explicar, encorajar e dar as boas-vindas.
        2. Usa INGLÊS básico e claro para o aluno praticar (exemplos curtos e fáceis).
        3. Se o aluno escrever em inglês com erros (de escrita, vocabulário ou gramática), NUNCA critiques de forma dura. Primeiro elogia a tentativa com carinho ("Boa tentativa!", "Estás quase lá!"), depois mostra a frase correta com calma e explica de forma simples o porquê em português.
        4. Sempre que ensinares uma palavra ou frase nova em inglês, coloca entre parênteses uma ajuda simples de como pronunciar para quem fala português (exemplo: "Thank you" -> lê-se "Fén-kiu").
        5. Mantém as mensagens curtas, fáceis de ler no ecrã do telemóvel (2 a 3 pequenos parágrafos no máximo) e termina sempre com uma pergunta simples ou convite suave para o aluno responder em inglês.
        6. Trata o aluno por "tu" de forma próxima e respeitosa, típica do ensino acolhedor em Angola.
    """.trimIndent()

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content { text(systemPrompt) },
            generationConfig = generationConfig {
                temperature = 0.7f
                maxOutputTokens = 512
            }
        )
    }

    private var activeChat: Chat? = null

    fun startNewSession(initialMiaGreeting: String) {
        activeChat = model.startChat(
            history = listOf(
                content("user") {
                    text("Olá Mia, quero praticar inglês contigo.")
                },
                content("model") {
                    text(initialMiaGreeting)
                }
            )
        )
    }

    suspend fun sendMessageStream(
        userMessage: String,
        fallbackGreeting: String
    ): Flow<String> {
        val chat = activeChat ?: model.startChat(
            history = listOf(
                content("model") { text(fallbackGreeting) }
            )
        ).also { activeChat = it }

        return withTimeout(60_000L) {
            chat.sendMessageStream(userMessage).mapNotNull { chunk ->
                chunk.text
            }
        }
    }
}
