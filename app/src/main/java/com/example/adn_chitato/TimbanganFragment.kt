package com.example.adn_chitato

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.adn_chitato.databinding.FragmentTimbanganBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TimbanganFragment : Fragment() {

    private var _binding: FragmentTimbanganBinding? = null
    private val binding get() = _binding!!
    private val hargaTbs = 2450

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTimbanganBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rupiah = NumberFormat.getInstance(Locale("in", "ID"))

        val dataAwal = mutableListOf(
            TransaksiTimbang("Pak Anton Santoso", "1.450 Kg", "Rp 3.552.500", "08:40 WIB"),
            TransaksiTimbang("Haji Mahmud", "2.130 Kg", "Rp 5.218.500", "09:15 WIB"),
            TransaksiTimbang("Bu Siti Aminah", "970 Kg", "Rp 2.376.500", "10:05 WIB")
        )

        val timbangAdapter = TransaksiTimbangAdapter(dataAwal) { item ->
            Toast.makeText(
                requireContext(),
                "Struk ${item.namaPetani}: ${item.beratNetto} (${item.totalBayar})",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.rvTransaksiTimbang.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = timbangAdapter
        }

        fun hitungOtomatis() {
            val bruto = binding.etBeratBruto.text.toString().toIntOrNull() ?: 0
            val potongan = (bruto * 0.03).toInt()
            val netto = bruto - potongan
            val totalRp = netto * hargaTbs

            binding.tvPotonganSortasi.text = "Potongan Sampah / Air (3%): $potongan Kg (Netto: $netto Kg)"
            binding.tvEstimasiBayar.text = "Estimasi Uang Diterima: Rp ${rupiah.format(totalRp)}"
        }

        hitungOtomatis()

        binding.etBeratBruto.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = hitungOtomatis()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        fun tambahBerat(tambahan: Int) {
            val sekarang = binding.etBeratBruto.text.toString().toIntOrNull() ?: 0
            binding.etBeratBruto.setText((sekarang + tambahan).toString())
        }

        binding.btnPlus100.setOnClickListener { tambahBerat(100) }
        binding.btnPlus500.setOnClickListener { tambahBerat(500) }
        binding.btnPlus1000.setOnClickListener { tambahBerat(1000) }

        binding.btnSimpanTimbang.setOnClickListener {
            val nama = binding.etNamaPetani.text.toString().trim().ifEmpty { "Petani Umum" }
            val bruto = binding.etBeratBruto.text.toString().toIntOrNull() ?: 0
            if (bruto <= 0) {
                Toast.makeText(requireContext(), "Masukkan berat bruto sawit", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val netto = bruto - (bruto * 0.03).toInt()
            val totalRp = netto * hargaTbs
            val jamSekarang = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) + " WIB"

            timbangAdapter.tambahData(
                TransaksiTimbang(
                    namaPetani = nama,
                    beratNetto = "${rupiah.format(netto)} Kg",
                    totalBayar = "Rp ${rupiah.format(totalRp)}",
                    waktu = jamSekarang
                )
            )
            binding.rvTransaksiTimbang.scrollToPosition(0)
            binding.etNamaPetani.text.clear()
            Toast.makeText(requireContext(), "Transaksi timbangan ditambahkan ke daftar!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}