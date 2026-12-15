package com.phantom.app

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var statusText: TextView
    private lateinit var requestButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(10, 10, 12)
        window.navigationBarColor = Color.rgb(10, 10, 12)
        window.decorView.systemUiVisibility = 0
        buildScreen()
        refreshRoleStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized) refreshRoleStatus()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(26), dp(52), dp(26), dp(28))
            setBackgroundColor(Color.rgb(10, 10, 12))
        }

        val title = TextView(this).apply {
            text = "PHANTOM"
            textSize = 32f
            letterSpacing = 0.16f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "GHOST MODE  •  STAY CONNECTED"
            textSize = 11f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(220, 35, 55))
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(48))
        }
        root.addView(subtitle, matchWrap())

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(22))
            setBackgroundColor(Color.rgb(25, 25, 29))
        }
        val label = TextView(this).apply {
            text = "CALL-SCREENING PERMISSION"
            textSize = 12f
            letterSpacing = 0.08f
            setTextColor(Color.LTGRAY)
        }
        panel.addView(label, matchWrap())

        statusText = TextView(this).apply {
            text = "Checking Android permission…"
            textSize = 19f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(18), 0, dp(18))
        }
        panel.addView(statusText, matchWrap())

        requestButton = Button(this).apply {
            text = "GRANT CALL-SCREENING ROLE"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(165, 20, 40))
            setOnClickListener { requestScreeningRole() }
        }
        panel.addView(requestButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(54)
        ))
        root.addView(panel, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        val note = TextView(this).apply {
            text = "Milestone 1 only: this screen requests Android's call-screening role. It does not block calls yet. VoIP calls are outside this API, and some carrier/VoLTE call paths may bypass screening."
            textSize = 13f
            setTextColor(Color.rgb(165, 165, 172))
            setPadding(dp(2), dp(24), dp(2), 0)
        }
        root.addView(note, matchWrap())
        setContentView(root)
    }

    private fun requestScreeningRole() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            statusText.text = "Android 10 or newer is required."
            return
        }
        val manager = getSystemService(RoleManager::class.java)
        if (!manager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            statusText.text = "Android call-screening role is unavailable on this device."
            return
        }
        if (manager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
            refreshRoleStatus()
            return
        }
        @Suppress("DEPRECATION")
        startActivityForResult(
            manager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING),
            REQUEST_CALL_SCREENING_ROLE
        )
    }

    private fun refreshRoleStatus() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            statusText.text = "UNAVAILABLE — ANDROID 10+ REQUIRED"
            requestButton.isEnabled = false
            return
        }
        val manager = getSystemService(RoleManager::class.java)
        val held = manager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        statusText.text = if (held) "ROLE GRANTED" else "ROLE NOT GRANTED"
        requestButton.text = if (held) "CALL-SCREENING ROLE GRANTED" else "GRANT CALL-SCREENING ROLE"
        requestButton.isEnabled = !held && manager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)
    }

    @Deprecated("Deprecated by Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CALL_SCREENING_ROLE) refreshRoleStatus()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )

    companion object {
        private const val REQUEST_CALL_SCREENING_ROLE = 1001
    }
}
