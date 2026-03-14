package com.example.peekblock

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.util.Log
import androidx.core.app.NotificationCompat

class SmsReceiver : BroadcastReceiver() {

    private val phishingKeywords = listOf(
        "urgent action required",
        "verify your account",
        "click this link",
        "bank update",
        "security alert",
        "unusual activity",
        "suspended",
        "reset your password",
        "win a prize",
        "lottery",
        "claim your"
    )

    private val suspiciousUrlPatterns = listOf(
        "bit.ly",
        "tinyurl.com",
        "t.co",
        "goo.gl",
        "is.gd",
        "buff.ly"
    )

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (sms in messages) {
                val messageBody = sms.messageBody.lowercase()
                Log.d("SmsReceiver", "Received SMS: $messageBody")

                if (isPhishing(messageBody)) {
                    showScamNotification(context, messageBody)
                    // Notify MainActivity if it's running
                    val updateIntent = Intent("com.example.peekblock.SMS_ALERT")
                    context.sendBroadcast(updateIntent)
                }
            }
        }
    }

    private fun isPhishing(message: String): Boolean {
        for (keyword in phishingKeywords) {
            if (message.contains(keyword)) return true
        }
        for (pattern in suspiciousUrlPatterns) {
            if (message.contains(pattern)) return true
        }
        if (message.contains("http") && (message.contains("login") || message.contains("account") || message.contains("secure"))) {
            return true
        }
        return false
    }

    private fun showScamNotification(context: Context, message: String) {
        val channelId = "scam_alerts"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Scam Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle("⚠ Phishing Message Detected")
            .setContentText("A suspicious SMS was detected. Tap for caution.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText("Possible Phishing: \"$message\""))

        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}
