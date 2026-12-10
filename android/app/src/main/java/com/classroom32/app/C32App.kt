package com.classroom32.app

import android.app.Application
import com.classroom32.app.core.common.Settings
import com.classroom32.app.core.database.AppDatabase
import com.classroom32.app.core.security.AppLock
import com.classroom32.app.core.security.KeyVault
import com.classroom32.app.data.Repo
import com.classroom32.app.integration.ai.AiService

/** Hand-wired dependencies. No dependency-injection library is used. */
class AppContainer(val app: Application) {
    val settings = Settings(app)
    val keyVault = KeyVault()
    val lock = AppLock(settings)
    val db: AppDatabase by lazy { AppDatabase.build(app) }
    val repo: Repo by lazy { Repo(app, db, settings) }
    val ai: AiService by lazy { AiService(settings, keyVault, repo) }
}

class C32App : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
