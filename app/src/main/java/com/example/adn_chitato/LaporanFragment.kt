package com.example.adn_chitato

import android.widget.ArrayAdapter
import android.widget.SimpleAdapter
import com.example.adn_chitato.databinding.LaporanAtasBinding
import com.google.android.material.tabs.TabLayout
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.adn_chitato.databinding.FragmentLaporanBinding

class LaporanFragment : Fragment() {

    private var _binding: FragmentLaporanBinding? = null
    private val binding get() = _binding!!
    private var _atas: LaporanAtasBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLaporanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.header.pasang("Laporan") { keDashboard() }

        val atas = LaporanAtasBinding.inflate(layoutInflater, binding.lvRincian, false)
        _atas = atas
        binding.lvRincian.addHeaderView(atas.root, null, false)
        binding.lvRincian.adapter = ArrayAdapter<String>(requireContext(), android.R.layout.simple_list_item_1)
        atas.tabPeriode.getTabAt(1)?.select()
        atas.tabPeriode.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = muatData()
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
        muatData()
    }

    private fun muatData() {
        val atas = _atas ?: return
        val periode = listOf("hari ini", "bulan ini", "tahun ini")[atas.tabPeriode.selectedTabPosition]
        atas.tvFilter.text = "● Menampilkan: $periode"
        ambilData("timbangan") { list ->
            val b = _binding ?: return@ambilData
            if (list == null) return@ambilData
            val data = list.filter { masukPeriode(it) }
            atas.tvBeli.text = rupiah(data.sumOf { it.optDouble("total_bayar", 0.0) })
            val berat = data.sumOf { it.optDouble("berat_netto", 0.0) }
            atas.tvBerat.text = "${data.size} transaksi • $berat Kg"
            val rincian = data.map {
                mapOf(
                    "nama" to it.optString("nama_petani"),
                    "tanggal" to it.optString("created_at").take(10),
                    "nominal" to rupiah(it.optDouble("total_bayar"))
                )
            }
            b.lvRincian.adapter = SimpleAdapter(
                requireContext(), rincian, R.layout.item_rincian,
                arrayOf("nama", "tanggal", "nominal"),
                intArrayOf(R.id.tvRinciNama, R.id.tvRinciTanggal, R.id.tvRinciNominal)
            )
        }
        ambilData("kasbon") { list ->
            val b = _binding ?: return@ambilData
            if (list == null) return@ambilData
            val (lunas, aktif) = list.filter { masukPeriode(it) }.partition { it.optString("status").equals("Lunas", true) }
            atas.tvAktif.text = rupiah(aktif.sumOf { it.optDouble("nominal", 0.0) })
            atas.tvLunas.text = "Sudah lunas: " + rupiah(lunas.sumOf { it.optDouble("nominal", 0.0) })
        }
    }

    // created_at dari Supabase memakai UTC, ubah dulu ke waktu HP
    private fun masukPeriode(o: JSONObject): Boolean {
        val pola = when (_atas?.tabPeriode?.selectedTabPosition) {
            0 -> "yyyyMMdd"
            1 -> "yyyyMM"
            2 -> "yyyy"
            else -> return true
        }
        val baca = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        baca.timeZone = TimeZone.getTimeZone("UTC")
        val waktu = runCatching { baca.parse(o.optString("created_at").take(19)) }.getOrNull()
            ?: return false
        val format = SimpleDateFormat(pola, Locale.US)
        return format.format(waktu) == format.format(Date())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        _atas = null
    }
}
