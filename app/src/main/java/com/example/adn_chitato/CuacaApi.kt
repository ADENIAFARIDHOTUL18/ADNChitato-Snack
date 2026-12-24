package com.example.adn_chitato

import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class CuacaResponse(val daily: Harian)

data class Harian(
    val time: List<String>,
    val temperature_2m_max: List<Double>,
    val precipitation_sum: List<Double>
)

interface CuacaApi {
    @GET("v1/forecast?latitude=0.53&longitude=101.45&daily=temperature_2m_max,precipitation_sum&timezone=auto")
    fun prakiraan(): Call<CuacaResponse>

    companion object {
        val service: CuacaApi by lazy {
            Retrofit.Builder()
                .baseUrl("https://api.open-meteo.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(CuacaApi::class.java)
        }
    }
}
