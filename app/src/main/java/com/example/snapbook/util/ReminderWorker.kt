package com.example.snapbook.util

import com.example.snapbook.R
import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

// ===== WORKER: menampilkan pengingat jadwal pemotretan (H-1) =====
class ReminderWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val paket = inputData.getString("paket") ?: "pemotretan"
        NotificationHelper.show(
            applicationContext,
            paket.hashCode(),
            applicationContext.getString(R.string.pengingat_judul),
            applicationContext.getString(R.string.pengingat_isi, paket)
        )
        return Result.success()
    }
}
