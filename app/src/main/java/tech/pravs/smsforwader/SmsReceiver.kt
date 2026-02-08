package tech.pravs.smsforwader

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SmsManager

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Telephony.Sms.Intents.SMS_RECEIVED_ACTION != intent.action) return

        val prefs = context.getSharedPreferences("sms_forwarder", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("enabled", false)
        val targetNumber = prefs.getString("target_number", null)

        if (!enabled || targetNumber.isNullOrEmpty()) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val fullMessage = messages.joinToString("") { it.messageBody }

        // Forward SMS
        val smsManager = SmsManager.getDefault()
        smsManager.sendTextMessage(
            targetNumber,
            null,
            "Forwarded SMS:\n$fullMessage",
            null,
            null
        )
    }
}