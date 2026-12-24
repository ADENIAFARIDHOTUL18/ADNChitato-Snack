package com.example.adn_chitato

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.adn_chitato.databinding.ActivityKameraQrBinding
import com.google.android.material.tabs.TabLayoutMediator

class KameraQrActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKameraQrBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKameraQrBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.pasang("Kamera & QR") { finish() }

        binding.viewPager.adapter = KameraQrTabsAdapter(this)
        val judulTab = listOf("Capture", "QR Code", "Scan")
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, posisi ->
            tab.text = judulTab[posisi]
        }.attach()
    }
}