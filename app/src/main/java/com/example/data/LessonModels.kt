package com.example.data

data class PhraseItem(
    val id: String,
    val english: String,
    val portuguese: String,
    val pronunciationGuide: String,
    val usageTipPt: String,
    val exampleDialogueEn: String,
    val exampleDialoguePt: String
)

data class PracticeQuestion(
    val promptPt: String,
    val options: List<String>,
    val correctIndex: Int,
    val encouragementPt: String
)

data class Lesson(
    val id: Int,
    val label: String,
    val titlePt: String,
    val subtitlePt: String,
    val miaIntroPt: String,
    val previewPhrases: String,
    val phrases: List<PhraseItem>,
    val quiz: PracticeQuestion,
    val chatStarterPt: String
)

object LessonCatalog {
    val lessons: List<Lesson> = listOf(
        Lesson(
            id = 1,
            label = "Aula 1",
            titlePt = "Primeiros Cumprimentos",
            subtitlePt = "Começa com simpatia e educação",
            miaIntroPt = "Olá! Que alegria ter-te aqui comigo. Nesta primeira aula vais aprender três expressões mágicas que abrem sorrisos em qualquer lugar: Hello, Good morning e Thank you. Vai devagar, ouve o som e repete em voz alta!",
            previewPhrases = "Hello • Good morning • Thank you",
            phrases = listOf(
                PhraseItem(
                    id = "hello",
                    english = "Hello",
                    portuguese = "Olá",
                    pronunciationGuide = "Hé-lou",
                    usageTipPt = "Usa com qualquer pessoa e a qualquer hora do dia. É simples, simpático e educado.",
                    exampleDialogueEn = "Hello! I am Mia.",
                    exampleDialoguePt = "Olá! Eu sou a Mia."
                ),
                PhraseItem(
                    id = "good_morning",
                    english = "Good morning",
                    portuguese = "Bom dia",
                    pronunciationGuide = "Gud mór-nin",
                    usageTipPt = "Diz-se de manhã até ao meio-dia. Em Angola, é ótimo para cumprimentar vizinhos, colegas ou professores!",
                    exampleDialogueEn = "Good morning, teacher!",
                    exampleDialoguePt = "Bom dia, professora!"
                ),
                PhraseItem(
                    id = "thank_you",
                    english = "Thank you",
                    portuguese = "Obrigado / Obrigada",
                    pronunciationGuide = "Fén-kiu",
                    usageTipPt = "Serve tanto para homem como para mulher. Sempre que alguém te ajudar, sorri e diz Thank you!",
                    exampleDialogueEn = "Thank you for your help!",
                    exampleDialoguePt = "Obrigado pela tua ajuda!"
                )
            ),
            quiz = PracticeQuestion(
                promptPt = "Chegaste à escola às 8h da manhã e queres dizer «Bom dia» em inglês. Qual escolhes?",
                options = listOf("Thank you", "Good morning", "Goodbye"),
                correctIndex = 1,
                encouragementPt = "Muito bem! «Good morning» significa Bom dia. Estás a ir lindamente!"
            ),
            chatStarterPt = "Olá! Escolhemos praticar a Aula 1 juntos 💜\n\nPodes tentar dizer-me «Good morning, Mia!» ou «Thank you!» em inglês. Não tenhas medo de errar, eu estou aqui para te ajudar com calma."
        ),
        Lesson(
            id = 2,
            label = "Aula 2",
            titlePt = "Apresentações e Gentileza",
            subtitlePt = "Diz o teu nome e faz novos amigos",
            miaIntroPt = "Parabéns por chegares à Aula 2! Agora que já sabes cumprimentar, vamos aprender a apresentar-te e a ser ainda mais gentil em inglês. Respira fundo, vamos passo a passo!",
            previewPhrases = "My name is… • Please • Nice to meet you",
            phrases = listOf(
                PhraseItem(
                    id = "my_name_is",
                    english = "My name is…",
                    portuguese = "O meu nome é…",
                    pronunciationGuide = "Mai neim iz…",
                    usageTipPt = "Completa com o teu nome no fim. Por exemplo: My name is Ana.",
                    exampleDialogueEn = "Hello! My name is Paulo.",
                    exampleDialoguePt = "Olá! O meu nome é Paulo."
                ),
                PhraseItem(
                    id = "nice_to_meet_you",
                    english = "Nice to meet you",
                    portuguese = "Prazer em conhecer-te",
                    pronunciationGuide = "Nais tu mit iu",
                    usageTipPt = "Diz-se logo depois de saberes o nome de alguém pela primeira vez.",
                    exampleDialogueEn = "Nice to meet you, Mia!",
                    exampleDialoguePt = "Prazer em conhecer-te, Mia!"
                ),
                PhraseItem(
                    id = "please",
                    english = "Please",
                    portuguese = "Por favor",
                    pronunciationGuide = "Pliz",
                    usageTipPt = "Uma palavrinha curta que deixa qualquer pedido muito educado.",
                    exampleDialogueEn = "Water, please.",
                    exampleDialoguePt = "Água, por favor."
                ),
                PhraseItem(
                    id = "youre_welcome",
                    english = "You're welcome",
                    portuguese = "De nada",
                    pronunciationGuide = "Iór uél-cam",
                    usageTipPt = "É a resposta carinhosa quando alguém te diz «Thank you».",
                    exampleDialogueEn = "Thank you! — You're welcome!",
                    exampleDialoguePt = "Obrigado! — De nada!"
                )
            ),
            quiz = PracticeQuestion(
                promptPt = "Alguém acabou de te dizer «Thank you». Como respondes «De nada» com simpatia?",
                options = listOf("You're welcome", "My name is", "Good morning"),
                correctIndex = 0,
                encouragementPt = "Excelente! «You're welcome» é a resposta perfeita para agradecer de volta!"
            ),
            chatStarterPt = "Que bom praticarmos a Aula 2 juntos! 🌸\n\nExperimenta apresentar-te em inglês escrevendo «My name is...» com o teu nome!"
        ),
        Lesson(
            id = 3,
            label = "Aula 3",
            titlePt = "Conversas do Dia a Dia",
            subtitlePt = "Pergunta, pede ajuda e despede-te",
            miaIntroPt = "Já estás na Aula 3! Que orgulho tenho de ti! Hoje vais aprender frases muito úteis para conversar, pedir ajuda com confiança e despedir-te com carinho.",
            previewPhrases = "How are you? • I am fine • Goodbye",
            phrases = listOf(
                PhraseItem(
                    id = "how_are_you",
                    english = "How are you?",
                    portuguese = "Como estás?",
                    pronunciationGuide = "Ráu ar iu?",
                    usageTipPt = "Pergunta clássica depois de dizer «Hello» ou «Good morning».",
                    exampleDialogueEn = "Hello! How are you?",
                    exampleDialoguePt = "Olá! Como estás?"
                ),
                PhraseItem(
                    id = "i_am_fine",
                    english = "I am fine, thank you",
                    portuguese = "Estou bem, obrigado(a)",
                    pronunciationGuide = "Ai ém fain, fén-kiu",
                    usageTipPt = "Resposta simples e educada quando alguém pergunta como estás.",
                    exampleDialogueEn = "I am fine, thank you. And you?",
                    exampleDialoguePt = "Estou bem, obrigado. E tu?"
                ),
                PhraseItem(
                    id = "can_you_help_me",
                    english = "Can you help me?",
                    portuguese = "Podes ajudar-me?",
                    pronunciationGuide = "Kén iu rélp mi?",
                    usageTipPt = "Não tenhas vergonha de usar quando precisares de ajuda ou explicação.",
                    exampleDialogueEn = "Excuse me, can you help me?",
                    exampleDialoguePt = "Com licença, podes ajudar-me?"
                ),
                PhraseItem(
                    id = "goodbye",
                    english = "Goodbye",
                    portuguese = "Adeus / Até logo",
                    pronunciationGuide = "Gud-bai",
                    usageTipPt = "Usa para te despedires com educação no final de uma conversa.",
                    exampleDialogueEn = "Goodbye, see you soon!",
                    exampleDialoguePt = "Adeus, até breve!"
                )
            ),
            quiz = PracticeQuestion(
                promptPt = "Se um amigo te perguntar «How are you?», qual é a melhor resposta para principiantes?",
                options = listOf("I am fine, thank you", "Good morning", "Please"),
                correctIndex = 0,
                encouragementPt = "Fantástico! «I am fine, thank you» mostra que entendeste perfeitamente!"
            ),
            chatStarterPt = "Chegámos à Aula 3! Estou muito orgulhosa de ti ✨\n\nVou começar eu: «Hello! How are you today?» — tenta responder em inglês como te sentes!"
        )
    )

    fun getLesson(id: Int): Lesson = lessons.firstOrNull { it.id == id } ?: lessons.first()
}
