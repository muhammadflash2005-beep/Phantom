package com.phantom.app

import android.telecom.Call
import android.telecom.CallScreeningService

class PhantomCallScreeningService : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        if (details.callDirection != Call.Details.DIRECTION_INCOMING) return
        val enabled = getSharedPreferences("phantom_settings", MODE_PRIVATE)
            .getBoolean("ghost_mode_enabled", false)
        if (!enabled) {
            respondToCall(details, CallResponse.Builder().build())
            return
        }
        val response = CallResponse.Builder()
            .setDisallowCall(true)
            .setRejectCall(true)
            .setSkipCallLog(false)
            .setSkipNotification(true)
            .build()
        respondToCall(details, response)
    }
}