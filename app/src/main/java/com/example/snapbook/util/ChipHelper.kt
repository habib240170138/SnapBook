package com.example.snapbook.util

import android.view.LayoutInflater
import android.view.View
import com.example.snapbook.R
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

// ===== CHIP HELPER: membuat chip filter (Semua / kategori / status) =====
object ChipHelper {

    // --- Chip pilihan tunggal. Chip pertama aktif secara default ---
    fun setup(group: ChipGroup, labels: List<String>, onSelected: (String) -> Unit) {
        group.removeAllViews()
        labels.forEachIndexed { index, label ->
            val chip = LayoutInflater.from(group.context).inflate(R.layout.item_chip, group, false) as Chip
            chip.id = View.generateViewId()
            chip.text = label
            chip.isChecked = index == 0
            chip.setOnCheckedChangeListener { _, checked -> if (checked) onSelected(label) }
            group.addView(chip)
        }
    }
}
