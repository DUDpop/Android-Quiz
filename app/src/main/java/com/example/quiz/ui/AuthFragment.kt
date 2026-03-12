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
import com.google.android.material.textfield.TextInputEditText

class AuthFragment : Fragment() {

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
        val view = inflater.inflate(R.layout.fragment_auth, container, false)

        val inputLogin: TextInputEditText = view.findViewById(R.id.input_login)
        val inputPassword: TextInputEditText = view.findViewById(R.id.input_password)
        val textStatus: TextView = view.findViewById(R.id.text_auth_status)
        val btnLogin: Button = view.findViewById(R.id.button_login)
        val btnRegister: Button = view.findViewById(R.id.button_register)
        val btnBack: Button = view.findViewById(R.id.button_auth_back)

        val auth = AuthStorage(requireContext())

        fun applyLoginSuccess(username: String) {
            val controller = navigator?.getQuizController() ?: return
            val savedDifficultyName = auth.loadUserDifficultyOrNull(username)
            val difficulty = savedDifficultyName?.let {
                runCatching { Difficulty.valueOf(it) }.getOrNull()
            } ?: controller.currentDifficulty
            controller.updateUser(User(name = username, difficulty = difficulty))
            navigator?.openMenu()
        }

        btnLogin.setOnClickListener {
            val username = inputLogin.text?.toString().orEmpty()
            val password = inputPassword.text?.toString().orEmpty()
            when (auth.login(username, password)) {
                AuthStorage.AuthResult.Success -> applyLoginSuccess(username.trim())
                AuthStorage.AuthResult.InvalidInput -> textStatus.text = getString(R.string.auth_error_invalid_input)
                AuthStorage.AuthResult.UserNotFound -> textStatus.text = getString(R.string.auth_error_user_not_found)
                AuthStorage.AuthResult.WrongPassword -> textStatus.text = getString(R.string.auth_error_wrong_password)
                AuthStorage.AuthResult.UserAlreadyExists -> textStatus.text = ""
            }
        }

        btnRegister.setOnClickListener {
            val username = inputLogin.text?.toString().orEmpty()
            val password = inputPassword.text?.toString().orEmpty()
            when (auth.register(username, password)) {
                AuthStorage.AuthResult.Success -> applyLoginSuccess(username.trim())
                AuthStorage.AuthResult.InvalidInput -> textStatus.text = getString(R.string.auth_error_invalid_input)
                AuthStorage.AuthResult.UserAlreadyExists -> textStatus.text = getString(R.string.auth_error_user_exists)
                AuthStorage.AuthResult.UserNotFound -> textStatus.text = ""
                AuthStorage.AuthResult.WrongPassword -> textStatus.text = ""
            }
        }

        btnBack.setOnClickListener {
            navigator?.openMenu()
        }

        return view
    }

    companion object {
        fun newInstance() = AuthFragment()
    }
}

