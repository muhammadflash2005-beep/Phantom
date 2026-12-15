package com.phantom.app

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var statusText: TextView
    private lateinit var statusDetail: TextView
    private lateinit var requestButton: Button
    private lateinit var versionStatus: TextView
    private lateinit var updateButton: Button

    private val background = Color.rgb(15, 17, 21)
    private val surface = Color.rgb(27, 30, 36)
    private val primaryText = Color.rgb(246, 247, 249)
    private val secondaryText = Color.rgb(171, 178, 189)
    private val accent = Color.rgb(190, 55, 72)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        window.decorView.systemUiVisibility = 0
        buildScreen()
        refreshRoleStatus()
        checkLatestVersion()
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized) refreshRoleStatus()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(this@MainActivity.background)
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(30), dp(24), dp(28))
            setBackgroundColor(this@MainActivity.background)
        }

        val brand = TextView(this).apply {
            text = "PHANTOM"
            textSize = 13f
            letterSpacing = 0.18f
            setTextColor(Color.rgb(226, 130, 142))
            setTypeface(null, Typeface.BOLD)
        }
        root.addView(brand, matchWrap())

        val heading = TextView(this).apply {
            text = "Your calls.\nYour choice."
            textSize = 32f
            setLineSpacing(dp(3).toFloat(), 1.0f)
            setTextColor(primaryText)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(20), 0, dp(8))
        }
        root.addView(heading, matchWrap())

        val intro = TextView(this).apply {
            text = "Set up Android call screening to prepare PHANTOM for your call preferences."
            textSize = 15f
            setLineSpacing(dp(4).toFloat(), 1.0f)
            setTextColor(secondaryText)
        }
        root.addView(intro, matchWrap())

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            this.background = rounded(surface, dp(20))
        }
        val cardEyebrow = TextView(this).apply {
            text = "SETUP"
            textSize = 11f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(226, 130, 142))
            setTypeface(null, Typeface.BOLD)
        }
        card.addView(cardEyebrow, matchWrap())

        val cardTitle = TextView(this).apply {
            text = "Android call-screening access"
            textSize = 18f
            setTextColor(primaryText)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(10), 0, dp(6))
        }
        card.addView(cardTitle, matchWrap())

        val cardBody = TextView(this).apply {
            text = "Android manages this permission. PHANTOM needs the call-screening role before it can handle incoming cellular calls. You can review or change the permission in your phone settings."
            textSize = 14f
            setLineSpacing(dp(4).toFloat(), 1.0f)
            setTextColor(secondaryText)
        }
        card.addView(cardBody, matchWrap())

        val statusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(22), 0, dp(14))
        }
        val statusDot = View(this).apply {
            this.background = rounded(Color.rgb(132, 139, 150), dp(20))
        }
        statusRow.addView(statusDot, LinearLayout.LayoutParams(dp(9), dp(9)))
        statusText = TextView(this).apply {
            text = "Checking permission…"
            textSize = 14f
            setTextColor(primaryText)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(10), 0, 0, 0)
        }
        statusRow.addView(statusText, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        card.addView(statusRow, matchWrap())

        statusDetail = TextView(this).apply {
            text = "Permission status will appear here."
            textSize = 13f
            setTextColor(secondaryText)
            setPadding(0, 0, 0, dp(16))
        }
        card.addView(statusDetail, matchWrap())

        requestButton = Button(this).apply {
            text = "Set up call screening"
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.WHITE)
            this.background = rounded(accent, dp(14))
            setPadding(dp(12), 0, dp(12), 0)
            setOnClickListener { requestScreeningRole() }
        }
        card.addView(requestButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(52)
        ))
        root.addView(card, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(28) })

        val infoTitle = TextView(this).apply {
            text = "A quick note"
            textSize = 15f
            setTextColor(primaryText)
            setTypeface(null, Typeface.BOLD)
            setPadding(2, dp(24), 0, dp(7))
        }
        root.addView(infoTitle, matchWrap())

        val infoBody = TextView(this).apply {
            text = "This version is the setup preview. Call blocking is not active yet. PHANTOM will show its actual protection status here as features are added and tested."
            textSize = 13f
            setLineSpacing(dp(4).toFloat(), 1.0f)
            setTextColor(secondaryText)
        }
        root.addView(infoBody, matchWrap())

        val versionCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            this.background = rounded(surface, dp(18))
        }
        val versionTitle = TextView(this).apply {
            text = "APP VERSION"
            textSize = 11f
            letterSpacing = 0.12f
            setTextColor(Color.rgb(226, 130, 142))
            setTypeface(null, Typeface.BOLD)
        }
        versionCard.addView(versionTitle, matchWrap())
        val currentVersion = TextView(this).apply {
            text = "Installed version  " + BuildConfig.VERSION_NAME
            textSize = 15f
            setTextColor(primaryText)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(8), 0, dp(5))
        }
        versionCard.addView(currentVersion, matchWrap())
        versionStatus = TextView(this).apply {
            text = "Latest available version: Checking…"
            textSize = 13f
            setTextColor(secondaryText)
        }
        versionCard.addView(versionStatus, matchWrap())
        updateButton = Button(this).apply {
            text = "Check for updates"
            isAllCaps = false
            textSize = 14f
            setOnClickListener { checkLatestVersion() }
        }
        versionCard.addView(updateButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(48)
        ).apply { topMargin = dp(10) })
        root.addView(versionCard, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(22) })

        val footer = TextView(this).apply {
            text = "You stay in control. Android permission can be changed at any time."
            textSize = 12f
            setTextColor(Color.rgb(125, 133, 145))
            gravity = Gravity.CENTER
            setPadding(0, dp(34), 0, 0)
        }
        root.addView(footer, matchWrap())

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun checkLatestVersion() {
        if (!::versionStatus.isInitialized || !::updateButton.isInitialized) return
        updateButton.isEnabled = false
        versionStatus.text = "Latest available version: Checking…"
        UpdateManager.check(this) { result ->
            runOnUiThread {
                updateButton.isEnabled = true
                when (result) {
                    is UpdateManager.Result.Available -> {
                        versionStatus.text = "Latest available version: " + result.release.version
                        updateButton.text = "Install version " + result.release.version
                        updateButton.setOnClickListener { UpdateManager.prompt(this, result.release) }
                    }
                    UpdateManager.Result.Current -> {
                        versionStatus.text = "Latest available version: " + BuildConfig.VERSION_NAME + " (up to date)"
                        updateButton.text = "Check for updates"
                        updateButton.setOnClickListener { checkLatestVersion() }
                    }
                    is UpdateManager.Result.Failed -> {
                        versionStatus.text = "Update check unavailable. " + result.reason
                        updateButton.text = "Try again"
                        updateButton.setOnClickListener { checkLatestVersion() }
                    }
                }
            }
        }
    }

    private fun requestScreeningRole() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            statusText.text = "Not supported on this Android version"
            statusDetail.text = "PHANTOM requires Android 10 or newer."
            return
        }
        val manager = getSystemService(RoleManager::class.java)
        if (!manager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
            statusText.text = "Not available on this device"
            statusDetail.text = "Your Android version does not offer the call-screening role."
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
            statusText.text = "Not supported"
            statusDetail.text = "Android 10 or newer is required."
            requestButton.isEnabled = false
            return
        }
        val manager = getSystemService(RoleManager::class.java)
        val available = manager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)
        val held = available && manager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        statusText.text = if (held) "Permission granted" else "Permission not set up"
        statusDetail.text = if (held) {
            "Android has assigned the call-screening role to PHANTOM."
        } else {
            "Tap below to open Android's permission screen."
        }
        requestButton.text = if (held) "Call-screening access granted" else "Set up call screening"
        requestButton.isEnabled = !held && available
        requestButton.alpha = if (requestButton.isEnabled) 1f else 0.65f
    }

    @Deprecated("Deprecated by Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CALL_SCREENING_ROLE) refreshRoleStatus()
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )

    companion object {
        private const val REQUEST_CALL_SCREENING_ROLE = 1001
    }
}
