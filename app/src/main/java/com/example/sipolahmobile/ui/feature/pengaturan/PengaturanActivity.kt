package com.example.sipolahmobile.ui.feature.pengaturan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.example.sipolahmobile.R
import com.example.sipolahmobile.SipOlahApp
import com.example.sipolahmobile.databinding.ActivityPengaturanBinding
import com.example.sipolahmobile.ui.base.BaseTabActivity
import com.example.sipolahmobile.ui.feature.login.LoginActivity
import com.example.sipolahmobile.util.Initials
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PengaturanActivity : BaseTabActivity<ActivityPengaturanBinding>() {

    override val currentTabId: Int = R.id.nav_pengaturan

    override fun inflateBinding(inflater: LayoutInflater, container: ViewGroup): ActivityPengaturanBinding {
        return ActivityPengaturanBinding.inflate(inflater, container, false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as SipOlahApp
        val authRepo = app.container.authRepository
        val settingRepo = app.container.settingRepository
        val masterRepo = app.container.masterRepository

        // 1. Header
        binding.header.tvHeaderCaption.text = "Akun & operasional"
        binding.header.tvHeaderTitle.text = "Pengaturan"
        binding.header.tvAvatarInitials.text = "AD"

        // 2. Profil & Sinkronisasi Master/Status
        lifecycleScope.launch {
            authRepo.refreshProfile()
            val connected = settingRepo.syncStatus()
            binding.bannerOffline.visibility = if (connected) View.GONE else View.VISIBLE
            if (connected) {
                masterRepo.syncAllMaster()
            }
        }
        lifecycleScope.launch {
            authRepo.getProfileFlow().collectLatest { profile ->
                profile?.let {
                    binding.tvProfileName.text = it.displayName
                    binding.tvProfileRole.text = it.roleLabel
                    binding.tvProfileAvatar.text = Initials.of(it.displayName)
                    binding.header.tvAvatarInitials.text = Initials.of(it.displayName)
                }
            }
        }

        // 3. Status Operasional (Switch)
        lifecycleScope.launch {
            settingRepo.isOpenFlow().collectLatest { isOpen ->
                binding.swStatus.isChecked = isOpen
                if (isOpen) {
                    binding.tvStatusLabel.text = "Buka"
                    binding.tvStatusLabel.setTextColor(getColor(R.color.sip_primary))
                    binding.tvStatusSubtitle.text = "Bank sampah sedang buka"
                } else {
                    binding.tvStatusLabel.text = "Tutup"
                    binding.tvStatusLabel.setTextColor(getColor(R.color.sip_text_secondary))
                    binding.tvStatusSubtitle.text = "Bank sampah sedang tutup"
                }
            }
        }

        binding.swStatus.setOnClickListener {
            val targetOpen = binding.swStatus.isChecked
            binding.swStatus.isEnabled = false
            lifecycleScope.launch {
                val res = settingRepo.setOpen(targetOpen)
                if (res.isFailure) {
                    binding.swStatus.isChecked = !targetOpen
                    binding.bannerOffline.visibility = View.VISIBLE
                    Snackbar.make(
                        binding.root,
                        res.exceptionOrNull()?.message ?: "Gagal memperbarui status",
                        Snackbar.LENGTH_SHORT
                    ).show()
                } else {
                    binding.bannerOffline.visibility = View.GONE
                }
                binding.swStatus.isEnabled = true
            }
        }

        // 4. Menu Items
        // Menu 1: Jenis Sampah & Tarif
        binding.menuJenisSampah.ivMenuIcon.setImageResource(R.drawable.ic_shopping_bag)
        binding.menuJenisSampah.tvMenuTitle.text = "Jenis Sampah & Tarif"
        lifecycleScope.launch {
            masterRepo.countWasteTypes().collectLatest { count ->
                binding.menuJenisSampah.tvMenuSubtitle.text = "$count jenis sampah aktif"
            }
        }
        binding.menuJenisSampah.root.setOnClickListener {
            WasteTypeSheetFragment().show(supportFragmentManager, "WasteTypeSheet")
        }

        // Menu 2: Jenis Olahan & Komposisi
        binding.menuJenisOlahan.ivMenuIcon.setImageResource(R.drawable.ic_recycling)
        binding.menuJenisOlahan.tvMenuTitle.text = "Jenis Olahan & Komposisi"
        lifecycleScope.launch {
            masterRepo.countProcessingTypes().collectLatest { count ->
                binding.menuJenisOlahan.tvMenuSubtitle.text = "$count produk olahan"
            }
        }
        binding.menuJenisOlahan.root.setOnClickListener {
            ProcessingTypeSheetFragment().show(supportFragmentManager, "ProcessingTypeSheet")
        }

        // Menu 3: PIC Pengolah
        binding.menuPic.ivMenuIcon.setImageResource(R.drawable.ic_person)
        binding.menuPic.tvMenuTitle.text = "PIC Pengolah"
        lifecycleScope.launch {
            masterRepo.countPic().collectLatest { count ->
                binding.menuPic.tvMenuSubtitle.text = "$count petugas terdaftar"
            }
        }
        binding.menuPic.root.setOnClickListener {
            PicDialogFragment().show(supportFragmentManager, "PicDialog")
        }

        // Menu 4: Ubah Password
        binding.menuPassword.ivMenuIcon.setImageResource(R.drawable.ic_settings)
        binding.menuPassword.tvMenuTitle.text = "Ubah Password"
        binding.menuPassword.tvMenuSubtitle.text = "Perbarui keamanan akun"
        binding.menuPassword.root.setOnClickListener {
            ChangePasswordDialogFragment().show(supportFragmentManager, "ChangePasswordDialog")
        }

        // 5. Keluar dari Akun (Logout Dialog)
        binding.btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Keluar dari akun?")
                .setMessage("Anda akan kembali ke halaman login.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Keluar") { _, _ ->
                    lifecycleScope.launch {
                        authRepo.logout()
                        val intent = Intent(this@PengaturanActivity, LoginActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    }
                }
                .show()
        }
    }
}
