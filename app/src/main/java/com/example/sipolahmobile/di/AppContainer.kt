package com.example.sipolahmobile.di

import android.content.Context
import com.example.sipolahmobile.data.local.DatabaseSeeder
import com.example.sipolahmobile.data.local.SipOlahDatabase
import com.example.sipolahmobile.data.local.prefs.SessionManager
import com.example.sipolahmobile.data.remote.ApiClient
import com.example.sipolahmobile.data.repository.AuthRepository
import com.example.sipolahmobile.data.repository.DashboardRepository
import com.example.sipolahmobile.data.repository.MasterRepository
import com.example.sipolahmobile.data.repository.SettingRepository
import com.example.sipolahmobile.util.Clock
import com.example.sipolahmobile.util.SystemClock
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    val database = SipOlahDatabase.getInstance(context)
    val sessionManager = SessionManager(context)
    val apiService by lazy { ApiClient.create(sessionManager) }

    val seedReady = CompletableDeferred<Boolean>()
    val clock: Clock = SystemClock()

    val authRepository by lazy { AuthRepository(database.adminUserDao(), sessionManager, apiService, context.applicationContext) }
    val settingRepository by lazy { SettingRepository(database.appSettingDao(), apiService, context.applicationContext) }
    val dashboardRepository by lazy { DashboardRepository(database.dashboardDao(), clock) }
    val masterRepository by lazy {
        MasterRepository(
            database.wasteTypeDao(),
            database.processingTypeDao(),
            database.picDao(),
            database.residentDao(),
            apiService,
            context.applicationContext
        )
    }
    val depositRepository by lazy {
        com.example.sipolahmobile.data.repository.DepositRepository(
            database,
            database.depositDao(),
            database.residentDao(),
            database.wasteTypeDao()
        )
    }
    val processingRepository by lazy {
        com.example.sipolahmobile.data.repository.ProcessingRepository(
            database,
            database.batchDao(),
            database.wasteTypeDao(),
            database.processingTypeDao(),
            database.picDao()
        )
    }

    init {
        CoroutineScope(Dispatchers.IO).launch {
            DatabaseSeeder.seedIfEmpty(database)
            seedReady.complete(true)
        }
    }
}
