package com.example.lockguard

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

class LockGuardAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(context: Context, intent: Intent) {
        SecurityLog.add(context, "Device Admin enabled")
    }

    override fun onPasswordFailed(context: Context, intent: Intent) {
        // Android calls this only when the OS reports a failed device credential attempt.
        // Some lock methods/OEM builds may not report every attempt.
        SecurityLog.add(context, "Failed device unlock attempt")
        try {
            val service = Intent(context, AlarmService::class.java)
                .setAction(AlarmService.ACTION_START)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(service)
            } else {
                context.startService(service)
            }
        } catch (e: Exception) {
            Log.e("LockGuard", "Could not start alarm service", e)
            SecurityLog.add(context, "Alarm could not start: ${e.javaClass.simpleName}")
        }
    }

    override fun onDisabled(context: Context, intent: Intent) {
        SecurityLog.add(context, "Device Admin disabled")
    }
}
