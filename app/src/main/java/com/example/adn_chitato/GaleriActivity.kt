package com.example.adn_chitato

import android.content.ContentUris
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.adn_chitato.databinding.ActivityGaleriBinding

class GaleriActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGaleriBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGaleriBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.header.pasang("Galeri Foto") { finish() }
    }

    override fun onResume() {
        super.onResume()
        val foto = ambilFoto()
        binding.tvKosong.visibility = if (foto.isEmpty()) View.VISIBLE else View.GONE
        binding.gvFoto.adapter = FotoAdapter(foto)
    }

    private fun ambilFoto(): List<Uri> {
        val hasil = mutableListOf<Uri>()
        val sumber = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        contentResolver.query(
            sumber, arrayOf(MediaStore.Images.Media._ID),
            "${MediaStore.Images.Media.DISPLAY_NAME} LIKE ?", arrayOf("IMG_%"),
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )?.use { c ->
            while (c.moveToNext()) hasil.add(ContentUris.withAppendedId(sumber, c.getLong(0)))
        }
        return hasil
    }

    private inner class FotoAdapter(private val data: List<Uri>) : BaseAdapter() {
        override fun getCount() = data.size
        override fun getItem(position: Int) = data[position]
        override fun getItemId(position: Int) = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val img = convertView as? ImageView ?: ImageView(this@GaleriActivity).apply {
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 450)
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            val opsi = BitmapFactory.Options().apply { inSampleSize = 8 }
            val bitmap = runCatching {
                contentResolver.openInputStream(data[position])?.use {
                    BitmapFactory.decodeStream(it, null, opsi)
                }
            }.getOrNull()
            img.setImageBitmap(bitmap)
            return img
        }
    }
}
