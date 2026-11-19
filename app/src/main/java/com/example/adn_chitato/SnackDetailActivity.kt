package com.example.adn_chitato

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.adn_chitato.databinding.ActivitySnackDetailBinding

class SnackDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySnackDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySnackDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.btnWebInfo.setOnClickListener {
            startActivity(Intent(this, WebInfoActivity::class.java))
        }

        binding.btnShare.setOnClickListener {
            val teks = getString(
                R.string.share_text,
                getString(R.string.snack_name),
                getString(R.string.value_energi),
                getString(R.string.value_lemak),
                getString(R.string.value_karbo),
                getString(R.string.value_natrium)
            )
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, teks)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, getString(R.string.share_title)))
        }
    }
}