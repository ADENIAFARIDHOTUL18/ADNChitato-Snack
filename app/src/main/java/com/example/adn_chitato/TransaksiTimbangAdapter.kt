package com.example.adn_chitato

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.adn_chitato.databinding.ItemTransaksiTimbangBinding

class TransaksiTimbangAdapter(
    private val listTransaksi: MutableList<TransaksiTimbang>,
    private val onItemClick: (TransaksiTimbang) -> Unit
) : RecyclerView.Adapter<TransaksiTimbangAdapter.ViewHolder>() {

    inner class ViewHolder(
        private val binding: ItemTransaksiTimbangBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: TransaksiTimbang) {
            binding.tvItemPetani.text = item.namaPetani
            binding.tvItemNetto.text = "Netto: ${item.beratNetto} • ${item.waktu}"
            binding.tvItemTotal.text = item.totalBayar
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransaksiTimbangBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(listTransaksi[position])
    }

    override fun getItemCount(): Int = listTransaksi.size

    fun tambahData(transaksi: TransaksiTimbang) {
        listTransaksi.add(0, transaksi)
        notifyItemInserted(0)
    }
}