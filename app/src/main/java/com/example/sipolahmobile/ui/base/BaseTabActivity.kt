package com.example.sipolahmobile.ui.base

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding
import com.example.sipolahmobile.R
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.databinding.ActivityBaseTabBinding
import com.example.sipolahmobile.ui.feature.beranda.BerandaActivity
import com.example.sipolahmobile.ui.feature.kumpul.KumpulActivity
import com.example.sipolahmobile.ui.feature.login.LoginActivity
import com.example.sipolahmobile.ui.feature.olah.OlahActivity
import com.example.sipolahmobile.ui.feature.pengaturan.PengaturanActivity

abstract class BaseTabActivity<VB : ViewBinding> : AppCompatActivity() {

    lateinit var baseBinding: ActivityBaseTabBinding
    lateinit var binding: VB

    abstract val currentTabId: Int
    abstract fun inflateBinding(inflater: LayoutInflater, container: ViewGroup): VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        baseBinding = ActivityBaseTabBinding.inflate(layoutInflater)
        setContentView(baseBinding.root)

        binding = inflateBinding(layoutInflater, baseBinding.contentContainer)
        baseBinding.contentContainer.addView(binding.root)

        // Terapkan padding inset status bar ke root content & navigation bar ke bottomNav
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(baseBinding.root) { _, insets ->
            val statusBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars())
            val navBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.navigationBars())

            // Padding atas untuk status bar (jam & baterai tidak menutupi header)
            baseBinding.contentContainer.setPadding(0, statusBars.top, 0, 0)

            // Padding bawah untuk bottom navigation (tidak tertutup home bar/nav bar Android)
            baseBinding.bottomNav.setPadding(0, 0, 0, navBars.bottom)

            insets
        }

        // Pastikan isi container diberi margin bawah sebesar tinggi BottomNav agar tidak tertutup
        baseBinding.bottomNav.post {
            val navHeight = baseBinding.bottomNav.height
            val params = baseBinding.contentContainer.layoutParams as android.view.ViewGroup.MarginLayoutParams
            params.bottomMargin = navHeight
            baseBinding.contentContainer.layoutParams = params
        }

        setupBottomNav()
    }

    override fun onStart() {
        super.onStart()
        val session = (application as SipOlahApp).container.sessionManager
        if (!session.isLoggedIn()) {
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        baseBinding.bottomNav.selectedItemId = currentTabId
    }

    private fun setupBottomNav() {
        baseBinding.bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == currentTabId) return@setOnItemSelectedListener true
            val targetClass = when (item.itemId) {
                R.id.nav_beranda -> BerandaActivity::class.java
                R.id.nav_kumpul -> KumpulActivity::class.java
                R.id.nav_olah -> OlahActivity::class.java
                R.id.nav_pengaturan -> PengaturanActivity::class.java
                else -> return@setOnItemSelectedListener false
            }
            val intent = Intent(this, targetClass).apply {
                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            }
            startActivity(intent)
            false
        }
    }
}
