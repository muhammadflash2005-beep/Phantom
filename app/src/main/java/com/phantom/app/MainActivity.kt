package com.phantom.app

import android.app.Activity
import android.app.AlertDialog
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.role.RoleManager
import android.content.Intent
import android.provider.ContactsContract
import android.net.Uri
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.content.pm.PackageManager
import android.view.Gravity
import android.widget.FrameLayout
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var statusText: TextView
    private lateinit var statusDetail: TextView
    private lateinit var requestButton: Button
    private lateinit var versionStatus: TextView
    private lateinit var updateButton: Button
    private lateinit var updateProgress: ProgressBar
    private lateinit var updateProgressText: TextView
    private lateinit var ghostStatus: TextView
    private lateinit var ghostButton: Button
    private lateinit var destinationText: TextView
    private lateinit var destinationButton: Button
    private lateinit var forwardingSetupButton: Button
    private lateinit var dndSetupButton: Button
    private lateinit var pageHost: FrameLayout
    private lateinit var navigation: LinearLayout
    private var activePage = "Home"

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
        migrateSetupVerification()
        createNotificationChannel()
        refreshRoleStatus()
        refreshGhostModeUi()
        refreshDestinationUi()
        checkLatestVersion()
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized) {
            refreshRoleStatus()
            refreshGhostModeUi()
            refreshDestinationUi()
            refreshSetupUi()
        }
    }

    private fun buildScreen() {
        val shell = FrameLayout(this).apply { setBackgroundColor(background) }
        shell.addView(CircuitBackgroundView(this), FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ))
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(10))
        }
        val header = TextView(this).apply {
            text = "PHANTOM"
            textSize = 14f
            letterSpacing = 0.22f
            setTextColor(Color.rgb(242, 65, 78))
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(4), dp(5), 0, dp(16))
        }
        layout.addView(header, matchWrap())
        pageHost = FrameLayout(this)
        layout.addView(pageHost, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(4))
            background = rounded(Color.rgb(13, 14, 18), dp(18))
        }
        listOf("Home", "Forwarding", "DND", "Updates", "Settings").forEach { page ->
            val item = TextView(this).apply {
                text = page
                textSize = 11f
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(14), dp(3), dp(14))
                setOnClickListener { showPage(page) }
            }
            navigation.addView(item, LinearLayout.LayoutParams(0, dp(48), 1f))
        }
        layout.addView(navigation, matchWrap())
        shell.addView(layout, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ))
        setContentView(shell)
        showPage("Home")
    }

    private fun showPage(page: String) {
        activePage = page
        pageHost.removeAllViews()
        val scroll = ScrollView(this).apply { isFillViewport = true }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(2), dp(2), dp(2), dp(18))
        }
        fun heading(value: String, detail: String? = null) {
            body.addView(TextView(this).apply {
                text = value
                textSize = 26f
                setTextColor(primaryText)
                setTypeface(null, Typeface.BOLD)
                setPadding(dp(2), dp(12), dp(2), dp(5))
            }, matchWrap())
            if (detail != null) body.addView(TextView(this).apply {
                text = detail
                textSize = 13f
                setTextColor(secondaryText)
                setPadding(dp(2), 0, dp(2), dp(16))
            }, matchWrap())
        }
        fun card(): LinearLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(16), dp(17), dp(16))
            background = rounded(Color.argb(226, 17, 19, 24), dp(17))
        }
        fun label(parent: LinearLayout, value: String, size: Float = 14f) {
            parent.addView(TextView(this).apply {
                text = value
                textSize = size
                setTextColor(secondaryText)
                setLineSpacing(dp(3).toFloat(), 1f)
            }, matchWrap())
        }
        fun action(parent: LinearLayout, value: String, click: () -> Unit): Button {
            val b = Button(this).apply {
                text = value
                isAllCaps = false
                textSize = 14f
                setTextColor(Color.WHITE)
                background = rounded(accent, dp(13))
                setOnClickListener { click() }
            }
            parent.addView(b, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(50)
            ).apply { topMargin = dp(10) })
            return b
        }
        when (page) {
            "Home" -> {
                heading("Ghost Mode", "Call handling status and activation.")
                val control = card()
                control.gravity = Gravity.CENTER_HORIZONTAL
                ghostStatus = TextView(this).apply {
                    text = "Checking status…"
                    textSize = 14f
                    gravity = Gravity.CENTER
                    setTextColor(primaryText)
                    setPadding(0, dp(8), 0, dp(18))
                }
                control.addView(ghostStatus, matchWrap())
                ghostButton = Button(this).apply {
                    text = "OFF"
                    textSize = 22f
                    isAllCaps = false
                    setTextColor(Color.WHITE)
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(Color.rgb(184, 12, 32))
                        setStroke(dp(3), Color.rgb(255, 48, 65))
                    }
                    elevation = dp(10).toFloat()
                    setOnClickListener { toggleGhostMode() }
                }
                control.addView(ghostButton, LinearLayout.LayoutParams(dp(224), dp(224)).apply {
                    gravity = Gravity.CENTER
                })
                label(control, "Ghost Mode requires verified call forwarding and Android call-screening access.", 12f)
                body.addView(control, matchWrap())
                val access = card()
                access.addView(TextView(this).apply {
                    text = "CALL-SCREENING ACCESS"
                    textSize = 11f
                    letterSpacing = 0.12f
                    setTextColor(Color.rgb(242, 65, 78))
                    setTypeface(null, Typeface.BOLD)
                }, matchWrap())
                statusText = TextView(this).apply {
                    text = "Checking permission…"
                    textSize = 15f
                    setTextColor(primaryText)
                    setTypeface(null, Typeface.BOLD)
                    setPadding(0, dp(12), 0, dp(5))
                }
                access.addView(statusText, matchWrap())
                statusDetail = TextView(this).apply {
                    text = "Android call-screening role status."
                    textSize = 12f
                    setTextColor(secondaryText)
                }
                access.addView(statusDetail, matchWrap())
                requestButton = action(access, "Set up call screening") { requestScreeningRole() }
                body.addView(access, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
            }
            "Forwarding" -> {
                heading("Call Forwarding", "Configure and verify carrier forwarding for each SIM.")
                val destination = card()
                label(destination, "FORWARDING DESTINATION", 11f)
                destinationText = TextView(this).apply {
                    text = "No contact selected"
                    textSize = 16f
                    setTextColor(primaryText)
                    setPadding(0, dp(8), 0, dp(4))
                }
                destination.addView(destinationText, matchWrap())
                destinationButton = action(destination, "Choose contact") { chooseForwardingContact() }
                body.addView(destination, matchWrap())
                val sims = card()
                label(sims, "SIM 1", 11f)
                sims.addView(createSimActionRow(1), matchWrap())
                label(sims, "SIM 2", 11f)
                sims.addView(createSimActionRow(2), matchWrap())
                label(sims, "Carrier forwarding is controlled by your mobile operator. Confirm each request in the dialler and verify the resulting status.", 12f)
                body.addView(sims, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
                val verify = card()
                forwardingSetupButton = action(verify, "Verify forwarding status") {
                    val number = getSharedPreferences("phantom_settings", MODE_PRIVATE)
                        .getString("forward_destination_number", null)
                    if (number.isNullOrBlank()) chooseForwardingContact()
                    else launchGuidedForwarding(1, "check")
                }
                body.addView(verify, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
            }
            "DND" -> {
                heading("DND & Notifications", "Optional notification suppression.")
                val dnd = card()
                label(dnd, "Do Not Disturb is optional. It does not prevent Ghost Mode from activating.")
                dndSetupButton = action(dnd, "Open DND access settings") { openDndSetup() }
                body.addView(dnd, matchWrap())
                val note = card()
                label(note, "When access is granted, PHANTOM can apply notification suppression while Ghost Mode is active. Android and device-manufacturer behaviour can vary.")
                body.addView(note, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
            }
            "Updates" -> {
                heading("Update Center", "Installed version and application updates.")
                val updates = card()
                updates.addView(TextView(this).apply {
                    text = "Installed version  " + BuildConfig.VERSION_NAME
                    textSize = 17f
                    setTextColor(primaryText)
                    setTypeface(null, Typeface.BOLD)
                }, matchWrap())
                versionStatus = TextView(this).apply {
                    text = "Latest available version: Checking…"
                    textSize = 13f
                    setTextColor(secondaryText)
                    setPadding(0, dp(10), 0, dp(6))
                }
                updates.addView(versionStatus, matchWrap())
                updateProgressText = TextView(this).apply {
                    text = "Preparing update download…"
                    textSize = 12f
                    setTextColor(secondaryText)
                    visibility = View.GONE
                    setPadding(0, dp(10), 0, dp(5))
                }
                updates.addView(updateProgressText, matchWrap())
                updateProgress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                    max = 100
                    visibility = View.GONE
                }
                updates.addView(updateProgress, LinearLayout.LayoutParams(-1, dp(8)))
                updateButton = action(updates, "Check for updates") { checkLatestVersion() }
                body.addView(updates, matchWrap())
            }
            "Settings" -> {
                heading("Settings", "Application permissions and technical information.")
                val settings = card()
                label(settings, "Android call-screening access")
                action(settings, "Review call-screening access") { requestScreeningRole() }
                label(settings, "PHANTOM uses Android's call-screening role to reject cellular calls routed to its service. It cannot block internet-based calls.")
                body.addView(settings, matchWrap())
                val info = card()
                label(info, "Carrier forwarding status is determined by your mobile operator. Mobile-data continuity during calls depends on device, network and VoLTE support.")
                body.addView(info, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) })
            }
        }
        scroll.addView(body)
        pageHost.addView(scroll, FrameLayout.LayoutParams(-1, -1))
        for (i in 0 until navigation.childCount) {
            val item = navigation.getChildAt(i) as TextView
            val selected = item.text.toString() == page
            item.setTextColor(if (selected) Color.rgb(255, 66, 82) else secondaryText)
            item.setTypeface(null, if (selected) Typeface.BOLD else Typeface.NORMAL)
            item.background = if (selected) rounded(Color.rgb(42, 17, 22), dp(12)) else null
        }
        if (page == "Home") {
            refreshRoleStatus()
            refreshGhostModeUi()
        }
        if (page == "Forwarding") refreshDestinationUi()
        if (page == "DND") refreshSetupUi()
        if (page == "Updates") checkLatestVersion()
    }

    private fun createSimActionRow(sim: Int): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, 0)
        }
        fun addAction(label: String, action: String) {
            val button = Button(this).apply {
                text = label
                isAllCaps = false
                setOnClickListener { openForwardingMmi(sim, action) }
            }
            row.addView(button, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(46)
            ).apply { bottomMargin = dp(6) })
        }
        addAction("Set forwarding", "activate")
        val checkButton = Button(this).apply {
            text = "Check status"
            isAllCaps = false
            setOnClickListener { launchGuidedForwarding(sim, "check") }
        }
        row.addView(checkButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(46)
        ).apply { bottomMargin = dp(6) })
        addAction("Cancel forwarding", "cancel")
        return row
    }

    private fun openForwardingMmi(sim: Int, action: String) {
        val destination = getSharedPreferences("phantom_settings", MODE_PRIVATE)
            .getString("forward_destination_number", null)
        if (action == "activate" && destination.isNullOrBlank()) {
            statusDetail.text = "Choose a forwarding contact first."
            return
        }
        if (action == "check") {
            launchGuidedForwarding(sim, "check")
            return
        }
        val dialString = when (action) {
            "activate" -> "*21*" + destination!!.filter { it.isDigit() || it == '+' } + "#"
            else -> "##21#"
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", dialString, null))
        try {
            startActivity(intent)
            statusDetail.text = "Dialer opened for SIM " + sim + ". Select SIM " + sim + " before sending the carrier request. PHANTOM cannot verify the carrier result automatically."
        } catch (error: Exception) {
            statusDetail.text = "Could not open the phone dialer: " + (error.message ?: "unknown error")
        }
    }

    private fun chooseForwardingContact() {
        val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
        @Suppress("DEPRECATION")
        startActivityForResult(intent, REQUEST_PICK_CONTACT)
    }

    private fun refreshDestinationUi() {
        if (!::destinationText.isInitialized) return
        val number = getSharedPreferences("phantom_settings", MODE_PRIVATE)
            .getString("forward_destination_number", null)
        val name = getSharedPreferences("phantom_settings", MODE_PRIVATE)
            .getString("forward_destination_name", null)
        destinationText.text = if (number.isNullOrBlank()) {
            "No contact selected"
        } else {
            (name ?: "Selected contact") + "\\n" + number
        }
    }

    private fun savePickedContact(uri: Uri?) {
        if (uri == null) return
        var name: String? = null
        var number: String? = null
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        try {
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    name = cursor.getString(0)
                    number = cursor.getString(1)
                }
            }
        } catch (error: Exception) {
            statusDetail.text = "Could not read the selected contact: " + (error.message ?: "unknown error")
        }
        if (!number.isNullOrBlank()) {
            getSharedPreferences("phantom_settings", MODE_PRIVATE).edit()
                .putString("forward_destination_name", name)
                .putString("forward_destination_number", number)
                .putBoolean("forwarding_sim1_verified", false)
                .putBoolean("forwarding_sim2_verified", false)
                .putBoolean("forwarding_sim1_enabled_by_phantom", false)
                .putBoolean("forwarding_sim2_enabled_by_phantom", false)
                .putBoolean("forwarding_sim2_skipped", false)
                .apply()
            refreshDestinationUi()
            statusDetail.text = "Destination saved. Carrier forwarding has not been configured yet."
        } else {
            statusDetail.text = "No phone number was returned for that contact."
        }
    }

    private fun toggleGhostMode() {
        val roleManager = getSystemService(RoleManager::class.java)
        if (!roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) ||
            !roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
            statusText.text = "Call-screening access required"
            statusDetail.text = "Set up Android call-screening access before activating Ghost Mode."
            requestScreeningRole()
            return
        }
        val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
        if (prefs.getBoolean("ghost_mode_enabled", false)) {
            beginDisableForwardingFlow()
            return
        }
        val destination = prefs.getString("forward_destination_number", null)
        if (destination.isNullOrBlank()) {
            statusDetail.text = "Choose a forwarding contact before activating Ghost Mode."
            chooseForwardingContact()
            return
        }
        if (!isSetupReady()) {
            statusDetail.text = "Verify call forwarding first. Do Not Disturb is optional and does not block Ghost Mode."
            refreshSetupUi()
            return
        }
        requestNotificationPermissionThenEnable()
    }

    private fun launchGuidedForwarding(sim: Int, action: String) {
        val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
        val destination = prefs.getString("forward_destination_number", null)
        if (action == "activate" && destination.isNullOrBlank()) {
            statusDetail.text = "Choose a forwarding contact first."
            return
        }
        val dialString = when (action) {
            "activate" -> "*21*" + destination!!.filter { it.isDigit() || it == '+' } + "#"
            "check" -> "*#21#"
            else -> "##21#"
        }
        prefs.edit().putString("guided_flow_action", action).putInt("guided_flow_sim", sim).apply()
        statusDetail.text = "Choose SIM $sim in the dialler, then press the call button to send the carrier request."
        try {
            startActivityForResult(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", dialString, null)), REQUEST_GUIDED_FORWARDING)
        } catch (error: Exception) {
            statusDetail.text = "Could not open the carrier dialler: " + (error.message ?: "unknown error")
        }
    }

    private fun continueGuidedFlowAfterDialler() {
        val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
        val action = prefs.getString("guided_flow_action", null) ?: return
        val sim = prefs.getInt("guided_flow_sim", 1)
        val title = if (action == "check") "SIM $sim forwarding status" else "SIM $sim carrier confirmation"
        val question = when (action) {
            "activate" -> "Did the carrier confirm that call forwarding was successfully enabled on SIM $sim? Only confirm if the network displayed success."
            "check" -> "Did the carrier status screen show that call forwarding is ACTIVE on SIM $sim and points to your selected destination? Only confirm if you checked the displayed status."
            else -> "Did the carrier confirm that call forwarding was cancelled on SIM $sim?"
        }
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(question)
            .setNegativeButton("No / not active") { _, _ ->
                prefs.edit()
                    .putBoolean("forwarding_sim" + sim + "_enabled_by_phantom", false)
                    .putBoolean("forwarding_sim" + sim + "_verified", false)
                    .remove("guided_flow_action").apply()
                refreshSetupUi()
                statusDetail.text = "SIM $sim forwarding is not verified. It will not count as complete."
            }
            .setPositiveButton("Yes, confirmed") { _, _ ->
                val active = action != "cancel"
                prefs.edit()
                    .putBoolean("forwarding_sim" + sim + "_enabled_by_phantom", active)
                    .putBoolean("forwarding_sim" + sim + "_verified", active)
                    .remove("guided_flow_action").apply()
                if (action == "cancel") {
                    if (sim == 1) continueDisableForSecondSim() else finishGuidedDeactivation()
                } else if (sim == 1) {
                    askToConfigureSecondSim(if (action == "check") "check" else "activate")
                } else {
                    refreshSetupUi()
                    statusDetail.text = "SIM $sim forwarding status verified."
                }
            }
            .show()
    }

    private fun askToConfigureSecondSim(nextAction: String = "activate") {
        val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
        AlertDialog.Builder(this)
            .setTitle("Configure SIM 2?")
            .setMessage("Use the same selected contact for SIM 2 as well. If this phone currently has only one SIM, choose Skip.")
            .setNegativeButton("Skip — one SIM") { _, _ ->
                prefs.edit().putBoolean("forwarding_sim2_skipped", true).apply()
                refreshSetupUi()
                statusDetail.text = "SIM 1 forwarding is saved. Verify SIM 2 too, or skip it if this phone has one SIM."
            }
            .setPositiveButton("Configure SIM 2") { _, _ ->
                prefs.edit().putBoolean("forwarding_sim2_skipped", false).apply()
                launchGuidedForwarding(2, nextAction)
            }
            .setCancelable(false)
            .show()
    }

    private fun migrateSetupVerification() {
        val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
        if (prefs.getInt("setup_verification_version", 0) < 1) {
            // Previous releases could retain assumed SIM2 skip/forwarding flags.
            // Require a fresh carrier status check instead of treating old flags as proof.
            prefs.edit()
                .putBoolean("forwarding_sim1_enabled_by_phantom", false)
                .putBoolean("forwarding_sim2_enabled_by_phantom", false)
                .putBoolean("forwarding_sim1_verified", false)
                .putBoolean("forwarding_sim2_verified", false)
                .putBoolean("forwarding_sim2_skipped", false)
                .putInt("setup_verification_version", 1)
                .apply()
        }
    }

    private fun openDndSetup() {
        val nm = getSystemService(NotificationManager::class.java)
        if (nm.isNotificationPolicyAccessGranted) {
            refreshSetupUi()
            statusDetail.text = "Do Not Disturb access is already granted."
            return
        }
        try {
            startActivity(Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            statusDetail.text = "Grant PHANTOM Do Not Disturb access, then return here."
        } catch (_: Exception) {
            statusDetail.text = "Open Android Settings and grant PHANTOM Do Not Disturb access."
        }
    }

    private fun finishGuidedActivation() {
        refreshSetupUi()
        statusDetail.text = "Call forwarding setup saved. Ghost Mode unlocks once forwarding is verified and call-screening access is granted."
    }

    private fun requestNotificationPermissionThenEnable() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATION_PERMISSION)
            return
        }
        applyPhantomDndAndEnable()
    }

    private fun applyPhantomDndAndEnable() {
        val nm = getSystemService(NotificationManager::class.java)
        if (nm.isNotificationPolicyAccessGranted) {
            val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
            if (!prefs.getBoolean("dnd_changed_by_phantom", false)) {
                val oldPolicy = nm.notificationPolicy
                prefs.edit()
                    .putInt("previous_dnd_filter", nm.currentInterruptionFilter)
                    .putInt("previous_dnd_categories", oldPolicy.priorityCategories)
                    .putInt("previous_dnd_call_senders", oldPolicy.priorityCallSenders)
                    .putInt("previous_dnd_message_senders", oldPolicy.priorityMessageSenders)
                    .putInt("previous_dnd_suppressed_effects", oldPolicy.suppressedVisualEffects)
                    .putBoolean("dnd_changed_by_phantom", true).apply()
            }
            val noPopups = NotificationManager.Policy.SUPPRESSED_EFFECT_PEEK or
                NotificationManager.Policy.SUPPRESSED_EFFECT_FULL_SCREEN_INTENT or
                NotificationManager.Policy.SUPPRESSED_EFFECT_LIGHTS or
                NotificationManager.Policy.SUPPRESSED_EFFECT_AMBIENT
            nm.notificationPolicy = NotificationManager.Policy(0, 0, 0, noPopups)
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        }
        setGhostModeEnabled(true)
        statusDetail.text = if (nm.isNotificationPolicyAccessGranted) {
            "Ghost Mode is active. Optional Do Not Disturb pop-up suppression is on."
        } else {
            "Ghost Mode is active. Do Not Disturb is not enabled; call protection works independently."
        }
    }

    private fun beginDisableForwardingFlow() {
        val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
        if (prefs.getBoolean("forwarding_sim1_enabled_by_phantom", false)) {
            AlertDialog.Builder(this).setTitle("Turn off Ghost Mode")
                .setMessage("PHANTOM will open the carrier dialler to cancel the forwarding it enabled on SIM 1. Confirm the correct SIM before sending the cancellation code.")
                .setNegativeButton("Keep Ghost Mode on", null)
                .setPositiveButton("Cancel SIM 1 forwarding") { _, _ -> launchGuidedForwarding(1, "cancel") }.show()
        } else if (prefs.getBoolean("forwarding_sim2_enabled_by_phantom", false)) {
            promptCancelSecondSim()
        } else {
            AlertDialog.Builder(this).setTitle("No PHANTOM forwarding record")
                .setMessage("PHANTOM has no confirmed forwarding setup to cancel. Any forwarding enabled manually may remain active. Turn off call protection and Do Not Disturb anyway?")
                .setNegativeButton("Keep active", null)
                .setPositiveButton("Turn off Ghost Mode") { _, _ -> finishGuidedDeactivation() }.show()
        }
    }

    private fun continueDisableForSecondSim() {
        if (getSharedPreferences("phantom_settings", MODE_PRIVATE).getBoolean("forwarding_sim2_enabled_by_phantom", false)) promptCancelSecondSim()
        else finishGuidedDeactivation()
    }

    private fun promptCancelSecondSim() {
        AlertDialog.Builder(this).setTitle("Cancel SIM 2 forwarding?")
            .setMessage("PHANTOM previously enabled forwarding on SIM 2. Cancel it now as well?")
            .setNegativeButton("Leave SIM 2 forwarding on") { _, _ -> statusDetail.text = "SIM 2 forwarding may remain active. Ghost Mode stays on until you cancel it." }
            .setPositiveButton("Cancel SIM 2") { _, _ -> launchGuidedForwarding(2, "cancel") }.show()
    }

    private fun finishGuidedDeactivation() {
        val nm = getSystemService(NotificationManager::class.java)
        val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
        if (prefs.getBoolean("dnd_changed_by_phantom", false) && nm.isNotificationPolicyAccessGranted) {
            val oldPolicy = NotificationManager.Policy(
                prefs.getInt("previous_dnd_categories", 0),
                prefs.getInt("previous_dnd_call_senders", 0),
                prefs.getInt("previous_dnd_message_senders", 0),
                prefs.getInt("previous_dnd_suppressed_effects", 0)
            )
            nm.notificationPolicy = oldPolicy
            nm.setInterruptionFilter(prefs.getInt("previous_dnd_filter", NotificationManager.INTERRUPTION_FILTER_ALL))
        }
        prefs.edit().putBoolean("dnd_changed_by_phantom", false)
            .putBoolean("forwarding_sim1_enabled_by_phantom", false)
            .putBoolean("forwarding_sim2_enabled_by_phantom", false)
            .putBoolean("forwarding_sim2_skipped", false).apply()
        setGhostModeEnabled(false)
        statusDetail.text = "Ghost Mode and PHANTOM's Do Not Disturb settings are off."
    }

    private fun setGhostModeEnabled(enabled: Boolean) {
        getSharedPreferences("phantom_settings", MODE_PRIVATE).edit().putBoolean("ghost_mode_enabled", enabled).commit()
        if (enabled) showGhostModeNotification() else getSystemService(NotificationManager::class.java).cancel(GHOST_NOTIFICATION_ID)
        refreshGhostModeUi()
    }

    private fun refreshGhostModeUi() {
        if (!::ghostStatus.isInitialized || !::ghostButton.isInitialized) return
        val roleManager = getSystemService(RoleManager::class.java)
        val roleHeld = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
            roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
        var enabled = prefs.getBoolean("ghost_mode_enabled", false)
        if (!roleHeld && enabled) {
            prefs.edit().putBoolean("ghost_mode_enabled", false).commit()
            getSystemService(NotificationManager::class.java).cancel(GHOST_NOTIFICATION_ID)
            enabled = false
        }
        val hasDestination = !prefs.getString("forward_destination_number", null).isNullOrBlank()
        ghostStatus.text = when {
            enabled && hasDestination -> "●  GHOST MODE ACTIVE · DND POP-UP BLOCKING ON"
            enabled -> "●  REJECTION FALLBACK ACTIVE · SELECT A DESTINATION"
            !roleHeld -> "Call-screening access is required first"
            else -> "○  Ghost Mode is off"
        }
        refreshSetupUi()
        if (enabled) showGhostModeNotification()
    }

    private fun isForwardingReady(prefs: android.content.SharedPreferences): Boolean {
        val sim1Verified = prefs.getBoolean("forwarding_sim1_verified", false) &&
            prefs.getBoolean("forwarding_sim1_enabled_by_phantom", false)
        val sim2Verified = prefs.getBoolean("forwarding_sim2_verified", false) &&
            prefs.getBoolean("forwarding_sim2_enabled_by_phantom", false)
        val skippedSim2 = prefs.getBoolean("forwarding_sim2_skipped", false)
        return !prefs.getString("forward_destination_number", null).isNullOrBlank() &&
            sim1Verified && (sim2Verified || skippedSim2)
    }

    private fun isSetupReady(): Boolean {
        val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
        val role = getSystemService(RoleManager::class.java)
        return isForwardingReady(prefs) &&
            role.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) &&
            role.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
    }

    private fun refreshSetupUi() {
        if (!::forwardingSetupButton.isInitialized || !::dndSetupButton.isInitialized) return
        val prefs = getSharedPreferences("phantom_settings", MODE_PRIVATE)
                val forwardingDone = isForwardingReady(prefs)
        val dndDone = getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted
        forwardingSetupButton.text = if (forwardingDone) "✓ Call forwarding — verified" else "1. Verify call forwarding status"
        forwardingSetupButton.isEnabled = true
        forwardingSetupButton.alpha = 1f
        dndSetupButton.text = if (dndDone) "✓ Do Not Disturb — permission detected" else "2. Grant Do Not Disturb access"
        dndSetupButton.isEnabled = !dndDone
        dndSetupButton.alpha = if (dndDone) 0.65f else 1f
        if (::ghostButton.isInitialized) {
            val enabled = prefs.getBoolean("ghost_mode_enabled", false)
            val ready = isSetupReady()
            ghostButton.isEnabled = enabled || ready
            ghostButton.alpha = if (enabled || ready) 1f else 0.55f
            ghostButton.text = when {
                enabled -> "Turn Ghost Mode off"
                ready -> "Activate Ghost Mode"
                else -> "Complete setup to unlock"
            }
            ghostButton.background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(if (enabled) Color.rgb(36, 38, 43) else Color.rgb(184, 12, 32)); setStroke(dp(3), if (enabled) Color.rgb(100, 105, 112) else Color.rgb(255, 48, 65)) }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                GHOST_CHANNEL_ID, "Ghost Mode", NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Persistent status while PHANTOM Ghost Mode is active"
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun showGhostModeNotification() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, GHOST_CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        val notification = builder.setSmallIcon(R.drawable.ic_phantom_status)
            .setContentTitle("PHANTOM · Ghost Mode active")
            .setContentText("Call forwarding is configured; notification pop-ups are suppressed")
            .setContentIntent(openApp)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .build()
        getSystemService(NotificationManager::class.java).notify(GHOST_NOTIFICATION_ID, notification)
    }

    @Deprecated("Deprecated by Android")
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                applyPhantomDndAndEnable()
            } else {
                ghostStatus.text = "Notification permission is needed for the active status icon"
            }
        }
    }

    private fun checkLatestVersion() {
        if (!::versionStatus.isInitialized || !::updateButton.isInitialized) return
        updateButton.isEnabled = false
        if (::updateProgress.isInitialized) {
            updateProgress.visibility = View.GONE
            updateProgressText.visibility = View.GONE
        }
        versionStatus.text = "Latest available version: Checking…"
        UpdateManager.check(this) { result ->
            runOnUiThread {
                updateButton.isEnabled = true
                when (result) {
                    is UpdateManager.Result.Available -> {
                        versionStatus.text = "Latest available version: " + result.release.version
                        updateButton.text = "Install version " + result.release.version
                        updateButton.setOnClickListener {
                            UpdateManager.prompt(
                                this,
                                result.release,
                                onDownloadStarted = {
                                    updateProgress.visibility = View.VISIBLE
                                    updateProgressText.visibility = View.VISIBLE
                                    updateProgress.progress = 0
                                    updateProgress.isIndeterminate = true
                                    updateProgressText.text = "Connecting to download server…"
                                    updateButton.isEnabled = false
                                },
                                onProgress = { downloaded, total ->
                                    updateProgress.visibility = View.VISIBLE
                                    updateProgressText.visibility = View.VISIBLE
                                    if (total > 0L) {
                                        updateProgress.isIndeterminate = false
                                        updateProgress.progress = ((downloaded * 100L) / total).toInt().coerceIn(0, 100)
                                        val downloadedMb = downloaded / (1024.0 * 1024.0)
                                        val totalMb = total / (1024.0 * 1024.0)
                                        updateProgressText.text = "Downloading update… ${updateProgress.progress}%  (${String.format(java.util.Locale.US, "%.1f", downloadedMb)} / ${String.format(java.util.Locale.US, "%.1f", totalMb)} MB)"
                                    } else {
                                        updateProgress.isIndeterminate = true
                                        updateProgressText.text = "Downloading update… ${downloaded / (1024 * 1024)} MB"
                                    }
                                },
                                onDownloadComplete = {
                                    updateProgress.isIndeterminate = false
                                    updateProgress.progress = 100
                                    updateProgressText.text = "Download complete. Opening Android installer…"
                                    updateButton.isEnabled = true
                                },
                                onError = { message ->
                                    updateButton.isEnabled = true
                                    updateProgress.isIndeterminate = false
                                    updateProgressText.text = "Update download failed: $message"
                                }
                            )
                        }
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
        if (requestCode == REQUEST_PICK_CONTACT && resultCode == RESULT_OK) savePickedContact(data?.data)
        if (requestCode == REQUEST_GUIDED_FORWARDING) continueGuidedFlowAfterDialler()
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
        private const val REQUEST_NOTIFICATION_PERMISSION = 1002
        private const val REQUEST_PICK_CONTACT = 1003
        private const val REQUEST_GUIDED_FORWARDING = 1004
        private const val GHOST_NOTIFICATION_ID = 2202
        private const val GHOST_CHANNEL_ID = "phantom_ghost_mode"
    }
}
