package com.example.adn_chitato

import com.example.adn_chitato.databinding.KasbonAtasBinding
import com.example.adn_chitato.databinding.ItemKasbonBinding
import android.text.InputType
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.tabs.TabLayout
import org.json.JSONObject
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
    private var _atas: KasbonAtasBinding? = null
    private var semua = listOf<JSONObject>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKasbonBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.header.pasang("Kasbon Petani") { keDashboard() }

        val atas = KasbonAtasBinding.inflate(layoutInflater, binding.lvKasbon, false)
        _atas = atas
        binding.lvKasbon.addHeaderView(atas.root, null, false)
        tampilkan()

        atas.btnAjukanKasbon.setOnClickListener { bukaCrud(true) }
        binding.lvKasbon.setOnItemClickListener { _, _, _, _ -> bukaCrud() }
        atas.etCari.doAfterTextChanged { tampilkan() }
        atas.tabStatus.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = tampilkan()
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    override fun onResume() {
        super.onResume()
        muatData()
    }

    private fun muatData() {
        ambilData("kasbon") { list ->
            if (_binding == null) return@ambilData
            if (list == null) {
                pesan("Gagal memuat data, cek koneksi")
                return@ambilData
            }
            semua = list
            tampilkan()
        }
    }

    private fun lunas(o: JSONObject) = o.optString("status").equals("Lunas", true)

    private fun tampilkan() {
        val b = _binding ?: return
        val atas = _atas ?: return
        val aktif = semua.filterNot { lunas(it) }
        atas.tvTotal.text = rupiah(aktif.sumOf { it.optDouble("nominal", 0.0) })
        atas.tvAktif.text = "${aktif.size} transaksi"
        atas.tvLunas.text = "${semua.size - aktif.size} transaksi"

        val cari = atas.etCari.text.toString().trim()
        val tab = atas.tabStatus.selectedTabPosition
        val hasil = semua.filter {
            it.optString("nama_petani").contains(cari, true) &&
                    (tab == 0 || lunas(it) == (tab == 2))
        }
        val data = hasil.map {
            mapOf(
                "tanggal" to it.optString("created_at").take(10),
                "nama" to it.optString("nama_petani"),
                "nominal" to rupiah(it.optDouble("nominal")),
                "ket" to "Ket: ${it.optString("keterangan")}",
                "status" to if (lunas(it)) "Lunas" else "Aktif"
            )
        }
        // SimpleAdapter, ditambah aksi untuk tombol di tiap kartu
        b.lvKasbon.adapter = object : SimpleAdapter(
            requireContext(), data, R.layout.item_kasbon,
            arrayOf("tanggal", "nama", "nominal", "ket", "status"),
            intArrayOf(R.id.tvTanggal, R.id.tvKasbonNama, R.id.tvKasbonNominal, R.id.tvKasbonKet, R.id.tvStatus)
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val v = super.getView(position, convertView, parent)
                val item = ItemKasbonBinding.bind(v)
                val o = hasil[position]
                item.btnBayar.isEnabled = !lunas(o)
                item.btnLunas.isEnabled = !lunas(o)
                item.btnBayar.setOnClickListener { bayar(o) }
                item.btnLunas.setOnClickListener {
                    ubah(o, JSONObject().put("status", "Lunas"))
                }
                item.btnNota.setOnClickListener { bagikanNota(o) }
                return v
            }
        }
    }

    private fun ubah(o: JSONObject, body: JSONObject) {
        SupabaseClient.request("PATCH", "kasbon?id=eq.${o.getLong("id")}", body.toString()) { ok, _ ->
            if (_binding == null) return@request
            if (ok) muatData() else pesan("Gagal menyimpan, cek koneksi")
        }
    }

    private fun bayar(o: JSONObject) {
        val input = EditText(requireContext()).apply {
            hint = "Jumlah dibayar (Rp)"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Bayar kasbon ${o.optString("nama_petani")}")
            .setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                val bayar = input.text.toString().toDoubleOrNull() ?: return@setPositiveButton
                val utang = o.optDouble("nominal")
                if (bayar >= utang) ubah(o, JSONObject().put("status", "Lunas"))
                else ubah(o, JSONObject().put("nominal", utang - bayar))
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun bagikanNota(o: JSONObject) {
        val teks = "Nota Kasbon SIMTOS\nPetani: ${o.optString("nama_petani")}\n" +
                "Nominal: ${rupiah(o.optDouble("nominal"))}\nStatus: ${o.optString("status")}"
        val kirim = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, teks)
        startActivity(Intent.createChooser(kirim, "Bagikan Nota"))
    }

    private fun pesan(teks: String) =
        Toast.makeText(context, teks, Toast.LENGTH_SHORT).show()

    private fun bukaCrud(tambah: Boolean = false) {
        startActivity(Intent(requireContext(), KasbonCrudActivity::class.java).putExtra("tambah", tambah))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        _atas = null
    }
}
