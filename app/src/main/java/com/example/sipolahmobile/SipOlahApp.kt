package com.example.sipolahmobile

import android.app.Application
import com.example.sipolahmobile.di.AppContainer

class SipOlahApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

