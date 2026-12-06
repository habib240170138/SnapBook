package com.example.snapbook.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snapbook.R
import com.example.snapbook.adapter.PaketAdapter
import com.example.snapbook.adapter.PromoBannerAdapter
import com.example.snapbook.adapter.UlasanAdapter
import com.example.snapbook.databinding.FragmentBerandaBinding
import com.example.snapbook.model.Paket
import com.example.snapbook.model.Promo
import com.example.snapbook.model.Ulasan
import com.example.snapbook.ui.paket.DetailPaketActivity
import com.example.snapbook.util.Constants
import com.example.snapbook.util.PromoHelper
import com.example.snapbook.util.copyToClipboard
import com.example.snapbook.util.StudioHelper
import com.example.snapbook.util.munculPerKata
import com.example.snapbook.util.toast
import com.example.snapbook.util.visibleIf
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

// ===== HALAMAN BARU: BERANDA USER (sapaan, aksi cepat, promo, paket populer, ulasan) =====
class BerandaFragment : Fragment() {

    private var _b: FragmentBerandaBinding? = null
    private val b get() = _b!!
    private val db = FirebaseFirestore.getInstance()
    private val listeners = mutableListOf<ListenerRegistration>()
    private lateinit var promoAdapter: PromoBannerAdapter
    private lateinit var populerAdapter: PaketAdapter
    private val ulasanAdapter = UlasanAdapter()

    // --- 1. Tampilan ---
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _b = FragmentBerandaBinding.inflate(inflater, container, false)
        return b.root
    }

    // --- 2. Setup semua bagian + aksi cepat ---
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val main = activity as? MainActivity

        promoAdapter = PromoBannerAdapter {
            requireContext().copyToClipboard(getString(R.string.kode_promo_label), it.kode)
            context?.toast(getString(R.string.kode_disalin_tempel_di_form, it.kode))
        }
        b.rvPromo.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        b.rvPromo.adapter = promoAdapter

        populerAdapter = PaketAdapter(false,
            onClick = {
                startActivity(Intent(requireContext(), DetailPaketActivity::class.java)
                    .putExtra(Constants.EXTRA_ID, it.id))
            }, onEdit = {}, onDelete = {})
        b.rvPopuler.layoutManager = LinearLayoutManager(requireContext())
        b.rvPopuler.adapter = populerAdapter

        b.rvUlasan.layoutManager = LinearLayoutManager(requireContext())
        b.rvUlasan.adapter = ulasanAdapter

        // Aksi cepat
        b.tileBooking.setOnClickListener { context?.toast(getString(R.string.pilih_paket_dulu_lalu_tekan)); main?.selectTab(R.id.nav_paket) }
        b.tilePaket.setOnClickListener { main?.selectTab(R.id.nav_paket) }
        b.tileGaleri.setOnClickListener { main?.selectTab(R.id.nav_portofolio) }
        b.tileChat.setOnClickListener { hubungi() }
        b.btnHubungi.setOnClickListener { hubungi() }
        b.tvLihatPromo.setOnClickListener { main?.selectTab(R.id.nav_promo) }
        b.tvLihatPaket.setOnClickListener { main?.selectTab(R.id.nav_paket) }
    }

    // --- 3. Chat admin (dinonaktifkan sementara, lihat Constants.CHAT_USER_AKTIF) ---
    private fun hubungi() {
        StudioHelper.chatAdmin(requireContext(), "Halo ${Constants.STUDIO_NAMA}, saya ingin bertanya tentang paket foto.")
    }

    // --- 4. Data realtime: promo, paket populer, ulasan ---
    override fun onStart() {
        super.onStart()
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            db.collection(Constants.COL_USERS).document(uid).get().addOnSuccessListener {
                if (_b != null) { b.tvSapaan.text = getString(R.string.halo_nama, it.getString("nama") ?: getString(R.string.pelanggan)); b.tvSapaan.munculPerKata() }
            }
        }

        listeners += db.collection(Constants.COL_PROMO).addSnapshotListener { snap, _ ->
            if (_b == null) return@addSnapshotListener
            val list = snap?.documents?.mapNotNull { d -> d.toObject(Promo::class.java)?.also { it.kode = d.id } }
                ?.filter { PromoHelper.isBerlaku(it) } ?: emptyList()
            promoAdapter.submit(list)
            b.secPromo.visibleIf(list.isNotEmpty())
            b.rvPromo.visibleIf(list.isNotEmpty())
        }

        listeners += db.collection(Constants.COL_PAKET).addSnapshotListener { snap, _ ->
            if (_b == null) return@addSnapshotListener
            val list = snap?.documents?.mapNotNull { d -> d.toObject(Paket::class.java)?.also { it.id = d.id } }
                ?.filter { it.populer }?.take(3) ?: emptyList()
            populerAdapter.submit(list)
            b.secPopuler.visibleIf(list.isNotEmpty())
            b.rvPopuler.visibleIf(list.isNotEmpty())
        }

        listeners += db.collection(Constants.COL_ULASAN).addSnapshotListener { snap, _ ->
            if (_b == null) return@addSnapshotListener
            val list = snap?.documents?.mapNotNull { d -> d.toObject(Ulasan::class.java)?.also { it.id = d.id } }
                ?.sortedByDescending { it.createdAt?.time ?: 0L }?.take(5) ?: emptyList()
            ulasanAdapter.submit(list)
            b.secUlasan.visibleIf(list.isNotEmpty())
            b.rvUlasan.visibleIf(list.isNotEmpty())
        }
    }

    override fun onStop() {
        listeners.forEach { it.remove() }
        listeners.clear()
        super.onStop()
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}
