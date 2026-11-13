package com.iqbal.gurmukhikeyboard50

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class GurpurabNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == GurpurabNotificationManager.ACTION_SHOW_GURPURAB
        ) {
            GurpurabNotificationManager.showTodayEventNotification(context)
            GurpurabNotificationManager.scheduleDailyNotification(context)
        }
    }
}
