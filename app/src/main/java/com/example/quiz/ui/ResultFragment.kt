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
import com.example.quiz.storage.AuthStorage
import com.example.quiz.storage.HistoryStorage

class ResultFragment : Fragment() {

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
        val view = inflater.inflate(R.layout.fragment_result, container, false)

        val controller = navigator?.getQuizController()
        val attempt = controller?.buildAttemptSummary()

        val textResult: TextView = view.findViewById(R.id.text_result)
        val textDetails: TextView = view.findViewById(R.id.text_result_details)

        if (attempt != null) {
            textResult.text = getString(
                R.string.result_score,
                attempt.score,
                attempt.totalQuestions
            )
            textDetails.text = getString(
                R.string.result_difficulty,
                attempt.difficulty.name
            )

            val auth = AuthStorage(requireContext())
            val username = auth.currentUserNameOrNull()
            if (username != null) {
                HistoryStorage(requireContext()).saveAttempt(username, attempt)
            }
        }

        val buttonRetry: Button = view.findViewById(R.id.button_retry)
        val buttonMenu: Button = view.findViewById(R.id.button_menu)

        buttonRetry.setOnClickListener {
            navigator?.startQuiz()
        }

        buttonMenu.setOnClickListener {
            navigator?.openMenu()
        }

        return view
    }

    companion object {
        fun newInstance() = ResultFragment()
    }
}

