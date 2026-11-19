package com.example.adn_chitato

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.adn_chitato.databinding.FragmentKasbonBinding
import java.text.NumberFormat
import java.util.Locale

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

        val rupiah = NumberFormat.getInstance(Locale("in", "ID"))

        val dataKasbon = mutableListOf(
            mapOf(
                "nama" to "Pak Budi Santoso • Belum Lunas",
                "nominal" to "Rp 5.000.000",
                "ket" to "Keperluan: Pembelian Pupuk NPK & Perawatan Kebun"
            ),
            mapOf(
                "nama" to "Pak Hendra Wijaya • Belum Lunas",
                "nominal" to "Rp 3.052.000",
                "ket" to "Keperluan: Upah Panen & Angkut TBS"
            )
        )

        val simpleAdapter = SimpleAdapter(
            requireContext(),
            dataKasbon,
            R.layout.item_kasbon,
            arrayOf("nama", "nominal", "ket"),
            intArrayOf(R.id.tvKasbonNama, R.id.tvKasbonNominal, R.id.tvKasbonKet)
        )

        binding.lvKasbon.adapter = simpleAdapter

        binding.btnAjukanKasbon.setOnClickListener {
            val layoutDialog = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 24, 48, 12)
            }

            val inputNama = EditText(requireContext()).apply { hint = "Nama Petani" }
            val inputNominal = EditText(requireContext()).apply {
                hint = "Nominal Pinjaman (Rp)"
                inputType = InputType.TYPE_CLASS_NUMBER
            }
            val inputKet = EditText(requireContext()).apply { hint = "Keterangan (Pupuk / Panen)" }

            layoutDialog.addView(inputNama)
            layoutDialog.addView(inputNominal)
            layoutDialog.addView(inputKet)

            AlertDialog.Builder(requireContext())
                .setTitle("Form Pengajuan Kasbon Baru")
                .setView(layoutDialog)
                .setPositiveButton("Simpan Pengajuan") { _, _ ->
                    val nama = inputNama.text.toString().trim().ifEmpty { "Petani Baru" }
                    val nominal = inputNominal.text.toString().toIntOrNull() ?: 500000
                    val ket = inputKet.text.toString().trim().ifEmpty { "Keperluan Kebun Sawit" }

                    dataKasbon.add(
                        0,
                        mapOf(
                            "nama" to "$nama • Belum Lunas",
                            "nominal" to "Rp ${rupiah.format(nominal)}",
                            "ket" to "Keperluan: $ket"
                        )
                    )
                    simpleAdapter.notifyDataSetChanged()
                    Toast.makeText(requireContext(), "Pengajuan kasbon $nama ditambahkan!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}