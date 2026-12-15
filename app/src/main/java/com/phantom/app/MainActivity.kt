package com.phantom.app

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.SubscriptionManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {
    private lateinit var simSummary: TextView
    private lateinit var status: TextView
    private lateinit var updateButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 12, 15)
        window.navigationBarColor = Color.rgb(12, 12, 15)
        buildScreen()
        refreshSims()
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), 40)
        }
        checkUpdate(silent = true)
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
        root.addView(makeText("GHOST ENGINE", 12f, Color.rgb(235, 45, 65), true).apply { setPadding(0, 26, 0, 4) })
        root.addView(makeText("Carrier call blocking is not implemented yet. PHANTOM will only show a SIM as protected after carrier-side blocking is activated and verified.", 14f, Color.LTGRAY))
        status = makeText("SYSTEM STATUS  •  INITIALIZING", 12f, Color.LTGRAY, true).apply { setPadding(0, 22, 0, 12) }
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
        root.addView(makeText("PHANTOM 0.1.0  •  ANDROID", 11f, Color.GRAY).apply {
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 0)
        })
        setContentView(root)
    }

    private fun refreshSims() {
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            simSummary.text = "Phone permission required to identify SIM subscriptions."
            status.text = "SYSTEM STATUS  •  PERMISSION REQUIRED"
            return
        }
        try {
            val manager = getSystemService(TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
            val subs = manager.activeSubscriptionInfoList.orEmpty()
            simSummary.text = if (subs.isEmpty()) {
                "No active SIM subscriptions detected."
            } else {
                subs.sortedBy { it.simSlotIndex }.joinToString("\n\n") { info ->
                    val slot = info.simSlotIndex + 1
                    "SIM " + slot + "\n" + (info.carrierName ?: "Unknown operator") +
                        "\nSubscription ID: " + info.subscriptionId
                }
            }
            status.text = "SYSTEM STATUS  •  SIM DISCOVERY COMPLETE"
        } catch (e: Exception) {
            simSummary.text = "Unable to read SIM information: " + (e.message ?: "unknown error")
            status.text = "SYSTEM STATUS  •  ACCESS RESTRICTED"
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
                    is UpdateManager.Result.Current -> if (!silent) status.text = "SYSTEM STATUS  •  APP IS UP TO DATE"
                    is UpdateManager.Result.Failed -> if (!silent) status.text = "UPDATE CHECK FAILED  •  " + result.reason
                }
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 40) refreshSims()
    }
}
