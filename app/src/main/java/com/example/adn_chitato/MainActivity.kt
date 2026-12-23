package com.example.adn_chitato

import com.example.adn_chitato.databinding.ActivityMainBinding
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_timbangan -> {
                    loadFragment(TimbanganFragment())
                    true
                }
                R.id.nav_harga -> {
                    loadFragment(SnackFragment())
                    true
                }
                R.id.nav_kasbon -> {
                    loadFragment(KasbonFragment())
                    true
                }
                R.id.nav_laporan -> {
                    loadFragment(LaporanFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}