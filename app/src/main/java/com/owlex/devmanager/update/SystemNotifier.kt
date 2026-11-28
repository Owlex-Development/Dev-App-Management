package com.owlex.devmanager.update

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.owlex.devmanager.MainActivity
import com.owlex.devmanager.R

/** Phone (status bar) notifications. Needs the notifications permission on Android 13+. */
object SystemNotifier {
    private const val CHANNEL_UPDATES = "updates"

    private fun allowed(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL_UPDATES) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_UPDATES, context.getString(R.string.sys_channel_updates), NotificationManager.IMPORTANCE_HIGH),
            )
        }
    }

    /** Announces a new release once per version code. */
    fun notifyUpdate(context: Context, versionName: String, versionCode: Int) {
        val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
        if (prefs.getInt("notified_update", 0) >= versionCode || !allowed(context)) return
        ensureChannel(context)
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val n = NotificationCompat.Builder(context, CHANNEL_UPDATES)
            .setSmallIcon(R.drawable.ix_bold_notification)
            .setContentTitle(context.getString(R.string.sys_update_title))
            .setContentText(context.getString(R.string.sys_update_text, versionName))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        context.getSystemService(NotificationManager::class.java).notify(1001, n)
        prefs.edit().putInt("notified_update", versionCode).apply()
    }
}
