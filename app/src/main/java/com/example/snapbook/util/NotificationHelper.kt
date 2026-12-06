package com.example.snapbook.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.snapbook.R
import com.example.snapbook.model.Booking
import com.example.snapbook.ui.auth.SplashActivity
import java.util.concurrent.TimeUnit

// ===== NOTIFICATION HELPER: channel, tampilkan notifikasi, jadwalkan pengingat =====
object NotificationHelper {
    private const val CHANNEL_ID = "snapbook_channel"

    // --- 1. Buat channel (wajib Android 8+) ---
    fun createChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, ctx.getString(R.string.app_name), NotificationManager.IMPORTANCE_DEFAULT)
            ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    // --- 2. Tampilkan notifikasi ---
    @SuppressLint("MissingPermission")
    fun show(ctx: Context, id: Int, title: String, message: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        val pi = PendingIntent.getActivity(
            ctx, id, Intent(ctx, SplashActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notif = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_paket)
            .setContentTitle(title)
            .setContentText(message)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(ctx).notify(id, notif)
    }

    // --- 3. Jadwalkan pengingat 24 jam sebelum tanggal pemotretan ---
    fun scheduleReminder(ctx: Context, booking: Booking) {
        if (booking.tanggalBooking == null) return
        val mulai = Utils.waktuMulai(booking.tanggalBooking, booking.jam)
        val delay = mulai - TimeUnit.DAYS.toMillis(1) - System.currentTimeMillis()
        if (delay <= 0) return
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("paket" to booking.jenisPaket))
            .build()
        WorkManager.getInstance(ctx)
            .enqueueUniqueWork("reminder_${booking.bookingId}", ExistingWorkPolicy.REPLACE, request)
    }
}
