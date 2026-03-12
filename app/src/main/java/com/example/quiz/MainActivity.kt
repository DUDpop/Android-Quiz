package com.example.quiz

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.quiz.ui.MenuFragment

class MainActivity : AppCompatActivity(), QuizNavigator {

    private val quizController = QuizController()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, MenuFragment.newInstance())
                .commit()
        }
    }

    override fun openMenu() {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, MenuFragment.newInstance())
            .commit()
    }

    override fun startQuiz() {
        quizController.startNewQuiz()
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, com.example.quiz.ui.QuestionFragment.newInstance())
            .commit()
    }

    override fun openResults() {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, com.example.quiz.ui.ResultFragment.newInstance())
            .commit()
    }

    override fun getQuizController(): QuizController = quizController
}

interface QuizNavigator {
    fun openMenu()
    fun startQuiz()
    fun openResults()
    fun getQuizController(): QuizController
}