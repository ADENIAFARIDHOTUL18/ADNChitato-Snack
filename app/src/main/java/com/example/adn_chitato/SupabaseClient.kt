package com.example.adn_chitato

import android.os.Handler
import android.os.Looper
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException

object SupabaseClient {

    private const val BASE_URL = "https://kgtcuvluknzbfadmomqt.supabase.co"
    private const val API_KEY = "sb_publishable_3iux0Qt8q7rsibnOqrcIsA_Un33g3hk"

    private val client = OkHttpClient()
    private val main = Handler(Looper.getMainLooper())
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    fun request(
        method: String,
        path: String,
        body: String? = null,
        onResult: (Boolean, String) -> Unit
    ) {
        val builder = Request.Builder()
            .url("$BASE_URL/rest/v1/$path")
            .addHeader("apikey", API_KEY)
            .addHeader("Content-Type", "application/json")
            .addHeader("Prefer", "return=representation")

        if (API_KEY.startsWith("eyJ")) {
            builder.addHeader("Authorization", "Bearer $API_KEY")
        }

        val requestBody = (body ?: "{}").toRequestBody(jsonType)
        when (method) {
            "GET" -> builder.get()
            "POST" -> builder.post(requestBody)
            "PATCH" -> builder.patch(requestBody)
            "DELETE" -> builder.delete()
        }

        client.newCall(builder.build()).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                main.post { onResult(false, e.message ?: "Tidak dapat terhubung ke server") }
            }

            override fun onResponse(call: Call, response: Response) {
                val text = response.use { it.body?.string().orEmpty() }
                val ok = response.isSuccessful
                main.post { onResult(ok, text) }
            }
        })
    }
}