package com.phantom.app

import android.app.Activity
import android.app.role.RoleManager
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.telephony.SubscriptionManager
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var simSummary: TextView
    private lateinit var status: TextView
    private lateinit var blockButton: Button
    private lateinit var updateButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 12, 15)
        window.navigationBarColor = Color.rgb(12, 12, 15)
        buildScreen()
        refreshSims()
        refreshBlockingState()
        if (checkSelfPermission(android.Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.READ_PHONE_STATE), 40)
        }
        checkUpdate(silent = true)
    }

    override fun onResume() {
        super.onResume()
        if (::blockButton.isInitialized) refreshBlockingState()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(Color.rgb(12, 12, 15))
        }
        fun makeText(value: String, size: Float, color: Int, bold: Boolean = false) =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, 8, 0, 8)
            }

        root.addView(makeText("PHANTOM", 28f, Color.WHITE, true))
        root.addView(makeText("STAY CONNECTED. STAY UNREACHABLE.", 11f, Color.rgb(235, 45, 65), true))
        root.addView(makeText("DUAL-SIM CONTROL CENTER", 12f, Color.LTGRAY, true).apply { setPadding(0, 30, 0, 12) })
        simSummary = makeText("Checking SIM subscriptions…", 15f, Color.WHITE)
        root.addView(simSummary)
        root.addView(makeText("GHOST MODE", 12f, Color.rgb(235, 45, 65), true).apply { setPadding(0, 26, 0, 4) })
        root.addView(makeText("When enabled, Android's call-screening service rejects incoming calls presented to it on either SIM. Mobile data is not disabled.", 14f, Color.LTGRAY))
        blockButton = Button(this).apply {
            text = "ENABLE GHOST MODE"
            setOnClickListener { toggleGhostMode() }
        }
        root.addView(blockButton)
        status = makeText("CALL BLOCKING STATUS • CHECKING", 12f, Color.LTGRAY, true).apply { setPadding(0, 16, 0, 12) }
        root.addView(status)
        root.addView(Button(this).apply {
            text = "REFRESH SIM STATUS"
            setOnClickListener { refreshSims() }
        })
        updateButton = Button(this).apply {
            text = "CHECK FOR UPDATES"
            setOnClickListener { checkUpdate(silent = false) }
        }
        root.addView(updateButton)
        root.addView(makeText("PHANTOM 0.1.1  •  ANDROID", 11f, Color.GRAY).apply {
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 0)
        })
        setContentView(root)
    }

    private fun toggleGhostMode() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            status.text = "CALL BLOCKING REQUIRES ANDROID 10 OR NEWER"
            return
        }
        if (checkSelfPermission(android.Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.READ_CONTACTS), 41)
            return
        }
        continueGhostModeSetup()
    }

    private fun continueGhostModeSetup() {
        val roleManager = getSystemService(RoleManager::class.java)
        if (roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
            val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
            val enabled = !prefs.getBoolean("ghost_mode_enabled", false)
            prefs.edit().putBoolean("ghost_mode_enabled", enabled).apply()
            refreshBlockingState()
            return
        }
        if (roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            startActivityForResult(roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING), 70)
        } else {
            status.text = "CALL SCREENING ROLE IS NOT AVAILABLE ON THIS DEVICE"
        }
    }

    private fun refreshBlockingState() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val held = getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
            val enabled = held && getSharedPreferences("phantom_settings", MODE_PRIVATE).getBoolean("ghost_mode_enabled", false)
            blockButton.text = when { !held -> "ENABLE GHOST MODE"; enabled -> "TURN GHOST MODE OFF"; else -> "TURN GHOST MODE ON" }
            status.text = when { !held -> "CALL BLOCKING STATUS • NOT AUTHORIZED"; enabled -> "GHOST MODE • ACTIVE"; else -> "GHOST MODE • OFF" }
        } else {
            blockButton.text = "GHOST MODE UNAVAILABLE"
            blockButton.isEnabled = false
            status.text = "CALL BLOCKING REQUIRES ANDROID 10 OR NEWER"
        }
    }

    private fun refreshSims() {
        if (checkSelfPermission(android.Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            simSummary.text = "Phone permission required to identify SIM subscriptions."
            return
        }
        try {
            val manager = getSystemService(TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
            val subs = manager.activeSubscriptionInfoList.orEmpty()
            simSummary.text = if (subs.isEmpty()) "No active SIM subscriptions detected."
            else subs.sortedBy { it.simSlotIndex }.joinToString("\n\n") { info ->
                "SIM " + (info.simSlotIndex + 1) + "\n" + (info.carrierName ?: "Unknown operator") +
                    "\nSubscription ID: " + info.subscriptionId
            }
        } catch (e: Exception) {
            simSummary.text = "Unable to read SIM information: " + (e.message ?: "unknown error")
        }
    }

    private fun checkUpdate(silent: Boolean) {
        updateButton.isEnabled = false
        updateButton.text = "CHECKING…"
        UpdateManager.check(this) { result ->
            runOnUiThread {
                updateButton.isEnabled = true
                updateButton.text = "CHECK FOR UPDATES"
                when (result) {
                    is UpdateManager.Result.Available -> UpdateManager.prompt(this, result.release)
                    is UpdateManager.Result.Current -> if (!silent) status.text = "APP IS UP TO DATE"
                    is UpdateManager.Result.Failed -> if (!silent) status.text = "UPDATE CHECK FAILED • " + result.reason
                }
            }
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 70 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val granted = getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
            if (granted) getSharedPreferences("phantom_settings", MODE_PRIVATE).edit().putBoolean("ghost_mode_enabled", true).apply()
            refreshBlockingState()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 40) refreshSims()
        if (requestCode == 41) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                continueGhostModeSetup()
            } else {
                status.text = "CONTACTS ACCESS REQUIRED TO SCREEN SAVED NUMBERS. ENABLE IT IN APP SETTINGS."
            }
        }
    }
}