package com.example.adn_chitato

import androidx.appcompat.app.AlertDialog
import com.example.adn_chitato.databinding.DialogKasbonBinding
import org.json.JSONObject

class KasbonCrudActivity : BaseCrudActivity() {

    override val tabel = "kasbon"
    override val judul = "Data Kasbon Petani"
    override val labelTambah = "+ Tambah Kasbon"
    override val labelTotal = "Kasbon Aktif"

    override fun ubahKeRow(o: JSONObject): CrudRow {
        val ket = o.optString("keterangan").trim()
        val status = o.optString("status").ifBlank { "Aktif" }
        return CrudRow(
            id = o.getLong("id"),
            judul = o.optString("nama_petani"),
            detail = if (ket.isEmpty()) "Tanpa keterangan" else ket,
            labelNilai = "Nominal kasbon",
            nilai = "Rp ${rupiah.format(o.optDouble("nominal"))}",
            tanggal = tanggal(o),
            badge = status,
            raw = o
        )
    }

    // Total yang ditampilkan = kasbon yang belum lunas (status Aktif)
    override fun hitungTotal(items: List<JSONObject>): Double =
        items.filterNot { it.optString("status").equals("Lunas", ignoreCase = true) }
            .sumOf { it.optDouble("nominal", 0.0) }

    // CREATE dan UPDATE
    override fun tampilForm(item: JSONObject?) {
        val f = DialogKasbonBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this).setView(f.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        f.tvDialogJudul.text = if (item == null) "Tambah Kasbon" else "Edit Kasbon"
        if (item != null) {
            f.etNama.setText(item.optString("nama_petani"))
            f.etNominal.setText(angka(item.optDouble("nominal")))
            f.etKeterangan.setText(item.optString("keterangan"))
            if (item.optString("status").equals("Lunas", ignoreCase = true)) {
                f.chipLunas.isChecked = true
            } else {
                f.chipAktif.isChecked = true
            }
        }

        listOf(f.btn500 to 500000, f.btn1jt to 1000000, f.btn2jt to 2000000).forEach { (tombol, tambah) ->
            tombol.setOnClickListener {
                val sekarang = f.etNominal.text.toString().toDoubleOrNull() ?: 0.0
                f.etNominal.setText(angka(sekarang + tambah))
            }
        }
        f.btnBatal.setOnClickListener { dialog.dismiss() }
        f.btnSimpan.setOnClickListener {
            val nama = f.etNama.text.toString().trim()
            val nominal = f.etNominal.text.toString().toDoubleOrNull()
            if (nama.isEmpty() || nominal == null) {
                toast("Nama dan nominal wajib diisi dengan benar")
                return@setOnClickListener
            }
            val status = if (f.chipLunas.isChecked) "Lunas" else "Aktif"
            val body = JSONObject()
                .put("nama_petani", nama)
                .put("nominal", nominal)
                .put("keterangan", f.etKeterangan.text.toString().trim())
                .put("status", status)
            simpan(item?.getLong("id"), body) { dialog.dismiss() }
        }
        dialog.show()
    }
}
