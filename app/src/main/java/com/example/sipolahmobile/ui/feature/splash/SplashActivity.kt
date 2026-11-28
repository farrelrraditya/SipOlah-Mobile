package com.example.sipolahmobile.ui.feature.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.databinding.ActivitySplashBinding
import com.example.sipolahmobile.ui.feature.beranda.BerandaActivity
import com.example.sipolahmobile.ui.feature.login.LoginActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val app = application as SipOlahApp

        lifecycleScope.launch {
            val minDelay = launch { delay(1500) }
            app.container.seedReady.await()
            minDelay.join()

            val isLoggedIn = app.container.sessionManager.isLoggedIn()
            val target = if (isLoggedIn) {
                BerandaActivity::class.java
            } else {
                LoginActivity::class.java
            }

            startActivity(Intent(this@SplashActivity, target))
            finish()
        }
    }
}
