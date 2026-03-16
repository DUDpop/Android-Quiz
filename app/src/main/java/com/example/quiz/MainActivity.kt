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
                .setCustomAnimations(
                    R.anim.fade_in,
                    R.anim.fade_out
                )
                .replace(R.id.fragment_container, MenuFragment.newInstance())
                .commit()
        }
    }

    override fun openMenu() {
        supportFragmentManager
            .beginTransaction()
            .setCustomAnimations(
                R.anim.slide_in_left,
                R.anim.slide_out_right,
                R.anim.slide_in_right,
                R.anim.slide_out_left
            )
            .replace(R.id.fragment_container, MenuFragment.newInstance())
            .commit()
    }

    override fun startQuiz() {
        quizController.startNewQuiz()
        supportFragmentManager
            .beginTransaction()
            .setCustomAnimations(
                R.anim.slide_in_right,
                R.anim.slide_out_left,
                R.anim.slide_in_left,
                R.anim.slide_out_right
            )
            .replace(R.id.fragment_container, com.example.quiz.ui.QuestionFragment.newInstance())
            .addToBackStack(null)
            .commit()
    }

    override fun openResults() {
        supportFragmentManager
            .beginTransaction()
            .setCustomAnimations(
                R.anim.fade_in,
                R.anim.fade_out,
                R.anim.fade_in,
                R.anim.fade_out
            )
            .replace(R.id.fragment_container, com.example.quiz.ui.ResultFragment.newInstance())
            .addToBackStack(null)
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