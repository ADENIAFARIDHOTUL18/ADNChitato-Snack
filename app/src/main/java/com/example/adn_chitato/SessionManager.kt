package com.example.adn_chitato

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "simtos_session"
        private const val KEY_IS_LOGIN = "is_login"
        private const val KEY_ONBOARDING = "is_onboarding_done"
        private const val KEY_NAMA = "nama_user"
        private const val KEY_EMAIL = "email_user"
        private const val KEY_USERNAME = "username_user"
        private const val KEY_PASSWORD = "password_user"
    }

    fun setOnboardingDone(done: Boolean = true) {
        prefs.edit().putBoolean(KEY_ONBOARDING, done).apply()
    }

    fun isOnboardingDone(): Boolean = prefs.getBoolean(KEY_ONBOARDING, false)

    fun registerUser(nama: String, email: String, username: String, password: String) {
        prefs.edit().apply {
            putString(KEY_NAMA, nama)
            putString(KEY_EMAIL, email)
            putString(KEY_USERNAME, username)
            putString(KEY_PASSWORD, password)
            apply()
        }
    }

    fun checkLogin(userOrEmail: String, password: String): Boolean {
        val regEmail = prefs.getString(KEY_EMAIL, "")
        val regUser = prefs.getString(KEY_USERNAME, "")
        val regPass = prefs.getString(KEY_PASSWORD, "")

        val cocokAkunDaftar = (userOrEmail.equals(regEmail, ignoreCase = true) ||
                userOrEmail.equals(regUser, ignoreCase = true)) &&
                password == regPass && !regPass.isNullOrEmpty()

        val cocokAdminDefault = (userOrEmail == "admin" || userOrEmail == "admin@simtos.id") &&
                password == "12345"

        return cocokAkunDaftar || cocokAdminDefault
    }

    fun setLogin(isLogin: Boolean, userOrEmail: String = "Admin RAM") {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGIN, isLogin)
            if (prefs.getString(KEY_NAMA, null).isNullOrEmpty()) {
                putString(KEY_NAMA, userOrEmail)
            }
            apply()
        }
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGIN, false)

    fun isLogin(): Boolean = isLoggedIn()

    fun getNama(): String = prefs.getString(KEY_NAMA, "Admin RAM Sawit") ?: "Admin RAM Sawit"

    fun getEmail(): String = prefs.getString(KEY_EMAIL, "admin@simtos.id") ?: "admin@simtos.id"

    fun getRegisteredEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun logout() {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGIN, false)
            putBoolean(KEY_ONBOARDING, false)
            apply()
        }
    }

    fun clearSession() = logout()
}