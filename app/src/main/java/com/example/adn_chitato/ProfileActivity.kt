package com.example.adn_chitato

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.example.adn_chitato.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.header.toolbar)
        supportActionBar?.title = "Profil Saya"
        binding.header.toolbar.setNavigationOnClickListener { finish() }
        val session = SessionManager(this)
        binding.tvNama.text = session.getNama()
        binding.tvEmail.text = session.getEmail()
        Log.d("LIFECYCLE", "Profil onCreate")
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_profil, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_developer -> startActivity(Intent(this, ProfileDeveloperActivity::class.java))
            R.id.menu_logout -> {
                SessionManager(this).logout()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    override fun onStart() {
        super.onStart()
        Log.d("LIFECYCLE", "Profil onStart")
    }

    override fun onPause() {
        super.onPause()
        Log.d("LIFECYCLE", "Profil onPause")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("LIFECYCLE", "Profil onDestroy")
    }
}
