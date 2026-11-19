package com.example.adn_chitato

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.adn_chitato.databinding.ActivityOnboardingBinding
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        val slides = listOf(
            OnboardingItem(
                R.drawable.logo_simtos,
                "Catat Timbangan TBS Akurat",
                "Hitung berat bruto sawit, potongan sortasi otomatis 3%, dan estimasi bayar petani secara real-time di RAM."
            ),
            OnboardingItem(
                R.drawable.ic_palm_logo,
                "Pantau Harga & Mutu Sawit",
                "Cek pembaruan harga TBS pabrik harian, simulasi rendemen CPO, serta portal informasi kelapa sawit terkini."
            ),
            OnboardingItem(
                R.drawable.ic_nav_wallet,
                "Kelola Kasbon Petani Rapi",
                "Catat pinjaman pupuk maupun biaya panen petani dengan transparan dan terintegrasi di UD. Toke Sawit Berkah."
            )
        )

        val adapter = OnboardingAdapter(slides)
        binding.viewPagerOnboarding.adapter = adapter

        TabLayoutMediator(binding.tabIndicator, binding.viewPagerOnboarding) { _, _ -> }.attach()

        binding.viewPagerOnboarding.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                binding.btnNext.text =
                    if (position == slides.lastIndex) "Mulai Sekarang" else "Lanjut"
            }
        })

        fun selesaiOnboarding() {
            session.setOnboardingDone(true)
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.btnSkip.setOnClickListener { selesaiOnboarding() }

        binding.btnNext.setOnClickListener {
            val current = binding.viewPagerOnboarding.currentItem
            if (current < slides.lastIndex) {
                binding.viewPagerOnboarding.currentItem = current + 1
            } else {
                selesaiOnboarding()
            }
        }
    }
}