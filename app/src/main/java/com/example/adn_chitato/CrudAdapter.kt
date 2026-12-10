package com.example.adn_chitato

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.adn_chitato.databinding.ItemCrudBinding
import org.json.JSONObject

data class CrudRow(
    val id: Long,
    val judul: String,
    val detail: String,
    val labelNilai: String,
    val nilai: String,
    val tanggal: String,
    val badge: String?,
    val raw: JSONObject
)

class CrudAdapter(
    private val onEdit: (CrudRow) -> Unit,
    private val onHapus: (CrudRow) -> Unit
) : RecyclerView.Adapter<CrudAdapter.VH>() {

    private val data = mutableListOf<CrudRow>()

    class VH(val b: ItemCrudBinding) : RecyclerView.ViewHolder(b.root)

    fun submit(list: List<CrudRow>) {
        data.clear()
        data.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(ItemCrudBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = data[position]
        val b = holder.b
        b.tvAvatar.text = r.judul.trim().take(1).uppercase()
        b.tvJudul.text = r.judul
        b.tvDetail.text = r.detail
        b.tvLabelNilai.text = r.labelNilai
        b.tvNilai.text = r.nilai
        b.tvTanggal.text = r.tanggal

        if (r.badge == null) {
            b.tvBadge.visibility = View.GONE
        } else {
            b.tvBadge.visibility = View.VISIBLE
            b.tvBadge.text = r.badge
            if (r.badge.equals("Lunas", ignoreCase = true)) {
                b.tvBadge.setBackgroundResource(R.drawable.bg_pill_teal)
                b.tvBadge.setTextColor(0xFF0F766E.toInt())
            } else {
                b.tvBadge.setBackgroundResource(R.drawable.bg_pill_gold)
                b.tvBadge.setTextColor(0xFFB45309.toInt())
            }
        }

        b.btnEdit.setOnClickListener { onEdit(r) }
        b.btnHapus.setOnClickListener { onHapus(r) }
    }
}