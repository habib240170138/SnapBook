package com.example.snapbook.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.snapbook.R
import com.example.snapbook.databinding.ItemPaketBinding
import com.example.snapbook.model.Paket
import com.example.snapbook.util.Utils
import com.example.snapbook.util.masukBertahap
import com.example.snapbook.util.efekTekan

// ===== ADAPTER: DAFTAR PAKET (lencana populer, harga coret, fitur; Edit/Hapus hanya ADMIN) =====
class PaketAdapter(
    private val isAdmin: Boolean,
    private val onClick: (Paket) -> Unit,
    private val onEdit: (Paket) -> Unit,
    private val onDelete: (Paket) -> Unit
) : RecyclerView.Adapter<PaketAdapter.VH>() {

    private var terakhirAnimasi = -1   // kartu hanya animasi masuk sekali (tidak berkedip saat data realtime berubah)

    private val items = mutableListOf<Paket>()

    // --- 1. Ganti isi daftar ---
    fun submit(list: List<Paket>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemPaketBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPaketBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    // --- 2. Isi tiap baris ---
    override fun onBindViewHolder(holder: VH, position: Int) {
        // --- Animasi: kartu masuk bertahap + efek tekan ---
        if (position > terakhirAnimasi) { holder.itemView.masukBertahap(position); terakhirAnimasi = position }
        holder.itemView.efekTekan()
        val p = items[position]
        with(holder.b) {
            tvNama.text = p.nama
            tvHarga.text = Utils.rupiah(p.harga)
            tvDurasi.text = p.durasi
            Glide.with(root).load(p.fotoUrl).placeholder(R.drawable.ic_paket).centerCrop().into(imgFoto)

            // Lencana populer
            tvBadge.visibility = if (p.populer) View.VISIBLE else View.GONE

            // Harga coret (hanya jika harga asli > harga jual)
            val adaCoret = p.hargaAsli > p.harga
            tvHargaAsli.visibility = if (adaCoret) View.VISIBLE else View.GONE
            if (adaCoret) {
                val persen = (p.hargaAsli - p.harga) * 100 / p.hargaAsli
                tvHargaAsli.text = root.context.getString(R.string.harga_hemat, Utils.rupiah(p.hargaAsli), persen)
                tvHargaAsli.paintFlags = tvHargaAsli.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
            }

            // Pratinjau 3 fitur pertama
            val fitur = p.fitur.lines().map { it.trim() }.filter { it.isNotEmpty() }
            tvFitur.visibility = if (fitur.isEmpty()) View.GONE else View.VISIBLE
            tvFitur.text = fitur.take(3).joinToString("\n") { "✓  $it" } +
                if (fitur.size > 3) "\n" + root.context.getString(R.string.fitur_lainnya, fitur.size - 3) else ""

            adminActions.visibility = if (isAdmin) View.VISIBLE else View.GONE
            root.setOnClickListener { onClick(p) }
            btnEdit.setOnClickListener { onEdit(p) }
            btnHapus.setOnClickListener { onDelete(p) }
        }
    }
}
