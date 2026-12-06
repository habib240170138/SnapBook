package com.example.snapbook.adapter

import com.example.snapbook.R
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.snapbook.databinding.ItemBookingBinding
import com.example.snapbook.model.Booking
import com.example.snapbook.util.Utils
import com.example.snapbook.util.masukBertahap
import com.example.snapbook.util.efekTekan

// ===== ADAPTER: DAFTAR BOOKING (Admin: nama pelanggan, User: lokasi) =====
class BookingAdapter(
    private val isAdmin: Boolean,
    private val onClick: (Booking) -> Unit
) : RecyclerView.Adapter<BookingAdapter.VH>() {

    private var terakhirAnimasi = -1   // kartu hanya animasi masuk sekali (tidak berkedip saat data realtime berubah)

    private val items = mutableListOf<Booking>()

    fun submit(list: List<Booking>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemBookingBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemBookingBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        // --- Animasi: kartu masuk bertahap + efek tekan ---
        if (position > terakhirAnimasi) { holder.itemView.masukBertahap(position); terakhirAnimasi = position }
        holder.itemView.efekTekan()
        val bk = items[position]
        with(holder.b) {
            tvPaket.text = bk.jenisPaket
            tvInfo.text = if (isAdmin) root.context.getString(R.string.pelanggan_format, bk.namaPelanggan) else root.context.getString(R.string.lokasi_format, bk.lokasi)
            tvTotal.text = if (bk.totalHarga > 0) root.context.getString(R.string.total_format, Utils.rupiah(bk.totalHarga)) else ""
            tvTanggal.text = "${Utils.tanggal(bk.tanggalBooking)}  ·  ${bk.jam}"
            tvStatus.text = bk.status
            tvStatus.setTextColor(Utils.statusColor(bk.status))
            root.setOnClickListener { onClick(bk) }
        }
    }
}
