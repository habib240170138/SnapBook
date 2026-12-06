package com.example.snapbook.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.snapbook.util.masukBertahap
import com.example.snapbook.util.efekTekan
import com.bumptech.glide.Glide
import com.example.snapbook.R
import com.example.snapbook.databinding.ItemPortofolioBinding
import com.example.snapbook.model.Portofolio

// ===== ADAPTER: GALERI PORTOFOLIO (klik = lihat foto penuh; tombol Hapus hanya ADMIN) =====
class PortofolioAdapter(
    private val isAdmin: Boolean,
    private val onClick: (Portofolio) -> Unit,
    private val onDelete: (Portofolio) -> Unit
) : RecyclerView.Adapter<PortofolioAdapter.VH>() {

    private var terakhirAnimasi = -1   // kartu hanya animasi masuk sekali (tidak berkedip saat data realtime berubah)

    private val items = mutableListOf<Portofolio>()

    fun submit(list: List<Portofolio>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemPortofolioBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPortofolioBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        // --- Animasi: kartu masuk bertahap + efek tekan ---
        if (position > terakhirAnimasi) { holder.itemView.masukBertahap(position); terakhirAnimasi = position }
        holder.itemView.efekTekan()
        val p = items[position]
        with(holder.b) {
            tvJudul.text = p.judul
            tvKategori.text = p.kategori
            Glide.with(root).load(p.fotoUrl).placeholder(R.drawable.ic_portofolio).centerCrop().into(imgFoto)

            btnHapus.visibility = if (isAdmin) View.VISIBLE else View.GONE
            btnHapus.setOnClickListener { onDelete(p) }
            root.setOnClickListener { onClick(p) }
        }
    }
}
