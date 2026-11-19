package com.example.adn_chitato

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        bottomNav.setOnItemSelectedListener { item ->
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
                    Toast.makeText(
                        this,
                        "Rekap Hari Ini: Pembelian Rp 46,28 Jt | Kasbon Rp 8,05 Jt",
                        Toast.LENGTH_LONG
                    ).show()
                    false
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