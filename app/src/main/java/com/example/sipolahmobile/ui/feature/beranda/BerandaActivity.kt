package com.example.sipolahmobile.ui.feature.beranda

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import com.example.sipolahmobile.R
import com.example.sipolahmobile.SipOlahApp
import kotlinx.coroutines.launch
import com.example.sipolahmobile.databinding.ActivityBerandaBinding
import com.example.sipolahmobile.domain.model.DepositStatus
import com.example.sipolahmobile.domain.model.OlahTab
import com.example.sipolahmobile.domain.model.Period
import com.example.sipolahmobile.ui.base.BaseTabActivity
import com.example.sipolahmobile.ui.feature.kumpul.KumpulActivity
import com.example.sipolahmobile.ui.feature.olah.OlahActivity
import com.example.sipolahmobile.ui.feature.pengaturan.PengaturanActivity
import com.example.sipolahmobile.util.Initials
import com.example.sipolahmobile.util.RupiahFormat
import com.example.sipolahmobile.util.WeightFormat

class BerandaActivity : BaseTabActivity<ActivityBerandaBinding>() {

    override val currentTabId: Int = R.id.nav_beranda

    private val viewModel: BerandaViewModel by viewModels {
        val container = (application as SipOlahApp).container
        object : AbstractSavedStateViewModelFactory(this, null) {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                key: String,
                modelClass: Class<T>,
                handle: SavedStateHandle
            ): T {
                return BerandaViewModel(
                    container.authRepository,
                    container.settingRepository,
                    container.dashboardRepository,
                    handle
                ) as T
            }
        }
    }

    override fun inflateBinding(
        inflater: LayoutInflater,
        container: ViewGroup
    ): ActivityBerandaBinding {
        return ActivityBerandaBinding.inflate(inflater, container, false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupHeader()
        setupStatusCard()
        setupPeriodFilter()
        setupPendingActions()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
        val container = (application as SipOlahApp).container
        lifecycleScope.launch {
            container.authRepository.refreshProfile()
            val connected = container.settingRepository.syncStatus()
            viewModel.setOffline(!connected)
            if (connected) {
                container.masterRepository.syncAllMaster()
            }
        }
    }

    private fun setupHeader() {
        binding.header.tvHeaderCaption.text = getString(R.string.beranda_header_caption)
        binding.header.tvHeaderTitle.text = getString(R.string.beranda_header_fallback_name)
        binding.header.tvAvatarInitials.text = Initials.of(getString(R.string.beranda_header_fallback_name))

        binding.header.layoutAvatar.setOnClickListener {
            openPengaturan()
        }
    }

    private fun setupStatusCard() {
        binding.tvStatusAtur.paintFlags =
            binding.tvStatusAtur.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        binding.tvStatusAtur.setOnClickListener {
            openPengaturan()
        }
    }

    private fun setupPeriodFilter() {
        binding.chipGroupPeriod.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val period = when (checkedId) {
                R.id.chipHari -> Period.HARI
                R.id.chipMinggu -> Period.MINGGU
                R.id.chipBulan -> Period.BULAN
                else -> Period.HARI
            }
            viewModel.selectPeriod(period)
        }
    }

    private fun setupPendingActions() {
        binding.layoutPendingSort.setOnClickListener {
            openKumpul(DepositStatus.MENUNGGU_PILAH)
        }
        binding.layoutPendingPay.setOnClickListener {
            openKumpul(DepositStatus.MENUNGGU_BAYAR)
        }
        binding.layoutPendingRecord.setOnClickListener {
            openOlah(OlahTab.HASIL)
        }
    }

    private fun observeViewModel() {
        viewModel.adminProfile.observe(this) { profile ->
            val displayName = profile?.displayName.orEmpty().trim()
            val firstWord = displayName.split("\\s+".toRegex())
                .firstOrNull()
                ?.takeIf { it.isNotBlank() }
                ?: getString(R.string.beranda_header_fallback_name)

            binding.header.tvHeaderTitle.text = firstWord
            binding.header.tvAvatarInitials.text = Initials.of(
                displayName.ifBlank { getString(R.string.beranda_header_fallback_name) }
            )
        }

        viewModel.isOpen.observe(this) { isOpen ->
            if (isOpen) {
                binding.cardStatus.setBackgroundResource(R.drawable.bg_status_card)
                binding.tvStatusBadge.setText(R.string.beranda_status_badge_open)
                binding.tvStatusTitle.setText(R.string.beranda_status_title_open)
                binding.tvStatusSubtitle.setText(R.string.beranda_status_subtitle_open)
            } else {
                binding.cardStatus.setBackgroundResource(R.drawable.bg_status_card_closed)
                binding.tvStatusBadge.setText(R.string.beranda_status_badge_closed)
                binding.tvStatusTitle.setText(R.string.beranda_status_title_closed)
                binding.tvStatusSubtitle.setText(R.string.beranda_status_subtitle_closed)
            }
        }

        viewModel.selectedPeriod.observe(this) { period ->
            val targetId = when (period) {
                Period.HARI -> R.id.chipHari
                Period.MINGGU -> R.id.chipMinggu
                Period.BULAN -> R.id.chipBulan
            }
            if (binding.chipGroupPeriod.checkedChipId != targetId) {
                binding.chipGroupPeriod.check(targetId)
            }
        }

        viewModel.stats.observe(this) { stats ->
            if (stats == null) {
                val placeholder = getString(R.string.beranda_stat_placeholder)
                binding.tvStatCollectedValue.text = placeholder
                binding.tvStatValueAmount.text = placeholder
                binding.tvStatResultValue.text = placeholder
                binding.tvStatActiveBatchValue.text = placeholder
            } else {
                binding.tvStatCollectedValue.text = WeightFormat.format(stats.collectedKg)
                binding.tvStatValueAmount.text = RupiahFormat.format(stats.valueRp)
                binding.tvStatResultValue.text = WeightFormat.format(stats.resultKg)
                binding.tvStatActiveBatchValue.text = stats.activeBatches.toString()
            }
        }

        viewModel.pending.observe(this) { pending ->
            if (pending == null || pending.total == 0) {
                binding.cardPending.visibility = View.GONE
            } else {
                binding.cardPending.visibility = View.VISIBLE
                binding.tvPendingBadge.text = pending.total.toString()
                binding.tvPendingSortCount.text = pending.sort.toString()
                binding.tvPendingPayCount.text = pending.pay.toString()
                binding.tvPendingRecordCount.text = pending.record.toString()
            }
        }

        viewModel.isOffline.observe(this) { isOffline ->
            binding.bannerOffline.visibility = if (isOffline) View.VISIBLE else View.GONE
        }
    }

    private fun openKumpul(status: DepositStatus) {
        val intent = Intent(this, KumpulActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            putExtra(KumpulActivity.EXTRA_TARGET_TAB, status.name)
        }
        startActivity(intent)
    }

    private fun openOlah(tab: OlahTab) {
        val intent = Intent(this, OlahActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            putExtra(OlahActivity.EXTRA_TARGET_TAB, tab.name)
        }
        startActivity(intent)
    }

    private fun openPengaturan() {
        val intent = Intent(this, PengaturanActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        }
        startActivity(intent)
    }
}
