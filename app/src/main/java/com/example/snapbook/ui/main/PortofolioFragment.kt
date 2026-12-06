package com.example.snapbook.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.snapbook.adapter.PortofolioAdapter
import com.example.snapbook.R
import com.example.snapbook.databinding.FragmentListBinding
import com.example.snapbook.model.Portofolio
import com.example.snapbook.ui.portofolio.FormPortofolioActivity
import com.example.snapbook.ui.portofolio.PhotoViewActivity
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

// ===== HALAMAN 7 (User) & 13 (Admin): PORTOFOLIO / GALERI (filter kategori + cari) =====
class PortofolioFragment : Fragment() {

    private var _b: FragmentListBinding? = null
    private val b get() = _b!!
    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null
    private lateinit var state: ListState
    private lateinit var adapter: PortofolioAdapter
    private var semua = listOf<Portofolio>()
    private var kategori = "Semua"

    // --- 1. Tampilan ---
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _b = FragmentListBinding.inflate(inflater, container, false)
        return b.root
    }

    // --- 2. Setup grid + chip kategori. klik = lihat foto penuh. ADMIN: FAB tambah + tombol hapus (ubah lewat layar foto) ---
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val admin = Session.isAdmin(requireContext())
        state = ListState(b)
        state.loading()
        b.tvTitle.text = if (admin) getString(R.string.kelola_portofolio) else getString(R.string.galeri_portofolio)
        b.tvTitle.munculPerKataSaatTerlihat()   // judul muncul per kata
        b.tvEmpty.text = getString(R.string.belum_ada_foto)

        adapter = PortofolioAdapter(
            admin,
            onClick = {
                startActivity(Intent(requireContext(), PhotoViewActivity::class.java)
                    .putExtra(Constants.EXTRA_ID, it.id))
            },
            onDelete = { confirmDelete(it) }
        )
        b.recycler.layoutManager = GridLayoutManager(requireContext(), 2)
        b.recycler.adapter = adapter

        b.searchLayout.hint = getString(R.string.cari_judul_foto)
        b.searchLayout.visibleIf(true)
        b.etSearch.doAfterTextChanged { terapkan() }

        b.chipScroll.visibleIf(true)
        ChipHelper.setup(b.chipGroup, listOf("Semua") + Constants.KATEGORI) { kategori = it; terapkan() }

        b.fab.visibleIf(admin)
        b.fab.setOnClickListener {
            startActivity(Intent(requireContext(), FormPortofolioActivity::class.java))
        }
    }

    // --- 3. Data realtime ---
    override fun onStart() {
        super.onStart()
        listener = db.collection(Constants.COL_PORTOFOLIO).addSnapshotListener { snap, err ->
            if (_b == null) return@addSnapshotListener
            if (err != null) {
                state.error(requireContext().pesanError(err)) { listener?.remove(); onStart() }
                return@addSnapshotListener
            }
            semua = snap?.documents?.mapNotNull { d ->
                d.toObject(Portofolio::class.java)?.also { it.id = d.id }
            } ?: emptyList()
            terapkan()
        }
    }

    // --- 4. Terapkan pencarian + filter kategori ---
    private fun terapkan() {
        if (_b == null) return
        val q = b.etSearch.text.toString().trim().lowercase()
        val list = semua.filter {
            (kategori == "Semua" || it.kategori == kategori) &&
                (q.isEmpty() || it.judul.lowercase().contains(q))
        }
        adapter.submit(list)
        state.siap(list.isEmpty())
    }

    // --- 5. Hapus foto (ADMIN) ---
    private fun confirmDelete(p: Portofolio) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.hapus_foto))
            .setMessage(p.judul)
            .setPositiveButton(getString(R.string.hapus)) { _, _ ->
                db.collection(Constants.COL_PORTOFOLIO).document(p.id).delete()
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
