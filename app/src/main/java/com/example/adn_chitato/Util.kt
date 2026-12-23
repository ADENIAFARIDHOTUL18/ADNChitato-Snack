package com.example.adn_chitato

import androidx.fragment.app.Fragment
import com.example.adn_chitato.databinding.HeaderSimtosBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

const val HARGA_TBS = 2450

fun rupiah(angka: Number): String =
    "Rp " + NumberFormat.getInstance(Locale("in", "ID")).format(angka)

// Ambil semua data sebuah tabel Supabase
fun ambilData(tabel: String, hasil: (List<JSONObject>?) -> Unit) {
    SupabaseClient.request("GET", "$tabel?select=*&order=id.desc") { ok, res ->
        if (!ok) {
            hasil(null)
        } else {
            val arr = JSONArray(res)
            hasil((0 until arr.length()).map { arr.getJSONObject(it) })
        }
    }
}

fun HeaderSimtosBinding.pasang(judul: String, kembali: () -> Unit) {
    tvJudul.text = judul
    btnBack.setOnClickListener { kembali() }
}

fun Fragment.keDashboard() {
    requireActivity().findViewById<BottomNavigationView>(R.id.bottomNav)
        .selectedItemId = R.id.nav_dashboard
}
