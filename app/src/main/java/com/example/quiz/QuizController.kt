package com.example.quiz

import com.example.quiz.model.Difficulty
import com.example.quiz.model.Question
import com.example.quiz.model.QuestionResult
import com.example.quiz.model.QuizAttempt
import com.example.quiz.model.User

class QuizController {

    private var questions: List<Question> = emptyList()

    var currentUser: User = User(name = "Гость", difficulty = Difficulty.MEDIUM)
        private set

    private val _results = mutableListOf<QuestionResult>()
    val results: List<QuestionResult> get() = _results

    val currentDifficulty: Difficulty
        get() = currentUser.difficulty

    fun updateUser(user: User) {
        currentUser = user
    }

    fun startNewQuiz() {
        _results.clear()
        questions = QuizQuestionBank.questionsForDifficulty(currentDifficulty)
        currentQuestionIndex = 0
    }

    private var currentQuestionIndex: Int = 0

    fun getCurrentQuestion(): Question? = questions.getOrNull(currentQuestionIndex)

    fun answerCurrentQuestion(result: QuestionResult) {
        _results.add(result)
        currentQuestionIndex++
    }

    fun isQuizFinished(): Boolean = currentQuestionIndex >= questions.size

    fun buildAttemptSummary(): QuizAttempt {
        val correctCount = results.count { it.isCorrect }
        return QuizAttempt(
            timestamp = System.currentTimeMillis(),
            score = correctCount,
            totalQuestions = questions.size,
            difficulty = currentDifficulty
        )
    }
}

