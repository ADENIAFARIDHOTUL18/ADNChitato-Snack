package com.example.adn_chitato

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val session = SessionManager(this)

        Handler(Looper.getMainLooper()).postDelayed({
            val tujuan = when {
                session.isLoggedIn() -> MainActivity::class.java
                !session.isOnboardingDone() -> OnboardingActivity::class.java
                else -> LoginActivity::class.java
            }
            startActivity(Intent(this, tujuan))
            finish()
        }, 1800)
    }
}