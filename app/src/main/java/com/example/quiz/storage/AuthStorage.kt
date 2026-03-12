package com.example.quiz.storage

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest

class AuthStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isLoggedIn(): Boolean = prefs.getString(KEY_CURRENT_USER, null) != null

    fun currentUserNameOrNull(): String? = prefs.getString(KEY_CURRENT_USER, null)

    fun logout() {
        prefs.edit().remove(KEY_CURRENT_USER).apply()
    }

    fun register(username: String, password: String): AuthResult {
        val u = username.trim()
        if (u.isEmpty() || password.isEmpty()) return AuthResult.InvalidInput
        if (userExists(u)) return AuthResult.UserAlreadyExists

        prefs.edit()
            .putString(userPasswordKey(u), hash(password))
            .apply()
        prefs.edit().putString(KEY_CURRENT_USER, u).apply()
        return AuthResult.Success
    }

    fun login(username: String, password: String): AuthResult {
        val u = username.trim()
        if (u.isEmpty() || password.isEmpty()) return AuthResult.InvalidInput
        val expectedHash = prefs.getString(userPasswordKey(u), null) ?: return AuthResult.UserNotFound
        if (expectedHash != hash(password)) return AuthResult.WrongPassword
        prefs.edit().putString(KEY_CURRENT_USER, u).apply()
        return AuthResult.Success
    }

    fun loadUserDifficultyOrNull(username: String): String? =
        prefs.getString(userDifficultyKey(username), null)

    fun saveUserDifficulty(username: String, difficultyName: String) {
        prefs.edit().putString(userDifficultyKey(username), difficultyName).apply()
    }

    private fun userExists(username: String): Boolean =
        prefs.contains(userPasswordKey(username))

    private fun userPasswordKey(username: String) = "user_password_hash_${sanitize(username)}"

    private fun userDifficultyKey(username: String) = "user_difficulty_${sanitize(username)}"

    private fun sanitize(username: String): String =
        username.trim().lowercase().replace(Regex("[^a-z0-9_\\-\\.]+"), "_")

    private fun hash(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString(separator = "") { b -> "%02x".format(b) }
    }

    enum class AuthResult {
        Success,
        InvalidInput,
        UserAlreadyExists,
        UserNotFound,
        WrongPassword
    }

    companion object {
        private const val PREFS_NAME = "quiz_auth_prefs"
        private const val KEY_CURRENT_USER = "current_user"
    }
}

