package com.example.adn_chitato

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.adn_chitato.databinding.ActivityCrudBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

abstract class BaseCrudActivity : AppCompatActivity() {

    protected lateinit var binding: ActivityCrudBinding

    protected val rupiah: NumberFormat = NumberFormat.getInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 2
    }

    private val adapter = CrudAdapter(
        onEdit = { tampilForm(it.raw) },
        onHapus = { konfirmasiHapus(it) }
    )

    abstract val tabel: String
    abstract val judul: String
    abstract val labelTambah: String
    abstract val labelTotal: String
    abstract fun ubahKeRow(o: JSONObject): CrudRow
    abstract fun hitungTotal(items: List<JSONObject>): Double
    abstract fun tampilForm(item: JSONObject?)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCrudBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.pasang(judul) { finish() }
        binding.btnTambah.text = labelTambah
        binding.tvLabelTotal.text = labelTotal
        binding.rvData.layoutManager = LinearLayoutManager(this)
        binding.rvData.adapter = adapter
        binding.btnTambah.setOnClickListener { tampilForm(null) }

        muatData()
        // dibuka dari tombol "Ajukan": langsung tampilkan form
        if (intent.getBooleanExtra("tambah", false)) tampilForm(null)
    }

    // READ
    protected fun muatData() {
        binding.progress.visibility = View.VISIBLE
        SupabaseClient.request("GET", "$tabel?select=*&order=id.desc") { ok, res ->
            binding.progress.visibility = View.GONE
            if (!ok) {
                toast("Gagal memuat data: $res")
                return@request
            }
            val arr = JSONArray(res)
            val list = (0 until arr.length()).map { arr.getJSONObject(it) }
            adapter.submit(list.map { ubahKeRow(it) })
            binding.tvJumlah.text = list.size.toString()
            binding.tvTotal.text = "Rp " + rupiah.format(hitungTotal(list))
            binding.tvKosong.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    // CREATE (id == null) atau UPDATE (id != null)
    protected fun simpan(id: Long?, body: JSONObject, selesai: () -> Unit) {
        val hasil: (Boolean, String) -> Unit = { ok, res ->
            if (ok) {
                toast(if (id == null) "Data berhasil ditambahkan" else "Data berhasil diubah")
                selesai()
                muatData()
            } else {
                toast("Gagal: $res")
            }
        }
        if (id == null) {
            SupabaseClient.request("POST", tabel, body.toString(), hasil)
        } else {
            SupabaseClient.request("PATCH", "$tabel?id=eq.$id", body.toString(), hasil)
        }
    }

    // DELETE
    private fun konfirmasiHapus(row: CrudRow) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus data?")
            .setMessage("Data ${row.judul} akan dihapus permanen.")
            .setPositiveButton("Hapus") { _, _ ->
                SupabaseClient.request("DELETE", "$tabel?id=eq.${row.id}") { ok, res ->
                    toast(if (ok) "Data berhasil dihapus" else "Gagal: $res")
                    if (ok) muatData()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    protected fun angka(d: Double): String =
        if (d % 1.0 == 0.0) d.toLong().toString() else d.toString()

    protected fun tanggal(o: JSONObject): String {
        val t = o.optString("created_at")
        return if (t.length >= 10) "${t.substring(8, 10)}-${t.substring(5, 7)}-${t.substring(0, 4)}" else ""
    }

    protected fun toast(pesan: String) =
        Toast.makeText(this, pesan, Toast.LENGTH_LONG).show()
}