package com.example.adn_chitato

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.adn_chitato.databinding.ActivityCuacaBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CuacaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCuacaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCuacaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.header.pasang("Cuaca Kebun") { finish() }
        muatData()
    }

    private fun muatData() {
        CuacaApi.service.prakiraan().enqueue(object : Callback<CuacaResponse> {
            override fun onResponse(call: Call<CuacaResponse>, response: Response<CuacaResponse>) {
                val harian = response.body()?.daily
                if (harian == null) {
                    binding.tvStatus.text = "Gagal memuat data (${response.code()})"
                    return
                }
                binding.tvStatus.text = "Prakiraan 7 hari"
                val baris = harian.time.indices.map {
                    "${harian.time[it]}\nSuhu maks ${harian.temperature_2m_max[it]} °C, hujan ${harian.precipitation_sum[it]} mm"
                }
                binding.lvCuaca.adapter =
                    ArrayAdapter(this@CuacaActivity, android.R.layout.simple_list_item_1, baris)
            }

            override fun onFailure(call: Call<CuacaResponse>, t: Throwable) {
                binding.tvStatus.text = "Tidak ada koneksi: ${t.message}"
            }
        })
    }
}
