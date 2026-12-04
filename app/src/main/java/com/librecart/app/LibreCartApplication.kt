package com.librecart.app

import android.app.Application
import com.librecart.app.data.backup.BackupManager
import com.librecart.app.data.db.LibreCartDatabase
import com.librecart.app.data.prefs.AppPreferences
import com.librecart.app.data.repository.LibreCartRepository
import com.librecart.app.data.storage.PhotoStorage
import com.librecart.app.widget.LibreCartWidgetUpdater

class LibreCartApplication : Application() {
    val database: LibreCartDatabase by lazy { LibreCartDatabase.getInstance(this) }
    val preferences: AppPreferences by lazy { AppPreferences(this) }
    val photoStorage: PhotoStorage by lazy { PhotoStorage(this) }
    val repository: LibreCartRepository by lazy {
        LibreCartRepository(
            db = database,
            prefs = preferences,
            photoStorage = photoStorage,
            onDataChanged = { LibreCartWidgetUpdater.refreshAll(this) }
        )
    }
    val backupManager: BackupManager by lazy {
        BackupManager(this, database, photoStorage)
    }
}
