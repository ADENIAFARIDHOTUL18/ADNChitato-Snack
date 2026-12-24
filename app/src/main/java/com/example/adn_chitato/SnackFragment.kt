package com.example.adn_chitato

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.adn_chitato.databinding.FragmentSnackBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class SnackFragment : Fragment() {

    private var _binding: FragmentSnackBinding? = null
    private val binding get() = _binding!!
    private val cpoPerKuintal = 23
    private val kernelPerKuintal = 5
    private val sortasiPerKuintal = 3

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSnackBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.header.pasang("Harga Sawit") { keDashboard() }

        binding.btnWebInfo.setOnClickListener {
            startActivity(Intent(requireContext(), WebInfoActivity::class.java))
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

        binding.btnKelolaHarga.setOnClickListener {
            startActivity(Intent(requireContext(), HargaActivity::class.java))
        }

        binding.sliderPack.addOnChangeListener { _, value, _ ->
            tampilSimulasi()
        }
    }

    override fun onResume() {
        super.onResume()
        binding.tvHargaBerlaku.text = "${rupiah(HargaStore.tbs(requireContext()))} /kg"
        tampilSimulasi()
    }

    private fun tampilSimulasi() {
        val jumlahKuintal = binding.sliderPack.value.toInt()
        binding.tvPackCount.text = getString(R.string.calc_pack, jumlahKuintal)
        binding.tvCalcResult.text = getString(
            R.string.calc_result,
            HargaStore.tbs(requireContext()) * 100 * jumlahKuintal,
            cpoPerKuintal * jumlahKuintal,
            kernelPerKuintal * jumlahKuintal,
            sortasiPerKuintal * jumlahKuintal
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}