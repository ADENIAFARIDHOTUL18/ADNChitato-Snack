package com.example.adn_chitato

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Riwayat harga disimpan di SharedPreferences, yang terbaru ada di urutan atas
object HargaStore {

    private fun prefs(context: Context) =
        context.getSharedPreferences("simtos_harga", Context.MODE_PRIVATE)

    fun riwayat(context: Context): MutableList<JSONObject> {
        val arr = JSONArray(prefs(context).getString("riwayat", "[]"))
        return MutableList(arr.length()) { arr.getJSONObject(it) }
    }

    fun simpan(context: Context, data: List<JSONObject>) {
        prefs(context).edit().putString("riwayat", JSONArray(data).toString()).apply()
    }

    fun tambah(context: Context, jenis: String, harga: Int) {
        val tanggal = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date())
        val baru = JSONObject().put("jenis", jenis).put("harga", harga).put("tanggal", tanggal)
        simpan(context, listOf(baru) + riwayat(context))
    }

    fun harga(context: Context, jenis: String): Int =
        riwayat(context).firstOrNull { it.optString("jenis") == jenis }?.optInt("harga")
            ?: if (jenis == "TBS") 2450 else 2600

    fun tbs(context: Context) = harga(context, "TBS")
}
