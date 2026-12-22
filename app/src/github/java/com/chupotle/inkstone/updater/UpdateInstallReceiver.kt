package com.chupotle.inkstone.updater

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build

/**
 * Explicit [BroadcastReceiver] for Android's [PackageInstaller] session commit callback
 * (required for `FLAG_MUTABLE` [android.app.PendingIntent] on Android 14+ / targetSdk 35).
 *
 * Delegates to the active foreground UI listener when present so the confirmation prompt
 * is launched from the foreground [android.app.Activity] and any failure status is surfaced.
 */
class UpdateInstallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(
            PackageInstaller.EXTRA_STATUS,
            PackageInstaller.STATUS_FAILURE,
        )
        val confirmIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_INTENT)
        }

        val listener = activeListener
        if (listener != null) {
            listener(status, confirmIntent)
            return
        }

        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION && confirmIntent != null) {
            confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
            runCatching { context.startActivity(confirmIntent) }
        }
    }

    companion object {
        @Volatile
        internal var activeListener: ((status: Int, confirmIntent: Intent?) -> Unit)? = null
    }
}