object QuizQuestionBank {
    private val easyQuestions: List<Question> = listOf(
        Question(
            id = 1,
            text = "Какой тип макета позволяет располагать элементы с помощью ограничений?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "ConstraintLayout"),
                com.example.quiz.model.AnswerOption(2, "LinearLayout"),
                com.example.quiz.model.AnswerOption(3, "FrameLayout"),
                com.example.quiz.model.AnswerOption(4, "RelativeLayout")
            ),
            correctOptionId = 1,
            hint = "Этот макет является рекомендованным по умолчанию в Android Studio",
            timeLimitSeconds = 30
        ),
        Question(
            id = 2,
            text = "Какой Layout лучше всего подойдёт для размещения ответов вертикальным списком?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "LinearLayout"),
                com.example.quiz.model.AnswerOption(2, "ConstraintLayout"),
                com.example.quiz.model.AnswerOption(3, "FrameLayout"),
                com.example.quiz.model.AnswerOption(4, "CoordinatorLayout")
            ),
            correctOptionId = 1,
            hint = "Этот Layout располагает элементы один под другим",
            timeLimitSeconds = 25
        ),
        Question(
            id = 3,
            text = "Какой компонент используется для реализации подхода Single Activity с несколькими экранами?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "Service"),
                com.example.quiz.model.AnswerOption(2, "BroadcastReceiver"),
                com.example.quiz.model.AnswerOption(3, "Fragment"),
                com.example.quiz.model.AnswerOption(4, "ContentProvider")
            ),
            correctOptionId = 3,
            hint = "Этот компонент живёт внутри Activity",
            timeLimitSeconds = 30
        )
    )

    private val mediumQuestions: List<Question> = listOf(
        Question(
            id = 101,
            text = "На каком языке пишутся Gradle-скрипты по умолчанию в современных проектах Android Studio?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "Groovy"),
                com.example.quiz.model.AnswerOption(2, "Kotlin DSL"),
                com.example.quiz.model.AnswerOption(3, "Java"),
                com.example.quiz.model.AnswerOption(4, "XML")
            ),
            correctOptionId = 2,
            hint = "Посмотрите расширение файлов build.gradle.kts",
            timeLimitSeconds = 30
        ),
        Question(
            id = 102,
            text = "Какой класс в Android помогает запускать обратный отсчёт времени?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "Handler"),
                com.example.quiz.model.AnswerOption(2, "CoroutineScope"),
                com.example.quiz.model.AnswerOption(3, "CountDownTimer"),
                com.example.quiz.model.AnswerOption(4, "TimerTask")
            ),
            correctOptionId = 3,
            hint = "Он содержит методы onTick и onFinish",
            timeLimitSeconds = 20
        ),
        Question(
            id = 103,
            text = "Какой способ хранения данных подойдёт для простой истории результатов викторины?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "SharedPreferences"),
                com.example.quiz.model.AnswerOption(2, "Room Database"),
                com.example.quiz.model.AnswerOption(3, "ContentProvider"),
                com.example.quiz.model.AnswerOption(4, "FileProvider")
            ),
            correctOptionId = 1,
            hint = "Подходит для небольших объёмов пар «ключ-значение»",
            timeLimitSeconds = 25
        ),
        Question(
            id = 104,
            text = "Какой класс отвечает за отображение экрана в архитектуре Activity + Fragments?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "Activity"),
                com.example.quiz.model.AnswerOption(2, "Fragment"),
                com.example.quiz.model.AnswerOption(3, "ViewModel"),
                com.example.quiz.model.AnswerOption(4, "RecyclerView")
            ),
            correctOptionId = 2,
            hint = "Этот компонент имеет метод onCreateView",
            timeLimitSeconds = 25
        ),
        Question(
            id = 105,
            text = "Какой класс позволяет воспроизвести короткий звук при ответе?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "ToneGenerator"),
                com.example.quiz.model.AnswerOption(2, "MediaRecorder"),
                com.example.quiz.model.AnswerOption(3, "Camera"),
                com.example.quiz.model.AnswerOption(4, "NotificationManager")
            ),
            correctOptionId = 1,
            hint = "Этот класс может издавать стандартные системные сигналы",
            timeLimitSeconds = 20
        ),
        Question(
            id = 106,
            text = "Какой способ анимации проще всего использовать для масштабирования кнопки?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "ObjectAnimator"),
                com.example.quiz.model.AnswerOption(2, "TransitionManager"),
                com.example.quiz.model.AnswerOption(3, "Scene"),
                com.example.quiz.model.AnswerOption(4, "ConstraintSet")
            ),
            correctOptionId = 1,
            hint = "Этот класс анимирует отдельное свойство View",
            timeLimitSeconds = 20
        )
    )

    private val hardQuestions: List<Question> = listOf(
        Question(
            id = 201,
            text = "Чем `StateFlow` принципиально отличается от `LiveData`?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "StateFlow хранит последнее значение и требует CoroutineScope для сбора"),
                com.example.quiz.model.AnswerOption(2, "StateFlow работает только в UI-потоке"),
                com.example.quiz.model.AnswerOption(3, "LiveData можно собирать только в корутинах"),
                com.example.quiz.model.AnswerOption(4, "LiveData всегда горячий поток без значения по умолчанию")
            ),
            correctOptionId = 1,
            hint = "Подумайте про «горячесть», последнее значение и сбор в корутинах",
            timeLimitSeconds = 18
        ),
        Question(
            id = 202,
            text = "Какой из вариантов корректно описывает разницу `launch` и `async` в корутинах?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "`async` возвращает `Deferred<T>`, `launch` — `Job`"),
                com.example.quiz.model.AnswerOption(2, "`launch` блокирует поток до завершения"),
                com.example.quiz.model.AnswerOption(3, "`async` нельзя отменять"),
                com.example.quiz.model.AnswerOption(4, "`launch` всегда выполняется параллельно")
            ),
            correctOptionId = 1,
            hint = "Обе создают корутину, но различаются возвращаемым результатом",
            timeLimitSeconds = 16
        ),
        Question(
            id = 203,
            text = "Что делает `reified` в inline-функциях Kotlin?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "Позволяет получить доступ к типу `T` во время выполнения"),
                com.example.quiz.model.AnswerOption(2, "Запрещает инлайнинг"),
                com.example.quiz.model.AnswerOption(3, "Ставит функцию в отдельный поток"),
                com.example.quiz.model.AnswerOption(4, "Преобразует типы автоматически")
            ),
            correctOptionId = 1,
            hint = "Это связано с type erasure у дженериков",
            timeLimitSeconds = 16
        ),
        Question(
            id = 204,
            text = "Как правильно объяснить `cold flow` vs `hot flow`?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "Cold запускает выполнение при сборе; hot производит значения независимо от подписчиков"),
                com.example.quiz.model.AnswerOption(2, "Hot всегда быстрее cold"),
                com.example.quiz.model.AnswerOption(3, "Cold нельзя отменить"),
                com.example.quiz.model.AnswerOption(4, "Hot работает только в Activity")
            ),
            correctOptionId = 1,
            hint = "Подумайте, зависит ли генерация значений от коллектора",
            timeLimitSeconds = 16
        ),
        Question(
            id = 205,
            text = "Что будет, если вызвать `commit()` у FragmentTransaction после `onSaveInstanceState`?",
            options = listOf(
                com.example.quiz.model.AnswerOption(1, "Может возникнуть `IllegalStateException`"),
                com.example.quiz.model.AnswerOption(2, "Транзакция всегда поставится в очередь без ошибок"),
                com.example.quiz.model.AnswerOption(3, "Android автоматически заменит на `commitNow()`"),
                com.example.quiz.model.AnswerOption(4, "Ничего, это полностью безопасно")
            ),
            correctOptionId = 1,
            hint = "Проблема в том, что состояние уже сохранено",
            timeLimitSeconds = 16
        )
    )

    fun questionsForDifficulty(difficulty: Difficulty): List<Question> =
        when (difficulty) {
            Difficulty.EASY -> easyQuestions
            Difficulty.MEDIUM -> mediumQuestions
            Difficulty.HARD -> hardQuestions
        }
}

