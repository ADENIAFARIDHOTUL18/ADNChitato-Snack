package com.example.adn_chitato

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.slider.Slider

class SnackFragment : Fragment() {

    // Nilai gizi per 1 bungkus
    private val energiPerBungkus = 90
    private val lemakPerBungkus = 5
    private val karboPerBungkus = 10
    private val natriumPerBungkus = 105

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_snack, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tombol back di toolbar: kembali ke tab Home
        view.findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav)
                .selectedItemId = R.id.nav_home
        }

        // Tombol web: tetap membuka WebInfoActivity
        view.findViewById<Button>(R.id.btnWebInfo).setOnClickListener {
            startActivity(Intent(requireContext(), WebInfoActivity::class.java))
        }

        // Fitur 1: Share info snack lewat Android Sharesheet
        view.findViewById<Button>(R.id.btnShare).setOnClickListener {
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

        // Fitur 2: Kalkulator gizi dengan Material Slider
        val slider = view.findViewById<Slider>(R.id.sliderPack)
        val tvPackCount = view.findViewById<TextView>(R.id.tvPackCount)
        val tvCalcResult = view.findViewById<TextView>(R.id.tvCalcResult)

        fun hitung(jumlah: Int) {
            tvPackCount.text = getString(R.string.calc_pack, jumlah)
            tvCalcResult.text = getString(
                R.string.calc_result,
                energiPerBungkus * jumlah,
                lemakPerBungkus * jumlah,
                karboPerBungkus * jumlah,
                natriumPerBungkus * jumlah
            )
        }

        hitung(slider.value.toInt())
        slider.addOnChangeListener { _, value, _ ->
            hitung(value.toInt())
        }
    }
}