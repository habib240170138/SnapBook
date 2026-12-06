package com.example.snapbook.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.snapbook.util.masukBertahap
import com.example.snapbook.util.efekTekan
import com.example.snapbook.databinding.ItemPromoBinding
import com.example.snapbook.model.Promo
import com.example.snapbook.util.PromoHelper

// ===== ADAPTER: DAFTAR PROMO (ketuk = salin kode; Edit/Hapus hanya ADMIN) =====
class PromoAdapter(
    private val isAdmin: Boolean,
    private val onClick: (Promo) -> Unit,
    private val onEdit: (Promo) -> Unit,
    private val onDelete: (Promo) -> Unit
) : RecyclerView.Adapter<PromoAdapter.VH>() {

    private var terakhirAnimasi = -1   // kartu hanya animasi masuk sekali (tidak berkedip saat data realtime berubah)

    private val items = mutableListOf<Promo>()

    fun submit(list: List<Promo>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemPromoBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPromoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        // --- Animasi: kartu masuk bertahap + efek tekan ---
        if (position > terakhirAnimasi) { holder.itemView.masukBertahap(position); terakhirAnimasi = position }
        holder.itemView.efekTekan()
        val p = items[position]
        with(holder.b) {
            tvDiskon.text = PromoHelper.label(root.context, p)
            tvKode.text = p.kode
            tvJudul.text = p.judul
            tvDeskripsi.text = p.deskripsi
            tvDeskripsi.visibility = if (p.deskripsi.isBlank()) View.GONE else View.VISIBLE
            tvBerlaku.text = PromoHelper.keterangan(root.context, p)
            tvSalin.visibility = if (isAdmin) View.GONE else View.VISIBLE
            adminActions.visibility = if (isAdmin) View.VISIBLE else View.GONE
            root.setOnClickListener { onClick(p) }
            btnEdit.setOnClickListener { onEdit(p) }
            btnHapus.setOnClickListener { onDelete(p) }
        }
    }
}
