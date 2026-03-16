package com.example.quiz

import com.example.quiz.model.Difficulty
import com.example.quiz.model.Question
import com.example.quiz.model.QuestionResult
import com.example.quiz.model.QuizAttempt
import com.example.quiz.model.User
import com.google.firebase.firestore.FirebaseFirestore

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

    fun loadQuestionsFromFirebase(
        difficulty: Difficulty = currentDifficulty,
        onComplete: (Boolean) -> Unit
    ) {
        val db = FirebaseFirestore.getInstance()

        fun parse(snapshot: com.google.firebase.firestore.QuerySnapshot): List<Question> {
            return snapshot.documents.mapNotNull { doc ->
                val text = doc.getString("text") ?: return@mapNotNull null
                val id = (doc.getLong("id") ?: 0L).toInt()
                val correctOptionId = (doc.getLong("correctOptionId") ?: 0L).toInt()
                val hint = doc.getString("hint") ?: ""
                val timeLimitSeconds = (doc.getLong("timeLimitSeconds") ?: 30L).toInt()
                val optionsList = doc.get("options") as? List<Map<String, Any>> ?: emptyList()
                val options = optionsList.mapNotNull { m ->
                    val optId = (m["id"] as? Number)?.toInt() ?: return@mapNotNull null
                    val optText = m["text"] as? String ?: return@mapNotNull null
                    com.example.quiz.model.AnswerOption(optId, optText)
                }
                Question(
                    id = id,
                    text = text,
                    options = options,
                    correctOptionId = correctOptionId,
                    hint = hint,
                    timeLimitSeconds = timeLimitSeconds
                )
            }
        }

        // Preferred structure: separate collections named by difficulty: EASY/MEDIUM/HARD
        val difficultyCollection = difficulty.name
        db.collection(difficultyCollection)
            .get()
            .addOnSuccessListener { snapshot ->
                val loaded = parse(snapshot)
                if (loaded.isNotEmpty()) {
                    questions = loaded
                    currentQuestionIndex = 0
                    _results.clear()
                    onComplete(true)
                    return@addOnSuccessListener
                }

                // Fallback: single collection "questions" with optional field "difficulty"
                db.collection("questions")
                    .whereEqualTo("difficulty", difficulty.name)
                    .get()
                    .addOnSuccessListener { filteredSnapshot ->
                        val filteredLoaded = parse(filteredSnapshot)
                        questions = filteredLoaded
                        currentQuestionIndex = 0
                        _results.clear()
                        onComplete(filteredLoaded.isNotEmpty())
                    }
                    .addOnFailureListener {
                        onComplete(false)
                    }
            }
            .addOnFailureListener {
                onComplete(false)
            }
    }
}

