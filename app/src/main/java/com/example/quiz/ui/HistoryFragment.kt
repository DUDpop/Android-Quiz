package com.example.quiz.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.quiz.R
import com.example.quiz.storage.AuthStorage
import com.example.quiz.storage.HistoryStorage

class HistoryFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_history, container, false)
        val listContainer: LinearLayout = view.findViewById(R.id.history_list)
        val emptyText: TextView = view.findViewById(R.id.text_empty_history)
        val backButton: Button = view.findViewById(R.id.button_history_back)

        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val auth = AuthStorage(requireContext())
        val username = auth.currentUserNameOrNull()
        if (username == null) {
            emptyText.visibility = View.VISIBLE
            emptyText.text = getString(R.string.history_requires_login)
            listContainer.visibility = View.GONE
            return view
        }

        val storage = HistoryStorage(requireContext())
        val attempts = storage.loadAttempts(username)

        if (attempts.isEmpty()) {
            emptyText.visibility = View.VISIBLE
            listContainer.visibility = View.GONE
        } else {
            emptyText.visibility = View.GONE
            listContainer.visibility = View.VISIBLE
            val dateFormat = android.text.format.DateFormat.getDateFormat(context)
            attempts.forEach { attempt ->
                val itemView = inflater.inflate(R.layout.item_history_attempt, listContainer, false)
                val textTitle: TextView = itemView.findViewById(R.id.text_history_title)
                val textSubtitle: TextView = itemView.findViewById(R.id.text_history_subtitle)
                textTitle.text = getString(
                    R.string.history_item_score,
                    attempt.score,
                    attempt.totalQuestions
                )
                textSubtitle.text = getString(
                    R.string.history_item_details,
                    dateFormat.format(attempt.timestamp),
                    attempt.difficulty.name
                )
                listContainer.addView(itemView)
            }
        }

        return view
    }

    companion object {
        fun newInstance() = HistoryFragment()
    }
}

