package com.example.snapbook.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snapbook.adapter.PaketAdapter
import com.example.snapbook.R
import com.example.snapbook.databinding.FragmentListBinding
import com.example.snapbook.model.Paket
import com.example.snapbook.ui.paket.DetailPaketActivity
import com.example.snapbook.ui.paket.FormPaketActivity
import com.example.snapbook.util.ChipHelper
import com.example.snapbook.util.Constants
import com.example.snapbook.util.ListState
import com.example.snapbook.util.Session
import com.example.snapbook.util.pesanError
import com.example.snapbook.util.munculPerKataSaatTerlihat
import com.example.snapbook.util.toast
import com.example.snapbook.util.toastError
import com.example.snapbook.util.visibleIf
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

// ===== HALAMAN 5 (User) & 12 (Admin): PAKET FOTOGRAFI (cari + filter) =====
class PaketFragment : Fragment() {

    private var _b: FragmentListBinding? = null
    private val b get() = _b!!
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null
    private lateinit var state: ListState
    private lateinit var adapter: PaketAdapter
    private var semua = listOf<Paket>()
    private var filter = "Semua"

    // --- 1. Tampilan ---
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _b = FragmentListBinding.inflate(inflater, container, false)
        return b.root
    }

    // --- 2. Setup list, pencarian, chip filter. ADMIN: FAB tambah + edit/hapus ---
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val admin = Session.isAdmin(requireContext())
        state = ListState(b)
        state.loading()
        b.tvTitle.text = if (admin) getString(R.string.kelola_paket) else getString(R.string.paket_fotografi)
        b.tvTitle.munculPerKataSaatTerlihat()   // judul muncul per kata
        b.tvEmpty.text = getString(R.string.paket_tidak_ditemukan)

        adapter = PaketAdapter(
            admin,
            onClick = {
                startActivity(Intent(requireContext(), DetailPaketActivity::class.java)
                    .putExtra(Constants.EXTRA_ID, it.id))
            },
            onEdit = {
                startActivity(Intent(requireContext(), FormPaketActivity::class.java)
                    .putExtra(Constants.EXTRA_ID, it.id))
            },
            onDelete = { confirmDelete(it) }
        )
        b.recycler.layoutManager = LinearLayoutManager(requireContext())
        b.recycler.adapter = adapter

        b.searchLayout.hint = getString(R.string.cari_paket)
        b.searchLayout.visibleIf(true)
        b.etSearch.doAfterTextChanged { terapkan() }

        b.chipScroll.visibleIf(true)
        ChipHelper.setup(b.chipGroup, listOf("Semua", "Populer", "Termurah")) { filter = it; terapkan() }

        b.fab.visibleIf(admin)
        b.fab.setOnClickListener { startActivity(Intent(requireContext(), FormPaketActivity::class.java)) }
    }

    // --- 3. Data realtime dari Firestore ---
    override fun onStart() {
        super.onStart()
        listener = db.collection(Constants.COL_PAKET).addSnapshotListener { snap, err ->
            if (_b == null) return@addSnapshotListener
            if (err != null) {
                state.error(requireContext().pesanError(err)) { listener?.remove(); onStart() }
                return@addSnapshotListener
            }
            semua = snap?.documents?.mapNotNull { d ->
                d.toObject(Paket::class.java)?.also { it.id = d.id }
            } ?: emptyList()
            terapkan()
        }
    }

    // --- 4. Terapkan pencarian + filter ---
    private fun terapkan() {
        if (_b == null) return
        val q = b.etSearch.text.toString().trim().lowercase()
        var list = semua.filter { q.isEmpty() || it.nama.lowercase().contains(q) || it.deskripsi.lowercase().contains(q) }
        list = when (filter) {
            "Populer" -> list.filter { it.populer }
            "Termurah" -> list.sortedBy { it.harga }
            else -> list.sortedByDescending { it.populer }
        }
        adapter.submit(list)
        state.siap(list.isEmpty())
    }

    // --- 5. Hapus paket (ADMIN) ---
    private fun confirmDelete(p: Paket) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.hapus_paket))
            .setMessage(p.nama)
            .setPositiveButton(getString(R.string.hapus)) { _, _ ->
                db.collection(Constants.COL_PAKET).document(p.id).delete()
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
