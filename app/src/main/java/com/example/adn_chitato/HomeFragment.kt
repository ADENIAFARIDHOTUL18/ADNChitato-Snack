package com.example.adn_chitato

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.adn_chitato.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session = SessionManager(requireContext())

        binding.header.tvJudul.text = "Halo, ${session.getNama()}"
        binding.header.btnBack.visibility = View.GONE

        // Timbangan TBS -> CRUD tabel timbangan (Supabase)
        binding.gridTimbangan.setOnClickListener {
            startActivity(Intent(requireContext(), TimbanganCrudActivity::class.java))
        }

        binding.gridMutu.setOnClickListener {
            startActivity(Intent(requireContext(), SnackDetailActivity::class.java))
        }

        // Kasbon Petani -> CRUD tabel kasbon (Supabase)
        binding.gridKasbon.setOnClickListener {
            startActivity(Intent(requireContext(), KasbonCrudActivity::class.java))
        }

        binding.gridProfile.setOnClickListener {
            startActivity(Intent(requireContext(), ProfileDeveloperActivity::class.java))
        }

        binding.btnKameraQr.setOnClickListener {
            startActivity(Intent(requireContext(), KameraQrActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            session.logout()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        ambilData("timbangan") { list ->
            val b = _binding ?: return@ambilData
            if (list == null) return@ambilData
            b.tvTotalTbsMasuk.text = "${list.sumOf { it.optDouble("berat_netto", 0.0) }} Kg"
            b.tvTotalRupiahTbs.text = rupiah(list.sumOf { it.optDouble("total_bayar", 0.0) })
        }
        ambilData("kasbon") { list ->
            val b = _binding ?: return@ambilData
            if (list == null) return@ambilData
            val aktif = list.filterNot { it.optString("status").equals("Lunas", true) }
            b.tvTotalKasbon.text = rupiah(aktif.sumOf { it.optDouble("nominal", 0.0) })
            b.tvJumlahPetaniKasbon.text = "${aktif.map { it.optString("nama_petani") }.distinct().size} Petani Aktif"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}