package com.example.adn_chitato

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.adn_chitato.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        binding.btnDaftar.setOnClickListener {
            val nama = binding.etRegNama.text.toString().trim()
            val email = binding.etRegEmail.text.toString().trim()
            val username = binding.etRegUsername.text.toString().trim()
            val password = binding.etRegPassword.text.toString().trim()
            val confirmPassword = binding.etRegConfirmPassword.text.toString().trim()

            when {
                nama.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty() -> {
                    Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show()
                }
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    binding.etRegEmail.error = "Format email tidak valid"
                    binding.etRegEmail.requestFocus()
                }
                password.length < 5 -> {
                    binding.etRegPassword.error = "Password minimal 5 karakter"
                    binding.etRegPassword.requestFocus()
                }
                password != confirmPassword -> {
                    binding.etRegConfirmPassword.error = "Konfirmasi password tidak cocok"
                    binding.etRegConfirmPassword.requestFocus()
                }
                else -> {
                    session.registerUser(nama, email, username, password)

                    val resultIntent = Intent().apply {
                        putExtra("EXTRA_EMAIL", email)
                    }
                    setResult(RESULT_OK, resultIntent)

                    Toast.makeText(
                        this,
                        "Registrasi berhasil! Silakan masuk dengan $email",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }
        }

        binding.tvKeLogin.setOnClickListener {
            finish()
        }
    }
}