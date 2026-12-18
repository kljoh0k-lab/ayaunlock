package com.example.ayaunlock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class UnlockReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_USER_PRESENT) {
            val svc = Intent(context, AyaService::class.java).apply {
                action = AyaService.ACTION_PLAY_RANDOM
            }
            ContextCompat.startForegroundService(context, svc)
        }
    }
}
