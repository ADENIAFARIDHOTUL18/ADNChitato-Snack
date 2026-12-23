package com.example.adn_chitato

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.adn_chitato.databinding.FragmentLaporanBinding

class LaporanFragment : Fragment() {

    private var _binding: FragmentLaporanBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLaporanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.header.pasang("Laporan") { keDashboard() }

        ambilData("timbangan") { list ->
            val b = _binding ?: return@ambilData
            if (list == null) return@ambilData
            b.tvBeli.text = rupiah(list.sumOf { it.optDouble("total_bayar", 0.0) })
            val berat = list.sumOf { it.optDouble("berat_netto", 0.0) }
            b.tvBerat.text = "${list.size} transaksi • $berat Kg"
        }
        ambilData("kasbon") { list ->
            val b = _binding ?: return@ambilData
            if (list == null) return@ambilData
            val (lunas, aktif) = list.partition { it.optString("status").equals("Lunas", true) }
            b.tvAktif.text = rupiah(aktif.sumOf { it.optDouble("nominal", 0.0) })
            b.tvLunas.text = rupiah(lunas.sumOf { it.optDouble("nominal", 0.0) })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
