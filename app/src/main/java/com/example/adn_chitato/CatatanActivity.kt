package com.example.adn_chitato

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.adn_chitato.databinding.ActivityCatatanBinding
import kotlin.concurrent.thread

class CatatanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatatanBinding
    private val dao by lazy { CatatanDb.get(this).dao() }
    private var data = listOf<Catatan>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatatanBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.header.pasang("Catatan Lapangan") { finish() }
        binding.btnSimpan.setOnClickListener {
            val isi = binding.etCatatan.text.toString().trim()
            if (isi.isNotEmpty()) {
                binding.etCatatan.text.clear()
                jalankan { dao.tambah(Catatan(isi = isi)) }
            }
        }
        binding.lvCatatan.setOnItemLongClickListener { _, _, position, _ ->
            val item = data[position]
            jalankan { dao.hapus(item) }
            true
        }
        jalankan { }
    }

    // Room tidak boleh diakses di main thread
    private fun jalankan(aksi: () -> Unit) {
        thread {
            aksi()
            val hasil = dao.semua()
            runOnUiThread {
                data = hasil
                binding.lvCatatan.adapter =
                    ArrayAdapter(this, android.R.layout.simple_list_item_1, hasil.map { it.isi })
            }
        }
    }
}
