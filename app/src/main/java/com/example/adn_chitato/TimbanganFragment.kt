package com.example.adn_chitato

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import android.content.Intent
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import org.json.JSONObject
import com.example.adn_chitato.databinding.FragmentTimbanganBinding

class TimbanganFragment : Fragment() {

    private var _binding: FragmentTimbanganBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTimbanganBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.header.pasang("Timbangan TBS") { keDashboard() }
        binding.rvTransaksiTimbang.layoutManager = LinearLayoutManager(requireContext())

        binding.etBeratBruto.doAfterTextChanged { hitungOtomatis() }
        hitungOtomatis()

        binding.btnPlus100.setOnClickListener { tambahBerat(100) }
        binding.btnPlus500.setOnClickListener { tambahBerat(500) }
        binding.btnPlus1000.setOnClickListener { tambahBerat(1000) }
        binding.btnBatal.setOnClickListener {
            binding.etNamaPetani.text.clear()
            binding.etBeratBruto.text.clear()
        }
        binding.btnKelola.setOnClickListener {
            startActivity(Intent(requireContext(), TimbanganCrudActivity::class.java))
        }

        binding.btnSimpanTimbang.setOnClickListener {
            val nama = binding.etNamaPetani.text.toString().trim()
            val netto = hitungNetto()
            if (nama.isEmpty() || netto <= 0) {
                pesan("Isi nama petani dan berat bruto")
                return@setOnClickListener
            }
            val body = JSONObject()
                .put("nama_petani", nama)
                .put("berat_netto", netto)
                .put("harga_per_kg", HargaStore.tbs(requireContext()))
                .put("total_bayar", netto * HargaStore.tbs(requireContext()))
            binding.btnSimpanTimbang.isEnabled = false
            SupabaseClient.request("POST", "timbangan", body.toString()) { ok, _ ->
                val b = _binding ?: return@request
                b.btnSimpanTimbang.isEnabled = true
                if (ok) {
                    b.etNamaPetani.text.clear()
                    pesan("Transaksi tersimpan")
                    muatData()
                } else {
                    pesan("Gagal menyimpan, cek koneksi")
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hitungOtomatis()
        muatData()
    }

    private fun muatData() {
        ambilData("timbangan") { list ->
            val b = _binding ?: return@ambilData
            if (list == null) {
                pesan("Gagal memuat data, cek koneksi")
                return@ambilData
            }
            val data = list.take(5).map {
                TransaksiTimbang(
                    it.optString("nama_petani"),
                    "${it.optDouble("berat_netto")} Kg",
                    rupiah(it.optDouble("total_bayar")),
                    it.optString("created_at").take(10)
                )
            }.toMutableList()
            b.rvTransaksiTimbang.adapter = TransaksiTimbangAdapter(data) { item ->
                pesan("Struk ${item.namaPetani}: ${item.beratNetto} (${item.totalBayar})")
            }
        }
    }

    private fun hitungNetto(): Int {
        val bruto = binding.etBeratBruto.text.toString().toIntOrNull() ?: 0
        return bruto - (bruto * 0.03).toInt()
    }

    private fun hitungOtomatis() {
        val netto = hitungNetto()
        binding.tvHargaHariIni.text = "${rupiah(HargaStore.tbs(requireContext()))} /Kg"
        binding.tvPotonganSortasi.text = "Potongan sortasi 3% • Netto: $netto Kg"
        binding.tvEstimasiBayar.text = "Estimasi bayar: ${rupiah(netto * HargaStore.tbs(requireContext()))}"
    }

    private fun tambahBerat(tambahan: Int) {
        val sekarang = binding.etBeratBruto.text.toString().toIntOrNull() ?: 0
        binding.etBeratBruto.setText((sekarang + tambahan).toString())
    }

    private fun pesan(teks: String) =
        Toast.makeText(context, teks, Toast.LENGTH_SHORT).show()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
