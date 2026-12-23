package com.notchkey.app

import android.app.Application
import com.notchkey.app.data.backup.BackupRestoreManager
import com.notchkey.app.data.prefs.SettingsStore

class NotchKeyApp : Application() {

    lateinit var settingsStore: SettingsStore
        private set

    lateinit var backupManager: BackupRestoreManager
        private set

    override fun onCreate() {
        super.onCreate()
        settingsStore = SettingsStore(this)
        backupManager = BackupRestoreManager(this, settingsStore)
    }
}
