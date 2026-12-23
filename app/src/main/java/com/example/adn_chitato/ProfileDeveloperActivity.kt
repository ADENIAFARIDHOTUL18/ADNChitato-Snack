package com.example.adn_chitato

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.adn_chitato.databinding.ActivityProfileDeveloperBinding

class ProfileDeveloperActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileDeveloperBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileDeveloperBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.pasang("Profil Developer") { finish() }
    }
}
