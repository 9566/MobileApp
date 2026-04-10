package com.smile.beggary

import android.app.Application
import com.smile.beggary.utils.SyncManager
import net.sqlcipher.database.SQLiteDatabase
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class SmileApplication : Application() {

    @Inject
    lateinit var syncManager: SyncManager

    override fun onCreate() {
        super.onCreate()
        // 🔐 Load Encryption Drivers
        SQLiteDatabase.loadLibs(this)

        // 🌐 Start network observer — auto-syncs pending surveys when internet returns
        syncManager.startObserving()
    }
}
