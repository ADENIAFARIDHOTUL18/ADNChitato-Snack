package com.example.adn_chitato

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.adn_chitato.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager

    private val registerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val emailBaru = result.data?.getStringExtra("EXTRA_EMAIL")
                    ?: session.getRegisteredEmail()

                if (!emailBaru.isNullOrEmpty()) {
                    binding.etUsername.setText(emailBaru)
                    binding.etPassword.text?.clear()
                    binding.etPassword.requestFocus()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        val savedEmail = session.getRegisteredEmail()
        if (!savedEmail.isNullOrEmpty()) {
            binding.etUsername.setText(savedEmail)
            binding.etPassword.text?.clear()
        }

        binding.btnLogin.setOnClickListener {
            val userOrEmail = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (userOrEmail.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, getString(R.string.error_empty), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (session.checkLogin(userOrEmail, password)) {
                session.setLogin(true, userOrEmail)
                bukaDashboard()
            } else {
                loginSupabase(userOrEmail, password)
            }
        }

        binding.tvDaftarSekarang.setOnClickListener {
            registerLauncher.launch(Intent(this, RegisterActivity::class.java))
        }
    }

    // Cek akun yang sudah daftar di tabel users Supabase
    private fun loginSupabase(userOrEmail: String, password: String) {
        binding.btnLogin.isEnabled = false
        ambilData("users") { list ->
            binding.btnLogin.isEnabled = true
            val akun = list?.firstOrNull {
                (userOrEmail.equals(it.optString("email"), true) ||
                        userOrEmail.equals(it.optString("username"), true)) &&
                        password == it.optString("password")
            }
            if (akun != null) {
                session.registerUser(
                    akun.optString("nama"), akun.optString("email"),
                    akun.optString("username"), password
                )
                session.setLogin(true, userOrEmail)
                bukaDashboard()
            } else {
                Toast.makeText(this, "Email/Username atau password salah!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun bukaDashboard() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
