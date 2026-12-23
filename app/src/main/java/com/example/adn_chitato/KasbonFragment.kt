package com.example.adn_chitato

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import android.content.Intent
import android.widget.SimpleAdapter
import android.widget.Toast
import com.example.adn_chitato.databinding.FragmentKasbonBinding

class KasbonFragment : Fragment() {

    private var _binding: FragmentKasbonBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKasbonBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.header.pasang("Kasbon Petani") { keDashboard() }

        // Tambah, edit, dan hapus dilakukan di halaman CRUD kasbon
        binding.btnAjukanKasbon.setOnClickListener { bukaCrud() }
        binding.lvKasbon.setOnItemClickListener { _, _, _, _ -> bukaCrud() }
    }

    override fun onResume() {
        super.onResume()
        ambilData("kasbon") { list ->
            val b = _binding ?: return@ambilData
            if (list == null) {
                Toast.makeText(context, "Gagal memuat data, cek koneksi", Toast.LENGTH_SHORT).show()
                return@ambilData
            }
            val data = list.map {
                mapOf(
                    "nama" to "${it.optString("nama_petani")} • ${it.optString("status")}",
                    "nominal" to rupiah(it.optDouble("nominal")),
                    "ket" to it.optString("keterangan")
                )
            }
            b.lvKasbon.adapter = SimpleAdapter(
                requireContext(), data, R.layout.item_kasbon,
                arrayOf("nama", "nominal", "ket"),
                intArrayOf(R.id.tvKasbonNama, R.id.tvKasbonNominal, R.id.tvKasbonKet)
            )
        }
    }

    private fun bukaCrud() {
        startActivity(Intent(requireContext(), KasbonCrudActivity::class.java))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
