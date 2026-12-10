package com.arabicbible.app

import android.app.Application
import com.arabicbible.app.data.BibleRepository
import com.arabicbible.app.data.BibleDatabase
import com.arabicbible.app.data.SettingsStore

/**
 * Application class: owns the singletons the UI shares —
 * the Bible repository (bundled text), the Room database
 * (bookmarks / highlights / notes / progress) and settings.
 */
class BibleApp : Application() {
    lateinit var repository: BibleRepository
        private set
    lateinit var database: BibleDatabase
        private set
    lateinit var settings: SettingsStore
        private set

    override fun onCreate() {
        super.onCreate()
        repository = BibleRepository(applicationContext)
        database = BibleDatabase.getInstance(applicationContext)
        settings = SettingsStore(applicationContext)
    }
}
