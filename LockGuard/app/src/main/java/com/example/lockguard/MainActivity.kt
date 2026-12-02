package com.example.lockguard

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var events: TextView
    private lateinit var dpm: DevicePolicyManager
    private lateinit var admin: ComponentName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        admin = ComponentName(this, LockGuardAdminReceiver::class.java)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
        }
        val title = TextView(this).apply {
            text = "LOCKGUARD"
            textSize = 28f
        }
        status = TextView(this).apply { textSize = 16f; setPadding(0, 18, 0, 18) }
        val enable = Button(this).apply {
            text = "Enable failed-unlock monitoring"
            setOnClickListener {
                if (!dpm.isAdminActive(admin)) {
                    startActivity(Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                        putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
                        putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                            "LockGuard needs Device Admin permission to receive supported failed unlock notifications.")
                    })
                } else {
                    status.text = "Monitoring is enabled."
                }
            }
        }
        val refresh = Button(this).apply {
            text = "Refresh security history"
            setOnClickListener { refreshEvents() }
        }
        val test = Button(this).apply {
            text = "Test siren and voice warning"
            setOnClickListener {
                val i = Intent(this@MainActivity, AlarmService::class.java).setAction(AlarmService.ACTION_START)
                if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
            }
        }
        val stop = Button(this).apply {
            text = "Stop siren"
            setOnClickListener {
                startService(Intent(this@MainActivity, AlarmService::class.java).setAction(AlarmService.ACTION_STOP))
            }
        }
        val heading = TextView(this).apply {
            text = "\nRecent security events"
            textSize = 20f
        }
        events = TextView(this).apply { textSize = 14f; setPadding(0, 12, 0, 12) }
        layout.addView(title); layout.addView(status); layout.addView(enable)
        layout.addView(test); layout.addView(stop); layout.addView(refresh)
        layout.addView(heading); layout.addView(events)
        setContentView(ScrollView(this).apply { addView(layout) })
        refreshEvents()
    }

    override fun onResume() {
        super.onResume()
        status.text = if (::dpm.isInitialized && dpm.isAdminActive(admin))
            "Protection permission: ENABLED" else "Protection permission: NOT ENABLED"
        if (::events.isInitialized) refreshEvents()
    }

    private fun refreshEvents() {
        events.text = SecurityLog.read(this)
    }
}
