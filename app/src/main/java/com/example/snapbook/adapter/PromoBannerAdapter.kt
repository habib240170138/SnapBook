package com.example.snapbook.adapter

import com.example.snapbook.R
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.snapbook.databinding.ItemPromoBannerBinding
import com.example.snapbook.model.Promo
import com.example.snapbook.util.PromoHelper

// ===== ADAPTER: BANNER PROMO HORIZONTAL DI BERANDA (ketuk = salin kode) =====
class PromoBannerAdapter(private val onClick: (Promo) -> Unit) :
    RecyclerView.Adapter<PromoBannerAdapter.VH>() {

    private val items = mutableListOf<Promo>()

    fun submit(list: List<Promo>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemPromoBannerBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPromoBannerBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        with(holder.b) {
            tvKode.text = root.context.getString(R.string.kode_format, p.kode)
            tvDiskon.text = PromoHelper.label(root.context, p)
            tvJudul.text = p.judul
            tvBerlaku.text = PromoHelper.keterangan(root.context, p)
            root.setOnClickListener { onClick(p) }
        }
    }
}
