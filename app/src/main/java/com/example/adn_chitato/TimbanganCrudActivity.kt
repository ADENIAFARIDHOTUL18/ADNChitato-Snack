package com.example.adn_chitato

import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import com.example.adn_chitato.databinding.DialogTimbanganBinding
import org.json.JSONObject

class TimbanganCrudActivity : BaseCrudActivity() {

    override val tabel = "timbangan"
    override val judul = "Data Timbangan TBS"
    override val labelTambah = "+ Tambah Timbangan"
    override val labelTotal = "Total Bayar"

    override fun ubahKeRow(o: JSONObject) = CrudRow(
        id = o.getLong("id"),
        judul = o.optString("nama_petani"),
        detail = "${angka(o.optDouble("berat_netto"))} kg × Rp ${rupiah.format(o.optDouble("harga_per_kg"))}/kg",
        labelNilai = "Total bayar",
        nilai = "Rp ${rupiah.format(o.optDouble("total_bayar"))}",
        tanggal = tanggal(o),
        badge = null,
        raw = o
    )

    override fun hitungTotal(items: List<JSONObject>): Double =
        items.sumOf { it.optDouble("total_bayar", 0.0) }

    override fun tampilForm(item: JSONObject?) {
        val f = DialogTimbanganBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this).setView(f.root).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        f.tvDialogJudul.text = if (item == null) "Tambah Timbangan" else "Edit Timbangan"
        if (item != null) {
            f.etNama.setText(item.optString("nama_petani"))
            f.etBerat.setText(angka(item.optDouble("berat_netto")))
            f.etHarga.setText(angka(item.optDouble("harga_per_kg")))
        }

        if (item == null) f.etHarga.setText(HargaStore.tbs(this).toString())
        val updatePreview = {
            val berat = f.etBerat.text.toString().toDoubleOrNull() ?: 0.0
            val harga = f.etHarga.text.toString().toDoubleOrNull() ?: 0.0
            f.tvPreview.text = "Total: Rp ${rupiah.format(berat * harga)}"
        }
        f.etBerat.doAfterTextChanged { updatePreview() }
        f.etHarga.doAfterTextChanged { updatePreview() }
        updatePreview()

        f.btnBatal.setOnClickListener { dialog.dismiss() }
        f.btnSimpan.setOnClickListener {
            val nama = f.etNama.text.toString().trim()
            val berat = f.etBerat.text.toString().toDoubleOrNull()
            val harga = f.etHarga.text.toString().toDoubleOrNull()
            if (nama.isEmpty() || berat == null || harga == null) {
                toast("Semua kolom wajib diisi dengan benar")
                return@setOnClickListener
            }
            val body = JSONObject()
                .put("nama_petani", nama)
                .put("berat_netto", berat)
                .put("harga_per_kg", harga)
                .put("total_bayar", berat * harga)
            simpan(item?.getLong("id"), body) { dialog.dismiss() }
        }
        dialog.show()
    }
}