package com.example.adn_chitato

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar

class SnackDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_snack_detail)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        findViewById<Button>(R.id.btnWebInfo).setOnClickListener {
            startActivity(Intent(this, WebInfoActivity::class.java))
        }

        // Fitur baru: Share info snack lewat Android Sharesheet
        findViewById<Button>(R.id.btnShare).setOnClickListener {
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