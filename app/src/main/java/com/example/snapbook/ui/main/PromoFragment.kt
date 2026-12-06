package com.example.snapbook.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snapbook.adapter.PromoAdapter
import com.example.snapbook.R
import com.example.snapbook.databinding.FragmentListBinding
import com.example.snapbook.model.Promo
import com.example.snapbook.ui.promo.FormPromoActivity
import com.example.snapbook.util.Constants
import com.example.snapbook.util.PromoHelper
import com.example.snapbook.util.ListState
import com.example.snapbook.util.Session
import com.example.snapbook.util.pesanError
import com.example.snapbook.util.copyToClipboard
import com.example.snapbook.util.munculPerKataSaatTerlihat
import com.example.snapbook.util.toast
import com.example.snapbook.util.toastError
import com.example.snapbook.util.visibleIf
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

// ===== HALAMAN BARU: PROMO (User: lihat + salin kode. Admin: kelola) =====
class PromoFragment : Fragment() {

    private var _b: FragmentListBinding? = null
    private val b get() = _b!!
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null
    private lateinit var state: ListState
    private lateinit var adapter: PromoAdapter

    // --- 1. Tampilan ---
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _b = FragmentListBinding.inflate(inflater, container, false)
        return b.root
    }

    // --- 2. Setup list. USER: ketuk = salin kode. ADMIN: FAB + edit/hapus ---
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val admin = Session.isAdmin(requireContext())
        state = ListState(b)
        state.loading()
        b.tvTitle.text = if (admin) getString(R.string.kelola_promo) else getString(R.string.promo_spesial)
        b.tvTitle.munculPerKataSaatTerlihat()   // judul muncul per kata
        b.tvEmpty.text = getString(R.string.belum_ada_promo)

        adapter = PromoAdapter(
            admin,
            onClick = {
                if (!admin) {
                    requireContext().copyToClipboard(getString(R.string.kode_promo_label), it.kode)
                    context?.toast(getString(R.string.kode_disalin_tempel_di_form, it.kode))
                }
            },
            onEdit = {
                startActivity(Intent(requireContext(), FormPromoActivity::class.java)
                    .putExtra(Constants.EXTRA_PROMO_KODE, it.kode))
            },
            onDelete = { confirmDelete(it) }
        )
        b.recycler.layoutManager = LinearLayoutManager(requireContext())
        b.recycler.adapter = adapter

        b.fab.visibleIf(admin)
        b.fab.setOnClickListener { startActivity(Intent(requireContext(), FormPromoActivity::class.java)) }
    }

    // --- 3. Data realtime. USER hanya melihat promo yang masih berlaku ---
    override fun onStart() {
        super.onStart()
        val admin = Session.isAdmin(requireContext())
        listener = db.collection(Constants.COL_PROMO).addSnapshotListener { snap, err ->
            if (_b == null) return@addSnapshotListener
            if (err != null) {
                state.error(requireContext().pesanError(err)) { listener?.remove(); onStart() }
                return@addSnapshotListener
            }
            var list = snap?.documents?.mapNotNull { d ->
                d.toObject(Promo::class.java)?.also { it.kode = d.id }
            } ?: emptyList()
            if (!admin) list = list.filter { PromoHelper.isBerlaku(it) }
            adapter.submit(list)
            state.siap(list.isEmpty())
        }
    }

    // --- 4. Hapus promo (ADMIN) ---
    private fun confirmDelete(p: Promo) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.hapus_promo))
            .setMessage("${p.kode} - ${p.judul}")
            .setPositiveButton(getString(R.string.hapus)) { _, _ ->
                db.collection(Constants.COL_PROMO).document(p.kode).delete()
                    .addOnFailureListener { context?.toastError(it) }
            }
            .setNegativeButton(getString(R.string.batal), null)
            .show()
    }

    override fun onStop() {
        listener?.remove()
        super.onStop()
    }

    override fun onDestroyView() {
        _b = null
        super.onDestroyView()
    }
}
