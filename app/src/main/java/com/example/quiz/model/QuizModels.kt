package com.example.quiz.model

enum class Difficulty {
    EASY, MEDIUM, HARD
}

data class AnswerOption(
    val id: Int,
    val text: String,
)

data class Question(
    val id: Int,
    val text: String,
    val options: List<AnswerOption>,
    val correctOptionId: Int,
    val hint: String,
    val timeLimitSeconds: Int = 30
)

data class QuestionResult(
    val questionId: Int,
    val isCorrect: Boolean,
    val selectedOptionId: Int?,
    val timeSpentSeconds: Int
)

data class QuizAttempt(
    val timestamp: Long,
    val score: Int,
    val totalQuestions: Int,
    val difficulty: Difficulty
)

data class User(
    val name: String,
    val difficulty: Difficulty
)

