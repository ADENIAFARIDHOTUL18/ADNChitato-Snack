package com.example.adn_chitato

import androidx.core.widget.doAfterTextChanged
import com.google.android.material.tabs.TabLayout
import org.json.JSONObject
import com.example.adn_chitato.databinding.DialogHargaBinding
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.adn_chitato.databinding.ActivityHargaBinding
import com.example.adn_chitato.databinding.ItemHargaBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

class HargaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHargaBinding
    private var daftar = mutableListOf<JSONObject>()
    private val adapter = HargaAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHargaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.pasang("Kelola Harga Sawit") { finish() }
        binding.lvHarga.adapter = adapter
        binding.lvHarga.setOnItemClickListener { _, _, position, _ -> tampilDetail(daftar[position]) }
        binding.btnAjukan.setOnClickListener { inputHarga() }
        binding.tabJenis.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = muatData()
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
        muatData()
    }

    private fun muatData() {
        val jenis = if (binding.tabJenis.selectedTabPosition == 1) "Brondolan" else "TBS"
        daftar = HargaStore.riwayat(this).filter { it.optString("jenis") == jenis }.toMutableList()
        binding.tvTbs.text = "${rupiah(HargaStore.tbs(this))} /kg"
        binding.tvBrondol.text = "Brondolan: ${rupiah(HargaStore.harga(this, "Brondolan"))} /kg"
        adapter.notifyDataSetChanged()
    }

    private fun inputHarga() {
        val sheet = BottomSheetDialog(this)
        val f = DialogHargaBinding.inflate(layoutInflater)
        sheet.setContentView(f.root)
        val selisih = {
            val jenis = if (f.rbTbs.isChecked) "TBS" else "Brondolan"
            val lama = HargaStore.harga(this, jenis)
            val beda = (f.etHarga.text.toString().toIntOrNull() ?: lama) - lama
            f.tvSelisih.text = "Harga saat ini: ${rupiah(lama)}/Kg  •  Selisih: ${rupiah(beda)}"
        }
        f.etHarga.doAfterTextChanged { selisih() }
        f.rgJenis.setOnCheckedChangeListener { _, _ -> selisih() }
        selisih()
        f.btnBatal.setOnClickListener { sheet.dismiss() }
        f.btnSimpanHarga.setOnClickListener {
            val harga = f.etHarga.text.toString().toIntOrNull()
            if (harga == null || harga <= 0) {
                f.etHarga.error = "Isi harga yang benar"
                return@setOnClickListener
            }
            HargaStore.tambah(this, if (f.rbTbs.isChecked) "TBS" else "Brondolan", harga)
            sheet.dismiss()
            muatData()
        }
        sheet.show()
    }

    private fun tampilDetail(item: JSONObject) {
        val sheet = BottomSheetDialog(this)
        val teks = TextView(this).apply {
            setPadding(48, 48, 48, 96)
            textSize = 16f
            val harga = item.optInt("harga")
            text = "${item.optString("jenis")}\n${rupiah(harga)} /kg\n100 kg = ${rupiah(harga * 100)}"
        }
        sheet.setContentView(teks)
        sheet.show()
    }

    private fun tampilPopup(tombol: View, item: JSONObject) {
        val popup = PopupMenu(this, tombol)
        popup.menu.add("Ubah harga")
        popup.menu.add("Hapus")
        popup.setOnMenuItemClickListener { menu ->
            if (menu.title == "Hapus") {
                HargaStore.simpan(this, HargaStore.riwayat(this).filterNot { it.toString() == item.toString() })
                muatData()
            } else {
                ubahHarga(item)
            }
            true
        }
        popup.show()
    }

    private fun ubahHarga(item: JSONObject) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(item.optInt("harga").toString())
        }
        AlertDialog.Builder(this)
            .setTitle(item.optString("jenis"))
            .setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                val lama = item.toString()
                item.put("harga", input.text.toString().toIntOrNull() ?: item.optInt("harga"))
                HargaStore.simpan(this, HargaStore.riwayat(this).map { if (it.toString() == lama) item else it })
                muatData()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private inner class HargaAdapter : BaseAdapter() {
        override fun getCount() = daftar.size
        override fun getItem(position: Int) = daftar[position]
        override fun getItemId(position: Int) = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val b = if (convertView == null) ItemHargaBinding.inflate(layoutInflater, parent, false)
            else ItemHargaBinding.bind(convertView)
            val item = daftar[position]
            b.tvKategori.text = item.optString("tanggal")
            b.tvStatus.text = if (position == 0) "✓ Berlaku" else "Riwayat"
            b.tvHarga.text = "${rupiah(item.optInt("harga"))} /kg"
            b.btnOpsi.isFocusable = false
            b.btnOpsi.setOnClickListener { tampilPopup(it, item) }
            return b.root
        }
    }
}
