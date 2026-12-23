package com.notchkey.app.action

import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.notchkey.app.R

class AutomationDispatcher(private val context: Context) {

    fun dispatch(actionName: String, targetPackage: String) {
        val cleanAction = actionName.trim()
        if (cleanAction.isBlank()) {
            Toast.makeText(context, context.getString(R.string.toast_action_not_configured), Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(cleanAction).apply {
            if (targetPackage.isNotBlank()) {
                setPackage(targetPackage.trim())
            }
            putExtra("source", "com.notchkey.app")
            putExtra("timestamp", System.currentTimeMillis())
        }
        context.sendBroadcast(intent)
        Toast.makeText(context, context.getString(R.string.toast_automation_sent), Toast.LENGTH_SHORT).show()
    }
}
