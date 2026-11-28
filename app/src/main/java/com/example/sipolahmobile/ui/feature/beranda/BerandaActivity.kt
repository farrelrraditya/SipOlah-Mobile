package com.example.sipolahmobile.ui.feature.beranda

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.example.sipolahmobile.R
import com.example.sipolahmobile.databinding.ActivityPlaceholderTabBinding
import com.example.sipolahmobile.ui.base.BaseTabActivity
import com.example.sipolahmobile.ui.feature.pengaturan.PengaturanActivity
class BerandaActivity : BaseTabActivity<ActivityPlaceholderTabBinding>() {
    override val currentTabId: Int = R.id.nav_beranda

    override fun inflateBinding(inflater: LayoutInflater, container: ViewGroup): ActivityPlaceholderTabBinding {
        return ActivityPlaceholderTabBinding.inflate(inflater, container, false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.header.tvHeaderCaption.text = "Selamat Datang"
        binding.header.tvHeaderTitle.text = "Admin Sumberarum"
        binding.header.tvAvatarInitials.text = "AD"

        binding.header.layoutAvatar.setOnClickListener {
            startActivity(Intent(this, PengaturanActivity::class.java))
        }
    }
}
