package com.example.snapbook.adapter

import com.example.snapbook.R
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.snapbook.databinding.ItemUlasanBinding
import com.example.snapbook.model.Ulasan
import com.example.snapbook.util.Utils
import com.example.snapbook.util.masukBertahap
import com.example.snapbook.util.efekTekan

// ===== ADAPTER: ULASAN PELANGGAN =====
class UlasanAdapter : RecyclerView.Adapter<UlasanAdapter.VH>() {

    private var terakhirAnimasi = -1   // kartu hanya animasi masuk sekali

    private val items = mutableListOf<Ulasan>()

    fun submit(list: List<Ulasan>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemUlasanBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemUlasanBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        // --- Animasi: kartu masuk bertahap + efek tekan ---
        if (position > terakhirAnimasi) { holder.itemView.masukBertahap(position); terakhirAnimasi = position }
        holder.itemView.efekTekan()
        val u = items[position]
        with(holder.b) {
            tvNama.text = u.nama
            tvBintang.text = Utils.bintang(u.rating.toInt())
            tvPaket.text = u.paket
            tvKomentar.text = if (u.komentar.isBlank()) root.context.getString(R.string.tanpa_komentar) else "“${u.komentar}”"
        }
    }
}
