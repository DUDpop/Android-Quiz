package com.example.quiz.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.quiz.QuizNavigator
import com.example.quiz.R
import com.example.quiz.model.Difficulty
import com.example.quiz.model.User
import com.example.quiz.storage.AuthStorage

class MenuFragment : Fragment() {

    private var navigator: QuizNavigator? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        navigator = context as? QuizNavigator
    }

    override fun onDetach() {
        super.onDetach()
        navigator = null
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_menu, container, false)

        val startButton: Button = view.findViewById(R.id.button_start_quiz)
        val historyButton: Button = view.findViewById(R.id.button_history)
        val authButton: Button = view.findViewById(R.id.button_auth)
        val logoutButton: Button = view.findViewById(R.id.button_logout)
        val difficultyEasy: Button = view.findViewById(R.id.button_difficulty_easy)
        val difficultyMedium: Button = view.findViewById(R.id.button_difficulty_medium)
        val difficultyHard: Button = view.findViewById(R.id.button_difficulty_hard)
        val userText: TextView = view.findViewById(R.id.text_user)
        val difficultyText: TextView = view.findViewById(R.id.text_difficulty)

        val quizController = navigator?.getQuizController()
        val auth = AuthStorage(requireContext())
        val currentName = auth.currentUserNameOrNull()
        if (currentName != null && quizController != null && quizController.currentUser.name != currentName) {
            val savedDifficultyName = auth.loadUserDifficultyOrNull(currentName)
            val savedDifficulty = savedDifficultyName?.let {
                runCatching { Difficulty.valueOf(it) }.getOrNull()
            }
            quizController.updateUser(
                User(
                    name = currentName,
                    difficulty = savedDifficulty ?: quizController.currentDifficulty
                )
            )
        }
        userText.text = getString(R.string.menu_user, quizController?.currentUser?.name ?: "Гость")
        quizController?.let { controller ->
            difficultyText.text = getString(
                R.string.menu_difficulty,
                when (controller.currentDifficulty) {
                    Difficulty.EASY -> getString(R.string.difficulty_easy)
                    Difficulty.MEDIUM -> getString(R.string.difficulty_medium)
                    Difficulty.HARD -> getString(R.string.difficulty_hard)
                }
            )
        }

        val loggedIn = auth.isLoggedIn()
        historyButton.isEnabled = loggedIn
        historyButton.alpha = if (loggedIn) 1f else 0.5f
        authButton.visibility = if (loggedIn) View.GONE else View.VISIBLE
        logoutButton.visibility = if (loggedIn) View.VISIBLE else View.GONE

        startButton.setOnClickListener {
            val controller = navigator?.getQuizController() ?: return@setOnClickListener
            startButton.isEnabled = false
            startButton.text = getString(R.string.menu_loading_quiz)
            controller.loadQuestionsFromFirebase(controller.currentDifficulty) { success ->
                if (success) {
                    controller.startNewQuiz()
                    navigator?.startQuiz()
                } else {
                    startButton.isEnabled = true
                    startButton.text = getString(R.string.menu_start_quiz)
                }
            }
        }

        historyButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .setCustomAnimations(
                    R.anim.slide_in_right,
                    R.anim.slide_out_left,
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
                )
                .replace(R.id.fragment_container, HistoryFragment.newInstance())
                .addToBackStack(null)
                .commit()
        }

        authButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .setCustomAnimations(
                    R.anim.slide_in_right,
                    R.anim.slide_out_left,
                    R.anim.slide_in_left,
                    R.anim.slide_out_right
                )
                .replace(R.id.fragment_container, AuthFragment.newInstance())
                .addToBackStack(null)
                .commit()
        }

        logoutButton.setOnClickListener {
            auth.logout()
            val controller = navigator?.getQuizController()
            if (controller != null) {
                controller.updateUser(User(name = "Гость", difficulty = controller.currentDifficulty))
            }
            navigator?.openMenu()
        }

        difficultyEasy.setOnClickListener { updateDifficulty(Difficulty.EASY) }
        difficultyMedium.setOnClickListener { updateDifficulty(Difficulty.MEDIUM) }
        difficultyHard.setOnClickListener { updateDifficulty(Difficulty.HARD) }

        return view
    }

    private fun updateDifficulty(difficulty: Difficulty) {
        val controller = navigator?.getQuizController() ?: return
        controller.updateUser(
            User(
                name = controller.currentUser.name,
                difficulty = difficulty
            )
        )
        val auth = AuthStorage(requireContext())
        val username = auth.currentUserNameOrNull()
        if (username != null) {
            auth.saveUserDifficulty(username, difficulty.name)
        }
        view?.findViewById<TextView>(R.id.text_difficulty)?.text =
            getString(
                R.string.menu_difficulty,
                when (difficulty) {
                    Difficulty.EASY -> getString(R.string.difficulty_easy)
                    Difficulty.MEDIUM -> getString(R.string.difficulty_medium)
                    Difficulty.HARD -> getString(R.string.difficulty_hard)
                }
            )
    }

    companion object {
        fun newInstance() = MenuFragment()
    }
}

