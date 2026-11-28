package com.example.sipolahmobile.ui.feature.pengaturan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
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

        // 2. Profil
        lifecycleScope.launch {
            authRepo.getProfileFlow().collectLatest { profile ->
                profile?.let {
                    binding.tvProfileName.text = it.displayName
                    binding.tvProfileRole.text = it.roleLabel
                    binding.tvProfileEmail.text = it.email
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

        binding.swStatus.setOnCheckedChangeListener { _, isChecked ->
            lifecycleScope.launch {
                settingRepo.setOpen(isChecked)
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
            Snackbar.make(binding.root, "Kelola Jenis Olahan aktif di Tahap 1", Snackbar.LENGTH_SHORT).show()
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
                    authRepo.logout()
                    val intent = Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                .show()
        }
    }
}
