package com.example.quiz.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.quiz.model.Difficulty
import com.example.quiz.model.QuizAttempt
import org.json.JSONArray
import org.json.JSONObject

class HistoryStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveAttempt(username: String, attempt: QuizAttempt) {
        val existing = loadAttempts(username).toMutableList()
        existing.add(0, attempt)
        val jsonArray = JSONArray()
        existing.forEach { a ->
            val obj = JSONObject()
                .put("timestamp", a.timestamp)
                .put("score", a.score)
                .put("totalQuestions", a.totalQuestions)
                .put("difficulty", a.difficulty.name)
            jsonArray.put(obj)
        }
        prefs.edit().putString(historyKey(username), jsonArray.toString()).apply()
    }

    fun loadAttempts(username: String): List<QuizAttempt> {
        val json = prefs.getString(historyKey(username), null)
            ?: prefs.getString(KEY_HISTORY_LEGACY, null) // fallback for older versions
            ?: return emptyList()
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        QuizAttempt(
                            timestamp = obj.getLong("timestamp"),
                            score = obj.getInt("score"),
                            totalQuestions = obj.getInt("totalQuestions"),
                            difficulty = Difficulty.valueOf(obj.getString("difficulty"))
                        )
                    )
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun historyKey(username: String): String =
        "history_${username.trim().lowercase()}"

    companion object {
        private const val PREFS_NAME = "quiz_history_prefs"
        private const val KEY_HISTORY_LEGACY = "history"
    }
}

